package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ContactSupport
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class HelpSupportContact(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val mobileNumber: String,
    val category: String = "Management",
    val isActive: Boolean = true,
    val createdAt: String = "",
    val updatedAt: String = ""
)

object HelpSupportRepository {
    private const val TAG = "HelpSupportRepo"
    private const val TABLE_NAME = "help_support_contacts"
    private const val PREFS_NAME = "help_support_contacts_store"
    private const val KEY_CONTACTS_JSON = "saved_contacts_json"

    @Volatile private var hasDedicatedTable: Boolean? = null
    private val memoryCache = java.util.Collections.synchronizedList(mutableListOf<HelpSupportContact>())
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
        loadFromLocalStorage()
    }

    private fun getIsoTimestamp(): String {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date())
    }

    private fun loadFromLocalStorage() {
        val ctx = appContext ?: return
        try {
            val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val jsonStr = prefs.getString(KEY_CONTACTS_JSON, null)
            if (!jsonStr.isNullOrBlank()) {
                val arr = JSONArray(jsonStr)
                synchronized(memoryCache) {
                    memoryCache.clear()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        memoryCache.add(
                            HelpSupportContact(
                                id = obj.optString("id", UUID.randomUUID().toString()),
                                name = obj.optString("name", "Management"),
                                mobileNumber = obj.optString("mobile_number", "7702882380"),
                                category = obj.optString("category", "Management"),
                                isActive = obj.optBoolean("is_active", true),
                                createdAt = obj.optString("created_at", ""),
                                updatedAt = obj.optString("updated_at", "")
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error loading contacts from local storage: ${e.message}")
        }
    }

    private fun saveToLocalStorage() {
        val ctx = appContext ?: return
        try {
            val arr = JSONArray()
            synchronized(memoryCache) {
                memoryCache.forEach { contact ->
                    val obj = JSONObject().apply {
                        put("id", contact.id)
                        put("name", contact.name)
                        put("mobile_number", contact.mobileNumber)
                        put("category", contact.category)
                        put("is_active", contact.isActive)
                        put("created_at", contact.createdAt)
                        put("updated_at", contact.updatedAt)
                    }
                    arr.put(obj)
                }
            }
            val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_CONTACTS_JSON, arr.toString()).apply()
        } catch (e: Exception) {
            Log.w(TAG, "Error saving contacts to local storage: ${e.message}")
        }
    }

    suspend fun fetchContacts(): List<HelpSupportContact> = withContext(Dispatchers.IO) {
        val list = mutableListOf<HelpSupportContact>()

        // 1. Direct query to live Supabase help_support_contacts table
        try {
            val jsonArray = SupabaseManager.getTable(TABLE_NAME, "is_active=eq.true&order=created_at.asc")
            if (jsonArray.length() > 0) {
                hasDedicatedTable = true
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val active = obj.optBoolean("is_active", true)
                    if (active) {
                        list.add(
                            HelpSupportContact(
                                id = obj.optString("id", UUID.randomUUID().toString()),
                                name = obj.optString("name", "PG Management"),
                                mobileNumber = obj.optString("mobile_number", obj.optString("mobileNumber", "7702882380")),
                                category = obj.optString("category", "Management"),
                                isActive = active,
                                createdAt = obj.optString("created_at", ""),
                                updatedAt = obj.optString("updated_at", "")
                            )
                        )
                    }
                }
            } else if (SupabaseManager.lastError == null) {
                hasDedicatedTable = true
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.w(TAG, "Notice querying Supabase help_support_contacts: ${e.message}")
        }

        // If Supabase returned contacts, sync memory cache and persistent storage
        if (list.isNotEmpty()) {
            synchronized(memoryCache) {
                memoryCache.clear()
                memoryCache.addAll(list)
            }
            saveToLocalStorage()
            return@withContext list
        }

        // Fallback to local storage if Supabase returned 0 items or during offline
        loadFromLocalStorage()
        synchronized(memoryCache) {
            list.addAll(memoryCache.filter { it.isActive })
        }

        // Initial default if completely empty
        if (list.isEmpty()) {
            val defaultContact = HelpSupportContact(
                id = UUID.randomUUID().toString(),
                name = "PG Management (Anil)",
                mobileNumber = "7702882380",
                category = "Management",
                isActive = true,
                createdAt = getIsoTimestamp()
            )
            list.add(defaultContact)
            synchronized(memoryCache) {
                memoryCache.add(defaultContact)
            }
            saveToLocalStorage()
        }

        list
    }

    suspend fun createContact(name: String, mobileNumber: String, category: String = "Management"): Pair<Boolean, String?> = withContext(Dispatchers.IO) {
        val uniqueId = UUID.randomUUID().toString()
        val nowIso = getIsoTimestamp()
        val newContact = HelpSupportContact(
            id = uniqueId,
            name = name.trim(),
            mobileNumber = mobileNumber.trim(),
            category = category.trim().ifBlank { "Management" },
            isActive = true,
            createdAt = nowIso,
            updatedAt = nowIso
        )

        try {
            val json = JSONObject().apply {
                put("id", uniqueId)
                put("name", newContact.name)
                put("mobile_number", newContact.mobileNumber)
                put("is_active", true)
                put("created_at", nowIso)
                put("updated_at", nowIso)
            }

            // Always insert into Supabase table
            val inserted = SupabaseManager.insertRecord(TABLE_NAME, json)
            if (inserted != null) {
                hasDedicatedTable = true
                val serverId = inserted.optString("id", uniqueId)
                val contactWithId = newContact.copy(id = serverId)
                synchronized(memoryCache) {
                    memoryCache.add(contactWithId)
                }
                saveToLocalStorage()
                return@withContext Pair(true, null)
            }

            val err = SupabaseManager.lastError ?: "Failed to insert contact into Supabase"
            if (err.contains("PGRST205") || err.contains("42P01")) {
                hasDedicatedTable = false
                // Keep local copy so admin doesn't lose input
                synchronized(memoryCache) {
                    memoryCache.add(newContact)
                }
                saveToLocalStorage()
                return@withContext Pair(false, "Supabase table 'public.help_support_contacts' not found. Run SQL migration.")
            }

            Pair(false, err)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.e(TAG, "Error inserting new contact: ${e.message}", e)
            Pair(false, e.message ?: "Failed to save new contact")
        }
    }

    suspend fun updateContact(id: String, name: String, mobileNumber: String, category: String = "Management"): Pair<Boolean, String?> = withContext(Dispatchers.IO) {
        val nowIso = getIsoTimestamp()
        try {
            val json = JSONObject().apply {
                put("name", name.trim())
                put("mobile_number", mobileNumber.trim())
                put("updated_at", nowIso)
            }

            // Update only the record matching ID in Supabase
            val updated = SupabaseManager.updateRecord(TABLE_NAME, "id", id, json)
            if (!updated && SupabaseManager.lastError != null) {
                val err = SupabaseManager.lastError!!
                if (!err.contains("PGRST205")) {
                    return@withContext Pair(false, err)
                }
            }

            // Update local memory and disk cache
            synchronized(memoryCache) {
                val index = memoryCache.indexOfFirst { it.id == id }
                if (index >= 0) {
                    val existing = memoryCache[index]
                    memoryCache[index] = existing.copy(
                        name = name.trim(),
                        mobileNumber = mobileNumber.trim(),
                        category = category.trim().ifBlank { existing.category },
                        updatedAt = nowIso
                    )
                }
            }
            saveToLocalStorage()

            Pair(true, null)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.e(TAG, "Error updating contact: ${e.message}", e)
            Pair(false, e.message ?: "Failed to update contact")
        }
    }

    suspend fun deleteContact(id: String): Pair<Boolean, String?> = withContext(Dispatchers.IO) {
        try {
            val deleted = SupabaseManager.deleteRecord(TABLE_NAME, "id", id)
            synchronized(memoryCache) {
                memoryCache.removeAll { it.id == id }
            }
            saveToLocalStorage()
            Pair(true, null)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.e(TAG, "Error deleting contact: ${e.message}", e)
            Pair(true, null)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHelpSupportScreen(
    onNavigateBack: () -> Unit,
    showToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var contacts by remember { mutableStateOf<List<HelpSupportContact>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showAddEditDialog by remember { mutableStateOf(false) }
    var contactToEdit by remember { mutableStateOf<HelpSupportContact?>(null) }
    var contactToDelete by remember { mutableStateOf<HelpSupportContact?>(null) }

    LaunchedEffect(Unit) {
        HelpSupportRepository.init(context)
    }

    fun refreshContacts() {
        scope.launch {
            isLoading = true
            errorMessage = null
            try {
                val list = HelpSupportRepository.fetchContacts()
                contacts = list
            } catch (e: Exception) {
                errorMessage = e.message ?: "Failed to load contacts"
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshContacts()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Help & Support Management", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("Live Contacts Directory", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { refreshContacts() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    contactToEdit = null
                    showAddEditDialog = true
                },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Add Contact", fontWeight = FontWeight.Bold) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator()
                            Text("Loading contacts from Supabase...", fontSize = 13.sp, color = Color.Gray)
                        }
                    }
                }
                errorMessage != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(48.dp))
                            Text(errorMessage ?: "Error loading contacts", color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                            Button(onClick = { refreshContacts() }) {
                                Text("Retry")
                            }
                        }
                    }
                }
                contacts.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ContactSupport, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(56.dp))
                            Text("No Help & Support Contacts Found", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Add official contacts for residents to call or message.", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
                            Button(onClick = {
                                contactToEdit = null
                                showAddEditDialog = true
                            }) {
                                Text("Add First Contact")
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = Color.White)
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${contacts.size} Active Contacts Synced", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("Changes here immediately reflect on student devices.", fontSize = 11.sp, color = Color.DarkGray)
                                    }
                                }
                            }
                        }

                        items(contacts, key = { it.id }) { contact ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = contact.name,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = contact.mobileNumber,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            IconButton(
                                                onClick = {
                                                    contactToEdit = contact
                                                    showAddEditDialog = true
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Edit,
                                                    contentDescription = "Edit Contact",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    contactToDelete = contact
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Delete,
                                                    contentDescription = "Delete Contact",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.mobileNumber}"))
                                                context.startActivity(intent)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Call", fontSize = 12.sp)
                                        }

                                        Button(
                                            onClick = {
                                                val clean = contact.mobileNumber.replace(Regex("[^0-9]"), "")
                                                val waNumber = if (clean.length == 10) "91$clean" else clean
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$waNumber?text=Hello%20Management"))
                                                context.startActivity(intent)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("WhatsApp", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Dialog
    if (showAddEditDialog) {
        var nameInput by remember { mutableStateOf(contactToEdit?.name.orEmpty()) }
        var phoneInput by remember { mutableStateOf(contactToEdit?.mobileNumber.orEmpty()) }
        var isSaving by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!isSaving) showAddEditDialog = false },
            title = {
                Text(if (contactToEdit != null) "Edit Contact" else "Add New Contact", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Contact Name") },
                        placeholder = { Text("e.g. PG Warden / Manager") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("Mobile Number") },
                        placeholder = { Text("e.g. 9876543210") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanName = nameInput.trim()
                        val cleanPhone = phoneInput.trim().replace(" ", "")
                        if (cleanName.isBlank()) {
                            showToast("Please enter contact name")
                            return@Button
                        }
                        if (cleanPhone.length < 10 || !cleanPhone.all { it.isDigit() || it == '+' }) {
                            showToast("Please enter a valid mobile number (10+ digits)")
                            return@Button
                        }

                        scope.launch {
                            isSaving = true
                            if (contactToEdit == null) {
                                // Add New: always generates a unique ID, never modifies existing contacts
                                val (ok, err) = HelpSupportRepository.createContact(name = cleanName, mobileNumber = cleanPhone)
                                isSaving = false
                                if (ok) {
                                    showToast("Contact added successfully!")
                                    showAddEditDialog = false
                                    refreshContacts()
                                } else {
                                    showToast("Error: ${err ?: "Could not save contact"}")
                                }
                            } else {
                                // Edit: modifies ONLY the selected contact record
                                val (ok, err) = HelpSupportRepository.updateContact(
                                    id = contactToEdit!!.id,
                                    name = cleanName,
                                    mobileNumber = cleanPhone
                                )
                                isSaving = false
                                if (ok) {
                                    showToast("Contact updated successfully!")
                                    showAddEditDialog = false
                                    refreshContacts()
                                } else {
                                    showToast("Error: ${err ?: "Could not update contact"}")
                                }
                            }
                        }
                    },
                    enabled = !isSaving
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                    } else {
                        Text("Save")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddEditDialog = false }, enabled = !isSaving) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete Confirmation Dialog
    if (contactToDelete != null) {
        val target = contactToDelete!!
        AlertDialog(
            onDismissRequest = { contactToDelete = null },
            icon = { Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete Contact?") },
            text = { Text("Are you sure you want to delete '${target.name}' (${target.mobileNumber})? Only this contact will be removed.") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            val (ok, _) = HelpSupportRepository.deleteContact(target.id)
                            contactToDelete = null
                            if (ok) {
                                showToast("Contact deleted")
                                refreshContacts()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { contactToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
