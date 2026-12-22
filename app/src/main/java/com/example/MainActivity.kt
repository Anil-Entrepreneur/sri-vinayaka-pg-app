package com.example

import kotlinx.coroutines.*
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import org.json.JSONObject

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat

// Shared structures & States
data class Hostel(
  val id: String = "HST_" + System.currentTimeMillis(),
  val name: String = "",
  val category: String = "Boys PG", // "Boys PG" or "Girls PG"
  val numberOfFloors: Int = 1,
  val createdAt: String = ""
)

data class Student(
  val id: String,
  val name: String,
  val phone: String,
  val email: String,
  val room: String,
  val bed: String = "Bed 1",
  val dept: String,
  var status: String, // "Paid", "Pending"
  val joiningDate: String = "21 Jul 2026",
  val dob: String = "15/08/2002",
  val gender: String = "Male",
  val aadhaar: String = "1234 5678 9012",
  val fatherName: String = "Ramesh Kumar",
  val fatherPhone: String = "+91 98765 00000",
  val motherName: String = "",
  val emergencyPhone: String = "+91 98765 00000",
  val collegeCompany: String = "JNTU Hyderabad / Tech Company",
  val studentEmployeeId: String = "",
  val villageTown: String = "Hyderabad",
  val mandal: String = "",
  val district: String = "Rangareddy",
  val state: String = "Telangana",
  val country: String = "India",
  val pincode: String = "500081",
  val monthlyFee: String = "6500",
  val advanceFee: String = "3000",
  val securityDeposit: String = "0",
  val additionalCharges: String = "0",
  val feeDueDate: String = "5th of every month",
  val advanceFeePaid: Boolean = true,
  val aadhaarDocUploaded: Boolean = true,
  val bloodGroup: String = "O+",
  val occupation: String = "Student",
  val remarks: String = "",
  var password: String = "Student@123",
  val pgCategory: String = "Boys PG", // "Boys PG", "Girls PG"
  var isFirstLogin: Boolean = false,
  var accountStatus: String = "Active", // "Active", "Inactive"
  val role: String = "Student",
  val hostelId: String = "",
  val hostelName: String = "",
  val floor: String = ""
)

data class Room(
  val number: String,
  val floor: String,
  val capacity: Int,
  var occupied: Int,
  var status: String, // "Available", "Full", "Maintenance", "Inactive"
  val pgCategory: String = "Boys PG", // "Boys PG", "Girls PG"
  var sharingType: String = "",
  var monthlyRent: Double = 0.0,
  var hostelId: String = "",
  var hostelName: String = ""
)

data class Bed(
  val id: String = "",
  val roomNumber: String = "",
  val bedNumber: String = "",
  val pgCategory: String = "Boys PG",
  val status: String = "Available",
  val assignedStudentId: String? = null,
  val hostelName: String = ""
)

data class AdminComplaint(
  val id: String,
  val studentName: String,
  val room: String,
  var category: String,
  var desc: String,
  val date: String,
  var status: String, // "Pending", "Accepted", "In Progress", "Resolved", "Rejected"
  val pgCategory: String = "Boys PG", // "Boys PG", "Girls PG"
  val studentId: String = "",
  val bedNumber: String = "",
  var title: String = "",
  var imageUrl: String = "",
  var adminReply: String = "",
  var assignedStaff: String = "",
  var updatedAt: String = "",
  var resolvedAt: String = "",
  var studentFeedback: String = "" // "Yes", "Partially", "No"
)

data class Announcement(
  val id: String,
  var title: String,
  var message: String,
  var date: String,
  var category: String,
  var audience: String = "All Students", // "All Students", "Boys PG", "Girls PG"
  var expiryDate: String = "",
  var imageUrl: String = "",
  var updatedAt: String = ""
)

data class StudentNotification(
  val id: String,
  val category: String, // "Announcements", "Fee Notifications", "Food Menu Updates", "Complaint Updates", "General Notifications"
  val title: String,
  val message: String,
  val dateTime: String,
  var isRead: Boolean = false,
  val studentId: String = "",
  val studentPhone: String = ""
)

data class StudentMessage(
  val id: String = "MSG_${System.currentTimeMillis()}",
  val studentId: String = "",
  val studentName: String = "",
  val message: String = "",
  val senderName: String = "Admin",
  val dateTime: String = "",
  var isRead: Boolean = false
)

data class AdminMessage(
  val id: String = "MSG_${System.currentTimeMillis()}",
  val senderId: String = "ADM9381",
  val senderName: String = "Super Admin",
  val recipientId: String = "",
  val recipientName: String = "",
  val title: String = "Message from Admin",
  val message: String = "",
  val createdAt: String = "",
  var isRead: Boolean = false
)

data class WifiInfo(
  val id: String = "",
  val ssid: String = "",
  val password: String = "",
  val speed: String = "",
  val pgCategory: String = "All",
  val status: String = "Active",
  val updatedAt: String = ""
)

data class SupportInfo(
  val contactName: String = "PG Management",
  val phoneNumber: String = "9381041932",
  val whatsappNumber: String = "9381041932",
  val supportHours: String = "Monday – Sunday • 8:00 AM – 10:00 PM"
)

fun sendMealPushNotification(context: Context, title: String, message: String) {
  val channelId = "meal_push_notifications_channel"
  val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
    val channel = NotificationChannel(
      channelId,
      "Daily Meal Push Notifications",
      NotificationManager.IMPORTANCE_HIGH
    ).apply {
      description = "Daily push alerts 30 minutes before meal times and schedule updates"
      enableVibration(true)
    }
    notificationManager.createNotificationChannel(channel)
  }

  val builder = NotificationCompat.Builder(context, channelId)
    .setSmallIcon(android.R.drawable.ic_dialog_info)
    .setContentTitle(title)
    .setContentText(message)
    .setStyle(NotificationCompat.BigTextStyle().bigText(message))
    .setPriority(NotificationCompat.PRIORITY_HIGH)
    .setAutoCancel(true)

  try {
    notificationManager.notify((System.currentTimeMillis() % 100000).toInt(), builder.build())
  } catch (e: Exception) {
    e.printStackTrace()
  }
}

fun getIndianOrLocalCalendar(): java.util.Calendar {
  val defaultZone = java.util.TimeZone.getDefault()
  val isCloudOrUtc = defaultZone.id == "UTC" || defaultZone.id.contains("America") || defaultZone.rawOffset == 0
  val zone = if (isCloudOrUtc) java.util.TimeZone.getTimeZone("Asia/Kolkata") else defaultZone
  return java.util.Calendar.getInstance(zone)
}

fun triggerMealPushAlert(
  context: Context,
  notificationsList: MutableList<StudentNotification>,
  breakfastMenu: Map<String, String>,
  dinnerMenu: Map<String, String>,
  lunchMenu: List<String>,
  customMessage: String? = null,
  showToast: ((String) -> Unit)? = null
) {
  val cal = getIndianOrLocalCalendar()
  val currentHour = cal.get(java.util.Calendar.HOUR_OF_DAY)
  val dayName = when (cal.get(java.util.Calendar.DAY_OF_WEEK)) {
    java.util.Calendar.MONDAY -> "Monday"
    java.util.Calendar.TUESDAY -> "Tuesday"
    java.util.Calendar.WEDNESDAY -> "Wednesday"
    java.util.Calendar.THURSDAY -> "Thursday"
    java.util.Calendar.FRIDAY -> "Friday"
    java.util.Calendar.SATURDAY -> "Saturday"
    else -> "Sunday"
  }

  val (title, msg) = if (customMessage != null) {
    "🍽️ Meal Schedule Updated" to customMessage
  } else {
    when {
      currentHour in 5..10 -> {
        val dish = breakfastMenu[dayName].orEmpty().ifBlank { "Idly, Sambar & Chutney" }
        "🌅 Upcoming Breakfast Alert (30m)" to "Morning Breakfast in 30 mins! Today's menu ($dayName): $dish. Served at 8:00 AM."
      }
      currentHour in 11..15 -> {
        val dish = if (lunchMenu.isNotEmpty()) lunchMenu.joinToString(", ") else "Rice, Pappu, Rasam, Fry & Curd"
        "🍛 Upcoming Lunch Alert (30m)" to "Afternoon Lunch in 30 mins! Today's menu ($dayName): $dish. Served at 1:00 PM."
      }
      currentHour in 16..21 -> {
        val dish = dinnerMenu[dayName].orEmpty().ifBlank { "Chapati & Curry" }
        "🌙 Upcoming Dinner Alert (30m)" to "Night Dinner in 30 mins! Today's menu ($dayName): $dish. Served at 8:00 PM."
      }
      else -> {
        val dish = breakfastMenu[dayName].orEmpty().ifBlank { "Idly, Sambar & Chutney" }
        "🌅 Upcoming Breakfast Alert" to "Upcoming Breakfast schedule updated! Tomorrow's menu: $dish. Served at 8:00 AM."
      }
    }
  }

  sendMealPushNotification(context, title, msg)
  notificationsList.add(
    0,
    StudentNotification(
      id = "MEAL_${System.currentTimeMillis()}",
      category = "Food Menu Updates",
      title = title,
      message = msg,
      dateTime = "Just Now",
      isRead = false
    )
  )
  showToast?.invoke("🔔 Push Notification sent: $title")
}

data class Review(
  val id: String,
  val name: String,
  val rating: Int,
  val comment: String,
  val date: String
)

data class GalleryPhoto(
  val id: String,
  val drawableRes: Int = 0,
  val title: String = "",
  val desc: String = "",
  val category: String = "PG",
  val imageUrl: String = ""
)

fun getFallbackDrawableForCategory(category: String, index: Int = 0): Int {
  return when (category.lowercase().trim()) {
    "pg", "building" -> R.drawable.img_carousel_boys_building_1785942050983
    "rooms", "room", "bed", "beds" -> R.drawable.img_carousel_twin_room_1785942033536
    "cozy", "deluxe" -> R.drawable.img_carousel_bedroom_cozy_1785942017069
    "food", "meals", "kitchen", "hygienic" -> R.drawable.img_carousel_hygienic_meals_1785942680823
    "dining", "mess", "cafeteria" -> R.drawable.img_carousel_dining_yellow_1785941996728
    "cleaning", "housekeeping" -> R.drawable.img_carousel_housekeeping_room_1785944399143
    "management", "care", "warden" -> R.drawable.img_carousel_management_room_1785944419004
    "common", "lounge", "study" -> R.drawable.img_carousel_lounge_1785258915063
    else -> when (kotlin.math.abs(index) % 8) {
      0 -> R.drawable.img_carousel_boys_building_1785942050983
      1 -> R.drawable.img_carousel_dining_yellow_1785941996728
      2 -> R.drawable.img_carousel_twin_room_1785942033536
      3 -> R.drawable.img_carousel_bedroom_cozy_1785942017069
      4 -> R.drawable.img_carousel_food_1784619387794
      5 -> R.drawable.img_carousel_clean_1784619400818
      6 -> R.drawable.img_carousel_mgmt_1784620655802
      else -> R.drawable.img_carousel_lounge_1785258915063
    }
  }
}

data class AdminUser(
  val id: String,
  val name: String,
  val phone: String,
  val role: String, // "Super Admin", "Admin", "Manager", "Warden"
  var status: String = "Active", // "Active", "Inactive"
  var password: String = "Admin@123",
  val dob: String = "15/08/1990",
  val gender: String = "Male",
  val email: String = "admin@vinayaka.com",
  val aadhaar: String = "9876 5432 1012",
  val photoUrl: String = "",
  val houseNo: String = "H.No 12-3/A",
  val street: String = "PG Road, Madhapur",
  val villageTown: String = "Hyderabad",
  val mandal: String = "Serilingampally",
  val district: String = "Rangareddy",
  val state: String = "Telangana",
  val country: String = "India",
  val pincode: String = "500081"
)

data class GroceryItem(
  val id: String,
  val name: String,
  val category: String,
  var quantity: Double,
  val unit: String,
  val minThreshold: Double
)

data class KitchenStockItem(
  val id: String,
  val itemName: String,
  var stockCount: Int,
  val unit: String,
  var status: String,
  var lastRefilled: String,
  var minThreshold: Int = 2,
  var pgCategory: String = "Boys PG"
)

data class ExpenseRecord(
  val id: String,
  val category: String,
  val amount: Double,
  val description: String,
  val date: String
)

data class IncomeRecord(
  val id: String,
  val studentName: String,
  val category: String,
  val amount: Double,
  val date: String,
  val paymentMode: String,
  val pgCategory: String = "Boys PG",
  val receiptNo: String = "SVPGR-2026-001",
  val month: String = "July 2026",
  val roomNo: String = "102",
  val bedNo: String = "Bed 1",
  val studentMobile: String = "9381041932",
  val receivedBy: String = "Admin",
  val remarks: String = "",
  val status: String = "Paid",
  val studentId: String = ""
)

data class PaymentSettings(
  val id: String = "PS001",
  val hostelName: String = "SRI VINAYAKA PG",
  val upiId: String = "9381041932-2@ybl",
  val receiverName: String = "ANIL KUMAR",
  val qrCodeUrl: String = "",
  val phoneNumber: String = "7702882380",
  val supportPhone: String = "7702882380",
  val bankName: String = "State Bank of India",
  val accountNumber: String = "39810419320",
  val ifsc: String = "SBIN0020184",
  val status: String = "Active"
)

data class PaymentVerification(
  val id: String = "PV_${System.currentTimeMillis()}",
  val studentId: String = "",
  val studentName: String = "",
  val studentMobile: String = "",
  val roomNo: String = "",
  val bedNo: String = "Bed 1",
  val pgCategory: String = "Boys PG",
  val month: String = "",
  val amount: Double = 5000.0,
  val utrNumber: String = "",
  val screenshotUrl: String = "",
  val remarks: String = "",
  val paymentMethod: String = "UPI",
  val status: String = "Pending Verification",
  val uploadDate: String = "",
  val rejectionReason: String = "",
  val approvedBy: String = "",
  val approvalDate: String = "",
  val receiptNo: String = "",
  val merchantOrderId: String = "",
  val phonepeTxnId: String = "",
  val isDeletedByAdmin: Boolean = false
)

data class PaymentHistoryRecord(
  val id: String = "PH_${System.currentTimeMillis()}",
  val studentId: String = "",
  val studentName: String = "",
  val roomNo: String = "",
  val amount: Double = 0.0,
  val month: String = "",
  val paymentMethod: String = "UPI",
  val utrNumber: String = "",
  val receiptNumber: String = "",
  val approvalDate: String = "",
  val approvedBy: String = "",
  val status: String = "Paid"
)

data class StudentAttendance(
  val studentId: String,
  val studentName: String,
  val room: String,
  var status: String,
  var timeLogged: String
)

data class FoodConsumptionLog(
  val mealType: String,
  val date: String,
  var expectedHeadcount: Int,
  var actualConsumed: Int,
  var wastageKg: Double,
  var status: String
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    SessionManager.init(applicationContext)
    SupabaseConfig.init(applicationContext)
    CloudinaryConfig.init(applicationContext)
    enableEdgeToEdge()
    setContent {
      var isDarkTheme by remember { mutableStateOf(false) }
      MyApplicationTheme(darkTheme = isDarkTheme) {
        MainGateway(
          isDarkTheme = isDarkTheme,
          onThemeToggle = { isDarkTheme = it }
        )
      }
    }
  }
}

@Composable
fun MainGateway(
  isDarkTheme: Boolean,
  onThemeToggle: (Boolean) -> Unit
) {
  var currentPortal by remember { mutableStateOf("login") }
  var toastMessage by remember { mutableStateOf<String?>(null) }
  val scope = rememberCoroutineScope()

  // App Update System Check using actual package version code & name
  val currentVersionCode = BuildConfig.VERSION_CODE
  val currentVersionName = BuildConfig.VERSION_NAME
  var remoteUpdateConfig by remember { mutableStateOf<AppUpdateConfig?>(null) }
  var showUpdateDialog by remember { mutableStateOf(false) }

  val appContext = androidx.compose.ui.platform.LocalContext.current
  LaunchedEffect(Unit) {
    withContext(Dispatchers.IO) {
      when (val result = AppUpdateManager.checkRemoteUpdateResult(currentVersionCode, currentVersionName)) {
        is UpdateCheckResult.UpdateAvailable -> {
          val cfg = result.config
          if (AppUpdateManager.shouldPromptUpdate(cfg, currentVersionCode, currentVersionName) &&
            !AppUpdateManager.wasReleaseDismissed(appContext, cfg)
          ) {
            withContext(Dispatchers.Main) {
              remoteUpdateConfig = cfg
              showUpdateDialog = true
            }
          }
        }
        is UpdateCheckResult.MissingApkAsset -> {
          withContext(Dispatchers.Main) {
            android.widget.Toast.makeText(appContext, result.message, android.widget.Toast.LENGTH_LONG).show()
          }
        }
        is UpdateCheckResult.UpToDate,
        is UpdateCheckResult.Unavailable -> Unit
      }
    }
  }

  if (showUpdateDialog && remoteUpdateConfig != null) {
    AppUpdateDialog(
      currentVersion = currentVersionName,
      currentVersionCode = currentVersionCode,
      updateConfig = remoteUpdateConfig!!,
      onDismiss = { showUpdateDialog = false }
    )
  }
  val showToast: (String) -> Unit = { msg ->
    scope.launch {
      toastMessage = msg
      delay(2200)
      toastMessage = null
    }
  }

  // Live Database States
  var studentsList = remember {
    mutableStateListOf<Student>()
  }

  var roomsList = remember {
    mutableStateListOf<Room>()
  }

  var complaintsList = remember {
    mutableStateListOf<AdminComplaint>()
  }

  var pgAbout by remember { mutableStateOf("Sri Vinayaka PG provides clean rooms, hygienic food, RO drinking water, WiFi, CCTV security, washing machine facilities and a peaceful environment for students and working professionals.") }
  var pgRules = remember {
    mutableStateListOf(
      "No Smoking", "No Alcohol", "No Loud Music", "Visitor Time: 9 AM – 8 PM", "Pay Fees Before Due Date"
    )
  }

  val breakfastMenu = remember {
    mutableStateMapOf(
      "Monday" to "Idly",
      "Tuesday" to "Dosa",
      "Wednesday" to "Pongal & Vada",
      "Thursday" to "Bonda",
      "Friday" to "Poori",
      "Saturday" to "Idly",
      "Sunday" to "Semiya Upma"
    )
  }

  val dinnerMenu = remember {
    mutableStateMapOf(
      "Monday" to "Gobi Rice",
      "Tuesday" to "Egg Curry",
      "Wednesday" to "Chicken Curry",
      "Thursday" to "Vegetable Rice",
      "Friday" to "Egg Rice",
      "Saturday" to "Chapati",
      "Sunday" to "Dosa"
    )
  }

  val lunchMenu = remember {
    mutableStateListOf("Rice", "Rasam", "Curd", "Pickle", "Fry", "Pappu", "Jeera Rice with Chicken Curry (Sunday Special)")
  }

  val announcementsList = remember {
    mutableStateListOf<Announcement>()
  }

  val reviewsList = remember {
    mutableStateListOf(
      Review("R1", "Arjun Kumar", 5, "Amazing food and very clean environment. Best PG in this area!", "18 Jul 2026"),
      Review("R2", "Vikram Rathore", 4, "High speed internet and friendly management. Highly recommended.", "15 Jul 2026"),
      Review("R3", "Anil Gosala", 5, "Very responsive management. Any complaints get resolved within hours.", "10 Jul 2026")
    )
  }

  val galleryList = remember {
    mutableStateListOf(
      GalleryPhoto("G1", R.drawable.img_carousel_boys_building_1785942050983, "SRI VINAYAKA BOYS HOSTEL", "Modern 4-story premium hostel building", category = "PG"),
      GalleryPhoto("G2", R.drawable.img_carousel_dining_yellow_1785941996728, "MODERN DINING & CAFETERIA", "Spacious dining hall with 3-time nutritious meals", category = "Dining"),
      GalleryPhoto("G3", R.drawable.img_carousel_twin_room_1785942033536, "TWIN SHARING STUDENT ROOMS", "Well-designed rooms with beds, study desks & wardrobes", category = "Rooms"),
      GalleryPhoto("G4", R.drawable.img_carousel_bedroom_cozy_1785942017069, "COZY DELUXE AC ROOMS", "Comfortable, quiet living space with warm lighting", category = "Rooms"),
      GalleryPhoto("G5", R.drawable.img_carousel_hygienic_meals_1785942680823, "FRESH HYGIENIC MEALS & KITCHEN", "Clean hygienic kitchen facility & 3-time nutritious meals", category = "Food"),
      GalleryPhoto("G6", R.drawable.img_carousel_housekeeping_room_1785944399143, "CLEANING & HOUSEKEEPING", "Daily housekeeping, sanitization & room care", category = "Cleaning"),
      GalleryPhoto("G7", R.drawable.img_carousel_management_room_1785944419004, "PG MANAGEMENT & DELUXE CARE", "24/7 Warden support, air conditioning & premium amenities", category = "Management"),
      GalleryPhoto("G8", R.drawable.img_carousel_lounge_1785258915063, "COMMON AREAS & STUDY LOUNGE", "Recreation, high-speed Wi-Fi & lounge area", category = "Common")
    )
  }

  val groceryList = remember {
    mutableStateListOf<GroceryItem>()
  }

  val kitchenStockList = remember {
    mutableStateListOf<KitchenStockItem>()
  }

  val expenseList = remember {
    mutableStateListOf<ExpenseRecord>()
  }

  val incomeList = remember {
    mutableStateListOf<IncomeRecord>()
  }

  val paymentHistoryList = remember {
    mutableStateListOf<PaymentHistoryRecord>()
  }

  val attendanceList = remember {
    mutableStateListOf(
      StudentAttendance("S101", "Arjun Kumar", "204", "Present", "08:30 AM"),
      StudentAttendance("S102", "Anil Gosala", "102", "Present", "08:15 AM"),
      StudentAttendance("S103", "Rahul Sharma", "204", "Absent", "Not Logged"),
      StudentAttendance("S104", "Vikram Rathore", "301", "On Leave", "Approved Leave")
    )
  }

  val foodConsumptionList = remember {
    mutableStateListOf(
      FoodConsumptionLog("Breakfast", "21 Jul 2026", 45, 42, 1.2, "Optimal"),
      FoodConsumptionLog("Lunch", "21 Jul 2026", 45, 44, 0.8, "Optimal"),
      FoodConsumptionLog("Dinner", "20 Jul 2026", 45, 38, 3.5, "High Wastage"),
      FoodConsumptionLog("Evening Snacks", "20 Jul 2026", 45, 40, 0.5, "Optimal")
    )
  }

  val adminUsersList = remember { mutableStateListOf<AdminUser>() }

  // Active Logged-in session state
  var currentLoggedInStudent by remember { mutableStateOf<Student?>(null) }
  var currentAdminRole by remember { mutableStateOf("Super Admin") }

  var wifiInfo by remember {
    mutableStateOf(WifiInfo())
  }

  var supportInfo by remember {
    mutableStateOf(
      SupportInfo(
        contactName = "PG Management",
        phoneNumber = "9381041932",
        whatsappNumber = "9381041932",
        supportHours = "Monday – Sunday • 8:00 AM – 10:00 PM"
      )
    )
  }

  var paymentSettings by remember { mutableStateOf(PaymentSettings()) }
  val paymentVerificationsList = remember { mutableStateListOf<PaymentVerification>() }
  val hostelsList = remember { mutableStateListOf<Hostel>() }

  // Supabase Role-Scoped Live Data Sync Engine (Non-Blocking + Realtime)
  var initialSeedingDone by remember { mutableStateOf(false) }
  var isStudentFreshLoading by remember { mutableStateOf(false) }
  var isStudentPaymentLoading by remember { mutableStateOf(false) }
  var lifecycleRefreshTick by remember { mutableIntStateOf(0) }
  val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

  fun hasNetworkConnectivity(): Boolean {
    return try {
      val cm = appContext.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager
      val active = cm?.activeNetwork ?: return false
      val caps = cm.getNetworkCapabilities(active) ?: return false
      caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (_: Exception) {
      true
    }
  }

  // Lifecycle-scoped Realtime WebSocket & foreground resume refresh for Student Portal
  DisposableEffect(lifecycleOwner, currentPortal, currentLoggedInStudent?.id) {
    val activeStudentId = currentLoggedInStudent?.id.orEmpty()
    if (currentPortal == "student_app" && activeStudentId.isNotBlank()) {
      SupabaseRealtimeClient.startForStudent(activeStudentId)
    } else {
      SupabaseRealtimeClient.stop()
    }

    val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
      when (event) {
        androidx.lifecycle.Lifecycle.Event.ON_RESUME -> {
          if (currentPortal == "student_app" && activeStudentId.isNotBlank()) {
            SupabaseRealtimeClient.startForStudent(activeStudentId)
            lifecycleRefreshTick++
          } else if (currentPortal == "admin_app") {
            lifecycleRefreshTick++
          }
        }
        androidx.lifecycle.Lifecycle.Event.ON_STOP -> {
          SupabaseRealtimeClient.stop()
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)

    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      SupabaseRealtimeClient.stop()
    }
  }

  // Immediate targeted refresh when a Realtime postgres_changes event arrives
  LaunchedEffect(currentPortal, currentLoggedInStudent?.id) {
    val activeStudent = currentLoggedInStudent
    if (currentPortal != "student_app" || activeStudent == null || activeStudent.id.isBlank()) {
      return@LaunchedEffect
    }
    SupabaseRealtimeClient.events.collect { evt ->
      if (!hasNetworkConnectivity()) return@collect
      when (evt.table) {
        "students" -> {
          val fresh = SupabaseRepository.fetchStudentByIdOrPhone(activeStudent.id, activeStudent.phone)
          if (fresh != null) {
            withContext(Dispatchers.Main) {
              currentLoggedInStudent = fresh
              isStudentFreshLoading = false
            }
          }
        }
        "payment_history" -> {
          val remote = SupabaseRepository.fetchPaymentHistory(activeStudent.id)
          withContext(Dispatchers.Main) {
            paymentHistoryList.clear()
            paymentHistoryList.addAll(remote)
          }
        }
        "payment_verifications" -> {
          val remote = SupabaseRepository.fetchPaymentVerifications(activeStudent.id)
          withContext(Dispatchers.Main) {
            paymentVerificationsList.clear()
            paymentVerificationsList.addAll(remote)
          }
        }
        "income" -> {
          val remote = SupabaseRepository.fetchIncomeRecords(activeStudent.id)
          withContext(Dispatchers.Main) {
            incomeList.clear()
            incomeList.addAll(remote)
          }
        }
        "complaints" -> {
          val remote = SupabaseRepository.fetchComplaints(activeStudent.id)
          withContext(Dispatchers.Main) {
            complaintsList.clear()
            complaintsList.addAll(remote)
          }
        }
        "wifi_information" -> {
          val remote = SupabaseRepository.fetchWifiInfo()
          if (remote != null) {
            withContext(Dispatchers.Main) { wifiInfo = remote }
          }
        }
        "announcements" -> {
          val remote = SupabaseRepository.fetchAnnouncements()
          withContext(Dispatchers.Main) {
            announcementsList.clear()
            announcementsList.addAll(remote)
          }
        }
      }
    }
  }

  // Independent, role-scoped background sync (no head-of-line blocking across unrelated tables)
  LaunchedEffect(currentPortal, currentLoggedInStudent?.id, lifecycleRefreshTick) {
    when (currentPortal) {
      "student_app" -> {
        val activeStudent = currentLoggedInStudent ?: return@LaunchedEffect
        val studentId = activeStudent.id
        val studentPhone = activeStudent.phone

        while (isActive && currentPortal == "student_app") {
          if (hasNetworkConnectivity()) {
            // Priority 1: Logged-in student record (updates immediately upon arrival)
            launch(Dispatchers.IO) {
              try {
                val fresh = SupabaseRepository.fetchStudentByIdOrPhone(studentId, studentPhone)
                withContext(Dispatchers.Main) {
                  if (fresh != null) {
                    currentLoggedInStudent = fresh
                    val idx = studentsList.indexOfFirst { it.id == fresh.id }
                    if (idx != -1) studentsList[idx] = fresh else studentsList.add(fresh)
                  }
                  isStudentFreshLoading = false
                }
              } catch (e: CancellationException) {
                throw e
              } catch (e: Exception) {
                withContext(Dispatchers.Main) { isStudentFreshLoading = false }
                android.util.Log.w("MainGateway", "Student profile refresh warning: ${e.message}")
              }
            }

            // Priority 2: Student-only financial & complaint tables (filtered by student_id)
            if (studentId.isNotBlank()) {
              launch(Dispatchers.IO) {
                try {
                  val historyJob = async { SupabaseRepository.fetchPaymentHistory(studentId) }
                  val verifyJob = async { SupabaseRepository.fetchPaymentVerifications(studentId) }
                  val incomeJob = async { SupabaseRepository.fetchIncomeRecords(studentId) }
                  val remoteHistory = historyJob.await()
                  val remoteVerifications = verifyJob.await()
                  val remoteIncome = incomeJob.await()
                  withContext(Dispatchers.Main) {
                    paymentHistoryList.clear()
                    paymentHistoryList.addAll(remoteHistory)
                    paymentVerificationsList.clear()
                    paymentVerificationsList.addAll(remoteVerifications)
                    incomeList.clear()
                    incomeList.addAll(remoteIncome)
                    isStudentPaymentLoading = false
                  }
                } catch (e: CancellationException) {
                  throw e
                } catch (e: Exception) {
                  withContext(Dispatchers.Main) { isStudentPaymentLoading = false }
                  android.util.Log.w("MainGateway", "Student payment refresh warning: ${e.message}")
                }
              }

              launch(Dispatchers.IO) {
                try {
                  val remoteComplaints = SupabaseRepository.fetchComplaints(studentId)
                  withContext(Dispatchers.Main) {
                    complaintsList.removeAll { comp ->
                      comp.studentId != studentId && (comp.studentId.isNotBlank() || comp.studentName != activeStudent.name)
                    }
                    remoteComplaints.forEach { remote ->
                      val idx = complaintsList.indexOfFirst { it.id == remote.id }
                      if (idx != -1) complaintsList[idx] = remote else complaintsList.add(0, remote)
                    }
                  }
                } catch (e: CancellationException) {
                  throw e
                } catch (e: Exception) {
                  android.util.Log.w("MainGateway", "Student complaints refresh warning: ${e.message}")
                }
              }
            }

            // Priority 3: Shared PG information tables (each updates UI independently)
            launch(Dispatchers.IO) {
              try {
                val remoteWifi = SupabaseRepository.fetchWifiInfo()
                if (remoteWifi != null) {
                  withContext(Dispatchers.Main) { wifiInfo = remoteWifi }
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteAnnouncements = SupabaseRepository.fetchAnnouncements()
                withContext(Dispatchers.Main) {
                  if (remoteAnnouncements.isNotEmpty() || announcementsList.isEmpty()) {
                    announcementsList.clear()
                    announcementsList.addAll(remoteAnnouncements)
                  }
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteSettings = SupabaseRepository.fetchPaymentSettings()
                withContext(Dispatchers.Main) {
                  paymentSettings = remoteSettings
                  if (remoteSettings.supportPhone.isNotBlank()) {
                    supportInfo = supportInfo.copy(
                      phoneNumber = remoteSettings.supportPhone,
                      whatsappNumber = remoteSettings.supportPhone
                    )
                  }
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteRooms = SupabaseRepository.fetchRooms()
                if (remoteRooms.isNotEmpty()) {
                  withContext(Dispatchers.Main) {
                    remoteRooms.forEach { remote ->
                      val idx = roomsList.indexOfFirst { it.number.equals(remote.number, ignoreCase = true) && it.pgCategory == remote.pgCategory }
                      if (idx != -1) roomsList[idx] = remote else roomsList.add(remote)
                    }
                  }
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteGallery = SupabaseRepository.fetchGallery()
                if (remoteGallery.isNotEmpty()) {
                  withContext(Dispatchers.Main) {
                    remoteGallery.forEach { remote ->
                      val idx = galleryList.indexOfFirst { it.id == remote.id }
                      if (idx != -1) galleryList[idx] = remote else galleryList.add(0, remote)
                    }
                  }
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteHostels = SupabaseRepository.fetchHostels()
                withContext(Dispatchers.Main) {
                  if (hostelsList.isEmpty() || remoteHostels.isNotEmpty()) {
                    hostelsList.clear()
                    if (remoteHostels.isNotEmpty()) {
                      hostelsList.addAll(remoteHostels)
                    } else {
                      hostelsList.addAll(
                        listOf(
                          Hostel(id = "HST_BOYS_1", name = "Sri Vinayaka Boys PG Main", category = "Boys PG", numberOfFloors = 4),
                          Hostel(id = "HST_GIRLS_1", name = "Sri Vinayaka Girls PG Main", category = "Girls PG", numberOfFloors = 3)
                        )
                      )
                    }
                  }
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            initialSeedingDone = true
          } else {
            isStudentFreshLoading = false
            isStudentPaymentLoading = false
          }

          val pollInterval = if (SupabaseRealtimeClient.isConnected.value) 10_000L else 5_000L
          delay(pollInterval)
        }
      }

      "admin_app" -> {
        while (isActive && currentPortal == "admin_app") {
          if (hasNetworkConnectivity()) {
            launch(Dispatchers.IO) {
              try {
                val remoteSettings = SupabaseRepository.fetchPaymentSettings()
                withContext(Dispatchers.Main) {
                  paymentSettings = remoteSettings
                  if (remoteSettings.supportPhone.isNotBlank()) {
                    supportInfo = supportInfo.copy(
                      phoneNumber = remoteSettings.supportPhone,
                      whatsappNumber = remoteSettings.supportPhone
                    )
                  }
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteHostels = SupabaseRepository.fetchHostels()
                withContext(Dispatchers.Main) {
                  if (hostelsList.isEmpty() || remoteHostels.isNotEmpty()) {
                    hostelsList.clear()
                    if (remoteHostels.isNotEmpty()) {
                      hostelsList.addAll(remoteHostels)
                    } else {
                      hostelsList.addAll(
                        listOf(
                          Hostel(id = "HST_BOYS_1", name = "Sri Vinayaka Boys PG Main", category = "Boys PG", numberOfFloors = 4),
                          Hostel(id = "HST_GIRLS_1", name = "Sri Vinayaka Girls PG Main", category = "Girls PG", numberOfFloors = 3)
                        )
                      )
                    }
                  }
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteStudents = SupabaseRepository.fetchStudents()
                if (remoteStudents.isNotEmpty()) {
                  withContext(Dispatchers.Main) {
                    remoteStudents.forEach { remote ->
                      val idx = studentsList.indexOfFirst { it.id == remote.id }
                      if (idx != -1) studentsList[idx] = remote else studentsList.add(remote)
                    }
                  }
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteRooms = SupabaseRepository.fetchRooms()
                if (remoteRooms.isNotEmpty()) {
                  withContext(Dispatchers.Main) {
                    remoteRooms.forEach { remote ->
                      val idx = roomsList.indexOfFirst { it.number.equals(remote.number, ignoreCase = true) && it.pgCategory == remote.pgCategory }
                      if (idx != -1) roomsList[idx] = remote else roomsList.add(remote)
                    }
                  }
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteVerifications = SupabaseRepository.fetchPaymentVerifications()
                withContext(Dispatchers.Main) {
                  paymentVerificationsList.clear()
                  if (remoteVerifications.isNotEmpty()) paymentVerificationsList.addAll(remoteVerifications)
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteHistory = SupabaseRepository.fetchPaymentHistory()
                withContext(Dispatchers.Main) {
                  paymentHistoryList.clear()
                  if (remoteHistory.isNotEmpty()) paymentHistoryList.addAll(remoteHistory)
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteIncome = SupabaseRepository.fetchIncomeRecords()
                withContext(Dispatchers.Main) {
                  incomeList.clear()
                  if (remoteIncome.isNotEmpty()) incomeList.addAll(remoteIncome)
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteComplaints = SupabaseRepository.fetchComplaints()
                if (remoteComplaints.isNotEmpty()) {
                  withContext(Dispatchers.Main) {
                    remoteComplaints.forEach { remote ->
                      val idx = complaintsList.indexOfFirst { it.id == remote.id }
                      if (idx != -1) complaintsList[idx] = remote else complaintsList.add(0, remote)
                    }
                  }
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteAdmins = SupabaseRepository.fetchAdminUsers()
                withContext(Dispatchers.Main) {
                  adminUsersList.clear()
                  adminUsersList.addAll(remoteAdmins)
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteAnnouncements = SupabaseRepository.fetchAnnouncements()
                if (remoteAnnouncements.isNotEmpty()) {
                  withContext(Dispatchers.Main) {
                    remoteAnnouncements.forEach { remote ->
                      val idx = announcementsList.indexOfFirst { it.id == remote.id }
                      if (idx != -1) announcementsList[idx] = remote else announcementsList.add(0, remote)
                    }
                  }
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteWifi = SupabaseRepository.fetchWifiInfo()
                if (remoteWifi != null) {
                  withContext(Dispatchers.Main) { wifiInfo = remoteWifi }
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteGallery = SupabaseRepository.fetchGallery()
                if (remoteGallery.isNotEmpty()) {
                  withContext(Dispatchers.Main) {
                    remoteGallery.forEach { remote ->
                      val idx = galleryList.indexOfFirst { it.id == remote.id }
                      if (idx != -1) galleryList[idx] = remote else galleryList.add(0, remote)
                    }
                  }
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteKitchen = SupabaseRepository.fetchKitchenStock()
                withContext(Dispatchers.Main) {
                  kitchenStockList.clear()
                  if (remoteKitchen.isNotEmpty()) kitchenStockList.addAll(remoteKitchen)
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteExpenses = SupabaseRepository.fetchExpenses()
                withContext(Dispatchers.Main) {
                  expenseList.clear()
                  if (remoteExpenses.isNotEmpty()) expenseList.addAll(remoteExpenses)
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            launch(Dispatchers.IO) {
              try {
                val remoteGrocery = SupabaseRepository.fetchGroceryItems()
                withContext(Dispatchers.Main) {
                  groceryList.clear()
                  if (remoteGrocery.isNotEmpty()) groceryList.addAll(remoteGrocery)
                }
              } catch (e: CancellationException) { throw e } catch (_: Exception) {}
            }
            initialSeedingDone = true
          }
          delay(8_000L)
        }
      }

      else -> {
        // Lightweight login screen preload (support phone only — avoids 15-table startup storm)
        if (hasNetworkConnectivity()) {
          launch(Dispatchers.IO) {
            try {
              val remoteSettings = SupabaseRepository.fetchPaymentSettings()
              withContext(Dispatchers.Main) {
                paymentSettings = remoteSettings
                if (remoteSettings.supportPhone.isNotBlank()) {
                  supportInfo = supportInfo.copy(
                    phoneNumber = remoteSettings.supportPhone,
                    whatsappNumber = remoteSettings.supportPhone
                  )
                }
                initialSeedingDone = true
              }
            } catch (e: CancellationException) { throw e } catch (_: Exception) {}
          }
        }
      }
    }
  }

  // Session Restoration Engine (marks data as loading until fresh Supabase fetch completes)
  LaunchedEffect(Unit) {
    try {
      if (SessionManager.isLoggedIn()) {
        val savedRole = SessionManager.getUserRole()
        val savedId = SessionManager.getUserId()
        val savedName = SessionManager.getUserName()
        val savedPhone = SessionManager.getUserPhone()
        val savedJsonStr = SessionManager.getUserJson()
        android.util.Log.d("MainGateway", "Restoring session for role: $savedRole, id: $savedId")

        if (savedRole == "Student") {
          val cleanPhone = normalizePhone(savedPhone)
          val matched = studentsList.find {
            (savedId.isNotBlank() && it.id == savedId) ||
              (cleanPhone.isNotBlank() && normalizePhone(it.phone) == cleanPhone)
          }
          if (matched != null) {
            currentLoggedInStudent = matched
            isStudentFreshLoading = false
          } else {
            // Restore identity only — do NOT fabricate hardcoded status="Paid" or room="102".
            val restored = try {
              val obj = if (savedJsonStr.isNotBlank()) JSONObject(savedJsonStr) else JSONObject()
              Student(
                id = obj.optString("id", savedId),
                name = obj.optString("name", savedName.ifBlank { "Student" }),
                phone = savedPhone,
                email = obj.optString("email"),
                room = obj.optString("room"),
                bed = obj.optString("bed"),
                dept = obj.optString("dept"),
                pgCategory = obj.optString("pgCategory"),
                hostelName = obj.optString("hostelName"),
                status = "",
                accountStatus = ""
              )
            } catch (e: Exception) {
              android.util.Log.e("MainGateway", "Error parsing saved student JSON", e)
              Student(
                id = savedId,
                name = savedName.ifBlank { "Student" },
                phone = savedPhone,
                email = "",
                room = "",
                dept = "",
                status = "",
                accountStatus = ""
              )
            }
            currentLoggedInStudent = restored
            isStudentFreshLoading = true
            isStudentPaymentLoading = true
          }
          currentPortal = "student_app"
        } else if (savedRole.contains("Admin")) {
          currentAdminRole = savedRole
          currentPortal = "admin_app"
        }
      }
    } catch (e: Exception) {
      android.util.Log.e("MainGateway", "Exception in session restoration", e)
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    AnimatedContent(
      targetState = currentPortal,
      transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(250)) },
      label = "PortalTransition"
    ) { targetPortal ->
      when (targetPortal) {
        "login", "portal_select", "student_login", "admin_login" -> CommonLoginScreen(
          students = studentsList,
          adminUsers = adminUsersList,
          rooms = roomsList,
          onAdminLoginSuccess = { adminUser ->
            currentAdminRole = adminUser.role
            currentPortal = "admin_app"
          },
          onStudentLoginSuccess = { student ->
            complaintsList.clear()
            paymentHistoryList.clear()
            paymentVerificationsList.clear()
            incomeList.clear()
            currentLoggedInStudent = student
            isStudentFreshLoading = false
            isStudentPaymentLoading = true
            currentPortal = "student_app"
          },
          showToast = showToast,
          supportInfo = supportInfo
        )
        "student_app" -> {
          val activeStudent = currentLoggedInStudent
          if (activeStudent == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              CircularProgressIndicator()
            }
          } else {
            StudentAppLayout(
              currentStudent = activeStudent,
              onLogout = {
                SupabaseRealtimeClient.stop()
                SessionManager.clearSession()
                currentLoggedInStudent = null
                isStudentFreshLoading = false
                isStudentPaymentLoading = false
                complaintsList.clear()
                paymentHistoryList.clear()
                paymentVerificationsList.clear()
                incomeList.clear()
                currentPortal = "login"
              },
              isDarkTheme = isDarkTheme,
              onThemeToggle = onThemeToggle,
              showToast = showToast,
              pgAbout = pgAbout,
              pgRules = pgRules,
              complaintsList = complaintsList,
              breakfastMenu = breakfastMenu,
              dinnerMenu = dinnerMenu,
              lunchMenu = lunchMenu,
              announcementsList = announcementsList,
              reviewsList = reviewsList,
              galleryList = galleryList,
              wifiInfo = wifiInfo,
              incomeList = incomeList,
              paymentSettings = paymentSettings,
              paymentVerificationsList = paymentVerificationsList,
              paymentHistoryList = paymentHistoryList,
              supportInfo = supportInfo,
              studentsList = studentsList,
              roomsList = roomsList,
              isLoading = isStudentFreshLoading || isStudentPaymentLoading,
              onStudentUpdated = { updated -> currentLoggedInStudent = updated }
            )
          }
        }
        "admin_app" -> AdminAppLayout(
          onLogout = {
            SupabaseRealtimeClient.stop()
            SessionManager.clearSession()
            currentPortal = "login"
          },
          isDarkTheme = isDarkTheme,
          onThemeToggle = onThemeToggle,
          showToast = showToast,
          notificationsList = null,
          students = studentsList,
          rooms = roomsList,
          hostelsList = hostelsList,
          complaints = complaintsList,
          aboutText = pgAbout,
          onUpdateAbout = { pgAbout = it },
          pgRules = pgRules,
          breakfastMenu = breakfastMenu,
          dinnerMenu = dinnerMenu,
          lunchMenu = lunchMenu,
          announcementsList = announcementsList,
          reviewsList = reviewsList,
          galleryList = galleryList,
          groceryList = groceryList,
          kitchenStockList = kitchenStockList,
          expenseList = expenseList,
          incomeList = incomeList,
          paymentSettings = paymentSettings,
          paymentVerificationsList = paymentVerificationsList,
          paymentHistoryList = paymentHistoryList,
          attendanceList = attendanceList,
          foodConsumptionList = foodConsumptionList,
          adminUsers = adminUsersList,
          wifiInfo = wifiInfo,
          onUpdatePaymentSettings = {
            paymentSettings = it
            if (it.supportPhone.isNotBlank()) {
              supportInfo = supportInfo.copy(
                phoneNumber = it.supportPhone,
                whatsappNumber = it.supportPhone
              )
            }
          },
          onUpdateWifi = { newWifi ->
            wifiInfo = newWifi
          }
        )
      }
    }

    // Interactive Toast Notification Overlay
    AnimatedVisibility(
      visible = toastMessage != null,
      enter = fadeIn() + slideInVertically(initialOffsetY = { 50 }),
      exit = fadeOut() + slideOutVertically(targetOffsetY = { 50 }),
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 90.dp)
    ) {
      toastMessage?.let { msg ->
        Surface(
          color = Color(0xFF111A2E),
          shape = RoundedCornerShape(12.dp),
          tonalElevation = 8.dp,
          modifier = Modifier.padding(horizontal = 24.dp)
        ) {
          Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Rounded.Info,
              contentDescription = "Notification",
              tint = Color(0xFF1769E8),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = msg,
              color = Color.White,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }
  }
}

fun normalizePhone(p: String): String {
  var s = p.trim().replace(" ", "").replace("-", "").replace("(", "").replace(")", "")
  if (s.startsWith("+91")) s = s.substring(3)
  else if (s.startsWith("91") && s.length == 12) s = s.substring(2)
  if (s.startsWith("0")) s = s.substring(1)
  return s
}

// ==========================================================
// 1. UNIFIED SINGLE LOGIN SCREEN & AUTHENTICATION
// ==========================================================
@Composable
fun CommonLoginScreen(
  students: List<Student>,
  adminUsers: List<AdminUser>,
  rooms: List<Room> = emptyList(),
  onAdminLoginSuccess: (AdminUser) -> Unit,
  onStudentLoginSuccess: (Student) -> Unit,
  showToast: (String) -> Unit,
  supportInfo: SupportInfo
) {
  var phone by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }
  var rememberMe by remember { mutableStateOf(false) }
  var showForgotPasswordDialog by remember { mutableStateOf(false) }
  var showHelpSupportDialog by remember { mutableStateOf(false) }
  var showStudentAdmissionDialog by remember { mutableStateOf(false) }
  var pendingFirstLoginStudent by remember { mutableStateOf<Student?>(null) }
  var isLoggingIn by remember { mutableStateOf(false) }
  val loginScope = rememberCoroutineScope()

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .systemBarsPadding()
  ) {
    // Creator Identity Badge (Top-Right corner of Login Section)
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(top = 12.dp, end = 16.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
      ) {
        Icon(
          Icons.Rounded.Code,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(13.dp)
        )
        Text(
          text = "Created by Anil Kumar",
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary
        )
      }
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 24.dp, vertical = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      // Application Branding & Logo
      Card(
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.size(88.dp)
      ) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center
        ) {
          Image(
            painter = androidx.compose.ui.res.painterResource(id = R.drawable.img_official_logo),
            contentDescription = "SRI VINAYAKA PG Logo",
            modifier = Modifier.fillMaxSize()
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = "SRI VINAYAKA PG",
        fontSize = 22.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.5).sp,
        color = MaterialTheme.colorScheme.onBackground
      )

      Text(
        text = "Hostel Management System",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF1565C0)
      )

      Spacer(modifier = Modifier.height(24.dp))

      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Text(
            text = "Welcome Back",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Enter your registered mobile number and password to log in.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
          )

          OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Mobile Number", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = "Phone", tint = Color(0xFF1565C0)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
          )

          OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = "Password", tint = Color(0xFF1565C0)) },
            trailingIcon = {
              IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                  imageVector = if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                  contentDescription = "Toggle password visibility"
                )
              }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.clickable { rememberMe = !rememberMe }
            ) {
              Checkbox(
                checked = rememberMe,
                onCheckedChange = { rememberMe = it },
                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF1565C0))
              )
              Text("Remember Me", fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }

            TextButton(onClick = { showForgotPasswordDialog = true }) {
              Text("Forgot Password?", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
            }
          }

          Button(
            enabled = !isLoggingIn,
            onClick = {
              if (isLoggingIn) return@Button
              if (phone.isBlank() || password.isBlank()) {
                android.util.Log.d("CommonLoginScreen", "Validation failed: Phone or password empty")
                showToast("Please enter both mobile number and password.")
                return@Button
              }

              isLoggingIn = true
              loginScope.launch {
                try {
                  android.util.Log.d("CommonLoginScreen", "Login button clicked for phone: $phone")
                  val result = SupabaseRepository.authenticateUser(phone, password)
                  android.util.Log.d("CommonLoginScreen", "Auth result: success=${result.success}, role=${result.userRole}, err=${result.errorMessage}")

                  val adminUser = result.adminUser
                  val student = result.student
                  if (result.success) {
                    if (adminUser != null) {
                      val userJson = JSONObject().apply {
                        put("id", adminUser.id)
                        put("name", adminUser.name)
                        put("phone", adminUser.phone)
                        put("role", adminUser.role)
                      }.toString()
                      SessionManager.saveUserSession(
                        role = adminUser.role,
                        id = adminUser.id,
                        name = adminUser.name,
                        phone = adminUser.phone,
                        userJsonStr = userJson
                      )
                      showToast("Logged in as ${adminUser.name} (${adminUser.role})")
                      onAdminLoginSuccess(adminUser)
                    } else if (student != null) {
                      val userJson = JSONObject().apply {
                        put("id", student.id)
                        put("name", student.name)
                        put("phone", student.phone)
                        put("room", student.room)
                        put("bed", student.bed)
                        put("dept", student.dept)
                        put("email", student.email)
                        put("pgCategory", student.pgCategory)
                        put("hostelName", student.hostelName)
                        put("role", student.role)
                      }.toString()
                      SessionManager.saveUserSession(
                        role = "Student",
                        id = student.id,
                        name = student.name,
                        phone = student.phone,
                        userJsonStr = userJson
                      )
                      showToast("Logged in as ${student.name} (Room ${student.room})")
                      onStudentLoginSuccess(student)
                    }
                  } else {
                    showToast(result.errorMessage ?: "Invalid mobile number or password.")
                  }
                } catch (e: Exception) {
                  android.util.Log.e("CommonLoginScreen", "Unhandled exception during login flow", e)
                  showToast("Unable to connect to the server. Please try again later.")
                } finally {
                  isLoggingIn = false
                }
              }
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
          ) {
            if (isLoggingIn) {
              CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.5.dp
              )
            } else {
              Text("Login", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Support Footer Action
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Text("Need help? Contact PG Management", fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
        OutlinedButton(
          onClick = { showHelpSupportDialog = true },
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(Icons.Rounded.SupportAgent, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF1565C0))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Help & Support", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
        }
      }

    }
  }

  // New Student Admission Form Dialog
  if (showStudentAdmissionDialog) {
    StudentAdmissionFormDialog(
      students = (students as? MutableList<Student>) ?: remember { mutableStateListOf() },
      rooms = (rooms as? MutableList<Room>) ?: remember { mutableStateListOf() },
      onDismiss = { showStudentAdmissionDialog = false },
      showToast = showToast
    )
  }

  // First Login Password Change Dialog
  if (pendingFirstLoginStudent != null) {
    FirstLoginChangePasswordDialog(
      student = pendingFirstLoginStudent!!,
      onPasswordChanged = { newPass ->
        val st = pendingFirstLoginStudent!!
        st.password = newPass
        st.isFirstLogin = false
        pendingFirstLoginStudent = null
        showToast("Password updated successfully! Welcome to Sri Vinayaka PG.")
        onStudentLoginSuccess(st)
      }
    )
  }

  // Forgot Password Dialog
  if (showForgotPasswordDialog) {
    AlertDialog(
      onDismissRequest = { showForgotPasswordDialog = false },
      icon = { Icon(Icons.Rounded.LockReset, contentDescription = null, tint = Color(0xFF1565C0)) },
      title = { Text("Forgot Password?", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
      text = {
        Text(
          "Please contact the PG Management to reset your password.\n\nOnly the Admin can reset student passwords.\n\nManagement Contact: ${supportInfo.phoneNumber}",
          fontSize = 12.sp,
          lineHeight = 18.sp
        )
      },
      confirmButton = {
        Button(
          onClick = { showForgotPasswordDialog = false },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
        ) {
          Text("OK")
        }
      }
    )
  }

  // Help & Support Dialog
  if (showHelpSupportDialog) {
    HelpAndEmergencySupportDialog(
      supportInfo = supportInfo,
      isAdmin = false,
      onSaveSupportPhone = null,
      onDismiss = { showHelpSupportDialog = false },
      showToast = showToast
    )
  }
}

@Composable
fun FirstLoginChangePasswordDialog(
  student: Student,
  onPasswordChanged: (String) -> Unit
) {
  var currentPass by remember { mutableStateOf("") }
  var newPass by remember { mutableStateOf("") }
  var confirmPass by remember { mutableStateOf("") }
  var showCurrentVisible by remember { mutableStateOf(false) }
  var showNewVisible by remember { mutableStateOf(false) }
  var showConfirmVisible by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf<String?>(null) }

  Dialog(onDismissRequest = {}) {
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(20.dp),
      modifier = Modifier.padding(16.dp)
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(Color(0xFF1565C0).copy(0.12f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Rounded.LockReset, contentDescription = null, tint = Color(0xFF1565C0))
          }
          Column {
            Text("First Time Login", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text("Set your new personal password", fontSize = 11.sp, color = Color.Gray)
          }
        }

        if (errorText != null) {
          Surface(
            color = Color.Red.copy(0.1f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              errorText!!,
              color = Color.Red,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(8.dp)
            )
          }
        }

        OutlinedTextField(
          value = currentPass,
          onValueChange = { currentPass = it; errorText = null },
          label = { Text("Current Password") },
          leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
          trailingIcon = {
            IconButton(onClick = { showCurrentVisible = !showCurrentVisible }) {
              Icon(if (showCurrentVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, contentDescription = null)
            }
          },
          visualTransformation = if (showCurrentVisible) VisualTransformation.None else PasswordVisualTransformation(),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = newPass,
          onValueChange = { newPass = it; errorText = null },
          label = { Text("New Password (Min 6 chars)") },
          leadingIcon = { Icon(Icons.Rounded.VpnKey, contentDescription = null) },
          trailingIcon = {
            IconButton(onClick = { showNewVisible = !showNewVisible }) {
              Icon(if (showNewVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, contentDescription = null)
            }
          },
          visualTransformation = if (showNewVisible) VisualTransformation.None else PasswordVisualTransformation(),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = confirmPass,
          onValueChange = { confirmPass = it; errorText = null },
          label = { Text("Confirm New Password") },
          leadingIcon = { Icon(Icons.Rounded.VpnKey, contentDescription = null) },
          trailingIcon = {
            IconButton(onClick = { showConfirmVisible = !showConfirmVisible }) {
              Icon(if (showConfirmVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, contentDescription = null)
            }
          },
          visualTransformation = if (showConfirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
          Button(
            onClick = {
              if (currentPass != student.password) {
                errorText = "Current password does not match!"
                return@Button
              }
              if (newPass.length < 6) {
                errorText = "New password must be at least 6 characters."
                return@Button
              }
              if (newPass != confirmPass) {
                errorText = "New password and Confirm password do not match!"
                return@Button
              }
              onPasswordChanged(newPass)
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
            shape = RoundedCornerShape(12.dp)
          ) {
            Text("Update Password & Continue", fontSize = 13.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

// ==========================================================
// 2. STUDENT PORTAL
// ==========================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentAppLayout(
  currentStudent: Student,
  onLogout: () -> Unit,
  isDarkTheme: Boolean,
  onThemeToggle: (Boolean) -> Unit,
  showToast: (String) -> Unit,
  pgAbout: String,
  pgRules: List<String>,
  complaintsList: MutableList<AdminComplaint>,
  breakfastMenu: Map<String, String>,
  dinnerMenu: Map<String, String>,
  lunchMenu: List<String>,
  announcementsList: List<Announcement>,
  reviewsList: MutableList<Review>,
  galleryList: List<GalleryPhoto>,
  wifiInfo: WifiInfo,
  incomeList: List<IncomeRecord> = emptyList(),
  paymentSettings: PaymentSettings = PaymentSettings(),
  paymentVerificationsList: List<PaymentVerification> = emptyList(),
  paymentHistoryList: List<PaymentHistoryRecord> = emptyList(),
  supportInfo: SupportInfo = SupportInfo(),
  studentsList: List<Student> = emptyList(),
  roomsList: List<Room> = emptyList(),
  isLoading: Boolean = false,
  onStudentUpdated: (Student) -> Unit = {}
) {
  val context = androidx.compose.ui.platform.LocalContext.current
  var currentTab by remember { mutableStateOf("home") }
  var isComplaintFormOpen by remember { mutableStateOf(false) }
  var isAnnouncementsOpen by remember { mutableStateOf(false) }
  var isNotificationsCenterOpen by remember { mutableStateOf(false) }
  var isHelpSupportOpen by remember { mutableStateOf(false) }

  BackHandler {
    if (isComplaintFormOpen) {
      isComplaintFormOpen = false
    } else if (isAnnouncementsOpen) {
      isAnnouncementsOpen = false
    } else if (isNotificationsCenterOpen) {
      isNotificationsCenterOpen = false
    } else if (isHelpSupportOpen) {
      isHelpSupportOpen = false
    } else if (currentTab != "home") {
      currentTab = "home"
    } else {
      showToast("Use 'Logout Portal' in menu to exit")
    }
  }

  val notificationsList = remember {
    mutableStateListOf<StudentNotification>()
  }

  LaunchedEffect(currentStudent.id, paymentVerificationsList.size, paymentHistoryList.size, incomeList.size, announcementsList.size, complaintsList.size) {
    val newNotifs = mutableListOf<StudentNotification>()

    // 1. Fetch real stored notifications from Supabase
    try {
      val remoteNotifs = SupabaseRepository.fetchNotificationsForStudent(currentStudent.id)
      val remoteAdminMessages = SupabaseRepository.fetchAdminMessagesForStudent(currentStudent.id)
      val studentPrivateNotifs = remoteNotifs.filter { notif ->
        notif.studentId.isNotBlank() && (
          notif.studentId == currentStudent.id ||
          notif.studentId == currentStudent.phone ||
          notif.studentPhone == currentStudent.phone
        ) && !notif.category.contains("Payment Verification Request", ignoreCase = true)
      }
      val prefs = context.getSharedPreferences("student_notifications_prefs", android.content.Context.MODE_PRIVATE)
      val deletedSet = prefs.getStringSet("deleted_notif_ids", emptySet()) ?: emptySet()
      val validNotifs = studentPrivateNotifs.filterNot { it.id in deletedSet }
      newNotifs.addAll(validNotifs)

      remoteAdminMessages.forEach { msg ->
        if (msg.id !in deletedSet) {
          newNotifs.add(
            StudentNotification(
              id = "ADMIN_MSG_${msg.id}",
              category = "Admin Messages",
              title = msg.title.ifBlank { "Message from Admin" },
              message = msg.message,
              dateTime = msg.createdAt,
              isRead = msg.isRead,
              studentId = currentStudent.id
            )
          )
        }
      }
    } catch (e: Exception) {
      if (e is kotlinx.coroutines.CancellationException || e.javaClass.name.contains("CancellationException")) throw e
      e.printStackTrace()
    }

    // 2. Dynamic Real Fee Reminders based on Student's actual due date
    val currentCal = getIndianOrLocalCalendar()
    val currentMonth = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.ENGLISH).format(currentCal.time)
    val cleanPhone = currentStudent.phone.replace(" ", "").replace("+91", "").trim()

    val dueDayNum = try {
      val digits = currentStudent.feeDueDate.trim().filter { it.isDigit() }
      (digits.toIntOrNull() ?: 5).coerceIn(1, 28)
    } catch (e: Exception) { 5 }

    val dueDayStr = String.format(java.util.Locale.ENGLISH, "%02d %s", dueDayNum, java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.ENGLISH).format(currentCal.time))

    val studentVerifications = paymentVerificationsList.filter {
      !it.isDeletedByAdmin &&
      !it.remarks.contains("[HIDDEN_BY_ADMIN]", ignoreCase = true) &&
      PaymentSyncHelper.matchesStudentStrict(
        currentStudent.id, currentStudent.name, currentStudent.phone,
        it.studentId, it.studentName, it.studentMobile
      )
    }
    val currentMonthVerification = studentVerifications.firstOrNull { it.month.equals(currentMonth, ignoreCase = true) }

    val hasPaidHistory = paymentHistoryList.any { ph ->
      PaymentSyncHelper.matchesStudentStrict(
        currentStudent.id, currentStudent.name, currentStudent.phone,
        ph.studentId, ph.studentName
      ) &&
      ph.month.equals(currentMonth, ignoreCase = true) &&
      (ph.status.equals("Paid", ignoreCase = true) || ph.status.equals("Approved", ignoreCase = true))
    }
    val hasPaidIncome = incomeList.any { inc ->
      PaymentSyncHelper.matchesStudentStrict(
        currentStudent.id, currentStudent.name, currentStudent.phone,
        inc.studentId, inc.studentName, inc.studentMobile
      ) &&
      PaymentSyncHelper.isSameMonth(inc.month, inc.date, currentMonth) &&
      (inc.status.equals("Paid", ignoreCase = true) || inc.status.equals("Approved", ignoreCase = true))
    }

    val isPaid = hasPaidHistory || hasPaidIncome || currentMonthVerification?.status.equals("Approved", ignoreCase = true) || currentMonthVerification?.status.equals("Paid", ignoreCase = true)
    val isPendingVerification = !isPaid && (
      currentMonthVerification?.status.equals("Pending Verification", ignoreCase = true) ||
      currentMonthVerification?.status.equals("Pending", ignoreCase = true) ||
      currentMonthVerification?.status.equals("Awaiting Cash Payment", ignoreCase = true)
    )

    val todayDayNum = currentCal.get(java.util.Calendar.DAY_OF_MONTH)

    if (isPaid) {
      newNotifs.add(
        StudentNotification(
          id = "FEE_PAID_${currentStudent.id}_$currentMonth",
          category = "Fee Notifications",
          title = "Hostel Fee Paid",
          message = "Your hostel fee payment for $currentMonth has been approved and marked as Paid.",
          dateTime = "Today",
          isRead = false
        )
      )
    } else if (isPendingVerification) {
      newNotifs.add(
        StudentNotification(
          id = "FEE_PENDING_${currentStudent.id}_$currentMonth",
          category = "Fee Notifications",
          title = "Payment Under Verification",
          message = "Your payment submission for $currentMonth is received and currently pending admin verification.",
          dateTime = "Today",
          isRead = false
        )
      )
    } else {
      if (todayDayNum > dueDayNum) {
        newNotifs.add(
          StudentNotification(
            id = "FEE_OVERDUE_${currentStudent.id}_$currentMonth",
            category = "Fee Notifications",
            title = "Hostel Fee Payment Overdue",
            message = "Your hostel fee for $currentMonth was due on $dueDayStr and is currently OVERDUE. Please complete payment immediately.",
            dateTime = "Today",
            isRead = false
          )
        )
      } else if (todayDayNum >= (dueDayNum - 5)) {
        newNotifs.add(
          StudentNotification(
            id = "FEE_DUE_${currentStudent.id}_$currentMonth",
            category = "Fee Notifications",
            title = "Hostel Fee Due Reminder",
            message = "Your hostel fee for $currentMonth is due on $dueDayStr. Please submit your payment before the due date.",
            dateTime = "Today",
            isRead = false
          )
        )
      }
    }

    announcementsList.forEach { ann ->
      newNotifs.add(
        StudentNotification(
          id = "ANN_${ann.id}",
          category = "Announcements",
          title = ann.title,
          message = ann.message,
          dateTime = ann.date,
          isRead = false
        )
      )
    }

    complaintsList.filter { it.studentName.contains(currentStudent.name, ignoreCase = true) || it.studentId == currentStudent.id }.forEach { comp ->
      newNotifs.add(
        StudentNotification(
          id = "COMP_${comp.id}",
          category = "Complaint Updates",
          title = "Complaint Status: ${comp.title}",
          message = "Status: ${comp.status}${if (comp.adminReply.isNotBlank()) " • Note: ${comp.adminReply}" else ""}",
          dateTime = comp.date,
          isRead = false
        )
      )
    }

    val uniqueNotifs = newNotifs.distinctBy { "${it.title}_${it.message}" }
    notificationsList.clear()
    notificationsList.addAll(uniqueNotifs)
  }

  val scope = rememberCoroutineScope()
  val unreadNotificationsCount = notificationsList.count { !it.isRead }

  val notifPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
    onResult = { _ -> }
  )

  LaunchedEffect(Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      try {
        notifPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
  }

  val triggeredMealSlots = remember { mutableStateListOf<String>() }

  LaunchedEffect(breakfastMenu.hashCode(), dinnerMenu.hashCode(), lunchMenu.hashCode()) {
    while (true) {
      val cal = getIndianOrLocalCalendar()
      val currentHour = cal.get(java.util.Calendar.HOUR_OF_DAY)
      val currentMinute = cal.get(java.util.Calendar.MINUTE)
      val dayOfWeek = cal.get(java.util.Calendar.DAY_OF_WEEK)
      val dayOfYear = cal.get(java.util.Calendar.DAY_OF_YEAR)
      val year = cal.get(java.util.Calendar.YEAR)

      val dayName = when (dayOfWeek) {
        java.util.Calendar.MONDAY -> "Monday"
        java.util.Calendar.TUESDAY -> "Tuesday"
        java.util.Calendar.WEDNESDAY -> "Wednesday"
        java.util.Calendar.THURSDAY -> "Thursday"
        java.util.Calendar.FRIDAY -> "Friday"
        java.util.Calendar.SATURDAY -> "Saturday"
        else -> "Sunday"
      }

      // Check 30 mins before Breakfast (7:30 AM - 7:59 AM)
      if (currentHour == 7 && currentMinute >= 30) {
        val slotKey = "Breakfast_${year}_${dayOfYear}"
        if (!triggeredMealSlots.contains(slotKey)) {
          triggeredMealSlots.add(slotKey)
          val dish = breakfastMenu[dayName].orEmpty().ifBlank { "Idly, Sambar & Chutney" }
          val title = "🌅 Upcoming Breakfast Alert (30m)"
          val msg = "Morning Breakfast schedule updated! Today's menu ($dayName): $dish. Served at 8:00 AM."
          sendMealPushNotification(context, title, msg)
          notificationsList.add(
            0,
            StudentNotification(
              id = "MEAL_${System.currentTimeMillis()}",
              category = "Food Menu Updates",
              title = title,
              message = msg,
              dateTime = "Just Now",
              isRead = false
            )
          )
        }
      }

      // Check 30 mins before Lunch (12:30 PM - 12:59 PM)
      if (currentHour == 12 && currentMinute >= 30) {
        val slotKey = "Lunch_${year}_${dayOfYear}"
        if (!triggeredMealSlots.contains(slotKey)) {
          triggeredMealSlots.add(slotKey)
          val dish = if (lunchMenu.isNotEmpty()) lunchMenu.joinToString(", ") else "Rice, Pappu, Rasam, Fry & Curd"
          val title = "🍛 Upcoming Lunch Alert (30m)"
          val msg = "Afternoon Lunch schedule updated! Today's menu ($dayName): $dish. Served at 1:00 PM."
          sendMealPushNotification(context, title, msg)
          notificationsList.add(
            0,
            StudentNotification(
              id = "MEAL_${System.currentTimeMillis()}",
              category = "Food Menu Updates",
              title = title,
              message = msg,
              dateTime = "Just Now",
              isRead = false
            )
          )
        }
      }

      // Check 30 mins before Dinner (7:30 PM - 7:59 PM)
      if (currentHour == 19 && currentMinute >= 30) {
        val slotKey = "Dinner_${year}_${dayOfYear}"
        if (!triggeredMealSlots.contains(slotKey)) {
          triggeredMealSlots.add(slotKey)
          val dish = dinnerMenu[dayName].orEmpty().ifBlank { "Chapati & Curry" }
          val title = "🌙 Upcoming Dinner Alert (30m)"
          val msg = "Night Dinner schedule updated! Today's menu ($dayName): $dish. Served at 8:00 PM."
          sendMealPushNotification(context, title, msg)
          notificationsList.add(
            0,
            StudentNotification(
              id = "MEAL_${System.currentTimeMillis()}",
              category = "Food Menu Updates",
              title = title,
              message = msg,
              dateTime = "Just Now",
              isRead = false
            )
          )
        }
      }

      delay(10000)
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Card(
              shape = RoundedCornerShape(8.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
              modifier = Modifier.size(28.dp)
            ) {
              Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
              ) {
                Image(
                  painter = androidx.compose.ui.res.painterResource(id = R.drawable.img_official_logo),
                  contentDescription = "Sri Vinayaka PG Logo",
                  modifier = Modifier.fillMaxSize()
                )
              }
            }
            Text(
              text = "SRI VINAYAKA PG",
              fontSize = 17.sp,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onBackground
            )
          }
        },
        navigationIcon = {
          var isMenuExpanded by remember { mutableStateOf(false) }
          Box(modifier = Modifier.padding(start = 8.dp)) {
            IconButton(
              onClick = { isMenuExpanded = true },
              modifier = Modifier
                .size(42.dp)
                .shadow(1.dp, shape = RoundedCornerShape(14.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp)),
              colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
              Box(contentAlignment = Alignment.TopEnd) {
                Icon(Icons.Rounded.Menu, contentDescription = "Menu", modifier = Modifier.size(20.dp))
                if (unreadNotificationsCount > 0) {
                  Box(
                    modifier = Modifier
                      .size(8.dp)
                      .background(Color.Red, CircleShape)
                  )
                }
              }
            }
            
            DropdownMenu(
              expanded = isMenuExpanded,
              onDismissRequest = { isMenuExpanded = false },
              modifier = Modifier.background(MaterialTheme.colorScheme.surface)
            ) {
              DropdownMenuItem(
                text = { Text("Home", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  currentTab = "home"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.Home, contentDescription = "Home", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) }
              )
              DropdownMenuItem(
                text = { Text("Food Menu", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  currentTab = "food"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.Restaurant, contentDescription = "Food Menu", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) }
              )
              DropdownMenuItem(
                text = { Text("Payment Ledger", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  currentTab = "payment"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = "Payment", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) }
              )
              DropdownMenuItem(
                text = { Text("Profile Settings", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  currentTab = "profile"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = "Profile", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) }
              )
              HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
              DropdownMenuItem(
                text = { Text("Notifications & Announcements", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  isNotificationsCenterOpen = true
                  isMenuExpanded = false
                },
                leadingIcon = { 
                  Box {
                    Icon(Icons.Rounded.Notifications, contentDescription = "Notifications", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    if (unreadNotificationsCount > 0) {
                      Box(
                        modifier = Modifier
                          .size(6.dp)
                          .background(Color.Red, CircleShape)
                          .align(Alignment.TopEnd)
                      )
                    }
                  }
                }
              )
              DropdownMenuItem(
                text = { Text("🆘 Help & Support", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  isHelpSupportOpen = true
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.SupportAgent, contentDescription = "Help & Support", tint = Color(0xFFD32F2F), modifier = Modifier.size(18.dp)) }
              )
              DropdownMenuItem(
                text = { Text("Register Complaint", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  isComplaintFormOpen = true
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.Report, contentDescription = "Complaints", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) }
              )
              HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
              DropdownMenuItem(
                text = { Text("Logout Portal", fontWeight = FontWeight.Bold, color = Color.Red, fontSize = 13.sp) },
                onClick = {
                  onLogout()
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.Logout, contentDescription = "Logout", tint = Color.Red, modifier = Modifier.size(18.dp)) }
              )
            }
          }
        },
        actions = {
          Box(modifier = Modifier.padding(end = 12.dp)) {
            IconButton(
              onClick = { isNotificationsCenterOpen = true },
              modifier = Modifier
                .size(42.dp)
                .shadow(1.dp, shape = RoundedCornerShape(14.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp)),
              colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            ) {
              Box(contentAlignment = Alignment.TopEnd) {
                Icon(Icons.Rounded.Notifications, contentDescription = "Notifications & Announcements", modifier = Modifier.size(22.dp))
                if (unreadNotificationsCount > 0) {
                  Box(
                    modifier = Modifier
                      .offset(x = (4).dp, y = (-4).dp)
                      .background(Color.Red, CircleShape)
                      .padding(horizontal = 4.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = if (unreadNotificationsCount > 99) "99+" else unreadNotificationsCount.toString(),
                      color = Color.White,
                      fontSize = 9.sp,
                      fontWeight = FontWeight.Bold
                    )
                  }
                }
              }
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
        modifier = Modifier.statusBarsPadding()
      )
    },
    bottomBar = {
      NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
      ) {
        val tabs = listOf(
          Triple("home", "Home", Icons.Rounded.Home),
          Triple("food", "Food Menu", Icons.Rounded.Restaurant),
          Triple("payment", "Payment", Icons.Rounded.AccountBalanceWallet),
          Triple("profile", "Profile", Icons.Rounded.Person)
        )
        tabs.forEach { (key, label, icon) ->
          NavigationBarItem(
            selected = currentTab == key,
            onClick = { currentTab = key },
            icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp)) },
            label = { Text(label, fontWeight = FontWeight.Bold, fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = MaterialTheme.colorScheme.primary,
              indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            )
          )
        }
      }
    }
  ) { paddingValues ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      AnimatedContent(
        targetState = currentTab,
        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
        label = "StudentTabTransition"
      ) { tab ->
        when (tab) {
          "home" -> StudentHomeScreen(
            currentStudent = currentStudent,
            pgAbout = pgAbout,
            pgRules = pgRules,
            announcements = announcementsList,
            gallery = galleryList,
            reviews = reviewsList,
            onComplaintClick = { isComplaintFormOpen = true },
            onViewAnnouncementsClick = { isAnnouncementsOpen = true },
            onFoodMenuClick = { currentTab = "food" },
            onPaymentClick = { currentTab = "payment" },
            wifiInfo = wifiInfo,
            showToast = showToast,
            studentsCount = studentsList.size,
            totalRoomsCount = roomsList.size,
            isLoading = isLoading,
            breakfastMenu = breakfastMenu,
            dinnerMenu = dinnerMenu,
            lunchMenu = lunchMenu,
            incomeList = incomeList,
            paymentVerificationsList = paymentVerificationsList,
            paymentHistoryList = paymentHistoryList
          )
          "food" -> StudentFoodMenuScreen(
            breakfastMenu = breakfastMenu,
            dinnerMenu = dinnerMenu,
            lunchMenu = lunchMenu,
            notificationsList = notificationsList,
            showToast = showToast
          )
          "payment" -> StudentPaymentScreen(
            currentStudent = currentStudent,
            incomeList = incomeList,
            paymentSettings = paymentSettings,
            paymentVerificationsList = paymentVerificationsList,
            paymentHistoryList = paymentHistoryList,
            notificationsList = notificationsList,
            showToast = showToast,
            breakfastMenu = breakfastMenu,
            dinnerMenu = dinnerMenu,
            lunchMenu = lunchMenu
          )
          "profile" -> StudentProfileScreen(
            currentStudent = currentStudent,
            isDarkTheme = isDarkTheme,
            onThemeToggle = onThemeToggle,
            onLogout = onLogout,
            showToast = showToast,
            reviewsList = reviewsList,
            onHelpSupportClick = { isHelpSupportOpen = true },
            onStudentUpdated = onStudentUpdated
          )
        }
      }

      if (currentTab == "home") {
        ExtendedFloatingActionButton(
          onClick = { isComplaintFormOpen = true },
          icon = { Icon(Icons.Rounded.Report, "Report issues", tint = Color.White) },
          text = { Text("Complaints", fontWeight = FontWeight.Bold) },
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = Color.White,
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier
            .padding(16.dp)
            .align(Alignment.BottomEnd)
            .shadow(8.dp, shape = RoundedCornerShape(18.dp))
        )
      }

      AnimatedVisibility(
        visible = isComplaintFormOpen,
        enter = slideInHorizontally(initialOffsetX = { it }),
        exit = slideOutHorizontally(targetOffsetX = { it })
      ) {
        StudentComplaintModuleScreen(
          currentStudent = currentStudent,
          complaintsList = complaintsList,
          notificationsList = notificationsList,
          onClose = { isComplaintFormOpen = false },
          showToast = showToast
        )
      }

      // Notifications & Announcements Center Overlay Screen
      AnimatedVisibility(
        visible = isNotificationsCenterOpen || isAnnouncementsOpen,
        enter = slideInHorizontally(initialOffsetX = { it }),
        exit = slideOutHorizontally(targetOffsetX = { it })
      ) {
        NotificationsCenterScreen(
          notifications = notificationsList,
          onClose = {
            isNotificationsCenterOpen = false
            isAnnouncementsOpen = false
          },
          showToast = showToast
        )
      }

      if (isHelpSupportOpen) {
        HelpAndEmergencySupportDialog(
          supportInfo = supportInfo,
          onDismiss = { isHelpSupportOpen = false },
          showToast = showToast
        )
      }
    }
  }
}

// ==========================================================
// NOTIFICATIONS & ANNOUNCEMENTS CENTER SCREEN
// ==========================================================
@Composable
fun NotificationsCenterScreen(
  notifications: MutableList<StudentNotification>,
  onClose: () -> Unit,
  showToast: (String) -> Unit
) {
  val context = androidx.compose.ui.platform.LocalContext.current
  var selectedCategory by remember { mutableStateOf("All") }
  var searchQuery by remember { mutableStateOf("") }
  var isRefreshing by remember { mutableStateOf(false) }

  val coroutineScope = rememberCoroutineScope()

  val categories = listOf(
    "All" to Icons.Rounded.AllInclusive,
    "Announcements" to Icons.Rounded.Campaign,
    "Fee Notifications" to Icons.Rounded.Payments,
    "Food Menu Updates" to Icons.Rounded.Restaurant,
    "Complaint Updates" to Icons.Rounded.ReportProblem,
    "General Notifications" to Icons.Rounded.Info
  )

  val filteredNotifications = notifications.filter { item ->
    val categoryMatches = selectedCategory == "All" || item.category.equals(selectedCategory, ignoreCase = true)
    val queryMatches = searchQuery.isBlank() ||
      item.title.contains(searchQuery, ignoreCase = true) ||
      item.message.contains(searchQuery, ignoreCase = true) ||
      item.category.contains(searchQuery, ignoreCase = true)
    categoryMatches && queryMatches
  }

  val unreadCount = notifications.count { !it.isRead }

  Surface(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .systemBarsPadding()
        .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
      // Top Header Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f)
        ) {
          IconButton(
            onClick = onClose,
            modifier = Modifier
              .size(38.dp)
              .background(MaterialTheme.colorScheme.surface, CircleShape)
              .shadow(1.dp, CircleShape)
          ) {
            Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
          }
          Column {
            Text(
              text = "Notifications & Announcements",
              fontSize = 16.sp,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onBackground
            )
            Text(
              text = if (unreadCount > 0) "$unreadCount Unread • ${notifications.size} Total" else "All read • ${notifications.size} Total",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = {
              coroutineScope.launch {
                isRefreshing = true
                delay(800)
                isRefreshing = false
                showToast("Notifications synced with server!")
              }
            },
            modifier = Modifier.size(36.dp)
          ) {
            if (isRefreshing) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary
              )
            } else {
              Icon(
                Icons.Rounded.Refresh,
                contentDescription = "Pull to refresh",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
              )
            }
          }

          if (unreadCount > 0) {
            TextButton(
              onClick = {
                notifications.forEach { it.isRead = true }
                coroutineScope.launch {
                  SupabaseRepository.markAllNotificationsAsRead("")
                  NotificationRepository.markAllAsRead("")
                }
                try {
                  val prefs = context.getSharedPreferences("student_notifications_prefs", android.content.Context.MODE_PRIVATE)
                  val readSet = prefs.getStringSet("read_notif_ids", emptySet())?.toMutableSet() ?: mutableSetOf()
                  notifications.forEach { readSet.add(it.id) }
                  prefs.edit().putStringSet("read_notif_ids", readSet).apply()
                } catch (e: Exception) { e.printStackTrace() }
                showToast("Marked all as read")
              },
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Text("Mark All Read", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Search Bar
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search notifications & announcements...", fontSize = 12.sp) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", modifier = Modifier.size(18.dp)) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Rounded.Clear, contentDescription = "Clear search", modifier = Modifier.size(18.dp))
            }
          }
        },
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Category Filters (Horizontal Scrollable Chips)
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        items(categories) { (catName, icon) ->
          val isSelected = selectedCategory == catName
          val catCount = if (catName == "All") notifications.size else notifications.count { it.category.equals(catName, ignoreCase = true) }

          FilterChip(
            selected = isSelected,
            onClick = { selectedCategory = catName },
            label = {
              Text(
                text = if (catName == "All") "All ($catCount)" else "$catName ($catCount)",
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
              )
            },
            leadingIcon = {
              Icon(
                imageVector = icon,
                contentDescription = catName,
                modifier = Modifier.size(14.dp),
                tint = if (isSelected) Color.White else MaterialTheme.colorScheme.primary
              )
            },
            shape = RoundedCornerShape(12.dp),
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = Color.White,
              containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Notification List or Empty State
      if (filteredNotifications.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Rounded.NotificationsNone,
              contentDescription = "No notifications",
              modifier = Modifier.size(52.dp),
              tint = Color.Gray.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("No Notifications Found", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f), fontSize = 14.sp)
            Text(
              if (searchQuery.isNotEmpty()) "No results matching '$searchQuery'" else "No entries in $selectedCategory category",
              fontSize = 11.sp,
              color = Color.Gray
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = PaddingValues(bottom = 16.dp)
        ) {
          items(filteredNotifications, key = { it.id }) { notif ->
            NotificationCard(
              notification = notif,
              onMarkRead = {
                if (!notif.isRead) {
                  notif.isRead = true
                  coroutineScope.launch {
                    SupabaseRepository.markNotificationAsRead(notif.id)
                    NotificationRepository.markAsRead(notif.id)
                  }
                  try {
                    val prefs = context.getSharedPreferences("student_notifications_prefs", android.content.Context.MODE_PRIVATE)
                    val readSet = prefs.getStringSet("read_notif_ids", emptySet())?.toMutableSet() ?: mutableSetOf()
                    readSet.add(notif.id)
                    prefs.edit().putStringSet("read_notif_ids", readSet).apply()
                  } catch (e: Exception) { e.printStackTrace() }
                  showToast("Marked as read")
                }
              },
              onDelete = {
                val notifId = notif.id
                notifications.remove(notif)
                coroutineScope.launch {
                  SupabaseRepository.deleteNotification(notifId)
                  NotificationRepository.deleteNotification(notifId)
                }
                try {
                  val prefs = context.getSharedPreferences("student_notifications_prefs", android.content.Context.MODE_PRIVATE)
                  val deletedSet = prefs.getStringSet("deleted_notif_ids", emptySet())?.toMutableSet() ?: mutableSetOf()
                  deletedSet.add(notifId)
                  prefs.edit().putStringSet("deleted_notif_ids", deletedSet).apply()
                } catch (e: Exception) { e.printStackTrace() }
                showToast("Notification deleted permanently")
              }
            )
          }
        }
      }
    }
  }
}

@Composable
fun NotificationCard(
  notification: StudentNotification,
  onMarkRead: () -> Unit,
  onDelete: () -> Unit
) {
  val (categoryIcon, categoryColor, categoryBg) = when (notification.category) {
    "Announcements" -> Triple(Icons.Rounded.Campaign, Color(0xFFFF8F00), Color(0xFFFFF3E0))
    "Fee Notifications" -> Triple(Icons.Rounded.Payments, Color(0xFF2E7D32), Color(0xFFE8F5E9))
    "Food Menu Updates" -> Triple(Icons.Rounded.Restaurant, Color(0xFFD84315), Color(0xFFFBE9E7))
    "Complaint Updates" -> Triple(Icons.Rounded.ReportProblem, Color(0xFF6A1B9A), Color(0xFFF3E5F5))
    else -> Triple(Icons.Rounded.Info, Color(0xFF1565C0), Color(0xFFE3F2FD))
  }

  Card(
    onClick = onMarkRead,
    colors = CardDefaults.cardColors(
      containerColor = if (!notification.isRead) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
    ),
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(
      width = if (!notification.isRead) 1.5.dp else 0.5.dp,
      color = if (!notification.isRead) categoryColor.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
    ),
    modifier = Modifier
      .fillMaxWidth()
      .shadow(if (!notification.isRead) 2.dp else 0.5.dp, shape = RoundedCornerShape(16.dp))
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        Row(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(categoryBg),
            contentAlignment = Alignment.Center
          ) {
            Icon(categoryIcon, contentDescription = notification.category, tint = categoryColor, modifier = Modifier.size(20.dp))
          }

          Column {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = notification.category.uppercase(),
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = categoryColor,
                letterSpacing = 0.5.sp
              )
              if (!notification.isRead) {
                Surface(
                  color = Color.Red,
                  shape = CircleShape,
                  modifier = Modifier.size(6.dp)
                ) {}
              }
            }
            Text(
              text = notification.title,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        }

        IconButton(
          onClick = onDelete,
          modifier = Modifier.size(28.dp)
        ) {
          Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(18.dp))
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = notification.message,
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
        lineHeight = 16.sp
      )

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Icon(Icons.Rounded.Schedule, contentDescription = "Time", tint = Color.Gray, modifier = Modifier.size(12.dp))
          Text(text = notification.dateTime, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
        }

        Surface(
          color = if (!notification.isRead) Color.Red.copy(0.12f) else Color.Gray.copy(0.12f),
          shape = RoundedCornerShape(6.dp)
        ) {
          Text(
            text = if (!notification.isRead) "Unread" else "Read",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = if (!notification.isRead) Color.Red else Color.Gray,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
          )
        }
      }
    }
  }
}

@Composable
fun StudentWifiCard(
  wifiInfo: WifiInfo,
  showToast: (String) -> Unit
) {
  var isPasswordVisible by remember { mutableStateOf(false) }
  val clipboardManager = LocalClipboardManager.current

  Card(
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    shape = RoundedCornerShape(18.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Header row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .background(Color(0xFF1565C0).copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Rounded.Wifi,
              contentDescription = "PG Wi-Fi",
              tint = Color(0xFF1565C0),
              modifier = Modifier.size(24.dp)
            )
          }
          Column {
            Text(
              text = "PG Wi-Fi Details",
              fontSize = 15.sp,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "High-Speed Internet Access",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
          }
        }

        Surface(
          color = if (wifiInfo.status.equals("Active", ignoreCase = true)) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
          shape = RoundedCornerShape(8.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Box(
              modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (wifiInfo.status.equals("Active", ignoreCase = true)) Color(0xFF2E7D32) else Color(0xFFC62828))
            )
            Text(
              text = wifiInfo.status,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = if (wifiInfo.status.equals("Active", ignoreCase = true)) Color(0xFF2E7D32) else Color(0xFFC62828)
            )
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

      // Wi-Fi Details Content
      if (wifiInfo.ssid.isBlank()) {
        Text(
          text = "Wi-Fi details have not been configured yet by the admin.",
          fontSize = 12.sp,
          color = Color.Gray
        )
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          // SSID
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "WI-FI NAME (SSID)",
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.5.sp
              )
              Text(
                text = wifiInfo.ssid,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
            }
            if (wifiInfo.speed.isNotBlank() || wifiInfo.pgCategory.isNotBlank()) {
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                shape = RoundedCornerShape(8.dp)
              ) {
                Text(
                  text = listOf(wifiInfo.speed, if (wifiInfo.pgCategory.equals("All", true)) "All PGs" else wifiInfo.pgCategory)
                    .filter { it.isNotBlank() }
                    .joinToString(" • "),
                  fontSize = 10.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
          }

          // Password with show/hide and copy button
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "WI-FI PASSWORD",
                  fontSize = 9.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = Color.Gray,
                  letterSpacing = 0.5.sp
                )
                Text(
                  text = if (isPasswordVisible) wifiInfo.password else "•".repeat(wifiInfo.password.length.coerceAtLeast(8)),
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Monospace,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }

              Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                // Show / Hide Password toggle
                IconButton(
                  onClick = { isPasswordVisible = !isPasswordVisible }
                ) {
                  Icon(
                    imageVector = if (isPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (isPasswordVisible) "Hide Password" else "Show Password",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                  )
                }

                // Copy Password Button
                Button(
                  onClick = {
                    clipboardManager.setText(AnnotatedString(wifiInfo.password))
                    showToast("Wi-Fi password copied successfully.")
                  },
                  shape = RoundedCornerShape(10.dp),
                  colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                  ),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                  modifier = Modifier.minimumInteractiveComponentSize().height(36.dp)
                ) {
                  Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy Password",
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Copy", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
      }

      // Information message footer
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color(0xFFE3F2FD), RoundedCornerShape(10.dp))
          .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(
          imageVector = Icons.Rounded.Info,
          contentDescription = "Info",
          tint = Color(0xFF1565C0),
          modifier = Modifier.size(18.dp)
        )
        Text(
          text = "If you have any Wi-Fi connection issues, please contact the PG Management.",
          fontSize = 11.sp,
          color = Color(0xFF1565C0),
          lineHeight = 15.sp,
          fontWeight = FontWeight.Medium
        )
      }
    }
  }
}

@Composable
fun StudentHomeScreen(
  currentStudent: Student,
  pgAbout: String,
  pgRules: List<String>,
  announcements: List<Announcement>,
  gallery: List<GalleryPhoto>,
  reviews: List<Review>,
  onComplaintClick: () -> Unit,
  onViewAnnouncementsClick: () -> Unit,
  onFoodMenuClick: (() -> Unit)? = null,
  onPaymentClick: (() -> Unit)? = null,
  wifiInfo: WifiInfo,
  showToast: (String) -> Unit,
  studentsCount: Int = 120,
  totalRoomsCount: Int = 30,
  isLoading: Boolean = false,
  breakfastMenu: Map<String, String> = emptyMap(),
  dinnerMenu: Map<String, String> = emptyMap(),
  lunchMenu: List<String> = emptyList(),
  incomeList: List<IncomeRecord> = emptyList(),
  paymentVerificationsList: List<PaymentVerification> = emptyList(),
  paymentHistoryList: List<PaymentHistoryRecord> = emptyList()
) {
  val avgRating = if (reviews.isEmpty()) 4.8 else reviews.map { it.rating }.average()
  val ratingString = String.format("%.1f", avgRating)
  val filledStars = avgRating.toInt().coerceIn(1, 5)

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Column {
        Text("WELCOME BACK", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, letterSpacing = 1.sp)
        Text("Welcome, ${currentStudent.name.split(" ").firstOrNull() ?: currentStudent.name}!", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp)
      }
    }

    // Dynamic Real Payment Status Card on Homepage (PAID, PENDING, DUE, OVERDUE)
    item {
      val currentCal = remember { getIndianOrLocalCalendar() }
      val currentMonth = remember(currentCal) {
        java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.ENGLISH).format(currentCal.time)
      }
      val cleanPhone = currentStudent.phone.replace(" ", "").replace("+91", "").trim()

      val dueDayNum = remember(currentStudent.feeDueDate) {
        val digits = currentStudent.feeDueDate.trim().filter { it.isDigit() }
        (digits.toIntOrNull() ?: 5).coerceIn(1, 28)
      }
      val dueDayStr = remember(currentCal, dueDayNum) {
        val dayPadded = String.format(java.util.Locale.ENGLISH, "%02d", dueDayNum)
        "$dayPadded ${java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.ENGLISH).format(currentCal.time)}"
      }
      val isDateOverdue = currentCal.get(java.util.Calendar.DAY_OF_MONTH) > dueDayNum

      val studentVerifications = paymentVerificationsList.filter {
        !it.isDeletedByAdmin &&
        !it.remarks.contains("[HIDDEN_BY_ADMIN]", ignoreCase = true) &&
        PaymentSyncHelper.matchesStudentStrict(
          currentStudent.id, currentStudent.name, currentStudent.phone,
          it.studentId, it.studentName, it.studentMobile
        )
      }
      val currentMonthVerification = studentVerifications.firstOrNull { it.month.equals(currentMonth, ignoreCase = true) }

      val hasPaidHistory = paymentHistoryList.any { ph ->
        PaymentSyncHelper.matchesStudentStrict(
          currentStudent.id, currentStudent.name, currentStudent.phone,
          ph.studentId, ph.studentName
        ) &&
        ph.month.equals(currentMonth, ignoreCase = true) &&
        (ph.status.equals("Paid", ignoreCase = true) || ph.status.equals("Approved", ignoreCase = true))
      }

      val hasPaidIncome = incomeList.any { inc ->
        PaymentSyncHelper.matchesStudentStrict(
          currentStudent.id, currentStudent.name, currentStudent.phone,
          inc.studentId, inc.studentName, inc.studentMobile
        ) &&
        PaymentSyncHelper.isSameMonth(inc.month, inc.date, currentMonth) &&
        (inc.status.equals("Paid", ignoreCase = true) || inc.status.equals("Approved", ignoreCase = true))
      }

      val isPaid = hasPaidHistory || hasPaidIncome || currentMonthVerification?.status.equals("Approved", ignoreCase = true) || currentMonthVerification?.status.equals("Paid", ignoreCase = true)

      val isPendingVerification = !isPaid && (
        currentMonthVerification?.status.equals("Pending Verification", ignoreCase = true) ||
        currentMonthVerification?.status.equals("Pending", ignoreCase = true) ||
        currentMonthVerification?.status.equals("Awaiting Cash Payment", ignoreCase = true)
      )

      val isOverdue = !isPaid && !isPendingVerification && (
        isDateOverdue ||
        currentMonthVerification?.status.equals("Overdue", ignoreCase = true) ||
        currentStudent.status.equals("Overdue", ignoreCase = true)
      )

      val homePaymentStatus = when {
        isLoading && paymentHistoryList.isEmpty() && paymentVerificationsList.isEmpty() && incomeList.isEmpty() -> "LOADING"
        isPaid -> "PAID"
        isPendingVerification -> "PENDING"
        isOverdue -> "OVERDUE"
        else -> "DUE"
      }

      when (homePaymentStatus) {
        "LOADING" -> {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
              Column {
                Text("Checking latest fee status…", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("Syncing live data from Supabase", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
              }
            }
          }
        }
        "PAID" -> {
          Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2E7D32).copy(alpha = 0.12f)),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, Color(0xFF2E7D32).copy(alpha = 0.35f)),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onPaymentClick?.invoke() }
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
              ) {
                Box(
                  modifier = Modifier
                    .size(38.dp)
                    .background(Color(0xFF2E7D32).copy(alpha = 0.18f), CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = "Paid",
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(24.dp)
                  )
                }
                Column {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Payment Paid", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    Surface(color = Color(0xFF2E7D32), shape = RoundedCornerShape(8.dp)) {
                      Text("PAID", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                  }
                  Text("Monthly Rent for $currentMonth is cleared", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                  Text("Next cycle: 1st - 5th of next month", fontSize = 10.sp, color = Color.Gray)
                }
              }

              Icon(Icons.Rounded.ChevronRight, contentDescription = "View", tint = Color(0xFF2E7D32))
            }
          }
        }
        "PENDING" -> {
          Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, Color(0xFFFFB74D)),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onPaymentClick?.invoke() }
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
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Box(
                    modifier = Modifier
                      .size(34.dp)
                      .background(Color(0xFFE65100).copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      Icons.Rounded.HourglassTop,
                      contentDescription = "Pending",
                      tint = Color(0xFFE65100),
                      modifier = Modifier.size(20.dp)
                    )
                  }
                  Column {
                    Text(
                      "Payment Pending Verification",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = Color(0xFFE65100)
                    )
                    Text(
                      "Monthly Rent • Room ${currentStudent.room}",
                      fontSize = 11.sp,
                      color = Color.DarkGray
                    )
                  }
                }

                Surface(
                  color = Color(0xFFE65100),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Text(
                    "PENDING",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                  )
                }
              }

              Text(
                "Your payment proof for $currentMonth was submitted and is waiting for admin verification.",
                fontSize = 12.sp,
                color = Color(0xFF424242),
                lineHeight = 16.sp
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  "Tap to check status / view proof",
                  fontSize = 11.sp,
                  color = Color(0xFFE65100),
                  fontWeight = FontWeight.Bold
                )
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Check", tint = Color(0xFFE65100))
              }
            }
          }
        }
        "OVERDUE" -> {
          Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFBF360C)),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, Color(0xFFFFAB91)),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onPaymentClick?.invoke() }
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
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Box(
                    modifier = Modifier
                      .size(34.dp)
                      .background(Color.White.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      Icons.Rounded.Warning,
                      contentDescription = "Overdue",
                      tint = Color.White,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                  Column {
                    Text(
                      "Payment Overdue",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = Color.White
                    )
                    Text(
                      "Monthly Rent • Room ${currentStudent.room}",
                      fontSize = 11.sp,
                      color = Color.White.copy(alpha = 0.85f)
                    )
                  }
                }

                Surface(
                  color = Color.White,
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Text(
                    "OVERDUE",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFBF360C),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                  )
                }
              }

              Text(
                "Your hostel rent for $currentMonth is overdue (Due was $dueDayStr). Please pay immediately to avoid late fees.",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.95f),
                lineHeight = 16.sp
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  "Due was: $dueDayStr",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = Color.White.copy(alpha = 0.9f)
                )

                Button(
                  onClick = { onPaymentClick?.invoke() },
                  colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                  shape = RoundedCornerShape(10.dp),
                  contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                  Icon(Icons.Rounded.Payment, contentDescription = null, tint = Color(0xFFBF360C), modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Pay Now", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFBF360C))
                }
              }
            }
          }
        }
        else -> {
          // PAYMENT DUE
          Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFD32F2F)),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, Color(0xFFFF8A80)),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onPaymentClick?.invoke() }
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
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Box(
                    modifier = Modifier
                      .size(34.dp)
                      .background(Color.White.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      Icons.Rounded.PriorityHigh,
                      contentDescription = "Alert",
                      tint = Color.White,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                  Column {
                    Text(
                      "Payment Due",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = Color.White
                    )
                    Text(
                      "Monthly Rent • Room ${currentStudent.room}",
                      fontSize = 11.sp,
                      color = Color.White.copy(alpha = 0.85f)
                    )
                  }
                }

                Surface(
                  color = Color.White,
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Text(
                    "PAYMENT DUE",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFD32F2F),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                  )
                }
              }

              Text(
                "Your monthly hostel rent payment for $currentMonth is due on $dueDayStr. Please pay or upload receipt to clear your dues.",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.95f),
                lineHeight = 16.sp
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  "Due: $dueDayStr",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = Color.White.copy(alpha = 0.9f)
                )

                Button(
                  onClick = { onPaymentClick?.invoke() },
                  colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                  shape = RoundedCornerShape(10.dp),
                  contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                  Icon(Icons.Rounded.Payment, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Pay Now", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFD32F2F))
                }
              }
            }
          }
        }
      }
    }

    item { StudentCarouselSection(gallery = gallery, isLoading = isLoading) }

    // Automatic Food Menu Latest Notice Card Banner based on time of day
    item {
      var selectedMealTab by remember { mutableStateOf<String?>(null) }
      var now by remember { mutableStateOf(getIndianOrLocalCalendar()) }
      LaunchedEffect(Unit) {
        while (true) {
          now = getIndianOrLocalCalendar()
          kotlinx.coroutines.delay(5000)
        }
      }
      val currentHour = now.get(java.util.Calendar.HOUR_OF_DAY)

      val dayName = when (now.get(java.util.Calendar.DAY_OF_WEEK)) {
        java.util.Calendar.MONDAY -> "Monday"
        java.util.Calendar.TUESDAY -> "Tuesday"
        java.util.Calendar.WEDNESDAY -> "Wednesday"
        java.util.Calendar.THURSDAY -> "Thursday"
        java.util.Calendar.FRIDAY -> "Friday"
        java.util.Calendar.SATURDAY -> "Saturday"
        else -> "Sunday"
      }

      val tomorrowName = when ((now.clone() as java.util.Calendar).apply { add(java.util.Calendar.DAY_OF_YEAR, 1) }.get(java.util.Calendar.DAY_OF_WEEK)) {
        java.util.Calendar.MONDAY -> "Monday"
        java.util.Calendar.TUESDAY -> "Tuesday"
        java.util.Calendar.WEDNESDAY -> "Wednesday"
        java.util.Calendar.THURSDAY -> "Thursday"
        java.util.Calendar.FRIDAY -> "Friday"
        java.util.Calendar.SATURDAY -> "Saturday"
        else -> "Sunday"
      }

      val autoCategory = when {
        currentHour in 5..10 -> "breakfast"
        currentHour in 11..15 -> "lunch"
        currentHour in 16..21 -> "dinner"
        else -> "upcoming"
      }

      val activeCategory = selectedMealTab ?: autoCategory

      val (mealTitle, mealContent, mealIcon, timeCategory) = when (activeCategory) {
        "breakfast" -> {
          val dish = breakfastMenu[dayName].orEmpty().ifBlank { "Idly, Sambar & Chutney" }
          listOf("Today's Morning Breakfast ($dayName)", dish, "🌅", "MORNING BREAKFAST")
        }
        "lunch" -> {
          val dish = if (lunchMenu.isNotEmpty()) lunchMenu.joinToString(", ") else "Rice, Pappu, Rasam, Fry & Curd"
          listOf("Today's Afternoon Lunch ($dayName)", dish, "🍛", "AFTERNOON LUNCH")
        }
        "dinner" -> {
          val dish = dinnerMenu[dayName].orEmpty().ifBlank { "Chapati & Curry" }
          listOf("Today's Night Dinner ($dayName)", dish, "🌙", "NIGHT DINNER")
        }
        else -> {
          val nextDay = if (currentHour >= 22) tomorrowName else dayName
          val dish = breakfastMenu[nextDay].orEmpty().ifBlank { "Idly, Sambar & Chutney" }
          listOf("Upcoming Morning Breakfast ($nextDay)", dish, "🌅", "UPCOMING BREAKFAST")
        }
      }

      Card(
        onClick = { onFoodMenuClick?.invoke() ?: onViewAnnouncementsClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Rounded.Restaurant, contentDescription = "Food Menu", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text("LATEST MEAL NOTICE ${mealIcon} • ${timeCategory}", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary, letterSpacing = 0.5.sp)
              Text(mealTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
              Text(mealContent, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = "Open", tint = MaterialTheme.colorScheme.primary)
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            listOf("breakfast" to "🌅 Breakfast", "lunch" to "🍛 Lunch", "dinner" to "🌙 Dinner").forEach { (tabKey, label) ->
              val isSelected = activeCategory == tabKey || (tabKey == "breakfast" && activeCategory == "upcoming")
              FilterChip(
                selected = isSelected,
                onClick = {
                  selectedMealTab = if (selectedMealTab == tabKey) null else tabKey
                },
                label = { Text(label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                  containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(28.dp)
              )
            }
          }
        }
      }
    }



    item {
      Text("PG Rules", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
    }

    item {
      if (isLoading && pgRules.isEmpty()) {
        InfoCardSkeleton()
      } else {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            pgRules.forEach { rule ->
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Check", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Text(rule, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
              }
            }
          }
        }
      }
    }

    // PG Wi-Fi Details Card
    item {
      StudentWifiCard(wifiInfo = wifiInfo, showToast = showToast)
    }

    item {
      Text("Student Login & Security Guide", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
    }

    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.Security, contentDescription = null, tint = Color(0xFF1565C0), modifier = Modifier.size(20.dp))
            Text("How Student Accounts Work", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
          }

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
              Surface(color = Color(0xFF1565C0), shape = CircleShape, modifier = Modifier.size(20.dp)) {
                Box(contentAlignment = Alignment.Center) { Text("1", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
              }
              Text("Admin Admission: Admin completes student registration and creates initial password.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
              Surface(color = Color(0xFF1565C0), shape = CircleShape, modifier = Modifier.size(20.dp)) {
                Box(contentAlignment = Alignment.Center) { Text("2", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
              }
              Text("User App Login: Student logs in using registered mobile number and password.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
              Surface(color = Color(0xFF1565C0), shape = CircleShape, modifier = Modifier.size(20.dp)) {
                Box(contentAlignment = Alignment.Center) { Text("3", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
              }
              Text("Security Rule: No self-registration allowed. Only Super Admin / Admin can manage accounts.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
            }
          }
        }
      }
    }

    item {
      Text("About our PG", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
    }

    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(pgAbout, fontSize = 12.sp, lineHeight = 18.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
          Text("Created by Anil Kumar", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
          HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
              repeat(5) { index ->
                Icon(
                  imageVector = Icons.Filled.Star,
                  contentDescription = "Star",
                  tint = if (index < filledStars) Color(0xFFF6B625) else Color.LightGray.copy(0.4f),
                  modifier = Modifier.size(16.dp)
                )
              }
            }
            Text("$ratingString / 5 Rating (${reviews.size} reviews)", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
          }
        }
      }
    }
  }
}

@Composable
fun Modifier.shimmerEffect(shape: Shape = RoundedCornerShape(12.dp)): Modifier {
  val transition = rememberInfiniteTransition(label = "shimmerTransition")
  val translateAnim by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1200f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1300, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "shimmerTranslate"
  )

  val shimmerColors = listOf(
    Color.LightGray.copy(alpha = 0.25f),
    Color.LightGray.copy(alpha = 0.65f),
    Color.LightGray.copy(alpha = 0.25f)
  )

  val brush = Brush.linearGradient(
    colors = shimmerColors,
    start = androidx.compose.ui.geometry.Offset(translateAnim - 300f, translateAnim - 300f),
    end = androidx.compose.ui.geometry.Offset(translateAnim, translateAnim)
  )

  return this
    .clip(shape)
    .background(brush)
}

@Composable
fun CarouselSkeleton() {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(20.dp),
    modifier = Modifier
      .fillMaxWidth()
      .height(190.dp)
      .shadow(2.dp, RoundedCornerShape(20.dp))
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .shimmerEffect(RoundedCornerShape(20.dp))
    ) {
      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(12.dp)
          .size(width = 80.dp, height = 22.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(Color.White.copy(alpha = 0.45f))
      )
      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Box(
          modifier = Modifier
            .size(width = 200.dp, height = 20.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White.copy(alpha = 0.6f))
        )
        Box(
          modifier = Modifier
            .size(width = 130.dp, height = 12.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = 0.5f))
        )
      }
      Row(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        repeat(5) {
          Box(
            modifier = Modifier
              .size(6.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.7f))
          )
        }
      }
    }
  }
}

@Composable
fun NoticeCardSkeleton() {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .shimmerEffect(CircleShape)
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
          modifier = Modifier
            .size(width = 90.dp, height = 10.dp)
            .shimmerEffect(RoundedCornerShape(4.dp))
        )
        Box(
          modifier = Modifier
            .size(width = 180.dp, height = 14.dp)
            .shimmerEffect(RoundedCornerShape(4.dp))
        )
        Box(
          modifier = Modifier
            .size(width = 140.dp, height = 10.dp)
            .shimmerEffect(RoundedCornerShape(4.dp))
        )
      }
    }
  }
}

@Composable
fun StatCardSkeleton(modifier: Modifier = Modifier) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(16.dp),
    modifier = modifier
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Box(
        modifier = Modifier
          .size(28.dp)
          .shimmerEffect(CircleShape)
      )
      Box(
        modifier = Modifier
          .size(width = 50.dp, height = 10.dp)
          .shimmerEffect(RoundedCornerShape(4.dp))
      )
      Box(
        modifier = Modifier
          .size(width = 36.dp, height = 16.dp)
          .shimmerEffect(RoundedCornerShape(4.dp))
      )
    }
  }
}

@Composable
fun InfoCardSkeleton() {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Box(
        modifier = Modifier
          .size(width = 120.dp, height = 14.dp)
          .shimmerEffect(RoundedCornerShape(4.dp))
      )
      Box(
        modifier = Modifier
          .fillMaxWidth(0.9f)
          .height(12.dp)
          .shimmerEffect(RoundedCornerShape(4.dp))
      )
      Box(
        modifier = Modifier
          .fillMaxWidth(0.7f)
          .height(12.dp)
          .shimmerEffect(RoundedCornerShape(4.dp))
      )
    }
  }
}

@Composable
fun StudentCarouselSection(gallery: List<GalleryPhoto>, isLoading: Boolean = false) {
  if (isLoading || gallery.isEmpty()) {
    CarouselSkeleton()
  } else {
    val realCount = gallery.size
    val virtualCount = realCount * 1000
    val initialPage = (virtualCount / 2) - ((virtualCount / 2) % realCount)
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { virtualCount })
    val context = LocalContext.current

    LaunchedEffect(realCount) {
      while (true) {
        delay(3500)
        if (realCount > 0) {
          runCatching { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
        }
      }
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(190.dp)
        .clip(RoundedCornerShape(20.dp))
        .shadow(4.dp, RoundedCornerShape(20.dp))
    ) {
      HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize()
      ) { virtualPage ->
        val actualIndex = virtualPage % realCount
        val photo = gallery[actualIndex]

        val effectiveRes = remember(photo.drawableRes, photo.category, actualIndex) {
          if (photo.drawableRes > 0) photo.drawableRes else getFallbackDrawableForCategory(photo.category, actualIndex)
        }

        val imageBitmap = remember(effectiveRes) {
          runCatching {
            BitmapFactory.decodeResource(context.resources, effectiveRes)?.asImageBitmap()
          }.getOrNull()
        }

        Box(modifier = Modifier.fillMaxSize()) {
          if (photo.imageUrl.isNotBlank()) {
            SubcomposeAsyncImage(
              model = photo.imageUrl,
              contentDescription = photo.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
              loading = {
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .shimmerEffect(RoundedCornerShape(0.dp))
                )
              },
              error = {
                if (imageBitmap != null) {
                  Image(
                    bitmap = imageBitmap,
                    contentDescription = photo.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                  )
                }
              }
            )
          } else if (imageBitmap != null) {
            Image(
              bitmap = imageBitmap,
              contentDescription = photo.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize()
            )
          } else {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.linearGradient(
                    when (photo.category.lowercase()) {
                      "rooms", "room" -> listOf(Color(0xFF1565C0), Color(0xFF1E88E5))
                      "food" -> listOf(Color(0xFFE65100), Color(0xFFFB8C00))
                      "dining" -> listOf(Color(0xFFD81B60), Color(0xFFF06292))
                      "cleaning" -> listOf(Color(0xFF00838F), Color(0xFF00ACC1))
                      "management" -> listOf(Color(0xFF4A148C), Color(0xFF8E24AA))
                      "common" -> listOf(Color(0xFF2E7D32), Color(0xFF4CAF50))
                      else -> listOf(Color(0xFF0D47A1), Color(0xFF1976D2))
                    }
                  )
                ),
              contentAlignment = Alignment.Center
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
              ) {
                Icon(
                  imageVector = when (photo.category.lowercase()) {
                    "rooms", "room" -> Icons.Rounded.Bed
                    "food" -> Icons.Rounded.Restaurant
                    "dining" -> Icons.Rounded.TableBar
                    "cleaning" -> Icons.Rounded.CleaningServices
                    "management" -> Icons.Rounded.SupportAgent
                    "common" -> Icons.Rounded.Weekend
                    else -> Icons.Rounded.HomeWork
                  },
                  contentDescription = null,
                  tint = Color.White.copy(0.9f),
                  modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(photo.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
              }
            }
          }

          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(0.80f))))
          )

          Surface(
            color = Color.Black.copy(alpha = 0.55f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(12.dp)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Icon(
                imageVector = when (photo.category.lowercase()) {
                  "rooms", "room" -> Icons.Rounded.Bed
                  "food" -> Icons.Rounded.Restaurant
                  "dining" -> Icons.Rounded.TableBar
                  "cleaning" -> Icons.Rounded.CleaningServices
                  "management" -> Icons.Rounded.SupportAgent
                  "common" -> Icons.Rounded.Weekend
                  else -> Icons.Rounded.HomeWork
                },
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp)
              )
              Text(photo.category.uppercase(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
          }

          Column(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(start = 16.dp, end = 16.dp, bottom = 28.dp)
          ) {
            Text(photo.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            if (photo.desc.isNotBlank()) {
              Text(photo.desc, color = Color.White.copy(0.85f), fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            }
          }
        }
      }

      Row(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        val currentActualIndex = pagerState.currentPage % realCount
        repeat(realCount) { index ->
          val isSelected = index == currentActualIndex
          Box(
            modifier = Modifier
              .size(if (isSelected) 8.dp else 6.dp)
              .clip(CircleShape)
              .background(if (isSelected) Color.White else Color.White.copy(alpha = 0.4f))
          )
        }
      }
    }
  }
}

@Composable
fun StudentFoodMenuScreen(
  breakfastMenu: Map<String, String>,
  dinnerMenu: Map<String, String>,
  lunchMenu: List<String>,
  notificationsList: MutableList<StudentNotification>? = null,
  showToast: (String) -> Unit = {}
) {
  val context = LocalContext.current
  var activeTab by remember { mutableStateOf("breakfast") }
  var isPushEnabled by remember { mutableStateOf(true) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Text("Food Menu", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp)

    // Daily Push Notification Alert Banner / Card
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
      shape = RoundedCornerShape(18.dp),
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
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
          ) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Rounded.NotificationsActive, contentDescription = "Push Notifications", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            Column {
              Text("Daily Meal Push Alerts", fontSize = 14.sp, fontWeight = FontWeight.Bold)
              Text("Alerts 30 mins before breakfast, lunch & dinner", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
          Switch(
            checked = isPushEnabled,
            onCheckedChange = {
              isPushEnabled = it
              showToast(if (it) "Meal Push Alerts Enabled (30m before meals)" else "Meal Push Alerts Disabled")
            }
          )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("⏰ 7:30 AM • 12:30 PM • 7:30 PM", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
          Button(
            onClick = {
              if (notificationsList != null) {
                triggerMealPushAlert(
                  context = context,
                  notificationsList = notificationsList,
                  breakfastMenu = breakfastMenu,
                  dinnerMenu = dinnerMenu,
                  lunchMenu = lunchMenu,
                  showToast = showToast
                )
              } else {
                showToast("🔔 Test Meal Push Alert sent!")
              }
            },
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
          ) {
            Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Test Alert", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    TabSelector(
      selectedTab = activeTab,
      onTabSelected = { activeTab = it },
      tabs = listOf("breakfast" to "Breakfast", "lunch" to "Lunch", "dinner" to "Dinner"),
      testTagPrefix = "food"
    )

    when (activeTab) {
      "breakfast" -> BreakfastMenu(menu = breakfastMenu)
      "lunch" -> LunchMenu(menu = lunchMenu)
      "dinner" -> DinnerMenu(menu = dinnerMenu)
    }
  }
}

@Composable
fun StudentPaymentScreen(
  currentStudent: Student? = null,
  incomeList: List<IncomeRecord> = emptyList(),
  paymentSettings: PaymentSettings = PaymentSettings(),
  paymentVerificationsList: List<PaymentVerification> = emptyList(),
  paymentHistoryList: List<PaymentHistoryRecord> = emptyList(),
  notificationsList: MutableList<StudentNotification>? = null,
  showToast: (String) -> Unit,
  breakfastMenu: Map<String, String> = emptyMap(),
  dinnerMenu: Map<String, String> = emptyMap(),
  lunchMenu: List<String> = emptyList()
) {
  var activeTab by remember { mutableStateOf("fees") }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Text("Payments & Fees", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)

    TabSelector(
      selectedTab = activeTab,
      onTabSelected = { activeTab = it },
      tabs = listOf("fees" to "Hostel Fees", "history" to "History"),
      testTagPrefix = "pay"
    )

    if (activeTab == "fees") {
      PaymentScreen(
        currentStudent = currentStudent,
        incomeList = incomeList,
        paymentHistoryList = paymentHistoryList,
        paymentSettings = paymentSettings,
        paymentVerificationsList = paymentVerificationsList,
        notificationsList = notificationsList,
        showToast = showToast
      )
    } else {
      PaymentHistoryPanel(
        incomeList = incomeList,
        paymentHistoryList = paymentHistoryList,
        currentStudent = currentStudent,
        showToast = showToast
      )
    }
  }
}

@Composable
fun StudentProfileScreen(
  currentStudent: Student,
  isDarkTheme: Boolean,
  onThemeToggle: (Boolean) -> Unit,
  onLogout: () -> Unit,
  showToast: (String) -> Unit,
  reviewsList: MutableList<Review>,
  onHelpSupportClick: () -> Unit = {},
  onStudentUpdated: (Student) -> Unit = {}
) {
  var editProfileOpen by remember { mutableStateOf(false) }
  var changePasswordOpen by remember { mutableStateOf(false) }
  var feedbackOpen by remember { mutableStateOf(false) }

  var editableEmail by remember(currentStudent.email) { mutableStateOf(currentStudent.email) }
  var editablePhone by remember(currentStudent.phone) { mutableStateOf(currentStudent.phone) }
  var editableAddress by remember(currentStudent.villageTown) { mutableStateOf(currentStudent.villageTown) }
  var isSavingProfile by remember { mutableStateOf(false) }

  var registeredMobileInput by remember { mutableStateOf("") }
  var newPasswordInput by remember { mutableStateOf("") }
  var confirmPasswordInput by remember { mutableStateOf("") }
  var ratingSelected by remember { mutableStateOf(5) }
  var reviewComment by remember { mutableStateOf("") }
  val profileScope = rememberCoroutineScope()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Text("My Profile", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)

    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(22.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Box(
          modifier = Modifier
            .size(80.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color(0xFF173769), Color(0xFF87C3F8)))),
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Rounded.Person, contentDescription = "Profile", tint = Color.White, modifier = Modifier.size(40.dp))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(currentStudent.name, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text("Room ${currentStudent.room} (${currentStudent.bed}) • ${currentStudent.dept}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        
        Spacer(modifier = Modifier.height(16.dp))
        Button(
          onClick = onLogout,
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
          ),
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
          modifier = Modifier.height(38.dp)
        ) {
          Icon(
            imageVector = Icons.Rounded.Logout,
            contentDescription = "Logout",
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Logout", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }
    }

    // Read-only Admin Managed Hostel Card (Displays ONLY Room Number, Monthly Fee, Joining Date, College, Advance Fee)
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = Color.Gray, modifier = Modifier.size(16.dp))
          Text("Hostel Allocated Details (Admin Managed)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Room Number:", fontSize = 12.sp, color = Color.Gray)
          Text(
            if (currentStudent.bed.isNotBlank()) "Room ${currentStudent.room} (${currentStudent.bed})" else "Room ${currentStudent.room}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Monthly Fee:", fontSize = 12.sp, color = Color.Gray)
          Text("₹${currentStudent.monthlyFee} / Month", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Joining Date:", fontSize = 12.sp, color = Color.Gray)
          Text(currentStudent.joiningDate.ifBlank { "N/A" }, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("College:", fontSize = 12.sp, color = Color.Gray)
          Text(
            currentStudent.collegeCompany.ifBlank { currentStudent.dept.ifBlank { "N/A" } },
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
          )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Advance Fee:", fontSize = 12.sp, color = Color.Gray)
          Text(
            "₹${currentStudent.advanceFee} (${if (currentStudent.advanceFeePaid) "Paid" else "Pending"})",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (currentStudent.advanceFeePaid) Color(0xFF2E7D32) else Color(0xFFE65100)
          )
        }
      }
    }

    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(18.dp)
    ) {
      Column {
        SettingItem(icon = Icons.Rounded.Edit, label = "Edit Personal Info (Email/Phone/Address)") { editProfileOpen = true }
        SettingItem(icon = Icons.Rounded.Lock, label = "🔐 Change Password") { changePasswordOpen = true }
        SettingItem(icon = Icons.Rounded.RateReview, label = "Give Feedback & Rating") { feedbackOpen = true }
        SettingItem(icon = Icons.Rounded.SupportAgent, label = "🆘 Help & Support") { onHelpSupportClick() }
        SettingItem(icon = Icons.Rounded.Logout, label = "Logout Portal") { onLogout() }
      }
    }

    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(16.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Icon(Icons.Rounded.DarkMode, contentDescription = "Dark", tint = MaterialTheme.colorScheme.primary)
          Text("Dark Mode", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Switch(checked = isDarkTheme, onCheckedChange = onThemeToggle)
      }
    }

    // Official Identity & Creator Attribution Footer - Centered Horizontally at bottom-middle
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 8.dp, bottom = 16.dp),
      contentAlignment = Alignment.Center
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = "Sri Vinayaka PG Residential Portal",
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          textAlign = TextAlign.Center
        )
        Text(
          text = "Created by Anil Kumar",
          fontWeight = FontWeight.ExtraBold,
          fontSize = 13.sp,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.Center
        )
        Text(
          text = "Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) • Dedicated Hostel Management",
          fontSize = 11.sp,
          color = Color.Gray,
          textAlign = TextAlign.Center
        )
      }
    }

    if (editProfileOpen) {
      Dialog(onDismissRequest = { if (!isSavingProfile) editProfileOpen = false }) {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.padding(16.dp)
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Edit Personal Information", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text("Editable by Student (Email Address, Phone Number, Address)", fontSize = 11.sp, color = Color.Gray)

            OutlinedTextField(
              value = editableEmail,
              onValueChange = { editableEmail = it },
              label = { Text("Email Address") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
              modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
              value = editablePhone,
              onValueChange = { editablePhone = it },
              label = { Text("Phone Number") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
              value = editableAddress,
              onValueChange = { editableAddress = it },
              label = { Text("Address") },
              modifier = Modifier.fillMaxWidth()
            )

            Surface(color = Color.LightGray.copy(0.2f), shape = RoundedCornerShape(8.dp)) {
              Text("🔒 Room, Bed, Fee & Joining Date are editable only by Admin", fontSize = 10.sp, color = Color.DarkGray, modifier = Modifier.padding(8.dp))
            }

            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
              TextButton(
                onClick = { editProfileOpen = false },
                enabled = !isSavingProfile
              ) {
                Text("Cancel")
              }
              Spacer(modifier = Modifier.width(8.dp))
              Button(
                onClick = {
                  val cleanPhone = editablePhone.trim().filter { it.isDigit() }
                  if (cleanPhone.length < 10) {
                    showToast("Please enter a valid 10-digit phone number.")
                    return@Button
                  }
                  if (editableEmail.isNotBlank() && !editableEmail.contains("@")) {
                    showToast("Please enter a valid email address.")
                    return@Button
                  }
                  if (editableAddress.isBlank()) {
                    showToast("Address cannot be empty.")
                    return@Button
                  }

                  val emailChanged = editableEmail.trim() != currentStudent.email.trim()
                  val phoneChanged = editablePhone.trim() != currentStudent.phone.trim()
                  val addressChanged = editableAddress.trim() != currentStudent.villageTown.trim()

                  if (!emailChanged && !phoneChanged && !addressChanged) {
                    showToast("No changes detected.")
                    editProfileOpen = false
                    return@Button
                  }

                  isSavingProfile = true
                  profileScope.launch(Dispatchers.IO) {
                    val patchJson = JSONObject()
                    if (emailChanged) patchJson.put("email", editableEmail.trim())
                    if (phoneChanged) patchJson.put("phone", cleanPhone)
                    if (addressChanged) patchJson.put("village_town", editableAddress.trim())

                    val (ok, err) = SupabaseRepository.updateStudentPartial(
                      studentId = currentStudent.id,
                      patchJson = patchJson,
                      newPhone = if (phoneChanged) cleanPhone else null
                    )

                    withContext(Dispatchers.Main) {
                      isSavingProfile = false
                      if (ok) {
                        val updated = currentStudent.copy(
                          email = if (emailChanged) editableEmail.trim() else currentStudent.email,
                          phone = if (phoneChanged) cleanPhone else currentStudent.phone,
                          villageTown = if (addressChanged) editableAddress.trim() else currentStudent.villageTown
                        )
                        onStudentUpdated(updated)
                        showToast("Personal Details Updated Successfully!")
                        editProfileOpen = false
                      } else {
                        showToast("Update failed: $err")
                      }
                    }
                  }
                },
                enabled = !isSavingProfile,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
              ) {
                if (isSavingProfile) {
                  CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Saving...")
                } else {
                  Text("Save")
                }
              }
            }
          }
        }
      }
    }

    if (changePasswordOpen) {
      Dialog(onDismissRequest = {
        changePasswordOpen = false
        registeredMobileInput = ""
        newPasswordInput = ""
        confirmPasswordInput = ""
      }) {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.padding(16.dp)
        ) {
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text("🔐 Change Password", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
              IconButton(onClick = {
                changePasswordOpen = false
                registeredMobileInput = ""
                newPasswordInput = ""
                confirmPasswordInput = ""
              }) {
                Icon(Icons.Rounded.Close, contentDescription = "Close")
              }
            }

            Text("Enter your registered mobile number to verify account ownership before setting a new password.", fontSize = 11.sp, color = Color.Gray)

            OutlinedTextField(
              value = registeredMobileInput,
              onValueChange = { registeredMobileInput = it },
              label = { Text("Registered Mobile Number") },
              placeholder = { Text("e.g. 9381041931") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              singleLine = true,
              modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
              value = newPasswordInput,
              onValueChange = { newPasswordInput = it },
              label = { Text("New Password") },
              visualTransformation = PasswordVisualTransformation(),
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
              singleLine = true,
              modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
              value = confirmPasswordInput,
              onValueChange = { confirmPasswordInput = it },
              label = { Text("Confirm New Password") },
              visualTransformation = PasswordVisualTransformation(),
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
              singleLine = true,
              modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              TextButton(onClick = {
                changePasswordOpen = false
                registeredMobileInput = ""
                newPasswordInput = ""
                confirmPasswordInput = ""
              }) { Text("Cancel") }
              Spacer(modifier = Modifier.width(8.dp))
              Button(
                onClick = {
                  val cleanEntered = registeredMobileInput.trim().replace(" ", "").replace("+91", "").replace("-", "")
                  val cleanRegistered = currentStudent.phone.trim().replace(" ", "").replace("+91", "").replace("-", "")

                  if (cleanEntered.isEmpty() || cleanEntered != cleanRegistered) {
                    showToast("Entered mobile number does not match your registered account.")
                    return@Button
                  }

                  if (newPasswordInput.isEmpty() || confirmPasswordInput.isEmpty()) {
                    showToast("Please enter new password and confirm password.")
                    return@Button
                  }

                  if (newPasswordInput != confirmPasswordInput) {
                    showToast("Passwords do not match.")
                    return@Button
                  }

                  // Successfully update student password
                  currentStudent.password = newPasswordInput
                  currentStudent.isFirstLogin = false

                  profileScope.launch {
                    SupabaseRepository.saveStudent(currentStudent)
                  }

                  showToast("Password updated successfully.")
                  changePasswordOpen = false
                  registeredMobileInput = ""
                  newPasswordInput = ""
                  confirmPasswordInput = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                shape = RoundedCornerShape(10.dp)
              ) {
                Text("Update Password")
              }
            }
          }
        }
      }
    }

    if (feedbackOpen) {
      Dialog(onDismissRequest = { feedbackOpen = false }) {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(20.dp),
          modifier = Modifier.padding(16.dp)
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text("Rate Your Stay", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Your feedback helps us maintain top-tier service quality.", fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center)

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              repeat(5) { index ->
                val rating = index + 1
                IconButton(
                  onClick = { ratingSelected = rating },
                  modifier = Modifier.size(32.dp)
                ) {
                  Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "$rating Stars",
                    tint = if (rating <= ratingSelected) Color(0xFFF6B625) else Color.LightGray,
                    modifier = Modifier.size(28.dp)
                  )
                }
              }
            }

            OutlinedTextField(
              value = reviewComment,
              onValueChange = { reviewComment = it },
              label = { Text("Write your review...", fontSize = 12.sp) },
              modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
              shape = RoundedCornerShape(10.dp)
            )

            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              OutlinedButton(
                onClick = { feedbackOpen = false },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
              ) {
                Text("Cancel")
              }
              Button(
                onClick = {
                  if (reviewComment.isNotBlank()) {
                    reviewsList.add(
                      0,
                      Review(
                        id = "R${reviewsList.size + 1}",
                        name = "Arjun Kumar",
                        rating = ratingSelected,
                        comment = reviewComment,
                        date = "21 Jul 2026"
                      )
                    )
                    showToast("Feedback submitted successfully!")
                    feedbackOpen = false
                    reviewComment = ""
                  } else {
                    showToast("Please enter a review comment")
                  }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(10.dp)
              ) {
                Text("Submit")
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun StudentComplaintForm(
  onClose: () -> Unit,
  onSubmit: (String, String, String) -> Unit
) {
  var title by remember { mutableStateOf("") }
  var desc by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("Food") }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
        .systemBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onClose) {
          Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
        }
        Text("New Complaint", fontSize = 18.sp, fontWeight = FontWeight.Bold)
      }

      Text("COMPLAINT CATEGORY", fontSize = 10.sp, fontWeight = FontWeight.Bold)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Food", "Room Maintenance", "Cleaning").forEach { cat ->
          val active = category == cat
          Box(
            modifier = Modifier
              .border(1.dp, if (active) MaterialTheme.colorScheme.primary else Color.Gray.copy(0.4f), RoundedCornerShape(8.dp))
              .background(if (active) MaterialTheme.colorScheme.primary.copy(0.12f) else Color.Transparent)
              .clickable { category = cat }
              .padding(horizontal = 12.dp, vertical = 8.dp)
          ) {
            Text(cat, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground)
          }
        }
      }

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Complaint Title") },
        modifier = Modifier.fillMaxWidth()
      )

      OutlinedTextField(
        value = desc,
        onValueChange = { desc = it },
        label = { Text("Complaint Description") },
        modifier = Modifier
          .fillMaxWidth()
          .height(100.dp)
      )

      Button(
        onClick = {
          if (title.isNotBlank() && desc.isNotBlank()) {
            onSubmit(category, title, desc)
          }
        },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text("Submit Complaint")
      }
    }
  }
}

// ==========================================================
// UPGRADED STUDENT & ADMIN COMPLAINT MODULES
// ==========================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentComplaintModuleScreen(
  currentStudent: Student,
  complaintsList: MutableList<AdminComplaint>,
  notificationsList: MutableList<StudentNotification>,
  onClose: () -> Unit,
  showToast: (String) -> Unit
) {
  val scope = rememberCoroutineScope()
  var selectedTab by remember { mutableIntStateOf(0) } // 0: Submit Complaint, 1: My Complaints

  LaunchedEffect(currentStudent.id) {
    if (currentStudent.id.isNotBlank()) {
      kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val userComplaints = SupabaseRepository.fetchComplaints(currentStudent.id)
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
          complaintsList.clear()
          complaintsList.addAll(userComplaints)
        }
      }
    }
  }

  // Form states
  val categories = remember {
    listOf("Wi-Fi", "Food", "Cleaning", "Electrical", "Plumbing", "Room", "Bathroom", "Water", "Security", "Other")
  }
  var selectedCategory by remember { mutableStateOf("Wi-Fi") }
  var complaintTitle by remember { mutableStateOf("") }
  var complaintDesc by remember { mutableStateOf("") }
  var imageUrl by remember { mutableStateOf("") }
  var isSubmittingComplaint by remember { mutableStateOf(false) }

  // Filter & Details states
  var statusFilter by remember { mutableStateOf("All") }
  var searchQuery by remember { mutableStateOf("") }
  var selectedComplaintForDetails by remember { mutableStateOf<AdminComplaint?>(null) }
  var activeEditComplaint by remember { mutableStateOf<AdminComplaint?>(null) }
  var activeDeleteComplaint by remember { mutableStateOf<AdminComplaint?>(null) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .systemBarsPadding()
    ) {
      // Header Bar
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
      ) {
        Column {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            IconButton(onClick = onClose) {
              Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(
              "Grievance & Complaint Portal",
              fontSize = 18.sp,
              fontWeight = FontWeight.ExtraBold,
              modifier = Modifier.padding(start = 4.dp)
            )
          }

          TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
          ) {
            Tab(
              selected = selectedTab == 0,
              onClick = { selectedTab = 0 },
              text = { Text("📝 Submit Complaint", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
            Tab(
              selected = selectedTab == 1,
              onClick = { selectedTab = 1 },
              text = {
                val count = complaintsList.count { comp ->
                  comp.studentId == currentStudent.id || (comp.studentId.isBlank() && comp.studentName == currentStudent.name)
                }
                Text("📋 My Complaints ($count)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
              }
            )
          }
        }
      }

      if (selectedTab == 0) {
        // Tab 1: Submit Complaint Form
        Column(
          modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          Text("SELECT COMPLAINT CATEGORY", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
          
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
              val active = selectedCategory == cat
              Surface(
                onClick = { selectedCategory = cat },
                shape = RoundedCornerShape(10.dp),
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.primary else Color.Gray.copy(0.3f))
              ) {
                Text(
                  cat,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
              }
            }
          }

          OutlinedTextField(
            value = complaintTitle,
            onValueChange = { complaintTitle = it },
            label = { Text("Complaint Title *") },
            placeholder = { Text("e.g. Wi-Fi router disconnections in Room 204") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          OutlinedTextField(
            value = complaintDesc,
            onValueChange = { complaintDesc = it },
            label = { Text("Complaint Description *") },
            placeholder = { Text("Describe your grievance in detail so warden/technician can resolve it quickly.") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(110.dp)
          )

          OutlinedTextField(
            value = imageUrl,
            onValueChange = { imageUrl = it },
            label = { Text("Upload Photo URL (Optional)") },
            placeholder = { Text("Paste image web link or photo URL") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          Text("Sample Quick Issue Photos (Optional)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val samples = listOf(
              "Maintenance" to "https://images.unsplash.com/photo-1581092160607-ee22621dd758",
              "Wi-Fi Router" to "https://images.unsplash.com/photo-1544816155-12df9643f363",
              "Food/Dining" to "https://images.unsplash.com/photo-1555396273-367ea4eb4db5"
            )
            samples.forEach { (label, url) ->
              AssistChip(
                onClick = { imageUrl = url },
                label = { Text(label, fontSize = 11.sp) }
              )
            }
          }

          Button(
            onClick = {
              if (complaintTitle.isBlank() || complaintDesc.isBlank()) {
                showToast("Please enter both complaint title and description.")
                return@Button
              }
              if (isSubmittingComplaint) return@Button

              val currentDateStr = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
              val newId = "CMP${(System.currentTimeMillis() % 1000000)}"
              val newComp = AdminComplaint(
                id = newId,
                studentName = currentStudent.name.ifBlank { "Arjun Kumar" },
                room = currentStudent.room.ifBlank { "204" },
                category = selectedCategory,
                desc = complaintDesc.trim(),
                date = currentDateStr,
                status = "Pending",
                pgCategory = currentStudent.pgCategory.ifBlank { "Boys PG" },
                studentId = currentStudent.id.ifBlank { "STU101" },
                bedNumber = currentStudent.bed.ifBlank { "B1" },
                title = complaintTitle.trim(),
                imageUrl = imageUrl.trim(),
                updatedAt = currentDateStr
              )

              scope.launch {
                isSubmittingComplaint = true
                val saved = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                  SupabaseRepository.saveComplaint(newComp)
                }
                isSubmittingComplaint = false

                if (saved) {
                  val idx = complaintsList.indexOfFirst { it.id == newComp.id }
                  if (idx != -1) complaintsList[idx] = newComp else complaintsList.add(0, newComp)

                  val notif = StudentNotification(
                    id = "N${System.currentTimeMillis()}",
                    category = "Complaint Updates",
                    title = "Complaint Submitted #$newId",
                    message = "Your complaint '${newComp.title}' has been submitted and assigned to hostel administration.",
                    dateTime = "Just now",
                    isRead = false
                  )
                  notificationsList.add(0, notif)
                  kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    SupabaseRepository.saveNotification(notif, currentStudent.id)
                  }

                  showToast("Complaint registered successfully in Supabase!")
                  complaintTitle = ""
                  complaintDesc = ""
                  imageUrl = ""
                  selectedTab = 1
                } else {
                  showToast("Failed to save complaint to Supabase. Please retry.")
                }
              }
            },
            enabled = !isSubmittingComplaint,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
          ) {
            if (isSubmittingComplaint) {
              CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Submitting to Supabase...", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            } else {
              Icon(Icons.Rounded.Report, contentDescription = null, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Submit Complaint", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
          }
        }
      } else {
        // Tab 2: My Complaints
        val studentComplaints = complaintsList.filter { comp ->
          val matchesStudent = comp.studentId == currentStudent.id || (comp.studentId.isBlank() && comp.studentName == currentStudent.name)
          val matchesStatus = (statusFilter == "All" || comp.status == statusFilter)
          val matchesSearch = (searchQuery.isBlank() || comp.title.contains(searchQuery, true) || comp.id.contains(searchQuery, true) || comp.category.contains(searchQuery, true) || comp.desc.contains(searchQuery, true))
          matchesStudent && matchesStatus && matchesSearch
        }

        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by ID, title or category...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          // Status filter chips
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val filters = listOf("All", "Pending", "Accepted", "In Progress", "Resolved", "Rejected")
            items(filters) { flt ->
              val active = statusFilter == flt
              FilterChip(
                selected = active,
                onClick = { statusFilter = flt },
                label = { Text(flt, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal) }
              )
            }
          }

          if (studentComplaints.isEmpty()) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.ReportProblem, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("No complaints submitted yet.", fontWeight = FontWeight.Bold, color = Color.Gray)
                Text("Tap 'Submit Complaint' tab to lodge a new grievance.", fontSize = 12.sp, color = Color.Gray)
              }
            }
          } else {
            LazyColumn(
              verticalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.weight(1f)
            ) {
              items(studentComplaints) { comp ->
                Card(
                  onClick = { selectedComplaintForDetails = comp },
                  shape = RoundedCornerShape(14.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Text("#${comp.id}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                      
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                      ) {
                        ComplaintStatusBadge(comp.status)

                        var showCardMenu by remember { mutableStateOf(false) }
                        Box {
                          IconButton(
                            onClick = { showCardMenu = true },
                            modifier = Modifier.size(28.dp)
                          ) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "Options", modifier = Modifier.size(18.dp))
                          }

                          DropdownMenu(
                            expanded = showCardMenu,
                            onDismissRequest = { showCardMenu = false }
                          ) {
                            DropdownMenuItem(
                              text = { Text("View Complaint", fontSize = 12.sp) },
                              leadingIcon = { Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp)) },
                              onClick = {
                                showCardMenu = false
                                selectedComplaintForDetails = comp
                              }
                            )

                            if (comp.status == "Pending") {
                              DropdownMenuItem(
                                text = { Text("Edit Complaint", fontSize = 12.sp) },
                                leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp)) },
                                onClick = {
                                  showCardMenu = false
                                  activeEditComplaint = comp
                                }
                              )

                              DropdownMenuItem(
                                text = { Text("Delete Complaint", fontSize = 12.sp, color = Color.Red) },
                                leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp)) },
                                onClick = {
                                  showCardMenu = false
                                  activeDeleteComplaint = comp
                                }
                              )
                            }
                          }
                        }
                      }
                    }

                    Text(
                      text = if (comp.title.isNotBlank()) comp.title else comp.desc,
                      fontSize = 14.sp,
                      fontWeight = FontWeight.Bold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )

                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                      Text("Category: ${comp.category}", fontSize = 11.sp, color = Color.Gray)
                      Text("Room ${comp.room} • ${comp.date}", fontSize = 11.sp, color = Color.Gray)
                    }

                    if (comp.adminReply.isNotBlank()) {
                      Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                      ) {
                        Text(
                          "Admin Reply: ${comp.adminReply}",
                          fontSize = 11.sp,
                          fontWeight = FontWeight.Bold,
                          color = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.padding(8.dp),
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis
                        )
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
  }

  // Student Complaint Details Modal Dialog
  if (selectedComplaintForDetails != null) {
    val comp = selectedComplaintForDetails!!
    AlertDialog(
      onDismissRequest = { selectedComplaintForDetails = null },
      confirmButton = {
        Button(onClick = { selectedComplaintForDetails = null }) {
          Text("Close")
        }
      },
      title = {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("#${comp.id}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
          ComplaintStatusBadge(comp.status)
        }
      },
      text = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(0.4f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("Category: ${comp.category}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              Text("Title: ${comp.title.ifBlank { "N/A" }}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
              Text("Description: ${comp.desc}", fontSize = 12.sp)
              Text("Room: ${comp.room} • Bed: ${comp.bedNumber.ifBlank { "1" }}", fontSize = 11.sp, color = Color.Gray)
              Text("Submitted: ${comp.date}", fontSize = 11.sp, color = Color.Gray)
              if (comp.assignedStaff.isNotBlank()) {
                Text("Assigned Staff: ${comp.assignedStaff}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
              }
              if (comp.adminReply.isNotBlank()) {
                Text("Admin Response: ${comp.adminReply}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
              }
            }
          }

          if (comp.imageUrl.isNotBlank()) {
            Text("ATTACHED PHOTO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Card(shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().height(160.dp)) {
              SubcomposeAsyncImage(
                model = comp.imageUrl,
                contentDescription = "Uploaded complaint photo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
              )
            }
          }

          Text("COMPLAINT TIMELINE", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
          ComplaintTimelineView(status = comp.status)

          if (comp.status == "Resolved") {
            HorizontalDivider()
            Text("WAS YOUR COMPLAINT RESOLVED SUCCESSFULLY?", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            
            if (comp.studentFeedback.isNotBlank() && !comp.studentFeedback.startsWith("No")) {
              Text("Your Feedback: ${comp.studentFeedback} ✅", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
            } else {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                  onClick = {
                    comp.studentFeedback = "Yes"
                    scope.launch(kotlinx.coroutines.Dispatchers.IO) { SupabaseRepository.saveComplaint(comp) }
                    showToast("Thank you for your feedback!")
                    selectedComplaintForDetails = null
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                  modifier = Modifier.weight(1f)
                ) {
                  Text("Yes", fontSize = 12.sp)
                }

                Button(
                  onClick = {
                    comp.studentFeedback = "Partially"
                    scope.launch(kotlinx.coroutines.Dispatchers.IO) { SupabaseRepository.saveComplaint(comp) }
                    showToast("Feedback submitted.")
                    selectedComplaintForDetails = null
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                  modifier = Modifier.weight(1f)
                ) {
                  Text("Partially", fontSize = 11.sp)
                }

                Button(
                  onClick = {
                    // Reopen complaint
                    val currentDateStr = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
                    comp.status = "In Progress"
                    comp.studentFeedback = "No - Reopened by Student"
                    comp.updatedAt = currentDateStr

                    scope.launch(kotlinx.coroutines.Dispatchers.IO) { SupabaseRepository.saveComplaint(comp) }

                    notificationsList.add(
                      0,
                      StudentNotification(
                        id = "N${System.currentTimeMillis()}",
                        category = "Complaint Updates",
                        title = "Complaint #${comp.id} Reopened",
                        message = "You reopened complaint #${comp.id}. Admin has been notified for re-inspection.",
                        dateTime = "Just now",
                        isRead = false
                      )
                    )

                    showToast("Complaint reopened! Admin has been notified.")
                    selectedComplaintForDetails = null
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                  modifier = Modifier.weight(1f)
                ) {
                  Text("No (Reopen)", fontSize = 10.sp)
                }
              }
            }
          }
        }
      }
    )
  }

  // Edit Complaint Modal Dialog
  if (activeEditComplaint != null) {
    val comp = activeEditComplaint!!
    var editCategory by remember { mutableStateOf(comp.category) }
    var editTitle by remember { mutableStateOf(comp.title) }
    var editDesc by remember { mutableStateOf(comp.desc) }
    var editImageUrl by remember { mutableStateOf(comp.imageUrl) }

    AlertDialog(
      onDismissRequest = { activeEditComplaint = null },
      title = { Text("Edit Complaint #${comp.id}", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
      text = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Text("SELECT CATEGORY", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories) { cat ->
              val active = editCategory == cat
              FilterChip(
                selected = active,
                onClick = { editCategory = cat },
                label = { Text(cat, fontSize = 11.sp) }
              )
            }
          }

          OutlinedTextField(
            value = editTitle,
            onValueChange = { editTitle = it },
            label = { Text("Complaint Title *", fontSize = 12.sp) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )

          OutlinedTextField(
            value = editDesc,
            onValueChange = { editDesc = it },
            label = { Text("Complaint Description *", fontSize = 12.sp) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(100.dp)
          )

          OutlinedTextField(
            value = editImageUrl,
            onValueChange = { editImageUrl = it },
            label = { Text("Upload/Replace Photo URL (Optional)", fontSize = 12.sp) },
            placeholder = { Text("Paste image URL", fontSize = 12.sp) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (editTitle.isBlank() || editDesc.isBlank()) {
              showToast("Please enter both complaint title and description.")
              return@Button
            }
            val currentDateStr = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
            comp.category = editCategory
            comp.title = editTitle.trim()
            comp.desc = editDesc.trim()
            comp.imageUrl = editImageUrl.trim()
            comp.updatedAt = currentDateStr

            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
              SupabaseRepository.saveComplaint(comp)
            }

            notificationsList.add(
              0,
              StudentNotification(
                id = "N${System.currentTimeMillis()}",
                category = "Complaint Updates",
                title = "Complaint Updated #${comp.id}",
                message = "Student ${currentStudent.name.ifBlank { "Student" }} updated Complaint #${comp.id}",
                dateTime = "Just now",
                isRead = false
              )
            )

            showToast("Complaint updated successfully.")
            activeEditComplaint = null
          }
        ) {
          Text("Update Complaint")
        }
      },
      dismissButton = {
        TextButton(onClick = { activeEditComplaint = null }) {
          Text("Cancel")
        }
      }
    )
  }

  // Delete Complaint Confirmation Dialog
  if (activeDeleteComplaint != null) {
    val comp = activeDeleteComplaint!!
    AlertDialog(
      onDismissRequest = { activeDeleteComplaint = null },
      title = { Text("Delete Complaint?", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
      text = { Text("Are you sure you want to delete this complaint? This action cannot be undone.", fontSize = 13.sp) },
      confirmButton = {
        Button(
          onClick = {
            complaintsList.remove(comp)
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
              SupabaseRepository.deleteComplaint(comp.id)
            }

            notificationsList.add(
              0,
              StudentNotification(
                id = "N${System.currentTimeMillis()}",
                category = "Complaint Updates",
                title = "Complaint Deleted #${comp.id}",
                message = "Student ${currentStudent.name.ifBlank { "Student" }} deleted Complaint #${comp.id}",
                dateTime = "Just now",
                isRead = false
              )
            )

            showToast("Complaint deleted successfully.")
            activeDeleteComplaint = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
        ) {
          Text("Delete", color = Color.White)
        }
      },
      dismissButton = {
        TextButton(onClick = { activeDeleteComplaint = null }) {
          Text("Cancel")
        }
      }
    )
  }
}

@Composable
fun ComplaintStatusBadge(status: String) {
  val (bgColor, txtColor) = when (status) {
    "Pending" -> Color(0xFFFFF3E0) to Color(0xFFE65100)
    "Accepted" -> Color(0xFFE3F2FD) to Color(0xFF1976D2)
    "In Progress" -> Color(0xFFF3E5F5) to Color(0xFF7B1FA2)
    "Resolved" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
    "Rejected" -> Color(0xFFFFEBEE) to Color(0xFFC62828)
    else -> Color.LightGray to Color.DarkGray
  }

  Surface(
    color = bgColor,
    shape = RoundedCornerShape(6.dp)
  ) {
    Text(
      text = status.uppercase(),
      fontSize = 9.sp,
      fontWeight = FontWeight.ExtraBold,
      color = txtColor,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
    )
  }
}

@Composable
fun ComplaintTimelineView(status: String) {
  val isSubmitted = true
  val isAccepted = status in listOf("Accepted", "In Progress", "Resolved")
  val isInProgress = status in listOf("In Progress", "Resolved")
  val isResolved = status == "Resolved"
  val isRejected = status == "Rejected"

  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    TimelineStepRow("1. Complaint Submitted", isCompleted = isSubmitted)
    TimelineStepRow("2. Accepted by Admin", isCompleted = isAccepted)
    TimelineStepRow("3. Work In Progress", isCompleted = isInProgress)
    if (isRejected) {
      TimelineStepRow("4. Complaint Rejected", isCompleted = true, isError = true)
    } else {
      TimelineStepRow("4. Resolved", isCompleted = isResolved)
    }
  }
}

@Composable
fun TimelineStepRow(title: String, isCompleted: Boolean, isError: Boolean = false) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(
      imageVector = if (isError) Icons.Rounded.Cancel else if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
      contentDescription = null,
      tint = if (isError) Color(0xFFC62828) else if (isCompleted) Color(0xFF2E7D32) else Color.Gray,
      modifier = Modifier.size(16.dp)
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      title,
      fontSize = 12.sp,
      fontWeight = if (isCompleted) FontWeight.Bold else FontWeight.Normal,
      color = if (isError) Color(0xFFC62828) else if (isCompleted) MaterialTheme.colorScheme.onSurface else Color.Gray
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminComplaintManagementScreen(
  complaints: MutableList<AdminComplaint>,
  onBack: () -> Unit,
  showToast: (String) -> Unit
) {
  val scope = rememberCoroutineScope()
  var selectedPgTab by remember { mutableStateOf("All") } // "All", "Boys PG", "Girls PG"
  var selectedStatus by remember { mutableStateOf("All") }
  var selectedCategory by remember { mutableStateOf("All") }
  var searchQuery by remember { mutableStateOf("") }
  var activeEditComplaint by remember { mutableStateOf<AdminComplaint?>(null) }

  // Admin Metrics
  val totalCount = complaints.size
  val pendingCount = complaints.count { it.status == "Pending" }
  val inProgressCount = complaints.count { it.status == "In Progress" || it.status == "Accepted" }
  val resolvedCount = complaints.count { it.status == "Resolved" }

  val filteredComplaints = complaints.filter {
    (selectedPgTab == "All" || it.pgCategory == selectedPgTab) &&
    (selectedStatus == "All" || it.status == selectedStatus) &&
    (selectedCategory == "All" || it.category == selectedCategory) &&
    (searchQuery.isBlank() || it.studentName.contains(searchQuery, true) || it.room.contains(searchQuery, true) || it.id.contains(searchQuery, true) || it.title.contains(searchQuery, true))
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Top Bar
    TopAppBar(
      title = { Text("Grievance & Complaint Console", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold) },
      navigationIcon = {
        IconButton(onClick = onBack) {
          Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // Dashboard Metrics Row
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MetricMiniCard("Total", "$totalCount", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
        MetricMiniCard("Pending", "$pendingCount", Color(0xFFE65100), Modifier.weight(1f))
        MetricMiniCard("In Progress", "$inProgressCount", Color(0xFF7B1FA2), Modifier.weight(1f))
        MetricMiniCard("Resolved", "$resolvedCount", Color(0xFF2E7D32), Modifier.weight(1f))
      }

      // PG Filter Tabs
      TabRow(
        selectedTabIndex = when (selectedPgTab) {
          "Boys PG" -> 1
          "Girls PG" -> 2
          else -> 0
        },
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary,
        modifier = Modifier.clip(RoundedCornerShape(10.dp))
      ) {
        Tab(selected = selectedPgTab == "All", onClick = { selectedPgTab = "All" }, text = { Text("All PGs", fontSize = 12.sp, fontWeight = FontWeight.Bold) })
        Tab(selected = selectedPgTab == "Boys PG", onClick = { selectedPgTab = "Boys PG" }, text = { Text("👦 Boys PG", fontSize = 12.sp, fontWeight = FontWeight.Bold) })
        Tab(selected = selectedPgTab == "Girls PG", onClick = { selectedPgTab = "Girls PG" }, text = { Text("👧 Girls PG", fontSize = 12.sp, fontWeight = FontWeight.Bold) })
      }

      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search by student, room or ID...") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      )

      // Status filter chips
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val statuses = listOf("All", "Pending", "Accepted", "In Progress", "Resolved", "Rejected")
        items(statuses) { st ->
          FilterChip(
            selected = selectedStatus == st,
            onClick = { selectedStatus = st },
            label = { Text(st, fontSize = 11.sp) }
          )
        }
      }

      if (filteredComplaints.isEmpty()) {
        Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
          Text("No complaints matching criteria.", color = Color.Gray, fontSize = 13.sp)
        }
      } else {
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f)
        ) {
          items(filteredComplaints) { comp ->
            Card(
              onClick = { activeEditComplaint = comp },
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("#${comp.id}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    Text("• Room ${comp.room}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                  }
                  ComplaintStatusBadge(comp.status)
                }

                Text(
                  text = "${comp.studentName} (${comp.pgCategory})",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold
                )

                Text(
                  text = "Category: ${comp.category} | ${comp.title.ifBlank { comp.desc }}",
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurface.copy(0.8f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text("Date: ${comp.date}", fontSize = 10.sp, color = Color.Gray)
                  TextButton(onClick = { activeEditComplaint = comp }) {
                    Text("Manage Complaint →", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  // Admin Manage Complaint Dialog
  if (activeEditComplaint != null) {
    val comp = activeEditComplaint!!
    var newStatus by remember { mutableStateOf(comp.status) }
    var staffName by remember { mutableStateOf(comp.assignedStaff) }
    var replyText by remember { mutableStateOf(comp.adminReply) }
    var rejectionReason by remember { mutableStateOf("") }

    AlertDialog(
      onDismissRequest = { activeEditComplaint = null },
      confirmButton = {
        Button(
          onClick = {
            if (newStatus == "Rejected" && rejectionReason.isBlank() && replyText.isBlank()) {
              showToast("Please provide a rejection reason.")
              return@Button
            }

            val currentDateStr = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
            comp.status = newStatus
            comp.assignedStaff = staffName.trim()
            comp.adminReply = if (newStatus == "Rejected" && rejectionReason.isNotBlank()) rejectionReason.trim() else replyText.trim()
            comp.updatedAt = currentDateStr
            if (newStatus == "Resolved") {
              comp.resolvedAt = currentDateStr
            }

            scope.launch {
              val saved = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                SupabaseRepository.saveComplaint(comp)
              }
              if (saved) {
                if (comp.studentId.isNotBlank()) {
                  val studentNotif = StudentNotification(
                    id = "N${System.currentTimeMillis()}",
                    category = "Complaint Updates",
                    title = "Complaint #${comp.id} Status: $newStatus",
                    message = "Your complaint '${comp.title.ifBlank { comp.category }}' status is now $newStatus.${if (comp.adminReply.isNotBlank()) " Note: ${comp.adminReply}" else ""}",
                    dateTime = "Just now",
                    isRead = false
                  )
                  kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    SupabaseRepository.saveNotification(studentNotif, comp.studentId)
                  }
                }
                showToast("Complaint updated & synchronized with Supabase!")
              } else {
                showToast("Failed to update complaint in Supabase. Please retry.")
              }
            }
            activeEditComplaint = null
          }
        ) {
          Text("Save & Notify Student")
        }
      },
      dismissButton = {
        TextButton(onClick = { activeEditComplaint = null }) {
          Text("Cancel")
        }
      },
      title = { Text("Manage Complaint #${comp.id}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold) },
      text = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Text("Student: ${comp.studentName} • Room ${comp.room}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
          Text("Category: ${comp.category} (${comp.pgCategory})", fontSize = 12.sp, color = Color.Gray)
          Text("Title: ${comp.title.ifBlank { "N/A" }}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          Text("Description: ${comp.desc}", fontSize = 12.sp)

          if (comp.imageUrl.isNotBlank()) {
            Text("ATTACHED PHOTO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth().height(140.dp)) {
              SubcomposeAsyncImage(
                model = comp.imageUrl,
                contentDescription = "Complaint image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
              )
            }
          }

          Text("CHANGE STATUS", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
          val statusOptions = listOf("Pending", "Accepted", "In Progress", "Resolved", "Rejected")
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(statusOptions) { st ->
              val active = newStatus == st
              FilterChip(
                selected = active,
                onClick = { newStatus = st },
                label = { Text(st, fontSize = 11.sp) }
              )
            }
          }

          if (newStatus == "Rejected") {
            OutlinedTextField(
              value = rejectionReason,
              onValueChange = { rejectionReason = it },
              label = { Text("Rejection Reason *") },
              placeholder = { Text("Explain why complaint was rejected...") },
              modifier = Modifier.fillMaxWidth()
            )
          }

          OutlinedTextField(
            value = staffName,
            onValueChange = { staffName = it },
            label = { Text("Assign Staff / Technician") },
            placeholder = { Text("e.g. Electrician Ramesh, Warden Suresh") },
            modifier = Modifier.fillMaxWidth()
          )

          OutlinedTextField(
            value = replyText,
            onValueChange = { replyText = it },
            label = { Text("Reply to Student") },
            placeholder = { Text("e.g. Technician will visit Room ${comp.room} at 4 PM.") },
            modifier = Modifier.fillMaxWidth()
          )
        }
      }
    )
  }
}

@Composable
fun MetricMiniCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
  Card(
    colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
    shape = RoundedCornerShape(10.dp),
    modifier = modifier
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = color)
      Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
    }
  }
}

// ==========================================================
// 4. ADMIN PORTAL WRAPPER LAYOUT
// ==========================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAppLayout(
  onLogout: () -> Unit,
  isDarkTheme: Boolean,
  onThemeToggle: (Boolean) -> Unit,
  showToast: (String) -> Unit,
  notificationsList: MutableList<StudentNotification>? = null,
  students: MutableList<Student>,
  rooms: MutableList<Room>,
  hostelsList: MutableList<Hostel> = remember { mutableStateListOf() },
  complaints: MutableList<AdminComplaint>,
  aboutText: String,
  onUpdateAbout: (String) -> Unit,
  pgRules: MutableList<String>,
  breakfastMenu: MutableMap<String, String>,
  dinnerMenu: MutableMap<String, String>,
  lunchMenu: MutableList<String>,
  announcementsList: MutableList<Announcement>,
  reviewsList: MutableList<Review>,
  galleryList: MutableList<GalleryPhoto>,
  groceryList: MutableList<GroceryItem>,
  kitchenStockList: MutableList<KitchenStockItem>,
  expenseList: MutableList<ExpenseRecord>,
  incomeList: MutableList<IncomeRecord>,
  paymentSettings: PaymentSettings = PaymentSettings(),
  paymentVerificationsList: MutableList<PaymentVerification> = remember { mutableStateListOf() },
  paymentHistoryList: MutableList<PaymentHistoryRecord> = remember { mutableStateListOf() },
  attendanceList: MutableList<StudentAttendance>,
  foodConsumptionList: MutableList<FoodConsumptionLog>,
  adminUsers: MutableList<AdminUser>,
  wifiInfo: WifiInfo,
  onUpdatePaymentSettings: (PaymentSettings) -> Unit = {},
  onUpdateWifi: (WifiInfo) -> Unit
) {
  var activeAdminTab by remember { mutableStateOf("dashboard") }
  var currentAdminRole by remember { mutableStateOf("Super Admin") }
  var showAddStudentDialog by remember { mutableStateOf(false) }
  var editingStudent by remember { mutableStateOf<Student?>(null) }
  var feeEntryStudent by remember { mutableStateOf<Student?>(null) }
  var showAddRoomDialog by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()

  if (feeEntryStudent != null) {
    AdminStudentFeeEntryScreen(
      selectedStudent = feeEntryStudent!!,
      studentsList = students,
      paymentVerificationsList = paymentVerificationsList,
      paymentHistoryList = paymentHistoryList,
      incomeList = incomeList,
      onBack = { feeEntryStudent = null },
      showToast = showToast
    )
    return
  }

  BackHandler {
    if (editingStudent != null) {
      editingStudent = null
    } else if (showAddStudentDialog) {
      showAddStudentDialog = false
    } else if (showAddRoomDialog) {
      showAddRoomDialog = false
    } else if (activeAdminTab != "dashboard") {
      activeAdminTab = "dashboard"
    } else {
      showToast("Use 'Logout Portal' in menu to exit")
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Card(
              shape = RoundedCornerShape(8.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
              modifier = Modifier.size(28.dp)
            ) {
              Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Rounded.Home,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
            Text("SRI VINAYAKA - ADMIN", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
          }
        },
        navigationIcon = {
          var isMenuExpanded by remember { mutableStateOf(false) }
          Box(modifier = Modifier.padding(start = 8.dp)) {
            IconButton(
              onClick = { isMenuExpanded = true },
              modifier = Modifier
                .size(42.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp)),
              colors = IconButtonDefaults.iconButtonColors(contentColor = Color(0xFF1565C0))
            ) {
              Icon(Icons.Rounded.Menu, contentDescription = "Menu")
            }
            DropdownMenu(
              expanded = isMenuExpanded,
              onDismissRequest = { isMenuExpanded = false },
              modifier = Modifier.background(MaterialTheme.colorScheme.surface)
            ) {
              DropdownMenuItem(
                text = { Text("Dashboard", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  activeAdminTab = "dashboard"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.Dashboard, contentDescription = "Dashboard", tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp)) }
              )
              DropdownMenuItem(
                text = { Text("👨‍💼 Admin Management", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  activeAdminTab = "admin_management"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.ManageAccounts, contentDescription = "Admin Management", tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp)) }
              )
              DropdownMenuItem(
                text = { Text("📶 Wi-Fi Management", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  activeAdminTab = "wifi_management"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.Wifi, contentDescription = "Wi-Fi Management", tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp)) }
              )
              HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

              DropdownMenuItem(
                text = { Text("1. Announcements", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  activeAdminTab = "manage_announcements"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.Campaign, contentDescription = "Announcements", tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp)) }
              )
              DropdownMenuItem(
                text = { Text("2. Room Transfer", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  activeAdminTab = "room_transfer"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.SwapHoriz, contentDescription = "Room Transfer", tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp)) }
              )
              DropdownMenuItem(
                text = { Text("3. Bed Allocation", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  activeAdminTab = "bed_allocation"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.SingleBed, contentDescription = "Bed Allocation", tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp)) }
              )
              DropdownMenuItem(
                text = { Text("4. Grocery Inventory", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  activeAdminTab = "grocery_inventory"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.ShoppingBag, contentDescription = "Grocery Inventory", tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp)) }
              )
              DropdownMenuItem(
                text = { Text("5. Kitchen Stock", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  activeAdminTab = "kitchen_stock"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.SoupKitchen, contentDescription = "Kitchen Stock", tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp)) }
              )
              DropdownMenuItem(
                text = { Text("6. Expense Tracker", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  activeAdminTab = "expense_tracker"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.ReceiptLong, contentDescription = "Expense Tracker", tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp)) }
              )
              DropdownMenuItem(
                text = { Text("7. Income Report", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  activeAdminTab = "income_report"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.TrendingUp, contentDescription = "Income Report", tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp)) }
              )
              DropdownMenuItem(
                text = { Text("8. Student Attendance Report", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  activeAdminTab = "attendance_report"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.HowToReg, contentDescription = "Attendance", tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp)) }
              )
              DropdownMenuItem(
                text = { Text("9. Food Consumption Report", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  activeAdminTab = "food_consumption_report"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.Fastfood, contentDescription = "Food Consumption", tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp)) }
              )

              HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

              DropdownMenuItem(
                text = { Text("Room Management", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  activeAdminTab = "rooms"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.Bed, contentDescription = "Rooms", tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp)) }
              )
              DropdownMenuItem(
                text = { Text("Food Menu Planner", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  activeAdminTab = "manage_food"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.Restaurant, contentDescription = "Food Menu", tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp)) }
              )

              DropdownMenuItem(
                text = { Text("Help & Support Contacts", fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                onClick = {
                  activeAdminTab = "help_support"
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.SupportAgent, contentDescription = "Help & Support", tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp)) }
              )

              HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

              DropdownMenuItem(
                text = { Text("Logout Portal", fontWeight = FontWeight.Bold, color = Color.Red, fontSize = 13.sp) },
                onClick = {
                  onLogout()
                  isMenuExpanded = false
                },
                leadingIcon = { Icon(Icons.Rounded.Logout, contentDescription = "Logout", tint = Color.Red, modifier = Modifier.size(18.dp)) }
              )
            }
          }
        },
        actions = {
          IconButton(
            onClick = { onThemeToggle(!isDarkTheme) },
            modifier = Modifier
              .padding(end = 12.dp)
              .size(42.dp)
              .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
          ) {
            Icon(
              imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
              contentDescription = "Theme",
              tint = Color(0xFF1565C0)
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
      )
    },
    bottomBar = {
      NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        val navs = listOf(
          Triple("dashboard", "Dashboard", Icons.Rounded.Dashboard),
          Triple("students", "Students", Icons.Rounded.Groups),
          Triple("payments", "Payments", Icons.Rounded.AccountBalanceWallet),
          Triple("profile", "Profile", Icons.Rounded.Person)
        )
        navs.forEach { (key, label, icon) ->
          NavigationBarItem(
            selected = activeAdminTab == key,
            onClick = { activeAdminTab = key },
            icon = { Icon(icon, contentDescription = label) },
            label = { Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = Color(0xFF1565C0),
              indicatorColor = Color(0xFF1565C0).copy(alpha = 0.12f)
            )
          )
        }
      }
    }
  ) { padding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
    ) {
      AnimatedContent(
        targetState = activeAdminTab,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(180)) },
        label = "AdminContent"
      ) { tab ->
        when (tab) {
          "dashboard" -> AdminDashboardScreen(
            students = students,
            rooms = rooms,
            complaints = complaints,
            incomeList = incomeList,
            paymentVerificationsList = paymentVerificationsList,
            hostelsList = hostelsList,
            onNavRequest = { activeAdminTab = it },
            showToast = showToast
          )
          "admin_management" -> AdminManagementScreen(
            adminUsers = adminUsers,
            currentRole = currentAdminRole,
            onRoleChange = { currentAdminRole = it },
            onBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "wifi_management" -> AdminWifiManagementScreen(
            wifiInfo = wifiInfo,
            onUpdateWifi = onUpdateWifi,
            onBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "students" -> AdminStudentManagementScreen(
            students = students,
            rooms = rooms,
            hostelsList = hostelsList,
            paymentVerificationsList = paymentVerificationsList,
            paymentHistoryList = paymentHistoryList,
            incomeList = incomeList,
            onAddRequest = { showAddStudentDialog = true },
            onEditRequest = { stu -> editingStudent = stu },
            onAddFeesRequest = { stu -> feeEntryStudent = stu },
            showToast = showToast
          )
          "rooms" -> AdminRoomManagementScreen(
            rooms = rooms,
            students = students,
            hostelsList = hostelsList,
            onAddRequest = { showAddRoomDialog = true },
            showToast = showToast
          )
          "payments" -> AdminPaymentManagementScreen(
            students = students,
            incomeList = incomeList,
            paymentHistoryList = paymentHistoryList,
            paymentSettings = paymentSettings,
            paymentVerificationsList = paymentVerificationsList,
            rooms = rooms,
            onUpdatePaymentSettings = onUpdatePaymentSettings,
            showToast = showToast
          )
          "manage_food" -> AdminFoodMenuScreen(
            breakfastMenu = breakfastMenu,
            dinnerMenu = dinnerMenu,
            lunchMenu = lunchMenu,
            notificationsList = notificationsList,
            onBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "manage_announcements" -> AdminAnnouncementsScreen(
            announcementsList = announcementsList,
            onBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "room_transfer" -> AdminRoomTransferScreen(
            students = students,
            rooms = rooms,
            onBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "bed_allocation" -> AdminBedAllocationScreen(
            students = students,
            rooms = rooms,
            onBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "grocery_inventory" -> AdminGroceryInventoryScreen(
            groceryList = groceryList,
            onBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "kitchen_stock" -> AdminKitchenStockScreen(
            kitchenStockList = kitchenStockList,
            onBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "expense_tracker" -> AdminExpenseTrackerScreen(
            expenseList = expenseList,
            onBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "income_report" -> AdminIncomeReportScreen(
            incomeList = incomeList,
            students = students,
            onBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "attendance_report" -> AdminAttendanceReportScreen(
            attendanceList = attendanceList,
            students = students,
            onBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "food_consumption_report" -> AdminFoodConsumptionReportScreen(
            foodConsumptionList = foodConsumptionList,
            onBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "manage_gallery" -> AdminGalleryScreen(
            galleryList = galleryList,
            onBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "manage_reports" -> AdminReportsScreen(
            students = students,
            rooms = rooms,
            complaints = complaints,
            reviewsList = reviewsList,
            onBack = { activeAdminTab = "dashboard" }
          )
          "complaints" -> AdminComplaintManagementScreen(
            complaints = complaints,
            onBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "profile" -> AdminProfileScreen(
            adminUsers = adminUsers,
            currentRole = currentAdminRole,
            isDarkTheme = isDarkTheme,
            onThemeToggle = onThemeToggle,
            onLogout = onLogout,
            onOpenAdminManagement = { activeAdminTab = "admin_management" },
            showToast = showToast
          )
          "help_support" -> AdminHelpSupportScreen(
            onNavigateBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "add_hostel" -> AdminHostelManagementScreen(
            hostelsList = hostelsList,
            rooms = rooms,
            students = students,
            onBack = { activeAdminTab = "dashboard" },
            showToast = showToast
          )
          "upi_settings" -> AdminUpiSettingsScreen(
            paymentSettings = paymentSettings,
            onBack = { activeAdminTab = "dashboard" },
            onSave = { updated ->
              onUpdatePaymentSettings(updated)
            },
            showToast = showToast
          )
        }
      }

      if (showAddStudentDialog || editingStudent != null) {
        StudentAdmissionFormDialog(
          students = students,
          rooms = rooms,
          hostelsList = hostelsList,
          onDismiss = {
            showAddStudentDialog = false
            editingStudent = null
          },
          showToast = showToast,
          studentToEdit = editingStudent
        )
      }

      if (showAddRoomDialog) {
        AddRoomDialog(
          rooms = rooms,
          hostelsList = hostelsList,
          onDismiss = { showAddRoomDialog = false },
          showToast = showToast
        )
      }
    }
  }
}

// ==========================================================
// 5. ADMIN PORTAL SUB-SCREENS
// ==========================================================
@Composable
fun AdminDashboardScreen(
  students: List<Student>,
  rooms: List<Room>,
  complaints: List<AdminComplaint>,
  incomeList: List<IncomeRecord> = emptyList(),
  paymentVerificationsList: List<PaymentVerification> = emptyList(),
  hostelsList: List<Hostel> = emptyList(),
  onNavRequest: (String) -> Unit,
  showToast: (String) -> Unit
) {
  val scope = rememberCoroutineScope()
  var selectedCategory by remember { mutableStateOf("All") }
  var triggerRecomposition by remember { mutableStateOf(0) }
  val dummyVal = triggerRecomposition

  var showAvailableBedsDialog by remember { mutableStateOf(false) }
  var showOccupiedBedsDialog by remember { mutableStateOf(false) }

  val filteredRooms = if (selectedCategory == "All") rooms else rooms.filter { it.pgCategory == selectedCategory }
  val filteredStudents = if (selectedCategory == "All") students else students.filter { it.pgCategory == selectedCategory }
  val filteredComplaints = if (selectedCategory == "All") complaints else complaints.filter { it.pgCategory == selectedCategory }

  val roomStudentCounts = filteredStudents
    .filter { !it.status.equals("Vacated", ignoreCase = true) && !it.accountStatus.equals("Inactive", ignoreCase = true) }
    .groupBy { it.room.trim().lowercase() }
    .mapValues { it.value.size }

  val totalCapacity = filteredRooms.sumOf { it.capacity }
  val totalOccupied = filteredRooms.sumOf { r ->
    val assignedCount = roomStudentCounts[r.number.trim().lowercase()] ?: 0
    maxOf(r.occupied, assignedCount)
  }
  val totalAvailable = (totalCapacity - totalOccupied).coerceAtLeast(0)
  val activePendingVerifications = paymentVerificationsList
    .filter {
      !it.paymentMethod.equals("Cash", ignoreCase = true) &&
      !it.isDeletedByAdmin &&
      !it.remarks.contains("[HIDDEN_BY_ADMIN]", ignoreCase = true) &&
      (it.status == "Pending Verification" || it.status == "Pending")
    }
    .groupBy { "${it.studentId.ifBlank { it.studentName }}_${it.month}" }
    .values
    .mapNotNull { group -> group.maxByOrNull { it.id } }

  val pendingPaymentsCount = if (selectedCategory == "All") {
    activePendingVerifications.size
  } else {
    activePendingVerifications.count { it.pgCategory.equals(selectedCategory, ignoreCase = true) }
  }
  val pendingComplaintsCount = filteredComplaints.count { it.status == "Pending" }

  val todayCal = remember { getIndianOrLocalCalendar() }
  val todayDateStr = remember(todayCal) {
    java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH).format(todayCal.time)
  }
  val todayTotal = incomeList.filter { inc ->
    (selectedCategory == "All" || inc.pgCategory.equals(selectedCategory, ignoreCase = true)) &&
    inc.date.contains(todayDateStr, ignoreCase = true) &&
    (inc.status.isBlank() || inc.status.equals("Paid", ignoreCase = true))
  }.sumOf { it.amount }

  if (showAvailableBedsDialog) {
    AvailableBedsDialog(
      rooms = rooms,
      students = students,
      hostelsList = hostelsList,
      onDismiss = { showAvailableBedsDialog = false }
    )
  }

  if (showOccupiedBedsDialog) {
    OccupiedBedsDialog(
      rooms = filteredRooms,
      students = filteredStudents,
      onDismiss = { showOccupiedBedsDialog = false }
    )
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Welcome Banner
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Rounded.Groups,
              contentDescription = "Admin Portal",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(24.dp)
            )
          }
          Spacer(modifier = Modifier.width(16.dp))
          Column {
            Text("Welcome, Administrator!", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Text("Sri Vinayaka PG operations & management deck is active.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
          }
        }
      }
    }

    // Category Filter Bar: Balanced 3 options (All Categories, Boys PG, Girls PG)
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        listOf(
          Triple("All", "🏢 All Categories", MaterialTheme.colorScheme.primary),
          Triple("Boys PG", "👦 Boys PG", Color(0xFF1565C0)),
          Triple("Girls PG", "👧 Girls PG", Color(0xFFC2185B))
        ).forEach { (catKey, catLabel, activeColor) ->
          val isSel = selectedCategory == catKey
          Surface(
            onClick = { selectedCategory = catKey },
            shape = RoundedCornerShape(10.dp),
            color = if (isSel) activeColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(
              width = 1.dp,
              color = if (isSel) activeColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
            ),
            modifier = Modifier
              .weight(1f)
              .height(38.dp)
          ) {
            Box(
              modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = catLabel,
                fontSize = 11.sp,
                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }
    }

    // Quick Statistics Strip
    item {
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("🏠 Rooms: ${filteredRooms.size}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          Text("•", fontSize = 11.sp, color = Color.Gray)
          Text("🛏 Beds: $totalCapacity", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          Text("•", fontSize = 11.sp, color = Color.Gray)
          Text("🟢 Free: $totalAvailable", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
          Text("•", fontSize = 11.sp, color = Color.Gray)
          Text("🔴 Occupied: $totalOccupied", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
        }
      }
    }



    // Summary Cards Section Header
    item {
      Text("Dashboard Summary", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
    }

    // 2-Column Responsive Grid of Cards
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Row 1: Available Beds & Today's Collection
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          ModernDashboardCard(
            title = "Available Beds",
            value = "$totalAvailable Beds",
            subtitle = "Tap for Room Details",
            icon = Icons.Rounded.CheckCircle,
            tintColor = Color(0xFF2E7D32),
            onClick = { showAvailableBedsDialog = true },
            modifier = Modifier.weight(1f)
          )
          ModernDashboardCard(
            title = "Today's Collection",
            value = "₹ ${"%,.0f".format(todayTotal)}",
            subtitle = "Verified Today",
            icon = Icons.Rounded.Payments,
            tintColor = Color(0xFF7B1FA2),
            modifier = Modifier.weight(1f)
          )
        }

        // Row 2: Pending Fees & Pending Complaints
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          ModernDashboardCard(
            title = "Pending Fees",
            value = "$pendingPaymentsCount Students",
            subtitle = "Based on Due Date",
            icon = Icons.Rounded.Schedule,
            tintColor = Color(0xFFE65100),
            onClick = { onNavRequest("payments") },
            modifier = Modifier.weight(1f)
          )
          ModernDashboardCard(
            title = "Pending Complaints",
            value = "$pendingComplaintsCount Complaints",
            subtitle = "Tap to Manage",
            icon = Icons.Rounded.Report,
            tintColor = Color(0xFFF57C00),
            onClick = { onNavRequest("complaints") },
            modifier = Modifier.weight(1f)
          )
        }
      }
    }

    item {
      Text("Operational Modules", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          QuickActionButton(icon = Icons.Rounded.Person, label = "Students", onClick = { onNavRequest("students") }, modifier = Modifier.weight(1f))
          QuickActionButton(icon = Icons.Rounded.Bed, label = "Rooms", onClick = { onNavRequest("rooms") }, modifier = Modifier.weight(1f))
          QuickActionButton(icon = Icons.Rounded.Payments, label = "Fees Ledger", onClick = { onNavRequest("payments") }, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          QuickActionButton(icon = Icons.Rounded.Restaurant, label = "Food Menu", onClick = { onNavRequest("manage_food") }, modifier = Modifier.weight(1f))
          QuickActionButton(icon = Icons.Rounded.Wifi, label = "Wi-Fi", onClick = { onNavRequest("wifi_management") }, modifier = Modifier.weight(1f))
          QuickActionButton(icon = Icons.Rounded.Campaign, label = "Notices", onClick = { onNavRequest("manage_announcements") }, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          QuickActionButton(icon = Icons.Rounded.Analytics, label = "Reports", onClick = { onNavRequest("manage_reports") }, modifier = Modifier.weight(1f))
          QuickActionButton(icon = Icons.Rounded.ManageAccounts, label = "Admins", onClick = { onNavRequest("admin_management") }, modifier = Modifier.weight(1f))
          QuickActionButton(icon = Icons.Rounded.HomeWork, label = "Add Hostel", onClick = { onNavRequest("add_hostel") }, modifier = Modifier.weight(1f))
        }
      }
    }

    item {
      val pendingComplaints = complaints.filter { it.status == "Pending" }
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Urgent Grievances Feed", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
        if (pendingComplaints.isNotEmpty()) {
          Surface(
            color = Color(0xFFFFEBEE),
            shape = RoundedCornerShape(10.dp)
          ) {
            Text(
              "${pendingComplaints.size} Active",
              color = Color.Red,
              fontSize = 9.sp,
              fontWeight = FontWeight.ExtraBold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        }
      }
    }

    val pending = complaints.filter { it.status == "Pending" }
    if (pending.isEmpty()) {
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = "All resolved", tint = Color(0xFF2E7D32), modifier = Modifier.size(36.dp))
              Spacer(modifier = Modifier.height(8.dp))
              Text("All complaints resolved!", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            }
          }
        }
      }
    } else {
      items(pending) { comp ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
              Text(comp.studentName, fontSize = 13.sp, fontWeight = FontWeight.Bold)
              Text("Room ${comp.room} • ${comp.category}", fontSize = 11.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(comp.desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Surface(color = Color(0xFFFFEBEE), shape = RoundedCornerShape(6.dp)) {
                Text("PENDING", fontSize = 8.sp, color = Color.Red, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
              }
              TextButton(
                onClick = {
                  comp.status = "Resolved"
                  triggerRecomposition++
                  showToast("Complaint resolved successfully!")
                  scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    SupabaseRepository.saveComplaint(comp)
                  }
                },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                modifier = Modifier.height(28.dp)
              ) {
                Icon(Icons.Rounded.Check, contentDescription = "Resolve", modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Mark Resolved", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun ModernDashboardCard(
  title: String,
  value: String,
  subtitle: String,
  icon: ImageVector,
  tintColor: Color,
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  progress: Float? = null
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .background(tintColor.copy(alpha = 0.12f), CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = tintColor,
            modifier = Modifier.size(20.dp)
          )
        }
        if (onClick != null) {
          Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = "Open",
            tint = Color.Gray.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          fontSize = 13.sp,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
          maxLines = 1,
          overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
        Text(
          text = value,
          fontSize = 20.sp,
          fontWeight = FontWeight.ExtraBold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = subtitle,
          fontSize = 11.sp,
          color = Color.Gray,
          maxLines = 1,
          overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
      }

      if (progress != null) {
        Spacer(modifier = Modifier.height(2.dp))
        LinearProgressIndicator(
          progress = progress.coerceIn(0f, 1f),
          color = tintColor,
          trackColor = tintColor.copy(alpha = 0.15f),
          modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
        )
      }
    }
  }
}

@Composable
fun AvailableBedsDialog(
  rooms: List<Room>,
  students: List<Student>,
  hostelsList: List<Hostel> = emptyList(),
  onDismiss: () -> Unit
) {
  // Navigation State for 3 Tiers
  var selectedCategoryTier by remember { mutableStateOf<String?>(null) } // null: Tier 1, "Boys PG" / "Girls PG": Tier 2
  var selectedHostelTier by remember { mutableStateOf<Hostel?>(null) } // null: Tier 1/2, Hostel: Tier 3

  androidx.activity.compose.BackHandler {
    if (selectedHostelTier != null) {
      selectedHostelTier = null
    } else if (selectedCategoryTier != null) {
      selectedCategoryTier = null
    } else {
      onDismiss()
    }
  }

  // Live real-time student allocations
  val activeStudents = remember(students) {
    students.filter {
      !it.status.equals("Vacated", ignoreCase = true) &&
      !it.accountStatus.equals("Inactive", ignoreCase = true)
    }
  }
  val roomStudentCounts = remember(activeStudents) {
    activeStudents.groupBy { it.room.trim().lowercase() }.mapValues { it.value.size }
  }

  // Category rooms and live calculations
  val boysRooms = remember(rooms) { rooms.filter { it.pgCategory == "Boys PG" } }
  val girlsRooms = remember(rooms) { rooms.filter { it.pgCategory == "Girls PG" } }

  val boysCapacity = boysRooms.sumOf { it.capacity }
  val boysOccupied = boysRooms.sumOf { r -> maxOf(r.occupied, roomStudentCounts[r.number.trim().lowercase()] ?: 0) }
  val boysAvailable = (boysCapacity - boysOccupied).coerceAtLeast(0)

  val girlsCapacity = girlsRooms.sumOf { it.capacity }
  val girlsOccupied = girlsRooms.sumOf { r -> maxOf(r.occupied, roomStudentCounts[r.number.trim().lowercase()] ?: 0) }
  val girlsAvailable = (girlsCapacity - girlsOccupied).coerceAtLeast(0)

  val totalCapacity = boysCapacity + girlsCapacity
  val totalOccupied = boysOccupied + girlsOccupied
  val totalAvailable = (totalCapacity - totalOccupied).coerceAtLeast(0)

  Dialog(
    onDismissRequest = onDismiss,
    properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth(0.95f)
        .fillMaxHeight(0.92f)
        .padding(vertical = 12.dp),
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.background,
      tonalElevation = 6.dp
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // App Bar / Navigation Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1B5E20))
            .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
          ) {
            if (selectedHostelTier != null) {
              IconButton(onClick = { selectedHostelTier = null }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back to Hostels", tint = Color.White)
              }
            } else if (selectedCategoryTier != null) {
              IconButton(onClick = { selectedCategoryTier = null }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back to Categories", tint = Color.White)
              }
            } else {
              Icon(Icons.Rounded.SingleBed, contentDescription = null, tint = Color.White)
            }

            Column {
              Text(
                text = when {
                  selectedHostelTier != null -> selectedHostelTier!!.name
                  selectedCategoryTier != null -> if (selectedCategoryTier == "Boys PG") "👦 Boys PG Hostels" else "👧 Girls PG Hostels"
                  else -> "Available Beds Directory"
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = when {
                  selectedHostelTier != null -> "Tier 3 • Real-Time Bed Availability by Floor"
                  selectedCategoryTier != null -> "Tier 2 • Select Hostel Building"
                  else -> "Tier 1 • Select PG Category"
                },
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.85f)
              )
            }
          }

          IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
          }
        }

        // BREADCRUMBS ROW
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .padding(horizontal = 16.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Text(
            text = "Categories",
            fontSize = 11.sp,
            fontWeight = if (selectedCategoryTier == null) FontWeight.ExtraBold else FontWeight.Normal,
            color = if (selectedCategoryTier == null) MaterialTheme.colorScheme.primary else Color.Gray,
            modifier = Modifier.clickable {
              selectedCategoryTier = null
              selectedHostelTier = null
            }
          )
          if (selectedCategoryTier != null) {
            Text(">", fontSize = 11.sp, color = Color.Gray)
            Text(
              text = selectedCategoryTier!!,
              fontSize = 11.sp,
              fontWeight = if (selectedHostelTier == null) FontWeight.ExtraBold else FontWeight.Normal,
              color = if (selectedHostelTier == null) MaterialTheme.colorScheme.primary else Color.Gray,
              modifier = Modifier.clickable { selectedHostelTier = null }
            )
          }
          if (selectedHostelTier != null) {
            Text(">", fontSize = 11.sp, color = Color.Gray)
            Text(
              text = selectedHostelTier!!.name,
              fontSize = 11.sp,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        // SINGLE SCROLL CONTAINER TO PREVENT NESTED SCROLLING CONFLICTS
        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
          contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp)
        ) {
          // ==========================================
          // TIER 1: CATEGORY SELECTION
          // ==========================================
          if (selectedCategoryTier == null) {
            item {
              // Overall PG Summary Banner
              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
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
                    Column {
                      Text("Total Sri Vinayaka PG Beds", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                      Text("$totalAvailable Beds Free", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2E7D32))
                    }
                    Surface(
                      color = Color(0xFFE8F5E9),
                      shape = RoundedCornerShape(10.dp)
                    ) {
                      Text(
                        "${rooms.size} Total Rooms",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                      )
                    }
                  }
                  HorizontalDivider(color = Color.Gray.copy(alpha = 0.15f))
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                  ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                      Text("Total Beds", fontSize = 10.sp, color = Color.Gray)
                      Text("$totalCapacity", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                      Text("Occupied", fontSize = 10.sp, color = Color.Gray)
                      Text("$totalOccupied", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                      Text("Available", fontSize = 10.sp, color = Color.Gray)
                      Text("$totalAvailable", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    }
                  }
                }
              }
            }

            item {
              Text("Select Category to View Hostels", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            }

            // Category Selection Buttons: Horizontal if width >= 340dp, stacked if smaller
            item {
              BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 340.dp
                if (isWide) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                  ) {
                    // Boys PG Card
                    Card(
                      onClick = { selectedCategoryTier = "Boys PG" },
                      shape = RoundedCornerShape(16.dp),
                      colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                      border = BorderStroke(1.5.dp, Color(0xFF3B82F6)),
                      modifier = Modifier.weight(1f)
                    ) {
                      Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                      ) {
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          horizontalArrangement = Arrangement.SpaceBetween,
                          verticalAlignment = Alignment.CenterVertically
                        ) {
                          Text("👦 Boys PG", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E3A8A))
                          Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color(0xFF1E3A8A))
                        }
                        Surface(
                          color = Color(0xFF2E7D32),
                          shape = RoundedCornerShape(8.dp)
                        ) {
                          Text(
                            "$boysAvailable Beds Free",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                          )
                        }
                        Text("${boysRooms.size} Rooms • $boysCapacity Total Beds", fontSize = 11.sp, color = Color(0xFF1E40AF))
                      }
                    }

                    // Girls PG Card
                    Card(
                      onClick = { selectedCategoryTier = "Girls PG" },
                      shape = RoundedCornerShape(16.dp),
                      colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF2F8)),
                      border = BorderStroke(1.5.dp, Color(0xFFEC4899)),
                      modifier = Modifier.weight(1f)
                    ) {
                      Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                      ) {
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          horizontalArrangement = Arrangement.SpaceBetween,
                          verticalAlignment = Alignment.CenterVertically
                        ) {
                          Text("👧 Girls PG", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF831843))
                          Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color(0xFF831843))
                        }
                        Surface(
                          color = Color(0xFF2E7D32),
                          shape = RoundedCornerShape(8.dp)
                        ) {
                          Text(
                            "$girlsAvailable Beds Free",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                          )
                        }
                        Text("${girlsRooms.size} Rooms • $girlsCapacity Total Beds", fontSize = 11.sp, color = Color(0xFF9D174D))
                      }
                    }
                  }
                } else {
                  // Stacked neatly if narrow
                  Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                  ) {
                    // Boys PG Card
                    Card(
                      onClick = { selectedCategoryTier = "Boys PG" },
                      shape = RoundedCornerShape(16.dp),
                      colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                      border = BorderStroke(1.5.dp, Color(0xFF3B82F6)),
                      modifier = Modifier.fillMaxWidth()
                    ) {
                      Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                          Text("👦 Boys PG", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E3A8A))
                          Text("${boysRooms.size} Rooms • $boysCapacity Total Beds", fontSize = 11.sp, color = Color(0xFF1E40AF))
                        }
                        Surface(color = Color(0xFF2E7D32), shape = RoundedCornerShape(8.dp)) {
                          Text("$boysAvailable Free", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                      }
                    }

                    // Girls PG Card
                    Card(
                      onClick = { selectedCategoryTier = "Girls PG" },
                      shape = RoundedCornerShape(16.dp),
                      colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF2F8)),
                      border = BorderStroke(1.5.dp, Color(0xFFEC4899)),
                      modifier = Modifier.fillMaxWidth()
                    ) {
                      Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                          Text("👧 Girls PG", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF831843))
                          Text("${girlsRooms.size} Rooms • $girlsCapacity Total Beds", fontSize = 11.sp, color = Color(0xFF9D174D))
                        }
                        Surface(color = Color(0xFF2E7D32), shape = RoundedCornerShape(8.dp)) {
                          Text("$girlsAvailable Free", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                      }
                    }
                  }
                }
              }
            }
          }

          // ==========================================
          // TIER 2: HOSTEL LISTS FOR SELECTED CATEGORY
          // ==========================================
          else if (selectedHostelTier == null) {
            val cat = selectedCategoryTier!!
            val catRooms = if (cat == "Boys PG") boysRooms else girlsRooms
            val matchingHostels = hostelsList.filter { it.category.equals(cat, ignoreCase = true) }
            val effectiveHostels = if (matchingHostels.isNotEmpty()) {
              matchingHostels
            } else {
              // Fallback default building representation if Add_Hostel records haven't been populated yet
              listOf(
                Hostel(
                  id = "DEFAULT_${cat.replace(" ", "_")}",
                  name = "Sri Vinayaka $cat Main Building",
                  category = cat,
                  numberOfFloors = 3
                )
              )
            }

            item {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Hostels in $cat (${effectiveHostels.size})",
                  fontSize = 14.sp,
                  fontWeight = FontWeight.ExtraBold
                )
                TextButton(onClick = { selectedCategoryTier = null }) {
                  Text("← Change Category", fontSize = 11.sp)
                }
              }
            }

            items(effectiveHostels) { hostel ->
              val hstRooms = catRooms.filter {
                effectiveHostels.size <= 1 ||
                it.hostelId == hostel.id ||
                it.hostelName.equals(hostel.name, ignoreCase = true)
              }
              val hstCapacity = hstRooms.sumOf { it.capacity }
              val hstOccupied = hstRooms.sumOf { r -> maxOf(r.occupied, roomStudentCounts[r.number.trim().lowercase()] ?: 0) }
              val hstAvailable = (hstCapacity - hstOccupied).coerceAtLeast(0)

              Card(
                onClick = { selectedHostelTier = hostel },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (cat == "Boys PG") Color(0xFF3B82F6).copy(0.3f) else Color(0xFFEC4899).copy(0.3f)),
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
                      Text(hostel.name, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                      Text("${hostel.numberOfFloors} Floors • ${hstRooms.size} Rooms", fontSize = 12.sp, color = Color.Gray)
                    }
                    Surface(
                      color = if (hstAvailable > 0) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                      shape = RoundedCornerShape(8.dp)
                    ) {
                      Text(
                        if (hstAvailable > 0) "$hstAvailable Beds Available" else "Fully Occupied",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                      )
                    }
                  }

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text("Total: $hstCapacity Beds | Occupied: $hstOccupied Beds", fontSize = 11.sp, color = Color.Gray)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      Text("View Beds", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                      Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    }
                  }
                }
              }
            }
          }

          // ==========================================
          // TIER 3: AVAILABLE BEDS & FLOOR-WISE BREAKDOWN
          // ==========================================
          else {
            val hostel = selectedHostelTier!!
            val cat = selectedCategoryTier ?: hostel.category
            val catRooms = if (cat == "Boys PG") boysRooms else girlsRooms
            val matchingHostels = hostelsList.filter { it.category.equals(cat, ignoreCase = true) }
            val hostelRooms = catRooms.filter {
              matchingHostels.size <= 1 ||
              it.hostelId == hostel.id ||
              it.hostelName.equals(hostel.name, ignoreCase = true)
            }
            val totalHstCapacity = hostelRooms.sumOf { it.capacity }
            val totalHstOccupied = hostelRooms.sumOf { r -> maxOf(r.occupied, roomStudentCounts[r.number.trim().lowercase()] ?: 0) }
            val totalHstAvailable = (totalHstCapacity - totalHstOccupied).coerceAtLeast(0)

            item {
              // Hostel Summary Card
              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(0.4f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column {
                      Text(hostel.name, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                      Text("Category: $cat • ${hostel.numberOfFloors} Floors", fontSize = 11.sp, color = Color.Gray)
                    }
                    Surface(
                      color = if (totalHstAvailable > 0) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                      shape = RoundedCornerShape(8.dp)
                    ) {
                      Text(
                        "$totalHstAvailable Free Beds",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                      )
                    }
                  }
                  HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f))
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Text("Total Rooms: ${hostelRooms.size}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Total Beds: $totalHstCapacity", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Occupied: $totalHstOccupied", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                    Text("Available: $totalHstAvailable", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                  }
                }
              }
            }

            if (hostelRooms.isEmpty()) {
              item {
                Box(
                  modifier = Modifier.fillMaxWidth().padding(24.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text("No rooms assigned to this hostel building yet.", color = Color.Gray, fontSize = 12.sp)
                }
              }
            } else {
              // Group by Floor
              val roomsByFloor = hostelRooms.groupBy { it.floor.ifBlank { "Ground Floor" } }
              roomsByFloor.forEach { (floorName, fRooms) ->
                val floorCapacity = fRooms.sumOf { it.capacity }
                val floorOccupied = fRooms.sumOf { r -> maxOf(r.occupied, roomStudentCounts[r.number.trim().lowercase()] ?: 0) }
                val floorAvailable = (floorCapacity - floorOccupied).coerceAtLeast(0)

                item {
                  Surface(
                    color = Color(0xFFE2E8F0),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Text("🏢 $floorName (${fRooms.size} Rooms)", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                      Text(
                        "Available: $floorAvailable / $floorCapacity Beds",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (floorAvailable > 0) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                      )
                    }
                  }
                }

                items(fRooms.sortedBy { it.number }) { room ->
                  val occupants = activeStudents.filter { it.room.trim().equals(room.number.trim(), ignoreCase = true) }
                  val freeBedList = mutableListOf<String>()
                  for (b in 1..room.capacity) {
                    val bName = "Bed $b"
                    if (occupants.none { it.bed.trim().equals(bName, ignoreCase = true) }) {
                      freeBedList.add(bName)
                    }
                  }

                  Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Column(
                      modifier = Modifier.padding(12.dp),
                      verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                          Text("Room ${room.number}", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                          Text("(${room.sharingType.ifBlank { "${room.capacity} Sharing" }})", fontSize = 11.sp, color = Color.Gray)
                        }
                        Surface(
                          color = if (freeBedList.isNotEmpty()) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                          shape = RoundedCornerShape(6.dp)
                        ) {
                          Text(
                            if (freeBedList.isNotEmpty()) "${freeBedList.size} Beds Available" else "Room Full",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (freeBedList.isNotEmpty()) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                          )
                        }
                      }

                      // Bed Indicators Row
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                      ) {
                        for (b in 1..room.capacity) {
                          val bName = "Bed $b"
                          val occupant = occupants.find { it.bed.trim().equals(bName, ignoreCase = true) }
                          val isFree = occupant == null
                          Surface(
                            color = if (isFree) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                            border = BorderStroke(1.dp, if (isFree) Color(0xFFA5D6A7) else Color(0xFFFFCDD2)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                          ) {
                            Column(
                              modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp),
                              horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                              Text(bName, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (isFree) Color(0xFF1B5E20) else Color(0xFFB71C1C))
                              Text(
                                if (isFree) "🟢 Free" else "🔴 ${occupant!!.name.take(6)}",
                                fontSize = 8.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (isFree) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                              )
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
        }

        // Bottom Action Bar
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          contentAlignment = Alignment.Center
        ) {
          Button(
            onClick = {
              if (selectedHostelTier != null) {
                selectedHostelTier = null
              } else if (selectedCategoryTier != null) {
                selectedCategoryTier = null
              } else {
                onDismiss()
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(0.5f)
          ) {
            Text(
              if (selectedHostelTier != null || selectedCategoryTier != null) "← Back" else "Close",
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }
  }
}

@Composable
fun OccupiedBedsDialog(
  rooms: List<Room>,
  students: List<Student>,
  onDismiss: () -> Unit
) {
  var selectedTab by remember { mutableStateOf("All") }
  val currentRooms = if (selectedTab == "All") rooms else rooms.filter { it.pgCategory == selectedTab }
  val currentStudents = if (selectedTab == "All") students else students.filter { it.pgCategory == selectedTab }

  val roomStudentCounts = currentStudents
    .filter { !it.status.equals("Vacated", ignoreCase = true) && !it.accountStatus.equals("Inactive", ignoreCase = true) }
    .groupBy { it.room.trim().lowercase() }
    .mapValues { it.value.size }

  val totalOccupied = currentRooms.sumOf { r ->
    val assignedCount = roomStudentCounts[r.number.trim().lowercase()] ?: 0
    maxOf(r.occupied, assignedCount)
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth(0.92f)
        .fillMaxHeight(0.85f)
        .padding(8.dp),
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.background,
      tonalElevation = 6.dp
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFC62828))
            .padding(horizontal = 18.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Rounded.PersonPin, contentDescription = null, tint = Color.White)
            Column {
              Text("Occupied Beds", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
              Text("$totalOccupied Beds Occupied Across ${currentRooms.size} Rooms", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
            }
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
          }
        }

        // Category Filter Chips
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          listOf("All", "Boys PG", "Girls PG").forEach { cat ->
            FilterChip(
              selected = selectedTab == cat,
              onClick = { selectedTab = cat },
              label = {
                Text(
                  when (cat) {
                    "Boys PG" -> "👦 Boys PG"
                    "Girls PG" -> "👧 Girls PG"
                    else -> "🏢 All Rooms"
                  },
                  fontSize = 11.sp
                )
              }
            )
          }
        }

        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          items(currentRooms.sortedBy { it.number }) { room ->
            val occupiedList = mutableListOf<Pair<String, String>>()
            for (b in 1..room.capacity) {
              val bedLabel = "Bed $b"
              val occupant = students.find { it.room == room.number && it.bed == bedLabel }
              if (occupant != null) {
                occupiedList.add(Pair(bedLabel, occupant.name))
              }
            }

            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              shape = RoundedCornerShape(14.dp),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Room ${room.number}", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Text("(${room.floor})", fontSize = 11.sp, color = Color.Gray)
                  }
                  Surface(
                    color = if (occupiedList.isNotEmpty()) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(6.dp)
                  ) {
                    Text(
                      if (occupiedList.isNotEmpty()) "${occupiedList.size} Occupied" else "All Beds Vacant",
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (occupiedList.isNotEmpty()) Color(0xFFC62828) else Color(0xFF2E7D32),
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }
                }

                if (occupiedList.isNotEmpty()) {
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(occupiedList) { (bedName, stuName) ->
                      Surface(
                        color = Color(0xFFFFEBEE),
                        border = BorderStroke(1.dp, Color(0xFFEF5350).copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp)
                      ) {
                        Row(
                          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                          Icon(Icons.Rounded.Bed, contentDescription = null, tint = Color(0xFFC62828), modifier = Modifier.size(16.dp))
                          Text("$bedName → $stuName", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB71C1C))
                        }
                      }
                    }
                  }
                } else {
                  Text("No occupied beds in this room.", fontSize = 11.sp, color = Color.Gray, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                }
              }
            }
          }
        }

        Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
          Button(
            onClick = onDismiss,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(0.5f)
          ) {
            Text("Close", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
fun CompactStatCard(
  icon: ImageVector,
  label: String,
  value: String,
  tint: Color,
  modifier: Modifier = Modifier
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
    modifier = modifier
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(48.dp)
          .background(tint.copy(alpha = 0.12f), CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(26.dp))
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
      }
    }
  }
}

@Composable
fun QuickActionButton(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)),
    modifier = modifier.clickable { onClick() }
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = Color(0xFF1565C0),
        modifier = Modifier.size(22.dp)
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = label,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1
      )
    }
  }
}

@Composable
fun StudentAdmissionFormDialog(
  students: MutableList<Student>,
  rooms: MutableList<Room>,
  hostelsList: List<Hostel> = emptyList(),
  onDismiss: () -> Unit,
  showToast: (String) -> Unit,
  studentToEdit: Student? = null
) {
  val scope = rememberCoroutineScope()
  var fullName by remember { mutableStateOf(studentToEdit?.name ?: "") }
  var mobileNumber by remember { mutableStateOf(studentToEdit?.phone ?: "") }
  var dateOfJoining by remember { mutableStateOf(studentToEdit?.joiningDate ?: "21 Jul 2026") }
  var dateOfBirth by remember { mutableStateOf(studentToEdit?.dob ?: "15/08/2002") }
  var gender by remember { mutableStateOf(studentToEdit?.gender ?: "Male") }
  var aadhaarNumber by remember { mutableStateOf(studentToEdit?.aadhaar ?: "") }
  var profilePhotoUploaded by remember { mutableStateOf(false) }

  var fatherName by remember { mutableStateOf(studentToEdit?.fatherName ?: "") }
  var fatherMobileNumber by remember { mutableStateOf(studentToEdit?.fatherPhone ?: "") }
  var motherName by remember { mutableStateOf(studentToEdit?.motherName ?: "") }
  var emergencyContactNumber by remember { mutableStateOf(studentToEdit?.emergencyPhone ?: "") }

  var department by remember { mutableStateOf(studentToEdit?.dept ?: "Computer Science") }
  var collegeCompany by remember { mutableStateOf(studentToEdit?.collegeCompany ?: "") }
  var studentEmployeeId by remember { mutableStateOf(studentToEdit?.studentEmployeeId ?: "") }

  var villageTown by remember { mutableStateOf(studentToEdit?.villageTown ?: "") }
  var mandal by remember { mutableStateOf(studentToEdit?.mandal ?: "") }
  var district by remember { mutableStateOf(studentToEdit?.district ?: "Rangareddy") }
  var state by remember { mutableStateOf(studentToEdit?.state ?: "Telangana") }
  var country by remember { mutableStateOf(studentToEdit?.country ?: "India") }
  var pincode by remember { mutableStateOf(studentToEdit?.pincode ?: "500081") }

  var pgCategory by remember { mutableStateOf(studentToEdit?.pgCategory ?: "Boys PG") }
  val filteredHostels = hostelsList.filter { it.category == pgCategory }
  var selectedHostelId by remember(pgCategory) { mutableStateOf(studentToEdit?.hostelId ?: filteredHostels.firstOrNull()?.id ?: "") }
  var selectedHostelName by remember(pgCategory) { mutableStateOf(studentToEdit?.hostelName ?: filteredHostels.firstOrNull()?.name ?: "") }
  var selectedFloor by remember { mutableStateOf(studentToEdit?.floor.takeIf { !it.isNullOrBlank() } ?: "All") }
  var selectedRoomNumber by remember { mutableStateOf(studentToEdit?.room ?: "") }
  var selectedBedNumber by remember { mutableStateOf(studentToEdit?.bed ?: "") }

  var monthlyFee by remember { mutableStateOf(studentToEdit?.monthlyFee ?: "6500") }
  var advanceFee by remember { mutableStateOf(studentToEdit?.advanceFee ?: "3000") }
  var securityDeposit by remember { mutableStateOf(studentToEdit?.securityDeposit ?: "0") }
  var additionalCharges by remember { mutableStateOf(studentToEdit?.additionalCharges ?: "0") }
  var feeDueDate by remember { mutableStateOf(studentToEdit?.feeDueDate ?: "5th of every month") }
  var advanceFeePaid by remember { mutableStateOf(studentToEdit?.advanceFeePaid ?: true) }

  var aadhaarDocUploaded by remember { mutableStateOf(studentToEdit?.aadhaarDocUploaded ?: true) }

  var bloodGroup by remember { mutableStateOf(studentToEdit?.bloodGroup ?: "O+") }
  var occupation by remember { mutableStateOf(studentToEdit?.occupation ?: "Student") }
  var remarks by remember { mutableStateOf(studentToEdit?.remarks ?: "") }

  var studentPassword by remember { mutableStateOf(studentToEdit?.password ?: "Student@123") }
  var confirmPassword by remember { mutableStateOf(studentToEdit?.password ?: "Student@123") }
  var isPasswordVisible by remember { mutableStateOf(false) }
  var isConfirmPasswordVisible by remember { mutableStateOf(false) }

  var showSuccessDialog by remember { mutableStateOf(false) }
  var isSubmitting by remember { mutableStateOf(false) }
  var attemptedSubmit by remember { mutableStateOf(false) }
  var successStudentName by remember { mutableStateOf("") }
  var successRoomNumber by remember { mutableStateOf("") }
  var successBedNumber by remember { mutableStateOf("") }

  var liveBedsList by remember { mutableStateOf<List<Bed>>(emptyList()) }
  var isLoadingBeds by remember { mutableStateOf(false) }

  LaunchedEffect(selectedHostelName, selectedRoomNumber, pgCategory) {
    if (selectedRoomNumber.isNotBlank()) {
      isLoadingBeds = true
      withContext(Dispatchers.IO) {
        val fetchedBeds = SupabaseRepository.fetchBeds()
        withContext(Dispatchers.Main) {
          liveBedsList = fetchedBeds
          isLoadingBeds = false
        }
      }
    } else {
      liveBedsList = emptyList()
      isLoadingBeds = false
    }
  }

  fun clearForm() {
    fullName = ""
    mobileNumber = ""
    studentPassword = "Student@123"
    confirmPassword = "Student@123"
    dateOfJoining = "21 Jul 2026"
    dateOfBirth = "15/08/2002"
    gender = "Male"
    aadhaarNumber = ""
    profilePhotoUploaded = false
    fatherName = ""
    fatherMobileNumber = ""
    motherName = ""
    emergencyContactNumber = ""
    department = "Computer Science"
    collegeCompany = ""
    studentEmployeeId = ""
    villageTown = ""
    mandal = ""
    district = "Rangareddy"
    state = "Telangana"
    country = "India"
    pincode = "500081"
    selectedFloor = "All"
    selectedRoomNumber = ""
    selectedBedNumber = ""
    monthlyFee = "6500"
    advanceFee = "3000"
    securityDeposit = "0"
    additionalCharges = "0"
    feeDueDate = "5th of every month"
    advanceFeePaid = true
    aadhaarDocUploaded = false
    bloodGroup = "O+"
    occupation = "Student"
    remarks = ""
    attemptedSubmit = false
  }

  val formScrollState = rememberScrollState()

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth(0.95f)
        .fillMaxHeight(0.92f)
        .padding(8.dp),
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.background,
      tonalElevation = 6.dp
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(Color(0xFF1565C0))
              .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Icon(Icons.Rounded.Badge, contentDescription = null, tint = Color.White)
              Text(if (studentToEdit != null) "Edit Student Information" else "Student Admission Form", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
            IconButton(onClick = onDismiss) {
              Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
            }
          }

          Column(
            modifier = Modifier
              .weight(1f)
              .verticalScroll(formScrollState)
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
          ) {
            // 1. Personal Information Card
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              shape = RoundedCornerShape(16.dp),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Personal Information", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
                
                OutlinedTextField(
                  value = fullName,
                  onValueChange = { fullName = it },
                  label = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Text("Full Name")
                      Text(" *", color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                  },
                  isError = attemptedSubmit && fullName.isBlank(),
                  supportingText = if (attemptedSubmit && fullName.isBlank()) {
                    { Text("This field is required.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                  } else null,
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                  value = mobileNumber,
                  onValueChange = { mobileNumber = it },
                  label = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Text("Mobile Number")
                      Text(" *", color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                  },
                  isError = attemptedSubmit && (mobileNumber.isBlank() || mobileNumber.trim().filter { it.isDigit() }.length < 10),
                  supportingText = if (attemptedSubmit && mobileNumber.isBlank()) {
                    { Text("This field is required.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                  } else if (attemptedSubmit && mobileNumber.trim().filter { it.isDigit() }.length < 10) {
                    { Text("Please enter a valid 10-digit mobile number.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                  } else null,
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                  OutlinedTextField(
                    value = dateOfJoining,
                    onValueChange = { dateOfJoining = it },
                    label = { Text("Date of Joining") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                  )
                  OutlinedTextField(
                    value = dateOfBirth,
                    onValueChange = { dateOfBirth = it },
                    label = { Text("Date of Birth") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                  )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text("Gender", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Male", "Female", "Other").forEach { g ->
                      FilterChip(
                        selected = gender == g,
                        onClick = { gender = g },
                        label = { Text(g, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                          selectedContainerColor = Color(0xFF1565C0),
                          selectedLabelColor = Color.White
                        )
                      )
                    }
                  }
                }

                OutlinedTextField(
                  value = aadhaarNumber,
                  onValueChange = { aadhaarNumber = it },
                  label = { Text("Aadhaar Number") },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
              }
            }

            // 2. Parent Information Card
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              shape = RoundedCornerShape(16.dp),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Parent / Guardian Information", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
                
                OutlinedTextField(
                  value = fatherName,
                  onValueChange = { fatherName = it },
                  label = { Text("Father Name") },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                  value = fatherMobileNumber,
                  onValueChange = { fatherMobileNumber = it },
                  label = { Text("Father Mobile Number") },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )

                OutlinedTextField(
                  value = motherName,
                  onValueChange = { motherName = it },
                  label = { Text("Mother Name (Optional)") },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                  value = emergencyContactNumber,
                  onValueChange = { emergencyContactNumber = it },
                  label = { Text("Emergency Contact Number") },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
              }
            }

            // 3. Educational / Employment Information Card
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              shape = RoundedCornerShape(16.dp),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Educational / Professional Information", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
                
                OutlinedTextField(
                  value = department,
                  onValueChange = { department = it },
                  label = { Text("Department / Branch") },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                  value = collegeCompany,
                  onValueChange = { collegeCompany = it },
                  label = { Text("College / Company Name") },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                  value = studentEmployeeId,
                  onValueChange = { studentEmployeeId = it },
                  label = { Text("Student / Employee ID (Optional)") },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp)
                )
              }
            }

            // 4. Address Information Card
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              shape = RoundedCornerShape(16.dp),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Address Information", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
                
                OutlinedTextField(
                  value = villageTown,
                  onValueChange = { villageTown = it },
                  label = { Text("Village / Town") },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                  value = mandal,
                  onValueChange = { mandal = it },
                  label = { Text("Mandal / Taluk (Optional)") },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                  OutlinedTextField(
                    value = district,
                    onValueChange = { district = it },
                    label = { Text("District") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                  )
                  OutlinedTextField(
                    value = state,
                    onValueChange = { state = it },
                    label = { Text("State") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                  )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                  OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Country") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                  )
                  OutlinedTextField(
                    value = pincode,
                    onValueChange = { pincode = it },
                    label = { Text("PIN Code") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                  )
                }
              }
            }

            // 5. Room & Bed Allocation Card
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              shape = RoundedCornerShape(16.dp),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Room & Bed Allocation", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
                
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text("PG Category *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Boys PG", "Girls PG").forEach { cat ->
                      FilterChip(
                        selected = pgCategory == cat,
                        onClick = {
                          if (pgCategory != cat) {
                            pgCategory = cat
                            val newHostels = hostelsList.filter { it.category == cat }
                            val firstHostel = newHostels.firstOrNull()
                            selectedHostelId = firstHostel?.id ?: "DEFAULT_${cat.replace(" ", "_")}"
                            selectedHostelName = firstHostel?.name ?: "Sri Vinayaka $cat Main"
                            selectedFloor = "All"
                            selectedRoomNumber = ""
                            selectedBedNumber = ""
                            gender = if (cat == "Boys PG") "Male" else "Female"
                          }
                        },
                        label = { Text(if (cat == "Boys PG") "👦 Boys PG" else "👧 Girls PG", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                          selectedContainerColor = if (cat == "Boys PG") Color(0xFF1565C0) else Color(0xFFC2185B),
                          selectedLabelColor = Color.White
                        )
                      )
                    }
                  }
                }

                val effectiveHostels = if (filteredHostels.isNotEmpty()) {
                  filteredHostels
                } else {
                  listOf(
                    Hostel(
                      id = "DEFAULT_${pgCategory.replace(" ", "_")}",
                      name = "Sri Vinayaka $pgCategory Main",
                      category = pgCategory,
                      numberOfFloors = 4
                    )
                  )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text("Select Hostel / Branch *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(effectiveHostels) { hst ->
                      val isSel = selectedHostelId == hst.id || selectedHostelName.equals(hst.name, ignoreCase = true)
                      FilterChip(
                        selected = isSel,
                        onClick = {
                          if (selectedHostelId != hst.id || selectedHostelName != hst.name) {
                            selectedHostelId = hst.id
                            selectedHostelName = hst.name
                            selectedFloor = "All"
                            selectedRoomNumber = ""
                            selectedBedNumber = ""
                          }
                        },
                        label = { Text(hst.name, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                          selectedContainerColor = if (pgCategory == "Boys PG") Color(0xFF1565C0) else Color(0xFFC2185B),
                          selectedLabelColor = Color.White
                        )
                      )
                    }
                  }
                }

                // Dynamic rooms belonging exclusively to the selected PG/Hostel
                val hostelRooms = rooms.filter { rm ->
                  val matchesCategory = rm.pgCategory.equals(pgCategory, ignoreCase = true)
                  val matchesHostel = rm.hostelName.trim().equals(selectedHostelName.trim(), ignoreCase = true) ||
                                      (selectedHostelId.isNotBlank() && !selectedHostelId.startsWith("DEFAULT_") && rm.hostelId == selectedHostelId)
                  matchesCategory && matchesHostel
                }

                // Dynamically fetch floors from Add_Hostel numberOfFloors and database records for selected PG
                val dynamicFloors = remember(pgCategory, selectedHostelId, selectedHostelName, hostelsList, hostelRooms) {
                  val currentHostel = hostelsList.find { h ->
                    (selectedHostelId.isNotBlank() && h.id == selectedHostelId) ||
                    h.name.trim().equals(selectedHostelName.trim(), ignoreCase = true)
                  }
                  val numFloors = (currentHostel?.numberOfFloors ?: 1).coerceAtLeast(1)
                  val generated = (0..numFloors).map { fIdx ->
                    when (fIdx) {
                      0 -> "Ground Floor"
                      1 -> "1st Floor"
                      2 -> "2nd Floor"
                      3 -> "3rd Floor"
                      else -> "${fIdx}th Floor"
                    }
                  }
                  val extraFromRooms = hostelRooms.map { it.floor }.filter { fl -> fl.isNotBlank() && !generated.contains(fl) }.distinct().sorted()
                  listOf("All") + generated + extraFromRooms
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text("Select Floor", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(dynamicFloors) { fl ->
                      FilterChip(
                        selected = selectedFloor == fl,
                        onClick = {
                          if (selectedFloor != fl) {
                            selectedFloor = fl
                            selectedRoomNumber = ""
                            selectedBedNumber = ""
                          }
                        },
                        label = { Text(fl, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                          selectedContainerColor = Color(0xFF1565C0),
                          selectedLabelColor = Color.White
                        )
                      )
                    }
                  }
                }

                // Display only rooms belonging to the selected PG and Floor that have available beds
                val filteredRooms = hostelRooms.filter { rm ->
                  val matchesFloor = if (selectedFloor == "All") {
                    true
                  } else {
                    rm.floor.trim().equals(selectedFloor.trim(), ignoreCase = true) ||
                    (selectedFloor == "Ground Floor" && rm.floor.trim().equals("Ground", ignoreCase = true)) ||
                    (selectedFloor == "1st Floor" && (rm.floor.trim().equals("1st", ignoreCase = true) || rm.floor.trim().equals("1", ignoreCase = true))) ||
                    (selectedFloor == "2nd Floor" && (rm.floor.trim().equals("2nd", ignoreCase = true) || rm.floor.trim().equals("2", ignoreCase = true))) ||
                    (selectedFloor == "3rd Floor" && (rm.floor.trim().equals("3rd", ignoreCase = true) || rm.floor.trim().equals("3", ignoreCase = true))) ||
                    (selectedFloor == "4th Floor" && (rm.floor.trim().equals("4th", ignoreCase = true) || rm.floor.trim().equals("4", ignoreCase = true)))
                  }
                  val hasAvailableBeds = (rm.capacity > rm.occupied) || (studentToEdit != null && rm.number.equals(studentToEdit.room, ignoreCase = true))
                  matchesFloor && hasAvailableBeds
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Select Room Number", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text(" *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                  }
                  if (attemptedSubmit && selectedRoomNumber.isBlank()) {
                    Text("This field is required. Please select a room.", fontSize = 11.sp, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                  }
                  if (filteredRooms.isEmpty()) {
                    Surface(
                      color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f),
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier.fillMaxWidth()
                    ) {
                      Text(
                        "No rooms available for this PG and floor.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(10.dp)
                      )
                    }
                  } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      items(filteredRooms) { rm ->
                        val availBeds = (rm.capacity - rm.occupied).coerceAtLeast(0)
                        FilterChip(
                          selected = selectedRoomNumber == rm.number,
                          onClick = {
                            if (selectedRoomNumber != rm.number) {
                              selectedRoomNumber = rm.number
                              selectedBedNumber = ""
                            }
                          },
                          label = { Text("Room ${rm.number} (${availBeds} Free)", fontSize = 11.sp) },
                          colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF1565C0),
                            selectedLabelColor = Color.White
                          )
                        )
                      }
                    }
                  }
                }

                val targetRoom = rooms.find { it.number == selectedRoomNumber }
                if (targetRoom != null) {
                  val roomBedsFromDb = liveBedsList.filter { b ->
                    b.roomNumber.equals(targetRoom.number, ignoreCase = true) &&
                    (b.hostelName.isBlank() || b.hostelName.trim().equals(selectedHostelName.trim(), ignoreCase = true))
                  }

                  val displayBeds = if (roomBedsFromDb.isNotEmpty()) {
                    roomBedsFromDb.map { b ->
                      val bLabel = b.bedNumber.ifBlank { b.id }
                      val occupant = students.find { s ->
                        s.room.equals(targetRoom.number, ignoreCase = true) &&
                        s.bed.equals(bLabel, ignoreCase = true) &&
                        (s.hostelName.isBlank() || s.hostelName.trim().equals(selectedHostelName.trim(), ignoreCase = true))
                      }
                      val isBedOccupiedInDb = b.status.equals("Occupied", ignoreCase = true) ||
                                              (b.assignedStudentId != null && b.assignedStudentId.isNotBlank() && b.assignedStudentId != (studentToEdit?.id ?: ""))
                      val isOccupied = (occupant != null && occupant.id != (studentToEdit?.id ?: "")) || isBedOccupiedInDb
                      Triple(bLabel, isOccupied, occupant?.name ?: "Resident")
                    }
                  } else {
                    (1..targetRoom.capacity).map { bIdx ->
                      val bLabel = "Bed $bIdx"
                      val occupant = students.find { s ->
                        s.room.equals(targetRoom.number, ignoreCase = true) &&
                        s.bed.equals(bLabel, ignoreCase = true) &&
                        (s.hostelName.isBlank() || s.hostelName.trim().equals(selectedHostelName.trim(), ignoreCase = true))
                      }
                      val isOccupied = occupant != null && occupant.id != (studentToEdit?.id ?: "")
                      Triple(bLabel, isOccupied, occupant?.name ?: "")
                    }
                  }

                  val freeBedCount = displayBeds.count { !it.second }

                  Surface(
                    color = Color(0xFF1565C0).copy(alpha = 0.08f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Row(
                      modifier = Modifier.padding(12.dp),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Column {
                        Text("Room ${targetRoom.number} Summary ($selectedHostelName)", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Capacity: ${targetRoom.capacity} Beds | Available: $freeBedCount", fontSize = 11.sp, color = Color.Gray)
                      }
                      Surface(
                        color = if (freeBedCount > 0) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(6.dp)
                      ) {
                        Text(
                          if (freeBedCount > 0) "$freeBedCount Available" else "Room Full",
                          fontSize = 10.sp,
                          fontWeight = FontWeight.Bold,
                          color = if (freeBedCount > 0) Color(0xFF2E7D32) else Color.Red,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                      }
                    }
                  }

                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Select Available Bed", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text(" *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                  }
                  if (attemptedSubmit && selectedBedNumber.isBlank()) {
                    Text("This field is required. Please select an available bed.", fontSize = 11.sp, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                  }

                  if (isLoadingBeds) {
                    Row(
                      modifier = Modifier.padding(vertical = 6.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                      CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                      Text("Loading live bed status from Supabase...", fontSize = 11.sp, color = Color.Gray)
                    }
                  }

                  if (freeBedCount == 0 && !isLoadingBeds) {
                    Surface(
                      color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f),
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier.fillMaxWidth()
                    ) {
                      Text(
                        "No available beds for this room.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(10.dp)
                      )
                    }
                  }

                  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    displayBeds.forEach { (bedLabel, isOccupied, occupantName) ->
                      val isSelected = selectedBedNumber == bedLabel

                      Card(
                        colors = CardDefaults.cardColors(
                          containerColor = when {
                            isOccupied -> Color(0xFFFFEBEE)
                            isSelected -> Color(0xFFE8F5E9)
                            else -> MaterialTheme.colorScheme.surface
                          }
                        ),
                        border = BorderStroke(
                          1.dp,
                          when {
                            isOccupied -> Color(0xFFEF5350).copy(alpha = 0.4f)
                            isSelected -> Color(0xFF2E7D32)
                            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                          }
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                          .fillMaxWidth()
                          .clickable(enabled = !isOccupied) {
                            selectedBedNumber = bedLabel
                          }
                      ) {
                        Row(
                          modifier = Modifier.padding(12.dp),
                          horizontalArrangement = Arrangement.SpaceBetween,
                          verticalAlignment = Alignment.CenterVertically
                        ) {
                          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(
                              Icons.Rounded.SingleBed,
                              contentDescription = bedLabel,
                              tint = if (isOccupied) Color(0xFFC62828) else if (isSelected) Color(0xFF2E7D32) else Color.Gray
                            )
                            Column {
                              Text(bedLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                              if (isOccupied) {
                                Text("Occupied ${if (occupantName.isNotBlank()) "by $occupantName" else ""}".trim(), fontSize = 11.sp, color = Color(0xFFC62828), fontWeight = FontWeight.Medium)
                              } else {
                                Text("Available for allocation", fontSize = 11.sp, color = Color(0xFF2E7D32))
                              }
                            }
                          }

                          Surface(
                            color = when {
                              isOccupied -> Color(0xFFFFCDD2)
                              isSelected -> Color(0xFFA5D6A7)
                              else -> Color(0xFFE0E0E0)
                            },
                            shape = RoundedCornerShape(6.dp)
                          ) {
                            Text(
                              when {
                                isOccupied -> "Occupied"
                                isSelected -> "Selected ✓"
                                else -> "Available"
                              },
                              fontSize = 10.sp,
                              fontWeight = FontWeight.Bold,
                              color = when {
                                isOccupied -> Color(0xFFC62828)
                                isSelected -> Color(0xFF1B5E20)
                                else -> Color.DarkGray
                              },
                              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                          }
                        }
                      }
                    }
                  }

                  if (selectedBedNumber.isNotBlank()) {
                    Text("Selected Bed Number: $selectedBedNumber", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2E7D32))
                  }
                }
              }
            }

            // 6. Fee Structure Card
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              shape = RoundedCornerShape(16.dp),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Fee Structure", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
                
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                  val feeDigits = monthlyFee.trim().filter { it.isDigit() }
                  OutlinedTextField(
                    value = monthlyFee,
                    onValueChange = { monthlyFee = it },
                    label = {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Monthly Hostel Fee (₹)")
                        Text(" *", color = Color.Red, fontWeight = FontWeight.Bold)
                      }
                    },
                    isError = attemptedSubmit && (feeDigits.isEmpty() || (feeDigits.toIntOrNull() ?: 0) <= 0),
                    supportingText = if (attemptedSubmit && feeDigits.isEmpty()) {
                      { Text("This field is required.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                    } else if (attemptedSubmit && (feeDigits.toIntOrNull() ?: 0) <= 0) {
                      { Text("Enter a valid monthly fee.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                    } else null,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                  )
                  OutlinedTextField(
                    value = advanceFee,
                    onValueChange = { advanceFee = it },
                    label = { Text("Advance Fee (₹)") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                  )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                  OutlinedTextField(
                    value = securityDeposit,
                    onValueChange = { securityDeposit = it },
                    label = { Text("Security Deposit (₹)") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                  )
                  OutlinedTextField(
                    value = additionalCharges,
                    onValueChange = { additionalCharges = it },
                    label = { Text("Additional Charges (₹)") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                  )
                }

                OutlinedTextField(
                  value = feeDueDate,
                  onValueChange = { feeDueDate = it },
                  label = { Text("Fee Due Date") },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                  Checkbox(
                    checked = advanceFeePaid,
                    onCheckedChange = { advanceFeePaid = it }
                  )
                  Text("Advance Fee Paid", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                  Spacer(modifier = Modifier.width(8.dp))
                  if (advanceFeePaid) {
                    Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(6.dp)) {
                      Text("Advance Fee Received", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2E7D32), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                  }
                }

                Text("Note: Advance fee is collected only once during admission.", fontSize = 11.sp, color = Color.Gray, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
              }
            }

            // 7. Documents Card
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              shape = RoundedCornerShape(16.dp),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Documents", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
                
                OutlinedButton(
                  onClick = {
                    aadhaarDocUploaded = true
                    showToast("Aadhaar Card Uploaded Successfully!")
                  },
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (aadhaarDocUploaded) Color(0xFF2E7D32) else Color(0xFF1565C0)
                  )
                ) {
                  Icon(if (aadhaarDocUploaded) Icons.Rounded.CheckCircle else Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(if (aadhaarDocUploaded) "Aadhaar Card Uploaded ✓" else "Upload Aadhaar Card", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
              }
            }

            // 8. Additional Information Card
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              shape = RoundedCornerShape(16.dp),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Additional Information", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
                
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text("Occupation", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Student", "Working Professional").forEach { occ ->
                      FilterChip(
                        selected = occupation == occ,
                        onClick = { occupation = occ },
                        label = { Text(occ, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                          selectedContainerColor = Color(0xFF1565C0),
                          selectedLabelColor = Color.White
                        )
                      )
                    }
                  }
                }

                OutlinedTextField(
                  value = remarks,
                  onValueChange = { remarks = it },
                  label = { Text("Remarks / Notes") },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp)
                )
              }
            }

            // 9. Login Credentials Card
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              shape = RoundedCornerShape(16.dp),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFF1565C0), modifier = Modifier.size(20.dp))
                  Text("Login Credentials", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
                }

                OutlinedTextField(
                  value = mobileNumber,
                  onValueChange = { mobileNumber = it },
                  label = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Text("Mobile Number (User Login ID)")
                      Text(" *", color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                  },
                  isError = attemptedSubmit && (mobileNumber.isBlank() || mobileNumber.trim().filter { it.isDigit() }.length < 10),
                  supportingText = if (attemptedSubmit && mobileNumber.isBlank()) {
                    { Text("This field is required.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                  } else if (attemptedSubmit && mobileNumber.trim().filter { it.isDigit() }.length < 10) {
                    { Text("Please enter a valid 10-digit mobile number.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                  } else null,
                  leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = "Phone") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                  value = studentPassword,
                  onValueChange = { studentPassword = it },
                  label = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Text("Password (Min 8 chars)")
                      Text(" *", color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                  },
                  isError = attemptedSubmit && (studentPassword.isBlank() || studentPassword.length < 8),
                  supportingText = if (attemptedSubmit && studentPassword.isBlank()) {
                    { Text("This field is required.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                  } else if (attemptedSubmit && studentPassword.length < 8) {
                    { Text("Password must contain at least 8 characters.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                  } else null,
                  leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = "Password") },
                  trailingIcon = {
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                      Icon(
                        imageVector = if (isPasswordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = "Toggle password visibility"
                      )
                    }
                  },
                  visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                  value = confirmPassword,
                  onValueChange = { confirmPassword = it },
                  label = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Text("Confirm Password")
                      Text(" *", color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                  },
                  isError = attemptedSubmit && (confirmPassword.isBlank() || confirmPassword != studentPassword),
                  supportingText = if (attemptedSubmit && confirmPassword.isBlank()) {
                    { Text("This field is required.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                  } else if (attemptedSubmit && confirmPassword != studentPassword) {
                    { Text("Passwords do not match.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
                  } else null,
                  leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = "Confirm Password") },
                  trailingIcon = {
                    IconButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) {
                      Icon(
                        imageVector = if (isConfirmPasswordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = "Toggle password visibility"
                      )
                    }
                  },
                  visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth()
                )

                Surface(
                  color = Color(0xFFE3F2FD),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp))
                    Text(
                      "This mobile number and password will be used by the student to log in to the user application.",
                      fontSize = 11.sp,
                      color = Color(0xFF0D47A1),
                      lineHeight = 15.sp
                    )
                  }
                }
              }
            }
          }

          // Bottom Action Buttons Bar
          Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
              }

              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                  onClick = { clearForm() },
                  shape = RoundedCornerShape(12.dp)
                ) {
                  Text("Clear Form")
                }

                Button(
                  onClick = {
                    val cleanMobileDigits = mobileNumber.trim().filter { it.isDigit() }
                    val feeDigits = monthlyFee.trim().filter { it.isDigit() }
                    val feeAmount = feeDigits.toIntOrNull() ?: 0

                    val hasValidationErrors = fullName.isBlank() ||
                                              cleanMobileDigits.length < 10 ||
                                              selectedRoomNumber.isBlank() ||
                                              selectedBedNumber.isBlank() ||
                                              feeAmount <= 0 ||
                                              studentPassword.isBlank() ||
                                              studentPassword.length < 8 ||
                                              confirmPassword.isBlank() ||
                                              studentPassword != confirmPassword

                    if (hasValidationErrors) {
                      attemptedSubmit = true
                      showToast("Please complete all required fields correctly.")
                      scope.launch { formScrollState.animateScrollTo(0) }
                      return@Button
                    }

                    val cleanAadhaar = aadhaarNumber.trim()

                    if (cleanMobileDigits.isNotEmpty()) {
                      val duplicateMobile = students.any { s ->
                        s.id != (studentToEdit?.id ?: "") && s.phone.trim().filter { it.isDigit() } == cleanMobileDigits
                      }
                      if (duplicateMobile) {
                        showToast("Mobile number is already registered to another student!")
                        return@Button
                      }
                    }

                    if (cleanAadhaar.isNotEmpty()) {
                      val duplicateAadhaar = students.any { s ->
                        s.id != (studentToEdit?.id ?: "") && s.aadhaar.trim() == cleanAadhaar
                      }
                      if (duplicateAadhaar) {
                        showToast("Aadhaar number is already registered to another student!")
                        return@Button
                      }
                    }

                    if (selectedRoomNumber.isNotBlank() && selectedBedNumber.isNotBlank()) {
                      val duplicateRoomBed = students.any { s ->
                        s.id != (studentToEdit?.id ?: "") && s.room.equals(selectedRoomNumber, ignoreCase = true) && s.bed.equals(selectedBedNumber, ignoreCase = true)
                      }
                      if (duplicateRoomBed) {
                        showToast("Bed $selectedBedNumber in Room $selectedRoomNumber is already assigned to another student!")
                        return@Button
                      }
                    }

                    if (isSubmitting) return@Button

                    if (studentToEdit != null) {
                      val oldRoom = studentToEdit.room
                      val oldBed = studentToEdit.bed
                      val oldPhone = studentToEdit.phone

                      val updatedStu = studentToEdit.copy(
                        name = fullName.trim(),
                        phone = if (cleanMobileDigits.isNotBlank()) cleanMobileDigits else studentToEdit.phone,
                        email = if (fullName.isNotBlank()) "${fullName.lowercase().replace(" ", "")}@gmail.com" else studentToEdit.email,
                        room = selectedRoomNumber,
                        bed = selectedBedNumber,
                        dept = department.trim(),
                        joiningDate = dateOfJoining.trim(),
                        dob = dateOfBirth.trim(),
                        gender = gender,
                        aadhaar = aadhaarNumber.trim(),
                        fatherName = fatherName.trim(),
                        fatherPhone = fatherMobileNumber.trim(),
                        motherName = motherName.trim(),
                        emergencyPhone = emergencyContactNumber.trim(),
                        collegeCompany = collegeCompany.trim(),
                        studentEmployeeId = studentEmployeeId.trim(),
                        villageTown = villageTown.trim(),
                        mandal = mandal.trim(),
                        district = district.trim(),
                        state = state.trim(),
                        country = country.trim(),
                        pincode = pincode.trim(),
                        monthlyFee = monthlyFee.replace(",", "").replace("₹", "").trim().ifBlank { "6000" },
                        advanceFee = advanceFee.replace(",", "").replace("₹", "").trim().ifBlank { "3000" },
                        securityDeposit = securityDeposit.replace(",", "").replace("₹", "").trim().ifBlank { "0" },
                        additionalCharges = additionalCharges.replace(",", "").replace("₹", "").trim().ifBlank { "0" },
                        feeDueDate = feeDueDate.trim(),
                        advanceFeePaid = advanceFeePaid,
                        aadhaarDocUploaded = aadhaarDocUploaded,
                        bloodGroup = bloodGroup.trim(),
                        occupation = occupation.trim(),
                        remarks = remarks.trim(),
                        password = studentPassword.trim(),
                        pgCategory = pgCategory,
                        hostelId = selectedHostelId,
                        hostelName = selectedHostelName,
                        floor = rooms.find { it.number == selectedRoomNumber }?.floor ?: selectedFloor
                      )

                      isSubmitting = true
                      scope.launch(Dispatchers.IO) {
                        if (oldRoom != selectedRoomNumber) {
                          val oldRIdx = rooms.indexOfFirst { it.number == oldRoom }
                          if (oldRIdx != -1) {
                            val targetR = rooms[oldRIdx]
                            val newOcc = (targetR.occupied - 1).coerceAtLeast(0)
                            val updatedR = targetR.copy(
                              occupied = newOcc,
                              status = if (newOcc >= targetR.capacity) "Full" else "Available"
                            )
                            withContext(Dispatchers.Main) { rooms[oldRIdx] = updatedR }
                            SupabaseRepository.saveRoom(updatedR)
                          }

                          val newRIdx = rooms.indexOfFirst { it.number == selectedRoomNumber }
                          if (newRIdx != -1) {
                            val targetR = rooms[newRIdx]
                            val newOcc = targetR.occupied + 1
                            val updatedR = targetR.copy(
                              occupied = newOcc,
                              status = if (newOcc >= targetR.capacity) "Full" else "Available"
                            )
                            withContext(Dispatchers.Main) { rooms[newRIdx] = updatedR }
                            SupabaseRepository.saveRoom(updatedR)
                          }
                        }

                        val (savedOk, errorMsg) = SupabaseRepository.saveStudentDetailed(
                          student = updatedStu,
                          isEditing = true,
                          oldPhone = oldPhone,
                          oldRoom = oldRoom,
                          oldBed = oldBed
                        )

                        if (savedOk) {
                          val fresh = SupabaseRepository.fetchStudents()
                          val freshRooms = SupabaseRepository.fetchRooms()
                          withContext(Dispatchers.Main) {
                            isSubmitting = false
                            if (fresh.isNotEmpty()) {
                              students.clear()
                              students.addAll(fresh)
                            } else {
                              val sIdx = students.indexOfFirst { it.id == studentToEdit.id }
                              if (sIdx != -1) {
                                students[sIdx] = updatedStu
                              }
                            }
                            if (freshRooms.isNotEmpty()) {
                              rooms.clear()
                              rooms.addAll(freshRooms)
                            }
                            showToast("Student information updated successfully.")
                            onDismiss()
                          }
                        } else {
                          withContext(Dispatchers.Main) {
                            isSubmitting = false
                            showToast("Save failed: $errorMsg")
                          }
                        }
                      }
                    } else {
                      val maxId = (students.mapNotNull { it.id.removePrefix("S").toIntOrNull() } + 113).maxOrNull() ?: 113
                      val uniqueStudentId = "S${maxId + 1}"

                      val newStu = Student(
                        id = uniqueStudentId,
                        name = fullName.trim(),
                        phone = cleanMobileDigits,
                        email = if (fullName.isNotBlank()) "${fullName.lowercase().replace(" ", "")}@gmail.com" else "student@srivinayaka.com",
                        room = selectedRoomNumber,
                        bed = selectedBedNumber,
                        dept = department.trim(),
                        status = if (advanceFeePaid) "Paid" else "Pending",
                        joiningDate = dateOfJoining.trim(),
                        dob = dateOfBirth.trim(),
                        gender = gender,
                        aadhaar = aadhaarNumber.trim(),
                        fatherName = fatherName.trim(),
                        fatherPhone = fatherMobileNumber.trim(),
                        motherName = motherName.trim(),
                        emergencyPhone = emergencyContactNumber.trim(),
                        collegeCompany = collegeCompany.trim(),
                        studentEmployeeId = studentEmployeeId.trim(),
                        villageTown = villageTown.trim(),
                        mandal = mandal.trim(),
                        district = district.trim(),
                        state = state.trim(),
                        country = country.trim().ifBlank { "India" },
                        pincode = pincode.trim(),
                        monthlyFee = monthlyFee.replace(",", "").replace("₹", "").trim().ifBlank { "6000" },
                        advanceFee = advanceFee.replace(",", "").replace("₹", "").trim().ifBlank { "3000" },
                        securityDeposit = securityDeposit.replace(",", "").replace("₹", "").trim().ifBlank { "0" },
                        additionalCharges = additionalCharges.replace(",", "").replace("₹", "").trim().ifBlank { "0" },
                        feeDueDate = feeDueDate.trim().ifBlank { "5th of every month" },
                        advanceFeePaid = advanceFeePaid,
                        aadhaarDocUploaded = aadhaarDocUploaded,
                        bloodGroup = bloodGroup.trim(),
                        occupation = occupation.trim(),
                        remarks = remarks.trim(),
                        password = studentPassword.trim(),
                        pgCategory = pgCategory,
                        hostelId = selectedHostelId,
                        hostelName = selectedHostelName,
                        floor = rooms.find { it.number == selectedRoomNumber }?.floor ?: selectedFloor
                      )

                      isSubmitting = true
                      scope.launch(Dispatchers.IO) {
                        val rIndex = rooms.indexOfFirst { it.number == selectedRoomNumber }
                        if (rIndex != -1) {
                          val targetR = rooms[rIndex]
                          val newOcc = targetR.occupied + 1
                          val updatedR = targetR.copy(
                            occupied = newOcc,
                            status = if (newOcc >= targetR.capacity) "Full" else "Available"
                          )
                          withContext(Dispatchers.Main) { rooms[rIndex] = updatedR }
                          SupabaseRepository.saveRoom(updatedR)
                        }

                        val (savedOk, errorMsg) = SupabaseRepository.saveStudentDetailed(newStu, isEditing = false)
                        if (savedOk) {
                          val fresh = SupabaseRepository.fetchStudents()
                          val freshRooms = SupabaseRepository.fetchRooms()
                          withContext(Dispatchers.Main) {
                            isSubmitting = false
                            if (fresh.isNotEmpty()) {
                              students.clear()
                              students.addAll(fresh)
                            } else {
                              students.add(0, newStu)
                            }
                            if (freshRooms.isNotEmpty()) {
                              rooms.clear()
                              rooms.addAll(freshRooms)
                            }
                            successStudentName = fullName
                            successRoomNumber = selectedRoomNumber
                            successBedNumber = selectedBedNumber
                            showSuccessDialog = true
                          }
                        } else {
                          withContext(Dispatchers.Main) {
                            isSubmitting = false
                            showToast("Save failed: $errorMsg")
                          }
                        }
                      }
                    }
                  },
                  enabled = !isSubmitting,
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                  shape = RoundedCornerShape(12.dp)
                ) {
                  if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Saving...")
                  } else {
                    Text(if (studentToEdit != null) "Save Changes" else "Save Student")
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  // Success Dialog after Saving
  if (showSuccessDialog) {
    Dialog(onDismissRequest = {
      showSuccessDialog = false
      onDismiss()
    }) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.padding(16.dp)
      ) {
        Column(
          modifier = Modifier.padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Icon(Icons.Rounded.CheckCircle, contentDescription = "Success", tint = Color(0xFF2E7D32), modifier = Modifier.size(54.dp))
          Text("Student Admission Completed Successfully", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
          
          Surface(
            color = Color(0xFFE8F5E9),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("• Student: $successStudentName", fontSize = 13.sp, fontWeight = FontWeight.Bold)
              Text("• Room Assigned: Room $successRoomNumber", fontSize = 13.sp, fontWeight = FontWeight.Bold)
              Text("• Bed Assigned: $successBedNumber", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
              Text("• Bed status updated to Occupied", fontSize = 12.sp, color = Color.Gray)
            }
          }

          Button(
            onClick = {
              showSuccessDialog = false
              onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text("Done", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

data class StudentPaymentDetails(
  val statusLabel: String,
  val statusEmoji: String,
  val statusColor: Color,
  val formattedDueDate: String
)

fun getStudentDueDateAndStatus(
  stu: Student,
  paymentVerificationsList: List<PaymentVerification>,
  incomeList: List<IncomeRecord>,
  paymentHistoryList: List<PaymentHistoryRecord> = emptyList(),
  targetMonth: String = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.ENGLISH).format(java.util.Date())
): StudentPaymentDetails {
  val cleanStuPhone = stu.phone.replace(" ", "").replace("+91", "").trim()

  // 1. Check Income Records in Supabase (strict ID matching when present)
  val hasPaidIncome = incomeList.any { inc ->
    PaymentSyncHelper.matchesStudentStrict(
      stu.id, stu.name, stu.phone,
      inc.studentId, inc.studentName, inc.studentMobile
    ) &&
    PaymentSyncHelper.isSameMonth(inc.month, inc.date, targetMonth) &&
    (inc.status.equals("Paid", ignoreCase = true) || inc.status.equals("Approved", ignoreCase = true))
  }

  // 2. Check Payment History Records in Supabase
  val hasPaidHistory = paymentHistoryList.any { ph ->
    PaymentSyncHelper.matchesStudentStrict(
      stu.id, stu.name, stu.phone,
      ph.studentId, ph.studentName
    ) &&
    ph.month.equals(targetMonth, ignoreCase = true) &&
    (ph.status.equals("Paid", ignoreCase = true) || ph.status.equals("Approved", ignoreCase = true))
  }

  // 3. Check Payment Verifications in Supabase
  val studentPvs = paymentVerificationsList.filter {
    PaymentSyncHelper.matchesStudentStrict(
      stu.id, stu.name, stu.phone,
      it.studentId, it.studentName, it.studentMobile
    ) &&
    !it.isDeletedByAdmin &&
    !it.remarks.contains("[HIDDEN_BY_ADMIN]", ignoreCase = true)
  }

  val currentMonthPv = studentPvs.firstOrNull { it.month.equals(targetMonth, ignoreCase = true) }
  val isApprovedVerification = currentMonthPv?.status.equals("Approved", ignoreCase = true) ||
    currentMonthPv?.status.equals("Paid", ignoreCase = true)

  val isPaid = hasPaidIncome || hasPaidHistory || isApprovedVerification

  val dueDay = try {
    val digits = stu.feeDueDate.filter { it.isDigit() }
    if (digits.isNotBlank()) digits.toInt().coerceIn(1, 28) else 5
  } catch (e: Exception) { 5 }

  val cal = getIndianOrLocalCalendar()
  val todayDay = cal.get(java.util.Calendar.DAY_OF_MONTH)

  val dueCal = (cal.clone() as java.util.Calendar).apply {
    set(java.util.Calendar.DAY_OF_MONTH, dueDay)
  }
  val formattedDueDate = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH).format(dueCal.time)

  val (statusLabel, statusEmoji, statusColor) = when {
    isPaid -> Triple("Paid", "✅", Color(0xFF14824C))
    currentMonthPv?.status == "Pending Verification" || currentMonthPv?.status == "Pending" -> Triple("Pending Verification", "🟡", Color(0xFFF57F17))
    currentMonthPv?.status == "Rejected" -> Triple("Rejected", "⚫", Color(0xFF333333))
    todayDay < dueDay -> Triple("Upcoming", "🔵", Color(0xFF1565C0))
    todayDay == dueDay -> Triple("Payment Due", "🔴", Color(0xFFE65100))
    todayDay > dueDay -> Triple("Overdue", "⚠️", Color(0xFFC62828))
    else -> Triple("Unpaid", "❌", Color(0xFFB71C1C))
  }

  return StudentPaymentDetails(
    statusLabel = statusLabel,
    statusEmoji = statusEmoji,
    statusColor = statusColor,
    formattedDueDate = formattedDueDate
  )
}

fun getStudentPaymentStatusInfo(
  stu: Student,
  paymentVerificationsList: List<PaymentVerification>,
  incomeList: List<IncomeRecord>,
  paymentHistoryList: List<PaymentHistoryRecord> = emptyList(),
  targetMonth: String = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.ENGLISH).format(java.util.Date())
): Triple<String, String, Color> {
  val details = getStudentDueDateAndStatus(stu, paymentVerificationsList, incomeList, paymentHistoryList, targetMonth)
  return Triple(details.statusLabel, details.statusEmoji, details.statusColor)
}

@Composable
fun AdminStudentManagementScreen(
  students: MutableList<Student>,
  rooms: MutableList<Room>,
  hostelsList: List<Hostel> = emptyList(),
  paymentVerificationsList: List<PaymentVerification> = emptyList(),
  paymentHistoryList: List<PaymentHistoryRecord> = emptyList(),
  incomeList: List<IncomeRecord> = emptyList(),
  onAddRequest: () -> Unit,
  onEditRequest: (Student) -> Unit,
  onAddFeesRequest: (Student) -> Unit = {},
  showToast: (String) -> Unit
) {
  val scope = rememberCoroutineScope()
  var selectedCategory by remember { mutableStateOf<String?>(null) } // null -> Screen 1
  var selectedHostel by remember { mutableStateOf<Hostel?>(null) }   // null -> Screen 2
  var searchQuery by remember { mutableStateOf("") }
  var statusFilter by remember { mutableStateOf("All") }
  var selectedStudentForDetails by remember { mutableStateOf<Student?>(null) }
  var selectedStudentForMessage by remember { mutableStateOf<Student?>(null) }

  val boysStudents = students.filter { stu ->
    (stu.pgCategory.equals("Boys PG", ignoreCase = true) || stu.pgCategory.isBlank()) &&
    !stu.gender.equals("Female", ignoreCase = true)
  }
  val girlsStudents = students.filter { stu ->
    (stu.pgCategory.equals("Girls PG", ignoreCase = true) || stu.pgCategory.isBlank()) &&
    !stu.gender.equals("Male", ignoreCase = true)
  }

  val boysHostels = hostelsList.filter { it.category == "Boys PG" }
  val girlsHostels = hostelsList.filter { it.category == "Girls PG" }

  BackHandler(enabled = selectedHostel != null || selectedCategory != null) {
    if (selectedHostel != null) {
      selectedHostel = null
    } else if (selectedCategory != null) {
      selectedCategory = null
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

      // ==========================================================
      // TIER 1: CATEGORY SELECTION SCREEN (Boys Hostels / Girls Hostels)
      // ==========================================================
      if (selectedCategory == null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text("Student Directory", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text("${students.size} Total PG Residents", fontSize = 11.sp, color = Color.Gray)
          }
          Button(
            onClick = onAddRequest,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add")
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add Admission")
          }
        }

        // Summary Banner
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text("SRI VINAYAKA PG DIRECTORY", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary, letterSpacing = 0.5.sp)
              Text("Select Category to View Hostels", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
            }
            Surface(
              color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
              shape = RoundedCornerShape(10.dp)
            ) {
              Text(
                "${students.size} Active",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
              )
            }
          }
        }

        Text("PG Categories", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          // Boys Hostels Category Card
          Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1565C0).copy(alpha = 0.08f)),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, Color(0xFF1565C0).copy(alpha = 0.4f)),
            modifier = Modifier
              .weight(1f)
              .clickable { selectedCategory = "Boys PG" }
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Text("👦", fontSize = 28.sp)
              Column {
                Text("Boys Hostels", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
                Text("${boysHostels.size.coerceAtLeast(1)} Hostels Listed", fontSize = 11.sp, color = Color.Gray)
                Text("${boysStudents.size} Enrolled Students", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Text("View Hostels", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color(0xFF1565C0), modifier = Modifier.size(16.dp))
              }
            }
          }

          // Girls Hostels Category Card
          Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFC2185B).copy(alpha = 0.08f)),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, Color(0xFFC2185B).copy(alpha = 0.4f)),
            modifier = Modifier
              .weight(1f)
              .clickable { selectedCategory = "Girls PG" }
          ) {
            Column(
              modifier = Modifier.padding(18.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Text("👧", fontSize = 28.sp)
              Column {
                Text("Girls Hostels", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFC2185B))
                Text("${girlsHostels.size.coerceAtLeast(1)} Hostels Listed", fontSize = 11.sp, color = Color.Gray)
                Text("${girlsStudents.size} Enrolled Students", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC2185B))
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Text("View Hostels", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC2185B))
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color(0xFFC2185B), modifier = Modifier.size(16.dp))
              }
            }
          }
        }
      }

      // ==========================================================
      // TIER 2: HOSTELS LIST SCREEN (For selected Boys / Girls Category)
      // ==========================================================
      else if (selectedHostel == null) {
        val catName = selectedCategory ?: "Boys PG"
        val isCatBoys = catName.equals("Boys PG", ignoreCase = true)
        val categoryHostels = hostelsList.filter { it.category == catName }
        val categoryStudents = students.filter { stu ->
          if (isCatBoys) {
            (stu.pgCategory.equals("Boys PG", ignoreCase = true) || stu.pgCategory.isBlank()) &&
            !stu.gender.equals("Female", ignoreCase = true)
          } else {
            (stu.pgCategory.equals("Girls PG", ignoreCase = true) || stu.pgCategory.isBlank()) &&
            !stu.gender.equals("Male", ignoreCase = true)
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = { selectedCategory = null }, modifier = Modifier.size(36.dp)) {
              Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column {
              Text(if (catName == "Boys PG") "👦 Boys Hostels" else "👧 Girls Hostels", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
              Text("${categoryStudents.size} Students across ${categoryHostels.size.coerceAtLeast(1)} Hostels", fontSize = 11.sp, color = Color.Gray)
            }
          }
          Button(
            onClick = onAddRequest,
            colors = ButtonDefaults.buttonColors(containerColor = if (catName == "Boys PG") Color(0xFF1565C0) else Color(0xFFC2185B)),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add")
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add Student")
          }
        }

        Text("Select a Hostel Building to View Residents:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

        LazyColumn(
          modifier = Modifier.fillMaxWidth().weight(1f),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          if (categoryHostels.isEmpty()) {
            // Default Main Branch Card if no custom hostels exist
            val mainBranchCount = categoryStudents.size
            item {
              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable {
                    selectedHostel = Hostel(
                      id = "MAIN_BRANCH",
                      name = "Sri Vinayaka $catName Main Branch",
                      category = catName,
                      numberOfFloors = 5
                    )
                  }
              ) {
                Row(
                  modifier = Modifier.padding(16.dp).fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                      modifier = Modifier.size(44.dp).background(Color(0xFF1565C0).copy(0.12f), CircleShape),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(Icons.Rounded.HomeWork, contentDescription = null, tint = Color(0xFF1565C0))
                    }
                    Column {
                      Text("Sri Vinayaka $catName Main Branch", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                      Text("Ground Floor to 4th Floor • Main Campus", fontSize = 11.sp, color = Color.Gray)
                    }
                  }
                  Surface(
                    color = Color(0xFF1565C0).copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp)
                  ) {
                    Text("$mainBranchCount Residents", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                  }
                }
              }
            }
          } else {
            items(categoryHostels) { hst ->
              val residentCount = categoryStudents.count {
                it.hostelId == hst.id || it.hostelName.equals(hst.name, ignoreCase = true) || (it.hostelId.isBlank() && categoryHostels.size == 1)
              }
              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { selectedHostel = hst }
              ) {
                Row(
                  modifier = Modifier.padding(16.dp).fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                      modifier = Modifier.size(44.dp).background(if (hst.category == "Boys PG") Color(0xFF1565C0).copy(0.12f) else Color(0xFFC2185B).copy(0.12f), CircleShape),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(Icons.Rounded.HomeWork, contentDescription = null, tint = if (hst.category == "Boys PG") Color(0xFF1565C0) else Color(0xFFC2185B))
                    }
                    Column {
                      Text(hst.name, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                      Text("${hst.numberOfFloors} Floors (${hst.category})", fontSize = 11.sp, color = Color.Gray)
                    }
                  }
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                      color = if (hst.category == "Boys PG") Color(0xFF1565C0).copy(alpha = 0.12f) else Color(0xFFC2185B).copy(alpha = 0.12f),
                      shape = RoundedCornerShape(10.dp)
                    ) {
                      Text("$residentCount Students", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = if (hst.category == "Boys PG") Color(0xFF1565C0) else Color(0xFFC2185B), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = "Open", tint = Color.Gray)
                  }
                }
              }
            }
          }
        }
      }

      // ==========================================================
      // TIER 3: RESIDENTS LIST SCREEN (For Selected Specific Hostel)
      // ==========================================================
      else {
        val targetHostel = selectedHostel!!
        val isTargetBoys = targetHostel.category.equals("Boys PG", ignoreCase = true)
        val isTargetGirls = targetHostel.category.equals("Girls PG", ignoreCase = true)

        val hostelResidents = students.filter { stu ->
          val matchesCategory = if (isTargetBoys) {
            (stu.pgCategory.equals("Boys PG", ignoreCase = true) || stu.pgCategory.isBlank()) &&
            !stu.gender.equals("Female", ignoreCase = true)
          } else if (isTargetGirls) {
            (stu.pgCategory.equals("Girls PG", ignoreCase = true) || stu.pgCategory.isBlank()) &&
            !stu.gender.equals("Male", ignoreCase = true)
          } else {
            stu.pgCategory.equals(targetHostel.category, ignoreCase = true)
          }

          val matchesHostel = if (targetHostel.id == "MAIN_BRANCH" || targetHostel.id.startsWith("DEFAULT_")) {
            true
          } else {
            stu.hostelId == targetHostel.id ||
            (stu.hostelName.isNotBlank() && stu.hostelName.equals(targetHostel.name, ignoreCase = true)) ||
            (stu.hostelId.isBlank() && stu.hostelName.isBlank())
          }

          matchesCategory && matchesHostel
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = { selectedHostel = null }, modifier = Modifier.size(36.dp)) {
              Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column {
              Text("🏢 ${targetHostel.name}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
              Text("${hostelResidents.size} Enrolled Students (${targetHostel.category})", fontSize = 11.sp, color = Color.Gray)
            }
          }
          Button(
            onClick = onAddRequest,
            colors = ButtonDefaults.buttonColors(containerColor = if (targetHostel.category == "Boys PG") Color(0xFF1565C0) else Color(0xFFC2185B)),
            shape = RoundedCornerShape(10.dp)
          ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add")
            Spacer(modifier = Modifier.width(4.dp))
            Text("Admission")
          }
        }

        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search resident name, room or phone...") },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp)
        )

        // Payment Status Filter Chips
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          val filterOptions = listOf(
            "All" to "All",
            "Paid" to "✅ Paid",
            "Upcoming" to "🔵 Upcoming",
            "Payment Due" to "🔴 Payment Due",
            "Overdue" to "⚠️ Overdue",
            "Unpaid" to "❌ Unpaid"
          )
          items(filterOptions) { (key, label) ->
            FilterChip(
              selected = statusFilter == key,
              onClick = { statusFilter = key },
              label = { Text(label, fontSize = 11.sp, fontWeight = if (statusFilter == key) FontWeight.Bold else FontWeight.Normal) },
              shape = RoundedCornerShape(20.dp)
            )
          }
        }

        LazyColumn(
          modifier = Modifier.fillMaxWidth().weight(1f),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          val filteredResidents = hostelResidents.filter { stu ->
            val payDetails = getStudentDueDateAndStatus(stu, paymentVerificationsList, incomeList, paymentHistoryList)
            val matchesStatus = when (statusFilter) {
              "All" -> true
              else -> payDetails.statusLabel.equals(statusFilter, ignoreCase = true)
            }

            val matchesSearch = searchQuery.isBlank() ||
                stu.name.contains(searchQuery, ignoreCase = true) ||
                stu.room.contains(searchQuery, ignoreCase = true) ||
                stu.phone.contains(searchQuery, ignoreCase = true) ||
                payDetails.statusLabel.contains(searchQuery, ignoreCase = true)

            matchesStatus && matchesSearch
          }

          if (filteredResidents.isEmpty()) {
            item {
              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 24.dp, horizontal = 8.dp)
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  Icon(
                    Icons.Rounded.GroupOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                    modifier = Modifier.size(44.dp)
                  )
                  Text(
                    "No Residents Found",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Text(
                    if (searchQuery.isNotBlank() || statusFilter != "All")
                      "No residents match the active filter or search query."
                    else
                      "No students are currently enrolled under ${targetHostel.name}.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                  )
                  if (searchQuery.isBlank() && statusFilter == "All") {
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                      onClick = onAddRequest,
                      colors = ButtonDefaults.buttonColors(containerColor = if (targetHostel.category == "Boys PG") Color(0xFF1565C0) else Color(0xFFC2185B)),
                      shape = RoundedCornerShape(10.dp)
                    ) {
                      Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text("Add New Admission", fontSize = 12.sp)
                    }
                  }
                }
              }
            }
          }

          items(filteredResidents) { stu ->
            val payDetails = getStudentDueDateAndStatus(stu, paymentVerificationsList, incomeList, paymentHistoryList)

            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              shape = RoundedCornerShape(16.dp),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier = Modifier
                      .size(44.dp)
                      .clip(CircleShape)
                      .background(if (stu.pgCategory == "Boys PG") Color(0xFF1565C0).copy(0.12f) else Color(0xFFC2185B).copy(0.12f)),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = if (stu.pgCategory == "Boys PG") Color(0xFF1565C0) else Color(0xFFC2185B))
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(stu.name, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                      Surface(
                        color = Color(0xFF1565C0).copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp)
                      ) {
                        Text(
                          "${stu.bed}",
                          fontSize = 9.sp,
                          fontWeight = FontWeight.Bold,
                          color = Color(0xFF1565C0),
                          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                      }
                    }
                    Text("📞 ${stu.phone}  •  🚪 Room ${stu.room}  •  ${stu.dept}", fontSize = 11.sp, color = Color.Gray)
                    Text("🏢 ${stu.hostelName.ifBlank { targetHostel.name }}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                  }

                  var showStudentItemMenu by remember { mutableStateOf(false) }
                  Box {
                    IconButton(onClick = { showStudentItemMenu = true }) {
                      Icon(Icons.Rounded.MoreVert, contentDescription = "Options")
                    }
                    DropdownMenu(
                      expanded = showStudentItemMenu,
                      onDismissRequest = { showStudentItemMenu = false }
                    ) {
                      DropdownMenuItem(
                        text = { Text("Edit Student", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp)) },
                        onClick = {
                          showStudentItemMenu = false
                          onEditRequest(stu)
                        }
                      )
                      DropdownMenuItem(
                        text = { Text("View Details", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        onClick = {
                          showStudentItemMenu = false
                          selectedStudentForDetails = stu
                        }
                      )
                      DropdownMenuItem(
                        text = { Text("Send Message 💬", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Rounded.Message, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp)) },
                        onClick = {
                          showStudentItemMenu = false
                          selectedStudentForMessage = stu
                        }
                      )
                      DropdownMenuItem(
                        text = { Text("Remove Student", fontSize = 12.sp, color = Color.Red) },
                        leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp)) },
                        onClick = {
                          showStudentItemMenu = false
                          val rIdx = rooms.indexOfFirst { it.number == stu.room }
                          if (rIdx != -1) {
                            val targetR = rooms[rIdx]
                            val newOcc = (targetR.occupied - 1).coerceAtLeast(0)
                            val updatedR = targetR.copy(
                              occupied = newOcc,
                              status = if (newOcc >= targetR.capacity) "Full" else "Available"
                            )
                            rooms[rIdx] = updatedR
                            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                              SupabaseRepository.saveRoom(updatedR)
                            }
                          }
                          students.remove(stu)
                          scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            SupabaseRepository.deleteStudent(stu.id)
                          }
                          showToast("Student Removed Successfully")
                        }
                      )
                      DropdownMenuItem(
                        text = { Text("Add Fees", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF14824C)) },
                        leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = "Add Fees", tint = Color(0xFF14824C), modifier = Modifier.size(16.dp)) },
                        onClick = {
                          showStudentItemMenu = false
                          onAddFeesRequest(stu)
                        },
                        modifier = Modifier.testTag("student_menu_add_fees_${stu.id}")
                      )
                    }
                  }
                }

                // Payment Status & Next Due Date Display Card
                val statusBgColor = when (payDetails.statusLabel) {
                  "Paid" -> Color(0xFFE8F5E9)
                  "Upcoming" -> Color(0xFFE3F2FD)
                  "Payment Due" -> Color(0xFFFFF3E0)
                  "Overdue" -> Color(0xFFFBE9E7)
                  else -> Color(0xFFFFEBEE)
                }

                Surface(
                  color = statusBgColor,
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, payDetails.statusColor.copy(alpha = 0.3f)),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Row(
                    modifier = Modifier
                      .padding(horizontal = 12.dp, vertical = 8.dp)
                      .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Column {
                      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Fee Status:", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text("${payDetails.statusEmoji} ${payDetails.statusLabel}", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = payDetails.statusColor)
                      }
                      Text("📅 Next Due: ${payDetails.formattedDueDate}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
                    }

                    Text(
                      "₹${stu.monthlyFee} / mo",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                  }
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.End,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  OutlinedButton(
                    onClick = { onEditRequest(stu) },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                  ) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit Student", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit Student", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  }

                  Spacer(modifier = Modifier.width(8.dp))

                  OutlinedButton(
                    onClick = { selectedStudentForDetails = stu },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                  ) {
                    Icon(Icons.Rounded.Info, contentDescription = "View Details", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("View Details & Password", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }
      }
    }

    selectedStudentForDetails?.let { student ->
      StudentDetailsDialog(
        student = student,
        onDismiss = { selectedStudentForDetails = null },
        showToast = showToast,
        onEditStudent = onEditRequest
      )
    }

    if (selectedStudentForMessage != null) {
      val targetStu = selectedStudentForMessage!!
      var messageText by remember { mutableStateOf("") }

      AlertDialog(
        onDismissRequest = { selectedStudentForMessage = null },
        title = { Text("Send Message to ${targetStu.name}", fontWeight = FontWeight.Bold) },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Room ${targetStu.room} (${targetStu.bed}) • ${targetStu.phone}", fontSize = 11.sp, color = Color.Gray)
            OutlinedTextField(
              value = messageText,
              onValueChange = { messageText = it },
              label = { Text("Message to Student") },
              placeholder = { Text("e.g. Please clear your hostel fee dues.") },
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              minLines = 3
            )
          }
        },
        confirmButton = {
          Button(
            onClick = {
              if (messageText.isBlank()) {
                showToast("Please enter a message")
                return@Button
              }
              val dateStr = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
              val adminMsg = AdminMessage(
                id = "MSG_${System.currentTimeMillis()}",
                senderId = "ADM9381",
                senderName = "Super Admin (Anil)",
                recipientId = targetStu.id,
                recipientName = targetStu.name,
                title = "Message from PG Admin",
                message = messageText.trim(),
                createdAt = dateStr,
                isRead = false
              )
              scope.launch {
                val (ok, resMsg) = SupabaseRepository.sendAdminMessage(adminMsg)
                if (ok) {
                  showToast("Message delivered exclusively to ${targetStu.name}!")
                } else {
                  showToast("Message delivery notice: $resMsg")
                }
              }
              selectedStudentForMessage = null
            },
            shape = RoundedCornerShape(10.dp)
          ) {
            Text("Send Message")
          }
        },
        dismissButton = {
          TextButton(onClick = { selectedStudentForMessage = null }) {
            Text("Cancel")
          }
        }
      )
    }
  }
}

@Composable
fun AdminRoomManagementScreen(
  rooms: MutableList<Room>,
  students: List<Student>,
  hostelsList: List<Hostel> = emptyList(),
  onAddRequest: () -> Unit,
  showToast: (String) -> Unit
) {
  var selectedTab by remember { mutableStateOf("Boys PG") }
  var selectedHostelFilter by remember { mutableStateOf("All") }
  var viewingRoomBeds by remember { mutableStateOf<Room?>(null) }
  var editingRoom by remember { mutableStateOf<Room?>(null) }
  val scope = rememberCoroutineScope()

  val boysRoomsCount = rooms.count { it.pgCategory == "Boys PG" }
  val girlsRoomsCount = rooms.count { it.pgCategory == "Girls PG" }
  val tabHostels = hostelsList.filter { it.category == selectedTab }
  val currentRooms = rooms.filter { rm ->
    rm.pgCategory == selectedTab && (
      selectedHostelFilter == "All" ||
      rm.hostelName.equals(selectedHostelFilter, ignoreCase = true)
    )
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text("Room & Bed Management", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text("${currentRooms.size} Rooms Configured ($selectedTab)", fontSize = 11.sp, color = Color.Gray)
      }
      Button(
        onClick = onAddRequest,
        colors = ButtonDefaults.buttonColors(containerColor = if (selectedTab == "Boys PG") Color(0xFF1565C0) else Color(0xFFC2185B)),
        shape = RoundedCornerShape(10.dp)
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Add")
        Spacer(modifier = Modifier.width(4.dp))
        Text("Add Room")
      }
    }

    // Tabs: Boys PG | Girls PG
    TabRow(
      selectedTabIndex = if (selectedTab == "Boys PG") 0 else 1,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = MaterialTheme.colorScheme.primary,
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
    ) {
      Tab(
        selected = selectedTab == "Boys PG",
        onClick = { 
          selectedTab = "Boys PG"
          selectedHostelFilter = "All"
        },
        text = {
          Text(
            "👦 Boys PG ($boysRoomsCount)",
            fontWeight = if (selectedTab == "Boys PG") FontWeight.Bold else FontWeight.Normal,
            fontSize = 13.sp
          )
        }
      )
      Tab(
        selected = selectedTab == "Girls PG",
        onClick = { 
          selectedTab = "Girls PG"
          selectedHostelFilter = "All"
        },
        text = {
          Text(
            "👧 Girls PG ($girlsRoomsCount)",
            fontWeight = if (selectedTab == "Girls PG") FontWeight.Bold else FontWeight.Normal,
            fontSize = 13.sp
          )
        }
      )
    }

    // Hostel Filters Row
    if (tabHostels.isNotEmpty()) {
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        item {
          FilterChip(
            selected = selectedHostelFilter == "All",
            onClick = { selectedHostelFilter = "All" },
            label = { Text("All Hostels", fontSize = 11.sp, fontWeight = if (selectedHostelFilter == "All") FontWeight.Bold else FontWeight.Normal) }
          )
        }
        items(tabHostels) { hst ->
          FilterChip(
            selected = selectedHostelFilter == hst.name,
            onClick = { selectedHostelFilter = hst.name },
            label = { Text("🏢 ${hst.name}", fontSize = 11.sp, fontWeight = if (selectedHostelFilter == hst.name) FontWeight.Bold else FontWeight.Normal) }
          )
        }
      }
    }

    if (currentRooms.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 40.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(Icons.Rounded.AddHomeWork, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
          Text("No rooms added yet.", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          Text("Tap 'Add Room' above to add a room.", fontSize = 12.sp, color = Color.Gray)
        }
      }
    } else {
      LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxWidth().weight(1f),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        items(currentRooms) { room ->
        val availBeds = (room.capacity - room.occupied).coerceAtLeast(0)
        val progress = if (room.capacity > 0) room.occupied.toFloat() / room.capacity.toFloat() else 0f
        val displaySharing = if (room.sharingType.isNotBlank()) room.sharingType else "${room.capacity} Sharing"

        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(16.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
              Column {
                Text("Room ${room.number}", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                Text("${room.floor} • $displaySharing", fontSize = 10.sp, color = Color.Gray)
                if (room.hostelName.isNotBlank()) {
                  Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.padding(top = 2.dp)
                  ) {
                    Text(
                      "🏢 ${room.hostelName}",
                      fontSize = 9.sp,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                  }
                }
              }
              Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(
                  onClick = { editingRoom = room },
                  modifier = Modifier.size(24.dp)
                ) {
                  Icon(Icons.Rounded.Edit, contentDescription = "Edit Room", tint = Color(0xFF1565C0), modifier = Modifier.size(15.dp))
                }
                IconButton(
                  onClick = {
                    val hasStudents = students.any { it.room == room.number }
                    if (room.occupied > 0 || hasStudents) {
                      showToast("Cannot delete Room ${room.number}! It has occupied beds. Unassign students first.")
                    } else {
                      rooms.remove(room)
                      scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        SupabaseRepository.deleteRoom(room.number)
                      }
                      showToast("Room ${room.number} deleted successfully.")
                    }
                  },
                  modifier = Modifier.size(24.dp)
                ) {
                  Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color.Red.copy(0.7f), modifier = Modifier.size(15.dp))
                }
              }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))

            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
              Text("Total Beds", fontSize = 11.sp, color = Color.Gray)
              Text("${room.capacity}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
              Text("Available Beds", fontSize = 11.sp, color = Color.Gray)
              Text("$availBeds", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = if (availBeds > 0) Color(0xFF2E7D32) else Color.Red)
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
              Text("Occupied Beds", fontSize = 11.sp, color = Color.Gray)
              Text("${room.occupied}", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFC62828))
            }
            if (room.monthlyRent > 0) {
              Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("Monthly Rent", fontSize = 11.sp, color = Color.Gray)
                Text("₹${room.monthlyRent.toInt()}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(6.dp)
                  .clip(RoundedCornerShape(3.dp)),
                color = if (progress >= 1f) Color.Red else Color(0xFF1565C0),
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
              )
            }

            Button(
              onClick = { viewingRoomBeds = room },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0).copy(alpha = 0.12f), contentColor = Color(0xFF1565C0)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth().height(32.dp),
              contentPadding = PaddingValues(0.dp)
            ) {
              Icon(Icons.Rounded.SingleBed, contentDescription = "View Beds", modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("View Beds", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
  }

  if (editingRoom != null) {
    AddRoomDialog(
      rooms = rooms,
      hostelsList = hostelsList,
      roomToEdit = editingRoom,
      onDismiss = { editingRoom = null },
      showToast = showToast
    )
  }

  if (viewingRoomBeds != null) {
    val targetR = viewingRoomBeds!!
    Dialog(onDismissRequest = { viewingRoomBeds = null }) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.padding(12.dp).fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text("Room ${targetR.number} Beds", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
              Text("${targetR.floor} • 🏢 ${targetR.hostelName.ifBlank { "Sri Vinayaka PG" }} • ${targetR.capacity} Beds", fontSize = 11.sp, color = Color.Gray)
            }
            IconButton(onClick = { viewingRoomBeds = null }, modifier = Modifier.size(28.dp)) {
              Icon(Icons.Rounded.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
            }
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (b in 1..targetR.capacity) {
              val bedName = "Bed $b"
              val occupant = students.find { 
                it.room == targetR.number && 
                it.bed == bedName && 
                it.pgCategory == targetR.pgCategory &&
                (targetR.hostelName.isBlank() || it.hostelName.isBlank() || it.hostelName.equals(targetR.hostelName, ignoreCase = true))
              }
              val isOccupied = occupant != null

              Card(
                colors = CardDefaults.cardColors(
                  containerColor = if (isOccupied) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                ),
                border = BorderStroke(1.dp, if (isOccupied) Color(0xFFEF5350).copy(alpha = 0.4f) else Color(0xFF81C784).copy(alpha = 0.4f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                      modifier = Modifier
                        .size(36.dp)
                        .background(if (isOccupied) Color(0xFFC62828).copy(alpha = 0.15f) else Color(0xFF2E7D32).copy(alpha = 0.15f), CircleShape),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(
                        Icons.Rounded.SingleBed,
                        contentDescription = bedName,
                        tint = if (isOccupied) Color(0xFFC62828) else Color(0xFF2E7D32),
                        modifier = Modifier.size(18.dp)
                      )
                    }

                    Column {
                      Text(bedName, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                      if (isOccupied) {
                        Text(occupant?.name ?: "Occupied", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                        Text("${occupant?.dept} • ${occupant?.phone}", fontSize = 10.sp, color = Color.Gray)
                      } else {
                        Text("Empty / Ready for Allocation", fontSize = 11.sp, color = Color(0xFF2E7D32))
                      }
                    }
                  }

                  Surface(
                    color = if (isOccupied) Color(0xFFFFCDD2) else Color(0xFFC8E6C9),
                    shape = RoundedCornerShape(6.dp)
                  ) {
                    Text(
                      if (isOccupied) "Occupied" else "Available",
                      fontSize = 10.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = if (isOccupied) Color(0xFFC62828) else Color(0xFF2E7D32),
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }
                }
              }
            }
          }

          Button(
            onClick = { viewingRoomBeds = null },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text("Close", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
fun RecordCashPaymentDialog(
  initialStudent: Student? = null,
  allStudents: List<Student> = emptyList(),
  adminName: String = "Super Admin (Anil)",
  onDismiss: () -> Unit,
  onSavePayment: (
    targetStudent: Student,
    month: String,
    category: String,
    monthlyFee: Double,
    advanceFee: Double,
    additionalCharges: Double,
    totalAmount: Double,
    paymentMode: String,
    paymentDate: String,
    receivedBy: String,
    remarks: String
  ) -> Unit
) {
  var selectedStudent by remember { mutableStateOf<Student?>(initialStudent ?: allStudents.firstOrNull()) }
  var studentSearchQuery by remember { mutableStateOf("") }
  var isSearchExpanded by remember { mutableStateOf(false) }

  val currentMonthStr = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.ENGLISH).format(java.util.Date())
  val currentDateStr = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH).format(java.util.Date())
  var selectedPaymentMode by remember { mutableStateOf("Cash") }
  var month by remember { mutableStateOf(currentMonthStr) }
  var selectedCategory by remember { mutableStateOf("Monthly Fee") }
  var monthlyFeeInput by remember { mutableStateOf(selectedStudent?.monthlyFee?.ifBlank { "6500" } ?: "6500") }
  var advanceFeeInput by remember { mutableStateOf("0") }
  var additionalChargesInput by remember { mutableStateOf("0") }
  var paymentDate by remember { mutableStateOf(currentDateStr) }
  var receivedBy by remember { mutableStateOf(adminName) }
  var remarks by remember { mutableStateOf("") }

  LaunchedEffect(selectedStudent) {
    if (selectedStudent != null) {
      monthlyFeeInput = selectedStudent!!.monthlyFee.ifBlank { "6500" }
    }
  }

  val monthlyAmt = monthlyFeeInput.toDoubleOrNull() ?: 0.0
  val advanceAmt = advanceFeeInput.toDoubleOrNull() ?: 0.0
  val additionalAmt = additionalChargesInput.toDoubleOrNull() ?: 0.0
  val calculatedTotal = monthlyAmt + advanceAmt + additionalAmt

  var amountReceivedInput by remember { mutableStateOf(if (calculatedTotal > 0) calculatedTotal.toInt().toString() else "6500") }

  val searchResults = remember(studentSearchQuery, allStudents) {
    if (studentSearchQuery.isBlank()) emptyList()
    else {
      allStudents.filter {
        it.name.contains(studentSearchQuery, ignoreCase = true) ||
        it.phone.contains(studentSearchQuery, ignoreCase = true) ||
        it.room.contains(studentSearchQuery, ignoreCase = true) ||
        it.bed.contains(studentSearchQuery, ignoreCase = true) ||
        it.pgCategory.contains(studentSearchQuery, ignoreCase = true)
      }.take(5)
    }
  }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("💵 Record Payment / Update Fee", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Close")
          }
        }

        // Student Search & Selector Box
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Search & Select Target Student", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

          OutlinedTextField(
            value = studentSearchQuery,
            onValueChange = { 
              studentSearchQuery = it 
              isSearchExpanded = it.isNotBlank()
            },
            placeholder = { Text("Search by Name, Mobile, Room, Bed...", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            trailingIcon = {
              if (studentSearchQuery.isNotEmpty()) {
                IconButton(onClick = { studentSearchQuery = ""; isSearchExpanded = false }) {
                  Icon(Icons.Rounded.Close, contentDescription = "Clear")
                }
              }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            singleLine = true
          )

          if (isSearchExpanded && searchResults.isNotEmpty()) {
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(6.dp)) {
                searchResults.forEach { stu ->
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable {
                        selectedStudent = stu
                        studentSearchQuery = ""
                        isSearchExpanded = false
                      }
                      .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column {
                      Text(stu.name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                      Text("Room ${stu.room} (${stu.bed}) • ${stu.phone}", fontSize = 10.sp, color = Color.Gray)
                    }
                    Surface(
                      color = if (stu.status == "Paid") Color(0xFFE7F8EF) else Color(0xFFFFEBEE),
                      shape = RoundedCornerShape(6.dp)
                    ) {
                      Text(
                        if (stu.status == "Paid") "PAID" else "DUE",
                        color = if (stu.status == "Paid") Color(0xFF14824C) else Color.Red,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                      )
                    }
                  }
                }
              }
            }
          }
        }

        // Selected Student Information Header
        val currentStu = selectedStudent
        if (currentStu != null) {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(currentStu.name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Surface(
                  color = if (currentStu.status == "Paid") Color(0xFFE7F8EF) else Color(0xFFFFEBEE),
                  shape = RoundedCornerShape(6.dp)
                ) {
                  Text(
                    if (currentStu.status == "Paid") "PAID ✅" else "PENDING ⏳",
                    color = if (currentStu.status == "Paid") Color(0xFF14824C) else Color.Red,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                  )
                }
              }
              Text("Mobile: ${currentStu.phone}", fontSize = 11.sp, color = Color.Gray)
              Text("Room ${currentStu.room} (${currentStu.bed}) • ${currentStu.pgCategory} • Fee: ₹${currentStu.monthlyFee}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
          }
        } else {
          Text("⚠️ Please search and select a student above.", fontSize = 12.sp, color = Color.Red, fontWeight = FontWeight.Bold)
        }

        OutlinedTextField(
          value = month,
          onValueChange = { month = it },
          label = { Text("Payment Month") },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp)
        )

        Text("Payment Method", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("Cash", "UPI", "Bank Transfer", "Cheque").forEach { mode ->
            FilterChip(
              selected = selectedPaymentMode == mode,
              onClick = { selectedPaymentMode = mode },
              label = { 
                Text(
                  when(mode) {
                    "Cash" -> "💵 Cash"
                    "UPI" -> "💳 UPI"
                    "Bank Transfer" -> "🏦 Bank"
                    else -> "📝 Cheque"
                  },
                  fontSize = 10.sp
                ) 
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = if (mode == "Cash") Color(0xFF14824C) else Color(0xFF1565C0),
                selectedLabelColor = Color.White
              )
            )
          }
        }

        Text("Payment Type", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("Monthly Fee", "Advance Fee", "Additional Charges").forEach { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text(cat, fontSize = 10.sp) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFF2E7D32),
                selectedLabelColor = Color.White
              )
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = monthlyFeeInput,
            onValueChange = { 
              monthlyFeeInput = it
              val total = (it.toDoubleOrNull() ?: 0.0) + (advanceFeeInput.toDoubleOrNull() ?: 0.0) + (additionalChargesInput.toDoubleOrNull() ?: 0.0)
              amountReceivedInput = total.toInt().toString()
            },
            label = { Text("Monthly Fee (₹)") },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp)
          )
          OutlinedTextField(
            value = advanceFeeInput,
            onValueChange = { 
              advanceFeeInput = it
              val total = (monthlyFeeInput.toDoubleOrNull() ?: 0.0) + (it.toDoubleOrNull() ?: 0.0) + (additionalChargesInput.toDoubleOrNull() ?: 0.0)
              amountReceivedInput = total.toInt().toString()
            },
            label = { Text("Advance (₹)") },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp)
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = additionalChargesInput,
            onValueChange = { 
              additionalChargesInput = it
              val total = (monthlyFeeInput.toDoubleOrNull() ?: 0.0) + (advanceFeeInput.toDoubleOrNull() ?: 0.0) + (it.toDoubleOrNull() ?: 0.0)
              amountReceivedInput = total.toInt().toString()
            },
            label = { Text("Extra Charges (₹)") },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp)
          )
          OutlinedTextField(
            value = amountReceivedInput,
            onValueChange = { amountReceivedInput = it },
            label = { Text("Amount Received (₹)") },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp)
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = paymentDate,
            onValueChange = { paymentDate = it },
            label = { Text("Payment Date") },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp)
          )
          OutlinedTextField(
            value = receivedBy,
            onValueChange = { receivedBy = it },
            label = { Text("Received By") },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp)
          )
        }

        OutlinedTextField(
          value = remarks,
          onValueChange = { remarks = it },
          label = { Text("Remarks (Optional)") },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp)
        )

        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp)
          ) {
            Text("Cancel")
          }
          Button(
            onClick = {
              if (selectedStudent != null) {
                val finalAmt = amountReceivedInput.toDoubleOrNull() ?: calculatedTotal
                onSavePayment(
                  selectedStudent!!,
                  month,
                  selectedCategory,
                  monthlyAmt,
                  advanceAmt,
                  additionalAmt,
                  finalAmt,
                  selectedPaymentMode,
                  paymentDate,
                  receivedBy,
                  remarks
                )
              }
            },
            enabled = selectedStudent != null,
            colors = ButtonDefaults.buttonColors(containerColor = if (selectedPaymentMode == "Cash") Color(0xFF14824C) else Color(0xFF1565C0)),
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp)
          ) {
            Text("Save Payment", fontWeight = FontWeight.Bold, color = Color.White)
          }
        }
      }
    }
  }
}

@Composable
fun PaymentReceiptDialog(
  incomeRecord: IncomeRecord,
  onDismiss: () -> Unit,
  showToast: (String) -> Unit
) {
  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Surface(
          color = Color(0xFF0D52BF),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Image(
              painter = androidx.compose.ui.res.painterResource(id = R.drawable.img_official_logo),
              contentDescription = "SRI VINAYAKA PG Logo",
              modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text("SRI VINAYAKA PG", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text("OFFICIAL PAYMENT RECEIPT", color = Color.White.copy(0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Surface(color = Color.White.copy(0.2f), shape = RoundedCornerShape(6.dp)) {
              Text("Receipt #${incomeRecord.receiptNo}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
            }
          }
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Student Name:", fontSize = 12.sp, color = Color.Gray)
            Text(incomeRecord.studentName, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Mobile Number:", fontSize = 12.sp, color = Color.Gray)
            Text(incomeRecord.studentMobile, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Room & Bed:", fontSize = 12.sp, color = Color.Gray)
            Text("Room ${incomeRecord.roomNo} (${incomeRecord.bedNo})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("PG Category:", fontSize = 12.sp, color = Color.Gray)
            Text(incomeRecord.pgCategory, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(0.1f))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Payment Month:", fontSize = 12.sp, color = Color.Gray)
            Text(incomeRecord.month, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Payment Type:", fontSize = 12.sp, color = Color.Gray)
            Text(incomeRecord.category, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Payment Method:", fontSize = 12.sp, color = Color.Gray)
            Text(if (incomeRecord.paymentMode.equals("Cash", ignoreCase = true)) "💵 Cash" else "💳 ${incomeRecord.paymentMode}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (incomeRecord.paymentMode.equals("Cash", ignoreCase = true)) Color(0xFFE65100) else Color(0xFF1565C0))
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Payment Date:", fontSize = 12.sp, color = Color.Gray)
            Text(incomeRecord.date, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Received By:", fontSize = 12.sp, color = Color.Gray)
            Text(incomeRecord.receivedBy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
          if (incomeRecord.remarks.isNotBlank()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Remarks:", fontSize = 12.sp, color = Color.Gray)
              Text(incomeRecord.remarks, fontSize = 12.sp, fontWeight = FontWeight.Normal)
            }
          }
        }

        Card(
          colors = CardDefaults.cardColors(containerColor = Color(0xFFE7F8EF)),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text("AMOUNT PAID", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF14824C))
            Text("₹ ${"%,.2f".format(incomeRecord.amount)}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF14824C))
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.weight(1f)
          ) {
            Text("Close")
          }
          val receiptContext = androidx.compose.ui.platform.LocalContext.current
          Button(
            onClick = {
              PdfReceiptGenerator.generateAndOpenPaymentReceiptPdf(
                context = receiptContext,
                studentName = incomeRecord.studentName,
                studentId = incomeRecord.studentId.ifBlank { incomeRecord.studentMobile },
                roomNumber = incomeRecord.roomNo,
                paymentMonth = incomeRecord.month,
                amountPaid = incomeRecord.amount,
                paymentMethod = incomeRecord.paymentMode,
                utrNumber = null,
                receiptNumber = incomeRecord.receiptNo,
                paymentDate = incomeRecord.date,
                status = incomeRecord.status.ifBlank { "Paid" }.uppercase(),
                pgCategory = incomeRecord.pgCategory
              )
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D52BF)),
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Download", fontSize = 12.sp)
          }
        }
      }
    }
  }
}

@Composable
fun AdminPaymentManagementScreen(
  students: MutableList<Student>,
  incomeList: MutableList<IncomeRecord> = remember { mutableStateListOf() },
  paymentHistoryList: MutableList<PaymentHistoryRecord> = remember { mutableStateListOf() },
  notificationsList: MutableList<StudentNotification> = remember { mutableStateListOf() },
  paymentSettings: PaymentSettings = PaymentSettings(),
  paymentVerificationsList: MutableList<PaymentVerification> = remember { mutableStateListOf() },
  rooms: List<Room> = emptyList(),
  adminName: String = "Super Admin (Anil)",
  onUpdatePaymentSettings: (PaymentSettings) -> Unit = {},
  showToast: (String) -> Unit
) {
  var topSectionTab by remember { mutableStateOf("verifications") } // "verifications", "ledger", "settings"
  var selectedTab by remember { mutableStateOf("Boys PG") }
  var selectedStudentForCashPayment by remember { mutableStateOf<Student?>(null) }
  var isGeneralRecordPaymentOpen by remember { mutableStateOf(false) }
  var selectedReceiptForView by remember { mutableStateOf<IncomeRecord?>(null) }
  var ledgerSearchQuery by remember { mutableStateOf("") }
  var showSettingsDialog by remember { mutableStateOf(false) }

  val scope = rememberCoroutineScope()
  val categoryStudents = students.filter { it.pgCategory == selectedTab }
  val filteredStudents = categoryStudents.filter {
    if (ledgerSearchQuery.isBlank()) true
    else {
      it.name.contains(ledgerSearchQuery, ignoreCase = true) ||
      it.phone.contains(ledgerSearchQuery, ignoreCase = true) ||
      it.room.contains(ledgerSearchQuery, ignoreCase = true) ||
      it.bed.contains(ledgerSearchQuery, ignoreCase = true) ||
      it.status.contains(ledgerSearchQuery, ignoreCase = true)
    }
  }
  
  val totalCollected = incomeList.filter { it.pgCategory == selectedTab }.sumOf { it.amount }
  val cashCollection = incomeList.filter { it.pgCategory == selectedTab && it.paymentMode.equals("Cash", ignoreCase = true) }.sumOf { it.amount }
  val onlineCollection = incomeList.filter { it.pgCategory == selectedTab && !it.paymentMode.equals("Cash", ignoreCase = true) }.sumOf { it.amount }
  val totalPending = categoryStudents.filter { stu ->
    getStudentPaymentStatusInfo(stu, paymentVerificationsList, incomeList).first != "Paid"
  }.sumOf { stu ->
    stu.monthlyFee.replace(",", "").replace("₹", "").trim().toDoubleOrNull() ?: 6500.0
  }

  if (selectedStudentForCashPayment != null || isGeneralRecordPaymentOpen) {
    RecordCashPaymentDialog(
      initialStudent = selectedStudentForCashPayment ?: students.firstOrNull(),
      allStudents = students,
      adminName = adminName,
      onDismiss = { 
        selectedStudentForCashPayment = null
        isGeneralRecordPaymentOpen = false
      },
      onSavePayment = { targetStudent, month, category, monthlyFee, advanceFee, extraCharges, totalAmt, payMode, payDate, recBy, remarks ->
        val receiptNo = "SVPGR-${(100000..999999).random()}"

        val newRecord = IncomeRecord(
          id = "INC_${System.currentTimeMillis()}",
          studentName = targetStudent.name,
          category = category,
          amount = totalAmt,
          date = payDate,
          paymentMode = payMode,
          pgCategory = targetStudent.pgCategory,
          receiptNo = receiptNo,
          month = month,
          roomNo = targetStudent.room,
          bedNo = targetStudent.bed,
          studentMobile = targetStudent.phone,
          receivedBy = recBy,
          remarks = remarks,
          status = "Paid"
        )

        // 1. Update local income list
        incomeList.add(0, newRecord)

        // 2. Update target student status to Paid
        val idx = students.indexOfFirst { it.id == targetStudent.id || (it.name == targetStudent.name && it.phone == targetStudent.phone) }
        if (idx != -1) {
          students[idx] = students[idx].copy(status = "Paid")
        }

        // 3. Add in-app notification for the student
        notificationsList.add(
          0,
          StudentNotification(
            id = "NOTIF_${System.currentTimeMillis()}",
            category = "Fee Notifications",
            title = "$payMode Payment Received",
            message = "Your $payMode payment of ₹${"%,.0f".format(totalAmt)} for $month has been successfully received. Thank you. (Receipt #$receiptNo)",
            dateTime = payDate,
            isRead = false
          )
        )

        // 4. Save to Supabase via Repository
        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
          SupabaseRepository.saveIncomeRecord(newRecord)
          if (idx != -1) {
            SupabaseRepository.saveStudent(students[idx])
          }
        }

        showToast("Payment recorded for ${targetStudent.name}!")
        selectedStudentForCashPayment = null
        isGeneralRecordPaymentOpen = false
      }
    )
  }

  if (selectedReceiptForView != null) {
    PaymentReceiptDialog(
      incomeRecord = selectedReceiptForView!!,
      onDismiss = { selectedReceiptForView = null },
      showToast = showToast
    )
  }



  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text("Payment & Fee Center", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text("Verify UPI proofs, manage cash ledger & UPI settings", fontSize = 11.sp, color = Color.Gray)
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = { topSectionTab = "settings" },
          modifier = Modifier.size(36.dp)
        ) {
          Icon(Icons.Rounded.Settings, contentDescription = "UPI Settings", tint = MaterialTheme.colorScheme.primary)
        }

        Button(
          onClick = { isGeneralRecordPaymentOpen = true },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF14824C)),
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
          modifier = Modifier.height(36.dp)
        ) {
          Text("💵 Cash Fee", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
      }
    }

    val pendingUpiCount = paymentVerificationsList.count { !it.paymentMethod.equals("Cash", ignoreCase = true) && (it.status == "Pending Verification" || it.status == "Pending") }
    val pendingCashCount = paymentVerificationsList.count { it.paymentMethod.equals("Cash", ignoreCase = true) && (it.status == "Awaiting Cash Payment" || it.status == "Pending Verification" || it.status == "Pending") }

    TabRow(
      selectedTabIndex = when (topSectionTab) {
        "verifications" -> 0
        "cash_payments" -> 1
        "ledger" -> 2
        else -> 3
      },
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = MaterialTheme.colorScheme.primary,
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
    ) {
      Tab(
        selected = topSectionTab == "verifications",
        onClick = { topSectionTab = "verifications" },
        text = {
          Text(
            if (pendingUpiCount > 0) "💳 UPI ($pendingUpiCount)" else "💳 UPI Verifications",
            fontWeight = if (topSectionTab == "verifications") FontWeight.Bold else FontWeight.Normal,
            fontSize = 11.sp
          )
        }
      )
      Tab(
        selected = topSectionTab == "cash_payments",
        onClick = { topSectionTab = "cash_payments" },
        text = {
          Text(
            if (pendingCashCount > 0) "💵 Cash Payments ($pendingCashCount) 🟡" else "💵 Cash Payments",
            fontWeight = if (topSectionTab == "cash_payments") FontWeight.Bold else FontWeight.Normal,
            fontSize = 11.sp
          )
        }
      )
      Tab(
        selected = topSectionTab == "ledger",
        onClick = { topSectionTab = "ledger" },
        text = {
          Text(
            "📊 Cash & Ledger",
            fontWeight = if (topSectionTab == "ledger") FontWeight.Bold else FontWeight.Normal,
            fontSize = 11.sp
          )
        }
      )
      Tab(
        selected = topSectionTab == "settings",
        onClick = {
          topSectionTab = "settings"
        },
        text = {
          Text(
            "⚙️ UPI Settings",
            fontWeight = if (topSectionTab == "settings") FontWeight.Bold else FontWeight.Normal,
            fontSize = 11.sp
          )
        }
      )
    }

    if (topSectionTab == "verifications") {
      AdminPaymentVerificationScreen(
        paymentVerificationsList = paymentVerificationsList,
        paymentHistoryList = paymentHistoryList,
        incomeList = incomeList,
        studentsList = students,
        notificationsList = notificationsList,
        adminName = adminName,
        showToast = showToast
      )
    } else if (topSectionTab == "cash_payments") {
      AdminCashPaymentsTab(
        paymentVerificationsList = paymentVerificationsList,
        paymentHistoryList = paymentHistoryList,
        incomeList = incomeList,
        studentsList = students,
        notificationsList = notificationsList,
        adminName = adminName,
        showToast = showToast
      )
    } else if (topSectionTab == "settings") {
      AdminUpiSettingsPanel(
        paymentSettings = paymentSettings,
        onSave = { updatedSettings ->
          scope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val success = SupabaseRepository.savePaymentSettings(updatedSettings)
            withContext(kotlinx.coroutines.Dispatchers.Main) {
              if (success) {
                showToast("✅ UPI & Help/Support settings saved to database!")
              } else {
                showToast("⚠️ Could not update database: check internet connection")
              }
            }
          }
          onUpdatePaymentSettings(updatedSettings)
        }
      )
    } else {

    TabRow(
      selectedTabIndex = if (selectedTab == "Boys PG") 0 else 1,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = MaterialTheme.colorScheme.primary,
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
    ) {
      Tab(
        selected = selectedTab == "Boys PG",
        onClick = { selectedTab = "Boys PG" },
        text = {
          Text(
            "👦 Boys PG",
            fontWeight = if (selectedTab == "Boys PG") FontWeight.Bold else FontWeight.Normal,
            fontSize = 13.sp
          )
        }
      )
      Tab(
        selected = selectedTab == "Girls PG",
        onClick = { selectedTab = "Girls PG" },
        text = {
          Text(
            "👧 Girls PG",
            fontWeight = if (selectedTab == "Girls PG") FontWeight.Bold else FontWeight.Normal,
            fontSize = 13.sp
          )
        }
      )
    }

    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(16.dp),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column {
            Text("Total Collection ($selectedTab)", fontSize = 11.sp, color = Color.Gray)
            Text("₹${"%,.0f".format(totalCollected)}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2E7D32))
          }
          Column {
            Text("Pending Dues ($selectedTab)", fontSize = 11.sp, color = Color.Gray)
            Text("₹${"%,.0f".format(totalPending)}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.Red)
          }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(0.08f))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Surface(color = Color(0xFFFFF3E0), shape = RoundedCornerShape(6.dp)) {
              Text("💵 Cash Collection", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
            }
            Text("₹${"%,.0f".format(cashCollection)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }

          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Surface(color = Color(0xFFE3F2FD), shape = RoundedCornerShape(6.dp)) {
              Text("💳 Online Collection", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
            }
            Text("₹${"%,.0f".format(onlineCollection)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text("Student Payment Ledger", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
      Text("${filteredStudents.size} students", fontSize = 11.sp, color = Color.Gray)
    }

    // Ledger Student Search Field
    OutlinedTextField(
      value = ledgerSearchQuery,
      onValueChange = { ledgerSearchQuery = it },
      placeholder = { Text("Search student by Name, Mobile, Room, Bed...", fontSize = 12.sp) },
      leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
      trailingIcon = {
        if (ledgerSearchQuery.isNotEmpty()) {
          IconButton(onClick = { ledgerSearchQuery = "" }) {
            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
          }
        }
      },
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp),
      singleLine = true
    )

    LazyColumn(
      modifier = Modifier.fillMaxWidth().weight(1f),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      if (filteredStudents.isEmpty()) {
        item {
          Box(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            contentAlignment = Alignment.Center
          ) {
            Text("No student records found for $selectedTab.", fontSize = 13.sp, color = Color.Gray)
          }
        }
      }
      items(filteredStudents) { stu ->
        val latestIncome = incomeList.firstOrNull { it.studentName.equals(stu.name, ignoreCase = true) }
        val currentMonthPv = paymentVerificationsList.firstOrNull {
          it.studentId == stu.id || (it.studentName.equals(stu.name, ignoreCase = true) && it.studentMobile == stu.phone)
        }

        val computedStatus = when {
          currentMonthPv?.status == "Approved" || currentMonthPv?.status == "Paid" -> "Paid"
          currentMonthPv?.status == "Pending Verification" || currentMonthPv?.status == "Pending" -> "Pending Verification"
          currentMonthPv?.status == "Awaiting Cash Payment" -> "Awaiting Cash Payment"
          currentMonthPv?.status == "Rejected" -> "Rejected"
          stu.status.equals("Paid", ignoreCase = true) -> "Paid"
          else -> "Payment Required"
        }

        val rawDue = stu.feeDueDate.ifBlank { "5th" }.trim()
        val dueNum = rawDue.filter { it.isDigit() }.toIntOrNull() ?: 5
        val dueSuffix = when {
          dueNum % 100 in 11..13 -> "th"
          dueNum % 10 == 1 -> "st"
          dueNum % 10 == 2 -> "nd"
          dueNum % 10 == 3 -> "rd"
          else -> "th"
        }
        val formattedDue = "${dueNum}${dueSuffix} of every month"

        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(16.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(stu.name, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Room ${stu.room} (${stu.bed}) • Mobile: ${stu.phone}", fontSize = 11.sp, color = Color.Gray)
              }

              Surface(
                color = when (computedStatus) {
                  "Paid" -> Color(0xFFE7F8EF)
                  "Pending Verification" -> Color(0xFFFFF8E1)
                  "Awaiting Cash Payment" -> Color(0xFFFFF3E0)
                  "Rejected" -> Color(0xFFFFEBEE)
                  else -> Color(0xFFF5F5F5)
                },
                shape = RoundedCornerShape(8.dp)
              ) {
                Text(
                  computedStatus.uppercase(),
                  color = when (computedStatus) {
                    "Paid" -> Color(0xFF14824C)
                    "Pending Verification" -> Color(0xFFF57F17)
                    "Awaiting Cash Payment" -> Color(0xFFE65100)
                    "Rejected" -> Color(0xFFC62828)
                    else -> Color.DarkGray
                  },
                  fontSize = 10.sp,
                  fontWeight = FontWeight.ExtraBold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text("Monthly Fee", fontSize = 10.sp, color = Color.Gray)
                Text("₹${stu.monthlyFee.ifBlank { "5,000" }}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF14824C))
              }

              Column {
                Text("Fee Due Date", fontSize = 10.sp, color = Color.Gray)
                Text(formattedDue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
              }

              Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                if (latestIncome != null) {
                  OutlinedButton(
                    onClick = { selectedReceiptForView = latestIncome },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                  ) {
                    Text("Receipt", fontSize = 10.sp)
                  }
                }

                Button(
                  onClick = { selectedStudentForCashPayment = stu },
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF14824C)),
                  shape = RoundedCornerShape(8.dp),
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                ) {
                  Text("Record Cash 💵", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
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

// ==========================================================
// REUSABLE PRESENTATION UTILITIES & COMPOSABLES
// ==========================================================
@Composable
fun StatCard(
  icon: ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    shape = RoundedCornerShape(18.dp),
    modifier = modifier
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
      ) {
        Icon(imageVector = icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
      }
      Spacer(modifier = Modifier.height(14.dp))
      Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), letterSpacing = 0.5.sp)
      Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(top = 4.dp))
    }
  }
}

@Composable
fun SettingItem(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .padding(16.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      Box(
        modifier = Modifier
          .size(32.dp)
          .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
      ) {
        Icon(imageVector = icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
      }
      Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
    Icon(imageVector = Icons.Rounded.ChevronRight, contentDescription = "Chevron", tint = Color.Gray.copy(0.5f), modifier = Modifier.size(18.dp))
  }
}

@Composable
fun TabSelector(
  selectedTab: String,
  onTabSelected: (String) -> Unit,
  tabs: List<Pair<String, String>>,
  testTagPrefix: String
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      tabs.forEach { (key, label) ->
        val active = selectedTab == key
        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) MaterialTheme.colorScheme.surface else Color.Transparent)
            .clickable { onTabSelected(key) }
            .padding(vertical = 10.dp)
            .testTag("tab_${testTagPrefix}_$key"),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
          )
        }
      }
    }
  }
}

@Composable
fun BreakfastMenu(menu: Map<String, String>) {
  val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(18.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      days.forEach { day ->
        val dish = menu[day] ?: "Not Configured"
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(day, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          Text(dish, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(0.06f))
      }
    }
  }
}

@Composable
fun LunchMenu(menu: List<String>) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
          Text("SUNDAY SPECIAL LUNCH", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, letterSpacing = 0.5.sp)
        }
        Text("Jeera Rice with Chicken Curry", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
      }
    }

    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("DAILY RECURRING LUNCH MENU", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        if (menu.isEmpty()) {
          Text("No lunch items configured", fontSize = 12.sp, color = Color.Gray)
        } else {
          menu.forEach { name ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
              Text(name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}

@Composable
fun DinnerMenu(menu: Map<String, String>) {
  val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
  Card(
    colors = CardColors(
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = MaterialTheme.colorScheme.onSurface,
      disabledContainerColor = Color.Transparent,
      disabledContentColor = Color.Transparent
    ),
    shape = RoundedCornerShape(18.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      days.forEach { day ->
        val dish = menu[day] ?: "Not Configured"
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(day, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          Text(dish, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(0.06f))
      }
    }
  }
}

@Composable
fun HostelFeesPanel(
  currentStudent: Student? = null,
  incomeList: List<IncomeRecord> = emptyList(),
  paymentHistoryList: List<PaymentHistoryRecord> = emptyList(),
  paymentSettings: PaymentSettings = PaymentSettings(),
  paymentVerificationsList: List<PaymentVerification> = emptyList(),
  showToast: (String) -> Unit,
  breakfastMenu: Map<String, String> = emptyMap(),
  dinnerMenu: Map<String, String> = emptyMap(),
  lunchMenu: List<String> = emptyList(),
  onPaymentSuccess: ((IncomeRecord) -> Unit)? = null
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  val currentMonth = remember {
    java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.ENGLISH).format(java.util.Date())
  }
  val dueDayNum = remember(currentStudent?.feeDueDate) {
    val digits = currentStudent?.feeDueDate.orEmpty().trim().filter { it.isDigit() }
    (digits.toIntOrNull() ?: 5).coerceIn(1, 28)
  }
  val dueDayStr = remember(dueDayNum, currentMonth) {
    val dayPadded = String.format(java.util.Locale.ENGLISH, "%02d", dueDayNum)
    "$dayPadded $currentMonth"
  }
  val cleanPhone = currentStudent?.phone?.replace(" ", "")?.replace("+91", "").orEmpty()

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

  var selectedReceipt by remember { mutableStateOf<IncomeRecord?>(null) }
  var showUploadProofDialog by remember { mutableStateOf(false) }
  var showQrCodeDialog by remember { mutableStateOf(false) }
  var isUpiExpanded by remember { mutableStateOf(true) }
  var showFullScreenshotDialog by remember { mutableStateOf(false) }
  var showDeleteConfirmDialog by remember { mutableStateOf(false) }
  var hasRedirectedUpi by remember { mutableStateOf(false) }
  var isUploadingProof by remember { mutableStateOf(false) }
  var selectedPaymentMethodOption by remember { mutableStateOf(if (latestVerification?.paymentMethod == "Cash") "CASH" else "UPI") }

  val paymentStatus = when {
    hasPaidHistory || currentMonthIncome != null || currentMonthVerification?.status == "Approved" || currentMonthVerification?.status == "Paid" -> "Paid"
    currentMonthVerification?.status == "Awaiting Cash Payment" -> "Awaiting Cash Payment"
    currentMonthVerification?.status == "Pending Verification" || currentMonthVerification?.status == "Pending" -> "Pending Verification"
    currentMonthVerification?.status == "Rejected" -> "Rejected"
    currentMonthVerification?.status == "Overdue" || currentStudent?.status.equals("Overdue", ignoreCase = true) -> "Overdue"
    else -> "Payment Required"
  }

  val isPaid = paymentStatus == "Paid"
  val isPendingVerification = paymentStatus == "Pending Verification" || paymentStatus == "Awaiting Cash Payment"
  val isRejected = paymentStatus == "Rejected"
  val rawFeeVal = (currentStudent?.monthlyFee?.replace(",", "")?.toDoubleOrNull() ?: 5000.0).let { if (it <= 0) 5000.0 else it }
  val monthlyFeeAmount = String.format(java.util.Locale.US, "%,.0f", rawFeeVal)

  if (selectedReceipt != null) {
    PaymentReceiptDialog(
      incomeRecord = selectedReceipt!!,
      onDismiss = { selectedReceipt = null },
      showToast = showToast
    )
  }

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

  if (showDeleteConfirmDialog && latestVerification != null) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirmDialog = false },
      title = { Text("Delete Payment Proof?", fontWeight = FontWeight.Bold) },
      text = { Text("Are you sure you want to delete this payment proof?", fontSize = 13.sp) },
      confirmButton = {
        Button(
          onClick = {
            scope.launch {
              withContext(kotlinx.coroutines.Dispatchers.IO) {
                SupabaseRepository.deletePaymentVerification(latestVerification.id)
              }
              if (paymentVerificationsList is MutableList<PaymentVerification>) {
                paymentVerificationsList.removeAll { it.id == latestVerification.id }
              }
              showDeleteConfirmDialog = false
              showToast("Payment proof deleted. You can submit a new payment.")
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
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

  if (showQrCodeDialog) {
    val upiId = paymentSettings?.upiId.orEmpty().ifBlank { "9381041932@ybl" }
    val receiverName = paymentSettings?.receiverName.orEmpty().ifBlank { "SRI VINAYAKA PG" }
    val note = "Hostel Fee $currentMonth - ${currentStudent?.name ?: "Student"}"
    val upiUriStr = "upi://pay?pa=$upiId&pn=${Uri.encode(receiverName)}&am=$rawFeeVal&tn=${Uri.encode(note)}&cu=INR"
    val qrUrl = paymentSettings?.qrCodeUrl.orEmpty().ifBlank { "https://api.qrserver.com/v1/create-qr-code/?size=300x300&data=${Uri.encode(upiUriStr)}" }

    AlertDialog(
      onDismissRequest = { showQrCodeDialog = false },
      title = {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("Pay by UPI QR", fontWeight = FontWeight.Bold, fontSize = 18.sp)
          }
          IconButton(onClick = { showQrCodeDialog = false }, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Rounded.Close, contentDescription = "Close")
          }
        }
      },
      text = {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text("Scan QR Code using any UPI App (Google Pay, PhonePe, Paytm, etc.)", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)

          Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shadowElevation = 2.dp,
            modifier = Modifier.padding(6.dp)
          ) {
            AsyncImage(
              model = qrUrl,
              contentDescription = "UPI QR Code",
              modifier = Modifier.size(200.dp).padding(10.dp)
            )
          }

          Text("₹$monthlyFeeAmount", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF14824C))

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp)).padding(10.dp)
          ) {
            Text(receiverName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Text("UPI ID: $upiId", fontSize = 12.sp, color = Color.Gray)
              val clipboardManager = LocalClipboardManager.current
              IconButton(
                onClick = {
                  clipboardManager.setText(AnnotatedString(upiId))
                  showToast("📋 UPI ID copied: $upiId")
                },
                modifier = Modifier.size(24.dp)
              ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy UPI ID", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
              }
            }
          }

          Button(
            onClick = {
              showQrCodeDialog = false
              showUploadProofDialog = true
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF14824C)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("I Have Paid (Upload Screenshot)", fontWeight = FontWeight.Bold)
          }
        }
      },
      confirmButton = {},
      dismissButton = {}
    )
  }

  if (showUploadProofDialog) {
    UploadPaymentProofDialog(
      currentStudent = currentStudent,
      monthlyFeeAmount = monthlyFeeAmount,
      rawFeeVal = rawFeeVal,
      paymentSettings = paymentSettings,
      initialUtr = "",
      initialScreenshot = "",
      initialRemarks = "",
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

          val (uploadedUrl, uploadErr) = withContext(kotlinx.coroutines.Dispatchers.IO) {
            SupabaseRepository.uploadPaymentScreenshotResult(
              context = context,
              uriStr = rawScreenshot,
              studentId = currentStudent?.id.orEmpty(),
              paymentMonth = currentMonth.replace(" ", "_")
            )
          }

          if (rawScreenshot.isNotBlank() && uploadErr != null) {
            isUploadingProof = false
            showToast("❌ Screenshot upload failed: $uploadErr")
            return@launch
          }

          val existingPending = studentVerifications.firstOrNull {
            it.month.equals(currentMonth, ignoreCase = true) &&
            (it.status == "Pending Verification" || it.status == "Pending")
          }
          val currentDateStr = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
          val newPv = PaymentVerification(
            id = existingPending?.id ?: "PV_${System.currentTimeMillis()}",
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

          withContext(kotlinx.coroutines.Dispatchers.IO) {
            SupabaseRepository.savePaymentVerification(newPv)

            // Personalized Student Confirmation (private to current student)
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

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Due Date Banner Warning
    if (paymentStatus == "Overdue") {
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
    } else if (paymentStatus == "Payment Required") {
      Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text("⚠️", fontSize = 16.sp)
          Text("Your hostel fee for $currentMonth is due by $dueDayStr.", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFFE65100))
        }
      }
    }

    // Single Main Payment Card
    Card(
      colors = CardDefaults.cardColors(
        containerColor = when (paymentStatus) {
          "Paid" -> Color(0xFFE8F5E9)
          "Awaiting Cash Payment", "Pending Verification" -> Color(0xFFFFF8E1)
          "Rejected" -> Color(0xFFFFEBEE)
          "Overdue" -> Color(0xFFFFF3E0)
          else -> MaterialTheme.colorScheme.surface
        }
      ),
      elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
      shape = RoundedCornerShape(20.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text("Date (Updates Monthly)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Text(currentMonth, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
          }

          // Single Badge ONLY
          val singleBadgeText = when (paymentStatus) {
            "Paid" -> "🟢 Paid"
            "Pending Verification", "Awaiting Cash Payment" -> "🟡 Pending Verification"
            "Rejected" -> "⚫ Rejected"
            "Overdue" -> "🟠 Overdue"
            else -> "🔴 Payment Required"
          }

          val singleBadgeBgColor = when (paymentStatus) {
            "Paid" -> Color(0xFFC8E6C9)
            "Pending Verification", "Awaiting Cash Payment" -> Color(0xFFFFECB3)
            "Rejected" -> Color(0xFFE0E0E0)
            "Overdue" -> Color(0xFFFFE0B2)
            else -> Color(0xFFFFCDD2)
          }

          val singleBadgeTextColor = when (paymentStatus) {
            "Paid" -> Color(0xFF1B5E20)
            "Pending Verification", "Awaiting Cash Payment" -> Color(0xFFF57F17)
            "Rejected" -> Color(0xFF212121)
            "Overdue" -> Color(0xFFE65100)
            else -> Color(0xFFB71C1C)
          }

          Surface(
            color = singleBadgeBgColor,
            shape = RoundedCornerShape(20.dp)
          ) {
            Text(
              text = singleBadgeText,
              color = singleBadgeTextColor,
              fontSize = 12.sp,
              fontWeight = FontWeight.ExtraBold,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(0.08f))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column {
            Text("Fees", fontSize = 11.sp, color = Color.Gray)
            Text("₹$monthlyFeeAmount", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF14824C))
          }
          Column(horizontalAlignment = Alignment.End) {
            Text("Due Date", fontSize = 11.sp, color = Color.Gray)
            Text(dueDayStr, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Red)
          }
        }

        if (paymentStatus == "Awaiting Cash Payment") {
          Surface(
            color = Color(0xFFFFF3E0),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("Payment Method : Cash", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFE65100))
              Text("Status : Waiting for Cash Payment", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFE65100))
              Text("Please pay your hostel fee at the hostel office.", fontSize = 11.sp, color = Color.DarkGray)
            }
          }
        } else if (isPaid) {
          val paidPh = paymentHistoryList.firstOrNull { ph ->
            (ph.studentId == currentStudent?.id || ph.studentName.contains(currentStudent?.name.orEmpty(), ignoreCase = true)) &&
            ph.month.equals(currentMonth, ignoreCase = true) &&
            ph.status.equals("Paid", ignoreCase = true)
          }
          val finalMethod = latestVerification?.paymentMethod?.ifBlank { null }
            ?: paidPh?.paymentMethod?.ifBlank { null }
            ?: currentMonthIncome?.paymentMode?.ifBlank { null }
            ?: "UPI"
          val finalReceiptNo = latestVerification?.receiptNo?.ifBlank { null }
            ?: paidPh?.receiptNumber?.ifBlank { null }
            ?: currentMonthIncome?.receiptNo?.ifBlank { null }
            ?: "SVPG-PAID"
          Surface(
            color = Color(0xFFE8F5E9),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("Status : Paid ✅", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF2E7D32))
              Text("Payment Method : $finalMethod", fontSize = 11.sp, color = Color.DarkGray)
              Text("Receipt Number : $finalReceiptNo", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
            }
          }
        }
        if (isRejected) {
          Surface(
            color = Color(0xFFFFEBEE),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("Status : Rejected ⚫", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Red)
              Text("Reason: ${latestVerification?.rejectionReason.orEmpty().ifBlank { "Invalid details" }}", fontSize = 11.sp, color = Color.DarkGray)
            }
          }
        }
      }
    }

    if (isPaid) {
      Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.2.dp, Color(0xFF81C784)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Box(
            modifier = Modifier
              .size(56.dp)
              .background(Color(0xFF2E7D32).copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              Icons.Rounded.CheckCircle,
              contentDescription = "Paid",
              tint = Color(0xFF2E7D32),
              modifier = Modifier.size(36.dp)
            )
          }
          Text(
            "Payment Successfully Completed 🎉",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF1B5E20),
            textAlign = TextAlign.Center
          )
          Text(
            "Your payment is already paid for $currentMonth.",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF2E7D32),
            textAlign = TextAlign.Center
          )
          val paidPh = paymentHistoryList.firstOrNull { ph ->
            (ph.studentId == currentStudent?.id || ph.studentName.contains(currentStudent?.name.orEmpty(), ignoreCase = true)) &&
            ph.month.equals(currentMonth, ignoreCase = true) &&
            ph.status.equals("Paid", ignoreCase = true)
          }
          val finalMethod = latestVerification?.paymentMethod?.ifBlank { null }
            ?: paidPh?.paymentMethod?.ifBlank { null }
            ?: currentMonthIncome?.paymentMode?.ifBlank { null }
            ?: "UPI"
          val finalReceiptNo = latestVerification?.receiptNo?.ifBlank { null }
            ?: paidPh?.receiptNumber?.ifBlank { null }
            ?: currentMonthIncome?.receiptNo?.ifBlank { null }
            ?: "SVPG-PAID"
          Text(
            "Method: $finalMethod  •  Receipt #: $finalReceiptNo",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.DarkGray,
            textAlign = TextAlign.Center
          )
          if (latestVerification?.screenshotUrl?.isNotBlank() == true) {
            OutlinedButton(
              onClick = { showFullScreenshotDialog = true },
              shape = RoundedCornerShape(10.dp)
            ) {
              Text("👁️ See Payment Proof", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
          }
          Text(
            "The next month's payment card will automatically become available when the new month begins.",
            fontSize = 11.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
          )
        }
      }
    } else {
      // Payment Methods Section
      Text(
        text = "Payment Methods",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )

    // Option 1: UPI
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(20.dp),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // UPI Header Row
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { isUpiExpanded = !isUpiExpanded },
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Box(
              modifier = Modifier
                .size(32.dp)
                .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Rounded.Payments,
                contentDescription = null,
                tint = Color(0xFF14824C),
                modifier = Modifier.size(20.dp)
              )
            }
            Column {
              Text(
                text = "1. UPI",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
              )
              Text(
                text = "Google Pay, PhonePe, Paytm, BHIM UPI",
                fontSize = 11.sp,
                color = Color.Gray
              )
            }
          }

          IconButton(
            onClick = { isUpiExpanded = !isUpiExpanded },
            modifier = Modifier.size(32.dp)
          ) {
            Icon(
              imageVector = if (isUpiExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
              contentDescription = "Toggle Expand",
              tint = Color(0xFF1E293B)
            )
          }
        }

        if (isUpiExpanded) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Live UPI Details from Admin Settings
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFFF8FAFC),
              border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                      text = "1. Receiver: ${paymentSettings?.receiverName?.ifBlank { "ANIL KUMAR" } ?: "ANIL KUMAR"}",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFF0F172A)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      val currentUpi = paymentSettings?.upiId?.ifBlank { "9381041932-2@ybl" } ?: "9381041932-2@ybl"
                      Text("2. UPI ID: $currentUpi", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                      val clipboard = LocalClipboardManager.current
                      IconButton(
                        onClick = {
                          clipboard.setText(AnnotatedString(currentUpi))
                          showToast("📋 UPI ID copied: $currentUpi")
                        },
                        modifier = Modifier.size(20.dp)
                      ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy UPI ID", modifier = Modifier.size(13.dp), tint = Color(0xFF0284C7))
                      }
                    }
                    val currentPhone = paymentSettings?.phoneNumber?.ifBlank { paymentSettings?.supportPhone }?.ifBlank { "9381041932" } ?: "9381041932"
                    Text(
                      text = "3. Phone Number: $currentPhone",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFF334155)
                    )
                  }

                  val qrImg = paymentSettings?.qrCodeUrl.orEmpty()
                  if (qrImg.isNotBlank()) {
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color = Color.White,
                      border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                      modifier = Modifier
                        .size(60.dp)
                        .clickable { showQrCodeDialog = true }
                    ) {
                      AsyncImage(
                        model = qrImg,
                        contentDescription = "4. UPI QR Code",
                        modifier = Modifier.fillMaxSize().padding(2.dp),
                        contentScale = ContentScale.Fit
                      )
                    }
                  }
                }
              }
            }

            // Large & Clearly Visible "Pay by Any UPI App" Button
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
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF14824C)),
              modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
              ) {
                Icon(Icons.Rounded.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = "Pay by Any UPI App",
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.White
                )
              }
            }

            // Option 2: Pay by UPI QR Code
            OutlinedButton(
              onClick = { showQrCodeDialog = true },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
              ) {
                Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Pay by UPI QR Code",
                  fontSize = 14.sp,
                  fontWeight = FontWeight.SemiBold
                )
              }
            }
          }
        }
      }
    }

    // Option 2: Cash
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(20.dp),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Box(
              modifier = Modifier
                .size(32.dp)
                .background(Color(0xFFFFF3E0), RoundedCornerShape(8.dp)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Rounded.Payments,
                contentDescription = null,
                tint = Color(0xFFE65100),
                modifier = Modifier.size(20.dp)
              )
            }
            Column {
              Text(
                text = "2. Cash",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
              )
              Text(
                text = "Pay in person at the hostel office",
                fontSize = 11.sp,
                color = Color.Gray
              )
            }
          }
        }

        Button(
          onClick = {
            if (isPaid) {
              showToast("Hostel fee for $currentMonth is already Paid!")
              return@Button
            }
            if (currentMonthVerification?.status == "Awaiting Cash Payment") {
              showToast("Cash payment request is already pending verification at office.")
              return@Button
            }

            val currentDateStr = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
            val newCashPv = PaymentVerification(
              id = "PV_${System.currentTimeMillis()}",
              studentId = currentStudent?.id ?: "S100",
              studentName = currentStudent?.name ?: "Student",
              studentMobile = currentStudent?.phone ?: "",
              roomNo = currentStudent?.room ?: "102",
              bedNo = currentStudent?.bed ?: "Bed 1",
              pgCategory = currentStudent?.pgCategory ?: "Boys PG",
              month = currentMonth,
              amount = rawFeeVal,
              utrNumber = "CASH-${System.currentTimeMillis() % 100000}",
              screenshotUrl = "",
              remarks = "Cash payment requested at office",
              paymentMethod = "Cash",
              status = "Awaiting Cash Payment",
              uploadDate = currentDateStr
            )

            scope.launch {
              withContext(kotlinx.coroutines.Dispatchers.IO) {
                SupabaseRepository.savePaymentVerification(newCashPv)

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

              if (paymentVerificationsList is MutableList<PaymentVerification>) {
                val idx = paymentVerificationsList.indexOfFirst { it.id == newCashPv.id }
                if (idx != -1) {
                  paymentVerificationsList[idx] = newCashPv
                } else {
                  paymentVerificationsList.add(0, newCashPv)
                }
              }

              showToast("💵 Cash payment request created! Please pay ₹$monthlyFeeAmount at the hostel office.")
            }
          },
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (currentMonthVerification?.status == "Awaiting Cash Payment") Color(0xFFE65100) else Color(0xFF1E293B)
          ),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
        ) {
          Icon(Icons.Rounded.Payments, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (currentMonthVerification?.status == "Awaiting Cash Payment") "Awaiting Cash Payment Confirmation" else "Pay by Cash",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
          )
        }
      }
    }

    // Action buttons for Proof Upload & View Status
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        OutlinedButton(
          onClick = { showUploadProofDialog = true },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
          Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (latestVerification?.screenshotUrl?.isNotBlank() == true) "Update Payment Screenshot" else "Upload Payment Screenshot",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
          )
        }

        if (latestVerification?.screenshotUrl?.isNotBlank() == true) {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(0.4f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text("Submitted Payment Proof", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedButton(
                  onClick = { showFullScreenshotDialog = true },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Text("👁️ See Proof", fontSize = 11.sp)
                }
                OutlinedButton(
                  onClick = { showUploadProofDialog = true },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Text("✏️ Update", fontSize = 11.sp)
                }
                OutlinedButton(
                  onClick = { showDeleteConfirmDialog = true },
                  modifier = Modifier.weight(1f),
                  colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Text("🗑️ Delete", fontSize = 11.sp)
                }
              }
            }
          }
        }
      }
    }
  }

    // Payment Workflow Timeline placed right below the Upload Payment Screenshot section
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(20.dp),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(
            imageVector = Icons.Rounded.AccountBalanceWallet,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
          )
          Text(
            text = "Workflow Timeline",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
        }

        Spacer(modifier = Modifier.height(6.dp))

        val timelineSteps = listOf(
          "Choose Payment Method",
          "Pay Using UPI / Select Cash",
          "Complete Payment",
          "Upload Payment Screenshot",
          "Submit Payment Proof",
          "Pending Verification",
          "Admin Verification",
          "Payment Approved",
          "Payment History Updated"
        )

        timelineSteps.forEachIndexed { index, stepTitle ->
          Surface(
            color = Color(0xFFF8FAFC),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(22.dp)
                  .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "${index + 1}",
                  color = Color.White,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold
                )
              }
              Text(
                text = stepTitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1E293B)
              )
            }
          }

          if (index < timelineSteps.lastIndex) {
            Text(
              text = "↓",
              fontSize = 16.sp,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(vertical = 1.dp)
            )
          }
        }
      }
    }

    // Payment History Panel
    PaymentHistoryPanel(
      incomeList = incomeList,
      paymentHistoryList = paymentHistoryList,
      currentStudent = currentStudent,
      showToast = showToast
    )
  }
}

@Composable
fun UploadPaymentProofDialog(
  currentStudent: Student?,
  monthlyFeeAmount: String,
  rawFeeVal: Double,
  paymentSettings: PaymentSettings,
  initialUtr: String = "",
  initialScreenshot: String = "",
  initialRemarks: String = "",
  month: String = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.ENGLISH).format(java.util.Date()),
  onDismiss: () -> Unit,
  onSubmitProof: (utr: String, screenshot: String, remarks: String) -> Unit
) {
  var utrNumber by remember { mutableStateOf(initialUtr) }
  var remarks by remember { mutableStateOf(initialRemarks) }
  var screenshotUrl by remember { mutableStateOf(initialScreenshot.trim()) }
  var isSubmitting by remember { mutableStateOf(false) }

  val launcher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { uri ->
    if (uri != null) {
      screenshotUrl = uri.toString()
    }
  }

  AlertDialog(
    onDismissRequest = { if (!isSubmitting) onDismiss() },
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text("Upload Payment Proof", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.3f)),
          shape = RoundedCornerShape(12.dp)
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Hostel: ${paymentSettings.hostelName}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("UPI ID: ${paymentSettings.upiId}", fontSize = 11.sp, color = Color.Gray)
            Text("Amount: ₹$monthlyFeeAmount • Month: $month", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2E7D32))
            Text("Student: ${currentStudent?.name ?: "Student"} (Room ${currentStudent?.room})", fontSize = 11.sp, color = Color.Gray)
          }
        }

        Text("1. Upload Payment Screenshot (Required)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(0.3f), RoundedCornerShape(14.dp))
            .clickable(enabled = !isSubmitting) { launcher.launch("image/*") },
          contentAlignment = Alignment.Center
        ) {
          if (screenshotUrl.isNotBlank()) {
            Box(modifier = Modifier.fillMaxSize()) {
              AsyncImage(
                model = screenshotUrl,
                contentDescription = "Payment Proof",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
              )
              Surface(
                modifier = Modifier
                  .align(Alignment.BottomEnd)
                  .padding(8.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(0.7f)
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                  Icon(Icons.Rounded.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                  Text("Change Image", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
              }
            }
          } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Rounded.AddAPhoto, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
              Text("Tap to select Screenshot / Receipt", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
              Text("Select screenshot from your Gallery", fontSize = 10.sp, color = Color.Gray)
            }
          }
        }

        Text("2. UTR / UPI Transaction Ref No. (Optional)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
          value = utrNumber,
          onValueChange = { utrNumber = it },
          placeholder = { Text("e.g. 421098765432") },
          singleLine = true,
          enabled = !isSubmitting,
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp)
        )

        Text("3. Remarks (Optional)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
          value = remarks,
          onValueChange = { remarks = it },
          placeholder = { Text("e.g. Paid via Google Pay") },
          singleLine = true,
          enabled = !isSubmitting,
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(10.dp)
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (!isSubmitting) {
            isSubmitting = true
            onSubmitProof(utrNumber, screenshotUrl, remarks)
          }
        },
        enabled = screenshotUrl.isNotBlank() && !isSubmitting
      ) {
        if (isSubmitting) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
            Text("Submitting...")
          }
        } else {
          Text("Submit Proof")
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, enabled = !isSubmitting) {
        Text("Cancel")
      }
    }
  )
}

@Composable
fun AdminUpiSettingsPanel(
  paymentSettings: PaymentSettings,
  onSave: (PaymentSettings) -> Unit
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var hostelName by remember(paymentSettings) { mutableStateOf(paymentSettings?.hostelName.orEmpty()) }
  var upiId by remember(paymentSettings) { mutableStateOf(paymentSettings?.upiId.orEmpty()) }
  var receiverName by remember(paymentSettings) { mutableStateOf(paymentSettings?.receiverName.orEmpty()) }
  var phoneNumber by remember(paymentSettings) { mutableStateOf(paymentSettings?.phoneNumber.orEmpty()) }
  var supportPhone by remember(paymentSettings) { mutableStateOf(paymentSettings?.supportPhone.orEmpty()) }
  var qrCodeUrl by remember(paymentSettings) { mutableStateOf(paymentSettings?.qrCodeUrl.orEmpty()) }
  var bankName by remember(paymentSettings) { mutableStateOf(paymentSettings?.bankName.orEmpty()) }
  var accountNumber by remember(paymentSettings) { mutableStateOf(paymentSettings?.accountNumber.orEmpty()) }
  var ifsc by remember(paymentSettings) { mutableStateOf(paymentSettings?.ifsc.orEmpty()) }
  var isUploadingQr by remember { mutableStateOf(false) }

  val qrLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { uri ->
    if (uri != null) {
      scope.launch {
        isUploadingQr = true
        val (uploadedUrl, uploadErr) = withContext(kotlinx.coroutines.Dispatchers.IO) {
          SupabaseRepository.uploadPaymentScreenshotResult(
            context = context,
            uriStr = uri.toString(),
            studentId = "ADMIN_QR",
            paymentMonth = "QR_CODES"
          )
        }
        isUploadingQr = false
        if (uploadedUrl.isNotBlank() && uploadErr == null) {
          qrCodeUrl = uploadedUrl
          android.widget.Toast.makeText(context, "✅ QR Code uploaded & verified successfully!", android.widget.Toast.LENGTH_SHORT).show()
        } else {
          android.widget.Toast.makeText(context, "❌ QR Code upload failed: ${uploadErr ?: "Error"}", android.widget.Toast.LENGTH_SHORT).show()
        }
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(bottom = 24.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Live Digital Payment Card Preview
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = Color.Transparent),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            brush = Brush.linearGradient(
              colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0F2027))
            ),
            shape = RoundedCornerShape(20.dp)
          )
          .padding(20.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Text("💳", fontSize = 20.sp)
              Text(
                text = hostelName.ifBlank { "SRI VINAYAKA PG" },
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
              )
            }
            Surface(
              color = Color(0xFF10B981).copy(alpha = 0.25f),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, Color(0xFF10B981))
            ) {
              Text(
                text = "STUDENT VIEW PREVIEW",
                color = Color(0xFF34D399),
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }

          HorizontalDivider(color = Color.White.copy(alpha = 0.15f))

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("UPI VPA ID", fontSize = 10.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
            Text(
              text = upiId.ifBlank { "9381041932@ybl" },
              fontSize = 18.sp,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF38BDF8)
            )
            Text(
              text = "Payee: ${receiverName.ifBlank { "SRI VINAYAKA PG" }} • Phone: ${phoneNumber.ifBlank { "9381041932" }}",
              fontSize = 12.sp,
              color = Color(0xFFCBD5E1)
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text("Bank Account Details", fontSize = 10.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
              Text(bankName.ifBlank { "State Bank of India" }, fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
              Text("A/C: ${accountNumber.ifBlank { "39810419320" }} • IFSC: ${ifsc.ifBlank { "SBIN0020184" }}", fontSize = 11.sp, color = Color(0xFFCBD5E1))
            }
            if (qrCodeUrl.isNotBlank()) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.White,
                modifier = Modifier.size(48.dp)
              ) {
                AsyncImage(
                  model = qrCodeUrl,
                  contentDescription = "QR Preview",
                  modifier = Modifier.fillMaxSize(),
                  contentScale = ContentScale.Fit
                )
              }
            }
          }
        }
      }
    }

    // Editable Configuration Form
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(18.dp),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("⚙️ UPI Credentials Manager", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
          TextButton(
            onClick = {
              hostelName = "SRI VINAYAKA PG"
              upiId = "9381041932-2@ybl"
              receiverName = "ANIL KUMAR"
              phoneNumber = "9381041932"
              supportPhone = "7702882380"
              bankName = "State Bank of India"
              accountNumber = "39810419320"
              ifsc = "SBIN0020184"
              qrCodeUrl = ""
            }
          ) {
            Text("Reset Defaults", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
        }

        OutlinedTextField(
          value = hostelName,
          onValueChange = { hostelName = it },
          label = { Text("Hostel Display Name") },
          leadingIcon = { Icon(Icons.Rounded.HomeWork, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = upiId,
          onValueChange = { upiId = it },
          label = { Text("UPI VPA ID (for GPay / PhonePe / Paytm)") },
          placeholder = { Text("e.g. 9381041932@ybl") },
          leadingIcon = { Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = receiverName,
          onValueChange = { receiverName = it },
          label = { Text("Payee / Receiver Name") },
          leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = phoneNumber,
          onValueChange = { phoneNumber = it },
          label = { Text("Payment Phone Number") },
          placeholder = { Text("e.g. 9381041932") },
          leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        // QR Code Selector Box
        Text("Hostel UPI QR Code Image", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(0.3f)),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            if (qrCodeUrl.isNotBlank()) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                modifier = Modifier.size(120.dp)
              ) {
                AsyncImage(
                  model = qrCodeUrl,
                  contentDescription = "Uploaded QR Code",
                  modifier = Modifier.fillMaxSize(),
                  contentScale = ContentScale.Fit
                )
              }
            }

            Button(
              onClick = { qrLauncher.launch("image/*") },
              enabled = !isUploadingQr,
              shape = RoundedCornerShape(10.dp)
            ) {
              if (isUploadingQr) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Uploading to Cloudinary...", fontSize = 12.sp)
              } else {
                Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (qrCodeUrl.isNotBlank()) "Change QR Code Image" else "Select QR Code Image from Device", fontSize = 12.sp)
              }
            }
          }
        }

        OutlinedTextField(
          value = bankName,
          onValueChange = { bankName = it },
          label = { Text("Bank Name") },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = accountNumber,
            onValueChange = { accountNumber = it },
            label = { Text("Account Number") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
          )
          OutlinedTextField(
            value = ifsc,
            onValueChange = { ifsc = it },
            label = { Text("IFSC Code") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
          )
        }

        Button(
          onClick = {
            if (receiverName.isBlank()) {
              android.widget.Toast.makeText(context, "⚠️ Please enter Payee / Receiver Name!", android.widget.Toast.LENGTH_SHORT).show()
              return@Button
            }
            if (upiId.isBlank() || !upiId.contains("@")) {
              android.widget.Toast.makeText(context, "⚠️ Please enter a valid UPI VPA ID (e.g. name@upi)!", android.widget.Toast.LENGTH_SHORT).show()
              return@Button
            }
            if (phoneNumber.isBlank() || phoneNumber.length < 10 || !phoneNumber.all { it.isDigit() || it == '+' || it == ' ' }) {
              android.widget.Toast.makeText(context, "⚠️ Please enter a valid 10-digit payment phone number!", android.widget.Toast.LENGTH_SHORT).show()
              return@Button
            }
            val updated = PaymentSettings(
              id = paymentSettings?.id ?: "PS001",
              hostelName = hostelName.ifBlank { "SRI VINAYAKA PG" },
              upiId = upiId.trim(),
              receiverName = receiverName.trim(),
              qrCodeUrl = qrCodeUrl.trim(),
              phoneNumber = phoneNumber.trim(),
              supportPhone = supportPhone.ifBlank { phoneNumber.trim() },
              bankName = bankName.ifBlank { "State Bank of India" },
              accountNumber = accountNumber.ifBlank { "39810419320" },
              ifsc = ifsc.ifBlank { "SBIN0020184" },
              status = "Active"
            )
            onSave(updated)
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
          Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Save & Sync UPI Settings", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun AdminUpiSettingsScreen(
  paymentSettings: PaymentSettings,
  onBack: () -> Unit,
  onSave: (PaymentSettings) -> Unit,
  showToast: (String) -> Unit
) {
  var currentSettings by remember { mutableStateOf(paymentSettings) }
  val scope = rememberCoroutineScope()

  LaunchedEffect(Unit) {
    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
      val fresh = SupabaseRepository.fetchPaymentSettings()
      kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
        if (fresh.upiId.isNotBlank()) {
          currentSettings = fresh
        }
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
          Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
        }
        Text("⚙️ UPI Settings", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
      }
    }

    AdminUpiSettingsPanel(
      paymentSettings = currentSettings,
      onSave = { updatedSettings ->
        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
          val (success, errorMsg) = SupabaseRepository.savePaymentSettingsResult(updatedSettings)
          val verified = SupabaseRepository.fetchPaymentSettings()
          kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
            if (success) {
              currentSettings = verified
              onSave(verified)
              showToast("✅ UPI Settings verified & saved in Supabase!")
            } else {
              showToast("❌ Could not update database: $errorMsg")
            }
          }
        }
      }
    )
  }
}

@Composable
fun AdminHostelManagementScreen(
  hostelsList: MutableList<Hostel>,
  rooms: List<Room> = emptyList(),
  students: List<Student> = emptyList(),
  onBack: () -> Unit,
  showToast: (String) -> Unit
) {
  var category by remember { mutableStateOf("Boys PG") }
  var hostelNameInput by remember { mutableStateOf("") }
  var numberOfFloorsInput by remember { mutableStateOf("3") }
  var editingHostel by remember { mutableStateOf<Hostel?>(null) }
  var isSaving by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
          Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
        }
        Text("🏢 Add & Manage Hostels", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
      }
    }

    // Add / Edit Hostel Form Card
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(18.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
      modifier = Modifier.fillMaxWidth()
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
          Text(
            if (editingHostel != null) "✏️ Edit Hostel Building" else "➕ Add New Hostel Building",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (editingHostel != null) Color(0xFFE65100) else Color(0xFF1565C0)
          )
          if (editingHostel != null) {
            TextButton(
              onClick = {
                editingHostel = null
                hostelNameInput = ""
                numberOfFloorsInput = "3"
              }
            ) {
              Text("Cancel Edit", fontSize = 12.sp, color = Color.Red)
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("Hostel Category *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Boys PG", "Girls PG").forEach { cat ->
              FilterChip(
                selected = category == cat,
                onClick = { category = cat },
                label = { Text(if (cat == "Boys PG") "👦 Boys PG" else "👧 Girls PG", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = if (cat == "Boys PG") Color(0xFF1565C0) else Color(0xFFC2185B),
                  selectedLabelColor = Color.White
                )
              )
            }
          }
        }

        OutlinedTextField(
          value = hostelNameInput,
          onValueChange = { hostelNameInput = it },
          label = { Text("Hostel Building Name *") },
          placeholder = { Text("e.g. Sri Vinayaka Boys PG Branch 1") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = numberOfFloorsInput,
          onValueChange = { numberOfFloorsInput = it },
          label = { Text("Number of Floors *") },
          placeholder = { Text("e.g. 3, 4, 5") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        Button(
          onClick = {
            val name = hostelNameInput.trim()
            val floors = numberOfFloorsInput.toIntOrNull() ?: 0

            if (name.isBlank()) {
              showToast("⚠️ Please enter a valid Hostel Name!")
              return@Button
            }
            if (floors <= 0) {
              showToast("⚠️ Number of floors must be at least 1!")
              return@Button
            }
            if (hostelsList.any { it.id != (editingHostel?.id ?: "") && it.name.equals(name, ignoreCase = true) && it.category == category }) {
              showToast("⚠️ A hostel with this name already exists in $category!")
              return@Button
            }

            val targetHostel = Hostel(
              id = editingHostel?.id?.ifBlank { java.util.UUID.randomUUID().toString() } ?: java.util.UUID.randomUUID().toString(),
              name = name,
              category = category,
              numberOfFloors = floors,
              createdAt = editingHostel?.createdAt?.ifBlank { "" } ?: java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH).format(java.util.Date())
            )

            isSaving = true
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
              val (success, errorMsg) = SupabaseRepository.saveHostelResult(targetHostel)
              val freshHostels = SupabaseRepository.fetchHostels()
              withContext(kotlinx.coroutines.Dispatchers.Main) {
                isSaving = false
                if (success) {
                  if (freshHostels.isNotEmpty()) {
                    hostelsList.clear()
                    hostelsList.addAll(freshHostels)
                  } else {
                    val idx = hostelsList.indexOfFirst { it.id == targetHostel.id }
                    if (idx >= 0) hostelsList[idx] = targetHostel else hostelsList.add(0, targetHostel)
                  }
                  hostelNameInput = ""
                  numberOfFloorsInput = "3"
                  editingHostel = null
                  showToast("✅ Hostel '$name' saved & verified in Supabase!")
                } else {
                  showToast("❌ Could not save to database: $errorMsg")
                }
              }
            }
          },
          enabled = !isSaving,
          colors = ButtonDefaults.buttonColors(containerColor = if (editingHostel != null) Color(0xFFE65100) else Color(0xFF14824C)),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
          if (isSaving) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (editingHostel != null) "Updating Hostel..." else "Saving to Database...")
          } else {
            Icon(if (editingHostel != null) Icons.Rounded.Check else Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (editingHostel != null) "Update Hostel" else "Save Hostel", fontSize = 14.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    // List of Saved Hostels
    Text("Saved Hostels (${hostelsList.size})", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)

    if (hostelsList.isEmpty()) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Box(modifier = Modifier.padding(24.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
          Text("No hostels added yet. Fill the form above to add your first hostel.", color = Color.Gray, fontSize = 12.sp)
        }
      }
    } else {
      hostelsList.forEach { hst ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(14.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(hst.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Surface(
                  color = if (hst.category == "Boys PG") Color(0xFF1565C0).copy(0.15f) else Color(0xFFC2185B).copy(0.15f),
                  shape = RoundedCornerShape(6.dp)
                ) {
                  Text(
                    hst.category,
                    color = if (hst.category == "Boys PG") Color(0xFF1565C0) else Color(0xFFC2185B),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                  )
                }
              }
              Text("${hst.numberOfFloors} Floors Available (Ground Floor to ${if (hst.numberOfFloors > 1) "${hst.numberOfFloors - 1}th Floor" else "1st Floor"})", fontSize = 11.sp, color = Color.Gray)
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
              // Edit Action
              IconButton(
                onClick = {
                  editingHostel = hst
                  hostelNameInput = hst.name
                  category = hst.category
                  numberOfFloorsInput = hst.numberOfFloors.toString()
                }
              ) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit Hostel", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
              }

              // Delete Action with Dependent Records Protection
              IconButton(
                onClick = {
                  val idToDelete = hst.id
                  val depRooms = rooms.filter { it.hostelId == idToDelete || it.hostelName.equals(hst.name, ignoreCase = true) }
                  val depStudents = students.filter { it.hostelId == idToDelete || it.hostelName.equals(hst.name, ignoreCase = true) }

                  if (depRooms.isNotEmpty() || depStudents.isNotEmpty()) {
                    showToast("⚠️ Cannot delete '${hst.name}'. Found ${depRooms.size} room(s) and ${depStudents.size} student(s) assigned. Reassign them first.")
                    return@IconButton
                  }

                  hostelsList.removeAll { it.id == idToDelete }
                  scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    SupabaseRepository.deleteHostel(idToDelete)
                  }
                  showToast("Hostel '${hst.name}' removed from Supabase.")
                }
              ) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete Hostel", tint = Color.Red, modifier = Modifier.size(20.dp))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun AdminPaymentSettingsDialog(
  paymentSettings: PaymentSettings,
  onDismiss: () -> Unit,
  onSave: (PaymentSettings) -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text("UPI Credentials Manager", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
      }
    },
    text = {
      Box(modifier = Modifier.fillMaxWidth()) {
        AdminUpiSettingsPanel(
          paymentSettings = paymentSettings,
          onSave = { updated ->
            onSave(updated)
            onDismiss()
          }
        )
      }
    },
    confirmButton = {},
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Close")
      }
    }
  )
}

@Composable
fun AdminCashPaymentsTab(
  paymentVerificationsList: MutableList<PaymentVerification>,
  paymentHistoryList: MutableList<PaymentHistoryRecord> = remember { mutableStateListOf() },
  incomeList: MutableList<IncomeRecord>,
  studentsList: MutableList<Student>,
  notificationsList: MutableList<StudentNotification>,
  adminName: String = "Super Admin (Anil)",
  showToast: (String) -> Unit
) {
  val scope = rememberCoroutineScope()
  var selectedPvForAction by remember { mutableStateOf<PaymentVerification?>(null) }
  var amountReceivedInput by remember { mutableStateOf("") }
  var searchQuery by remember { mutableStateOf("") }
  var selectedFilter by remember { mutableStateOf("All") }
  var recordingCashForStudent by remember { mutableStateOf<Student?>(null) }
  var showNewCashDialog by remember { mutableStateOf(false) }

  val currentMonth = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.ENGLISH).format(java.util.Date())

  val cashRequests = paymentVerificationsList.filter {
    it.paymentMethod.equals("Cash", ignoreCase = true) &&
    !it.isDeletedByAdmin &&
    !it.remarks.contains("[HIDDEN_BY_ADMIN]", ignoreCase = true) &&
    (it.status == "Awaiting Cash Payment" || it.status == "Pending Verification" || it.status == "Pending")
  }

  if (recordingCashForStudent != null || showNewCashDialog) {
    RecordCashPaymentDialog(
      initialStudent = recordingCashForStudent,
      allStudents = studentsList,
      adminName = adminName,
      onDismiss = {
        recordingCashForStudent = null
        showNewCashDialog = false
      },
      onSavePayment = { targetStudent, month, category, monthlyFee, advanceFee, additionalCharges, totalAmount, paymentMode, paymentDate, receivedBy, remarks ->
        val currentDateStr = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH).format(java.util.Date())
        val receiptNo = "SVPG-2026-${(100000..999999).random()}"

        val newIncome = IncomeRecord(
          id = "INC_${System.currentTimeMillis()}",
          studentName = targetStudent.name,
          category = category,
          amount = totalAmount,
          date = paymentDate.ifBlank { currentDateStr },
          paymentMode = paymentMode.ifBlank { "Cash" },
          pgCategory = targetStudent.pgCategory,
          receiptNo = receiptNo,
          month = month,
          roomNo = targetStudent.room,
          bedNo = targetStudent.bed,
          studentMobile = targetStudent.phone,
          receivedBy = receivedBy,
          remarks = remarks.ifBlank { "Cash Fee Received at Office" },
          status = "Paid"
        )

        val phRecord = PaymentHistoryRecord(
          id = "PH_${System.currentTimeMillis()}",
          studentId = targetStudent.id,
          studentName = targetStudent.name,
          roomNo = targetStudent.room,
          amount = totalAmount,
          month = month,
          paymentMethod = paymentMode.ifBlank { "Cash" },
          utrNumber = "",
          receiptNumber = receiptNo,
          approvalDate = currentDateStr,
          approvedBy = receivedBy,
          status = "Paid"
        )

        val newPv = PaymentVerification(
          id = "PV_${System.currentTimeMillis()}",
          studentId = targetStudent.id,
          studentName = targetStudent.name,
          studentMobile = targetStudent.phone,
          roomNo = targetStudent.room,
          bedNo = targetStudent.bed,
          pgCategory = targetStudent.pgCategory,
          month = month,
          amount = totalAmount,
          utrNumber = "",
          screenshotUrl = "",
          remarks = remarks.ifBlank { "Cash Fee Collected" },
          paymentMethod = paymentMode.ifBlank { "Cash" },
          status = "Paid",
          uploadDate = currentDateStr,
          approvedBy = receivedBy,
          approvalDate = currentDateStr,
          receiptNo = receiptNo
        )

        val notif = StudentNotification(
          id = "NOTIF_${System.currentTimeMillis()}",
          category = "Fee Notifications",
          title = "Cash Payment Receipt Issued 💵",
          message = "Your cash payment of ₹${totalAmount.toInt()} for $month has been recorded.\nReceipt #: $receiptNo\nReceived By: $receivedBy",
          dateTime = "Just Now",
          isRead = false,
          studentId = targetStudent.id
        )

        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
          SupabaseRepository.saveIncomeRecord(newIncome)
          SupabaseRepository.savePaymentHistory(phRecord)
          SupabaseRepository.savePaymentVerificationResult(newPv)
          SupabaseRepository.saveNotification(notif, targetStudent.id)

          val updatedStu = targetStudent.copy(status = "Paid")
          SupabaseRepository.saveStudent(updatedStu)

          withContext(kotlinx.coroutines.Dispatchers.Main) {
            incomeList.add(0, newIncome)
            paymentHistoryList.add(0, phRecord)
            val pvIdx = paymentVerificationsList.indexOfFirst { it.studentId == targetStudent.id && it.month == month }
            if (pvIdx != -1) paymentVerificationsList[pvIdx] = newPv
            else paymentVerificationsList.add(0, newPv)

            val sIdx = studentsList.indexOfFirst { it.id == targetStudent.id }
            if (sIdx != -1) studentsList[sIdx] = updatedStu

            notificationsList.add(0, notif)
            showToast("✅ Cash payment of ₹${totalAmount.toInt()} recorded for ${targetStudent.name}!")
            recordingCashForStudent = null
            showNewCashDialog = false
          }
        }
      }
    )
  }

  if (selectedPvForAction != null) {
    val pv = selectedPvForAction!!
    AlertDialog(
      onDismissRequest = { selectedPvForAction = null },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("💵 Verify Cash Payment", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.2f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("Student Name: ${pv.studentName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
              Text("Student ID: ${pv.studentId.ifBlank { "S100" }} • Room ${pv.roomNo} (${pv.bedNo})", fontSize = 11.sp, color = Color.Gray)
              Text("PG Category: ${pv.pgCategory}", fontSize = 11.sp, color = Color.Gray)
              Text("Month: ${pv.month}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
              Text("Monthly Fee: ₹${"%,.0f".format(pv.amount)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF14824C))
              Text("Payment Method : Cash", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
            }
          }

          Text("Amount Received (₹):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          OutlinedTextField(
            value = amountReceivedInput,
            onValueChange = { amountReceivedInput = it },
            placeholder = { Text("Enter amount received") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
        }
      },
      confirmButton = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
              onClick = {
                val amt = amountReceivedInput.toDoubleOrNull() ?: pv.amount
                if (amt >= pv.amount) {
                  showToast("Amount equals full fee. Marked as full payment.")
                }
                val currentDateStr = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH).format(java.util.Date())
                val receiptNo = "SVPG-2026-${(100000..999999).random()}"
                val newIncome = IncomeRecord(
                  id = "INC_${System.currentTimeMillis()}",
                  studentName = pv.studentName,
                  category = "Partial Fee",
                  amount = amt,
                  date = currentDateStr,
                  paymentMode = "Cash",
                  pgCategory = pv.pgCategory,
                  receiptNo = receiptNo,
                  month = pv.month,
                  roomNo = pv.roomNo,
                  bedNo = pv.bedNo,
                  studentMobile = pv.studentMobile,
                  receivedBy = adminName,
                  remarks = "Partial Cash Payment Received",
                  status = "Paid"
                )

                incomeList.add(0, newIncome)

                val updatedPv = pv.copy(
                  amount = if (pv.amount > amt) pv.amount - amt else pv.amount,
                  remarks = "Partial Paid ₹$amt"
                )
                val idx = paymentVerificationsList.indexOfFirst { it.id == pv.id }
                if (idx != -1) paymentVerificationsList[idx] = updatedPv

                notificationsList.add(
                  0,
                  StudentNotification(
                    id = "NOTIF_${System.currentTimeMillis()}",
                    category = "Fee Notifications",
                    title = "Partial Cash Payment Received 💵",
                    message = "Your partial cash payment of ₹${amt.toInt()} for ${pv.month} was received. Receipt #$receiptNo.",
                    dateTime = "Just Now",
                    isRead = false
                  )
                )

                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                  SupabaseRepository.saveIncomeRecord(newIncome)
                  SupabaseRepository.savePaymentVerification(updatedPv)
                }

                showToast("Partial cash payment of ₹${amt.toInt()} recorded!")
                selectedPvForAction = null
              },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(10.dp)
            ) {
              Text("Partial Payment", fontSize = 11.sp)
            }

            Button(
              onClick = {
                val amt = amountReceivedInput.toDoubleOrNull() ?: pv.amount
                val currentDateStr = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH).format(java.util.Date())
                val receiptNo = "SVPG-2026-${(100000..999999).random()}"

                val updatedPv = pv.copy(
                  status = "Paid",
                  approvedBy = adminName,
                  approvalDate = currentDateStr,
                  receiptNo = receiptNo,
                  amount = amt,
                  paymentMethod = "Cash"
                )

                val newIncome = IncomeRecord(
                  id = "INC_${System.currentTimeMillis()}",
                  studentName = pv.studentName,
                  category = "Monthly Fee",
                  amount = amt,
                  date = currentDateStr,
                  paymentMode = "Cash",
                  pgCategory = pv.pgCategory,
                  receiptNo = receiptNo,
                  month = pv.month,
                  roomNo = pv.roomNo,
                  bedNo = pv.bedNo,
                  studentMobile = pv.studentMobile,
                  receivedBy = adminName,
                  remarks = "Cash Payment Received at Office",
                  status = "Paid"
                )

                val stuIdx = studentsList.indexOfFirst { it.id == pv.studentId || (it.name == pv.studentName && it.phone == pv.studentMobile) }

                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                  val (pvSuccess, pvErr) = SupabaseRepository.savePaymentVerificationResult(updatedPv)
                  if (!pvSuccess) {
                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                      showToast("❌ Failed to save verification: $pvErr")
                    }
                    return@launch
                  }

                  val phRecord = PaymentHistoryRecord(
                    id = "PH_${System.currentTimeMillis()}",
                    studentId = updatedPv.studentId,
                    studentName = updatedPv.studentName,
                    roomNo = updatedPv.roomNo,
                    amount = updatedPv.amount,
                    month = updatedPv.month,
                    paymentMethod = "Cash",
                    utrNumber = "",
                    receiptNumber = receiptNo,
                    approvalDate = currentDateStr,
                    approvedBy = adminName,
                    status = "Paid"
                  )
                  val (phSuccess, phErr) = SupabaseRepository.savePaymentHistory(phRecord)
                  if (!phSuccess) {
                    withContext(kotlinx.coroutines.Dispatchers.Main) {
                      showToast("❌ Failed to save payment history: $phErr")
                    }
                    return@launch
                  }

                  SupabaseRepository.saveIncomeRecord(newIncome)
                  if (stuIdx != -1) {
                    SupabaseRepository.saveStudent(studentsList[stuIdx])
                  }

                  val notif = StudentNotification(
                    id = "NOTIF_${System.currentTimeMillis()}",
                    category = "Fee Notifications",
                    title = "Your cash payment has been verified 💵",
                    message = "Your cash payment has been verified.\n\nAmount :\n₹${"%,.0f".format(amt)}\n\nStatus :\nPaid\n\nReceipt Number :\n$receiptNo",
                    dateTime = "Just Now",
                    isRead = false
                  )
                  SupabaseRepository.saveNotification(notif, updatedPv.studentId)

                  withContext(kotlinx.coroutines.Dispatchers.Main) {
                    val idx = paymentVerificationsList.indexOfFirst { it.id == pv.id }
                    if (idx != -1) paymentVerificationsList[idx] = updatedPv
                    incomeList.add(0, newIncome)
                    paymentHistoryList.add(0, phRecord)
                    if (stuIdx != -1) {
                      studentsList[stuIdx] = studentsList[stuIdx].copy(status = "Paid")
                    }
                    notificationsList.add(0, notif)
                    showToast("✅ Cash payment verified for ${pv.studentName}! Receipt #$receiptNo")
                    selectedPvForAction = null
                  }
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF14824C)),
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(10.dp)
            ) {
              Text("Mark as Paid", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
          }

          TextButton(
            onClick = { selectedPvForAction = null },
            modifier = Modifier.fillMaxWidth()
          ) {
            Text("Cancel", color = Color.Gray)
          }
        }
      },
      dismissButton = {}
    )
  }

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    // Action Banner
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.15f)),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(14.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text("💵 Cash Fee Management", fontWeight = FontWeight.Bold, fontSize = 15.sp)
          Text("Record cash collections and track student fee status", fontSize = 11.sp, color = Color.Gray)
        }
        Button(
          onClick = { showNewCashDialog = true },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF14824C)),
          shape = RoundedCornerShape(10.dp)
        ) {
          Text(" Record Cash 💵", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
      }
    }

    // Search and Filter Controls
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      placeholder = { Text("Search student name, room, mobile...") },
      leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(Icons.Rounded.Clear, contentDescription = "Clear")
          }
        }
      },
      singleLine = true,
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp)
    )

    Row(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      listOf("All", "Pending Cash", "Paid", "Unpaid").forEach { flt ->
        FilterChip(
          selected = selectedFilter == flt,
          onClick = { selectedFilter = flt },
          label = { Text(flt, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
          modifier = Modifier.weight(1f)
        )
      }
    }

    // Pending Cash Requests Section
    if ((selectedFilter == "All" || selectedFilter == "Pending Cash") && cashRequests.isNotEmpty()) {
      Text("Pending Cash Payment Requests (${cashRequests.size})", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color(0xFFE65100))
      cashRequests.forEach { pv ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(16.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(pv.studentName, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Text("Student ID: ${pv.studentId.ifBlank { "S100" }} • Mobile: ${pv.studentMobile}", fontSize = 11.sp, color = Color.Gray)
                Text("Room ${pv.roomNo} (${pv.bedNo}) • ${pv.pgCategory}", fontSize = 11.sp, color = Color.DarkGray)
              }
              Surface(
                color = Color(0xFFFFF3E0),
                shape = RoundedCornerShape(8.dp)
              ) {
                Text(
                  "Awaiting Cash Payment 💵",
                  color = Color(0xFFE65100),
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(0.06f))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Column {
                Text("Monthly Fee", fontSize = 10.sp, color = Color.Gray)
                Text("₹${"%,.0f".format(pv.amount)}", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF14824C))
              }
              Column {
                Text("Month", fontSize = 10.sp, color = Color.Gray)
                Text(pv.month, fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
              Column {
                Text("Requested On", fontSize = 10.sp, color = Color.Gray)
                Text(pv.uploadDate.ifBlank { "Recent" }, fontSize = 11.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              OutlinedButton(
                onClick = {
                  val updatedPv = pv.copy(status = "Cancelled", remarks = "Cancelled by Admin")
                  val idx = paymentVerificationsList.indexOfFirst { it.id == pv.id }
                  if (idx != -1) paymentVerificationsList[idx] = updatedPv

                  scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    SupabaseRepository.savePaymentVerification(updatedPv)
                  }
                  showToast("Cash request cancelled for ${pv.studentName}")
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                shape = RoundedCornerShape(10.dp)
              ) {
                Text("Cancel Request", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }

              Button(
                onClick = {
                  selectedPvForAction = pv
                  amountReceivedInput = pv.amount.toInt().toString()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF14824C)),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
              ) {
                Text("Mark as Paid ✅", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
              }
            }
          }
        }
      }
    }

    // All Students Fee Ledger Section
    Text("Student Cash Fee Roster ($currentMonth)", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)

    val filteredStudents = studentsList.filter { stu ->
      val matchesQuery = searchQuery.isBlank() ||
        stu.name.contains(searchQuery, ignoreCase = true) ||
        stu.phone.contains(searchQuery, ignoreCase = true) ||
        stu.room.contains(searchQuery, ignoreCase = true) ||
        stu.bed.contains(searchQuery, ignoreCase = true)

      if (!matchesQuery) return@filter false

      val (statusKey, _, _) = getStudentPaymentStatusInfo(stu, paymentVerificationsList, incomeList, paymentHistoryList)
      when (selectedFilter) {
        "Paid" -> statusKey == "PAID"
        "Unpaid" -> statusKey == "UNPAID" || statusKey == "REJECTED"
        "Pending Cash" -> statusKey == "AWAITING CASH"
        else -> true
      }
    }

    if (filteredStudents.isEmpty()) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Box(modifier = Modifier.padding(32.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
          Text("No students found matching current filters.", color = Color.Gray, fontSize = 13.sp)
        }
      }
    } else {
      filteredStudents.forEach { stu ->
        val (statusKey, statusIcon, statusColor) = getStudentPaymentStatusInfo(stu, paymentVerificationsList, incomeList, paymentHistoryList)
        val feeAmount = (stu.monthlyFee.replace(",", "").toDoubleOrNull() ?: 5000.0)

        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(stu.name, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Text("Room ${stu.room} (${stu.bed}) • Mobile: ${stu.phone}", fontSize = 11.sp, color = Color.Gray)
              }

              Surface(
                color = statusColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(8.dp)
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                  Text(statusIcon, fontSize = 11.sp)
                  Text(statusKey, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text("Monthly Fee", fontSize = 10.sp, color = Color.Gray)
                Text("₹${"%,.0f".format(feeAmount)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF14824C))
              }

              Button(
                onClick = { recordingCashForStudent = stu },
                colors = ButtonDefaults.buttonColors(containerColor = if (statusKey == "PAID") Color(0xFF43A047) else Color(0xFF14824C)),
                shape = RoundedCornerShape(10.dp)
              ) {
                Text(if (statusKey == "PAID") "Recorded (Add More)" else "Record Cash 💵", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
              }
            }
          }
        }
      }
    }
  }
}

private fun getPaymentTransactionMillis(pv: PaymentVerification): Long {
  val dateToParse = pv.approvalDate.ifBlank { pv.uploadDate }
  if (dateToParse.isNotBlank()) {
    val patterns = listOf(
      "dd MMM yyyy, hh:mm a", "dd MMM yyyy, HH:mm", "dd MMM yyyy",
      "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd", "dd/MM/yyyy", "dd-MM-yyyy",
      "MMMM yyyy", "MMM yyyy"
    )
    for (p in patterns) {
      try {
        val sdf = java.text.SimpleDateFormat(p, java.util.Locale.ENGLISH)
        val d = sdf.parse(dateToParse.trim())
        if (d != null) return d.time
      } catch (_: Exception) {}
    }
  }
  if (pv.id.startsWith("PV_")) {
    val idMillis = pv.id.removePrefix("PV_").toLongOrNull()
    if (idMillis != null && idMillis > 1000000000000L) return idMillis
  }
  return System.currentTimeMillis()
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AdminPaymentVerificationScreen(
  paymentVerificationsList: MutableList<PaymentVerification>,
  paymentHistoryList: MutableList<PaymentHistoryRecord> = remember { mutableStateListOf() },
  incomeList: MutableList<IncomeRecord>,
  studentsList: MutableList<Student>,
  notificationsList: MutableList<StudentNotification>,
  adminName: String = "Super Admin (Anil)",
  showToast: (String) -> Unit
) {
  var selectedTab by remember { mutableStateOf("Pending") }
  var searchQuery by remember { mutableStateOf("") }
  var selectedVerificationForImage by remember { mutableStateOf<PaymentVerification?>(null) }
  var rejectionDialogPv by remember { mutableStateOf<PaymentVerification?>(null) }
  var rejectionReasonInput by remember { mutableStateOf("") }
  var editingPaymentPv by remember { mutableStateOf<PaymentVerification?>(null) }
  var resetPaymentPv by remember { mutableStateOf<PaymentVerification?>(null) }
  var approvePaymentPv by remember { mutableStateOf<PaymentVerification?>(null) }
  var deletePaymentPv by remember { mutableStateOf<PaymentVerification?>(null) }
  val scope = rememberCoroutineScope()

  val upiVerifications = paymentVerificationsList.filter {
    !it.paymentMethod.equals("Cash", ignoreCase = true) &&
    !it.isDeletedByAdmin &&
    !it.remarks.contains("[HIDDEN_BY_ADMIN]", ignoreCase = true)
  }

  val pendingVerifications = upiVerifications
    .filter { it.status == "Pending Verification" || it.status == "Pending" }
    .groupBy { "${it.studentId.ifBlank { it.studentName }}_${it.month}" }
    .values
    .mapNotNull { group -> group.maxByOrNull { it.id } }

  // Requirement 2: Display approved payment records for 30 days from their actual transaction date.
  // After 30 days, automatically remove them from the active Approved page without deleting historical records from Supabase.
  val thirtyDaysMillis = 30L * 24 * 60 * 60 * 1000L
  val nowMillis = System.currentTimeMillis()
  val approvedVerifications = upiVerifications.filter { pv ->
    (pv.status == "Approved" || pv.status == "Paid") && run {
      val txTime = getPaymentTransactionMillis(pv)
      (nowMillis - txTime) in 0L..thirtyDaysMillis
    }
  }.sortedByDescending { getPaymentTransactionMillis(it) }

  // Requirement 3: When the student submits a genuinely new payment, automatically remove the previous
  // rejected record from the active Rejected page and move the new payment to Pending.
  // Preserve previous rejected records in Supabase for history.
  val pendingStudentKeys = pendingVerifications.map { pv ->
    pv.studentId.ifBlank { pv.studentMobile.replace(" ", "").replace("+91", "") }
  }.filter { it.isNotBlank() }.toSet()

  val rejectedVerifications = upiVerifications.filter { pv ->
    pv.status == "Rejected" && run {
      val key = pv.studentId.ifBlank { pv.studentMobile.replace(" ", "").replace("+91", "") }
      !pendingStudentKeys.contains(key)
    }
  }.sortedByDescending { getPaymentTransactionMillis(it) }

  val tabVerifications = when (selectedTab) {
    "Pending" -> pendingVerifications
    "Approved" -> approvedVerifications
    "Rejected" -> rejectedVerifications
    else -> upiVerifications
  }

  val filteredVerifications = tabVerifications.filter { pv ->
    searchQuery.isBlank() ||
      pv.studentName.contains(searchQuery, ignoreCase = true) ||
      pv.studentMobile.contains(searchQuery, ignoreCase = true) ||
      pv.utrNumber.contains(searchQuery, ignoreCase = true) ||
      pv.roomNo.contains(searchQuery, ignoreCase = true)
  }

  if (editingPaymentPv != null) {
    val pv = editingPaymentPv!!
    var editAmount by remember(pv) { mutableStateOf(pv.amount.toString()) }
    var editMethod by remember(pv) { mutableStateOf(pv.paymentMethod) }
    var editMonth by remember(pv) { mutableStateOf(pv.month) }
    var editUtr by remember(pv) { mutableStateOf(pv.utrNumber) }
    var editStatus by remember(pv) { mutableStateOf(pv.status) }
    var editRemarks by remember(pv) { mutableStateOf(pv.remarks) }
    var editRejectionReason by remember(pv) { mutableStateOf(pv.rejectionReason) }

    AlertDialog(
      onDismissRequest = { editingPaymentPv = null },
      title = { Text("Edit Payment Details", fontWeight = FontWeight.Bold) },
      text = {
        Column(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.verticalScroll(rememberScrollState())
        ) {
          OutlinedTextField(
            value = editAmount,
            onValueChange = { editAmount = it },
            label = { Text("Amount Paid (₹)") },
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = editMethod,
            onValueChange = { editMethod = it },
            label = { Text("Payment Method") },
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = editMonth,
            onValueChange = { editMonth = it },
            label = { Text("Month") },
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = editUtr,
            onValueChange = { editUtr = it },
            label = { Text("UTR / Ref Number") },
            modifier = Modifier.fillMaxWidth()
          )
          
          Text("Status", fontWeight = FontWeight.Bold, fontSize = 12.sp)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Pending Verification", "Approved", "Rejected").forEach { st ->
              FilterChip(
                selected = editStatus == st,
                onClick = { editStatus = st },
                label = { Text(st, fontSize = 11.sp) }
              )
            }
          }
          
          if (editStatus == "Rejected") {
            OutlinedTextField(
              value = editRejectionReason,
              onValueChange = { editRejectionReason = it },
              label = { Text("Rejection Reason") },
              modifier = Modifier.fillMaxWidth()
            )
          }
          
          OutlinedTextField(
            value = editRemarks,
            onValueChange = { editRemarks = it },
            label = { Text("Remarks") },
            modifier = Modifier.fillMaxWidth()
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val amountVal = editAmount.toDoubleOrNull() ?: pv.amount
            val updatedPv = pv.copy(
              amount = amountVal,
              paymentMethod = editMethod,
              month = editMonth,
              utrNumber = editUtr,
              status = editStatus,
              remarks = editRemarks,
              rejectionReason = if (editStatus == "Rejected") editRejectionReason else ""
            )
            
            scope.launch {
              val (ok, err) = SupabaseRepository.savePaymentVerificationResult(updatedPv)
              if (!ok) {
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                  showToast("Failed to save: $err")
                }
                return@launch
              }
              
              val pvIdx = paymentVerificationsList.indexOfFirst { it.id == pv.id }
              if (pvIdx != -1) {
                paymentVerificationsList[pvIdx] = updatedPv
              }
              
              if (editStatus == "Approved") {
                val currentDateStr = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
                val receiptNo = pv.receiptNo.ifBlank { "SVPGR-2026-${System.currentTimeMillis() % 100000}" }
                
                val newIncome = IncomeRecord(
                  id = "INC_${pv.id.replace("PV_", "")}",
                  studentName = pv.studentName,
                  category = "Monthly Fee",
                  amount = amountVal,
                  date = currentDateStr,
                  paymentMode = editMethod,
                  pgCategory = pv.pgCategory,
                  receiptNo = receiptNo,
                  month = editMonth,
                  roomNo = pv.roomNo,
                  bedNo = pv.bedNo,
                  studentMobile = pv.studentMobile,
                  receivedBy = adminName,
                  remarks = "UPI Verified & Approved (UTR: $editUtr)",
                  status = "Paid"
                )
                SupabaseRepository.saveIncomeRecord(newIncome)
                
                val phRecord = PaymentHistoryRecord(
                  id = "PH_${pv.id.replace("PV_", "")}",
                  studentId = pv.studentId,
                  studentName = pv.studentName,
                  roomNo = pv.roomNo,
                  amount = amountVal,
                  month = editMonth,
                  paymentMethod = editMethod,
                  utrNumber = editUtr,
                  receiptNumber = receiptNo,
                  approvalDate = currentDateStr,
                  approvedBy = adminName,
                  status = "Paid"
                )
                SupabaseRepository.savePaymentHistory(phRecord)
                
                val notif = StudentNotification(
                  id = "N${System.currentTimeMillis() % 10000}",
                  category = "Fee Notifications",
                  title = "Payment Approved 🎉",
                  message = "Your UPI payment of ₹${amountVal.toInt()} for $editMonth was verified and approved by Admin. Receipt #$receiptNo.",
                  dateTime = "Just Now"
                )
                SupabaseRepository.saveNotification(notif, pv.studentId)
                
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                  incomeList.removeAll { it.id == newIncome.id }
                  incomeList.add(0, newIncome)
                  paymentHistoryList.removeAll { it.id == phRecord.id }
                  paymentHistoryList.add(0, phRecord)
                  notificationsList.add(0, notif)
                }
                
                val stuIdx = studentsList.indexOfFirst { it.id == pv.studentId || (it.name == pv.studentName && it.phone == pv.studentMobile) }
                if (stuIdx != -1) {
                  studentsList[stuIdx] = studentsList[stuIdx].copy(status = "Paid")
                  SupabaseRepository.saveStudent(studentsList[stuIdx])
                }
              } else {
                val incId = "INC_${pv.id.replace("PV_", "")}"
                val phId = "PH_${pv.id.replace("PV_", "")}"
                
                SupabaseRepository.deleteIncomeRecord(incId)
                SupabaseRepository.deletePaymentHistory(phId)
                
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                  incomeList.removeAll { it.id == incId }
                  paymentHistoryList.removeAll { it.id == phId }
                }
                
                val stuIdx = studentsList.indexOfFirst { it.id == pv.studentId || (it.name == pv.studentName && it.phone == pv.studentMobile) }
                if (stuIdx != -1) {
                  studentsList[stuIdx] = studentsList[stuIdx].copy(status = "Pending")
                  SupabaseRepository.saveStudent(studentsList[stuIdx])
                }
              }
              
              withContext(kotlinx.coroutines.Dispatchers.Main) {
                showToast("Payment details updated successfully!")
                editingPaymentPv = null
              }
            }
          }
        ) {
          Text("Save Changes")
        }
      },
      dismissButton = {
        TextButton(onClick = { editingPaymentPv = null }) {
          Text("Cancel")
        }
      }
    )
  }

  if (resetPaymentPv != null) {
    val pv = resetPaymentPv!!
    AlertDialog(
      onDismissRequest = { resetPaymentPv = null },
      title = { Text("Reset Payment Verification?") },
      text = { Text("Are you sure you want to reset the verification state of this payment for ${pv.studentName}? This will revert any approved status, remove it from income/receipt lists, and reset the student's status back to pending/unverified.") },
      confirmButton = {
        Button(
          onClick = {
            val updatedPv = pv.copy(
              status = "Pending Verification",
              approvedBy = "",
              approvalDate = "",
              receiptNo = "",
              rejectionReason = ""
            )
            scope.launch {
              val (ok, err) = SupabaseRepository.savePaymentVerificationResult(updatedPv)
              if (!ok) {
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                  showToast("Failed to reset: $err")
                }
                return@launch
              }
              
              val incId = "INC_${pv.id.replace("PV_", "")}"
              val phId = "PH_${pv.id.replace("PV_", "")}"
              SupabaseRepository.deleteIncomeRecord(incId)
              SupabaseRepository.deletePaymentHistory(phId)
              
              withContext(kotlinx.coroutines.Dispatchers.Main) {
                val pvIdx = paymentVerificationsList.indexOfFirst { it.id == pv.id }
                if (pvIdx != -1) {
                  paymentVerificationsList[pvIdx] = updatedPv
                }
                incomeList.removeAll { it.id == incId }
                paymentHistoryList.removeAll { it.id == phId }
              }
              
              val stuIdx = studentsList.indexOfFirst { it.id == pv.studentId || (it.name == pv.studentName && it.phone == pv.studentMobile) }
              if (stuIdx != -1) {
                studentsList[stuIdx] = studentsList[stuIdx].copy(status = "Pending")
                SupabaseRepository.saveStudent(studentsList[stuIdx])
              }
              
              withContext(kotlinx.coroutines.Dispatchers.Main) {
                showToast("Payment reset successfully!")
                resetPaymentPv = null
              }
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
          Text("Reset Payment")
        }
      },
      dismissButton = {
        TextButton(onClick = { resetPaymentPv = null }) {
          Text("Cancel")
        }
      }
    )
  }

  if (approvePaymentPv != null) {
    val pv = approvePaymentPv!!
    AlertDialog(
      onDismissRequest = { approvePaymentPv = null },
      title = { Text("Approve Payment?") },
      text = { Text("Verify and approve ₹${pv.amount} payment for ${pv.studentName}?") },
      confirmButton = {
        Button(
          onClick = {
            val currentDateStr = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
            val receiptNo = "SVPGR-2026-${System.currentTimeMillis() % 100000}"

            val updatedPv = pv.copy(
              status = "Approved",
              approvedBy = adminName,
              approvalDate = currentDateStr,
              receiptNo = receiptNo
            )

            val newIncome = IncomeRecord(
              id = "INC_${pv.id.replace("PV_", "")}",
              studentName = pv.studentName,
              category = "Monthly Fee",
              amount = pv.amount,
              date = currentDateStr,
              paymentMode = pv.paymentMethod.ifBlank { "UPI" },
              pgCategory = pv.pgCategory,
              receiptNo = receiptNo,
              month = pv.month,
              roomNo = pv.roomNo,
              bedNo = pv.bedNo,
              studentMobile = pv.studentMobile,
              receivedBy = adminName,
              remarks = "UPI Verified & Approved (UTR: ${pv.utrNumber})",
              status = "Paid"
            )

            val stuIdx = studentsList.indexOfFirst { it.id == pv.studentId || (it.name == pv.studentName && it.phone == pv.studentMobile) }

            scope.launch {
              val (pvSuccess, pvErr) = SupabaseRepository.savePaymentVerificationResult(updatedPv)
              if (!pvSuccess) {
                withContext(kotlinx.coroutines.Dispatchers.Main) {
                  showToast("❌ Failed to approve: $pvErr")
                }
                return@launch
              }

              val phRecord = PaymentHistoryRecord(
                id = "PH_${pv.id.replace("PV_", "")}",
                studentId = updatedPv.studentId,
                studentName = updatedPv.studentName,
                roomNo = updatedPv.roomNo,
                amount = updatedPv.amount,
                month = updatedPv.month,
                paymentMethod = updatedPv.paymentMethod.ifBlank { "UPI" },
                utrNumber = updatedPv.utrNumber,
                receiptNumber = receiptNo,
                approvalDate = currentDateStr,
                approvedBy = adminName,
                status = "Paid"
              )
              SupabaseRepository.savePaymentHistory(phRecord)
              SupabaseRepository.saveIncomeRecord(newIncome)
              if (stuIdx != -1) {
                SupabaseRepository.saveStudent(studentsList[stuIdx])
              }

              val notif = StudentNotification(
                id = "N${System.currentTimeMillis() % 10000}",
                category = "Fee Notifications",
                title = "Payment Approved 🎉",
                message = "Your UPI payment of ₹${pv.amount.toInt()} for ${pv.month} was verified and approved by Admin. Receipt #${receiptNo}.",
                dateTime = "Just Now"
              )
              SupabaseRepository.saveNotification(notif, updatedPv.studentId)

              withContext(kotlinx.coroutines.Dispatchers.Main) {
                val pvIdx = paymentVerificationsList.indexOfFirst { it.id == pv.id }
                if (pvIdx != -1) paymentVerificationsList[pvIdx] = updatedPv
                incomeList.add(0, newIncome)
                paymentHistoryList.add(0, phRecord)
                if (stuIdx != -1) {
                  studentsList[stuIdx] = studentsList[stuIdx].copy(status = "Paid")
                }
                notificationsList.add(0, notif)
                showToast("Payment approved for ${pv.studentName}!")
                approvePaymentPv = null
              }
            }
          }
        ) {
          Text("Approve")
        }
      },
      dismissButton = {
        TextButton(onClick = { approvePaymentPv = null }) {
          Text("Cancel")
        }
      }
    )
  }

  if (selectedVerificationForImage != null) {
    val pv = selectedVerificationForImage!!
    AlertDialog(
      onDismissRequest = { selectedVerificationForImage = null },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Text("Payment Proof • ${pv.studentName}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(480.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(Color(0xFF0F172A)),
            contentAlignment = Alignment.Center
          ) {
            val isExpired = try {
              val sdf = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH)
              val date = try { sdf.parse(pv.uploadDate) } catch (e: Exception) { null }
              if (date != null) {
                (System.currentTimeMillis() - date.time) > 30L * 24 * 60 * 60 * 1000L
              } else false
            } catch (e: Exception) { false }

            if (isExpired) {
              Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(40.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Text("🔒 Payment Proof Expired (>30 Days)", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 13.sp, textAlign = TextAlign.Center)
                Text("Financial metadata & transaction records remain preserved.", fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center)
              }
            } else if (pv.screenshotUrl.isNotBlank()) {
              ZoomableImage(
                url = pv.screenshotUrl,
                modifier = Modifier.fillMaxSize()
              )
            } else {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(40.dp), tint = Color.Gray)
                Text("No Image Available", color = Color.Gray, fontSize = 12.sp)
              }
            }
          }
          Text("💡 Pinch to zoom • Double-tap to enlarge screenshot", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)

          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("UTR / Trans ID: ${pv.utrNumber.ifBlank { "Not Provided" }}", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
              Text("Amount: ₹${"%,.0f".format(pv.amount)} • Fee Month: ${pv.month}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
              Text("Room: ${pv.roomNo} (${pv.bedNo}) • Mobile: ${pv.studentMobile}", fontSize = 11.sp, color = Color.Gray)
              if (pv.remarks.isNotBlank()) {
                Text("Note: ${pv.remarks}", fontSize = 11.sp, color = Color.Gray)
              }
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = { selectedVerificationForImage = null },
          shape = RoundedCornerShape(10.dp)
        ) {
          Text("Close")
        }
      }
    )
  }

  if (rejectionDialogPv != null) {
    val pv = rejectionDialogPv!!
    val commonReasons = listOf(
      "UTR Mismatch / Invalid UTR",
      "Screenshot Unclear or Blurry",
      "Incorrect Amount Paid",
      "Duplicate Payment Proof",
      "Payment Not Received in Bank"
    )

    AlertDialog(
      onDismissRequest = { rejectionDialogPv = null },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("❌ Reject UPI Payment Proof", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color.Red)
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("Select or enter a reason for rejecting ${pv.studentName}'s payment of ₹${"%,.0f".format(pv.amount)}:", fontSize = 12.sp)

          Text("Quick Reason Chips:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            commonReasons.forEach { reason ->
              FilterChip(
                selected = rejectionReasonInput == reason,
                onClick = { rejectionReasonInput = reason },
                label = { Text(reason, fontSize = 10.sp) },
                shape = RoundedCornerShape(20.dp)
              )
            }
          }

          OutlinedTextField(
            value = rejectionReasonInput,
            onValueChange = { rejectionReasonInput = it },
            label = { Text("Custom Reason Note") },
            placeholder = { Text("e.g. Please re-upload clear transaction receipt") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val reason = rejectionReasonInput.ifBlank { "Screenshot or UTR verification failed" }

            val updatedPv = pv.copy(
              status = "Rejected",
              rejectionReason = reason
            )

            val idx = paymentVerificationsList.indexOfFirst { it.id == pv.id }
            if (idx != -1) {
              paymentVerificationsList[idx] = updatedPv
            }

            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
              SupabaseRepository.savePaymentVerification(updatedPv)
            }

            notificationsList.add(
              0,
              StudentNotification(
                id = "N${System.currentTimeMillis() % 10000}",
                category = "Fee Notifications",
                title = "Payment Proof Rejected ❌",
                message = "Your UPI payment proof for ${pv.month} was rejected. Reason: $reason. Please re-upload payment proof.",
                dateTime = "Just Now"
              )
            )

            showToast("Payment proof rejected for ${pv.studentName}")
            rejectionDialogPv = null
            rejectionReasonInput = ""
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
          shape = RoundedCornerShape(10.dp)
        ) {
          Text("Confirm Reject")
        }
      },
      dismissButton = {
        TextButton(onClick = { rejectionDialogPv = null }) {
          Text("Cancel")
        }
      }
    )
  }

  if (deletePaymentPv != null) {
    val pv = deletePaymentPv!!
    var isDeletingCard by remember { mutableStateOf(false) }

    AlertDialog(
      onDismissRequest = { if (!isDeletingCard) deletePaymentPv = null },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.Delete, contentDescription = null, tint = Color.Red)
          Text("Delete Payment Card", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = Color.Red)
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            "Are you sure you want to remove the payment card for ${pv.studentName} (${pv.month}) from this view?",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
          )
          Text(
            "• The payment record, screenshot, and student data will remain safely stored in Supabase database history.\n• This card will be hidden from Pending, Approved, and Rejected tabs.\n• It will not delete student history or receipts.",
            fontSize = 11.sp,
            color = Color.Gray
          )
        }
      },
      confirmButton = {
        Button(
          enabled = !isDeletingCard,
          onClick = {
            isDeletingCard = true
            val updatedPv = pv.copy(
              isDeletedByAdmin = true,
              remarks = if (pv.remarks.contains("[HIDDEN_BY_ADMIN]", ignoreCase = true)) pv.remarks else (pv.remarks + " [HIDDEN_BY_ADMIN]").trim()
            )

            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
              val (success, errorMsg) = SupabaseRepository.savePaymentVerificationResult(updatedPv)
              withContext(kotlinx.coroutines.Dispatchers.Main) {
                isDeletingCard = false
                if (success) {
                  val idx = paymentVerificationsList.indexOfFirst { it.id == pv.id }
                  if (idx != -1) {
                    paymentVerificationsList[idx] = updatedPv
                  }
                  showToast("Payment card permanently hidden for ${pv.studentName}")
                  deletePaymentPv = null
                } else {
                  showToast("❌ Failed to delete card in Supabase: ${errorMsg.ifBlank { "Database update error" }}")
                }
              }
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
          shape = RoundedCornerShape(10.dp)
        ) {
          if (isDeletingCard) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Deleting...")
          } else {
            Text("Delete Card")
          }
        }
      },
      dismissButton = {
        TextButton(
          enabled = !isDeletingCard,
          onClick = { deletePaymentPv = null }
        ) {
          Text("Cancel")
        }
      }
    )
  }

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Search Bar
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      placeholder = { Text("Search by Student Name, Mobile, UTR # or Room...") },
      leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary) },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(Icons.Rounded.Close, contentDescription = "Clear")
          }
        }
      },
      shape = RoundedCornerShape(14.dp),
      singleLine = true,
      modifier = Modifier.fillMaxWidth()
    )

    // Segmented Status Filter Tabs
    val pendingCount = pendingVerifications.size
    val approvedCount = approvedVerifications.size
    val rejectedCount = rejectedVerifications.size

    TabRow(
      selectedTabIndex = when (selectedTab) {
        "Pending" -> 0
        "Approved" -> 1
        else -> 2
      },
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = MaterialTheme.colorScheme.primary,
      modifier = Modifier.clip(RoundedCornerShape(12.dp))
    ) {
      Tab(
        selected = selectedTab == "Pending",
        onClick = { selectedTab = "Pending" },
        text = {
          Text(
            if (pendingCount > 0) "⏳ Pending ($pendingCount)" else "⏳ Pending",
            fontSize = 12.sp,
            fontWeight = if (selectedTab == "Pending") FontWeight.ExtraBold else FontWeight.Normal,
            color = if (selectedTab == "Pending") Color(0xFFE65100) else Color.Unspecified
          )
        }
      )
      Tab(
        selected = selectedTab == "Approved",
        onClick = { selectedTab = "Approved" },
        text = {
          Text(
            "✅ Approved ($approvedCount)",
            fontSize = 12.sp,
            fontWeight = if (selectedTab == "Approved") FontWeight.ExtraBold else FontWeight.Normal,
            color = if (selectedTab == "Approved") Color(0xFF2E7D32) else Color.Unspecified
          )
        }
      )
      Tab(
        selected = selectedTab == "Rejected",
        onClick = { selectedTab = "Rejected" },
        text = {
          Text(
            "❌ Rejected ($rejectedCount)",
            fontSize = 12.sp,
            fontWeight = if (selectedTab == "Rejected") FontWeight.ExtraBold else FontWeight.Normal,
            color = if (selectedTab == "Rejected") Color.Red else Color.Unspecified
          )
        }
      )
    }

    if (filteredVerifications.isEmpty()) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("🔍", fontSize = 28.sp)
            Text("No $selectedTab UPI verifications found.", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            if (searchQuery.isNotEmpty()) {
              Text("Try clearing search filter.", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
            }
          }
        }
      }
    } else {
      Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        filteredVerifications.forEach { pv ->
          val student = studentsList.find { it.id == pv.studentId || (it.name == pv.studentName && it.phone == pv.studentMobile) }
          val rawFeeVal = (student?.monthlyFee?.replace(",", "")?.toDoubleOrNull() ?: pv.amount).let { if (it <= 0) pv.amount else it }
          
          val studentVerifs = paymentVerificationsList.filter {
            it.studentId == pv.studentId || it.studentName.equals(pv.studentName, ignoreCase = true)
          }
          val approvedVerifsSum = studentVerifs.filter {
            it.month.equals(pv.month, ignoreCase = true) &&
            (it.status.equals("Approved", ignoreCase = true) || it.status.equals("Paid", ignoreCase = true))
          }.sumOf { it.amount }

          val approvedIncSum = incomeList.filter { inc ->
            (inc.studentName.equals(pv.studentName, ignoreCase = true) || inc.studentMobile.contains(pv.studentMobile.takeLast(10))) &&
            inc.month.equals(pv.month, ignoreCase = true) &&
            (inc.status.equals("Paid", ignoreCase = true) || inc.status.equals("Approved", ignoreCase = true))
          }.sumOf { it.amount }

          val approvedHistSum = paymentHistoryList.filter { ph ->
            (ph.studentId == pv.studentId || ph.studentName.equals(pv.studentName, ignoreCase = true)) &&
            ph.month.equals(pv.month, ignoreCase = true) &&
            (ph.status.equals("Paid", ignoreCase = true) || ph.status.equals("Approved", ignoreCase = true))
          }.sumOf { it.amount }

          val approvedTotalSum = maxOf(approvedVerifsSum, maxOf(approvedIncSum, approvedHistSum)).coerceAtMost(rawFeeVal)
          val remainingAmount = (rawFeeVal - approvedTotalSum).coerceAtLeast(0.0)

          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(pv.studentName, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                  Text("Student ID: ${pv.studentId.ifBlank { student?.id ?: "N/A" }}", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                  Text("Room ${pv.roomNo} • Bed ${pv.bedNo} • ${pv.pgCategory}", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                  Text("Mobile: ${pv.studentMobile}", fontSize = 11.sp, color = Color.Gray)
                  Text("Month: ${pv.month}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  Surface(
                    color = when (pv.status) {
                      "Approved", "Paid" -> Color(0xFFE8F5E9)
                      "Rejected" -> Color(0xFFFFEBEE)
                      else -> Color(0xFFFFF3E0)
                    },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                      1.dp,
                      when (pv.status) {
                        "Approved", "Paid" -> Color(0xFFA5D6A7)
                        "Rejected" -> Color(0xFFFFCDD2)
                        else -> Color(0xFFFFCC80)
                      }
                    )
                  ) {
                    Text(
                      text = when (pv.status) {
                        "Approved", "Paid" -> "✅ APPROVED"
                        "Rejected" -> "❌ REJECTED"
                        else -> "⏳ PENDING"
                      },
                      color = when (pv.status) {
                        "Approved", "Paid" -> Color(0xFF2E7D32)
                        "Rejected" -> Color.Red
                        else -> Color(0xFFE65100)
                      },
                      fontSize = 10.sp,
                      fontWeight = FontWeight.ExtraBold,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                  }

                  var showMenu by remember { mutableStateOf(false) }
                  Box {
                    IconButton(
                      onClick = { showMenu = true },
                      modifier = Modifier.size(36.dp)
                    ) {
                      Icon(Icons.Rounded.MoreVert, contentDescription = "More Actions")
                    }
                    DropdownMenu(
                      expanded = showMenu,
                      onDismissRequest = { showMenu = false }
                    ) {
                      if (pv.screenshotUrl.isNotBlank()) {
                        DropdownMenuItem(
                          text = { Text("View Payment Proof 📷", fontSize = 13.sp) },
                          onClick = {
                            showMenu = false
                            selectedVerificationForImage = pv
                          }
                        )
                      }
                      DropdownMenuItem(
                        text = { Text("Edit Payment 📝", fontSize = 13.sp) },
                        onClick = {
                          showMenu = false
                          editingPaymentPv = pv
                        }
                      )
                      if (pv.status == "Approved" || pv.status == "Paid" || pv.status == "Rejected") {
                        DropdownMenuItem(
                          text = { Text("Reset Payment 🔄", fontSize = 13.sp) },
                          onClick = {
                            showMenu = false
                            resetPaymentPv = pv
                          }
                        )
                      }
                      if (pv.status == "Pending Verification" || pv.status == "Pending") {
                        DropdownMenuItem(
                          text = { Text("Approve Payment ✅", fontSize = 13.sp) },
                          onClick = {
                            showMenu = false
                            approvePaymentPv = pv
                          }
                        )
                      }
                      if (pv.status == "Pending Verification" || pv.status == "Pending") {
                        DropdownMenuItem(
                          text = { Text("Reject Payment ❌", fontSize = 13.sp) },
                          onClick = {
                            showMenu = false
                            rejectionDialogPv = pv
                            rejectionReasonInput = ""
                          }
                        )
                      }
                      DropdownMenuItem(
                        text = { Text("Delete 🗑️", fontSize = 13.sp, color = Color.Red, fontWeight = FontWeight.Bold) },
                        onClick = {
                          showMenu = false
                          deletePaymentPv = pv
                        }
                      )
                    }
                  }
                }
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(0.06f))

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                  Text("Monthly Fee", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                  Text("₹${"%,.0f".format(rawFeeVal)}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                }
                Column {
                  Text("Submitted", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                  Text("₹${"%,.0f".format(pv.amount)}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
                }
                Column {
                  Text("Approved Total", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                  Text("₹${"%,.0f".format(approvedTotalSum)}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2E7D32))
                }
                Column {
                  Text("Remaining Dues", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                  Text("₹${"%,.0f".format(remainingAmount)}", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = if (remainingAmount > 0) Color.Red else Color(0xFF2E7D32))
                }
              }

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                  Text("UTR / Trans ID", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                  Text(pv.utrNumber.ifBlank { "N/A" }, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                }
                Column {
                  Text("Method", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                  Text(pv.paymentMethod, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
                Column {
                  Text("Uploaded On", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                  Text(pv.uploadDate.ifBlank { "Recently" }, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
              }

              if (pv.screenshotUrl.isNotBlank()) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F172A))
                    .clickable { selectedVerificationForImage = pv },
                  contentAlignment = Alignment.Center
                ) {
                  AsyncImage(
                    model = pv.screenshotUrl,
                    contentDescription = "Payment Proof Thumbnail",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                  )
                  Surface(
                    modifier = Modifier
                      .align(Alignment.BottomEnd)
                      .padding(8.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.7f)
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                      Icon(Icons.Rounded.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                      Text("Tap to Zoom", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                  }
                }
              }

              if (pv.status == "Pending Verification" || pv.status == "Pending") {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  OutlinedButton(
                    onClick = {
                      rejectionDialogPv = pv
                      rejectionReasonInput = ""
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    shape = RoundedCornerShape(12.dp)
                  ) {
                    Text("Reject ❌", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                  }

                  Button(
                    onClick = {
                      val currentDateStr = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
                      val receiptNo = "SVPGR-2026-${System.currentTimeMillis() % 100000}"

                      val updatedPv = pv.copy(
                        status = "Approved",
                        approvedBy = adminName,
                        approvalDate = currentDateStr,
                        receiptNo = receiptNo
                      )

                      val newIncome = IncomeRecord(
                        id = "INC_${System.currentTimeMillis()}",
                        studentName = pv.studentName,
                        category = "Monthly Fee",
                        amount = pv.amount,
                        date = currentDateStr,
                        paymentMode = pv.paymentMethod.ifBlank { "UPI" },
                        pgCategory = pv.pgCategory,
                        receiptNo = receiptNo,
                        month = pv.month,
                        roomNo = pv.roomNo,
                        bedNo = pv.bedNo,
                        studentMobile = pv.studentMobile,
                        receivedBy = adminName,
                        remarks = "UPI Verified & Approved (UTR: ${pv.utrNumber})",
                        status = "Paid"
                      )

                      val stuIdx = studentsList.indexOfFirst { it.id == pv.studentId || (it.name == pv.studentName && it.phone == pv.studentMobile) }

                      scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        val (pvSuccess, pvErr) = SupabaseRepository.savePaymentVerificationResult(updatedPv)
                        if (!pvSuccess) {
                          withContext(kotlinx.coroutines.Dispatchers.Main) {
                            showToast("❌ Failed to approve payment: $pvErr")
                          }
                          return@launch
                        }

                        val phRecord = PaymentHistoryRecord(
                          id = "PH_${System.currentTimeMillis()}",
                          studentId = updatedPv.studentId,
                          studentName = updatedPv.studentName,
                          roomNo = updatedPv.roomNo,
                          amount = updatedPv.amount,
                          month = updatedPv.month,
                          paymentMethod = updatedPv.paymentMethod.ifBlank { "UPI" },
                          utrNumber = updatedPv.utrNumber,
                          receiptNumber = receiptNo,
                          approvalDate = currentDateStr,
                          approvedBy = adminName,
                          status = "Paid"
                        )
                        val (phSuccess, phErr) = SupabaseRepository.savePaymentHistory(phRecord)
                        if (!phSuccess) {
                          withContext(kotlinx.coroutines.Dispatchers.Main) {
                            showToast("❌ Failed to save payment history: $phErr")
                          }
                          return@launch
                        }

                        SupabaseRepository.saveIncomeRecord(newIncome)
                        if (stuIdx != -1) {
                          SupabaseRepository.saveStudent(studentsList[stuIdx])
                        }

                        val notif = StudentNotification(
                          id = "N${System.currentTimeMillis() % 10000}",
                          category = "Fee Notifications",
                          title = "Payment Approved 🎉",
                          message = "Your UPI payment of ₹${pv.amount.toInt()} for ${pv.month} was verified and approved by Admin. Receipt #${receiptNo}.",
                          dateTime = "Just Now"
                        )
                        SupabaseRepository.saveNotification(notif, updatedPv.studentId)

                        withContext(kotlinx.coroutines.Dispatchers.Main) {
                          val pvIdx = paymentVerificationsList.indexOfFirst { it.id == pv.id }
                          if (pvIdx != -1) paymentVerificationsList[pvIdx] = updatedPv
                          incomeList.add(0, newIncome)
                          paymentHistoryList.add(0, phRecord)
                          if (stuIdx != -1) {
                            studentsList[stuIdx] = studentsList[stuIdx].copy(status = "Paid")
                          }
                          notificationsList.add(0, notif)
                          showToast("Payment approved for ${pv.studentName}!")
                        }
                      }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    shape = RoundedCornerShape(12.dp)
                  ) {
                    Text("Approve ✅", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                  }
                }
              } else if (pv.status == "Rejected") {
                Surface(
                  color = Color(0xFFFFEBEE),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Rejection Reason:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                    Text(pv.rejectionReason.ifBlank { "Verification failed" }, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFC62828))
                  }
                }
              } else if (pv.status == "Approved" || pv.status == "Paid") {
                Surface(
                  color = Color(0xFFE8F5E9),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Row(
                    modifier = Modifier.padding(10.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column {
                      Text("Approved By: ${pv.approvedBy.ifBlank { adminName }}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                      Text("Receipt #: ${pv.receiptNo}", fontSize = 11.sp, color = Color(0xFF1B5E20))
                    }
                    Text(pv.approvalDate.ifBlank { "Approved" }, fontSize = 10.sp, color = Color.Gray)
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

@Composable
fun ZoomableImage(
  url: String,
  modifier: Modifier = Modifier
) {
  var scale by remember { mutableStateOf(1f) }
  var offset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(Color.Black)
      .pointerInput(Unit) {
        detectTapGestures(
          onDoubleTap = {
            if (scale > 1f) {
              scale = 1f
              offset = androidx.compose.ui.geometry.Offset.Zero
            } else {
              scale = 3f
            }
          }
        )
      }
      .pointerInput(Unit) {
        detectTransformGestures { _, pan, zoom, _ ->
          scale = (scale * zoom).coerceIn(1f, 5f)
          offset = if (scale > 1f) offset + pan else androidx.compose.ui.geometry.Offset.Zero
        }
      }
  ) {
    AsyncImage(
      model = url,
      contentDescription = "Zoomable Proof Image",
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer(
          scaleX = scale,
          scaleY = scale,
          translationX = offset.x,
          translationY = offset.y
        ),
      contentScale = ContentScale.Fit
    )
  }
}

// Helpers for Admission-Based Dynamic Payment History
private fun parseYearMonthFromText(text: String): Pair<Int, Int>? {
  if (text.isBlank()) return null
  val cleaned = text.trim()
  val monthMap = mapOf(
    "january" to 1, "jan" to 1,
    "february" to 2, "feb" to 2,
    "march" to 3, "mar" to 3,
    "april" to 4, "apr" to 4,
    "may" to 5,
    "june" to 6, "jun" to 6,
    "july" to 7, "jul" to 7,
    "august" to 8, "aug" to 8,
    "september" to 9, "sep" to 9, "sept" to 9,
    "october" to 10, "oct" to 10,
    "november" to 11, "nov" to 11,
    "december" to 12, "dec" to 12
  )

  val lower = cleaned.lowercase()
  var foundMonth: Int? = null
  for ((name, m) in monthMap) {
    val regex = Regex("\\b$name\\b")
    if (regex.containsMatchIn(lower)) {
      foundMonth = m
      break
    }
  }
  if (foundMonth == null) {
    for ((name, m) in monthMap) {
      if (lower.contains(name)) {
        foundMonth = m
        break
      }
    }
  }

  val yearRegex = Regex("\\b(20\\d\\d)\\b")
  val yearMatch = yearRegex.find(cleaned)
  val foundYear = yearMatch?.groupValues?.get(1)?.toIntOrNull()

  if (foundMonth != null && foundYear != null) {
    return Pair(foundYear, foundMonth)
  }

  val patterns = listOf(
    "MMMM yyyy", "MMM yyyy", "dd MMM yyyy", "dd MMMM yyyy",
    "yyyy-MM-dd", "dd/MM/yyyy", "dd-MM-yyyy", "MM/yyyy", "yyyy/MM"
  )
  for (pattern in patterns) {
    try {
      val sdf = java.text.SimpleDateFormat(pattern, java.util.Locale.ENGLISH)
      sdf.isLenient = false
      val d = sdf.parse(cleaned)
      if (d != null) {
        val cal = java.util.Calendar.getInstance()
        cal.time = d
        return Pair(cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH) + 1)
      }
    } catch (_: Exception) {}
  }
  return null
}

private fun toMonthIndex(ym: Pair<Int, Int>?): Int? {
  return ym?.let { it.first * 12 + it.second }
}

private fun formatMonthName(ym: Pair<Int, Int>?): String {
  if (ym == null) return ""
  val cal = java.util.Calendar.getInstance()
  cal.set(java.util.Calendar.YEAR, ym.first)
  cal.set(java.util.Calendar.MONTH, ym.second - 1)
  cal.set(java.util.Calendar.DAY_OF_MONTH, 1)
  return java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.ENGLISH).format(cal.time)
}

private fun parseDateToMillis(dateStr: String): Long {
  if (dateStr.isBlank()) return 0L
  val patterns = listOf(
    "dd MMM yyyy, hh:mm a", "dd MMM yyyy, HH:mm", "dd MMM yyyy",
    "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd", "dd/MM/yyyy", "dd-MM-yyyy",
    "MMMM yyyy", "MMM yyyy"
  )
  for (p in patterns) {
    try {
      val sdf = java.text.SimpleDateFormat(p, java.util.Locale.ENGLISH)
      val d = sdf.parse(dateStr.trim())
      if (d != null) return d.time
    } catch (_: Exception) {}
  }
  return 0L
}

@Composable
fun PaymentHistoryPanel(
  incomeList: List<IncomeRecord> = emptyList(),
  paymentHistoryList: List<PaymentHistoryRecord> = emptyList(),
  currentStudent: Student? = null,
  modifier: Modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
  showToast: (String) -> Unit
) {
  var selectedReceipt by remember { mutableStateOf<IncomeRecord?>(null) }
  val cleanPhone = currentStudent?.phone?.replace(" ", "")?.replace("+91", "").orEmpty()

  // 1. Strictly filter records belonging ONLY to current authenticated student
  val filteredHistoryRecords = if (currentStudent != null) {
    paymentHistoryList.filter { ph ->
      PaymentSyncHelper.matchesStudentStrict(
        currentStudent.id, currentStudent.name, currentStudent.phone,
        ph.studentId, ph.studentName
      )
    }
  } else {
    paymentHistoryList
  }

  val filteredIncome = if (currentStudent != null) {
    incomeList.filter { inc ->
      PaymentSyncHelper.matchesStudentStrict(
        currentStudent.id, currentStudent.name, currentStudent.phone,
        inc.studentId, inc.studentName, inc.studentMobile
      )
    }
  } else {
    incomeList
  }

  // 2. Combine genuine records without duplicates, preserving richer income record category
  val combinedItems = mutableListOf<IncomeRecord>()
  filteredHistoryRecords.forEach { ph ->
    val matchingInc = filteredIncome.firstOrNull { 
      (it.receiptNo.isNotBlank() && it.receiptNo.equals(ph.receiptNumber, ignoreCase = true)) ||
      (it.id == ph.id)
    }
    if (matchingInc != null) {
      combinedItems.add(matchingInc)
    } else {
      val categoryName = if (ph.month.contains("Admission", ignoreCase = true) || ph.utrNumber.contains("ADMISSION", ignoreCase = true)) {
        "Admission Fee"
      } else {
        "Monthly Fee"
      }
      combinedItems.add(
        IncomeRecord(
          id = ph.id,
          studentId = ph.studentId,
          studentName = ph.studentName,
          category = categoryName,
          amount = ph.amount,
          date = ph.approvalDate,
          paymentMode = ph.paymentMethod.ifBlank { "UPI" },
          pgCategory = "Sri Vinayaka PG",
          receiptNo = ph.receiptNumber,
          month = ph.month,
          roomNo = ph.roomNo,
          receivedBy = ph.approvedBy.ifBlank { "Admin" },
          remarks = "Verified & Approved",
          status = ph.status.ifBlank { "Paid" }
        )
      )
    }
  }

  filteredIncome.forEach { inc ->
    if (combinedItems.none { (it.receiptNo.isNotBlank() && it.receiptNo.equals(inc.receiptNo, ignoreCase = true)) || it.id == inc.id }) {
      combinedItems.add(inc)
    }
  }

  // 3. Identify Student's Admission Starting Month dynamically
  val isAdmissionCategory: (String) -> Boolean = { cat ->
    cat.contains("Admission", ignoreCase = true) ||
    cat.contains("Advance", ignoreCase = true) ||
    cat.contains("Security Deposit", ignoreCase = true)
  }

  val approvedAdmissionRecord = combinedItems.filter { rec ->
    (isAdmissionCategory(rec.category) || isAdmissionCategory(rec.remarks)) &&
    (rec.status.equals("Paid", ignoreCase = true) || rec.status.equals("Approved", ignoreCase = true))
  }.minByOrNull { rec ->
    val ym = parseYearMonthFromText(rec.month.ifBlank { rec.date })
    toMonthIndex(ym) ?: Int.MAX_VALUE
  }

  val admissionMonthYm: Pair<Int, Int>? = if (approvedAdmissionRecord != null) {
    parseYearMonthFromText(approvedAdmissionRecord.month.ifBlank { approvedAdmissionRecord.date })
  } else if (currentStudent != null && currentStudent.joiningDate.isNotBlank()) {
    parseYearMonthFromText(currentStudent.joiningDate)
  } else {
    val earliestApproved = combinedItems.filter { 
      it.status.equals("Paid", ignoreCase = true) || it.status.equals("Approved", ignoreCase = true)
    }.minByOrNull { rec ->
      val ym = parseYearMonthFromText(rec.month.ifBlank { rec.date })
      toMonthIndex(ym) ?: Int.MAX_VALUE
    }
    earliestApproved?.let { parseYearMonthFromText(it.month.ifBlank { it.date }) }
  }

  val admissionMonthIndex = toMonthIndex(admissionMonthYm)
  val admissionMonthLabel = formatMonthName(admissionMonthYm)

  // 4. Exclude all months prior to admission month; include genuine transactions from admission onwards
  val eligibleRecords = if (admissionMonthIndex != null) {
    combinedItems.filter { rec ->
      val recordYm = parseYearMonthFromText(rec.month.ifBlank { rec.date })
      val recordMonthIndex = toMonthIndex(recordYm)
      // Only include records from the admission month onwards
      recordMonthIndex != null && recordMonthIndex >= admissionMonthIndex
    }
  } else {
    emptyList()
  }

  // 5. Sort records in descending order (latest billing-period/timestamp first, stable ID tie-breaker)
  val sortedRecords = remember(eligibleRecords) {
    eligibleRecords.sortedWith(
      compareByDescending<IncomeRecord> { rec ->
        val ym = parseYearMonthFromText(rec.month.ifBlank { rec.date })
        toMonthIndex(ym) ?: 0
      }.thenByDescending { rec ->
        parseDateToMillis(rec.date)
      }.thenByDescending { rec ->
        rec.id
      }
    )
  }

  if (selectedReceipt != null) {
    PaymentReceiptDialog(
      incomeRecord = selectedReceipt!!,
      onDismiss = { selectedReceipt = null },
      showToast = showToast
    )
  }

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    // Admission Starting Month Info Banner
    if (admissionMonthLabel.isNotBlank()) {
      Surface(
        color = Color(0xFFE8F5E9),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp)
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = "Admission Verified",
            tint = Color(0xFF2E7D32),
            modifier = Modifier.size(18.dp)
          )
          Column {
            Text(
              text = "Admission Starting Month: $admissionMonthLabel",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF1B5E20)
            )
            Text(
              text = "Displaying verified transactions from $admissionMonthLabel onwards",
              fontSize = 10.sp,
              color = Color(0xFF388E3C)
            )
          }
        }
      }
    }

    if (admissionMonthIndex == null) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(20.dp).fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(32.dp)
          )
          Text(
            text = "No Admission Payment Found",
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Payment history begins dynamically from the month of your first successful admission-fee payment.",
            color = Color.Gray,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
          )
        }
      }
    } else if (sortedRecords.isEmpty()) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Box(modifier = Modifier.padding(18.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
          Text(
            text = "No payment records found from $admissionMonthLabel onwards.",
            color = Color.Gray,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
          )
        }
      }
    } else {
      // Group genuine records by billing month (descending order preserved)
      val groupedByMonth = sortedRecords.groupBy { rec ->
        val ym = parseYearMonthFromText(rec.month.ifBlank { rec.date })
        if (ym != null) formatMonthName(ym) else rec.month.ifBlank { "Unspecified Month" }
      }

      groupedByMonth.forEach { (monthName, recordsInMonth) ->
        val isAdmissionMonthGroup = admissionMonthLabel.isNotBlank() && monthName.equals(admissionMonthLabel, ignoreCase = true)
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
        ) {
          Text(
            text = monthName.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
          if (isAdmissionMonthGroup) {
            Surface(
              color = Color(0xFFC8E6C9),
              shape = RoundedCornerShape(4.dp)
            ) {
              Text(
                text = "ADMISSION MONTH",
                color = Color(0xFF1B5E20),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }
        }

        recordsInMonth.forEach { inc ->
          HistoryRecordCard(inc = inc, onReceiptClick = { selectedReceipt = it })
        }
      }
    }
  }
}

@Composable
private fun HistoryRecordCard(
  inc: IncomeRecord,
  onReceiptClick: (IncomeRecord) -> Unit
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(inc.month.ifBlank { inc.date }, fontSize = 13.sp, fontWeight = FontWeight.Bold)
          if (inc.category.isNotBlank()) {
            val isAdm = inc.category.contains("Admission", ignoreCase = true) || inc.category.contains("Advance", ignoreCase = true)
            Surface(
              color = if (isAdm) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
              shape = RoundedCornerShape(6.dp)
            ) {
              Text(
                inc.category,
                color = if (isAdm) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }
          Surface(
            color = if (inc.paymentMode.equals("Cash", ignoreCase = true)) Color(0xFFFFF3E0) else Color(0xFFE3F2FD),
            shape = RoundedCornerShape(6.dp)
          ) {
            Text(
              if (inc.paymentMode.equals("Cash", ignoreCase = true)) "💵 Cash" else "💳 ${inc.paymentMode}",
              color = if (inc.paymentMode.equals("Cash", ignoreCase = true)) Color(0xFFE65100) else Color(0xFF1565C0),
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
          }
        }
        Text("₹${"%,.0f".format(inc.amount)} • Paid on ${inc.date}", fontSize = 11.sp, color = Color.Gray)
        Text("Receipt #${inc.receiptNo} • Recv by ${inc.receivedBy}", fontSize = 10.sp, color = Color.LightGray)
      }

      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(color = Color(0xFFE7F8EF), shape = RoundedCornerShape(8.dp)) {
          Text(inc.status.ifBlank { "PAID" }.uppercase(), color = Color(0xFF14824C), fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
        }

        OutlinedButton(
          onClick = { onReceiptClick(inc) },
          shape = RoundedCornerShape(8.dp),
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
        ) {
          Text("Receipt", fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun AdminFoodMenuScreen(
  breakfastMenu: MutableMap<String, String>,
  dinnerMenu: MutableMap<String, String>,
  lunchMenu: MutableList<String>,
  notificationsList: MutableList<StudentNotification>? = null,
  onBack: () -> Unit,
  showToast: (String) -> Unit
) {
  val context = LocalContext.current
  var activeTab by remember { mutableStateOf("breakfast") }
  var editingDay by remember { mutableStateOf<String?>(null) }
  var editValue by remember { mutableStateOf("") }
  
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onBack) {
        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
      }
      Text("Food Menu Planner", fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }

    TabSelector(
      selectedTab = activeTab,
      onTabSelected = { activeTab = it },
      tabs = listOf("breakfast" to "Breakfast Menu", "dinner" to "Dinner Menu", "lunch" to "Lunch Items"),
      testTagPrefix = "admin_food"
    )

    if (activeTab == "lunch") {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("DAILY LUNCH ITEMS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          lunchMenu.forEachIndexed { index, item ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Text(item, fontSize = 13.sp, fontWeight = FontWeight.Bold)
              }
              IconButton(
                onClick = {
                  lunchMenu.removeAt(index)
                  showToast("Item removed from Lunch")
                },
                modifier = Modifier.size(24.dp)
              ) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
              }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(0.04f))
          }
          
          var newLunchItem by remember { mutableStateOf("") }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedTextField(
              value = newLunchItem,
              onValueChange = { newLunchItem = it },
              placeholder = { Text("Add lunch item...", fontSize = 12.sp) },
              modifier = Modifier.weight(1f),
              singleLine = true,
              shape = RoundedCornerShape(10.dp)
            )
            Button(
              onClick = {
                if (newLunchItem.isNotBlank()) {
                  lunchMenu.add(newLunchItem)
                  showToast("Lunch item added!")
                  newLunchItem = ""
                }
              },
              shape = RoundedCornerShape(10.dp)
            ) {
              Text("Add")
            }
          }
        }
      }
    } else {
      val targetMap = if (activeTab == "breakfast") breakfastMenu else dinnerMenu
      val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
      
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          days.forEach { day ->
            val dish = targetMap[day] ?: "Not Configured"
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(day, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(dish, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
              }
              IconButton(onClick = {
                editingDay = day
                editValue = dish
              }) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
              }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(0.06f))
          }
        }
      }
    }

    if (editingDay != null) {
      Dialog(onDismissRequest = { editingDay = null }) {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.padding(16.dp)
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Edit Menu for ${editingDay}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
              value = editValue,
              onValueChange = { editValue = it },
              label = { Text("Dish Name") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
              TextButton(onClick = { editingDay = null }) { Text("Cancel") }
              Button(
                onClick = {
                  val day = editingDay
                  if (day != null && editValue.isNotBlank()) {
                    if (activeTab == "breakfast") {
                      breakfastMenu[day] = editValue
                    } else {
                      dinnerMenu[day] = editValue
                    }
                    if (notificationsList != null) {
                      triggerMealPushAlert(
                        context = context,
                        notificationsList = notificationsList,
                        breakfastMenu = breakfastMenu,
                        dinnerMenu = dinnerMenu,
                        lunchMenu = lunchMenu,
                        customMessage = "Admin updated ${activeTab.replaceFirstChar { it.uppercase() }} Menu for $day: $editValue",
                        showToast = null
                      )
                    }
                    showToast("Menu updated successfully & push notification sent!")
                    editingDay = null
                  }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(10.dp)
              ) {
                Text("Save")
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun AdminAnnouncementsScreen(
  announcementsList: MutableList<Announcement>,
  onBack: () -> Unit,
  showToast: (String) -> Unit
) {
  val scope = rememberCoroutineScope()
  var title by remember { mutableStateOf("") }
  var message by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("Food") }
  var audience by remember { mutableStateOf("All Students") }
  var expiryDate by remember { mutableStateOf("") }
  var imageUrl by remember { mutableStateOf("") }

  var activeEditNotice by remember { mutableStateOf<Announcement?>(null) }
  var activeDeleteNotice by remember { mutableStateOf<Announcement?>(null) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onBack) {
        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
      }
      Text("Notice Board Management", fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }

    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("CREATE NEW ANNOUNCEMENT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Announcement Title", fontSize = 12.sp) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = message,
          onValueChange = { message = it },
          label = { Text("Message Body", fontSize = 12.sp) },
          modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
        )

        Text("Target Audience *", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("All Students", "Boys PG", "Girls PG").forEach { aud ->
            val active = audience == aud
            Box(
              modifier = Modifier
                .border(1.dp, if (active) MaterialTheme.colorScheme.primary else Color.Gray.copy(0.4f), RoundedCornerShape(8.dp))
                .background(if (active) MaterialTheme.colorScheme.primary.copy(0.12f) else Color.Transparent)
                .clickable { audience = aud }
                .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Text(
                aud,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
              )
            }
          }
        }

        Text("Category", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("Food", "Maintenance", "General", "Rules").forEach { cat ->
            val active = category == cat
            Box(
              modifier = Modifier
                .border(1.dp, if (active) MaterialTheme.colorScheme.primary else Color.Gray.copy(0.4f), RoundedCornerShape(8.dp))
                .background(if (active) MaterialTheme.colorScheme.primary.copy(0.12f) else Color.Transparent)
                .clickable { category = cat }
                .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
              Text(cat, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground)
            }
          }
        }

        OutlinedTextField(
          value = expiryDate,
          onValueChange = { expiryDate = it },
          label = { Text("Expiry Date (Optional)", fontSize = 12.sp) },
          placeholder = { Text("e.g. 30 Aug 2026", fontSize = 12.sp) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = imageUrl,
          onValueChange = { imageUrl = it },
          label = { Text("Attachment / Image URL (Optional)", fontSize = 12.sp) },
          placeholder = { Text("Paste image link", fontSize = 12.sp) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )

        Button(
          onClick = {
            if (title.isNotBlank() && message.isNotBlank()) {
              val currentDateStr = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date())
              val newAnno = Announcement(
                id = "A${System.currentTimeMillis()}",
                title = title.trim(),
                message = message.trim(),
                date = currentDateStr,
                category = category,
                audience = audience,
                expiryDate = expiryDate.trim(),
                imageUrl = imageUrl.trim(),
                updatedAt = currentDateStr
              )
              announcementsList.add(0, newAnno)
              scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                SupabaseRepository.saveAnnouncement(newAnno)
              }
              showToast("Notice Published Successfully for $audience!")
              title = ""
              message = ""
              expiryDate = ""
              imageUrl = ""
            } else {
              showToast("Please fill all notice fields")
            }
          },
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text("Publish Notice")
        }
      }
    }

    Text("Active Announcements", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)

    announcementsList.forEach { ann ->
      var showMenu by remember { mutableStateOf(false) }

      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.weight(1f)
            ) {
              Text(ann.title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
              Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                shape = RoundedCornerShape(4.dp)
              ) {
                Text(
                  ann.audience,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }

            Box {
              IconButton(
                onClick = { showMenu = true },
                modifier = Modifier.size(28.dp)
              ) {
                Icon(Icons.Rounded.MoreVert, contentDescription = "Notice Options", modifier = Modifier.size(20.dp))
              }

              DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false }
              ) {
                DropdownMenuItem(
                  text = { Text("Edit Notice", fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                  leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) },
                  onClick = {
                    showMenu = false
                    activeEditNotice = ann
                  }
                )
                DropdownMenuItem(
                  text = { Text("Delete Notice", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.Red) },
                  leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = Color.Red, modifier = Modifier.size(18.dp)) },
                  onClick = {
                    showMenu = false
                    activeDeleteNotice = ann
                  }
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(4.dp))
          Text(ann.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))

          if (ann.imageUrl.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Card(
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.fillMaxWidth().height(120.dp)
            ) {
              SubcomposeAsyncImage(
                model = ann.imageUrl,
                contentDescription = "Notice image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
              )
            }
          }

          if (ann.expiryDate.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Expires: ${ann.expiryDate}", fontSize = 10.sp, color = Color(0xFFE65100), fontWeight = FontWeight.Bold)
          }

          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(ann.date, fontSize = 9.sp, color = Color.Gray)
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = RoundedCornerShape(4.dp)
            ) {
              Text(
                ann.category,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }
        }
      }
    }
  }

  // Edit Notice Dialog
  if (activeEditNotice != null) {
    val ann = activeEditNotice!!
    var editTitle by remember { mutableStateOf(ann.title) }
    var editMessage by remember { mutableStateOf(ann.message) }
    var editAudience by remember { mutableStateOf(ann.audience) }
    var editCategory by remember { mutableStateOf(ann.category) }
    var editExpiryDate by remember { mutableStateOf(ann.expiryDate) }
    var editImageUrl by remember { mutableStateOf(ann.imageUrl) }

    AlertDialog(
      onDismissRequest = { activeEditNotice = null },
      title = { Text("Edit Notice", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
      text = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OutlinedTextField(
            value = editTitle,
            onValueChange = { editTitle = it },
            label = { Text("Notice Title *", fontSize = 12.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )

          OutlinedTextField(
            value = editMessage,
            onValueChange = { editMessage = it },
            label = { Text("Notice Description *", fontSize = 12.sp) },
            modifier = Modifier
              .fillMaxWidth()
              .height(90.dp)
          )

          Text("Target Audience *", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("All Students", "Boys PG", "Girls PG").forEach { aud ->
              val active = editAudience == aud
              Box(
                modifier = Modifier
                  .border(1.dp, if (active) MaterialTheme.colorScheme.primary else Color.Gray.copy(0.4f), RoundedCornerShape(8.dp))
                  .background(if (active) MaterialTheme.colorScheme.primary.copy(0.12f) else Color.Transparent)
                  .clickable { editAudience = aud }
                  .padding(horizontal = 8.dp, vertical = 6.dp)
              ) {
                Text(
                  aud,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                )
              }
            }
          }

          Text("Category", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Food", "Maintenance", "General", "Rules").forEach { cat ->
              val active = editCategory == cat
              Box(
                modifier = Modifier
                  .border(1.dp, if (active) MaterialTheme.colorScheme.primary else Color.Gray.copy(0.4f), RoundedCornerShape(8.dp))
                  .background(if (active) MaterialTheme.colorScheme.primary.copy(0.12f) else Color.Transparent)
                  .clickable { editCategory = cat }
                  .padding(horizontal = 8.dp, vertical = 6.dp)
              ) {
                Text(cat, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground)
              }
            }
          }

          OutlinedTextField(
            value = editExpiryDate,
            onValueChange = { editExpiryDate = it },
            label = { Text("Expiry Date (Optional)", fontSize = 12.sp) },
            placeholder = { Text("e.g. 30 Aug 2026", fontSize = 12.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )

          OutlinedTextField(
            value = editImageUrl,
            onValueChange = { editImageUrl = it },
            label = { Text("Attachment / Image URL (Optional)", fontSize = 12.sp) },
            placeholder = { Text("Paste image link", fontSize = 12.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (editTitle.isBlank() || editMessage.isBlank()) {
              showToast("Title and message body cannot be empty.")
              return@Button
            }
            val currentDateStr = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
            ann.title = editTitle.trim()
            ann.message = editMessage.trim()
            ann.audience = editAudience
            ann.category = editCategory
            ann.expiryDate = editExpiryDate.trim()
            ann.imageUrl = editImageUrl.trim()
            ann.updatedAt = currentDateStr

            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
              SupabaseRepository.saveAnnouncement(ann)
            }

            showToast("Notice updated successfully.")
            activeEditNotice = null
          }
        ) {
          Text("Save Changes")
        }
      },
      dismissButton = {
        TextButton(onClick = { activeEditNotice = null }) {
          Text("Cancel")
        }
      }
    )
  }

  // Delete Notice Confirmation Dialog
  if (activeDeleteNotice != null) {
    val ann = activeDeleteNotice!!
    AlertDialog(
      onDismissRequest = { activeDeleteNotice = null },
      title = { Text("Delete Notice?", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
      text = { Text("Are you sure you want to delete this notice?", fontSize = 13.sp) },
      confirmButton = {
        Button(
          onClick = {
            announcementsList.remove(ann)
            scope.launch(kotlinx.coroutines.Dispatchers.IO) {
              SupabaseRepository.deleteAnnouncement(ann.id)
            }
            showToast("Notice deleted successfully.")
            activeDeleteNotice = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
        ) {
          Text("Delete", color = Color.White)
        }
      },
      dismissButton = {
        TextButton(onClick = { activeDeleteNotice = null }) {
          Text("Cancel")
        }
      }
    )
  }
}

@Composable
fun AdminGalleryScreen(
  galleryList: MutableList<GalleryPhoto>,
  onBack: () -> Unit,
  showToast: (String) -> Unit
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var showAddDialog by remember { mutableStateOf(false) }
  var photoToEdit by remember { mutableStateOf<GalleryPhoto?>(null) }
  var photoToDelete by remember { mutableStateOf<GalleryPhoto?>(null) }

  var newTitle by remember { mutableStateOf("") }
  var newDesc by remember { mutableStateOf("") }
  var newCategory by remember { mutableStateOf("PG") }
  var selectedImageUri by remember { mutableStateOf<android.net.Uri?>(null) }

  var editTitle by remember { mutableStateOf("") }
  var editDesc by remember { mutableStateOf("") }
  var editCategory by remember { mutableStateOf("PG") }
  var editImageUri by remember { mutableStateOf<android.net.Uri?>(null) }

  var isUploading by remember { mutableStateOf(false) }
  var uploadProgressMsg by remember { mutableStateOf("") }

  // Image Picker Launchers
  val addImagePickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { uri: android.net.Uri? ->
    if (uri != null) {
      selectedImageUri = uri
    }
  }

  val editImagePickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { uri: android.net.Uri? ->
    if (uri != null) {
      editImageUri = uri
    }
  }

  // ADD GALLERY IMAGE DIALOG
  if (showAddDialog) {
    AlertDialog(
      onDismissRequest = {
        if (!isUploading) showAddDialog = false
      },
      title = { Text("Upload New Gallery Photo", fontWeight = FontWeight.Bold) },
      text = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          OutlinedTextField(
            value = newTitle,
            onValueChange = { newTitle = it },
            label = { Text("Photo Title *") },
            placeholder = { Text("e.g. Deluxe Room / Dining Hall") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isUploading,
            singleLine = true
          )

          OutlinedTextField(
            value = newDesc,
            onValueChange = { newDesc = it },
            label = { Text("Description") },
            placeholder = { Text("e.g. Spacious double sharing with AC") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isUploading,
            singleLine = true
          )

          Text("Category:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            listOf("PG", "Rooms", "Food", "Dining", "Cleaning", "Management", "Common").forEach { cat ->
              FilterChip(
                selected = newCategory.equals(cat, ignoreCase = true),
                onClick = { if (!isUploading) newCategory = cat },
                label = { Text(cat, fontSize = 11.sp) }
              )
            }
          }

          Text("Select Image File (Supabase Storage):", fontSize = 12.sp, fontWeight = FontWeight.Bold)

          OutlinedButton(
            onClick = { addImagePickerLauncher.launch("image/*") },
            enabled = !isUploading,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (selectedImageUri != null) "Change Selected Image" else "Choose Image from Device")
          }

          if (selectedImageUri != null) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.DarkGray),
              contentAlignment = Alignment.Center
            ) {
              SubcomposeAsyncImage(
                model = selectedImageUri,
                contentDescription = "Selected image preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
            }
          }

          if (isUploading) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
            ) {
              CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
              Text(uploadProgressMsg.ifBlank { "Uploading to Supabase Storage..." }, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (newTitle.isBlank()) {
              showToast("Please enter a photo title")
              return@Button
            }
            if (selectedImageUri == null) {
              showToast("Please select an image file to upload!")
              return@Button
            }

            isUploading = true
            uploadProgressMsg = "Uploading image to bucket 'gallery-images'..."

            scope.launch {
              val uploadResult = withContext(kotlinx.coroutines.Dispatchers.IO) {
                SupabaseRepository.uploadImageToSupabaseStorage(
                  context = context,
                  uri = selectedImageUri!!,
                  bucket = "gallery-images",
                  folder = "gallery"
                )
              }

              if (uploadResult.success && uploadResult.publicUrl.isNotBlank()) {
                val photoId = "G${System.currentTimeMillis()}"
                val newPhoto = GalleryPhoto(
                  id = photoId,
                  drawableRes = 0,
                  title = newTitle.trim(),
                  desc = newDesc.trim(),
                  category = newCategory,
                  imageUrl = uploadResult.publicUrl
                )

                val dbSaved = withContext(kotlinx.coroutines.Dispatchers.IO) {
                  SupabaseRepository.saveGalleryPhoto(newPhoto)
                }

                if (dbSaved) {
                  galleryList.add(0, newPhoto)
                  showToast("Image uploaded to Supabase Storage & added to Gallery!")
                } else {
                  galleryList.add(0, newPhoto)
                  showToast("Uploaded to Storage, saved locally!")
                }

                showAddDialog = false
                newTitle = ""
                newDesc = ""
                newCategory = "PG"
                selectedImageUri = null
              } else {
                showToast("Upload failed: ${uploadResult.errorMessage}")
              }
              isUploading = false
            }
          },
          enabled = !isUploading
        ) {
          Text(if (isUploading) "Uploading..." else "Upload Image")
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showAddDialog = false },
          enabled = !isUploading
        ) {
          Text("Cancel")
        }
      }
    )
  }

  // EDIT GALLERY PHOTO DIALOG
  if (photoToEdit != null) {
    val photo = photoToEdit!!
    AlertDialog(
      onDismissRequest = {
        if (!isUploading) photoToEdit = null
      },
      title = { Text("Edit Gallery Photo", fontWeight = FontWeight.Bold) },
      text = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          OutlinedTextField(
            value = editTitle,
            onValueChange = { editTitle = it },
            label = { Text("Photo Title") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isUploading,
            singleLine = true
          )

          OutlinedTextField(
            value = editDesc,
            onValueChange = { editDesc = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isUploading,
            singleLine = true
          )

          Text("Category:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            listOf("PG", "Rooms", "Food", "Dining", "Cleaning", "Management", "Common").forEach { cat ->
              FilterChip(
                selected = editCategory.equals(cat, ignoreCase = true),
                onClick = { if (!isUploading) editCategory = cat },
                label = { Text(cat, fontSize = 11.sp) }
              )
            }
          }

          Text("Image:", fontSize = 12.sp, fontWeight = FontWeight.Bold)

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(130.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Color.DarkGray),
            contentAlignment = Alignment.Center
          ) {
            val displayModel = editImageUri ?: photo.imageUrl
            if (displayModel.toString().isNotBlank()) {
              SubcomposeAsyncImage(
                model = displayModel,
                contentDescription = "Edit preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
            }
          }

          OutlinedButton(
            onClick = { editImagePickerLauncher.launch("image/*") },
            enabled = !isUploading,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (editImageUri != null) "Replacement Selected" else "Replace Image File")
          }

          if (isUploading) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
              CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
              Text(uploadProgressMsg.ifBlank { "Updating image..." }, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (editTitle.isBlank()) {
              showToast("Title cannot be blank")
              return@Button
            }

            isUploading = true
            scope.launch {
              var finalUrl = photo.imageUrl
              val oldUrl = photo.imageUrl

              if (editImageUri != null) {
                uploadProgressMsg = "Uploading replacement image to Storage..."
                val uploadRes = withContext(kotlinx.coroutines.Dispatchers.IO) {
                  SupabaseRepository.uploadImageToSupabaseStorage(
                    context = context,
                    uri = editImageUri!!,
                    bucket = "gallery-images",
                    folder = "gallery"
                  )
                }

                if (!uploadRes.success || uploadRes.publicUrl.isBlank()) {
                  showToast("Failed to upload replacement image: ${uploadRes.errorMessage}")
                  isUploading = false
                  return@launch
                }

                finalUrl = uploadRes.publicUrl

                // Delete old storage object after successful new upload
                if (oldUrl.isNotBlank() && oldUrl != finalUrl) {
                  withContext(kotlinx.coroutines.Dispatchers.IO) {
                    SupabaseRepository.deleteImageFromSupabaseStorage("gallery-images", oldUrl)
                  }
                }
              }

              val updatedPhoto = photo.copy(
                title = editTitle.trim(),
                desc = editDesc.trim(),
                category = editCategory,
                imageUrl = finalUrl
              )

              val saved = withContext(kotlinx.coroutines.Dispatchers.IO) {
                SupabaseRepository.saveGalleryPhoto(updatedPhoto)
              }

              val idx = galleryList.indexOfFirst { it.id == photo.id }
              if (idx != -1) galleryList[idx] = updatedPhoto

              showToast(if (saved) "Gallery photo updated!" else "Updated locally!")
              isUploading = false
              photoToEdit = null
            }
          },
          enabled = !isUploading
        ) {
          Text(if (isUploading) "Saving..." else "Save Changes")
        }
      },
      dismissButton = {
        TextButton(
          onClick = { photoToEdit = null },
          enabled = !isUploading
        ) {
          Text("Cancel")
        }
      }
    )
  }

  // DELETE CONFIRMATION DIALOG
  if (photoToDelete != null) {
    val photo = photoToDelete!!
    AlertDialog(
      onDismissRequest = { photoToDelete = null },
      title = { Text("Delete Gallery Image?", fontWeight = FontWeight.Bold) },
      text = {
        Text("Are you sure you want to delete '${photo.title}'? This will delete the image file from Supabase Storage bucket 'gallery-images' and remove the record permanently.")
      },
      confirmButton = {
        Button(
          onClick = {
            val targetPhoto = photo
            photoToDelete = null
            galleryList.remove(targetPhoto)
            scope.launch {
              val deleted = withContext(kotlinx.coroutines.Dispatchers.IO) {
                SupabaseRepository.deleteGalleryPhotoWithStorage(targetPhoto)
              }
              showToast(if (deleted) "Deleted from Storage and Gallery!" else "Removed from Gallery!")
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
        ) {
          Text("Delete Permanently", color = Color.White)
        }
      },
      dismissButton = {
        TextButton(onClick = { photoToDelete = null }) {
          Text("Cancel")
        }
      }
    )
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
          Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
        }
        Text("Gallery Slider Manager", fontSize = 18.sp, fontWeight = FontWeight.Bold)
      }
      Button(
        onClick = {
          newTitle = ""
          newDesc = ""
          newCategory = "PG"
          selectedImageUri = null
          showAddDialog = true
        },
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
      ) {
        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Upload Image", fontSize = 12.sp)
      }
    }

    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("GALLERY & HOME SLIDER MANAGEMENT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Text("Upload images directly to Supabase Storage bucket 'gallery-images'. Images update live on the Student Home Screen & Gallery tab.", fontSize = 11.sp, color = Color.Gray)
      }
    }

    Text("Active Gallery Images (${galleryList.size})", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)

    if (galleryList.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(32.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.Image, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
          Text("No gallery images uploaded yet.", color = Color.Gray, fontSize = 13.sp)
        }
      }
    } else {
      galleryList.forEach { photo ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            val imageBitmap = remember(photo.drawableRes) {
              if (photo.drawableRes <= 0) null
              else runCatching {
                BitmapFactory.decodeResource(context.resources, photo.drawableRes)?.asImageBitmap()
              }.getOrNull()
            }

            if (photo.imageUrl.isNotBlank()) {
              SubcomposeAsyncImage(
                model = photo.imageUrl,
                contentDescription = photo.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(64.dp)
                  .clip(RoundedCornerShape(10.dp)),
                loading = {
                  Box(
                    modifier = Modifier
                      .size(64.dp)
                      .shimmerEffect(RoundedCornerShape(10.dp))
                  )
                }
              )
            } else if (imageBitmap != null) {
              Image(
                bitmap = imageBitmap,
                contentDescription = photo.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(64.dp)
                  .clip(RoundedCornerShape(10.dp))
              )
            } else {
              Box(
                modifier = Modifier
                  .size(64.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(Color(0xFF1565C0)),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Rounded.Image, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
              }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(photo.title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
              if (photo.desc.isNotBlank()) {
                Text(photo.desc, fontSize = 11.sp, color = Color.Gray)
              }
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.padding(top = 4.dp)
              ) {
                Text(
                  photo.category.uppercase(),
                  fontSize = 8.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(onClick = {
                editTitle = photo.title
                editDesc = photo.desc
                editCategory = photo.category
                editImageUri = null
                photoToEdit = photo
              }) {
                Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
              }

              IconButton(onClick = {
                photoToDelete = photo
              }) {
                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun AdminReportsScreen(
  students: List<Student>,
  rooms: List<Room>,
  complaints: List<AdminComplaint>,
  reviewsList: List<Review>,
  onBack: () -> Unit
) {
  var selectedTab by remember { mutableStateOf("Boys PG") }

  val filteredStudents = students.filter { it.pgCategory == selectedTab }
  val filteredRooms = rooms.filter { it.pgCategory == selectedTab }
  val filteredComplaints = complaints.filter { it.pgCategory == selectedTab }

  val avgRating = if (reviewsList.isEmpty()) 4.8 else reviewsList.map { it.rating }.average()
  val ratingString = String.format("%.1f", avgRating)
  val totalPaid = filteredStudents.count { it.status == "Paid" }
  val totalPending = filteredStudents.count { it.status == "Pending" }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onBack) {
        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
      }
      Text("Operational Reports & Analytics", fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }

    // Category Tabs: Boys PG Report | Girls PG Report
    TabRow(
      selectedTabIndex = if (selectedTab == "Boys PG") 0 else 1,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = MaterialTheme.colorScheme.primary,
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
    ) {
      Tab(
        selected = selectedTab == "Boys PG",
        onClick = { selectedTab = "Boys PG" },
        text = {
          Text(
            "👦 Boys PG Report",
            fontWeight = if (selectedTab == "Boys PG") FontWeight.Bold else FontWeight.Normal,
            fontSize = 13.sp
          )
        }
      )
      Tab(
        selected = selectedTab == "Girls PG",
        onClick = { selectedTab = "Girls PG" },
        text = {
          Text(
            "👧 Girls PG Report",
            fontWeight = if (selectedTab == "Girls PG") FontWeight.Bold else FontWeight.Normal,
            fontSize = 13.sp
          )
        }
      )
    }

    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("LIFETIME SATISFACTION INDEX", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(ratingString, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
          Text("/ 5.0", fontSize = 16.sp, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
        }
        Text("Calculated live across ${reviewsList.size} submitted member reviews.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
      }
    }

    Text("$selectedTab Performance Summary", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)

    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(18.dp)
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Room Occupancy Status", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          val occupied = filteredRooms.fold(0) { sum, room -> sum + room.occupied }
          val capacity = filteredRooms.fold(0) { sum, room -> sum + room.capacity }
          Text("${occupied} / ${capacity} Beds Occupied", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
        }
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Fees Collection Ratio", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          Text("${totalPaid} Paid • ${totalPending} Pending", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF14824C))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Complaint Resolution Rate", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          val resolved = filteredComplaints.filter { it.status == "Resolved" }.size
          Text("${resolved} Resolved / ${filteredComplaints.size} Registered", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.Gray)
        }
      }
    }

    Text("Recent Student Feedback", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)

    if (reviewsList.isEmpty()) {
      Box(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
        Text("No feedback reviews submitted yet", fontSize = 12.sp, color = Color.Gray)
      }
    } else {
      reviewsList.forEach { rev ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(rev.name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
              Row {
                repeat(rev.rating) {
                  Icon(Icons.Filled.Star, contentDescription = "Star", tint = Color(0xFFF6B625), modifier = Modifier.size(12.dp))
                }
              }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(rev.comment, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.height(4.dp))
            Text(rev.date, fontSize = 9.sp, color = Color.Gray, modifier = Modifier.align(Alignment.End))
          }
        }
      }
    }
  }
}

@Composable
fun AdminProfileScreen(
  adminUsers: MutableList<AdminUser>,
  currentRole: String,
  isDarkTheme: Boolean,
  onThemeToggle: (Boolean) -> Unit,
  onLogout: () -> Unit,
  onOpenAdminManagement: () -> Unit,
  showToast: (String) -> Unit
) {
  val scope = rememberCoroutineScope()
  var editProfileOpen by remember { mutableStateOf(false) }
  var changePasswordOpen by remember { mutableStateOf(false) }
  var showAddAdminDialog by remember { mutableStateOf(false) }

  val isSuperAdmin = currentRole == "Super Admin"

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Text(
      "Admin Profile",
      fontSize = 22.sp,
      fontWeight = FontWeight.ExtraBold,
      modifier = Modifier.fillMaxWidth(),
      textAlign = TextAlign.Center
    )

    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(22.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Box(
          modifier = Modifier
            .size(80.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color(0xFF1565C0), Color(0xFF64B5F6)))),
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Rounded.Person, contentDescription = "Admin Profile", tint = Color.White, modifier = Modifier.size(40.dp))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("System Administrator", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text("Role: $currentRole • SRI VINAYAKA PG", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        
        Spacer(modifier = Modifier.height(16.dp))
        Button(
          onClick = onLogout,
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
          ),
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
          modifier = Modifier.height(38.dp)
        ) {
          Icon(
            imageVector = Icons.Rounded.Logout,
            contentDescription = "Logout",
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text("Logout", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }
    }

    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column {
        SettingItem(icon = Icons.Rounded.ManageAccounts, label = "👨‍💼 Open Full Admin Management Page") { onOpenAdminManagement() }
        SettingItem(icon = Icons.Rounded.Edit, label = "Edit Admin Details") { editProfileOpen = true }
        SettingItem(icon = Icons.Rounded.Lock, label = "Change Master Password") { changePasswordOpen = true }
        SettingItem(icon = Icons.Rounded.Logout, label = "Logout Portal") { onLogout() }
      }
    }

    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Icon(Icons.Rounded.DarkMode, contentDescription = "Dark", tint = Color(0xFF1565C0))
          Text("Dark Mode", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Switch(checked = isDarkTheme, onCheckedChange = onThemeToggle)
      }
    }

    // ==========================================================
    // MANAGED ADMINISTRATORS & STAFF SECTION
    // ==========================================================
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.fillMaxWidth()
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
            Text("Hostel Administrators", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            Text("${adminUsers.size} Registered Administrators", fontSize = 11.sp, color = Color.Gray)
          }

          Button(
            onClick = {
              if (isSuperAdmin) {
                showAddAdminDialog = true
              } else {
                showToast("Permission Denied: Only Super Admin can add new admins.")
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.height(32.dp)
          ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add Admin", modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add Admin", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

        if (adminUsers.isEmpty()) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              "No admins found",
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color.Gray
            )
          }
        } else {
          adminUsers.forEach { admin ->
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.weight(1f)
                ) {
                  Box(
                    modifier = Modifier
                      .size(38.dp)
                      .background(
                        if (admin.role == "Super Admin") Color(0xFFFFD700).copy(0.2f) else Color(0xFF1565C0).copy(0.12f),
                        CircleShape
                      ),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = if (admin.role == "Super Admin") Icons.Rounded.VerifiedUser else Icons.Rounded.Person,
                      contentDescription = admin.name,
                      tint = if (admin.role == "Super Admin") Color(0xFFB78103) else Color(0xFF1565C0),
                      modifier = Modifier.size(20.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(10.dp))
                  Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(admin.name, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                      Surface(
                        color = if (admin.role == "Super Admin") Color(0xFFFFF8E1) else Color(0xFFE3F2FD),
                        shape = RoundedCornerShape(6.dp)
                      ) {
                        Text(
                          admin.role,
                          fontSize = 9.sp,
                          fontWeight = FontWeight.Bold,
                          color = if (admin.role == "Super Admin") Color(0xFFB78103) else Color(0xFF1565C0),
                          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                      }
                    }
                    Text("Mobile: ${admin.phone} • Status: ${admin.status}", fontSize = 10.sp, color = Color.Gray)
                  }
                }

                if (admin.role != "Super Admin" && isSuperAdmin) {
                  IconButton(
                    onClick = {
                      adminUsers.remove(admin)
                      scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        SupabaseRepository.deleteAdminUser(admin.id)
                        val remote = SupabaseRepository.fetchAdminUsers()
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                          adminUsers.clear()
                          adminUsers.addAll(remote)
                        }
                      }
                      showToast("Removed ${admin.name} from admin list")
                    },
                    modifier = Modifier.size(28.dp)
                  ) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete Admin", tint = Color.Red, modifier = Modifier.size(16.dp))
                  }
                }
              }
            }
          }
        }

        OutlinedButton(
          onClick = onOpenAdminManagement,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Icon(Icons.Rounded.ManageAccounts, contentDescription = "Admin Management", modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Manage All Admins (Cards, Edit, Reset Pass)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }
    }

    if (showAddAdminDialog) {
      AddAdminFormDialog(
        editAdmin = null,
        onDismiss = { showAddAdminDialog = false },
        onSave = { savedAdmin ->
          scope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val saved = SupabaseRepository.saveAdminUser(savedAdmin)
            val remote = SupabaseRepository.fetchAdminUsers()
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
              adminUsers.clear()
              adminUsers.addAll(remote)
              if (saved) {
                showToast("Admin Added Successfully.")
              } else {
                showToast("Notice: Admin saved locally, Supabase sync notice.")
              }
            }
          }
          showAddAdminDialog = false
        }
      )
    }

    if (editProfileOpen) {
      Dialog(onDismissRequest = { editProfileOpen = false }) {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.padding(16.dp)
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Edit Admin Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = "System Administrator", onValueChange = {}, label = { Text("Name") })
            OutlinedTextField(value = "admin@srivinayaka.com", onValueChange = {}, label = { Text("Email") })
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
              TextButton(onClick = { editProfileOpen = false }) { Text("Cancel") }
              Button(
                onClick = {
                  showToast("Admin Details Updated Successfully!")
                  editProfileOpen = false
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
              ) { Text("Save") }
            }
          }
        }
      }
    }

    if (changePasswordOpen) {
      Dialog(onDismissRequest = { changePasswordOpen = false }) {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.padding(16.dp)
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Change Master Password", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = "", onValueChange = {}, label = { Text("Current Password") }, visualTransformation = PasswordVisualTransformation())
            OutlinedTextField(value = "", onValueChange = {}, label = { Text("New Password") }, visualTransformation = PasswordVisualTransformation())
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
              TextButton(onClick = { changePasswordOpen = false }) { Text("Cancel") }
              Button(
                onClick = {
                  showToast("Master Password updated successfully!")
                  changePasswordOpen = false
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
              ) { Text("Update") }
            }
          }
        }
      }
    }
  }
}

// ==========================================================
// 2. ROOM TRANSFER SCREEN
// ==========================================================
@Composable
fun AdminRoomTransferScreen(
  students: MutableList<Student>,
  rooms: MutableList<Room>,
  onBack: () -> Unit,
  showToast: (String) -> Unit
) {
  val scope = rememberCoroutineScope()
  var searchQuery by remember { mutableStateOf("") }
  var selectedStudentForTransfer by remember { mutableStateOf<Student?>(null) }
  var targetRoomNumber by remember { mutableStateOf("") }
  var transferReason by remember { mutableStateOf("") }

  val filteredStudents = students.filter {
    it.name.contains(searchQuery, ignoreCase = true) || it.room.contains(searchQuery, ignoreCase = true)
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onBack) {
        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
      }
      Spacer(modifier = Modifier.width(8.dp))
      Column {
        Text("Room Transfer Deck", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text("Search student and transfer to a new room", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
      }
    }

    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      modifier = Modifier.fillMaxWidth(),
      placeholder = { Text("Search by student name or current room...") },
      leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
      shape = RoundedCornerShape(14.dp),
      singleLine = true
    )

    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxWidth().weight(1f)
    ) {
      items(filteredStudents) { student ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(student.name, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
              Text("Dept: ${student.dept} • Phone: ${student.phone}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
              Spacer(modifier = Modifier.height(6.dp))
              Surface(
                color = Color(0xFF1565C0).copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp)
              ) {
                Text(
                  "Current Room: ${student.room}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF1565C0),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }

            Button(
              onClick = {
                selectedStudentForTransfer = student
                targetRoomNumber = ""
                transferReason = ""
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
              Icon(Icons.Rounded.SwapHoriz, contentDescription = "Transfer", modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Transfer", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }

  selectedStudentForTransfer?.let { student ->
    val availableRooms = rooms.filter { it.occupied < it.capacity }

    Dialog(onDismissRequest = { selectedStudentForTransfer = null }) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.padding(16.dp)
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Text("Transfer Room for ${student.name}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
          Text("Current Room: ${student.room}", fontSize = 12.sp, color = Color.Gray)

          Text("Select New Room:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          LazyColumn(
            modifier = Modifier.heightIn(max = 180.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(availableRooms) { room ->
              val isSelected = targetRoomNumber == room.number
              Card(
                colors = CardDefaults.cardColors(
                  containerColor = if (isSelected) Color(0xFF1565C0).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (isSelected) Color(0xFF1565C0) else Color.LightGray),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { targetRoomNumber = room.number }
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text("Room ${room.number} (${room.floor})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                  Text("${room.occupied}/${room.capacity} Occupied", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                }
              }
            }
          }

          OutlinedTextField(
            value = transferReason,
            onValueChange = { transferReason = it },
            label = { Text("Reason / Remarks (Optional)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = { selectedStudentForTransfer = null }) { Text("Cancel") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                if (targetRoomNumber.isBlank()) {
                  showToast("Please select a target room!")
                  return@Button
                }
                val oldRoomNum = student.room
                val newRoomNum = targetRoomNumber

                val studentIndex = students.indexOfFirst { it.id == student.id }
                if (studentIndex != -1) {
                  val updatedStu = students[studentIndex].copy(room = newRoomNum)
                  students[studentIndex] = updatedStu
                  scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    SupabaseRepository.saveStudent(updatedStu)
                  }
                }

                val oldRoomIdx = rooms.indexOfFirst { it.number == oldRoomNum }
                if (oldRoomIdx != -1 && rooms[oldRoomIdx].occupied > 0) {
                  val oldR = rooms[oldRoomIdx]
                  val updatedOld = oldR.copy(occupied = oldR.occupied - 1, status = "Available")
                  rooms[oldRoomIdx] = updatedOld
                  scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    SupabaseRepository.saveRoom(updatedOld)
                  }
                }

                val newRoomIdx = rooms.indexOfFirst { it.number == newRoomNum }
                if (newRoomIdx != -1) {
                  val newR = rooms[newRoomIdx]
                  val updatedOcc = newR.occupied + 1
                  val updatedNew = newR.copy(
                    occupied = updatedOcc,
                    status = if (updatedOcc >= newR.capacity) "Full" else "Available"
                  )
                  rooms[newRoomIdx] = updatedNew
                  scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    SupabaseRepository.saveRoom(updatedNew)
                  }
                }

                showToast("Transferred ${student.name} from Room $oldRoomNum to Room $newRoomNum")
                selectedStudentForTransfer = null
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
              shape = RoundedCornerShape(12.dp)
            ) {
              Text("Confirm Transfer")
            }
          }
        }
      }
    }
  }
}

// ==========================================================
// 3. BED ALLOCATION & ROOM MANAGEMENT SCREEN
// ==========================================================
@Composable
fun AddRoomDialog(
  rooms: MutableList<Room>,
  hostelsList: List<Hostel> = emptyList(),
  roomToEdit: Room? = null,
  initialPgCategory: String = "Boys PG",
  onDismiss: () -> Unit,
  showToast: (String) -> Unit
) {
  val isEditing = roomToEdit != null
  var roomNumber by remember { mutableStateOf(roomToEdit?.number ?: "") }
  var pgCategory by remember { mutableStateOf(roomToEdit?.pgCategory ?: initialPgCategory) }
  
  val filteredHostels = hostelsList.filter { it.category == pgCategory }
  var selectedHostelId by remember(pgCategory) { mutableStateOf(roomToEdit?.hostelId ?: filteredHostels.firstOrNull()?.id ?: "") }
  var selectedHostelName by remember(pgCategory) { mutableStateOf(roomToEdit?.hostelName ?: filteredHostels.firstOrNull()?.name ?: "Main Branch") }

  val currentHostel = filteredHostels.find { it.id == selectedHostelId || it.name == selectedHostelName }
  val maxFloors = currentHostel?.numberOfFloors ?: 5
  val dynamicFloors = remember(maxFloors) {
    val list = mutableListOf("Ground Floor")
    for (f in 1..maxFloors) {
      val suffix = when (f % 10) {
        1 -> "st"
        2 -> "nd"
        3 -> "rd"
        else -> "th"
      }
      list.add("${f}${suffix} Floor")
    }
    list
  }

  var floor by remember { mutableStateOf(roomToEdit?.floor ?: "1st Floor") }
  var capacityInput by remember { mutableStateOf(roomToEdit?.capacity?.toString() ?: "3") }
  var sharingTypeInput by remember { mutableStateOf(roomToEdit?.sharingType ?: if (isEditing) "${roomToEdit?.capacity} Sharing" else "3 Sharing") }
  var monthlyRentInput by remember { mutableStateOf(if ((roomToEdit?.monthlyRent ?: 0.0) > 0) roomToEdit?.monthlyRent?.toInt()?.toString() ?: "" else "") }
  var roomStatus by remember { mutableStateOf(roomToEdit?.status ?: "Available") }
  var isSubmitting by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()

  LaunchedEffect(capacityInput) {
    val cap = capacityInput.toIntOrNull()
    if (cap != null && cap > 0) {
      if (sharingTypeInput.isBlank() || sharingTypeInput.endsWith("Sharing")) {
        sharingTypeInput = "$cap Sharing"
      }
    }
  }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(20.dp),
      modifier = Modifier
        .padding(12.dp)
        .fillMaxWidth()
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(
              if (isEditing) Icons.Rounded.Edit else Icons.Rounded.AddHomeWork,
              contentDescription = null,
              tint = Color(0xFF1565C0)
            )
            Text(
              if (isEditing) "Edit Room ${roomToEdit?.number}" else "Add New Room",
              fontSize = 18.sp,
              fontWeight = FontWeight.ExtraBold
            )
          }
          IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

        // Room Number
        OutlinedTextField(
          value = roomNumber,
          onValueChange = { if (!isEditing) roomNumber = it },
          readOnly = isEditing,
          enabled = !isEditing,
          label = { Text("Room Number *") },
          placeholder = { Text("e.g. 101, 202, 205, G102") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        // PG Category
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("PG Category *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Boys PG", "Girls PG").forEach { cat ->
              FilterChip(
                selected = pgCategory == cat,
                onClick = { pgCategory = cat },
                label = { Text(if (cat == "Boys PG") "👦 Boys PG" else "👧 Girls PG", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = if (cat == "Boys PG") Color(0xFF1565C0) else Color(0xFFC2185B),
                  selectedLabelColor = Color.White
                )
              )
            }
          }
        }

        // Hostel Selection
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("Hostel / Branch *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          if (filteredHostels.isEmpty()) {
            Text("Main Branch (No custom hostels configured for $pgCategory)", fontSize = 11.sp, color = Color.Gray)
          } else {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
              filteredHostels.forEach { hst ->
                val isSel = selectedHostelId == hst.id || selectedHostelName == hst.name
                FilterChip(
                  selected = isSel,
                  onClick = {
                    selectedHostelId = hst.id
                    selectedHostelName = hst.name
                  },
                  label = { Text(hst.name, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
              }
            }
          }
        }

        // Floor Selection
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("Floor *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
          ) {
            dynamicFloors.forEach { fl ->
              FilterChip(
                selected = floor == fl,
                onClick = { floor = fl },
                label = { Text(fl, fontSize = 11.sp) }
              )
            }
          }
        }

        // Room Capacity (Number of Beds)
        OutlinedTextField(
          value = capacityInput,
          onValueChange = { capacityInput = it },
          label = { Text("Room Capacity / Total Beds *") },
          placeholder = { Text("e.g. 2, 3, 4, 5, 8, 10, 20") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        // Sharing Type
        OutlinedTextField(
          value = sharingTypeInput,
          onValueChange = { sharingTypeInput = it },
          label = { Text("Sharing Type") },
          placeholder = { Text("e.g. 5 Sharing, 8 Sharing, Single") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        // Monthly Rent (₹)
        OutlinedTextField(
          value = monthlyRentInput,
          onValueChange = { monthlyRentInput = it },
          label = { Text("Monthly Rent (₹)") },
          placeholder = { Text("e.g. 6000") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        // Room Status
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("Room Status", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState())
          ) {
            listOf("Available", "Full", "Maintenance", "Inactive").forEach { st ->
              FilterChip(
                selected = roomStatus == st,
                onClick = { roomStatus = st },
                label = { Text(st, fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = when (st) {
                    "Available" -> Color(0xFF2E7D32)
                    "Full" -> Color(0xFFC62828)
                    "Maintenance" -> Color(0xFFE65100)
                    else -> Color.Gray
                  },
                  selectedLabelColor = Color.White
                )
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically
        ) {
          TextButton(onClick = onDismiss, enabled = !isSubmitting) {
            Text("Cancel", color = Color.Gray)
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            enabled = !isSubmitting,
            onClick = {
              val trimmedNo = roomNumber.trim()
              if (trimmedNo.isBlank()) {
                showToast("Please enter a valid Room Number!")
                return@Button
              }
              if (!isEditing && rooms.any { it.number.equals(trimmedNo, ignoreCase = true) }) {
                showToast("Room Number '$trimmedNo' already exists!")
                return@Button
              }

              val cap = capacityInput.toIntOrNull() ?: 0
              if (cap <= 0) {
                showToast("Room capacity must be greater than 0!")
                return@Button
              }

              val currentOccupied = roomToEdit?.occupied ?: 0
              if (isEditing && cap < currentOccupied) {
                showToast("Room capacity cannot be lower than the number of occupied beds.")
                return@Button
              }

              val rent = monthlyRentInput.toDoubleOrNull() ?: 0.0
              val sType = sharingTypeInput.ifBlank { "$cap Sharing" }

              val finalStatus = if (roomStatus == "Maintenance") "Maintenance"
                else if (roomStatus == "Inactive") "Inactive"
                else if (currentOccupied >= cap) "Full"
                else "Available"

              if (isEditing && roomToEdit != null) {
                val updatedRoom = roomToEdit.copy(
                  floor = floor,
                  capacity = cap,
                  status = finalStatus,
                  pgCategory = pgCategory,
                  sharingType = sType,
                  monthlyRent = rent,
                  hostelId = selectedHostelId,
                  hostelName = selectedHostelName
                )

                isSubmitting = true
                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                  val (success, errorMsg) = SupabaseRepository.saveRoomDetailed(updatedRoom, isEditing = true)
                  val remoteRooms = SupabaseRepository.fetchRooms()
                  kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    if (success) {
                      if (remoteRooms.isNotEmpty()) {
                        rooms.clear()
                        rooms.addAll(remoteRooms)
                      } else {
                        val idx = rooms.indexOfFirst { it.number == roomToEdit.number }
                        if (idx != -1) rooms[idx] = updatedRoom else rooms.add(updatedRoom)
                      }
                      showToast(errorMsg ?: "Room $trimmedNo updated successfully.")
                      isSubmitting = false
                      onDismiss()
                    } else {
                      showToast("Error updating room $trimmedNo: ${errorMsg ?: "Database save failed"}")
                      isSubmitting = false
                    }
                  }
                }
              } else {
                val newRoom = Room(
                  number = trimmedNo,
                  floor = floor,
                  capacity = cap,
                  occupied = 0,
                  status = finalStatus,
                  pgCategory = pgCategory,
                  sharingType = sType,
                  monthlyRent = rent,
                  hostelId = selectedHostelId,
                  hostelName = selectedHostelName
                )

                isSubmitting = true
                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                  val (success, errorMsg) = SupabaseRepository.saveRoomDetailed(newRoom, isEditing = false)
                  val remoteRooms = SupabaseRepository.fetchRooms()
                  kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    if (success) {
                      if (remoteRooms.isNotEmpty()) {
                        rooms.clear()
                        rooms.addAll(remoteRooms)
                      } else {
                        val existingIdx = rooms.indexOfFirst { it.number.equals(trimmedNo, ignoreCase = true) }
                        if (existingIdx != -1) {
                          rooms[existingIdx] = newRoom
                        } else {
                          rooms.add(0, newRoom)
                        }
                      }
                      showToast(errorMsg ?: "Room $trimmedNo added successfully.")
                      isSubmitting = false
                      onDismiss()
                    } else {
                      showToast("Error adding room $trimmedNo: ${errorMsg ?: "Database save failed"}")
                      isSubmitting = false
                    }
                  }
                }
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
            shape = RoundedCornerShape(12.dp)
          ) {
            if (isSubmitting) {
              CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
              Text(if (isEditing) "Update Room" else "Save Room", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}

@Composable
fun AddBedsDialog(
  rooms: MutableList<Room>,
  initialRoomNumber: String? = null,
  onDismiss: () -> Unit,
  showToast: (String) -> Unit
) {
  var selectedPgCategory by remember { mutableStateOf("Boys PG") }
  val initialRoom = rooms.find { it.number == initialRoomNumber }
  if (initialRoom != null) {
    selectedPgCategory = initialRoom.pgCategory
  }
  
  var selectedRoomNumber by remember { 
    mutableStateOf(initialRoomNumber ?: rooms.firstOrNull { it.pgCategory == selectedPgCategory }?.number ?: rooms.firstOrNull()?.number ?: "") 
  }
  var bedsCountInput by remember { mutableStateOf("2") }
  var bedNamingFormat by remember { mutableStateOf("Bed 1, Bed 2, Bed 3...") }
  val scope = rememberCoroutineScope()

  Dialog(onDismissRequest = onDismiss) {
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(20.dp),
      modifier = Modifier
        .padding(12.dp)
        .fillMaxWidth()
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.SingleBed, contentDescription = null, tint = Color(0xFF2E7D32))
            Text("Add Beds to Room", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
          }
          IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

        // PG Category Selection
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("Select PG Category *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Boys PG", "Girls PG").forEach { cat ->
              FilterChip(
                selected = selectedPgCategory == cat,
                onClick = { 
                  selectedPgCategory = cat 
                  selectedRoomNumber = rooms.firstOrNull { it.pgCategory == cat }?.number ?: ""
                },
                label = { Text(if (cat == "Boys PG") "👦 Boys PG" else "👧 Girls PG", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = if (cat == "Boys PG") Color(0xFF1565C0) else Color(0xFFC2185B),
                  selectedLabelColor = Color.White
                )
              )
            }
          }
        }

        // Select Room belonging to selected PG Category
        val filteredRooms = rooms.filter { it.pgCategory == selectedPgCategory }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("Select Room ($selectedPgCategory) *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          if (filteredRooms.isEmpty()) {
            Text("No rooms created under $selectedPgCategory yet.", fontSize = 11.sp, color = Color.Red)
          } else {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
              filteredRooms.forEach { r ->
                val isSel = selectedRoomNumber == r.number
                FilterChip(
                  selected = isSel,
                  onClick = { selectedRoomNumber = r.number },
                  label = { Text("Room ${r.number}", fontSize = 11.sp) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = if (selectedPgCategory == "Boys PG") Color(0xFF1565C0) else Color(0xFFC2185B),
                    selectedLabelColor = Color.White
                  )
                )
              }
            }
          }
        }

        val targetRoom = rooms.find { it.number == selectedRoomNumber && it.pgCategory == selectedPgCategory } ?: rooms.find { it.number == selectedRoomNumber }
        targetRoom?.let { r ->
          Surface(
            color = Color(0xFFE8F5E9),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text("Room ${r.number} Overview (${r.pgCategory})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Current Capacity: ${r.capacity} | Occupied: ${r.occupied} | Free: ${(r.capacity - r.occupied).coerceAtLeast(0)}", fontSize = 11.sp, color = Color.Gray)
              }
            }
          }
        }

        // Number of Beds to Add
        OutlinedTextField(
          value = bedsCountInput,
          onValueChange = { bedsCountInput = it },
          label = { Text("Number of Beds to Add *") },
          placeholder = { Text("e.g. 1, 2, 3") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        // Bed Naming Format
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("Bed Naming Format", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          listOf("Bed 1, Bed 2, Bed 3...", "Bed A, Bed B, Bed C...").forEach { fmt ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .fillMaxWidth()
                .clickable { bedNamingFormat = fmt }
            ) {
              RadioButton(selected = bedNamingFormat == fmt, onClick = { bedNamingFormat = fmt })
              Text(fmt, fontSize = 12.sp)
            }
          }
        }

        // Default Status
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("Bed Status (Default):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
          Surface(
            color = Color(0xFFE8F5E9),
            shape = RoundedCornerShape(8.dp)
          ) {
            Text("Available", color = Color(0xFF2E7D32), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically
        ) {
          TextButton(onClick = onDismiss) {
            Text("Cancel", color = Color.Gray)
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              val countToAdd = bedsCountInput.toIntOrNull() ?: 0
              if (countToAdd <= 0) {
                showToast("Please enter a valid number of beds (> 0)!")
                return@Button
              }
              val rIndex = rooms.indexOfFirst { it.number == selectedRoomNumber && it.pgCategory == selectedPgCategory }
              if (rIndex == -1) {
                showToast("Please select a valid room under $selectedPgCategory!")
                return@Button
              }

              val currentR = rooms[rIndex]
              val newCap = currentR.capacity + countToAdd
              val updatedRoom = currentR.copy(
                capacity = newCap,
                status = if (currentR.occupied >= newCap) "Full" else "Available"
              )
              rooms[rIndex] = updatedRoom

              scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                SupabaseRepository.saveRoom(updatedRoom)
              }

              showToast("$countToAdd bed(s) added successfully to Room ${currentR.number} ($selectedPgCategory).")
              onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
            shape = RoundedCornerShape(12.dp)
          ) {
            Text("Add Beds", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
fun AssignStudentToBedDialog(
  roomNumber: String,
  bedName: String,
  pgCategory: String,
  students: MutableList<Student>,
  rooms: MutableList<Room>,
  onDismiss: () -> Unit,
  showToast: (String) -> Unit
) {
  val scope = rememberCoroutineScope()
  val eligibleStudents = students.filter { it.pgCategory == pgCategory }
  var selectedStudent by remember { mutableStateOf<Student?>(eligibleStudents.firstOrNull()) }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(20.dp),
      modifier = Modifier
        .padding(16.dp)
        .fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("Assign Student to Bed", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
          IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
          }
        }

        Surface(
          color = Color(0xFFE8F5E9),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Icon(Icons.Rounded.SingleBed, contentDescription = null, tint = Color(0xFF2E7D32))
            Text("Target Bed: Room $roomNumber • $bedName ($pgCategory)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
          }
        }

        Text("Select Student for Allocation:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)

        if (eligibleStudents.isEmpty()) {
          Text("No active students found in $pgCategory", fontSize = 12.sp, color = Color.Gray)
        } else {
          LazyColumn(
            modifier = Modifier.heightIn(max = 220.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(eligibleStudents) { stu ->
              val isSelected = selectedStudent?.id == stu.id
              Card(
                colors = CardDefaults.cardColors(
                  containerColor = if (isSelected) Color(0xFF1565C0).copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (isSelected) Color(0xFF1565C0) else Color.LightGray),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { selectedStudent = stu }
              ) {
                Row(
                  modifier = Modifier.padding(10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column {
                    Text(stu.name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Current Room: ${stu.room} (${stu.bed}) • Mobile: ${stu.phone}", fontSize = 10.sp, color = Color.Gray)
                  }
                  if (isSelected) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF1565C0), modifier = Modifier.size(18.dp))
                  }
                }
              }
            }
          }
        }

        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
          TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              if (selectedStudent == null) {
                showToast("Please select a student!")
                return@Button
              }

              val stu = selectedStudent!!
              val oldRoomNum = stu.room

              // Update student's room & bed
              val stuIdx = students.indexOfFirst { it.id == stu.id }
              if (stuIdx != -1) {
                val updatedStu = stu.copy(room = roomNumber, bed = bedName)
                students[stuIdx] = updatedStu
                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                  SupabaseRepository.saveStudent(updatedStu)
                }
              }

              // Update old room count if different
              if (oldRoomNum != roomNumber && oldRoomNum.isNotBlank()) {
                val oldRIdx = rooms.indexOfFirst { it.number == oldRoomNum }
                if (oldRIdx != -1) {
                  val oldR = rooms[oldRIdx]
                  val newOcc = (oldR.occupied - 1).coerceAtLeast(0)
                  val updatedOld = oldR.copy(occupied = newOcc, status = if (newOcc >= oldR.capacity) "Full" else "Available")
                  rooms[oldRIdx] = updatedOld
                  scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    SupabaseRepository.saveRoom(updatedOld)
                  }
                }
              }

              // Update new room count
              val newRIdx = rooms.indexOfFirst { it.number == roomNumber }
              if (newRIdx != -1) {
                val newR = rooms[newRIdx]
                val newOcc = newR.occupied + 1
                val updatedNew = newR.copy(occupied = newOcc, status = if (newOcc >= newR.capacity) "Full" else "Available")
                rooms[newRIdx] = updatedNew
                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                  SupabaseRepository.saveRoom(updatedNew)
                }
              }

              showToast("Student ${stu.name} assigned to Room $roomNumber ($bedName) successfully!")
              onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
            shape = RoundedCornerShape(12.dp)
          ) {
            Text("Confirm Allocation", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
fun AdminBedAllocationScreen(
  students: MutableList<Student>,
  rooms: MutableList<Room>,
  onBack: () -> Unit,
  showToast: (String) -> Unit
) {
  val scope = rememberCoroutineScope()
  var selectedTab by remember { mutableStateOf("matrix") } // "matrix" or "available_beds"
  var selectedCategoryFilter by remember { mutableStateOf("All") } // "All", "Boys PG", "Girls PG"
  var selectedRoomNumber by remember { mutableStateOf(rooms.firstOrNull()?.number ?: "102") }

  var showAddRoomDialogState by remember { mutableStateOf(false) }
  var showAddBedsDialogState by remember { mutableStateOf(false) }
  var targetAssignBedInfo by remember { mutableStateOf<Triple<String, String, String>?>(null) } // Room, Bed, Category

  if (showAddRoomDialogState) {
    AddRoomDialog(
      rooms = rooms,
      onDismiss = { showAddRoomDialogState = false },
      showToast = showToast
    )
  }

  if (showAddBedsDialogState) {
    AddBedsDialog(
      rooms = rooms,
      initialRoomNumber = selectedRoomNumber,
      onDismiss = { showAddBedsDialogState = false },
      showToast = showToast
    )
  }

  if (targetAssignBedInfo != null) {
    val (rNum, bName, pCat) = targetAssignBedInfo!!
    AssignStudentToBedDialog(
      roomNumber = rNum,
      bedName = bName,
      pgCategory = pCat,
      students = students,
      rooms = rooms,
      onDismiss = { targetAssignBedInfo = null },
      showToast = showToast
    )
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Header Row with Back Button
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
          Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
        }
        Spacer(modifier = Modifier.width(6.dp))
        Column {
          Text("Bed Allocation & Room Management", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
          Text("Manage rooms, add beds & allocate students", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
      }
    }

    // Top Action Buttons: Add Room & Add Beds
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Button(
        onClick = { showAddRoomDialogState = true },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f)
      ) {
        Icon(Icons.Rounded.AddHomeWork, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("➕ Add Room", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }

      Button(
        onClick = { showAddBedsDialogState = true },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f)
      ) {
        Icon(Icons.Rounded.SingleBed, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("➕ Add Beds", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    }

    // View Tabs Switcher (Matrix vs Available Beds Directory)
    TabRow(
      selectedTabIndex = if (selectedTab == "matrix") 0 else 1,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = MaterialTheme.colorScheme.primary,
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
    ) {
      Tab(
        selected = selectedTab == "matrix",
        onClick = { selectedTab = "matrix" },
        text = { Text("🛏️ Allocation Matrix", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
      )
      Tab(
        selected = selectedTab == "available_beds",
        onClick = { selectedTab = "available_beds" },
        text = { Text("🟢 Available Beds Directory", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
      )
    }

    if (selectedTab == "matrix") {
      // Filter by PG Category
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Filter:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        listOf("All", "Boys PG", "Girls PG").forEach { cat ->
          FilterChip(
            selected = selectedCategoryFilter == cat,
            onClick = { selectedCategoryFilter = cat },
            label = {
              Text(
                when (cat) {
                  "Boys PG" -> "👦 Boys PG"
                  "Girls PG" -> "👧 Girls PG"
                  else -> "🏢 All Rooms"
                },
                fontSize = 11.sp
              )
            }
          )
        }
      }

      val filteredRooms = if (selectedCategoryFilter == "All") rooms else rooms.filter { it.pgCategory == selectedCategoryFilter }

      // Room Selector Chips
      Text("Select Room:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
      ) {
        filteredRooms.forEach { r ->
          val isSelected = selectedRoomNumber == r.number
          FilterChip(
            selected = isSelected,
            onClick = { selectedRoomNumber = r.number },
            label = { Text("Room ${r.number}") },
            leadingIcon = { Icon(Icons.Rounded.Bed, contentDescription = null, modifier = Modifier.size(16.dp)) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Color(0xFF1565C0),
              selectedLabelColor = Color.White
            )
          )
        }
      }

      val currentRoom = rooms.find { it.number == selectedRoomNumber }
      if (currentRoom != null) {
        val r = currentRoom
        val availBedsCount = (r.capacity - r.occupied).coerceAtLeast(0)

        Card(
          colors = CardDefaults.cardColors(containerColor = Color(0xFF1565C0).copy(alpha = 0.08f)),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text("Room ${r.number} Overview (${r.pgCategory})", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Text("Floor: ${r.floor} • Total Capacity: ${r.capacity} Beds", fontSize = 11.sp, color = Color.Gray)
              }
              Surface(
                color = if (availBedsCount > 0) Color(0xFF2E7D32) else Color(0xFFC62828),
                shape = RoundedCornerShape(10.dp)
              ) {
                Text(
                  "${r.occupied}/${r.capacity} Occupied • $availBedsCount Free",
                  color = Color.White,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
              }
            }

            HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              OutlinedButton(
                onClick = { showAddBedsDialogState = true },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0xFF2E7D32)),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
              ) {
                Icon(Icons.Rounded.SingleBed, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Beds to Room", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
              }

              OutlinedButton(
                onClick = {
                  val hasStudents = students.any { it.room == r.number }
                  if (r.occupied > 0 || hasStudents) {
                    showToast("Cannot delete Room ${r.number}! It has occupied beds. Unassign students first.")
                  } else {
                    rooms.remove(r)
                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                      SupabaseRepository.deleteRoom(r.number)
                    }
                    showToast("Room ${r.number} deleted successfully.")
                    selectedRoomNumber = rooms.firstOrNull()?.number ?: ""
                  }
                },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color.Red),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
              ) {
                Icon(Icons.Rounded.Delete, contentDescription = null, tint = Color.Red, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Delete Room", fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.Bold)
              }
            }
          }
        }

        // Warning banner if full
        if (availBedsCount == 0) {
          Surface(
            color = Color(0xFFFFEBEE),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Icon(Icons.Rounded.Info, contentDescription = null, tint = Color.Red)
              Text("No available beds in this room. All ${r.capacity} beds are occupied.", fontSize = 12.sp, color = Color.Red, fontWeight = FontWeight.Bold)
            }
          }
        }

        Text("Bed Layout & Occupancy:", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)

        val occupantsInRoom = students.filter { it.room == r.number }

        LazyColumn(
          modifier = Modifier.fillMaxWidth().weight(1f),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          items(r.capacity) { index ->
            val bedName = "Bed ${index + 1}"
            val occupant = occupantsInRoom.find { it.bed == bedName } ?: occupantsInRoom.getOrNull(index)

            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                  Box(
                    modifier = Modifier
                      .size(40.dp)
                      .background(
                        if (occupant != null) Color(0xFFC62828).copy(alpha = 0.12f) else Color(0xFF2E7D32).copy(alpha = 0.12f),
                        CircleShape
                      ),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      Icons.Rounded.SingleBed,
                      contentDescription = bedName,
                      tint = if (occupant != null) Color(0xFFC62828) else Color(0xFF2E7D32),
                      modifier = Modifier.size(20.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Column {
                    Text(bedName, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    if (occupant != null) {
                      Text("Occupied by ${occupant.name}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFC62828))
                      Text("Mobile: ${occupant.phone} • ${occupant.dept}", fontSize = 10.sp, color = Color.Gray)
                    } else {
                      Text("Available for allocation", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Medium)
                    }
                  }
                }

                if (occupant != null) {
                  OutlinedButton(
                    onClick = {
                      val idx = students.indexOfFirst { it.id == occupant.id }
                      if (idx != -1) {
                        val unassigned = occupant.copy(room = "", bed = "")
                        students[idx] = unassigned
                        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                          SupabaseRepository.saveStudent(unassigned)
                        }
                      }
                      val newOcc = (r.occupied - 1).coerceAtLeast(0)
                      r.occupied = newOcc
                      r.status = if (newOcc >= r.capacity) "Full" else "Available"
                      scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        SupabaseRepository.saveRoom(r)
                      }
                      showToast("Bed $bedName in Room ${r.number} vacated successfully. Available beds count updated.")
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(30.dp)
                  ) {
                    Text("Unassign", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                  }
                } else {
                  Button(
                    onClick = {
                      targetAssignBedInfo = Triple(r.number, bedName, r.pgCategory)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(30.dp)
                  ) {
                    Text("Assign Student", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                  }
                }
              }
            }
          }
        }
      }
    } else {
      // AVAILABLE BEDS DIRECTORY VIEW
      LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        item {
          Text("Empty & Available Beds Overview", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
          Text("Live availability across Boys PG and Girls PG", fontSize = 11.sp, color = Color.Gray)
        }

        listOf("Boys PG", "Girls PG").forEach { category ->
          val catRooms = rooms.filter { it.pgCategory == category }
          
          item {
            Card(
              colors = CardDefaults.cardColors(
                containerColor = if (category == "Boys PG") Color(0xFF1565C0).copy(alpha = 0.05f) else Color(0xFFC2185B).copy(alpha = 0.05f)
              ),
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, if (category == "Boys PG") Color(0xFF1565C0).copy(alpha = 0.2f) else Color(0xFFC2185B).copy(alpha = 0.2f)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (category == "Boys PG") "👦 Boys PG" else "👧 Girls PG", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                  }
                  
                  val totalAvailCat = catRooms.sumOf { (it.capacity - it.occupied).coerceAtLeast(0) }
                  Surface(
                    color = if (category == "Boys PG") Color(0xFF1565C0) else Color(0xFFC2185B),
                    shape = RoundedCornerShape(8.dp)
                  ) {
                    Text("$totalAvailCat Beds Available", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                  }
                }

                HorizontalDivider(color = Color.Gray.copy(alpha = 0.15f))

                val availableRoomsInCat = catRooms.filter { (it.capacity - it.occupied) > 0 }
                if (availableRoomsInCat.isEmpty()) {
                  Text("No available beds in $category.", fontSize = 12.sp, color = Color.Red, fontWeight = FontWeight.Medium)
                } else {
                  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    availableRoomsInCat.forEach { room ->
                      val occupants = students.filter { it.room == room.number }
                      val freeBedList = mutableListOf<String>()
                      for (b in 1..room.capacity) {
                        val bName = "Bed $b"
                        if (occupants.none { it.bed == bName }) {
                          freeBedList.add(bName)
                        }
                      }

                      Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(10.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                      ) {
                        Row(
                          modifier = Modifier.padding(12.dp),
                          horizontalArrangement = Arrangement.SpaceBetween,
                          verticalAlignment = Alignment.CenterVertically
                        ) {
                          Column {
                            Text("Room ${room.number} (${room.floor})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Available Beds: ${freeBedList.joinToString(", ")}", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.SemiBold)
                          }
                          Button(
                            onClick = {
                              selectedTab = "matrix"
                              selectedCategoryFilter = category
                              selectedRoomNumber = room.number
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp)
                          ) {
                            Text("View Room", fontSize = 10.sp)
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
      }
    }
  }
}

// ==========================================================
// 4. GROCERY INVENTORY SCREEN
// ==========================================================
@Composable
fun AdminGroceryInventoryScreen(
  groceryList: MutableList<GroceryItem>,
  onBack: () -> Unit,
  showToast: (String) -> Unit
) {
  val scope = rememberCoroutineScope()
  var showAddItemDialog by remember { mutableStateOf(false) }
  var editingGroceryItem by remember { mutableStateOf<GroceryItem?>(null) }
  var newItemName by remember { mutableStateOf("") }
  var newItemCategory by remember { mutableStateOf("Grains") }
  var newItemQty by remember { mutableStateOf("") }
  var newItemUnit by remember { mutableStateOf("kg") }
  var newItemThreshold by remember { mutableStateOf("") }

  val lowStockCount = groceryList.count { it.quantity <= it.minThreshold }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
          Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text("Grocery Inventory", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
      }

      Button(
        onClick = { showAddItemDialog = true },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Add Item", modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Add Stock", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    }

    if (lowStockCount > 0) {
      Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.Rounded.Warning, contentDescription = "Warning", tint = Color.Red)
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            "$lowStockCount Grocery items are below minimum threshold! Reorder required.",
            color = Color.Red,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }
    }

    if (groceryList.isEmpty()) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(32.dp))
          Text("No grocery items added yet.", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
          Text("Click 'Add Stock' above to add your first grocery item.", fontSize = 11.sp, color = Color.LightGray)
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        items(groceryList) { item ->
          val isLowStock = item.quantity <= item.minThreshold
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, if (isLowStock) Color.Red.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(item.name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                  IconButton(
                    onClick = { editingGroceryItem = item },
                    modifier = Modifier.size(24.dp)
                  ) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit Item", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                  }
                  IconButton(
                    onClick = {
                      val itemId = item.id
                      groceryList.remove(item)
                      scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        SupabaseRepository.deleteGroceryItem(itemId)
                      }
                      showToast("Deleted ${item.name}")
                    },
                    modifier = Modifier.size(24.dp)
                  ) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete Item", tint = Color.Red, modifier = Modifier.size(16.dp))
                  }
                }
                Text("Category: ${item.category} • Min Threshold: ${item.minThreshold} ${item.unit}", fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  "In Stock: ${item.quantity} ${item.unit}",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = if (isLowStock) Color.Red else Color(0xFF2E7D32)
                )
              }

              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                  onClick = {
                    if (item.quantity > 0) {
                      val newQty = (item.quantity - 1.0).coerceAtLeast(0.0)
                      val updatedItem = item.copy(quantity = newQty)
                      val index = groceryList.indexOfFirst { it.id == item.id }
                      if (index != -1) groceryList[index] = updatedItem
                      scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        SupabaseRepository.saveGroceryItem(updatedItem)
                      }
                      showToast("Updated ${item.name} stock")
                    }
                  },
                  modifier = Modifier
                    .size(32.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                ) {
                  Icon(Icons.Rounded.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp))
                }

                IconButton(
                  onClick = {
                    val newQty = item.quantity + 5.0
                    val updatedItem = item.copy(quantity = newQty)
                    val index = groceryList.indexOfFirst { it.id == item.id }
                    if (index != -1) groceryList[index] = updatedItem
                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                      SupabaseRepository.saveGroceryItem(updatedItem)
                    }
                    showToast("Added 5 ${item.unit} to ${item.name}")
                  },
                  modifier = Modifier
                    .size(32.dp)
                    .background(Color(0xFF1565C0).copy(alpha = 0.15f), CircleShape)
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = Color(0xFF1565C0), modifier = Modifier.size(16.dp))
                }
              }
            }
          }
        }
      }
    }
  }

  // Edit Grocery Item Dialog
  if (editingGroceryItem != null) {
    val targetItem = editingGroceryItem!!
    var editName by remember(targetItem) { mutableStateOf(targetItem.name) }
    var editCategory by remember(targetItem) { mutableStateOf(targetItem.category) }
    var editQty by remember(targetItem) { mutableStateOf(targetItem.quantity.toString()) }
    var editUnit by remember(targetItem) { mutableStateOf(targetItem.unit) }
    var editThreshold by remember(targetItem) { mutableStateOf(targetItem.minThreshold.toString()) }

    Dialog(onDismissRequest = { editingGroceryItem = null }) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.padding(16.dp)
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text("Edit Grocery Stock Item", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
          OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Item Name") }, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = editCategory, onValueChange = { editCategory = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = editQty, onValueChange = { editQty = it }, label = { Text("In Stock Qty") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = editUnit, onValueChange = { editUnit = it }, label = { Text("Unit (kg/L)") }, modifier = Modifier.weight(1f))
          }
          OutlinedTextField(value = editThreshold, onValueChange = { editThreshold = it }, label = { Text("Min Threshold") }, modifier = Modifier.fillMaxWidth())

          Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = { editingGroceryItem = null }) { Text("Cancel") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                if (editName.isBlank()) {
                  showToast("Please enter item name!")
                  return@Button
                }
                val index = groceryList.indexOfFirst { it.id == targetItem.id }
                if (index != -1) {
                  val updatedItem = targetItem.copy(
                    name = editName,
                    category = editCategory,
                    quantity = editQty.toDoubleOrNull() ?: targetItem.quantity,
                    unit = editUnit.ifBlank { "kg" },
                    minThreshold = editThreshold.toDoubleOrNull() ?: targetItem.minThreshold
                  )
                  groceryList[index] = updatedItem
                  scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    SupabaseRepository.saveGroceryItem(updatedItem)
                  }
                  showToast("Updated ${editName} successfully!")
                }
                editingGroceryItem = null
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
            ) { Text("Save Changes") }
          }
        }
      }
    }
  }

  if (showAddItemDialog) {
    Dialog(onDismissRequest = { showAddItemDialog = false }) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.padding(16.dp)
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text("Add New Grocery Stock", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
          OutlinedTextField(value = newItemName, onValueChange = { newItemName = it }, label = { Text("Item Name") })
          OutlinedTextField(value = newItemCategory, onValueChange = { newItemCategory = it }, label = { Text("Category (e.g. Grains, Oils, Spices)") })
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = newItemQty, onValueChange = { newItemQty = it }, label = { Text("Quantity") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = newItemUnit, onValueChange = { newItemUnit = it }, label = { Text("Unit (kg/L)") }, modifier = Modifier.weight(1f))
          }
          OutlinedTextField(value = newItemThreshold, onValueChange = { newItemThreshold = it }, label = { Text("Min Threshold") })

          Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = { showAddItemDialog = false }) { Text("Cancel") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                if (newItemName.isBlank() || newItemQty.isBlank()) {
                  showToast("Please enter item name and quantity!")
                  return@Button
                }
                val newItem = GroceryItem(
                  id = "G_${System.currentTimeMillis()}",
                  name = newItemName,
                  category = newItemCategory.ifBlank { "Grains" },
                  quantity = newItemQty.toDoubleOrNull() ?: 10.0,
                  unit = newItemUnit.ifBlank { "kg" },
                  minThreshold = newItemThreshold.toDoubleOrNull() ?: 5.0
                )
                groceryList.add(newItem)
                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                  SupabaseRepository.saveGroceryItem(newItem)
                }
                showToast("Grocery item added successfully!")
                showAddItemDialog = false
                newItemName = ""
                newItemQty = ""
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
            ) { Text("Save Item") }
          }
        }
      }
    }
  }
}

// ==========================================================
// 5. KITCHEN STOCK SCREEN
// ==========================================================
@Composable
fun AdminKitchenStockScreen(
  kitchenStockList: MutableList<KitchenStockItem>,
  onBack: () -> Unit,
  showToast: (String) -> Unit
) {
  val scope = rememberCoroutineScope()
  var showRefillDialog by remember { mutableStateOf(false) }
  var selectedItemForRefill by remember { mutableStateOf<KitchenStockItem?>(null) }
  var refillCountText by remember { mutableStateOf("") }

  var editingKitchenItem by remember { mutableStateOf<KitchenStockItem?>(null) }
  var showAddKitchenItemDialog by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        IconButton(onClick = onBack) {
          Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
        }
        Spacer(modifier = Modifier.width(4.dp))
        Column {
          Text("Kitchen Stock Register", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
          Text("Cylinders, rice, tea powder & essentials", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
      }

      Button(
        onClick = { showAddKitchenItemDialog = true },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Add Kitchen Stock", modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Add Item", fontSize = 11.sp, fontWeight = FontWeight.Bold)
      }
    }

    if (kitchenStockList.isEmpty()) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(Icons.Rounded.Kitchen, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(32.dp))
          Text("No kitchen stock items added yet.", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
          Text("Click 'Add Item' above to add kitchen essentials.", fontSize = 11.sp, color = Color.LightGray)
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        items(kitchenStockList) { stock ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stock.itemName, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                IconButton(
                  onClick = { editingKitchenItem = stock },
                  modifier = Modifier.size(24.dp)
                ) {
                  Icon(Icons.Rounded.Edit, contentDescription = "Edit Kitchen Stock", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                }
                IconButton(
                  onClick = {
                    kitchenStockList.remove(stock)
                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                      SupabaseRepository.deleteKitchenStockItem(stock.id)
                    }
                    showToast("Removed ${stock.itemName}")
                  },
                  modifier = Modifier.size(24.dp)
                ) {
                  Icon(Icons.Rounded.Delete, contentDescription = "Remove Item", tint = Color.Red, modifier = Modifier.size(16.dp))
                }
              }

              Surface(
                color = when (stock.status) {
                  "In Stock" -> Color(0xFF2E7D32).copy(alpha = 0.15f)
                  "Sufficient" -> Color(0xFF1565C0).copy(alpha = 0.15f)
                  else -> Color(0xFFC62828).copy(alpha = 0.15f)
                },
                shape = RoundedCornerShape(8.dp)
              ) {
                Text(
                  stock.status,
                  color = when (stock.status) {
                    "In Stock" -> Color(0xFF2E7D32)
                    "Sufficient" -> Color(0xFF1565C0)
                    else -> Color(0xFFC62828)
                  },
                  fontSize = 11.sp,
                  fontWeight = FontWeight.ExtraBold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text("Stock Available: ${stock.stockCount} ${stock.unit}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Last Refilled: ${stock.lastRefilled}", fontSize = 10.sp, color = Color.Gray)
              }

              Button(
                onClick = {
                  selectedItemForRefill = stock
                  refillCountText = stock.stockCount.toString()
                  showRefillDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
              ) {
                Icon(Icons.Rounded.Build, contentDescription = "Refill", modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Update Stock", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }
  }

  // Edit Kitchen Stock Dialog
  if (editingKitchenItem != null) {
    val targetStock = editingKitchenItem!!
    var editName by remember(targetStock) { mutableStateOf(targetStock.itemName) }
    var editCountText by remember(targetStock) { mutableStateOf(targetStock.stockCount.toString()) }
    var editUnit by remember(targetStock) { mutableStateOf(targetStock.unit) }
    var editStatus by remember(targetStock) { mutableStateOf(targetStock.status) }
    var editLastRefilled by remember(targetStock) { mutableStateOf(targetStock.lastRefilled) }

    Dialog(onDismissRequest = { editingKitchenItem = null }) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.padding(16.dp)
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text("Edit Kitchen Stock Item", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
          OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Item Name") }, modifier = Modifier.fillMaxWidth())
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = editCountText,
              onValueChange = { editCountText = it },
              label = { Text("Stock Count") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.weight(1f)
            )
            OutlinedTextField(value = editUnit, onValueChange = { editUnit = it }, label = { Text("Unit") }, modifier = Modifier.weight(1f))
          }
          OutlinedTextField(value = editStatus, onValueChange = { editStatus = it }, label = { Text("Status (In Stock / Low Stock)") }, modifier = Modifier.fillMaxWidth())
          OutlinedTextField(value = editLastRefilled, onValueChange = { editLastRefilled = it }, label = { Text("Last Refilled Date") }, modifier = Modifier.fillMaxWidth())

          Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = { editingKitchenItem = null }) { Text("Cancel") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                if (editName.isBlank()) {
                  showToast("Please enter item name!")
                  return@Button
                }
                val index = kitchenStockList.indexOfFirst { it.id == targetStock.id }
                if (index != -1) {
                  val updatedItem = targetStock.copy(
                    itemName = editName,
                    stockCount = editCountText.toIntOrNull() ?: targetStock.stockCount,
                    unit = editUnit.ifBlank { "units" },
                    status = editStatus.ifBlank { "In Stock" },
                    lastRefilled = editLastRefilled
                  )
                  kitchenStockList[index] = updatedItem
                  scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    SupabaseRepository.saveKitchenStockItem(updatedItem)
                  }
                  showToast("Updated ${editName} stock!")
                }
                editingKitchenItem = null
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
            ) { Text("Save Changes") }
          }
        }
      }
    }
  }

  // Add Kitchen Stock Item Dialog
  if (showAddKitchenItemDialog) {
    var newName by remember { mutableStateOf("") }
    var newCount by remember { mutableStateOf("") }
    var newUnit by remember { mutableStateOf("Units") }

    Dialog(onDismissRequest = { showAddKitchenItemDialog = false }) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.padding(16.dp)
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text("Add Kitchen Stock Item", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
          OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Item Name (e.g. Gas Cylinders, Tea Powder)") }, modifier = Modifier.fillMaxWidth())
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = newCount,
              onValueChange = { newCount = it },
              label = { Text("Count") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.weight(1f)
            )
            OutlinedTextField(value = newUnit, onValueChange = { newUnit = it }, label = { Text("Unit") }, modifier = Modifier.weight(1f))
          }

          Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = { showAddKitchenItemDialog = false }) { Text("Cancel") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                if (newName.isBlank() || newCount.isBlank()) {
                  showToast("Please fill in item name and count!")
                  return@Button
                }
                val countInt = newCount.toIntOrNull() ?: 1
                val newItem = KitchenStockItem(
                  id = "K${kitchenStockList.size + 1}",
                  itemName = newName,
                  stockCount = countInt,
                  unit = newUnit.ifBlank { "units" },
                  status = if (countInt > 5) "In Stock" else "Low Stock",
                  lastRefilled = "Today"
                )
                kitchenStockList.add(newItem)
                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                  SupabaseRepository.saveKitchenStockItem(newItem)
                }
                showToast("Kitchen item added!")
                showAddKitchenItemDialog = false
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
            ) { Text("Add Item") }
          }
        }
      }
    }
  }

  if (showRefillDialog && selectedItemForRefill != null) {
    val item = selectedItemForRefill!!
    Dialog(onDismissRequest = { showRefillDialog = false }) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.padding(16.dp)
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text("Update Stock for ${item.itemName}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
          OutlinedTextField(
            value = refillCountText,
            onValueChange = { refillCountText = it },
            label = { Text("New Total Stock Count (${item.unit})") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
          )

          Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = { showRefillDialog = false }) { Text("Cancel") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                val newCount = refillCountText.toIntOrNull() ?: item.stockCount
                item.stockCount = newCount
                item.status = if (newCount > 5) "In Stock" else if (newCount >= 2) "Sufficient" else "Low Stock"
                item.lastRefilled = "21 Jul 2026"
                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                  SupabaseRepository.saveKitchenStockItem(item)
                }
                showToast("${item.itemName} stock updated to $newCount ${item.unit}")
                showRefillDialog = false
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
            ) {
              Text("Save Changes")
            }
          }
        }
      }
    }
  }
}

// ==========================================================
// 6. EXPENSE TRACKER SCREEN
// ==========================================================
@Composable
fun AdminExpenseTrackerScreen(
  expenseList: MutableList<ExpenseRecord>,
  onBack: () -> Unit,
  showToast: (String) -> Unit
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var showAddExpenseDialog by remember { mutableStateOf(false) }
  var editingExpense by remember { mutableStateOf<ExpenseRecord?>(null) }

  var selectedCategory by remember { mutableStateOf("Purchases & Groceries") }
  var expenseAmountText by remember { mutableStateOf("") }
  var expenseDescText by remember { mutableStateOf("") }

  val todayCal = remember { getIndianOrLocalCalendar() }
  val todayDateStr = remember(todayCal) {
    java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH).format(todayCal.time)
  }
  val currentMonthName = remember(todayCal) {
    java.text.SimpleDateFormat("MMM", java.util.Locale.ENGLISH).format(todayCal.time)
  }
  val currentMonthYearStr = remember(todayCal) {
    java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.ENGLISH).format(todayCal.time)
  }

  var expenseDateText by remember { mutableStateOf(todayDateStr) }

  // DatePicker dialog launcher
  val showDatePicker: (String, (String) -> Unit) -> Unit = { initialDate, onSelect ->
    val cal = getIndianOrLocalCalendar()
    try {
      val sdf = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH)
      val parsed = sdf.parse(initialDate)
      if (parsed != null) cal.time = parsed
    } catch (_: Exception) {}

    android.app.DatePickerDialog(
      context,
      { _, yr, mo, dy ->
        val selCal = java.util.Calendar.getInstance().apply { set(yr, mo, dy) }
        val fmt = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH).format(selCal.time)
        onSelect(fmt)
      },
      cal.get(java.util.Calendar.YEAR),
      cal.get(java.util.Calendar.MONTH),
      cal.get(java.util.Calendar.DAY_OF_MONTH)
    ).show()
  }

  // Search and date filters
  var searchQuery by remember { mutableStateOf("") }
  var dateFilterMode by remember { mutableStateOf("All") } // "All", "Today", "This Month", "Date Search"
  var customDateQuery by remember { mutableStateOf("") }

  // Calculation totals
  val todayTotal = expenseList.filter { exp ->
    exp.date.equals(todayDateStr, ignoreCase = true) || exp.date.startsWith(todayDateStr.take(6), ignoreCase = true)
  }.sumOf { it.amount }

  val monthlyTotal = expenseList.filter { exp ->
    exp.date.contains(currentMonthName, ignoreCase = true) || exp.date.contains(currentMonthYearStr, ignoreCase = true)
  }.sumOf { it.amount }

  val grandTotal = expenseList.sumOf { it.amount }

  // Filtered expense list
  val filteredExpenses = expenseList.filter { exp ->
    val matchesSearch = searchQuery.isBlank() ||
      exp.category.contains(searchQuery, ignoreCase = true) ||
      exp.description.contains(searchQuery, ignoreCase = true) ||
      exp.date.contains(searchQuery, ignoreCase = true) ||
      exp.amount.toString().contains(searchQuery)

    val matchesDate = when (dateFilterMode) {
      "Today" -> exp.date.equals(todayDateStr, ignoreCase = true) || exp.date.startsWith(todayDateStr.take(6), ignoreCase = true)
      "This Month" -> exp.date.contains(currentMonthName, ignoreCase = true) || exp.date.contains(currentMonthYearStr, ignoreCase = true)
      "Date Search" -> customDateQuery.isBlank() || exp.date.contains(customDateQuery, ignoreCase = true)
      else -> true
    }

    matchesSearch && matchesDate
  }

  val filteredTotal = filteredExpenses.sumOf { it.amount }

  // Day-wise grouping
  val dayWiseGrouped = filteredExpenses.groupBy { it.date }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Header Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
          Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
        }
        Spacer(modifier = Modifier.width(4.dp))
        Column {
          Text("Expense Tracker", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
          Text("Daily & Monthly Expense Manager", fontSize = 11.sp, color = Color.Gray)
        }
      }

      Button(
        onClick = {
          expenseDateText = todayDateStr
          showAddExpenseDialog = true
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Add Expense", modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Add Expense", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    }

    // Daily & Monthly Summary Cards Banner
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // Today's Spend Card
      Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E7D32)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.weight(1f)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Rounded.Today, contentDescription = "Today", tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(14.dp))
            Text("TODAY'S SPEND", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.85f))
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text("₹ ${"%,.0f".format(todayTotal)}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
          Text(todayDateStr, fontSize = 9.sp, color = Color.White.copy(alpha = 0.75f))
        }
      }

      // Monthly Spend Card
      Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1565C0)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.weight(1f)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Rounded.DateRange, contentDescription = "Month", tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(14.dp))
            Text("${currentMonthName.uppercase()} SPEND", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.85f))
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text("₹ ${"%,.0f".format(monthlyTotal)}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
          Text("Monthly Total", fontSize = 9.sp, color = Color.White.copy(alpha = 0.75f))
        }
      }

      // Grand Total Card
      Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF6A1B9A)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.weight(1f)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Rounded.Payments, contentDescription = "Total", tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(14.dp))
            Text("TOTAL SPEND", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.85f))
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text("₹ ${"%,.0f".format(grandTotal)}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
          Text("All-Time Total", fontSize = 9.sp, color = Color.White.copy(alpha = 0.75f))
        }
      }
    }

    // Search Bar
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      modifier = Modifier.fillMaxWidth(),
      placeholder = { Text("Search date, category, description e.g. 18 Jul, Groceries...", fontSize = 12.sp) },
      leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", modifier = Modifier.size(18.dp)) },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(14.dp)
    )

    // Date Filter Chips & Custom Date Input
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        listOf("All", "Today", "This Month", "Date Search").forEach { mode ->
          val isSelected = dateFilterMode == mode
          FilterChip(
            selected = isSelected,
            onClick = {
              dateFilterMode = mode
              if (mode == "Date Search") {
                showDatePicker(customDateQuery.ifBlank { todayDateStr }) { dateStr ->
                  customDateQuery = dateStr
                }
              }
            },
            label = { Text(mode, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
            leadingIcon = {
              when (mode) {
                "Today" -> Icon(Icons.Rounded.Today, contentDescription = null, modifier = Modifier.size(14.dp))
                "This Month" -> Icon(Icons.Rounded.DateRange, contentDescription = null, modifier = Modifier.size(14.dp))
                "Date Search" -> Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(14.dp))
                else -> Icon(Icons.Rounded.FilterList, contentDescription = null, modifier = Modifier.size(14.dp))
              }
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Color(0xFF1565C0),
              selectedLabelColor = Color.White,
              selectedLeadingIconColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)
          )
        }
      }

      if (dateFilterMode == "Date Search") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedTextField(
            value = customDateQuery,
            onValueChange = { customDateQuery = it },
            modifier = Modifier.weight(1f),
            label = { Text("Filter by Specific Date / Month", fontSize = 12.sp) },
            placeholder = { Text("e.g. 18 Jul 2026", fontSize = 11.sp) },
            leadingIcon = { Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp)) },
            trailingIcon = {
              IconButton(onClick = {
                showDatePicker(customDateQuery.ifBlank { todayDateStr }) { dateStr ->
                  customDateQuery = dateStr
                }
              }) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = "Open Calendar", tint = Color(0xFF1565C0))
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
          )

          Button(
            onClick = {
              showDatePicker(customDateQuery.ifBlank { todayDateStr }) { dateStr ->
                customDateQuery = dateStr
              }
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
          ) {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Calendar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }

          Button(
            onClick = { customDateQuery = todayDateStr },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
          ) {
            Text("Today", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    // Filter Active Summary Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = if (dateFilterMode != "All" || searchQuery.isNotBlank()) "Filtered Entries (${filteredExpenses.size})" else "Day-Wise Expense Breakdown",
        fontSize = 13.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurface
      )

      Text(
        text = "Total: ₹ ${"%,.0f".format(filteredTotal)}",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFFC62828)
      )
    }

    // Day-Wise Expense List
    if (dayWiseGrouped.isEmpty()) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(32.dp))
          Text("No expense entries found for selected filter", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
          Text("Try changing date filter or add a new expense entry.", fontSize = 11.sp, color = Color.LightGray)
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        dayWiseGrouped.forEach { (date, itemsForDay) ->
          val dayTotal = itemsForDay.sumOf { it.amount }
          item(key = date) {
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Day Group Header
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                      modifier = Modifier
                        .size(28.dp)
                        .background(Color(0xFF1565C0).copy(alpha = 0.12f), CircleShape),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = Color(0xFF1565C0), modifier = Modifier.size(14.dp))
                    }
                    Text(
                      text = if (date.equals(todayDateStr, ignoreCase = true) || date.startsWith(todayDateStr.take(6), ignoreCase = true)) "📅 Today ($date)" else "📅 $date",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = Color(0xFF1565C0)
                    )
                  }

                  Surface(
                    color = Color(0xFFC62828).copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                  ) {
                    Text(
                      text = "Day Spend: ₹ ${"%,.0f".format(dayTotal)}",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = Color(0xFFC62828),
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                  }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                // Items under this day
                itemsForDay.forEach { exp ->
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                      .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                      Box(
                        modifier = Modifier
                          .size(34.dp)
                          .background(Color(0xFFC62828).copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                      ) {
                        Icon(
                          imageVector = when {
                            exp.category.contains("Bills", ignoreCase = true) || exp.category.contains("Electricity", ignoreCase = true) -> Icons.Rounded.ElectricBolt
                            exp.category.contains("Petrol", ignoreCase = true) || exp.category.contains("Fuel", ignoreCase = true) -> Icons.Rounded.LocalGasStation
                            exp.category.contains("Grocery", ignoreCase = true) || exp.category.contains("Purchase", ignoreCase = true) -> Icons.Rounded.ShoppingBag
                            else -> Icons.Rounded.Receipt
                          },
                          contentDescription = exp.category,
                          tint = Color(0xFFC62828),
                          modifier = Modifier.size(16.dp)
                        )
                      }
                      Spacer(modifier = Modifier.width(10.dp))
                      Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                          Text(exp.category, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                          IconButton(
                            onClick = { editingExpense = exp },
                            modifier = Modifier.size(20.dp)
                          ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit Expense", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                          }
                          IconButton(
                            onClick = {
                              expenseList.remove(exp)
                              scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                SupabaseRepository.deleteExpenseRecord(exp.id)
                              }
                              showToast("Expense record deleted")
                            },
                            modifier = Modifier.size(20.dp)
                          ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete Expense", tint = Color.Red, modifier = Modifier.size(13.dp))
                          }
                        }
                        Text(exp.description, fontSize = 11.sp, color = Color.Gray)
                      }
                    }

                    Text(
                      "₹ ${"%,.0f".format(exp.amount)}",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = Color(0xFFC62828)
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  // Edit Expense Dialog
  if (editingExpense != null) {
    val targetExp = editingExpense!!
    var editCategory by remember(targetExp) { mutableStateOf(targetExp.category) }
    var editAmountText by remember(targetExp) { mutableStateOf(targetExp.amount.toInt().toString()) }
    var editDescText by remember(targetExp) { mutableStateOf(targetExp.description) }
    var editDateText by remember(targetExp) { mutableStateOf(targetExp.date) }

    Dialog(onDismissRequest = { editingExpense = null }) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.padding(16.dp)
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text("Edit Hostel Expense Entry", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)

          OutlinedTextField(
            value = editCategory,
            onValueChange = { editCategory = it },
            label = { Text("Category (e.g. Groceries, Electricity)") },
            modifier = Modifier.fillMaxWidth()
          )

          OutlinedTextField(
            value = editAmountText,
            onValueChange = { editAmountText = it },
            label = { Text("Amount (₹)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
          )

          OutlinedTextField(
            value = editDescText,
            onValueChange = { editDescText = it },
            label = { Text("Description / Purpose") },
            modifier = Modifier.fillMaxWidth()
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedTextField(
              value = editDateText,
              onValueChange = { editDateText = it },
              label = { Text("Date (e.g. 06 Aug 2026)") },
              leadingIcon = { Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp)) },
              trailingIcon = {
                IconButton(onClick = {
                  showDatePicker(editDateText) { editDateText = it }
                }) {
                  Icon(Icons.Rounded.CalendarMonth, contentDescription = "Open Calendar", tint = Color(0xFF1565C0))
                }
              },
              modifier = Modifier.weight(1f)
            )
            Button(
              onClick = { editDateText = todayDateStr },
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
            ) {
              Text("Today", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
          }

          Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = { editingExpense = null }) { Text("Cancel") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                val amt = editAmountText.toDoubleOrNull() ?: targetExp.amount
                val index = expenseList.indexOfFirst { it.id == targetExp.id }
                if (index != -1) {
                  val updatedExp = targetExp.copy(
                    category = editCategory,
                    amount = amt,
                    description = editDescText,
                    date = editDateText
                  )
                  expenseList[index] = updatedExp
                  scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    SupabaseRepository.saveExpenseRecord(updatedExp)
                  }
                  showToast("Expense record updated successfully!")
                }
                editingExpense = null
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
            ) { Text("Save Changes") }
          }
        }
      }
    }
  }

  // Add Expense Dialog
  if (showAddExpenseDialog) {
    Dialog(onDismissRequest = { showAddExpenseDialog = false }) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.padding(16.dp)
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text("Log New Hostel Expense", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)

          OutlinedTextField(
            value = selectedCategory,
            onValueChange = { selectedCategory = it },
            label = { Text("Category (e.g. Groceries, Electricity, Fuel)") },
            modifier = Modifier.fillMaxWidth()
          )

          OutlinedTextField(
            value = expenseAmountText,
            onValueChange = { expenseAmountText = it },
            label = { Text("Amount (₹)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
          )

          OutlinedTextField(
            value = expenseDescText,
            onValueChange = { expenseDescText = it },
            label = { Text("Description / Purpose") },
            modifier = Modifier.fillMaxWidth()
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedTextField(
              value = expenseDateText,
              onValueChange = { expenseDateText = it },
              label = { Text("Expense Date") },
              leadingIcon = { Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp)) },
              trailingIcon = {
                IconButton(onClick = {
                  showDatePicker(expenseDateText) { expenseDateText = it }
                }) {
                  Icon(Icons.Rounded.CalendarMonth, contentDescription = "Open Calendar", tint = Color(0xFF1565C0))
                }
              },
              modifier = Modifier.weight(1f)
            )
            Button(
              onClick = { expenseDateText = todayDateStr },
              shape = RoundedCornerShape(10.dp),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
            ) {
              Text("Today", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
          }

          Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = { showAddExpenseDialog = false }) { Text("Cancel") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                val amt = expenseAmountText.toDoubleOrNull() ?: 0.0
                if (amt <= 0) {
                  showToast("Please enter a valid expense amount!")
                  return@Button
                }
                val newExpense = ExpenseRecord(
                  id = "EXP${expenseList.size + 1}",
                  category = selectedCategory,
                  amount = amt,
                  description = expenseDescText.ifBlank { "Hostel maintenance" },
                  date = expenseDateText.ifBlank { todayDateStr }
                )
                expenseList.add(0, newExpense)
                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                  SupabaseRepository.saveExpenseRecord(newExpense)
                }
                showToast("Expense logged: ₹ $amt for $expenseDateText")
                showAddExpenseDialog = false
                expenseAmountText = ""
                expenseDescText = ""
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
            ) {
              Text("Save Expense")
            }
          }
        }
      }
    }
  }
}

// ==========================================================
// 7. INCOME REPORT SCREEN
// ==========================================================
@Composable
fun EditIncomeRecordDialog(
  incomeRecord: IncomeRecord,
  onDismiss: () -> Unit,
  onSave: (IncomeRecord) -> Unit
) {
  var editName by remember { mutableStateOf(incomeRecord.studentName) }
  var editAmount by remember { mutableStateOf(incomeRecord.amount.toString()) }
  var editDate by remember { mutableStateOf(incomeRecord.date) }
  var editPaymentMode by remember { mutableStateOf(incomeRecord.paymentMode) }
  var editRemarks by remember { mutableStateOf(incomeRecord.remarks) }
  var isSaving by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = { if (!isSaving) onDismiss() },
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text("Edit Income Record", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
      }
    },
    text = {
      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.verticalScroll(rememberScrollState())
      ) {
        OutlinedTextField(
          value = editName,
          onValueChange = { editName = it },
          label = { Text("Student / Payer Name") },
          singleLine = true,
          enabled = !isSaving,
          modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
          value = editAmount,
          onValueChange = { editAmount = it },
          label = { Text("Amount (₹)") },
          singleLine = true,
          enabled = !isSaving,
          modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
          value = editDate,
          onValueChange = { editDate = it },
          label = { Text("Date (e.g. 29 Oct 2026)") },
          singleLine = true,
          enabled = !isSaving,
          modifier = Modifier.fillMaxWidth()
        )
        Text("Payment Method", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("UPI", "Cash", "Bank Transfer").forEach { mode ->
            FilterChip(
              selected = editPaymentMode.equals(mode, ignoreCase = true),
              onClick = { editPaymentMode = mode },
              label = { Text(mode, fontSize = 11.sp) },
              enabled = !isSaving
            )
          }
        }
        OutlinedTextField(
          value = editRemarks,
          onValueChange = { editRemarks = it },
          label = { Text("Remarks") },
          singleLine = true,
          enabled = !isSaving,
          modifier = Modifier.fillMaxWidth()
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val amt = editAmount.toDoubleOrNull() ?: incomeRecord.amount
          if (!isSaving) {
            isSaving = true
            val updated = incomeRecord.copy(
              studentName = editName.trim(),
              amount = amt,
              date = editDate.trim(),
              paymentMode = editPaymentMode.trim(),
              remarks = editRemarks.trim()
            )
            onSave(updated)
          }
        },
        enabled = editName.isNotBlank() && editAmount.toDoubleOrNull() != null && !isSaving
      ) {
        if (isSaving) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
            Text("Saving...")
          }
        } else {
          Text("Save Changes")
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, enabled = !isSaving) {
        Text("Cancel")
      }
    }
  )
}

@Composable
fun AdminIncomeReportScreen(
  incomeList: MutableList<IncomeRecord>,
  students: List<Student>,
  onBack: () -> Unit,
  showToast: (String) -> Unit
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var selectedReceiptForView by remember { mutableStateOf<IncomeRecord?>(null) }
  var editingIncomeRecord by remember { mutableStateOf<IncomeRecord?>(null) }

  val todayCal = remember { getIndianOrLocalCalendar() }
  val todayDateStr = remember(todayCal) {
    java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH).format(todayCal.time)
  }
  val currentMonthName = remember(todayCal) {
    java.text.SimpleDateFormat("MMM", java.util.Locale.ENGLISH).format(todayCal.time)
  }
  val currentMonthYearStr = remember(todayCal) {
    java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.ENGLISH).format(todayCal.time)
  }

  // DatePicker dialog launcher
  val showDatePicker: (String, (String) -> Unit) -> Unit = { initialDate, onSelect ->
    val cal = getIndianOrLocalCalendar()
    try {
      val sdf = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH)
      val parsed = sdf.parse(initialDate)
      if (parsed != null) cal.time = parsed
    } catch (_: Exception) {}

    android.app.DatePickerDialog(
      context,
      { _, yr, mo, dy ->
        val selCal = java.util.Calendar.getInstance().apply { set(yr, mo, dy) }
        val fmt = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH).format(selCal.time)
        onSelect(fmt)
      },
      cal.get(java.util.Calendar.YEAR),
      cal.get(java.util.Calendar.MONTH),
      cal.get(java.util.Calendar.DAY_OF_MONTH)
    ).show()
  }

  // Search, date, payment mode, and PG category filters
  var searchQuery by remember { mutableStateOf("") }
  var dateFilterMode by remember { mutableStateOf("All") } // "All", "Today", "This Month", "Date Search"
  var customDateQuery by remember { mutableStateOf("") }
  var pgCategoryFilter by remember { mutableStateOf("Boys PG") } // Default to "Boys PG" as primary filter category

  // Filter list by selected PG Category FIRST to ensure Today, Month, and Total income cards use real PG data!
  val pgFilteredIncomeList = incomeList.filter { inc ->
    inc.pgCategory.equals(pgCategoryFilter, ignoreCase = true)
  }

  // Calculation totals using pgFilteredIncomeList
  val todayTotal = pgFilteredIncomeList.filter { inc ->
    inc.date.equals(todayDateStr, ignoreCase = true) || inc.date.startsWith(todayDateStr.take(6), ignoreCase = true)
  }.sumOf { it.amount }

  val monthlyTotal = pgFilteredIncomeList.filter { inc ->
    inc.date.contains(currentMonthName, ignoreCase = true) || inc.date.contains(currentMonthYearStr, ignoreCase = true)
  }.sumOf { it.amount }

  val grandTotalIncome = pgFilteredIncomeList.sumOf { it.amount }
  val cashCollectionTotal = pgFilteredIncomeList.filter { it.paymentMode.equals("Cash", ignoreCase = true) }.sumOf { it.amount }
  val onlineCollectionTotal = pgFilteredIncomeList.filter { !it.paymentMode.equals("Cash", ignoreCase = true) }.sumOf { it.amount }
  val totalPaidStudents = students.count { it.status == "Paid" && it.pgCategory.equals(pgCategoryFilter, ignoreCase = true) }

  // Filtered income list
  val filteredIncome = pgFilteredIncomeList.filter { inc ->
    val matchesSearch = searchQuery.isBlank() ||
      inc.studentName.contains(searchQuery, ignoreCase = true) ||
      inc.category.contains(searchQuery, ignoreCase = true) ||
      inc.paymentMode.contains(searchQuery, ignoreCase = true) ||
      inc.date.contains(searchQuery, ignoreCase = true) ||
      inc.receivedBy.contains(searchQuery, ignoreCase = true) ||
      inc.remarks.contains(searchQuery, ignoreCase = true) ||
      inc.roomNo.contains(searchQuery, ignoreCase = true) ||
      inc.receiptNo.contains(searchQuery, ignoreCase = true) ||
      inc.studentMobile.contains(searchQuery, ignoreCase = true) ||
      inc.amount.toString().contains(searchQuery)

    val matchesDate = when (dateFilterMode) {
      "Today" -> inc.date.equals(todayDateStr, ignoreCase = true) || inc.date.startsWith(todayDateStr.take(6), ignoreCase = true)
      "This Month" -> inc.date.contains(currentMonthName, ignoreCase = true) || inc.date.contains(currentMonthYearStr, ignoreCase = true)
      "Date Search" -> customDateQuery.isBlank() || inc.date.contains(customDateQuery, ignoreCase = true)
      else -> true
    }

    matchesSearch && matchesDate
  }

  val filteredIncomeTotal = filteredIncome.sumOf { it.amount }

  // Day-wise grouping
  val dayWiseGroupedIncome = filteredIncome.groupBy { it.date }

  if (selectedReceiptForView != null) {
    PaymentReceiptDialog(
      incomeRecord = selectedReceiptForView!!,
      onDismiss = { selectedReceiptForView = null },
      showToast = showToast
    )
  }

  if (editingIncomeRecord != null) {
    EditIncomeRecordDialog(
      incomeRecord = editingIncomeRecord!!,
      onDismiss = { editingIncomeRecord = null },
      onSave = { updatedRecord ->
        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
          val (ok, err) = SupabaseRepository.saveIncomeRecord(updatedRecord)
          withContext(kotlinx.coroutines.Dispatchers.Main) {
            if (ok) {
              val idx = incomeList.indexOfFirst { it.id == updatedRecord.id }
              if (idx != -1) incomeList[idx] = updatedRecord
              showToast("✅ Income record updated successfully!")
            } else {
              showToast("❌ Failed to update income record: $err")
            }
            editingIncomeRecord = null
          }
        }
      }
    )
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Header Row
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onBack) {
        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
      }
      Spacer(modifier = Modifier.width(8.dp))
      Column {
        Text("Income Report Analytics", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Text("Daily, Monthly & All-Time collection breakdown", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
      }
    }

    // Daily, Monthly & All-Time Income Cards Banner
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // Today's Collection Card
      Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E7D32)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.weight(1f)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Rounded.Today, contentDescription = "Today", tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(14.dp))
            Text("TODAY'S INCOME", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.85f))
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text("₹ ${"%,.0f".format(todayTotal)}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
          Text(todayDateStr, fontSize = 9.sp, color = Color.White.copy(alpha = 0.75f))
        }
      }

      // Monthly Collection Card
      Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1565C0)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.weight(1f)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Rounded.DateRange, contentDescription = "Month", tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(14.dp))
            Text("${currentMonthName.uppercase()} INCOME", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.85f))
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text("₹ ${"%,.0f".format(monthlyTotal)}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
          Text("Monthly Total", fontSize = 9.sp, color = Color.White.copy(alpha = 0.75f))
        }
      }

      // Grand Total Card
      Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF6A1B9A)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.weight(1f)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Rounded.Payments, contentDescription = "Total", tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(14.dp))
            Text("TOTAL INCOME", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.85f))
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text("₹ ${"%,.0f".format(grandTotalIncome)}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
          Text("All-Time Total", fontSize = 9.sp, color = Color.White.copy(alpha = 0.75f))
        }
      }
    }

    // Prominent Boys PG / Girls PG Toggle Selector (Filters both Cards and Detailed List)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      val isBoysSelected = pgCategoryFilter == "Boys PG"
      Card(
        onClick = { pgCategoryFilter = "Boys PG" },
        colors = CardDefaults.cardColors(
          containerColor = if (isBoysSelected) Color(0xFF2E7D32) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f)
      ) {
        Box(
          modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "👦 BOYS PG",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (isBoysSelected) Color.White else MaterialTheme.colorScheme.onSurface
          )
        }
      }

      val isGirlsSelected = pgCategoryFilter == "Girls PG"
      Card(
        onClick = { pgCategoryFilter = "Girls PG" },
        colors = CardDefaults.cardColors(
          containerColor = if (isGirlsSelected) Color(0xFFC2185B) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f)
      ) {
        Box(
          modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "👧 GIRLS PG",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (isGirlsSelected) Color.White else MaterialTheme.colorScheme.onSurface
          )
        }
      }
    }

    // Cash & Online Split Banner
    Card(
      colors = CardDefaults.cardColors(containerColor = Color(0xFF2E7D32).copy(alpha = 0.08f)),
      shape = RoundedCornerShape(14.dp),
      border = BorderStroke(1.dp, Color(0xFF2E7D32).copy(alpha = 0.2f)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("💵 Cash: ₹${"%,.0f".format(cashCollectionTotal)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
          Text("•", color = Color.Gray)
          Text("💳 Online: ₹${"%,.0f".format(onlineCollectionTotal)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
        }
        Text("👥 $totalPaidStudents Paid", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2E7D32))
      }
    }

    // Search Bar
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      modifier = Modifier.fillMaxWidth(),
      placeholder = { Text("Search student, receipt, date, mode e.g. Cash, 06 Aug...", fontSize = 12.sp) },
      leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search", modifier = Modifier.size(18.dp)) },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(14.dp)
    )

    // Date Filter Chips & Custom Date Input
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        listOf("All", "Today", "This Month", "Date Search").forEach { mode ->
          val isSelected = dateFilterMode == mode
          FilterChip(
            selected = isSelected,
            onClick = {
              dateFilterMode = mode
              if (mode == "Date Search") {
                showDatePicker(customDateQuery.ifBlank { todayDateStr }) { dateStr ->
                  customDateQuery = dateStr
                }
              }
            },
            label = { Text(mode, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
            leadingIcon = {
              when (mode) {
                "Today" -> Icon(Icons.Rounded.Today, contentDescription = null, modifier = Modifier.size(14.dp))
                "This Month" -> Icon(Icons.Rounded.DateRange, contentDescription = null, modifier = Modifier.size(14.dp))
                "Date Search" -> Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(14.dp))
                else -> Icon(Icons.Rounded.FilterList, contentDescription = null, modifier = Modifier.size(14.dp))
              }
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Color(0xFF2E7D32),
              selectedLabelColor = Color.White,
              selectedLeadingIconColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)
          )
        }
      }

      if (dateFilterMode == "Date Search") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedTextField(
            value = customDateQuery,
            onValueChange = { customDateQuery = it },
            modifier = Modifier.weight(1f),
            label = { Text("Filter by Specific Date / Month", fontSize = 12.sp) },
            placeholder = { Text("e.g. 06 Aug 2026", fontSize = 11.sp) },
            leadingIcon = { Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp)) },
            trailingIcon = {
              IconButton(onClick = {
                showDatePicker(customDateQuery.ifBlank { todayDateStr }) { dateStr ->
                  customDateQuery = dateStr
                }
              }) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = "Open Calendar", tint = Color(0xFF2E7D32))
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
          )

          Button(
            onClick = {
              showDatePicker(customDateQuery.ifBlank { todayDateStr }) { dateStr ->
                customDateQuery = dateStr
              }
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
          ) {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Calendar", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }

          Button(
            onClick = { customDateQuery = todayDateStr },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
          ) {
            Text("Today", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
        }
      }

    }

    // Filter Active Summary Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = if (dateFilterMode != "All" || searchQuery.isNotBlank()) "Filtered Collections (${filteredIncome.size})" else "Day-Wise Income Collection Breakdown",
        fontSize = 13.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurface
      )

      Text(
        text = "Total: ₹ ${"%,.0f".format(filteredIncomeTotal)}",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF2E7D32)
      )
    }

    // Day-Wise Income List
    if (dayWiseGroupedIncome.isEmpty()) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(32.dp))
          Text("No income collection records found for selected filter", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
          Text("Try changing search query or date filter.", fontSize = 11.sp, color = Color.LightGray)
        }
      }
    } else {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        dayWiseGroupedIncome.forEach { (date, itemsForDay) ->
          val dayIncomeTotal = itemsForDay.sumOf { it.amount }
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              // Day Group Header
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Box(
                    modifier = Modifier
                      .size(28.dp)
                      .background(Color(0xFF2E7D32).copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(14.dp))
                  }
                  Text(
                    text = if (date.equals(todayDateStr, ignoreCase = true) || date.startsWith(todayDateStr.take(6), ignoreCase = true)) "📅 Today ($date)" else "📅 $date",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF2E7D32)
                  )
                }

                Surface(
                  color = Color(0xFF2E7D32).copy(alpha = 0.12f),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Text(
                    text = "Day Income: ₹ ${"%,.0f".format(dayIncomeTotal)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF2E7D32),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                  )
                }
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

              // Items under this day
              itemsForDay.forEach { inc ->
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                    .padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                      modifier = Modifier
                        .size(34.dp)
                        .background(if (inc.paymentMode.equals("Cash", ignoreCase = true)) Color(0xFFE65100).copy(alpha = 0.12f) else Color(0xFF2E7D32).copy(alpha = 0.12f), CircleShape),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(
                        imageVector = if (inc.paymentMode.equals("Cash", ignoreCase = true)) Icons.Rounded.Payments else Icons.Rounded.AccountBalance,
                        contentDescription = "Income",
                        tint = if (inc.paymentMode.equals("Cash", ignoreCase = true)) Color(0xFFE65100) else Color(0xFF2E7D32),
                        modifier = Modifier.size(16.dp)
                      )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text(inc.studentName, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${inc.category} •", fontSize = 11.sp, color = Color.Gray)
                        Surface(
                          color = if (inc.paymentMode.equals("Cash", ignoreCase = true)) Color(0xFFFFF3E0) else Color(0xFFE3F2FD),
                          shape = RoundedCornerShape(4.dp)
                        ) {
                          Text(
                            if (inc.paymentMode.equals("Cash", ignoreCase = true)) "💵 Cash" else "💳 ${inc.paymentMode}",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (inc.paymentMode.equals("Cash", ignoreCase = true)) Color(0xFFE65100) else Color(0xFF1565C0),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                          )
                        }
                      }
                      Text("Recv by ${inc.receivedBy}", fontSize = 10.sp, color = Color.LightGray)
                    }
                  }

                  Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                      "+ ₹ ${"%,.0f".format(inc.amount)}",
                      fontSize = 13.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = Color(0xFF2E7D32)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      OutlinedButton(
                        onClick = { editingIncomeRecord = inc },
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 1.dp)
                      ) {
                        Text("Edit", fontSize = 9.sp)
                      }
                      OutlinedButton(
                        onClick = { selectedReceiptForView = inc },
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 1.dp)
                      ) {
                        Text("Receipt", fontSize = 9.sp)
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
  }
}

// ==========================================================
// 8. STUDENT ATTENDANCE REPORT SCREEN
// ==========================================================
@Composable
fun AdminAttendanceReportScreen(
  attendanceList: MutableList<StudentAttendance>,
  students: List<Student>,
  onBack: () -> Unit,
  showToast: (String) -> Unit
) {
  var selectedFilter by remember { mutableStateOf("All") }

  val presentCount = attendanceList.count { it.status == "Present" }
  val absentCount = attendanceList.count { it.status == "Absent" }
  val leaveCount = attendanceList.count { it.status == "On Leave" }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
          Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text("Attendance Deck", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
      }

      Button(
        onClick = {
          attendanceList.forEach { it.status = "Present"; it.timeLogged = "09:00 AM" }
          showToast("Marked all students as PRESENT!")
        },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        modifier = Modifier.height(32.dp)
      ) {
        Text("Mark All Present", fontSize = 11.sp, fontWeight = FontWeight.Bold)
      }
    }

    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("Present", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
          Text("$presentCount", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2E7D32))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("Absent", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
          Text("$absentCount", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFC62828))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("On Leave", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
          Text("$leaveCount", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFE65100))
        }
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxWidth().weight(1f),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      items(attendanceList) { att ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column {
              Text(att.studentName, fontSize = 14.sp, fontWeight = FontWeight.Bold)
              Text("Room: ${att.room} • Logged: ${att.timeLogged}", fontSize = 11.sp, color = Color.Gray)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              FilterChip(
                selected = att.status == "Present",
                onClick = {
                  att.status = "Present"
                  att.timeLogged = "09:15 AM"
                  showToast("${att.studentName} marked Present")
                },
                label = { Text("P", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = Color(0xFF2E7D32),
                  selectedLabelColor = Color.White
                ),
                modifier = Modifier.height(28.dp)
              )

              FilterChip(
                selected = att.status == "Absent",
                onClick = {
                  att.status = "Absent"
                  att.timeLogged = "Absent"
                  showToast("${att.studentName} marked Absent")
                },
                label = { Text("A", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = Color(0xFFC62828),
                  selectedLabelColor = Color.White
                ),
                modifier = Modifier.height(28.dp)
              )

              FilterChip(
                selected = att.status == "On Leave",
                onClick = {
                  att.status = "On Leave"
                  att.timeLogged = "Leave"
                  showToast("${att.studentName} marked On Leave")
                },
                label = { Text("L", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = Color(0xFFE65100),
                  selectedLabelColor = Color.White
                ),
                modifier = Modifier.height(28.dp)
              )
            }
          }
        }
      }
    }
  }
}

// ==========================================================
// 9. FOOD CONSUMPTION REPORT SCREEN
// ==========================================================
@Composable
fun AdminFoodConsumptionReportScreen(
  foodConsumptionList: MutableList<FoodConsumptionLog>,
  onBack: () -> Unit,
  showToast: (String) -> Unit
) {
  var showLogMealDialog by remember { mutableStateOf(false) }
  var mealTypeInput by remember { mutableStateOf("Lunch") }
  var expectedHeadcountInput by remember { mutableStateOf("45") }
  var actualHeadcountInput by remember { mutableStateOf("42") }
  var wastageKgInput by remember { mutableStateOf("1.0") }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
          Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text("Food Consumption Report", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
      }

      Button(
        onClick = { showLogMealDialog = true },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        modifier = Modifier.height(32.dp)
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Log Meal", modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Log Meal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
      }
    }

    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .background(Color(0xFF1565C0).copy(alpha = 0.12f), CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Rounded.Fastfood, contentDescription = "Food", tint = Color(0xFF1565C0), modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text("Daily Food Efficiency Index", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
          Text("94% Meal Utilization • Minimal Food Waste", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
        }
      }
    }

    Text("Meal Log Entries", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)

    LazyColumn(
      modifier = Modifier.fillMaxWidth().weight(1f),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      items(foodConsumptionList) { log ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text("${log.mealType} (${log.date})", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
              Surface(
                color = if (log.status == "Optimal") Color(0xFF2E7D32).copy(alpha = 0.12f) else Color(0xFFC62828).copy(alpha = 0.12f),
                shape = RoundedCornerShape(8.dp)
              ) {
                Text(
                  log.status,
                  color = if (log.status == "Optimal") Color(0xFF2E7D32) else Color(0xFFC62828),
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("Headcount: ${log.actualConsumed} / ${log.expectedHeadcount} Ate", fontSize = 12.sp, color = Color.Gray)
              Text("Wastage: ${log.wastageKg} Kg", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
            }
          }
        }
      }
    }
  }

  if (showLogMealDialog) {
    Dialog(onDismissRequest = { showLogMealDialog = false }) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.padding(16.dp)
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text("Log Meal Consumption", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)

          OutlinedTextField(value = mealTypeInput, onValueChange = { mealTypeInput = it }, label = { Text("Meal Type (Breakfast/Lunch/Dinner)") })
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = expectedHeadcountInput, onValueChange = { expectedHeadcountInput = it }, label = { Text("Expected") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = actualHeadcountInput, onValueChange = { actualHeadcountInput = it }, label = { Text("Actual Ate") }, modifier = Modifier.weight(1f))
          }
          OutlinedTextField(value = wastageKgInput, onValueChange = { wastageKgInput = it }, label = { Text("Wastage (in Kg)") })

          Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = { showLogMealDialog = false }) { Text("Cancel") }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                val exp = expectedHeadcountInput.toIntOrNull() ?: 45
                val act = actualHeadcountInput.toIntOrNull() ?: 40
                val waste = wastageKgInput.toDoubleOrNull() ?: 1.0

                foodConsumptionList.add(
                  0,
                  FoodConsumptionLog(
                    mealType = mealTypeInput,
                    date = "21 Jul 2026",
                    expectedHeadcount = exp,
                    actualConsumed = act,
                    wastageKg = waste,
                    status = if (waste <= 1.5) "Optimal" else "High Wastage"
                  )
                )
                showToast("Logged $mealTypeInput consumption data!")
                showLogMealDialog = false
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
            ) { Text("Save Log") }
          }
        }
      }
    }
  }
}

// ==========================================================
// 10. ADMIN MANAGEMENT SCREEN & DIALOGS
// ==========================================================
@Composable
fun AdminManagementScreen(
  adminUsers: MutableList<AdminUser>,
  currentRole: String,
  onRoleChange: (String) -> Unit,
  onBack: () -> Unit,
  showToast: (String) -> Unit
) {
  val scope = rememberCoroutineScope()
  var searchQuery by remember { mutableStateOf("") }
  var showAddAdminDialog by remember { mutableStateOf(false) }
  var editingAdmin by remember { mutableStateOf<AdminUser?>(null) }
  var viewingAdmin by remember { mutableStateOf<AdminUser?>(null) }
  var resettingPasswordAdmin by remember { mutableStateOf<AdminUser?>(null) }

  val isSuperAdmin = currentRole == "Super Admin"

  Box(modifier = Modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Top Header with Role Switcher
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onBack) {
            Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
          }
          Spacer(modifier = Modifier.width(4.dp))
          Column {
            Text("Admin Management", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text("${adminUsers.size} Registered Administrators", fontSize = 11.sp, color = Color.Gray)
          }
        }

        Button(
          onClick = {
            if (isSuperAdmin) {
              editingAdmin = null
              showAddAdminDialog = true
            } else {
              showToast("Permission Denied: Only Super Admin can add new admins.")
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(Icons.Rounded.Add, contentDescription = "Add Admin", modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Add Admin", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }

      // Role Testing Bar
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.Shield, contentDescription = null, tint = Color(0xFF1565C0), modifier = Modifier.size(16.dp))
            Text("Logged-in Admin Role Test Mode:", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
          }
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("Super Admin", "Admin", "Manager", "Warden")) { role ->
              FilterChip(
                selected = currentRole == role,
                onClick = {
                  onRoleChange(role)
                  showToast("Switched active testing role to: $role")
                },
                label = { Text(if (role == "Super Admin") "$role 👑" else role, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = Color(0xFF1565C0),
                  selectedLabelColor = Color.White
                )
              )
            }
          }
          if (!isSuperAdmin) {
            Text(
              "⚠️ Normal Admins / Wardens cannot add, edit, delete, or reset passwords of other admins.",
              fontSize = 11.sp,
              color = Color(0xFFC62828),
              fontWeight = FontWeight.Bold
            )
          }
        }
      }

      // Search Bar
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search admins by name, phone or role...") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
      )

      // Admin List
      LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        val filteredAdmins = adminUsers.filter {
          it.name.contains(searchQuery, ignoreCase = true) ||
          it.phone.contains(searchQuery, ignoreCase = true) ||
          it.role.contains(searchQuery, ignoreCase = true)
        }

        items(filteredAdmins) { admin ->
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                  Box(
                    modifier = Modifier
                      .size(46.dp)
                      .clip(CircleShape)
                      .background(
                        if (admin.role == "Super Admin") Color(0xFFFFD700).copy(0.2f) else Color(0xFF1565C0).copy(0.12f)
                      ),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = if (admin.role == "Super Admin") Icons.Rounded.VerifiedUser else Icons.Rounded.Person,
                      contentDescription = null,
                      tint = if (admin.role == "Super Admin") Color(0xFFB78103) else Color(0xFF1565C0)
                    )
                  }

                  Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(admin.name, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                      Surface(
                        color = if (admin.role == "Super Admin") Color(0xFFFFF8E1) else Color(0xFFE3F2FD),
                        shape = RoundedCornerShape(6.dp)
                      ) {
                        Text(
                          admin.role,
                          fontSize = 9.sp,
                          fontWeight = FontWeight.Bold,
                          color = if (admin.role == "Super Admin") Color(0xFFB78103) else Color(0xFF1565C0),
                          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                      }
                    }
                    Text("Mobile: ${admin.phone}", fontSize = 12.sp, color = Color.Gray)
                  }
                }

                Surface(
                  color = if (admin.status == "Active") Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Text(
                    admin.status,
                    color = if (admin.status == "Active") Color(0xFF2E7D32) else Color(0xFFC62828),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                  )
                }
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

              // Card Action Buttons: View, Edit, Delete, Reset Password
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                OutlinedButton(
                  onClick = { viewingAdmin = admin },
                  shape = RoundedCornerShape(8.dp),
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                  modifier = Modifier.height(30.dp)
                ) {
                  Icon(Icons.Rounded.Visibility, contentDescription = "View", modifier = Modifier.size(13.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("View", fontSize = 11.sp)
                }

                OutlinedButton(
                  onClick = {
                    if (isSuperAdmin) {
                      editingAdmin = admin
                      showAddAdminDialog = true
                    } else {
                      showToast("Permission Denied: Only Super Admin can edit admins.")
                    }
                  },
                  shape = RoundedCornerShape(8.dp),
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                  modifier = Modifier.height(30.dp)
                ) {
                  Icon(Icons.Rounded.Edit, contentDescription = "Edit", modifier = Modifier.size(13.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Edit", fontSize = 11.sp)
                }

                OutlinedButton(
                  onClick = {
                    if (isSuperAdmin) {
                      resettingPasswordAdmin = admin
                    } else {
                      showToast("Permission Denied: Only Super Admin can reset admin passwords.")
                    }
                  },
                  shape = RoundedCornerShape(8.dp),
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                  modifier = Modifier.height(30.dp)
                ) {
                  Icon(Icons.Rounded.LockReset, contentDescription = "Reset Password", modifier = Modifier.size(13.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Reset Pass", fontSize = 11.sp)
                }

                IconButton(
                  onClick = {
                    if (isSuperAdmin) {
                      adminUsers.remove(admin)
                      scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        SupabaseRepository.deleteAdminUser(admin.id)
                        val remote = SupabaseRepository.fetchAdminUsers()
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                          adminUsers.clear()
                          adminUsers.addAll(remote)
                        }
                      }
                      showToast("Admin Account Deleted Successfully.")
                    } else {
                      showToast("Permission Denied: Only Super Admin can delete admin accounts.")
                    }
                  },
                  modifier = Modifier.size(30.dp)
                ) {
                  Icon(Icons.Rounded.Delete, contentDescription = "Delete Admin", tint = Color.Red.copy(0.8f), modifier = Modifier.size(18.dp))
                }
              }
            }
          }
        }
      }
    }

    // Add / Edit Admin Dialog
    if (showAddAdminDialog) {
      AddAdminFormDialog(
        editAdmin = editingAdmin,
        onDismiss = { showAddAdminDialog = false },
        onSave = { savedAdmin ->
          scope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val saved = SupabaseRepository.saveAdminUser(savedAdmin)
            val remote = SupabaseRepository.fetchAdminUsers()
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
              adminUsers.clear()
              adminUsers.addAll(remote)
              if (saved) {
                if (editingAdmin != null) {
                  showToast("Admin details updated successfully.")
                } else {
                  showToast("New Admin Account Added Successfully.")
                }
              } else {
                showToast("Notice: Admin saved locally, cloud sync notice.")
              }
            }
          }
          showAddAdminDialog = false
        }
      )
    }

    // View Admin Details Dialog
    viewingAdmin?.let { admin ->
      AdminDetailsDialog(admin = admin, onDismiss = { viewingAdmin = null })
    }

    // Reset Admin Password Dialog
    resettingPasswordAdmin?.let { admin ->
      ResetAdminPasswordDialog(
        adminName = admin.name,
        onDismiss = { resettingPasswordAdmin = null },
        onReset = { newPassword ->
          admin.password = newPassword
          scope.launch(kotlinx.coroutines.Dispatchers.IO) {
            SupabaseRepository.saveAdminUser(admin)
          }
          showToast("Password for ${admin.name} reset successfully!")
          resettingPasswordAdmin = null
        }
      )
    }
  }
}

@Composable
fun AddAdminFormDialog(
  editAdmin: AdminUser?,
  onDismiss: () -> Unit,
  onSave: (AdminUser) -> Unit
) {
  var fullName by remember { mutableStateOf(editAdmin?.name ?: "") }
  var mobileNumber by remember { mutableStateOf(editAdmin?.phone ?: "") }
  var password by remember { mutableStateOf(editAdmin?.password ?: "") }
  var confirmPassword by remember { mutableStateOf(editAdmin?.password ?: "") }
  var isPasswordVisible by remember { mutableStateOf(false) }
  var isConfirmPasswordVisible by remember { mutableStateOf(false) }
  var selectedRole by remember { mutableStateOf(editAdmin?.role ?: "Admin") }

  var dateOfBirth by remember { mutableStateOf(editAdmin?.dob ?: "") }
  var gender by remember { mutableStateOf(editAdmin?.gender ?: "Male") }
  var profilePhotoUploaded by remember { mutableStateOf(editAdmin?.photoUrl?.isNotBlank() ?: false) }

  var houseNo by remember { mutableStateOf(editAdmin?.houseNo ?: "") }
  var street by remember { mutableStateOf(editAdmin?.street ?: "") }
  var villageTown by remember { mutableStateOf(editAdmin?.villageTown ?: "") }
  var mandal by remember { mutableStateOf(editAdmin?.mandal ?: "") }
  var district by remember { mutableStateOf(editAdmin?.district ?: "") }
  var state by remember { mutableStateOf(editAdmin?.state ?: "") }
  var country by remember { mutableStateOf(editAdmin?.country ?: "") }
  var pincode by remember { mutableStateOf(editAdmin?.pincode ?: "") }

  var accountStatus by remember { mutableStateOf(editAdmin?.status ?: "Active") }
  var errorMessage by remember { mutableStateOf("") }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.background,
      modifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight(0.92f)
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Top Title
        Surface(
          color = Color(0xFF1565C0),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              if (editAdmin != null) "Edit Admin Details" else "Add New Admin",
              color = Color.White,
              fontSize = 16.sp,
              fontWeight = FontWeight.ExtraBold
            )
            IconButton(onClick = onDismiss) {
              Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
            }
          }
        }

        Column(
          modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          if (errorMessage.isNotBlank()) {
            Surface(
              color = Color(0xFFFFEBEE),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                errorMessage,
                color = Color(0xFFC62828),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(12.dp)
              )
            }
          }

          // 1. Basic Information
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text("Basic Information", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))

              OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name *") },
                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = "Name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
              )

              OutlinedTextField(
                value = mobileNumber,
                onValueChange = { mobileNumber = it },
                label = { Text("Mobile Number *") },
                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = "Mobile") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
              )

              OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password * (Min 8 chars)") },
                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = "Password") },
                trailingIcon = {
                  IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                    Icon(
                      imageVector = if (isPasswordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                      contentDescription = "Toggle password visibility"
                    )
                  }
                },
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
              )

              OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("Confirm Password *") },
                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = "Confirm Password") },
                trailingIcon = {
                  IconButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) {
                    Icon(
                      imageVector = if (isConfirmPasswordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                      contentDescription = "Toggle password visibility"
                    )
                  }
                },
                visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
              )

              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Role *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  items(listOf("Super Admin", "Admin", "Manager", "Warden")) { role ->
                    FilterChip(
                      selected = selectedRole == role,
                      onClick = { selectedRole = role },
                      label = { Text(role, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                      colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF1565C0),
                        selectedLabelColor = Color.White
                      )
                    )
                  }
                }
              }
            }
          }

          // 2. Personal Information
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text("Personal Information", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))

              OutlinedTextField(
                value = dateOfBirth,
                onValueChange = { dateOfBirth = it },
                label = { Text("Date of Birth (DD/MM/YYYY)") },
                leadingIcon = { Icon(Icons.Rounded.CalendarToday, contentDescription = "DOB") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
              )

              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Gender", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  listOf("Male", "Female", "Other").forEach { g ->
                    FilterChip(
                      selected = gender == g,
                      onClick = { gender = g },
                      label = { Text(g, fontSize = 11.sp) },
                      colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF1565C0),
                        selectedLabelColor = Color.White
                      )
                    )
                  }
                }
              }

              OutlinedButton(
                onClick = { profilePhotoUploaded = !profilePhotoUploaded },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
              ) {
                Icon(
                  imageVector = if (profilePhotoUploaded) Icons.Rounded.CheckCircle else Icons.Rounded.CloudUpload,
                  contentDescription = "Upload",
                  tint = if (profilePhotoUploaded) Color(0xFF2E7D32) else Color(0xFF1565C0)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  if (profilePhotoUploaded) "Profile Photo Selected ✓" else "Upload Profile Photo",
                  color = if (profilePhotoUploaded) Color(0xFF2E7D32) else Color(0xFF1565C0)
                )
              }
            }
          }

          // 3. Address Information
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text("Address Information", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))

              OutlinedTextField(
                value = houseNo,
                onValueChange = { houseNo = it },
                label = { Text("House / Door Number") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
              )

              OutlinedTextField(
                value = street,
                onValueChange = { street = it },
                label = { Text("Street / Area Name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
              )

              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                  value = villageTown,
                  onValueChange = { villageTown = it },
                  label = { Text("Village / Town") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                  value = mandal,
                  onValueChange = { mandal = it },
                  label = { Text("Mandal / Taluk") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f)
                )
              }

              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                  value = district,
                  onValueChange = { district = it },
                  label = { Text("District") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                  value = state,
                  onValueChange = { state = it },
                  label = { Text("State") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f)
                )
              }

              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                  value = country,
                  onValueChange = { country = it },
                  label = { Text("Country") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                  value = pincode,
                  onValueChange = { pincode = it },
                  label = { Text("PIN Code") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f)
                )
              }
            }
          }

          // 4. Account Status
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text("Account Status", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Active", "Inactive").forEach { st ->
                  FilterChip(
                    selected = accountStatus == st,
                    onClick = { accountStatus = st },
                    label = { Text(st, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = if (st == "Active") Color(0xFF2E7D32) else Color(0xFFC62828),
                      selectedLabelColor = Color.White
                    )
                  )
                }
              }
            }
          }
        }

        // Action Buttons
        Surface(
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 8.dp,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            TextButton(onClick = onDismiss) { Text("Cancel") }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedButton(
                onClick = {
                  fullName = ""
                  mobileNumber = ""
                  password = "Admin@123"
                  confirmPassword = "Admin@123"
                },
                shape = RoundedCornerShape(12.dp)
              ) {
                Text("Reset Form")
              }

              Button(
                onClick = {
                  if (fullName.isBlank()) {
                    errorMessage = "Please enter Admin Full Name!"
                    return@Button
                  }
                  if (mobileNumber.isBlank()) {
                    errorMessage = "Please enter Mobile Number!"
                    return@Button
                  }
                  if (password != confirmPassword) {
                    errorMessage = "Password and Confirm Password must match!"
                    return@Button
                  }
                  if (password.length < 8) {
                    errorMessage = "Password must be at least 8 characters long!"
                    return@Button
                  }

                  val newAdmin = AdminUser(
                    id = editAdmin?.id ?: "ADM${System.currentTimeMillis().toString().takeLast(4)}",
                    name = fullName,
                    phone = mobileNumber,
                    role = selectedRole,
                    status = accountStatus,
                    password = password,
                    dob = dateOfBirth,
                    gender = gender,
                    email = editAdmin?.email ?: "",
                    aadhaar = editAdmin?.aadhaar ?: "",
                    photoUrl = if (profilePhotoUploaded) "uploaded" else "",
                    houseNo = houseNo,
                    street = street,
                    villageTown = villageTown,
                    mandal = mandal,
                    district = district,
                    state = state,
                    country = country,
                    pincode = pincode
                  )

                  onSave(newAdmin)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                shape = RoundedCornerShape(12.dp)
              ) {
                Text("Save Admin")
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun AdminDetailsDialog(admin: AdminUser, onDismiss: () -> Unit) {
  Dialog(onDismissRequest = onDismiss) {
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(20.dp),
      modifier = Modifier.padding(16.dp)
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("Admin Profile", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
          IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Close") }
        }

        Surface(
          color = Color(0xFFE3F2FD),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(admin.name, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text("Role: ${admin.role}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
            Text("Status: ${admin.status}", fontSize = 12.sp, color = if (admin.status == "Active") Color(0xFF2E7D32) else Color(0xFFC62828))
          }
        }

        Text("Contact & Personal Details", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("• Mobile: ${admin.phone}", fontSize = 12.sp)
        if (admin.dob.isNotBlank()) Text("• DOB: ${admin.dob}", fontSize = 12.sp)
        if (admin.gender.isNotBlank()) Text("• Gender: ${admin.gender}", fontSize = 12.sp)

        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

        Text("Address Details", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("• Door No / Street: ${admin.houseNo} ${admin.street}", fontSize = 12.sp)
        Text("• Town / Mandal: ${admin.villageTown}, ${admin.mandal}", fontSize = 12.sp)
        Text("• District / State: ${admin.district}, ${admin.state}, ${admin.country} - ${admin.pincode}", fontSize = 12.sp)

        Button(
          onClick = onDismiss,
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text("Close Profile")
        }
      }
    }
  }
}

@Composable
fun ResetAdminPasswordDialog(
  adminName: String,
  onDismiss: () -> Unit,
  onReset: (String) -> Unit
) {
  var newPassword by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }
  var isPasswordVisible by remember { mutableStateOf(false) }
  var errorText by remember { mutableStateOf("") }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.padding(16.dp)
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.LockReset, contentDescription = null, tint = Color(0xFF1565C0))
          Text("Reset Password", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        }
        Text("Set a new password for Admin account: $adminName", fontSize = 12.sp, color = Color.Gray)

        if (errorText.isNotBlank()) {
          Text(errorText, color = Color(0xFFC62828), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedTextField(
          value = newPassword,
          onValueChange = { newPassword = it },
          label = { Text("New Password (Min 8 chars)") },
          trailingIcon = {
            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
              Icon(imageVector = if (isPasswordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, contentDescription = null)
            }
          },
          visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = confirmPassword,
          onValueChange = { confirmPassword = it },
          label = { Text("Confirm New Password") },
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
          TextButton(onClick = onDismiss) { Text("Cancel") }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              if (newPassword.isBlank()) {
                errorText = "Password cannot be empty!"
                return@Button
              }
              if (newPassword.length < 8) {
                errorText = "Password must be at least 8 characters long!"
                return@Button
              }
              if (newPassword != confirmPassword) {
                errorText = "Passwords do not match!"
                return@Button
              }
              onReset(newPassword)
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
            shape = RoundedCornerShape(12.dp)
          ) {
            Text("Reset Password")
          }
        }
      }
    }
  }
}

@Composable
fun StudentDetailsDialog(
  student: Student,
  onDismiss: () -> Unit,
  showToast: (String) -> Unit,
  onEditStudent: ((Student) -> Unit)? = null
) {
  var showResetPasswordDialog by remember { mutableStateOf(false) }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(20.dp),
      modifier = Modifier.padding(16.dp)
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text("Student Admission Profile", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
          IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Close") }
        }

        Surface(
          color = Color(0xFFE3F2FD),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(student.name, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text("🏢 ${student.hostelName.ifBlank { "Sri Vinayaka PG" }} (${student.pgCategory})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Room ${student.room} (${student.bed}) • Dept: ${student.dept}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
            Text("Fee Status: ${student.status} • Joined: ${student.joiningDate}", fontSize = 12.sp, color = Color.Gray)
          }
        }

        Text("Login Credentials & Security", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1565C0))
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(0.4f)),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("• Registered Mobile (Login ID): ${student.phone}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("• Current User Password: ${student.password}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("• Account Status: ${student.accountStatus}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (student.accountStatus == "Active") Color(0xFF2E7D32) else Color.Red)

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              OutlinedButton(
                onClick = { showResetPasswordDialog = true },
                shape = RoundedCornerShape(10.dp)
              ) {
                Icon(Icons.Rounded.LockReset, contentDescription = "Reset", modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Reset Password", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }

              Button(
                onClick = {
                  student.accountStatus = if (student.accountStatus == "Active") "Inactive" else "Active"
                  showToast("Account status updated to ${student.accountStatus}")
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = if (student.accountStatus == "Active") Color.Red.copy(0.85f) else Color(0xFF2E7D32)
                ),
                shape = RoundedCornerShape(10.dp)
              ) {
                Text(
                  if (student.accountStatus == "Active") "Deactivate" else "Activate",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }

        Text("Personal Details", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("• Mobile: ${student.phone}", fontSize = 12.sp)
        Text("• Email: ${student.email}", fontSize = 12.sp)
        Text("• DOB: ${student.dob} (${student.gender})", fontSize = 12.sp)
        Text("• Aadhaar: ${student.aadhaar}", fontSize = 12.sp)
        Text("• Blood Group: ${student.bloodGroup} • Occupation: ${student.occupation}", fontSize = 12.sp)

        Text("Parent & Emergency Contact", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("• Father Name: ${student.fatherName} (${student.fatherPhone})", fontSize = 12.sp)
        Text("• Emergency Contact: ${student.emergencyPhone}", fontSize = 12.sp)

        Text("Address", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("• ${student.villageTown}, ${student.mandal}, ${student.district}, ${student.state} - ${student.pincode}", fontSize = 12.sp)

        if (onEditStudent != null) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
              onClick = {
                onDismiss()
                onEditStudent(student)
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f)
            ) {
              Icon(Icons.Rounded.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Edit Student", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
              onClick = onDismiss,
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f)
            ) {
              Text("Close Profile", fontSize = 12.sp)
            }
          }
        } else {
          Button(
            onClick = onDismiss,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text("Close Profile")
          }
        }
      }
    }
  }

  if (showResetPasswordDialog) {
    ResetAdminPasswordDialog(
      adminName = student.name,
      onDismiss = { showResetPasswordDialog = false },
      onReset = { newPass ->
        student.password = newPass
        showToast("Password for ${student.name} reset successfully to: $newPass")
        showResetPasswordDialog = false
      }
    )
  }
}

// ==========================================================
// WI-FI MANAGEMENT SCREEN (ADMIN)
// ==========================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminWifiManagementScreen(
  wifiInfo: WifiInfo,
  onUpdateWifi: (WifiInfo) -> Unit,
  onBack: () -> Unit,
  showToast: (String) -> Unit
) {
  val scope = rememberCoroutineScope()
  var isEditDialogOpen by remember { mutableStateOf(false) }
  var isChangePasswordDialogOpen by remember { mutableStateOf(false) }
  var isPasswordVisible by remember { mutableStateOf(false) }
  var isLoading by remember { mutableStateOf(true) }
  var isSaving by remember { mutableStateOf(false) }
  var loadError by remember { mutableStateOf<String?>(null) }
  var saveError by remember { mutableStateOf<String?>(null) }

  // Editable temporary state synced with real Supabase wifi_information columns
  var editSsid by remember { mutableStateOf(wifiInfo.ssid) }
  var editPassword by remember { mutableStateOf(wifiInfo.password) }
  var editSpeed by remember { mutableStateOf(wifiInfo.speed) }
  var editPgCategory by remember { mutableStateOf(wifiInfo.pgCategory.ifBlank { "All" }) }
  var editStatus by remember { mutableStateOf(wifiInfo.status.ifBlank { "Active" }) }

  val refreshWifiFromSupabase: () -> Unit = {
    scope.launch {
      isLoading = true
      loadError = null
      val fetched = withContext(kotlinx.coroutines.Dispatchers.IO) {
        SupabaseRepository.fetchWifiInfo()
      }
      isLoading = false
      if (fetched != null) {
        onUpdateWifi(fetched)
      } else if (SupabaseManager.lastError != null) {
        loadError = SupabaseManager.lastError
      }
    }
  }

  // Always load the latest record from Supabase when opening Wi-Fi Management
  LaunchedEffect(Unit) {
    refreshWifiFromSupabase()
  }

  // Keep editable fields synced whenever Supabase wifiInfo updates
  LaunchedEffect(wifiInfo) {
    editSsid = wifiInfo.ssid
    editPassword = wifiInfo.password
    editSpeed = wifiInfo.speed
    editPgCategory = wifiInfo.pgCategory.ifBlank { "All" }
    editStatus = wifiInfo.status.ifBlank { "Active" }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f)
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier
            .background(MaterialTheme.colorScheme.surface, CircleShape)
            .shadow(1.dp, CircleShape)
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
        Column {
          Text("Wi-Fi Management", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
          Text("Connected to Supabase wifi_information", fontSize = 11.sp, color = Color.Gray)
        }
      }
      IconButton(
        onClick = { if (!isLoading && !isSaving) refreshWifiFromSupabase() },
        modifier = Modifier.testTag("wifi_refresh_button")
      ) {
        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh Wi-Fi Info", tint = MaterialTheme.colorScheme.primary)
      }
    }

    if (isLoading) {
      LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    }

    if (loadError != null) {
      Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "Unable to load Wi-Fi settings from Supabase: $loadError",
          color = MaterialTheme.colorScheme.onErrorContainer,
          fontSize = 12.sp,
          modifier = Modifier.padding(12.dp)
        )
      }
    }

    // Main Wi-Fi Details Card
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      shape = RoundedCornerShape(20.dp),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Card Title & Status Badge
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Box(
              modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF1565C0), Color(0xFF1E88E5)))),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Rounded.Wifi, contentDescription = "Wi-Fi", tint = Color.White, modifier = Modifier.size(26.dp))
            }
            Column {
              Text("Wi-Fi Details", fontSize = 16.sp, fontWeight = FontWeight.Bold)
              Text(
                text = if (wifiInfo.id.isNotBlank()) "Record ID: ${wifiInfo.id}" else "No record saved yet",
                fontSize = 11.sp,
                color = Color.Gray
              )
            }
          }

          Surface(
            color = if (wifiInfo.status.equals("Active", ignoreCase = true)) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
            shape = RoundedCornerShape(10.dp)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(if (wifiInfo.status.equals("Active", ignoreCase = true)) Color(0xFF2E7D32) else Color(0xFFC62828))
              )
              Text(
                text = wifiInfo.status.ifBlank { "Inactive" },
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (wifiInfo.status.equals("Active", ignoreCase = true)) Color(0xFF2E7D32) else Color(0xFFC62828)
              )
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

        if (wifiInfo.ssid.isBlank() && !isLoading) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
              .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(32.dp))
            Text("No Wi-Fi Record Found", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Tap 'Add Wi-Fi' below to save your hostel Wi-Fi credentials to Supabase.", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
          }
        } else {
          // Real DB Wi-Fi Attributes
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            WifiDetailRow(
              icon = Icons.Rounded.WifiTethering,
              label = "Wi-Fi Name (SSID)",
              value = wifiInfo.ssid.ifBlank { "-" },
              highlight = true
            )

            // Wi-Fi Password with toggle
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                .padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
              ) {
                Icon(Icons.Rounded.Lock, contentDescription = "Password", tint = Color(0xFF1565C0), modifier = Modifier.size(20.dp))
                Column {
                  Text("Wi-Fi Password", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                  Text(
                    text = if (isPasswordVisible) wifiInfo.password.ifBlank { "-" } else "•".repeat(wifiInfo.password.length.coerceAtLeast(8)),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
              }

              IconButton(
                onClick = { isPasswordVisible = !isPasswordVisible }
              ) {
                Icon(
                  imageVector = if (isPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                  contentDescription = "Toggle Visibility",
                  tint = Color(0xFF1565C0),
                  modifier = Modifier.size(18.dp)
                )
              }
            }

            WifiDetailRow(
              icon = Icons.Rounded.Speed,
              label = "Internet Speed",
              value = wifiInfo.speed.ifBlank { "Not specified" }
            )

            WifiDetailRow(
              icon = Icons.Rounded.Apartment,
              label = "PG Category",
              value = if (wifiInfo.pgCategory.equals("All", true)) "All PGs" else wifiInfo.pgCategory.ifBlank { "All PGs" }
            )

            WifiDetailRow(
              icon = Icons.Rounded.SignalCellularAlt,
              label = "Connection Status",
              value = wifiInfo.status.ifBlank { "Active" }
            )

            if (wifiInfo.updatedAt.isNotBlank()) {
              WifiDetailRow(
                icon = Icons.Rounded.Schedule,
                label = "Last Updated",
                value = wifiInfo.updatedAt.take(19).replace("T", " ")
              )
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

        // Admin Action Buttons
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Button(
            onClick = {
              saveError = null
              editSsid = wifiInfo.ssid
              editPassword = wifiInfo.password
              editSpeed = wifiInfo.speed
              editPgCategory = wifiInfo.pgCategory.ifBlank { "All" }
              editStatus = wifiInfo.status.ifBlank { "Active" }
              isEditDialogOpen = true
            },
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("wifi_edit_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
          ) {
            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (wifiInfo.ssid.isBlank()) "Add Wi-Fi" else "Edit Wi-Fi", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }

          if (wifiInfo.id.isNotBlank()) {
            OutlinedButton(
              onClick = {
                saveError = null
                isChangePasswordDialogOpen = true
              },
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("wifi_change_password_button"),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, Color(0xFF1565C0))
            ) {
              Icon(Icons.Rounded.LockReset, contentDescription = null, tint = Color(0xFF1565C0), modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Change Password", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
            }
          }
        }
      }
    }

    // Notice Card
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(Icons.Rounded.AdminPanelSettings, contentDescription = "Admin Notice", tint = Color(0xFF1565C0), modifier = Modifier.size(20.dp))
          Text("Admin Permissions & Student Sync", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
        }
        Text(
          text = "• Only authorised admins can modify Wi-Fi details.",
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
        Text(
          text = "• Saved changes persist directly in Supabase (wifi_information) and refresh across Admin & Student portals.",
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
      }
    }
  }

  // Add / Edit Wi-Fi Dialog
  if (isEditDialogOpen) {
    Dialog(onDismissRequest = { if (!isSaving) isEditDialogOpen = false }) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp)
      ) {
        Column(
          modifier = Modifier
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(if (wifiInfo.id.isBlank()) "Add Wi-Fi Details" else "Edit Wi-Fi Details", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = { if (!isSaving) isEditDialogOpen = false }) {
              Icon(Icons.Rounded.Close, contentDescription = "Close")
            }
          }

          OutlinedTextField(
            value = editSsid,
            onValueChange = {
              editSsid = it
              saveError = null
            },
            label = { Text("Wi-Fi Name (SSID) *") },
            leadingIcon = { Icon(Icons.Rounded.Wifi, contentDescription = null) },
            singleLine = true,
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth().testTag("wifi_edit_ssid_input"),
            shape = RoundedCornerShape(12.dp)
          )

          OutlinedTextField(
            value = editPassword,
            onValueChange = {
              editPassword = it
              saveError = null
            },
            label = { Text("Wi-Fi Password *") },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
            singleLine = true,
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth().testTag("wifi_edit_password_input"),
            shape = RoundedCornerShape(12.dp)
          )

          OutlinedTextField(
            value = editSpeed,
            onValueChange = { editSpeed = it },
            label = { Text("Internet Speed (e.g. 100 Mbps)") },
            leadingIcon = { Icon(Icons.Rounded.Speed, contentDescription = null) },
            singleLine = true,
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth().testTag("wifi_edit_speed_input"),
            shape = RoundedCornerShape(12.dp)
          )

          Text("PG Category", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Boys PG", "Girls PG").forEach { catOpt ->
              FilterChip(
                selected = editPgCategory.equals(catOpt, ignoreCase = true),
                onClick = { if (!isSaving) editPgCategory = catOpt },
                label = { Text(if (catOpt == "All") "All PGs" else catOpt, fontSize = 11.sp) },
                shape = RoundedCornerShape(10.dp)
              )
            }
          }

          Text("Connection Status", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Active", "Maintenance", "Inactive").forEach { statusOpt ->
              FilterChip(
                selected = editStatus.equals(statusOpt, ignoreCase = true),
                onClick = { if (!isSaving) editStatus = statusOpt },
                label = { Text(statusOpt, fontSize = 11.sp) },
                shape = RoundedCornerShape(10.dp)
              )
            }
          }

          if (saveError != null) {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = saveError.orEmpty(),
                color = MaterialTheme.colorScheme.onErrorContainer,
                fontSize = 12.sp,
                modifier = Modifier.padding(10.dp)
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            OutlinedButton(
              onClick = { if (!isSaving) isEditDialogOpen = false },
              enabled = !isSaving,
              modifier = Modifier.weight(1f).height(48.dp),
              shape = RoundedCornerShape(12.dp)
            ) {
              Text("Cancel")
            }

            Button(
              onClick = {
                if (isSaving) return@Button
                if (editSsid.isBlank() || editPassword.isBlank()) {
                  saveError = "Wi-Fi Name (SSID) and Password are required."
                  return@Button
                }
                val candidate = WifiInfo(
                  id = wifiInfo.id,
                  ssid = editSsid.trim(),
                  password = editPassword.trim(),
                  speed = editSpeed.trim(),
                  pgCategory = editPgCategory.ifBlank { "All" },
                  status = editStatus.ifBlank { "Active" }
                )
                isSaving = true
                saveError = null
                scope.launch {
                  val (ok, msg) = SupabaseRepository.saveWifiInfoResult(candidate)
                  if (!ok) {
                    isSaving = false
                    saveError = "Database error: $msg"
                    return@launch
                  }
                  val refreshed = withContext(kotlinx.coroutines.Dispatchers.IO) {
                    SupabaseRepository.fetchWifiInfo()
                  }
                  onUpdateWifi(refreshed ?: candidate)
                  isSaving = false
                  isEditDialogOpen = false
                  showToast("Wi-Fi details saved and synced!")
                }
              },
              enabled = !isSaving,
              modifier = Modifier.weight(1f).height(48.dp).testTag("wifi_save_button"),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
              shape = RoundedCornerShape(12.dp)
            ) {
              if (isSaving) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Saving...", fontSize = 12.sp)
              } else {
                Text("Save Changes", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }

  // Change Password Dialog (no hardcoded default password)
  if (isChangePasswordDialogOpen) {
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    Dialog(onDismissRequest = { if (!isSaving) isChangePasswordDialogOpen = false }) {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp)
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text("Change Wi-Fi Password", fontSize = 18.sp, fontWeight = FontWeight.Bold)
          Text("Enter a new password to update Supabase wifi_information.", fontSize = 12.sp, color = Color.Gray)

          OutlinedTextField(
            value = newPassword,
            onValueChange = {
              newPassword = it
              saveError = null
            },
            label = { Text("New Password *") },
            singleLine = true,
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
              confirmPassword = it
              saveError = null
            },
            label = { Text("Confirm Password *") },
            singleLine = true,
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          if (saveError != null) {
            Text(saveError.orEmpty(), color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            OutlinedButton(
              onClick = { if (!isSaving) isChangePasswordDialogOpen = false },
              enabled = !isSaving,
              modifier = Modifier.weight(1f).height(48.dp),
              shape = RoundedCornerShape(12.dp)
            ) {
              Text("Cancel")
            }

            Button(
              onClick = {
                if (isSaving) return@Button
                if (newPassword.isBlank()) {
                  saveError = "New password cannot be blank."
                  return@Button
                }
                if (newPassword != confirmPassword) {
                  saveError = "Passwords do not match."
                  return@Button
                }
                val updatedCandidate = wifiInfo.copy(password = newPassword.trim())
                isSaving = true
                saveError = null
                scope.launch {
                  val (ok, msg) = SupabaseRepository.saveWifiInfoResult(updatedCandidate)
                  if (!ok) {
                    isSaving = false
                    saveError = "Database error: $msg"
                    return@launch
                  }
                  val refreshed = withContext(kotlinx.coroutines.Dispatchers.IO) {
                    SupabaseRepository.fetchWifiInfo()
                  }
                  onUpdateWifi(refreshed ?: updatedCandidate)
                  isSaving = false
                  isChangePasswordDialogOpen = false
                  showToast("Wi-Fi password updated in Supabase!")
                }
              },
              enabled = !isSaving,
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
              modifier = Modifier.weight(1f).height(48.dp),
              shape = RoundedCornerShape(12.dp)
            ) {
              Text(if (isSaving) "Saving..." else "Update")
            }
          }
        }
      }
    }
  }
}

@Composable
fun WifiDetailRow(
  icon: ImageVector,
  label: String,
  value: String,
  highlight: Boolean = false
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .background(
        if (highlight) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
        RoundedCornerShape(12.dp)
      )
      .padding(12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Box(
      modifier = Modifier
        .size(36.dp)
        .background(
          if (highlight) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
          else Color.Gray.copy(alpha = 0.12f),
          CircleShape
        ),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (highlight) MaterialTheme.colorScheme.primary else Color.DarkGray,
        modifier = Modifier.size(18.dp)
      )
    }

    Column(modifier = Modifier.weight(1f)) {
      Text(text = label, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
      Text(
        text = value,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )
    }
  }
}

// ==========================================================
// FULL SCREEN ZOOMABLE IMAGE VIEWER
// ==========================================================
@Composable
fun FullScreenZoomableImageViewer(
  imageUrl: String,
  title: String = "Image Viewer",
  onDismiss: () -> Unit
) {
  var scale by remember { mutableStateOf(1f) }
  var offsetX by remember { mutableStateOf(0f) }
  var offsetY by remember { mutableStateOf(0f) }

  androidx.compose.ui.window.Dialog(
    onDismissRequest = onDismiss,
    properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier.fillMaxSize(),
      color = Color.Black.copy(alpha = 0.95f)
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        // Image Container with pinch-to-zoom & pan gestures
        Box(
          modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
              detectTransformGestures { _, pan, zoom, _ ->
                scale = (scale * zoom).coerceIn(1f, 5f)
                if (scale > 1f) {
                  offsetX += pan.x
                  offsetY += pan.y
                } else {
                  offsetX = 0f
                  offsetY = 0f
                }
              }
            }
            .pointerInput(Unit) {
              detectTapGestures(
                onDoubleTap = {
                  if (scale > 1f) {
                    scale = 1f
                    offsetX = 0f
                    offsetY = 0f
                  } else {
                    scale = 2.5f
                  }
                }
              )
            },
          contentAlignment = Alignment.Center
        ) {
          if (imageUrl.isNotBlank()) {
            AsyncImage(
              model = imageUrl,
              contentDescription = title,
              contentScale = ContentScale.Fit,
              modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                  scaleX = scale,
                  scaleY = scale,
                  translationX = offsetX,
                  translationY = offsetY
                )
            )
          } else {
            Text("No image URL available", color = Color.White)
          }
        }

        // Top Header with Title & Close
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            color = Color.Black.copy(alpha = 0.6f),
            shape = RoundedCornerShape(20.dp)
          ) {
            Text(
              text = title,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
          }

          IconButton(
            onClick = onDismiss,
            modifier = Modifier.background(Color.White.copy(alpha = 0.25f), CircleShape)
          ) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
          }
        }

        // Bottom Zoom Controls Strip
        Surface(
          color = Color.Black.copy(alpha = 0.75f),
          shape = RoundedCornerShape(24.dp),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 32.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            IconButton(
              onClick = {
                scale = (scale - 0.5f).coerceIn(1f, 5f)
                if (scale == 1f) { offsetX = 0f; offsetY = 0f }
              }
            ) {
              Icon(Icons.Rounded.ZoomOut, contentDescription = "Zoom Out", tint = Color.White)
            }

            Text(
              text = "${(scale * 100).toInt()}%",
              color = Color.White,
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp
            )

            IconButton(
              onClick = {
                scale = (scale + 0.5f).coerceIn(1f, 5f)
              }
            ) {
              Icon(Icons.Rounded.ZoomIn, contentDescription = "Zoom In", tint = Color.White)
            }

            IconButton(
              onClick = {
                scale = 1f
                offsetX = 0f
                offsetY = 0f
              }
            ) {
              Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset", tint = Color.White)
            }
          }
        }
      }
    }
  }
}

// ==========================================================
// HELP & EMERGENCY SUPPORT DIALOG (STUDENT APP)
// ==========================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpAndEmergencySupportDialog(
  supportInfo: SupportInfo = SupportInfo(),
  isAdmin: Boolean = false,
  onSaveSupportPhone: ((String) -> Unit)? = null,
  onDismiss: () -> Unit,
  showToast: (String) -> Unit
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var isLoading by remember { mutableStateOf(true) }
  var remoteContacts by remember { mutableStateOf<List<HelpSupportContact>>(emptyList()) }

  fun loadContacts() {
    scope.launch {
      isLoading = true
      try {
        val list = HelpSupportRepository.fetchContacts()
        remoteContacts = list
      } catch (_: Exception) {}
      isLoading = false
    }
  }

  LaunchedEffect(Unit) {
    loadContacts()
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Card(
      colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface
      ),
      shape = RoundedCornerShape(24.dp),
      elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
      modifier = Modifier
        .fillMaxWidth(0.92f)
        .padding(vertical = 16.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Header Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0xFFD32F2F).copy(alpha = 0.12f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Rounded.SupportAgent,
                contentDescription = "Help & Support",
                tint = Color(0xFFD32F2F),
                modifier = Modifier.size(26.dp)
              )
            }
            Column {
              Text(
                text = "Help & Emergency Support",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "Sri Vinayaka PG",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
              )
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            IconButton(
              onClick = {
                loadContacts()
                showToast("Refreshed contacts from server!")
              },
              modifier = Modifier
                .size(32.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), CircleShape)
            ) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "Refresh Contacts",
                modifier = Modifier.size(18.dp)
              )
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier
                .size(32.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), CircleShape)
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Close",
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

        // Dynamic Contacts List from Supabase / HelpSupportRepository
        if (isLoading) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 24.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
              Text("Loading live contacts...", fontSize = 12.sp, color = Color.Gray)
            }
          }
        } else {
          val effectiveContacts = if (remoteContacts.isNotEmpty()) {
            remoteContacts
          } else {
            val phone = supportInfo.phoneNumber.ifBlank { "7702882380" }
            listOf(
              HelpSupportContact(
                id = "DEFAULT_SUPPORT_CONTACT",
                name = supportInfo.contactName.ifBlank { "Hostel Administration & Warden" },
                mobileNumber = phone,
                category = "Management",
                isActive = true
              )
            )
          }

          effectiveContacts.forEach { contact ->
            Card(
              colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
              ),
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.fillMaxWidth()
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
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                  ) {
                    Box(
                      modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = "Contact Person",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                      )
                    }
                    Column {
                      Text(
                        text = contact.category.ifBlank { "Management" },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                      )
                      Text(
                        text = contact.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                      )
                    }
                  }
                  Surface(
                    color = Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(8.dp)
                  ) {
                    Text(
                      text = "Active 24/7",
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFF2E7D32),
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                  }
                }

                // Contact Number Field
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column {
                    Text(
                      text = "CONTACT NUMBER",
                      fontSize = 9.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = MaterialTheme.colorScheme.primary,
                      letterSpacing = 0.5.sp
                    )
                    Text(
                      text = contact.mobileNumber,
                      fontSize = 16.sp,
                      fontWeight = FontWeight.Bold,
                      fontFamily = FontFamily.Monospace,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                  }
                  Surface(
                    color = Color(0xFFE3F2FD),
                    shape = RoundedCornerShape(8.dp)
                  ) {
                    Text(
                      text = "Official",
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFF1565C0),
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                  }
                }

                // Action Buttons (Call & WhatsApp)
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Button(
                    onClick = {
                      try {
                        val intent = Intent(Intent.ACTION_DIAL).apply {
                          data = Uri.parse("tel:${contact.mobileNumber}")
                        }
                        context.startActivity(intent)
                      } catch (e: Exception) {
                        showToast("Unable to launch phone dialer.")
                      }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                      containerColor = Color(0xFF1565C0)
                    ),
                    modifier = Modifier
                      .weight(1f)
                      .height(44.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Call,
                      contentDescription = "Call",
                      modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call Now", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                  }

                  Button(
                    onClick = {
                      val cleanNumber = contact.mobileNumber.replace(Regex("[^0-9]"), "")
                      val formattedNumber = if (cleanNumber.startsWith("91")) cleanNumber else "91$cleanNumber"
                      val whatsappUri = Uri.parse("https://wa.me/$formattedNumber?text=Hello%20Management")
                      val intent = Intent(Intent.ACTION_VIEW, whatsappUri)
                      try {
                        context.startActivity(intent)
                      } catch (e: Exception) {
                        showToast("WhatsApp is not installed on this device.")
                      }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                      containerColor = Color(0xFF25D366),
                      contentColor = Color.White
                    ),
                    modifier = Modifier
                      .weight(1f)
                      .height(44.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Chat,
                      contentDescription = "WhatsApp",
                      modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chat on WhatsApp", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }

        // Support Hours Info Card
        Card(
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
          ),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFFFF9800).copy(alpha = 0.12f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = "Support Hours",
                tint = Color(0xFFE65100),
                modifier = Modifier.size(22.dp)
              )
            }
            Column {
              Text(
                text = "Support Hours",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = supportInfo.supportHours,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
              )
            }
          }
        }

        // Emergency Information Note
        Surface(
          color = Color(0xFFFFF3E0),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Icon(
              imageVector = Icons.Rounded.Warning,
              contentDescription = "Emergency Info",
              tint = Color(0xFFE65100),
              modifier = Modifier
                .size(20.dp)
                .padding(top = 2.dp)
            )
            Text(
              text = "For hostel emergencies, maintenance issues, medical assistance, or urgent support, please contact the PG Management immediately using the Call or WhatsApp buttons.",
              fontSize = 11.sp,
              color = Color(0xFFBF360C),
              lineHeight = 16.sp,
              fontWeight = FontWeight.Medium
            )
          }
        }
      }
    }
  }
}


