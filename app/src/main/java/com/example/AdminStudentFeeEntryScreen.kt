package com.example

import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminStudentFeeEntryScreen(
    selectedStudent: Student,
    studentsList: MutableList<Student>,
    paymentVerificationsList: MutableList<PaymentVerification>,
    paymentHistoryList: MutableList<PaymentHistoryRecord>,
    incomeList: MutableList<IncomeRecord>,
    onBack: () -> Unit,
    showToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentStudent by remember(selectedStudent.id) { mutableStateOf(selectedStudent) }
    var isRefreshingStudent by remember(selectedStudent.id) { mutableStateOf(true) }

    // Fetch fresh student record from Supabase by unique student ID
    LaunchedEffect(selectedStudent.id) {
        isRefreshingStudent = true
        val remote = withContext(Dispatchers.IO) {
            runCatching { SupabaseRepository.fetchStudents() }.getOrNull()
                ?.firstOrNull { it.id.equals(selectedStudent.id, ignoreCase = true) }
        }
        if (remote != null) {
            currentStudent = remote
            val idx = studentsList.indexOfFirst { it.id.equals(remote.id, ignoreCase = true) }
            if (idx != -1) studentsList[idx] = remote
        }
        isRefreshingStudent = false
    }

    val initialCal = remember { getIndianOrLocalCalendar() }
    var selectedYear by remember { mutableIntStateOf(initialCal.get(Calendar.YEAR)) }
    var selectedMonthIdx by remember { mutableIntStateOf(initialCal.get(Calendar.MONTH)) }
    var selectedDay by remember { mutableIntStateOf(initialCal.get(Calendar.DAY_OF_MONTH)) }

    val selectedDateObj = remember(selectedYear, selectedMonthIdx, selectedDay) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonthIdx)
            set(Calendar.DAY_OF_MONTH, selectedDay)
        }.time
    }

    val displayDate = remember(selectedDateObj) {
        PaymentSyncHelper.formatDisplayDate(selectedDateObj)
    }
    val displayMonthName = remember(selectedDateObj) {
        SimpleDateFormat("MMMM", Locale.ENGLISH).format(selectedDateObj)
    }
    val displayYear = remember(selectedDateObj) {
        SimpleDateFormat("yyyy", Locale.ENGLISH).format(selectedDateObj)
    }
    val billingMonthYear = remember(selectedDateObj) {
        PaymentSyncHelper.formatMonthYear(selectedDateObj)
    }

    var selectedMethod by remember { mutableStateOf("UPI") }
    var amountText by remember(selectedStudent.id) {
        mutableStateOf(
            selectedStudent.monthlyFee.filter { it.isDigit() || it == '.' }
                .takeIf { it.isNotBlank() && (it.toDoubleOrNull() ?: 0.0) > 0.0 }
                .orEmpty()
        )
    }
    var amountError by remember { mutableStateOf<String?>(null) }

    var selectedScreenshotUri by remember { mutableStateOf<Uri?>(null) }
    var uploadError by remember { mutableStateOf<String?>(null) }
    var saveError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var saveStatusText by remember { mutableStateOf("") }

    // Detect if a record already exists for this exact student + selected month
    val existingHistoryForMonth = paymentHistoryList.firstOrNull { ph ->
        ph.studentId.equals(currentStudent.id, ignoreCase = true) &&
            ph.month.equals(billingMonthYear, ignoreCase = true)
    }
    val existingVerificationForMonth = paymentVerificationsList.firstOrNull { pv ->
        pv.studentId.equals(currentStudent.id, ignoreCase = true) &&
            pv.month.equals(billingMonthYear, ignoreCase = true) &&
            !pv.isDeletedByAdmin
    }
    val hasExistingPaidRecord = (existingHistoryForMonth?.status.equals("Paid", ignoreCase = true)) ||
        (existingVerificationForMonth?.status.equals("Approved", ignoreCase = true) ||
            existingVerificationForMonth?.status.equals("Paid", ignoreCase = true))

    val existingScreenshotUrl = existingVerificationForMonth?.screenshotUrl.orEmpty()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedScreenshotUri = uri
            uploadError = null
        }
    }

    BackHandler(enabled = !isSaving) {
        onBack()
    }

    val openDatePicker = {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                selectedYear = year
                selectedMonthIdx = month
                selectedDay = dayOfMonth
            },
            selectedYear,
            selectedMonthIdx,
            selectedDay
        ).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Add Fees", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "${currentStudent.name} • ID: ${currentStudent.id}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { if (!isSaving) onBack() },
                        modifier = Modifier.testTag("fee_entry_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // A. Student Information Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fee_entry_student_card")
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
                        Text(
                            "STUDENT INFORMATION",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (isRefreshingStudent) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                currentStudent.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "ID: ${currentStudent.id} • ${currentStudent.pgCategory.ifBlank { "PG" }}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    FeeInfoRow(label = "Student ID", value = currentStudent.id)
                    FeeInfoRow(
                        label = "PG / Hostel Name",
                        value = currentStudent.hostelName.ifBlank { "Not Assigned" }
                    )
                    FeeInfoRow(
                        label = "Room & Bed",
                        value = "Room ${currentStudent.room.ifBlank { "-" }} • ${currentStudent.bed.ifBlank { "-" }}"
                    )
                    FeeInfoRow(label = "Phone Number", value = currentStudent.phone.ifBlank { "-" })
                }
            }

            if (hasExistingPaidRecord) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "A paid record already exists for $billingMonthYear. Saving will update that record without creating a duplicate.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // B. Date Information Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "DATE INFORMATION",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DateBadgeBox(label = "Date", value = displayDate, modifier = Modifier.weight(1.3f))
                        DateBadgeBox(label = "Month", value = displayMonthName, modifier = Modifier.weight(1f))
                        DateBadgeBox(label = "Year", value = displayYear, modifier = Modifier.weight(0.75f))
                    }

                    OutlinedButton(
                        onClick = { if (!isSaving) openDatePicker() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("fee_entry_date_picker_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Change Payment Date", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // C. Payment Method Selection Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "PAYMENT METHOD *",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PaymentMethodChoiceCard(
                            label = "UPI",
                            subtitle = "GPay / PhonePe / Paytm",
                            icon = Icons.Rounded.AccountBalanceWallet,
                            selected = selectedMethod == "UPI",
                            onClick = { if (!isSaving) selectedMethod = "UPI" },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fee_method_upi")
                        )
                        PaymentMethodChoiceCard(
                            label = "Cash",
                            subtitle = "Paid at hostel office",
                            icon = Icons.Rounded.Payments,
                            selected = selectedMethod == "Cash",
                            onClick = { if (!isSaving) selectedMethod = "Cash" },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fee_method_cash")
                        )
                    }
                }
            }

            // D. Amount Entry Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "ENTER AMOUNT (₹) *",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { raw ->
                            val filtered = raw.filter { it.isDigit() || it == '.' }
                            if (filtered.count { it == '.' } <= 1) {
                                amountText = filtered
                                amountError = null
                                saveError = null
                            }
                        },
                        label = { Text("Fee Amount *") },
                        prefix = {
                            Text(
                                "₹ ",
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        },
                        placeholder = { Text("Enter amount e.g. 6000") },
                        isError = amountError != null,
                        supportingText = {
                            if (amountError != null) {
                                Text(amountError.orEmpty(), color = MaterialTheme.colorScheme.error)
                            } else {
                                val parsedPreview = PaymentSyncHelper.parseValidPositiveAmount(amountText)
                                Text(
                                    if (parsedPreview != null) {
                                        "Recording ₹${"%,.0f".format(parsedPreview)} for $billingMonthYear"
                                    } else {
                                        "Enter a valid positive amount in Indian Rupees (₹)."
                                    }
                                )
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fee_entry_amount_input")
                    )
                }
            }

            // E. Optional Payment Screenshot Upload Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                        Text(
                            "PAYMENT SCREENSHOT (OPTIONAL)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (selectedScreenshotUri != null) {
                            TextButton(
                                onClick = {
                                    if (!isSaving) {
                                        selectedScreenshotUri = null
                                        uploadError = null
                                    }
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("Remove", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                            }
                        }
                    }

                    val previewModel: Any? = selectedScreenshotUri ?: existingScreenshotUrl.takeIf { it.isNotBlank() }
                    if (previewModel != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        ) {
                            AsyncImage(
                                model = previewModel,
                                contentDescription = "Payment screenshot preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Text(
                            text = if (selectedScreenshotUri != null) {
                                "New screenshot ready to upload on save."
                            } else {
                                "Existing screenshot attached for $billingMonthYear."
                            },
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Rounded.Image,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "No screenshot selected. You can save without one.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            if (!isSaving) {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("fee_entry_upload_screenshot_button")
                    ) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (selectedScreenshotUri != null) "Change Payment Screenshot" else "Upload Payment Screenshot",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (uploadError != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Screenshot upload failed: $uploadError",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }

            if (saveError != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = saveError.orEmpty(),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // F. Save Button
            Button(
                onClick = {
                    if (isSaving) return@Button
                    val parsedAmount = PaymentSyncHelper.parseValidPositiveAmount(amountText)
                    if (parsedAmount == null) {
                        amountError = "Please enter a valid positive amount greater than ₹0."
                        return@Button
                    }

                    amountError = null
                    uploadError = null
                    saveError = null
                    isSaving = true

                    scope.launch {
                        // 1. Optional Cloudinary screenshot upload via Edge Function
                        var uploadedScreenshotUrl = ""
                        val localUri = selectedScreenshotUri
                        if (localUri != null) {
                            saveStatusText = "Uploading screenshot..."
                            val (url, err) = withContext(Dispatchers.IO) {
                                SupabaseRepository.uploadPaymentScreenshotResult(
                                    context = context,
                                    uriStr = localUri.toString(),
                                    studentId = currentStudent.id,
                                    paymentMonth = billingMonthYear
                                )
                            }
                            if (err != null || url.isBlank()) {
                                isSaving = false
                                saveStatusText = ""
                                uploadError = err ?: "Unable to upload screenshot. Please try again or remove it."
                                showToast("Screenshot upload failed")
                                return@launch
                            }
                            uploadedScreenshotUrl = url
                        }

                        // 2. Save payment record to Supabase (verifications, history, income, student status)
                        saveStatusText = "Saving payment to Supabase..."
                        val result = SupabaseRepository.recordAdminStudentFee(
                            student = currentStudent,
                            amount = parsedAmount,
                            paymentMethod = selectedMethod,
                            paymentDateDisplay = displayDate,
                            paymentMonth = billingMonthYear,
                            screenshotUrl = uploadedScreenshotUrl,
                            existingVerifications = paymentVerificationsList.toList(),
                            existingHistory = paymentHistoryList.toList(),
                            existingIncome = incomeList.toList()
                        )

                        if (!result.success) {
                            isSaving = false
                            saveStatusText = ""
                            saveError = "Database save failed: ${result.errorMessage}"
                            showToast("Failed to save payment")
                            return@launch
                        }

                        // 3. Re-fetch live lists from Supabase to guarantee Admin & Student portals stay synchronized
                        saveStatusText = "Refreshing records..."
                        withContext(Dispatchers.IO) {
                            val freshPv = runCatching { SupabaseRepository.fetchPaymentVerifications() }.getOrNull()
                            val freshPh = runCatching { SupabaseRepository.fetchPaymentHistory() }.getOrNull()
                            val freshInc = runCatching { SupabaseRepository.fetchIncomeRecords() }.getOrNull()
                            val freshStudents = runCatching { SupabaseRepository.fetchStudents() }.getOrNull()

                            withContext(Dispatchers.Main) {
                                if (freshPv != null) {
                                    paymentVerificationsList.clear()
                                    paymentVerificationsList.addAll(freshPv)
                                } else result.verification?.let { pv ->
                                    val idx = paymentVerificationsList.indexOfFirst { it.id == pv.id }
                                    if (idx != -1) paymentVerificationsList[idx] = pv else paymentVerificationsList.add(0, pv)
                                }

                                if (freshPh != null) {
                                    paymentHistoryList.clear()
                                    paymentHistoryList.addAll(freshPh)
                                } else result.historyRecord?.let { ph ->
                                    val idx = paymentHistoryList.indexOfFirst { it.id == ph.id }
                                    if (idx != -1) paymentHistoryList[idx] = ph else paymentHistoryList.add(0, ph)
                                }

                                if (freshInc != null) {
                                    incomeList.clear()
                                    incomeList.addAll(freshInc)
                                } else result.incomeRecord?.let { inc ->
                                    val idx = incomeList.indexOfFirst { it.id == inc.id }
                                    if (idx != -1) incomeList[idx] = inc else incomeList.add(0, inc)
                                }

                                if (freshStudents != null && freshStudents.isNotEmpty()) {
                                    freshStudents.forEach { remote ->
                                        val idx = studentsList.indexOfFirst { it.id.equals(remote.id, ignoreCase = true) }
                                        if (idx != -1) studentsList[idx] = remote else studentsList.add(remote)
                                    }
                                } else {
                                    val currentMonthLabel = PaymentSyncHelper.formatMonthYear(Calendar.getInstance().time)
                                    if (billingMonthYear.equals(currentMonthLabel, ignoreCase = true)) {
                                        val idx = studentsList.indexOfFirst { it.id.equals(currentStudent.id, ignoreCase = true) }
                                        if (idx != -1) studentsList[idx] = studentsList[idx].copy(status = "Paid")
                                    }
                                }
                            }
                        }

                        isSaving = false
                        saveStatusText = ""
                        showToast(
                            "Fee saved! ₹${"%,.0f".format(parsedAmount)} ($selectedMethod) marked Paid for ${currentStudent.name} • Receipt #${result.receiptNo}"
                        )
                        onBack()
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF14824C)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("fee_entry_save_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        saveStatusText.ifBlank { "Saving..." },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                } else {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Save Fee Payment",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FeeInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun DateBadgeBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun PaymentMethodChoiceCard(
    label: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = label,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
