package com.example

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.atomic.AtomicInteger

data class RealtimeTableEvent(
    val table: String,
    val eventType: String,
    val receivedAtMs: Long = System.currentTimeMillis()
)

/**
 * Lightweight, zero-dependency Supabase Realtime (Phoenix Channels) WebSocket client.
 * Subscribes strictly to the logged-in student's filtered rows plus shared PG info tables
 * (`wifi_information`, `announcements`), emitting invalidation signals so the UI fetches
 * fresh data immediately upon server-side database changes.
 *
 * Gracefully degrades if Realtime publications are not enabled server-side or the network drops.
 */
object SupabaseRealtimeClient {
    private const val TAG = "SupabaseRealtime"
    private const val HEARTBEAT_INTERVAL_MS = 25_000L
    private const val MAX_BACKOFF_MS = 30_000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val refCounter = AtomicInteger(1)

    private val _events = MutableSharedFlow<RealtimeTableEvent>(extraBufferCapacity = 32)
    val events: SharedFlow<RealtimeTableEvent> = _events.asSharedFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    @Volatile private var activeStudentId: String? = null
    @Volatile private var webSocket: WebSocket? = null
    @Volatile private var isManuallyStopped: Boolean = true
    @Volatile private var reconnectAttempts: Int = 0
    private var heartbeatJob: Job? = null
    private var reconnectJob: Job? = null

    fun buildRealtimeWebSocketUrl(supabaseUrl: String = SupabaseConfig.url, apiKey: String = SupabaseConfig.apiKey): String {
        val wsBase = supabaseUrl
            .trim()
            .trimEnd('/')
            .replaceFirst("https://", "wss://")
            .replaceFirst("http://", "ws://")
        return "$wsBase/realtime/v1/websocket?apikey=$apiKey&vsn=1.0.0"
    }

    @Synchronized
    fun startForStudent(studentId: String) {
        val cleanId = studentId.trim()
        if (cleanId.isBlank()) return
        if (!isManuallyStopped && activeStudentId == cleanId && webSocket != null) {
            // Already subscribed for this student; avoid duplicate sockets/subscriptions.
            return
        }
        stop()
        activeStudentId = cleanId
        isManuallyStopped = false
        reconnectAttempts = 0
        connectInternal(cleanId)
    }

    @Synchronized
    fun stop() {
        isManuallyStopped = true
        activeStudentId = null
        heartbeatJob?.cancel()
        heartbeatJob = null
        reconnectJob?.cancel()
        reconnectJob = null
        try {
            webSocket?.close(1000, "Session ended or backgrounded")
        } catch (_: Exception) {
        }
        webSocket = null
        _isConnected.value = false
    }

    private fun connectInternal(studentId: String) {
        if (isManuallyStopped || activeStudentId != studentId) return
        val apiKey = SupabaseConfig.apiKey
        if (apiKey.isBlank() || SupabaseConfig.url.isBlank()) return

        val wsUrl = buildRealtimeWebSocketUrl(SupabaseConfig.url, apiKey)
        val request = Request.Builder().url(wsUrl).build()

        webSocket = SupabaseClient.client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (isManuallyStopped || activeStudentId != studentId) {
                    webSocket.close(1000, "Stale connection")
                    return
                }
                reconnectAttempts = 0
                _isConnected.value = true
                sendStudentSubscriptions(webSocket, studentId)
                startHeartbeat(webSocket)
                Log.d(TAG, "Connected to Supabase Realtime for student=$studentId")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleIncomingMessage(text)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(1000, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                _isConnected.value = false
                heartbeatJob?.cancel()
                if (!isManuallyStopped && activeStudentId == studentId) {
                    scheduleReconnect(studentId)
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                _isConnected.value = false
                heartbeatJob?.cancel()
                if (BuildConfig.DEBUG) {
                    Log.w(TAG, "Realtime socket failure: ${t.message}")
                }
                if (!isManuallyStopped && activeStudentId == studentId) {
                    scheduleReconnect(studentId)
                }
            }
        })
    }

    private fun sendStudentSubscriptions(ws: WebSocket, studentId: String) {
        val safeId = studentId.replace(Regex("[^A-Za-z0-9_\\-]"), "")
        if (safeId.isBlank()) return

        val postgresChanges = JSONArray().apply {
            // Strictly scoped student records + shared read-only PG info tables.
            put(changeFilter("students", "id=eq.$safeId"))
            put(changeFilter("payment_history", "student_id=eq.$safeId"))
            put(changeFilter("payment_verifications", "student_id=eq.$safeId"))
            put(changeFilter("income", "student_id=eq.$safeId"))
            put(changeFilter("complaints", "student_id=eq.$safeId"))
            put(changeFilter("wifi_information", null))
            put(changeFilter("announcements", null))
        }

        val joinPayload = JSONObject().apply {
            put("topic", "realtime:student_$safeId")
            put("event", "phx_join")
            put("ref", refCounter.getAndIncrement().toString())
            put("payload", JSONObject().apply {
                put("config", JSONObject().apply {
                    put("postgres_changes", postgresChanges)
                })
            })
        }
        ws.send(joinPayload.toString())
    }

    private fun changeFilter(table: String, filter: String?): JSONObject {
        return JSONObject().apply {
            put("event", "*")
            put("schema", "public")
            put("table", table)
            if (!filter.isNullOrBlank()) {
                put("filter", filter)
            }
        }
    }

    private fun startHeartbeat(ws: WebSocket) {
        heartbeatJob?.cancel()
        heartbeatJob = scope.launch {
            while (isActive && !isManuallyStopped && webSocket === ws) {
                delay(HEARTBEAT_INTERVAL_MS)
                val hb = JSONObject().apply {
                    put("topic", "phoenix")
                    put("event", "heartbeat")
                    put("payload", JSONObject())
                    put("ref", refCounter.getAndIncrement().toString())
                }
                val sent = ws.send(hb.toString())
                if (!sent) break
            }
        }
    }

    private fun scheduleReconnect(studentId: String) {
        reconnectJob?.cancel()
        val attempt = (++reconnectAttempts).coerceAtMost(6)
        val delayMs = (1_500L * (1L shl (attempt - 1))).coerceAtMost(MAX_BACKOFF_MS)
        reconnectJob = scope.launch {
            delay(delayMs)
            if (!isManuallyStopped && activeStudentId == studentId) {
                connectInternal(studentId)
            }
        }
    }

    internal fun handleIncomingMessage(rawJson: String) {
        try {
            val root = JSONObject(rawJson)
            val event = root.optString("event", "")
            if (event != "postgres_changes") return
            val payload = root.optJSONObject("payload") ?: return
            val data = payload.optJSONObject("data") ?: return
            val table = data.optString("table", "")
            val eventType = data.optString("type", "")
            if (table.isNotBlank()) {
                _events.tryEmit(RealtimeTableEvent(table = table, eventType = eventType))
            }
        } catch (_: Exception) {
        }
    }
}
