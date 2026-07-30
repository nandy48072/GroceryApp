package com.sbstechnologies.groceryapp.vendor.ui.screens



import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sbstechnologies.groceryapp.data.model.vendormodel.CategoryList
import com.sbstechnologies.groceryapp.data.model.vendormodel.SubCategoryList
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.vendor.ui.components.ImageUploadField
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.VendorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    onBackClick: () -> Unit = {},
    vendorNavController: NavController,
    vendorViewModel: VendorViewModel,
    authViewModel: AuthViewModel
) {
    var productName by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var tax by remember { mutableStateOf("") }
    var sellingPrice by remember { mutableStateOf("") }
    var mrp by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isAvailable by remember { mutableStateOf(true) }
    val unitOptions = listOf("kg", "g", "pc", "c", "l", "ml")
    var selectedUnit by remember { mutableStateOf(unitOptions[0]) }
    var unitExpanded by remember { mutableStateOf(false) }
    var brand by remember { mutableStateOf("") }

    val session=authViewModel.userSessionState.collectAsStateWithLifecycle()

    val userId = session.value?.userId ?:0
    LaunchedEffect(Unit) {

        vendorViewModel.loadCategories(userId)
    }
    val categories by vendorViewModel.categoriesList.collectAsStateWithLifecycle()
    val storeId = vendorViewModel.store.value?.storeId?:0

    // UI State
    var selectedCategory by remember { mutableStateOf<CategoryList?>(null) }
    var selectedSubCategory by remember { mutableStateOf<SubCategoryList?>(null) }

    // Dropdown visibility states
    var categoryExpanded by remember { mutableStateOf(false) }
    var subCategoryExpanded by remember { mutableStateOf(false) }

    var sku by remember { mutableStateOf("") }

    var variantName by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current // N
    var showNoCameraDialog by remember { mutableStateOf(false) }

    var showErrors by remember { mutableStateOf(false) }

    fun isFieldEmpty(value: String) = value.isBlank()

    // Check if device has a camera
    val hasCamera = remember {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }

    if (showNoCameraDialog) {
        AlertDialog(
            onDismissRequest = { showNoCameraDialog = false },
            title = { Text("Camera Unavailable") },
            text = { Text("This device does not have a camera. You can still select images from your gallery.") },
            confirmButton = {
                TextButton(onClick = { showNoCameraDialog = false }) { Text("OK") }
            }
        )
    }


    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedImageUri = uri
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

//        Row(verticalAlignment = Alignment.CenterVertically) {
//
//            IconButton(onClick = onBackClick)
//            {
//                Icon(Icons.AutoMirrored.Filled.ArrowBack,
//                    "Back", tint = Color.Black)
//            }
//
//            Text("Add Product", style = MaterialTheme.typography.titleLarge,
//                fontWeight = FontWeight.Bold,
//                color=Color.Black)
//        }

        Spacer(Modifier.height(4.dp))

        ImageUploadField(
            currentImageUri = selectedImageUri,
            onUploadClick = {
                if (!hasCamera) {
                    showNoCameraDialog = true
                }
                // Always allow picking from gallery
                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        )

        Spacer(Modifier.height(20.dp))

        // 2. Input Fields
            ProductTextField(label = "Product Name",
                value = productName,
                onValueChange = { productName = it },
                placeholder = "e.g. Fresh Tomato",
                isError = showErrors && isFieldEmpty(productName))
        ExposedDropdownMenuBox(
            expanded = categoryExpanded,
            onExpandedChange = { categoryExpanded = !categoryExpanded }
        ) {
            OutlinedTextField(
                value = selectedCategory?.categoryName ?: "",
                readOnly = true,
                onValueChange = {},
                label = { Text("Category") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true),
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color.DarkGray, // Customize border color
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = secondaryGreen,
                    unfocusedLabelColor = Color.Black,
                    focusedTextColor = Color.Black
                )
            )
            ExposedDropdownMenu(expanded = categoryExpanded,
                onDismissRequest = { categoryExpanded = false },
                containerColor = Color.White) {
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = category.categoryName,
                                color = Color.Black, // Set text to Blue
                                fontWeight = FontWeight.Medium
                            )
                        },
                        onClick = {
                            selectedCategory = category
                            selectedSubCategory = null
                            categoryExpanded = false
                        }
                    )
                }

                DropdownMenuItem(
                    text = {
                        Text(
                            text = "+ Create New Category",
                            color = secondaryGreen,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    onClick = {
                        categoryExpanded = false
                        vendorNavController.navigate("add_category")
                    }
                )
            }
        }

// 3. Sub-Category Dropdown
        ExposedDropdownMenuBox(
            expanded = subCategoryExpanded,
            onExpandedChange = { if (selectedCategory != null) subCategoryExpanded = !subCategoryExpanded }
        ) {
            OutlinedTextField(
                value = selectedSubCategory?.subCategoryName ?: "",
                readOnly = true,
                onValueChange = {},
                label = { Text("Sub-Category") },
                enabled = selectedCategory != null,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subCategoryExpanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true),
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color.DarkGray, // Customize border color
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = secondaryGreen,
                    unfocusedLabelColor = Color.Black,
                    focusedTextColor = Color.Black
                )
            )
            ExposedDropdownMenu(expanded = subCategoryExpanded,
                onDismissRequest = { subCategoryExpanded = false },
                containerColor = Color.White) {
                selectedCategory?.subCategories?.forEach { sub ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = sub.subCategoryName,
                                color = Color.Black, // Set text to Blue
                                fontWeight = FontWeight.Medium
                            )
                        },
                        onClick = {
                            selectedSubCategory = sub
                            subCategoryExpanded = false
                        }
                    )
                }
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "+ Create Sub Category",
                            color = secondaryGreen,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    onClick = {
                        categoryExpanded = false
                        vendorNavController.navigate("add_category")
                    }
                )
            }
        }


        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            
            ProductTextField(label = "Selling Price (Rs.)", value = sellingPrice, onValueChange = { sellingPrice = it }, modifier = Modifier.weight(1f),
                isError = showErrors && isFieldEmpty(sellingPrice))
            
            ProductTextField(label = "MRP (Rs.)", value = mrp, 
                onValueChange = { mrp = it },
                modifier = Modifier.weight(1f),
                isError = showErrors && isFieldEmpty(mrp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {

            ProductTextField(
                label = "Variant Name",
                value = variantName,
                onValueChange = { variantName = it },
                placeholder = "e.g. 500ml Bottle"
            )

            ProductTextField(
                label = "SKU",
                value = sku,
                onValueChange = { sku = it },
                placeholder = "e.g. TOM-001"
            )

        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {

            ProductTextField(label = "Weight",
                value = weight,
                onValueChange = { weight = it },
                modifier = Modifier.weight(1f),
                isError = showErrors && isFieldEmpty(weight)
            )
            Column(modifier = Modifier.weight(1f).padding(vertical = 6.dp)) {

                Text("Unit", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 6.dp))

                ExposedDropdownMenuBox(
                    expanded = unitExpanded,
                    onExpandedChange = { unitExpanded = !unitExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedUnit,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true),
                        shape = RoundedCornerShape(8.dp)
                    )
                    ExposedDropdownMenu(expanded = unitExpanded, onDismissRequest = { unitExpanded = false }) {
                        unitOptions.forEach { unit ->
                            DropdownMenuItem(
                                text = { Text(unit) },
                                onClick = { selectedUnit = unit; unitExpanded = false }
                            )
                        }
                    }
                }
            }

        }
        ProductTextField(label = "Brand", value = brand, onValueChange = { brand = it }, placeholder = "e.g. Nestle")
        ProductTextField(label = "Tax (%)", value = tax, onValueChange = { tax = it },
            isError = showErrors && isFieldEmpty(tax))
        ProductTextField(label = "Stock Quantity", value = stock, onValueChange = { stock = it },
            isError = showErrors && isFieldEmpty(stock))
        ProductTextField(label = "Description (Optional)", value = description, onValueChange = { description = it }, placeholder = "Enter product description", maxLines = 3)


        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Available", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Switch(
                checked = isAvailable,
                onCheckedChange = { isAvailable = it },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = secondaryGreen)
            )
        }

        Spacer(Modifier.height(24.dp))

        // 4. Save Button
        Button(
            onClick = {

                if (productName.isBlank() || sellingPrice.isBlank() || mrp.isBlank()) {
                    showErrors = true // Trigger errors
                    return@Button
                }
                Log.d("UploadDebug", "Sending Store ID: $storeId")
                vendorViewModel.saveProduct(
                    context = context, // Use the variable, not a function call
                    catId = selectedCategory?.categoryId?.toInt() ?: 0,
                    subCatId = selectedSubCategory?.subCategoryId?.toInt() ?: 0,
                    brand = brand,
                    name = productName,
                    desc = description,
                    storeId=storeId,
                    varName = variantName,
                    sku=sku,
                    weight = weight,
                    unit = selectedUnit,
                    price = sellingPrice.toDoubleOrNull() ?: 0.0,
                    mrp = mrp.toDoubleOrNull() ?: 0.0,
                    tax = tax.toDoubleOrNull() ?: 0.0,
                    stock = stock.toIntOrNull() ?: 0,
                    uri = selectedImageUri
                )
            },
            modifier = Modifier.fillMaxWidth().height(55.dp),
            colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen, contentColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Save Product", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        }
}

@Composable
fun ProductTextField(label: String, value: String,
                     onValueChange: (String) -> Unit,
                     modifier: Modifier = Modifier,
                     placeholder: String = "",
                     isError: Boolean = false,
                     trailingIcon: ImageVector? = null,
                     errorMessage: String = "Required",
                     maxLines: Int = 1)
{
    Column(modifier = modifier.padding(vertical = 6.dp)) {

        Text(label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 6.dp),
            color=secondaryGreen)

        OutlinedTextField(

            value = value, onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, fontSize = 14.sp, color = Color.Gray) },
            trailingIcon = if (trailingIcon != null) { { Icon(trailingIcon, null) } } else null,
            shape = RoundedCornerShape(8.dp),
            maxLines = maxLines,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = secondaryGreen, // Green when typing
                unfocusedBorderColor = if (isError) Color.Red else Color.Gray,
                focusedLabelColor = secondaryGreen,
                unfocusedLabelColor = Color.Black,
                focusedTextColor = Color.Black
            )
        )
        if (isError) {
            Text(errorMessage, color = Color.Red, style = MaterialTheme.typography.bodySmall)
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//fun AddProductPreview()
//{
//    AddProductScreen(
//        vendorNavController = rememberNavController(),
//        vendorViewModel = vendorViewModel
//    )
//}