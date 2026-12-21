package com.example

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * PaymentScreen Composable
 * A professional Material 3 screen that displays student details, monthly fee info,
 * payment workflow timeline, UPI / Cash payment options, proof upload, and payment history using live Supabase data.
 */
private fun Double.ifZero(defaultVal: Double): Double = if (this <= 0.0) defaultVal else this

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
  currentStudent: Student? = null,
  incomeList: List<IncomeRecord> = emptyList(),
  paymentHistoryList: List<PaymentHistoryRecord> = emptyList(),
  paymentSettings: PaymentSettings = PaymentSettings(),
  paymentVerificationsList: List<PaymentVerification> = emptyList(),
  notificationsList: MutableList<StudentNotification>? = null,
  showToast: (String) -> Unit = {}
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val clipboardManager = LocalClipboardManager.current

  val currentMonth = remember {
    val cal = getIndianOrLocalCalendar()
    java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.ENGLISH).apply {
      timeZone = cal.timeZone
    }.format(cal.time)
  }
  val currentDateStr = remember {
    val cal = getIndianOrLocalCalendar()
    java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH).apply {
      timeZone = cal.timeZone
    }.format(cal.time)
  }

  // Calculate dynamic due date for current student
  val dueDayNumber = remember(currentStudent?.feeDueDate) {
    val raw = currentStudent?.feeDueDate.orEmpty().trim()
    val digits = raw.filter { it.isDigit() }
    val day = digits.toIntOrNull() ?: 5
    day.coerceIn(1, 28)
  }

  val formattedDueDateStr = remember(dueDayNumber) {
    val cal = getIndianOrLocalCalendar()
    val year = cal.get(java.util.Calendar.YEAR)
    val monthName = java.text.SimpleDateFormat("MMMM", java.util.Locale.ENGLISH).format(cal.time)
    val dayPadded = String.format(java.util.Locale.ENGLISH, "%02d", dueDayNumber)
    "$dayPadded $monthName $year"
  }

  val isReminderActive = remember(dueDayNumber) {
    val cal = getIndianOrLocalCalendar()
    val todayDay = cal.get(java.util.Calendar.DAY_OF_MONTH)
    todayDay >= (dueDayNumber - 5) && todayDay <= dueDayNumber
  }

  val isDateOverdue = remember(dueDayNumber) {
    val cal = getIndianOrLocalCalendar()
    val todayDay = cal.get(java.util.Calendar.DAY_OF_MONTH)
    todayDay > dueDayNumber
  }

  val cleanPhone = currentStudent?.phone?.replace(" ", "")?.replace("+91", "").orEmpty()

  // Find verification, history, and income strictly belonging to this student
  val studentVerifications = paymentVerificationsList.filter {
    currentStudent != null &&
      !it.isDeletedByAdmin &&
      !it.remarks.contains("[HIDDEN_BY_ADMIN]", ignoreCase = true) &&
      PaymentSyncHelper.matchesStudentStrict(
        currentStudent.id, currentStudent.name, currentStudent.phone,
        it.studentId, it.studentName, it.studentMobile
      )
  }

  val currentMonthVerification = studentVerifications.firstOrNull { it.month.equals(currentMonth, ignoreCase = true) }
  val latestVerification = currentMonthVerification ?: studentVerifications.maxByOrNull { it.id }

  val currentMonthHistory = paymentHistoryList.firstOrNull { ph ->
    currentStudent != null &&
      PaymentSyncHelper.matchesStudentStrict(
        currentStudent.id, currentStudent.name, currentStudent.phone,
        ph.studentId, ph.studentName
      ) &&
      ph.month.equals(currentMonth, ignoreCase = true) &&
      (ph.status.equals("Paid", ignoreCase = true) || ph.status.equals("Approved", ignoreCase = true))
  }

  val currentMonthIncome = incomeList.firstOrNull { inc ->
    currentStudent != null &&
      PaymentSyncHelper.matchesStudentStrict(
        currentStudent.id, currentStudent.name, currentStudent.phone,
        inc.studentId, inc.studentName, inc.studentMobile
      ) &&
      PaymentSyncHelper.isSameMonth(inc.month, inc.date, currentMonth) &&
      (inc.status.equals("Paid", ignoreCase = true) || inc.status.equals("Approved", ignoreCase = true))
  }

  val rawFeeVal = (currentStudent?.monthlyFee?.replace(",", "")?.toDoubleOrNull() ?: 6000.0).let { if (it <= 0) 6000.0 else it }

  // Sum all APPROVED payments for this student and current month
  val approvedVerificationsSum = studentVerifications.filter {
    it.month.equals(currentMonth, ignoreCase = true) &&
    (it.status.equals("Approved", ignoreCase = true) || it.status.equals("Paid", ignoreCase = true))
  }.sumOf { it.amount }

  val approvedIncomeSum = incomeList.filter { inc ->
    currentStudent != null &&
      PaymentSyncHelper.matchesStudentStrict(
        currentStudent.id, currentStudent.name, currentStudent.phone,
        inc.studentId, inc.studentName, inc.studentMobile
      ) &&
      PaymentSyncHelper.isSameMonth(inc.month, inc.date, currentMonth) &&
      (inc.status.equals("Paid", ignoreCase = true) || inc.status.equals("Approved", ignoreCase = true))
  }.sumOf { it.amount }

  val approvedHistorySum = paymentHistoryList.filter { ph ->
    currentStudent != null &&
      PaymentSyncHelper.matchesStudentStrict(
        currentStudent.id, currentStudent.name, currentStudent.phone,
        ph.studentId, ph.studentName
      ) &&
      ph.month.equals(currentMonth, ignoreCase = true) &&
      (ph.status.equals("Paid", ignoreCase = true) || ph.status.equals("Approved", ignoreCase = true))
  }.sumOf { it.amount }

  val rawApprovedSum = maxOf(approvedVerificationsSum, maxOf(approvedIncomeSum, approvedHistorySum))
  val approvedTotalSum = rawApprovedSum.coerceAtMost(rawFeeVal)
  val remainingPayableAmount = (rawFeeVal - approvedTotalSum).coerceAtLeast(0.0)

  val hasExplicitPaidStatus = currentMonthHistory != null ||
    currentMonthIncome != null ||
    currentMonthVerification?.status.equals("Approved", ignoreCase = true) ||
    currentMonthVerification?.status.equals("Paid", ignoreCase = true)

  val isPaid = approvedTotalSum >= rawFeeVal || hasExplicitPaidStatus
  val isPartiallyPaid = !isPaid && approvedTotalSum > 0 && approvedTotalSum < rawFeeVal

  val resolvedPaidAmount = when {
    currentMonthHistory != null && currentMonthHistory.amount > 0 -> currentMonthHistory.amount
    currentMonthVerification != null && (currentMonthVerification.status.equals("Approved", ignoreCase = true) || currentMonthVerification.status.equals("Paid", ignoreCase = true)) && currentMonthVerification.amount > 0 -> currentMonthVerification.amount
    currentMonthIncome != null && currentMonthIncome.amount > 0 -> currentMonthIncome.amount
    else -> rawApprovedSum.ifZero(rawFeeVal)
  }
  val resolvedPaidMethod = sequenceOf(
    currentMonthHistory?.paymentMethod,
    currentMonthVerification?.paymentMethod,
    currentMonthIncome?.paymentMode
  ).firstOrNull { !it.isNullOrBlank() }.orEmpty().ifBlank { "UPI" }
  val resolvedPaidDate = sequenceOf(
    currentMonthHistory?.approvalDate,
    currentMonthVerification?.uploadDate,
    currentMonthVerification?.approvalDate,
    currentMonthIncome?.date
  ).firstOrNull { !it.isNullOrBlank() }.orEmpty().ifBlank { currentDateStr }
  val resolvedReceiptNo = sequenceOf(
    currentMonthHistory?.receiptNumber,
    currentMonthVerification?.receiptNo,
    currentMonthIncome?.receiptNo
  ).firstOrNull { !it.isNullOrBlank() }.orEmpty()

  var selectedPaymentMethod by remember { mutableStateOf(latestVerification?.paymentMethod?.ifBlank { "UPI" } ?: "UPI") }
  var showUploadProofDialog by remember { mutableStateOf(false) }
  var showCashInstructionsDialog by remember { mutableStateOf(false) }
  var showFullScreenshotDialog by remember { mutableStateOf(false) }
  var showDeleteConfirmDialog by remember { mutableStateOf(false) }
  var selectedReceipt by remember { mutableStateOf<IncomeRecord?>(null) }
  var hasRedirectedUpi by remember { mutableStateOf(false) }
  var isUploadingProof by remember { mutableStateOf(false) }
  var showHelpSupportDialog by remember { mutableStateOf(false) }

  // Payment Status Resolution
  val paymentStatus = when {
    isPaid -> "Paid"
    isPartiallyPaid -> "Partially Paid"
    currentMonthVerification?.status == "Pending Verification" || currentMonthVerification?.status == "Pending" -> "Pending Verification"
    currentMonthVerification?.status == "Awaiting Cash Payment" -> "Awaiting Cash Payment"
    currentMonthVerification?.status == "Rejected" -> "Rejected"
    isDateOverdue || currentMonthVerification?.status == "Overdue" -> "Overdue"
    else -> "Payment Required"
  }

  val isPendingVerification = paymentStatus == "Pending Verification"
  val isAwaitingCash = paymentStatus == "Awaiting Cash Payment"
  val isRejected = paymentStatus == "Rejected"
  val isOverdue = paymentStatus == "Overdue"

  val monthlyFeeAmount = if (isPaid) "0" else String.format(java.util.Locale.US, "%,.0f", if (remainingPayableAmount > 0) remainingPayableAmount else rawFeeVal)

  // Help & Support Dialog connected with real Supabase contacts
  if (showHelpSupportDialog) {
    HelpAndEmergencySupportDialog(
      supportInfo = SupportInfo(
        contactName = "Hostel Administration & Warden",
        phoneNumber = paymentSettings.supportPhone.ifBlank { paymentSettings.phoneNumber.ifBlank { "7702882380" } },
        whatsappNumber = paymentSettings.supportPhone.ifBlank { paymentSettings.phoneNumber.ifBlank { "7702882380" } }
      ),
      onDismiss = { showHelpSupportDialog = false },
      showToast = showToast
    )
  }

  // Receipt Dialog
  if (selectedReceipt != null) {
    PaymentReceiptDialog(
      incomeRecord = selectedReceipt!!,
      onDismiss = { selectedReceipt = null },
      showToast = showToast
    )
  }

  // Cash Payment Instructions Confirmation Modal
  if (showCashInstructionsDialog) {
    AlertDialog(
      onDismissRequest = { showCashInstructionsDialog = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("💵", fontSize = 20.sp)
          Text("Cash Payment Instructions", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Please visit the hostel office. Pay your hostel fee directly to the Admin.", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
          Text("Fee Amount: ₹$monthlyFeeAmount for $currentMonth", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          Text("After paying cash at the office, wait for Admin verification. Your payment status will automatically update to Paid.", fontSize = 12.sp, color = Color.Gray)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            showCashInstructionsDialog = false
            scope.launch {
              val newPv = PaymentVerification(
                id = latestVerification?.id ?: "PV_${System.currentTimeMillis()}",
                studentId = currentStudent?.id ?: "S100",
                studentName = currentStudent?.name ?: "Student",
                studentMobile = currentStudent?.phone ?: "",
                roomNo = currentStudent?.room ?: "102",
                bedNo = currentStudent?.bed ?: "Bed 1",
                pgCategory = currentStudent?.pgCategory ?: "Boys PG",
                month = currentMonth,
                amount = rawFeeVal,
                utrNumber = "CASH_REQ",
                screenshotUrl = "",
                remarks = "Cash payment requested by student at office",
                paymentMethod = "Cash",
                status = "Awaiting Cash Payment",
                uploadDate = currentDateStr
              )

              val (saveSuccess, saveError) = withContext(Dispatchers.IO) {
                val res = SupabaseRepository.savePaymentVerificationResult(newPv)
                if (res.first) {
                  val notif = StudentNotification(
                    id = "NOTIF_${System.currentTimeMillis()}",
                    category = "Cash Payment Request",
                    title = "Cash Payment Requested 💵",
                    message = "Your cash payment request of ₹${rawFeeVal.toInt()} for $currentMonth has been recorded and is awaiting admin collection.",
                    dateTime = currentDateStr,
                    isRead = false,
                    studentId = currentStudent?.id ?: ""
                  )
                  SupabaseRepository.saveNotification(notif, currentStudent?.id ?: "")
                }
                res
              }

              if (!saveSuccess) {
                showToast("❌ Cash request failed: $saveError")
                return@launch
              }

              if (paymentVerificationsList is MutableList<PaymentVerification>) {
                val idx = paymentVerificationsList.indexOfFirst { it.id == newPv.id }
                if (idx != -1) {
                  paymentVerificationsList[idx] = newPv
                } else {
                  paymentVerificationsList.add(0, newPv)
                }
              }

              showToast("✅ Cash payment request submitted! Please pay ₹$monthlyFeeAmount at the hostel office.")
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF14824C)),
          shape = RoundedCornerShape(10.dp)
        ) {
          Text("I Will Pay Cash", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showCashInstructionsDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }

  // Full Screenshot Viewer Dialog
  if (showFullScreenshotDialog) {
    AlertDialog(
      onDismissRequest = { showFullScreenshotDialog = false },
      title = { Text("Payment Proof Screenshot", fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          if (latestVerification?.screenshotUrl?.isNotBlank() == true) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(460.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black)
            ) {
              ZoomableImage(
                url = latestVerification.screenshotUrl,
                modifier = Modifier.fillMaxSize()
              )
            }
            Text("💡 Pinch to zoom • Double-tap to enlarge", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            Text("UTR Number: ${latestVerification.utrNumber.ifBlank { "N/A" }}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("Uploaded: ${latestVerification.uploadDate}", fontSize = 11.sp, color = Color.Gray)
            Text("Status: ${latestVerification.status}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isPaid) Color(0xFF2E7D32) else Color(0xFFE65100))
          } else {
            Text("No payment proof uploaded.", fontSize = 14.sp, color = Color.Gray)
          }
        }
      },
      confirmButton = {
        Button(onClick = { showFullScreenshotDialog = false }) {
          Text("Close")
        }
      }
    )
  }

  // Delete Screenshot Confirmation Dialog
  if (showDeleteConfirmDialog && latestVerification != null) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirmDialog = false },
      title = { Text("Delete Payment Proof?", fontWeight = FontWeight.Bold) },
      text = { Text("Are you sure you want to delete this payment proof?", fontSize = 13.sp) },
      confirmButton = {
        Button(
          onClick = {
            scope.launch {
              withContext(Dispatchers.IO) {
                SupabaseRepository.deletePaymentVerification(latestVerification.id)
              }
              if (paymentVerificationsList is MutableList<PaymentVerification>) {
                paymentVerificationsList.removeAll { it.id == latestVerification.id }
              }
              showDeleteConfirmDialog = false
              showToast("Payment proof deleted. You can submit a new payment.")
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
          Text("Delete Submission")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteConfirmDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }

  // Upload Payment Proof Dialog
  if (showUploadProofDialog) {
    UploadPaymentProofDialog(
      currentStudent = currentStudent,
      monthlyFeeAmount = monthlyFeeAmount,
      rawFeeVal = rawFeeVal,
      paymentSettings = paymentSettings,
      initialUtr = "",
      initialScreenshot = "",
      initialRemarks = "",
      month = currentMonth,
      onDismiss = { showUploadProofDialog = false },
      onSubmitProof = { utr, rawScreenshot, remarks ->
        scope.launch {
          isUploadingProof = true
          val isDuplicate = paymentVerificationsList.any {
            it.id != latestVerification?.id && it.utrNumber.isNotBlank() && it.utrNumber.equals(utr.trim(), ignoreCase = true)
          }
          if (isDuplicate) {
            showToast("This UTR number has already been submitted.")
            isUploadingProof = false
            return@launch
          }

          val (uploadedUrl, uploadError) = withContext(Dispatchers.IO) {
            SupabaseRepository.uploadPaymentScreenshotResult(
              context = context,
              uriStr = rawScreenshot,
              studentId = currentStudent?.id.orEmpty(),
              paymentMonth = currentMonth
            )
          }

          if (rawScreenshot.isNotBlank() && uploadError != null) {
            isUploadingProof = false
            showToast("❌ Image upload failed: $uploadError")
            return@launch
          }

          val existingPending = studentVerifications.firstOrNull {
            it.month.equals(currentMonth, ignoreCase = true) &&
            (it.status == "Pending Verification" || it.status == "Pending")
          }
          val newPv = PaymentVerification(
            id = existingPending?.id ?: latestVerification?.id ?: "PV_${System.currentTimeMillis()}",
            studentId = currentStudent?.id ?: "S100",
            studentName = currentStudent?.name ?: "Student",
            studentMobile = currentStudent?.phone ?: "",
            roomNo = currentStudent?.room ?: "102",
            bedNo = currentStudent?.bed ?: "Bed 1",
            pgCategory = currentStudent?.pgCategory ?: "Boys PG",
            month = currentMonth,
            amount = rawFeeVal,
            utrNumber = utr.trim(),
            screenshotUrl = uploadedUrl,
            remarks = remarks.trim(),
            paymentMethod = "UPI",
            status = "Pending Verification",
            uploadDate = currentDateStr
          )

          val (saveSuccess, saveError) = withContext(Dispatchers.IO) {
            val res = SupabaseRepository.savePaymentVerificationResult(newPv)
            if (res.first) {
              val notif = StudentNotification(
                id = "NOTIF_${System.currentTimeMillis()}",
                category = "Payment Verification Request",
                title = "Payment Proof Submitted 💳",
                message = "Your payment submission of ₹${rawFeeVal.toInt()} for $currentMonth is received and currently pending admin verification.",
                dateTime = currentDateStr,
                isRead = false,
                studentId = currentStudent?.id ?: ""
              )
              SupabaseRepository.saveNotification(notif, currentStudent?.id ?: "")
            }
            res
          }

          if (!saveSuccess) {
            isUploadingProof = false
            showToast("❌ Submission failed: $saveError")
            return@launch
          }

          if (paymentVerificationsList is MutableList<PaymentVerification>) {
            val idx = paymentVerificationsList.indexOfFirst { it.id == newPv.id }
            if (idx != -1) {
              paymentVerificationsList[idx] = newPv
            } else {
              paymentVerificationsList.add(0, newPv)
            }
          }

          isUploadingProof = false
          showUploadProofDialog = false
          showToast("✅ Payment proof submitted successfully! Waiting for Admin verification.")
        }
      }
    )
  }

  // Layout Container
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header Summary Card
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.fillMaxWidth().testTag("payment_header_card")
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = paymentSettings?.hostelName.orEmpty().ifBlank { "SRI VINAYAKA PG" },
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
          )
          Surface(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
            shape = RoundedCornerShape(8.dp)
          ) {
            Text(
              text = currentStudent?.pgCategory ?: "Boys PG",
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Icon(
              imageVector = Icons.Rounded.Person,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(24.dp)
            )
            Column {
              Text(
                text = currentStudent?.name ?: "Student Name",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "Student ID: ${currentStudent?.id ?: "STU001"} • Room ${currentStudent?.room ?: "B102"} (${currentStudent?.bed ?: "Bed B2"})",
                fontSize = 11.sp,
                color = Color.Gray
              )
            }
          }

          OutlinedButton(
            onClick = {
              showHelpSupportDialog = true
            },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Contact Admin", fontSize = 11.sp)
          }
        }
      }
    }

    // Due Date Banner Warning
    if (isOverdue) {
      Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text("🔴", fontSize = 16.sp)
          Text("Your payment is overdue. Please complete your payment immediately.", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
        }
      }
    } else if (isAwaitingCash) {
      Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text("💵", fontSize = 16.sp)
          Text("Cash payment selected. Please visit the hostel office to pay ₹$monthlyFeeAmount.", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
        }
      }
    } else if (paymentStatus == "Payment Required") {
      Card(
        colors = CardDefaults.cardColors(containerColor = if (isReminderActive) Color(0xFFFFF3E0) else Color(0xFFF5F5F5)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(if (isReminderActive) "⚠️" else "📅", fontSize = 16.sp)
          Text(
            if (isReminderActive) "Reminder: Your hostel fee for $currentMonth is due soon by $formattedDueDateStr."
            else "Your hostel fee for $currentMonth is due by $formattedDueDateStr.",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = if (isReminderActive) Color(0xFFE65100) else Color.DarkGray
          )
        }
      }
    }

    // Current Month Fee Card
    Card(
      colors = CardDefaults.cardColors(
        containerColor = if (isPaid) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface
      ),
      shape = RoundedCornerShape(18.dp),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      modifier = Modifier.fillMaxWidth().testTag("monthly_fee_card")
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text("Monthly Fee ($currentMonth)", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            Text("₹$monthlyFeeAmount", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
          }

          // Dynamic Status Badge (Single badge requirement)
          Surface(
            color = when (paymentStatus) {
              "Paid" -> Color(0xFF2E7D32)
              "Pending Verification" -> Color(0xFFE65100)
              "Awaiting Cash Payment" -> Color(0xFFE65100)
              "Rejected" -> Color(0xFF333333)
              "Overdue" -> Color(0xFFC62828)
              else -> Color(0xFFD32F2F)
            },
            shape = RoundedCornerShape(20.dp)
          ) {
            Text(
              text = when (paymentStatus) {
                "Paid" -> "PAID ✅"
                "Pending Verification" -> "PENDING VERIFICATION ⏳"
                "Awaiting Cash Payment" -> "WAITING FOR CASH PAYMENT 💵"
                "Rejected" -> "REJECTED ❌"
                "Overdue" -> "OVERDUE ⚠️"
                else -> "PAYMENT REQUIRED 💳"
              },
              color = Color.White,
              fontSize = 10.sp,
              fontWeight = FontWeight.ExtraBold,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
          }
        }

        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.4f))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column {
            Text(if (isPaid) "Payment Date" else "Due Date", fontSize = 10.sp, color = Color.Gray)
            Text(if (isPaid) resolvedPaidDate else formattedDueDateStr, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
          }
          Column(horizontalAlignment = Alignment.End) {
            Text("Payment Method", fontSize = 10.sp, color = Color.Gray)
            Text(
              if (isPaid) resolvedPaidMethod
              else currentMonthVerification?.paymentMethod?.ifBlank { selectedPaymentMethod } ?: selectedPaymentMethod,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold
            )
          }
        }

        if (isPaid) {
          Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFC8E6C9)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                Text(
                  "This month's hostel fee has been paid and verified.",
                  fontSize = 12.sp,
                  color = Color(0xFF2E7D32),
                  fontWeight = FontWeight.Bold
                )
              }
              HorizontalDivider(color = Color(0xFF2E7D32).copy(alpha = 0.2f))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text("Paid Amount:", fontSize = 11.sp, color = Color(0xFF1B5E20))
                Text(
                  "₹${String.format(java.util.Locale.US, "%,.0f", resolvedPaidAmount)}",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = Color(0xFF1B5E20)
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text("Method:", fontSize = 11.sp, color = Color(0xFF1B5E20))
                Text(resolvedPaidMethod, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text("Date:", fontSize = 11.sp, color = Color(0xFF1B5E20))
                Text(resolvedPaidDate, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
              }
              if (resolvedReceiptNo.isNotBlank()) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text("Receipt No:", fontSize = 11.sp, color = Color(0xFF1B5E20))
                  Text(resolvedReceiptNo, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                }
              }
            }
          }
          OutlinedButton(
            onClick = {
              selectedReceipt = IncomeRecord(
                id = currentMonthHistory?.id ?: currentMonthVerification?.id ?: currentMonthIncome?.id ?: "INC1",
                studentId = currentStudent?.id.orEmpty(),
                studentName = currentStudent?.name ?: "Student",
                category = "Monthly Fee",
                amount = resolvedPaidAmount,
                date = resolvedPaidDate,
                paymentMode = resolvedPaidMethod,
                month = currentMonth,
                status = "Paid",
                receiptNo = resolvedReceiptNo.ifBlank { "SVPG-${System.currentTimeMillis() % 10000}" },
                studentMobile = currentStudent?.phone.orEmpty(),
                roomNo = currentStudent?.room.orEmpty().ifBlank { "Unassigned" }
              )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(Icons.Rounded.Receipt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("View & Download Payment Receipt", fontWeight = FontWeight.Bold)
          }
        } else if (isPendingVerification) {
          Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("⏳ Verification Pending", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFE65100))
              Text("Your payment proof has been submitted. Waiting for Admin verification.", fontSize = 11.sp, color = Color.DarkGray)
            }
          }
        } else if (isAwaitingCash) {
          Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("💵 Waiting for Cash Payment", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFE65100))
              Text("Please visit the hostel office and pay ₹$monthlyFeeAmount directly to the Admin.", fontSize = 11.sp, color = Color.DarkGray)
            }
          }
        } else if (isRejected) {
          Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("❌ Payment Proof Rejected", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Red)
              Text("Reason: ${latestVerification?.rejectionReason.orEmpty().ifBlank { latestVerification?.remarks.orEmpty().ifBlank { "Screenshot unclear or invalid UTR" } }}", fontSize = 11.sp, color = Color.DarkGray)
              Text("Please upload a valid payment proof again.", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Red)
            }
          }
        }
      }
    }

    // Payment Timeline Component
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(18.dp),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      modifier = Modifier.fillMaxWidth().testTag("payment_timeline_card")
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("PAYMENT WORKFLOW TIMELINE", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)

        val steps = listOf(
          Pair("Invoice Created", true),
          Pair("Payment Method Selected ($selectedPaymentMethod)", true),
          Pair(if (selectedPaymentMethod == "Cash") "Cash Payment Requested at Office" else "UPI Payment Screenshot Uploaded", latestVerification != null || isAwaitingCash),
          Pair("Waiting for Admin Verification", isPendingVerification || isAwaitingCash || isPaid),
          Pair("Payment Approved & Paid", isPaid)
        )

        steps.forEachIndexed { index, (stepName, isDone) ->
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
              modifier = Modifier
                .size(22.dp)
                .background(
                  if (isDone) Color(0xFF2E7D32) else Color.LightGray.copy(0.5f),
                  CircleShape
                ),
              contentAlignment = Alignment.Center
            ) {
              Text("${index + 1}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Text(
              stepName,
              fontSize = 12.sp,
              fontWeight = if (isDone) FontWeight.Bold else FontWeight.Normal,
              color = if (isDone) Color.Unspecified else Color.Gray
            )
            if (isDone) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
            }
          }
        }
      }
    }

    // My Uploaded Payment Card (if proof/submission exists)
    if (latestVerification != null) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("uploaded_proof_card")
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text("MY SUBMITTED PAYMENT DETAILS", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Surface(
              color = when (latestVerification.status) {
                "Approved", "Paid" -> Color(0xFFE8F5E9)
                "Rejected" -> Color(0xFFFFEBEE)
                else -> Color(0xFFFFF3E0)
              },
              shape = RoundedCornerShape(8.dp)
            ) {
              Text(
                latestVerification.status,
                color = when (latestVerification.status) {
                  "Approved", "Paid" -> Color(0xFF2E7D32)
                  "Rejected" -> Color.Red
                  else -> Color(0xFFE65100)
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .clickable { if (latestVerification.screenshotUrl.isNotBlank()) showFullScreenshotDialog = true },
              contentAlignment = Alignment.Center
            ) {
              if (latestVerification.screenshotUrl.isNotBlank()) {
                AsyncImage(
                  model = latestVerification.screenshotUrl,
                  contentDescription = "Uploaded Proof",
                  modifier = Modifier.fillMaxSize(),
                  contentScale = ContentScale.Crop
                )
                Surface(
                  modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp),
                  shape = RoundedCornerShape(6.dp),
                  color = Color.Black.copy(alpha = 0.65f)
                ) {
                  Text(
                    text = "🔍 Zoom",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                  )
                }
              } else {
                Text(if (latestVerification.paymentMethod == "Cash") "💵" else "💳", fontSize = 32.sp)
              }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("Amount: ₹${latestVerification.amount.toInt()} • ${latestVerification.month}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              Text("Method: ${latestVerification.paymentMethod}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
              if (latestVerification.utrNumber.isNotBlank() && latestVerification.utrNumber != "CASH_REQ") {
                Text("UTR: ${latestVerification.utrNumber}", fontSize = 11.sp, color = Color.DarkGray)
              }
              Text("Submitted: ${latestVerification.uploadDate}", fontSize = 10.sp, color = Color.Gray)
            }
          }

          if (latestVerification.screenshotUrl.isNotBlank()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              OutlinedButton(
                onClick = { showFullScreenshotDialog = true },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
              ) {
                Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("View Proof", fontSize = 11.sp)
              }

              if (isPendingVerification) {
                OutlinedButton(
                  onClick = { showUploadProofDialog = true },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(10.dp)
                ) {
                  Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Replace", fontSize = 11.sp)
                }

                OutlinedButton(
                  onClick = { showDeleteConfirmDialog = true },
                  modifier = Modifier.weight(1f),
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                  shape = RoundedCornerShape(10.dp)
                ) {
                  Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Delete", fontSize = 11.sp)
                }
              }
            }
          }
        }
      }
    }

    if (!isPaid) {
      // Choose Payment Method Box (UPI / Cash)
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("payment_action_card")
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("CHOOSE PAYMENT METHOD", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)

          // Method Selector Buttons (UPI, Cash, Bank)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            val paymentMethods = listOf(
              Triple("UPI", "💳 UPI", "chip_method_upi"),
              Triple("Cash", "💵 Cash", "chip_method_cash"),
              Triple("Bank", "🏦 Bank", "chip_method_bank")
            )
            paymentMethods.forEach { (method, label, tag) ->
              val isSelected = selectedPaymentMethod == method
              Button(
                onClick = {
                  selectedPaymentMethod = method
                  if (method == "Cash" && !isAwaitingCash && !isPendingVerification) {
                    showCashInstructionsDialog = true
                  }
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                  contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                modifier = Modifier.weight(1f).height(44.dp).testTag(tag)
              ) {
                Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
              }
            }
          }

          if (selectedPaymentMethod == "UPI") {
            // UPI Payment Section with Dynamic Receiver Name, UPI ID, Phone Number, and QR Code Image
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp))
                .padding(14.dp)
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                      Text("Receiver Name:", fontSize = 11.sp, color = Color.Gray)
                      Text(paymentSettings?.receiverName.orEmpty().ifBlank { "SRI VINAYAKA PG" }, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Column {
                        Text("UPI ID (VPA):", fontSize = 11.sp, color = Color.Gray)
                        Text(paymentSettings?.upiId.orEmpty().ifBlank { "9381041932@ybl" }, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                      }
                      IconButton(
                        onClick = {
                          val upi = paymentSettings?.upiId.orEmpty().ifBlank { "9381041932@ybl" }
                          clipboardManager.setText(AnnotatedString(upi))
                          showToast("📋 UPI ID copied: $upi")
                        },
                        modifier = Modifier.size(32.dp)
                      ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy UPI ID", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                      }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                      Text("Phone Number:", fontSize = 11.sp, color = Color.Gray)
                      Text(paymentSettings?.phoneNumber.orEmpty().ifBlank { "9381041932" }, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                  }

                  if (paymentSettings?.qrCodeUrl.orEmpty().isNotBlank()) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = Color.White,
                      shadowElevation = 2.dp,
                      modifier = Modifier.size(80.dp)
                    ) {
                      AsyncImage(
                        model = paymentSettings?.qrCodeUrl,
                        contentDescription = "Admin UPI QR Code",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                      )
                    }
                  }
                }
              }
            }

            Button(
              onClick = {
                hasRedirectedUpi = true
                val pm = context.packageManager
                val packages = listOf(
                  "com.google.android.apps.nbu.paisa.user" to "Google Pay",
                  "com.phonepe.app" to "PhonePe",
                  "net.one97.paytm" to "Paytm",
                  "in.org.npci.upiapp" to "BHIM",
                  "com.dreamplug.androidapp" to "CRED",
                  "com.amazon.mShop.android.shopping" to "Amazon Pay",
                  "com.whatsapp" to "WhatsApp",
                  "com.sbi.upi" to "BHIM SBI Pay",
                  "com.icicibank.pockets" to "iMobile / Pockets",
                  "com.hdfcbank.payzapp" to "PayZapp",
                  "com.mobikwik_new" to "MobiKwik"
                )
                val installedApps = mutableListOf<Pair<String, Intent>>()
                for ((pkg, defaultLabel) in packages) {
                  try {
                    val launchIntent = pm.getLaunchIntentForPackage(pkg)
                    if (launchIntent != null) {
                      val label = try {
                        val appInfo = pm.getApplicationInfo(pkg, 0)
                        pm.getApplicationLabel(appInfo).toString()
                      } catch (_: Exception) {
                        defaultLabel
                      }
                      installedApps.add(label to launchIntent)
                    }
                  } catch (_: Exception) {}
                }

                if (installedApps.isEmpty()) {
                  showToast("No UPI app found on this phone.")
                } else if (installedApps.size == 1) {
                  try {
                    context.startActivity(installedApps[0].second)
                  } catch (_: Exception) {
                    showToast("No UPI app found on this phone.")
                  }
                } else {
                  val appNames = installedApps.map { it.first }.toTypedArray()
                  android.app.AlertDialog.Builder(context)
                    .setTitle("Select UPI App")
                    .setItems(appNames) { _, which ->
                      try {
                        context.startActivity(installedApps[which].second)
                      } catch (_: Exception) {
                        showToast("No UPI app found on this phone.")
                      }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
                }
                showUploadProofDialog = true
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF14824C)),
              shape = RoundedCornerShape(14.dp),
              enabled = !isPendingVerification && !isAwaitingCash,
              modifier = Modifier.fillMaxWidth().testTag("btn_pay_now")
            ) {
              Text(
                when {
                  isPendingVerification -> "⏳ Verification Pending"
                  isAwaitingCash -> "💵 Awaiting Cash Payment"
                  else -> "💳 Pay ₹$monthlyFeeAmount"
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
              )
            }

            OutlinedButton(
              onClick = { showUploadProofDialog = true },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().testTag("btn_upload_proof")
            ) {
              Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(if (latestVerification != null) "Update / Re-upload Payment Proof" else "Upload Payment Proof (Screenshot & UTR)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          } else if (selectedPaymentMethod == "Bank") {
            // Bank Transfer Section
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                .padding(12.dp)
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text("Bank Name:", fontSize = 11.sp, color = Color.Gray)
                  Text(paymentSettings?.bankName.orEmpty().ifBlank { "State Bank of India" }, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text("Account Number:", fontSize = 11.sp, color = Color.Gray)
                  Text(paymentSettings?.accountNumber.orEmpty().ifBlank { "39810419320" }, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text("IFSC Code:", fontSize = 11.sp, color = Color.Gray)
                  Text(paymentSettings?.ifsc.orEmpty().ifBlank { "SBIN0004512" }, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text("Account Name:", fontSize = 11.sp, color = Color.Gray)
                  Text(paymentSettings?.receiverName.orEmpty().ifBlank { "SRI VINAYAKA PG" }, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
              }
            }

            OutlinedButton(
              onClick = {
                val bankDetails = "Bank: ${paymentSettings?.bankName.orEmpty().ifBlank { "State Bank of India" }}\nA/C: ${paymentSettings?.accountNumber.orEmpty().ifBlank { "39810419320" }}\nIFSC: ${paymentSettings?.ifsc.orEmpty().ifBlank { "SBIN0004512" }}\nName: ${paymentSettings?.receiverName.orEmpty().ifBlank { "SRI VINAYAKA PG" }}"
                clipboardManager.setText(AnnotatedString(bankDetails))
                showToast("📋 Bank Account Details copied to Clipboard!")
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Copy Bank Details", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
              onClick = { showUploadProofDialog = true },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF14824C)),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().testTag("btn_upload_bank_proof")
            ) {
              Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Upload Bank Transfer Proof", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
          } else {
            // Cash Payment Section
            Card(
              colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text("💵", fontSize = 20.sp)
                  Text("Cash Payment Instructions", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFE65100))
                }
                Text("Please visit the hostel office. Pay your hostel fee directly to the Admin. After payment, wait for Admin verification. Your payment status will update automatically.", fontSize = 11.sp, color = Color.DarkGray)

                if (isAwaitingCash) {
                  Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Row(
                      modifier = Modifier.padding(10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                      Text("⏳", fontSize = 14.sp)
                      Text("Status: Waiting for Cash Payment. Please pay ₹$monthlyFeeAmount at the hostel office.", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                    }
                  }
                } else {
                  Button(
                    onClick = { showCashInstructionsDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF14824C)),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isPendingVerification,
                    modifier = Modifier.fillMaxWidth().testTag("btn_cash_pay")
                  ) {
                    Text("I Will Pay Cash", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                  }
                }
              }
            }
          }
        }
      }
    }

    // Payment History Section
    Text("PAYMENT HISTORY", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
    PaymentHistoryPanel(
      incomeList = incomeList,
      paymentHistoryList = paymentHistoryList,
      currentStudent = currentStudent,
      modifier = Modifier.fillMaxWidth(),
      showToast = showToast
    )
  }
}
