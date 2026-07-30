package com.sbstechnologies.groceryapp.user.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.model.usermodel.UserProfile
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.repository.AuthRepository
import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userNavController: NavController,
    viewModel: AuthViewModel,
    rootNavController: NavController
) {
    val context = LocalContext.current
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val session by viewModel.userSessionState.collectAsStateWithLifecycle()
    val userId = session?.userId ?: 0
    val token = session?.token ?: ""

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF4F5F7))) {
        userProfile?.let { user ->
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                ProfileHeader(
                    user = user,
                    onImageSelected = { uri -> viewModel.uploadImage(uri, context, userId, user.name ?: "") },
                    onNameUpdated = { newName -> viewModel.updateName(newName, userId) }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Merged Card containing all sections
                ProfileCard {
                            // Account Details
                    MenuSectionTitle("Account Details")
                    AccountMenuRow(Icons.Default.Share, "Referral Code", user.referralCode ?: "N/A") {
                        shareToWhatsApp(context, "Use my referral code: ${user.referralCode ?: "N/A"}")
                    }
                    MenuDivider()
                    AccountMenuRow(Icons.Default.Check, "Status", user.userStatus ?: "N/A") {}

                    MenuDivider()
                    AccountMenuRow(Icons.Default.Info, "Help & Support", "Get in touch with us") {
                        rootNavController.navigate("help_support")
                    }

                    // App Info
                    MenuSectionTitle("App Info")
                    AccountMenuRow(Icons.Default.Star, "About Us", "Learn more about our app") {
                        rootNavController.navigate("app_info")
                    }
                    MenuDivider()
                    AccountMenuRow(Icons.AutoMirrored.Filled.ExitToApp, "Logout", "Sign out") {
                        viewModel.logout(userId, token.toString())
                        rootNavController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        } ?: CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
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
    user: UserProfile,
    onImageSelected: (Uri) -> Unit,
    onNameUpdated: (String) -> Unit
) {
    val context = LocalContext.current
    var isEditingName by remember { mutableStateOf(false) }
    var tempName by remember(user.name) { mutableStateOf(user.name ?: "") }
    var showOptions by remember { mutableStateOf(false) }
    var tempImageUri by remember { mutableStateOf<Uri?>(null) }
    // Launcher for Gallery
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { onImageSelected(it) } }

    // Launcher for Camera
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
    // Brush concept: Professional light-to-green gradient
    val brush = Brush.verticalGradient(
        colors = listOf(
            Color.White,           // Top
            secondaryGreen     // Light Green bottom shade
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(brush)
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Professional Circular Image
        AsyncImage(
            model = "${NetworkConstants.BASE_URL}images/user/${user.profileImage}?t=${System.currentTimeMillis()}",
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
                trailingIcon = { IconButton(onClick = { isEditingName = false; onNameUpdated(tempName) }) { Icon(Icons.Default.Check, null, tint = secondaryGreen) } }
            )
        } else {
            Text(
                text = user.name ?: "Guest",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.clickable { isEditingName = true }.padding(4.dp)
            )
        }
        Text(text = user.email ?: "", fontSize = 13.sp, color = Color.Gray)
    }

    // Camera/Gallery Selection Dialog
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
@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {

    val context = LocalContext.current
    val nav = rememberNavController()
    val userPrefs = remember { UserPreferencesDataStore(context) }
    val repository = remember { AuthRepository(userPrefs = userPrefs) }
    val mockViewModel = remember { AuthViewModel(repository) }

    ProfileScreen(nav, mockViewModel, nav)
}