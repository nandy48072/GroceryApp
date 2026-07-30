package com.sbstechnologies.groceryapp.vendor.ui.screens

import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.sbstechnologies.groceryapp.data.model.vendormodel.CategoryList
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.vendor.ui.components.ImageUploadField
import com.sbstechnologies.groceryapp.viewmodel.VendorViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryUploadScreen(
    categories: List<CategoryList>,
    onSaveCategory: (String, String, String, String, Uri?) -> Unit,
    onSaveSubCategory: (Int, String, String, Uri?) -> Unit,
    onBackClick: () -> Unit,
    vendorViewModel: VendorViewModel
) {

    var selectedTab by remember { mutableIntStateOf(0) }

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val uploadState by vendorViewModel.uploadState.collectAsState()

    var showSuccessDialog by remember { mutableStateOf(false) }

    var showErrors by remember { mutableStateOf(false) }

    val context = LocalContext.current


    LaunchedEffect(uploadState) {

        uploadState?.let { message ->

            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

            // If the upload was successful, clear the image
            if (message.contains("added", ignoreCase = true)) {
                selectedImageUri = null
            }
            // Optional: Reset the ViewModel state so the toast doesn't
            // reappear on configuration changes (rotate phone)
            vendorViewModel.clearUploadState()
        }
    }

    // Modern Photo Picker - Simple and Crash-Free
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        // Directly assign the URI. No cropping logic, no Intents, no Crashes.
        selectedImageUri = uri
    }

    val isLoading by vendorViewModel.isLoading.collectAsState()

    if (isLoading) {

        CircularProgressIndicator(modifier = Modifier.padding(16.dp))

    } else {

    Column(modifier = Modifier.fillMaxSize().background(Color.White).padding(16.dp).verticalScroll(rememberScrollState())) {

        TabRow(

            selectedTabIndex = selectedTab,
            containerColor = Color.LightGray.copy(alpha = 0.2f), // Optional: background for the whole strip
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = secondaryGreen // Green indicator line
                )
            }) {

            Tab(selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Category",
                    color = if (selectedTab == 0) Color.White else Color.Black) },
                modifier = Modifier.padding(8.dp).clip(RoundedCornerShape(8.dp))
                    .background(if (selectedTab == 0) secondaryGreen else Color.Transparent)
            )

            Tab(selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Sub-Category",
                    color = if (selectedTab == 1) Color.White else Color.Black) },
                modifier = Modifier.padding(8.dp).clip(RoundedCornerShape(8.dp))
                    .background(if (selectedTab == 1) secondaryGreen else Color.Transparent) // Changed 0 to 1
            )
        }

        Spacer(Modifier.height(20.dp))

        // Trigger the picker
        ImageUploadField(
            currentImageUri = selectedImageUri,
            onUploadClick = {
                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        )

        if (selectedTab == 0) {

            CategoryForm(selectedImageUri) { n, s, d, o, uri -> onSaveCategory(n, s, d, o, uri) }
        } else {
            // 4. Match the new parameters
            SubCategoryForm(categories, selectedImageUri) { p, n, s, uri ->

                onSaveSubCategory(p, n, s, uri)
            }
        }
    }


    }
    if (showSuccessDialog) {

        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("Success") },
            text = { Text("Sub-category created successfully!") },
            confirmButton = {
                TextButton(onClick = { showSuccessDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}


@Composable
fun CategoryForm(
    selectedImageUri: Uri?, // Add this
    onSave: (String, String, String, String, Uri?) -> Unit // Update signature
) {

    var name by remember { mutableStateOf("") }
    var slug by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var order by remember { mutableStateOf("") }

    var showErrors by remember { mutableStateOf(false) }

    CategoryTextField("Name", name,isError = showErrors && name.isBlank()) { name = it }
    CategoryTextField("Slug", slug,isError = showErrors && slug.isBlank()) { slug = it }
    CategoryTextField("Description", desc) { desc = it }
    CategoryTextField("Display Order", order,isError = showErrors && order.isBlank()) { order = it }

    Button(
        onClick = {
            Log.d("UploadDebug", "Button Clicked: Name=$name, URI=$selectedImageUri")
            onSave(name, slug, desc, order, selectedImageUri) }, // Pass the URI here
        modifier = Modifier.fillMaxWidth().height(50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen, contentColor = Color.White)
    ) {
        Text("Save Category")
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubCategoryForm(
    categories: List<CategoryList>,
    selectedImageUri: Uri?, // 1. Add this
    onSave: (Int, String, String,  Uri?) -> Unit // 2. Update to include Uri?
) {

    var parentId by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var slug by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    fun resetForm() {
        name = ""
        slug = ""
        parentId = 0
    }
    // Dropdown
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            value = categories.find { it.categoryId == parentId.toString() }?.categoryName ?: "Select Category",
            onValueChange = {}, readOnly = true,
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            categories.forEach { cat ->
                DropdownMenuItem(text = { Text(cat.categoryName) }, onClick = {
                    parentId = cat.categoryId.toInt()
                    expanded = false
                })
            }
        }
    }

    CategoryTextField("Sub-Category Name", name) { name = it }
    CategoryTextField("Slug", slug) { slug = it }
  //  CategoryTextField("Display Order", order) { order = it }

    Button(onClick = {onSave(parentId, name, slug,  selectedImageUri) },  modifier = Modifier.fillMaxWidth().height(50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen, contentColor = Color.White)) {

        //resetForm()
        Text("Save Sub-Category")
    }
}

@Composable
fun CategoryTextField(
    label: String,
    value: String,
    isError: Boolean = false,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = isError,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = secondaryGreen,      // Green when focused
            unfocusedBorderColor = if (isError) Color.Red else Color.Gray,
            focusedTextColor = Color.Black,           // Typed text is black
            unfocusedTextColor = Color.Black,
            focusedLabelColor = secondaryGreen,
            unfocusedLabelColor = Color.Black
        )
    )
    if (isError) {
        Text("This field cannot be empty", color = Color.Red, style = MaterialTheme.typography.bodySmall)
    }
}