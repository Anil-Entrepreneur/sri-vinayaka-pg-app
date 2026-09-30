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
    java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.ENGLISH).format(java.util.Date())
  }
  val currentDateStr = remember {
    java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH).format(java.util.Date())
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

  // Find verification and income for current student and current month from Supabase live lists
  val studentVerifications = paymentVerificationsList.filter {
    currentStudent != null && (
      it.studentId == currentStudent.id ||
      (cleanPhone.isNotBlank() && it.studentMobile.replace(" ", "").replace("+91", "").contains(cleanPhone)) ||
      it.studentName.equals(currentStudent.name, ignoreCase = true)
    )
  }

  val currentMonthVerification = studentVerifications.firstOrNull { it.month.equals(currentMonth, ignoreCase = true) }
  val latestVerification = currentMonthVerification ?: studentVerifications.maxByOrNull { it.id }

  val currentMonthIncome = incomeList.firstOrNull { inc ->
    currentStudent != null &&
    (inc.studentName.contains(currentStudent.name, ignoreCase = true) || (cleanPhone.isNotBlank() && inc.studentMobile.replace(" ", "").replace("+91", "").contains(cleanPhone))) &&
    inc.month.equals(currentMonth, ignoreCase = true) &&
    inc.status.equals("Paid", ignoreCase = true)
  }

  val hasPaidHistory = paymentHistoryList.any { ph ->
    currentStudent != null &&
    (ph.studentId == currentStudent.id || ph.studentName.contains(currentStudent.name, ignoreCase = true)) &&
    ph.month.equals(currentMonth, ignoreCase = true) &&
    ph.status.equals("Paid", ignoreCase = true)
  }

  var selectedPaymentMethod by remember { mutableStateOf(latestVerification?.paymentMethod?.ifBlank { "UPI" } ?: "UPI") }
  var showUploadProofDialog by remember { mutableStateOf(false) }
  var showCashInstructionsDialog by remember { mutableStateOf(false) }
  var showFullScreenshotDialog by remember { mutableStateOf(false) }
  var showDeleteConfirmDialog by remember { mutableStateOf(false) }
  var selectedReceipt by remember { mutableStateOf<IncomeRecord?>(null) }
  var hasRedirectedUpi by remember { mutableStateOf(false) }
  var isUploadingProof by remember { mutableStateOf(false) }
  var isInitiatingPhonePe by remember { mutableStateOf(false) }
  var phonepeMerchantTxnId by remember { mutableStateOf("") }

  // Payment Status Resolution
  val paymentStatus = when {
    hasPaidHistory || currentMonthIncome != null || currentMonthVerification?.status == "Approved" || currentMonthVerification?.status == "Paid" -> "Paid"
    currentMonthVerification?.status == "Pending Verification" || currentMonthVerification?.status == "Pending" -> "Pending Verification"
    currentMonthVerification?.status == "Awaiting Cash Payment" -> "Awaiting Cash Payment"
    currentMonthVerification?.status == "Rejected" -> "Rejected"
    isDateOverdue || currentMonthVerification?.status == "Overdue" || currentStudent?.status.equals("Overdue", ignoreCase = true) -> "Overdue"
    else -> "Payment Required"
  }

  val isPaid = paymentStatus == "Paid"
  val isPendingVerification = paymentStatus == "Pending Verification"
  val isAwaitingCash = paymentStatus == "Awaiting Cash Payment"
  val isRejected = paymentStatus == "Rejected"
  val isOverdue = paymentStatus == "Overdue"

  val rawFeeVal = (currentStudent?.monthlyFee?.replace(",", "")?.toDoubleOrNull() ?: 5000.0).let { if (it <= 0) 5000.0 else it }
  val monthlyFeeAmount = String.format(java.util.Locale.US, "%,.0f", rawFeeVal)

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
                    message = "${currentStudent?.name ?: "Student"} (Room ${currentStudent?.room ?: "102"}) requested cash payment of ₹${rawFeeVal.toInt()} for $currentMonth.",
                    dateTime = currentDateStr,
                    isRead = false
                  )
                  SupabaseRepository.saveNotification(notif)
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
                .height(280.dp)
                .clip(RoundedCornerShape(12.dp))
            ) {
              AsyncImage(
                model = latestVerification.screenshotUrl,
                contentDescription = "Full Payment Screenshot",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
              )
            }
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
      initialUtr = latestVerification?.utrNumber.orEmpty(),
      initialScreenshot = latestVerification?.screenshotUrl.orEmpty(),
      initialRemarks = latestVerification?.remarks.orEmpty(),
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
                title = "New Payment Verification Request 💳",
                message = "${currentStudent?.name ?: "Student"} (Room ${currentStudent?.room ?: "102"}) uploaded payment proof of ₹${rawFeeVal.toInt()} for $currentMonth.",
                dateTime = currentDateStr,
                isRead = false
              )
              SupabaseRepository.saveNotification(notif)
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
            text = paymentSettings.hostelName.ifBlank { "SRI VINAYAKA PG" },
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
              try {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919381041932"))
                context.startActivity(intent)
              } catch (e: Exception) {
                showToast("PG Admin Contact: +91 93810 41932")
              }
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
            Text("Due Date", fontSize = 10.sp, color = Color.Gray)
            Text(formattedDueDateStr, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
          }
          Column(horizontalAlignment = Alignment.End) {
            Text("Payment Method", fontSize = 10.sp, color = Color.Gray)
            Text(latestVerification?.paymentMethod?.ifBlank { selectedPaymentMethod } ?: selectedPaymentMethod, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
          }
        }

        if (isPaid) {
          Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFC8E6C9)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
              Text("This month's hostel fee has been paid and verified.", fontSize = 12.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
            }
          }
          if (currentMonthIncome != null || latestVerification?.receiptNo?.isNotBlank() == true) {
            OutlinedButton(
              onClick = {
                selectedReceipt = currentMonthIncome ?: IncomeRecord(
                  id = latestVerification?.id ?: "INC1",
                  studentName = currentStudent?.name ?: "Student",
                  category = "Monthly Fee",
                  amount = rawFeeVal,
                  date = latestVerification?.uploadDate ?: "02 Aug 2026",
                  paymentMode = latestVerification?.paymentMethod ?: "UPI",
                  status = "Paid",
                  receiptNo = latestVerification?.receiptNo.orEmpty().ifBlank { "SVPG-${System.currentTimeMillis() % 10000}" },
                  studentMobile = currentStudent?.phone ?: "",
                  roomNo = currentStudent?.room ?: "102"
                )
              },
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.Rounded.Receipt, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("View & Download Payment Receipt", fontWeight = FontWeight.Bold)
            }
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
              Text("Reason: ${latestVerification?.remarks?.ifBlank { "Screenshot unclear or invalid UTR" }}", fontSize = 11.sp, color = Color.DarkGray)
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
                .size(70.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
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
              } else {
                Text(if (latestVerification.paymentMethod == "Cash") "💵" else "💳", fontSize = 28.sp)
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

          // Method Selector Tabs
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            FilterChip(
              selected = selectedPaymentMethod == "UPI",
              onClick = { selectedPaymentMethod = "UPI" },
              label = { Text("💳 UPI App", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
              modifier = Modifier.weight(1f).testTag("chip_method_upi")
            )
            FilterChip(
              selected = selectedPaymentMethod == "PhonePe Gateway",
              onClick = { selectedPaymentMethod = "PhonePe Gateway" },
              label = { Text("🟣 PhonePe PG", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
              modifier = Modifier.weight(1.1f).testTag("chip_method_phonepe")
            )
            FilterChip(
              selected = selectedPaymentMethod == "Cash",
              onClick = {
                selectedPaymentMethod = "Cash"
                if (!isAwaitingCash && !isPendingVerification) {
                  showCashInstructionsDialog = true
                }
              },
              label = { Text("💵 Cash", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
              modifier = Modifier.weight(0.9f).testTag("chip_method_cash")
            )
          }

          if (selectedPaymentMethod == "PhonePe Gateway") {
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text("🟣", fontSize = 20.sp)
                  Column {
                    Text("PhonePe Payment Gateway", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Cards, Netbanking, UPI & PhonePe App", fontSize = 11.sp, color = Color.Gray)
                  }
                }

                Button(
                  onClick = {
                    if (isPaid) {
                      showToast("Hostel fee for $currentMonth is already Paid!")
                      return@Button
                    }
                    val studentToPay = currentStudent ?: return@Button
                    isInitiatingPhonePe = true
                    scope.launch {
                      val orderResult = SupabaseRepository.createPhonePePaymentOrder(
                        student = studentToPay,
                        month = currentMonth
                      )
                      isInitiatingPhonePe = false
                      if (orderResult.success && orderResult.redirectUrl.isNotBlank()) {
                        phonepeMerchantTxnId = orderResult.merchantTransactionId
                        showToast("Opening PhonePe Payment Gateway...")
                        try {
                          val intent = Intent(Intent.ACTION_VIEW, Uri.parse(orderResult.redirectUrl))
                          context.startActivity(intent)
                        } catch (e: Exception) {
                          showToast("Please open checkout link: ${orderResult.redirectUrl}")
                        }
                      } else {
                        showToast("Could not initiate PhonePe order: ${orderResult.message}")
                      }
                    }
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5F259F)),
                  shape = RoundedCornerShape(14.dp),
                  enabled = !isPaid && !isInitiatingPhonePe,
                  modifier = Modifier.fillMaxWidth().testTag("btn_pay_phonepe")
                ) {
                  if (isInitiatingPhonePe) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Connecting PhonePe...", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                  } else {
                    Text("Pay ₹$monthlyFeeAmount via PhonePe PG", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                  }
                }

                if (phonepeMerchantTxnId.isNotBlank()) {
                  OutlinedButton(
                    onClick = {
                      scope.launch {
                        val statusResult = SupabaseRepository.verifyPhonePePaymentOrder(phonepeMerchantTxnId)
                        if (statusResult.success || statusResult.status == "Paid" || statusResult.status == "Approved") {
                          showToast("🎉 Payment verified successfully as Paid!")
                        } else {
                          showToast("Payment status: ${statusResult.status}")
                        }
                      }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Text("Verify PhonePe Payment Status", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          } else if (selectedPaymentMethod == "UPI") {
            // UPI Payment Section
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                .padding(12.dp)
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text("Receiver Name:", fontSize = 11.sp, color = Color.Gray)
                  Text(paymentSettings.receiverName.ifBlank { "SRI VINAYAKA PG" }, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column {
                    Text("UPI ID (VPA):", fontSize = 11.sp, color = Color.Gray)
                    Text(paymentSettings.upiId.ifBlank { "9381041932@ybl" }, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                  }
                  IconButton(
                    onClick = {
                      val upi = paymentSettings.upiId.ifBlank { "9381041932@ybl" }
                      clipboardManager.setText(AnnotatedString(upi))
                      showToast("📋 UPI ID copied: $upi")
                    },
                    modifier = Modifier.size(32.dp)
                  ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy UPI ID", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                  }
                }
                if (paymentSettings.bankName.isNotBlank()) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column {
                      Text("Bank Name:", fontSize = 11.sp, color = Color.Gray)
                      Text("${paymentSettings.bankName} • A/C: ${paymentSettings.accountNumber} • IFSC: ${paymentSettings.ifsc}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(
                      onClick = {
                        val details = "Bank: ${paymentSettings.bankName}\nA/C: ${paymentSettings.accountNumber}\nIFSC: ${paymentSettings.ifsc}"
                        clipboardManager.setText(AnnotatedString(details))
                        showToast("📋 Bank details copied!")
                      },
                      modifier = Modifier.size(32.dp)
                    ) {
                      Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Bank Details", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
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
      showToast = showToast
    )
  }
}
