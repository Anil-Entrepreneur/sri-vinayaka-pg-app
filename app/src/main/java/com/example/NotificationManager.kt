package com.example

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class RemoteNotification(
    val id: String = UUID.randomUUID().toString(),
    val studentId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "general",
    val isRead: Boolean = false,
    val createdAt: String = ""
)

object NotificationRepository {
    private const val TAG = "NotificationRepo"
    private const val TABLE_NAME = "notifications"
    private val client = SupabaseClient.client
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun sendStudentNotification(
        studentId: String,
        title: String,
        message: String,
        type: String = "Admin Message"
    ): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        try {
            val dateStr = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date())
            val uniqueId = "NOTIF_${System.currentTimeMillis()}_${(100..999).random()}"
            val safeTitle = title.trim().ifBlank { type.ifBlank { "Notification" } }
            val json = JSONObject().apply {
                put("id", uniqueId)
                if (studentId.isNotBlank()) put("student_id", studentId) else put("student_id", JSONObject.NULL)
                put("title", safeTitle)
                put("message", message.trim())
                put("type", type.ifBlank { "General" })
                put("is_read", false)
                put("created_at", dateStr)
            }

            val result = SupabaseManager.insertRecord(TABLE_NAME, json)
            if (result != null) {
                Pair(true, "Notification delivered successfully")
            } else {
                val directInsertOk = directInsertNotification(json)
                if (directInsertOk) {
                    Pair(true, "Notification delivered successfully")
                } else {
                    Pair(false, SupabaseManager.lastError ?: "Failed to deliver notification")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error sending student notification: ${e.message}", e)
            Pair(false, e.message ?: "Unknown error sending notification")
        }
    }

    private fun directInsertNotification(json: JSONObject): Boolean {
        try {
            val url = "${SupabaseConfig.restUrl}/$TABLE_NAME"
            val body = json.toString().toRequestBody(jsonMediaType)
            val requestBuilder = Request.Builder()
                .url(url)
                .post(body)
            SupabaseConfig.getHeaders().forEach { (k, v) -> requestBuilder.addHeader(k, v) }
            requestBuilder.header("Prefer", "return=representation")
            val response = client.newCall(requestBuilder.build()).execute()
            response.use { resp ->
                return resp.isSuccessful || resp.code in 200..299
            }
        } catch (e: Exception) {
            Log.w(TAG, "Direct insert fallback error: ${e.message}")
            return false
        }
    }

    suspend fun fetchNotifications(studentId: String): List<RemoteNotification> = withContext(Dispatchers.IO) {
        val list = mutableListOf<RemoteNotification>()
        try {
            val query = if (studentId.isNotBlank()) {
                "or=(student_id.eq.$studentId,student_id.is.null)&order=created_at.desc"
            } else {
                "order=created_at.desc"
            }
            val jsonArray = SupabaseManager.getTable(TABLE_NAME, query)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    RemoteNotification(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        studentId = obj.optString("student_id", ""),
                        title = obj.optString("title", "Notice"),
                        message = obj.optString("message", ""),
                        type = obj.optString("type", "general"),
                        isRead = obj.optBoolean("is_read", false),
                        createdAt = obj.optString("created_at", "")
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching notifications: ${e.message}", e)
        }
        list
    }

    suspend fun markAsRead(notificationId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = "${SupabaseConfig.restUrl}/$TABLE_NAME?id=eq.$notificationId"
            val updateJson = JSONObject().put("is_read", true)
            val body = updateJson.toString().toRequestBody(jsonMediaType)
            val requestBuilder = Request.Builder()
                .url(url)
                .patch(body)
            SupabaseConfig.getHeaders().forEach { (k, v) -> requestBuilder.addHeader(k, v) }
            val response = client.newCall(requestBuilder.build()).execute()
            response.use { resp ->
                resp.isSuccessful
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error marking notification as read: ${e.message}", e)
            false
        }
    }

    suspend fun markAllAsRead(studentId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = if (studentId.isNotBlank()) {
                "${SupabaseConfig.restUrl}/$TABLE_NAME?student_id=eq.$studentId&is_read=eq.false"
            } else {
                "${SupabaseConfig.restUrl}/$TABLE_NAME?is_read=eq.false"
            }
            val updateJson = JSONObject().put("is_read", true)
            val body = updateJson.toString().toRequestBody(jsonMediaType)
            val requestBuilder = Request.Builder()
                .url(url)
                .patch(body)
            SupabaseConfig.getHeaders().forEach { (k, v) -> requestBuilder.addHeader(k, v) }
            val response = client.newCall(requestBuilder.build()).execute()
            response.use { resp ->
                resp.isSuccessful
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error marking all notifications as read: ${e.message}", e)
            false
        }
    }

    suspend fun deleteNotification(notificationId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = "${SupabaseConfig.restUrl}/$TABLE_NAME?id=eq.$notificationId"
            val requestBuilder = Request.Builder()
                .url(url)
                .delete()
            SupabaseConfig.getHeaders().forEach { (k, v) -> requestBuilder.addHeader(k, v) }
            val response = client.newCall(requestBuilder.build()).execute()
            response.use { resp ->
                resp.isSuccessful
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting notification: ${e.message}", e)
            false
        }
    }
}

@Composable
fun AdminSendMessageDialog(
    studentName: String,
    studentId: String,
    onDismiss: () -> Unit,
    onMessageSent: (Boolean, String) -> Unit
) {
    var title by remember { mutableStateOf("Notice from PG Admin") }
    var message by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf("Admin Message") }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = { if (!isSending) onDismiss() },
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Message,
                contentDescription = "Send Message",
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "Send Message to $studentName",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isSending
                )

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message Content") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isSending
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Admin Message", "Payment Reminder", "Important Notice").forEach { type ->
                        FilterChip(
                            selected = (selectedType == type),
                            onClick = { selectedType = type },
                            label = { Text(type, fontSize = 11.sp) },
                            enabled = !isSending
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (message.isBlank()) return@Button
                    isSending = true
                    scope.launch {
                        val (success, responseMsg) = NotificationRepository.sendStudentNotification(
                            studentId = studentId,
                            title = title.trim().ifBlank { "Notification" },
                            message = message.trim(),
                            type = selectedType
                        )
                        isSending = false
                        onMessageSent(success, responseMsg)
                    }
                },
                enabled = !isSending && message.isNotBlank(),
                shape = RoundedCornerShape(10.dp)
            ) {
                if (isSending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Sending...")
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Send")
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isSending,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}
