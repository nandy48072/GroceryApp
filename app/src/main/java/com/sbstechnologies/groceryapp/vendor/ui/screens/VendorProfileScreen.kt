package com.sbstechnologies.groceryapp.vendor.ui.screens


import android.content.*
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.sbstechnologies.groceryapp.data.model.vendormodel.VendorProfileData
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.VendorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorProfileScreen(
    authViewModel: AuthViewModel,
    vendorViewModel: VendorViewModel,
    rootNavController: NavController,
    vendorNavController: NavController
) {
    val context = LocalContext.current
    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()
    val userId = session?.userId ?: 0
    val token = session?.token ?: ""
    val profileData by vendorViewModel.vendorProfile.collectAsStateWithLifecycle()

    val store by vendorViewModel.store.collectAsStateWithLifecycle()

    var tempRadius by remember(store?.deliveryRadius) { mutableStateOf((store?.deliveryRadius ?: 0.0).toString()) }

    SideEffect {

        Log.d("ProfileDebug", "Recomposition: Current profileData is null? ${profileData == null}")

    }

    LaunchedEffect(userId) {

        Log.d("ProfileDebug", "LaunchedEffect triggered for userId: $userId")

        if (userId > 0) {

            vendorViewModel.loadProfile(userId)

        } else {

            Log.e("ProfileDebug", "Invalid userId: $userId. Cannot load profile.")
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF4F5F7))) {

        profileData?.let { user ->

            var isEditing by remember { mutableStateOf(false) }

            var tempName by remember(user.storeName) { mutableStateOf(user.storeName ?: "") }

            var tempAddress by remember(user.address) { mutableStateOf(user.address ?: "") }

            var tempFullName by remember(user.fullName) { mutableStateOf(user.fullName ?: "") }


            var tempLat by remember(store?.latitude) { mutableStateOf(store?.latitude.toString() ?: "") }

            var tempLng by remember(store?.longitude) { mutableStateOf(store?.longitude.toString() ?: "") }

            val scope = rememberCoroutineScope()

            val storeStatus = remember(store?.status) { mutableStateOf((store?.status ?: "").equals("open", ignoreCase = true)) }

            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {

                ProfileHeader(
                    user = user,
                    onImageSelected = { uri ->
                        vendorViewModel.updateVendorProfile(
                            userId = userId,
                            uri = uri,
                            context = context
                        )
                    },
                    onNameUpdated = { newName ->
                        vendorViewModel.updateVendorProfile(userId = userId, name = newName)
                    },
                    onBackClick = {
                        vendorNavController.popBackStack()
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                ProfileCard {

                    if (isEditing) {

                        OutlinedTextField(
                            value = tempName,
                            onValueChange = { tempName = it },
                            label = { Text("Store Name") },
                            modifier = Modifier.fillMaxWidth().padding(8.dp)
                        )

                        OutlinedTextField(
                            value = tempAddress,
                            onValueChange = {
                                tempAddress = it
                                // Optional: Auto-lookup when user stops typing
                            },
                            label = { Text("Address") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = secondaryGreen,
                                cursorColor = secondaryGreen,
                                focusedTextColor = Color.Black
                            ),
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            trailingIcon = {
                                IconButton(onClick = {
                                    scope.launch(Dispatchers.IO) {
                                        val coords = vendorViewModel.getLatLngFromAddress(context, tempAddress)
                                        withContext(Dispatchers.Main) {
                                            if (coords != null) {
                                                tempLat = coords.first.toString()
                                                tempLng = coords.second.toString()
                                            } else {
                                                Toast.makeText(context, "Address not found", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                }) { Icon(Icons.Default.Search, "Find Coords") }
                            }
                        )

                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = tempLat,
                                onValueChange = { tempLat = it },
                                label = { Text("Latitude") },
                                modifier = Modifier.weight(1f).padding(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = secondaryGreen,
                                    cursorColor = secondaryGreen,
                                    focusedTextColor = Color.Black
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )
                            OutlinedTextField(
                                value = tempLng,
                                onValueChange = { tempLng = it },
                                label = { Text("Longitude") },
                                modifier = Modifier.weight(1f).padding(8.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = secondaryGreen,
                                    cursorColor = secondaryGreen,
                                    focusedTextColor = Color.Black
                                )
                            )
                        }
                        OutlinedTextField(
                            value = tempRadius,
                            onValueChange = { tempRadius = it },
                            label = { Text("Delivery Radius (km)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = secondaryGreen,
                                cursorColor = secondaryGreen,
                                focusedTextColor = Color.Black
                            )
                        )

                        Button(
                            onClick = {
                                isEditing = false
                                vendorViewModel.updateVendorProfile(
                                    userId = userId,
                                    storeName = tempName,
                                    address = tempAddress,
                                    lat = tempLat.toDoubleOrNull(),
                                    lon = tempLng.toDoubleOrNull(),
                                    deliveryRadius = tempRadius.toDoubleOrNull() ?: 0.0,
                                    context = context ,
                                    // Passing context for potential geocoding
                                )
                            },
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = secondaryGreen,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Save Store Details")
                        }
                    } else {

                        AccountMenuRow(Icons.Default.Storefront, "Store Name", user.storeName ?: "N/A") { isEditing = true }

                        MenuDivider()

                        AccountMenuRow(Icons.Default.LocationOn, "Address", user.address ?: "N/A") { isEditing = true }
                    }

                    MenuDivider()

                    AccountMenuRow(Icons.Default.Map, "Delivery Radius", "${store?.deliveryRadius ?: 0.0} km") {}

                    MenuSectionTitle("Account Details")

                    AccountMenuRow(Icons.Default.Share, "Referral Code", user.referralCode ?: "N/A") {
                        shareToWhatsApp(context, "Use my referral code: ${user.referralCode ?: "N/A"}")
                    }

                    MenuDivider()

                    AccountMenuRow(Icons.AutoMirrored.Filled.ExitToApp, "Logout", "Sign out") {
                        authViewModel.logout(userId, token)
                        rootNavController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))


                SlideToActionButton(
                    isOpen = (store?.status ?: "").equals("OPEN", ignoreCase = true),
                    onSlideComplete = {
                        val currentStatus = store?.status ?: "CLOSED"
                        val newStatus = if (currentStatus.equals("OPEN", ignoreCase = true)) "CLOSED" else "OPEN"
                        val mobile = store?.mobile

                        if (!mobile.isNullOrEmpty()) {
                            vendorViewModel.updateStoreStatus(newStatus, mobile, userId)
                        } else {
                            Log.e("StatusDebug", "Toggle failed: Mobile is null or empty!")
                        }
                    }
                )
            }
        } ?: CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
    }
}

@Composable
fun SlideToActionButton(
    isOpen: Boolean, // Updated parameter name
    onSlideComplete: () -> Unit
) {

    var offsetX by remember { mutableFloatStateOf(0f) }
    val maxOffset = 200f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 16.dp)
            .clip(CircleShape)
            .background(if (isOpen) secondaryGreen else Color.Red)
    ) {

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = if (isOpen) "SLIDE TO CLOSE" else "SLIDE TO OPEN",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .padding(4.dp)
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = {
                            // Only trigger if threshold is met
                            if (offsetX >= 150f) { // Lowered threshold slightly for easier triggering
                                onSlideComplete()
                            }
                            offsetX = 0f // Reset animation
                        }
                    ) { change, dragAmount ->
                        change.consume()
                        // Ensure it doesn't go negative or past max
                        offsetX = (offsetX + dragAmount.x).coerceIn(0f, maxOffset)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Gray)
        }
    }
}
@Composable
fun MenuSectionTitle(title: String) {

    Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = secondaryGreen,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp)
    )
}
@Composable
fun ProfileHeader(
    user: VendorProfileData,
    onImageSelected: (Uri) -> Unit,
    onNameUpdated: (String) -> Unit,
    onBackClick:()->Unit
) {


    val baseUrl= NetworkConstants.BASE_URL
    val context = LocalContext.current
    var isEditingName by remember { mutableStateOf(false) }
    var tempName by remember(user.fullName) { mutableStateOf(user.fullName ?: "") }
    var showOptions by remember { mutableStateOf(false) }
    var tempImageUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { onImageSelected(it) } }


    val cameraLauncher = rememberLauncherForActivityResult(

        contract = ActivityResultContracts.TakePicture()

    ) { success ->

        Log.d("CameraDebug", "Returned from camera. Success? $success")

        Log.d("CameraDebug", "Temp URI is: $tempImageUri")

        if (success && tempImageUri != null) {

            onImageSelected(tempImageUri!!)

        } else {
            // If it returns false, the camera was cancelled OR the file could not be saved
            Log.e("CameraDebug", "Camera action failed. Did you click the checkmark?")
        }
    }


    fun getTempUri(): Uri {

        val file = File(context.cacheDir, "profile_${System.currentTimeMillis()}.jpg")
        // Log the file path to verify it exists
        Log.d("CameraDebug", "Creating file at: ${file.absolutePath}")

        return androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider", // Ensure this matches AndroidManifest!
            file
        )
    }

    Box(modifier = Modifier.fillMaxWidth().background(secondaryGreen)) {

        // 2. Back Navigation Button
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.padding(top = 16.dp, start = 8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
            )
        }

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .background(secondaryGreen)
                .padding(vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally

        ) {

            AsyncImage(

                model = ImageRequest.Builder(LocalContext.current)
                    .data("${baseUrl}images/user/${user.profileImage}?t=${System.currentTimeMillis()}")
                    .memoryCachePolicy(CachePolicy.DISABLED) // Disable memory cache
                    .diskCachePolicy(CachePolicy.DISABLED)   // Disable disk cache
                    .build(),
                contentDescription = "Profile",
                error = rememberVectorPainter(Icons.Default.Person),
                fallback = rememberVectorPainter(Icons.Default.Person),
                placeholder = rememberVectorPainter(Icons.Default.Person),
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .border(3.dp, secondaryGreen, CircleShape)
                    .clickable { showOptions = true },
                contentScale = ContentScale.Crop

            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isEditingName) {

                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    singleLine = true,
                    modifier = Modifier.width(200.dp),
                    trailingIcon = {
                        IconButton(onClick = {
                            isEditingName = false; onNameUpdated(
                            tempName
                        )
                        }) { Icon(Icons.Default.Check, null, tint = secondaryGreen) }
                    }
                )
            } else {

                Text(
                    text = user.fullName ?: "Guest",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.clickable { isEditingName = true }.padding(4.dp)
                )
            }
            Text(text = user.email ?: "", fontSize = 13.sp, color = Color.White)
        }
    }


    if (showOptions) {

        AlertDialog(

            onDismissRequest = { showOptions = false },

            title = { Text("Update Photo") },

            text = { Text("Choose an option to update your profile picture") },

            confirmButton = {

                TextButton(onClick = {
                    galleryLauncher.launch("image/*")
                    showOptions = false
                }) { Text("Gallery") }
                            },
            dismissButton = {

                TextButton(onClick = {
                    val uri = getTempUri()
                    tempImageUri = uri // Assign to the state
                    cameraLauncher.launch(uri)
                    showOptions = false
                }) { Text("Camera") }

            }
        )
    }
}


fun shareToWhatsApp(context: Context, textToShare: String) {

    val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, textToShare)
        setPackage("com.whatsapp")
    }
    try {
        context.startActivity(whatsappIntent)
    } catch (e: Exception) {
        val generalShareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "${e}text/plain"
            putExtra(Intent.EXTRA_TEXT, textToShare)
        }
        context.startActivity(Intent.createChooser(generalShareIntent, "Share via"))
    }
}

@Composable
fun AccountMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icon,
            contentDescription = title,
            modifier = Modifier.size(20.dp),
            tint = Color(0xFF424242)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {

            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.Black)

            Spacer(modifier = Modifier.height(2.dp))

            Text(text = subtitle, fontSize = 12.sp, color = Color.Gray)
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Arrow Go",
            tint = Color(0xB39E9E9E),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun MenuDivider() {

    HorizontalDivider(
        modifier = Modifier.padding(start = 60.dp),
        color = Color(0xFFEEEEEE),
        thickness = 1.dp
    )
}


@Composable
fun ProfileCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(content = content)
    }
}
//@Preview(showBackground = true)
//@Composable
//fun DeliveryPartnerProfilePreview() {
//    // 1. Create a fake ViewModel instance
//    // Note: This requires a mock DeliveryRepository or simply passing a dummy
//    val mockRepository = DeliveryPartnerRepository(mockApi = null!!) // Simplified for preview
//    val mockDeliveryViewModel = DeliveryProfileViewModel(mockRepository)
//
//    // 2. You also need a mock AuthViewModel or pass null if logic allows
//    // For preview purposes, we provide a placeholder
//    val mockAuthViewModel = AuthViewModel(mockRepository)
//
//    MaterialTheme {
//        DeliveryPartnerProfileScreen(
//            userNavController = rememberNavController(),
//            authViewModel = mockAuthViewModel,
//            rootNavController = rememberNavController(),
//            deliveryProfileViewModel = mockDeliveryViewModel
//        )
//    }
//}