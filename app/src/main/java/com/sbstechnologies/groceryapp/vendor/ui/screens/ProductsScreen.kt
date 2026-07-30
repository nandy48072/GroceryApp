package com.sbstechnologies.groceryapp.vendor.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.model.adminmodel.Product
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.vendor.ui.components.QuantityUpdateDialog
import com.sbstechnologies.groceryapp.viewmodel.VendorViewModel

@Composable
fun ProductsScreen(
    onBackClick: () -> Unit = {},
    vendorNavController: NavController,
    viewModel: VendorViewModel
) {
    val storeItems by viewModel.storeItems.collectAsStateWithLifecycle()

    val store = viewModel.store

    LaunchedEffect(Unit) {
        store?.let {
            viewModel.loadStoreProducts(it.value?.storeId?:0)
        }
    }

    ProductsContent(
        products = storeItems,
        onBackClick = onBackClick,
        vendorNavController = vendorNavController,
        viewModel,
        store.value?.storeId?:0
    )
}

@Composable
fun ProductsContent(
    products: List<Product>,
    onBackClick: () -> Unit,
    vendorNavController: NavController,
    viewModel: VendorViewModel,
    storeId: Int
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    var isSearchVisible by remember { mutableStateOf(false) }

    val tabs = listOf("All", "ACTIVE", "INACTIVE")

    val filteredItems by remember(products, selectedTabIndex) {
        derivedStateOf {
            when (selectedTabIndex) {
                1 -> products.filter { it.status == "ACTIVE" }
                2 -> products.filter { it.status != "ACTIVE" }
                else -> products
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.White).padding(top=20.dp)) {

        Box(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(onClick = onBackClick, modifier = Modifier.align(Alignment.CenterStart),
                ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black // This forces the icon color to black
                )
            }

            Text("Products", style = MaterialTheme.typography.headlineSmall,
                color=Color.Black,fontWeight = FontWeight.Bold)

            // Search Icon on the Right
            IconButton(
                onClick = { isSearchVisible = !isSearchVisible },
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Icon(Icons.Default.Search,tint=Color.DarkGray,
                    contentDescription = "Toggle Search")
            }
        }

        // Search Bar
        if (isSearchVisible) {

            OutlinedTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("Search products...", fontSize = 14.sp) },
                trailingIcon = { Icon(Icons.Default.Tune, null, Modifier.size(20.dp)) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = secondaryGreen,
                    unfocusedBorderColor = Color.LightGray
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Pill Tabs
        ScrollableTabRow(selectedTabIndex = selectedTabIndex, containerColor = Color.Transparent, edgePadding = 16.dp, indicator = {}) {

            tabs.forEachIndexed { index, title ->

                val isSelected = selectedTabIndex == index

                Tab(
                    selected = isSelected,
                    onClick = { selectedTabIndex = index },
                    modifier = Modifier.padding(4.dp).background(if (isSelected) secondaryGreen else Color(0xFFF5F5F5), RoundedCornerShape(20.dp)).padding(horizontal = 8.dp),
                    text = { Text(title, fontSize = 13.sp, color = if (isSelected) Color.White else Color.Black, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        // Product List
        LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(filteredItems.size) { index ->
                ProductItem(product = filteredItems[index],viewModel,storeId)
            }
        }

        Button(
            onClick = {
                vendorNavController.navigate("add_products")
                      },
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("+ Add Product", fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun ProductItem(
    product: Product, viewModel: VendorViewModel, storeId: Int
) {

    val isLowStock = product.stockQty < 5

    val context = LocalContext.current

    var showDialog by remember { mutableStateOf(false) }

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {

        AsyncImage(
            model = "${NetworkConstants.BASE_URL}images/stock/${product.imageUrl}",
            contentDescription = product.productName,
            modifier = Modifier.size(56.dp).background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {

            Text(product.productName, fontWeight = FontWeight.SemiBold,
                color=Color.Black,fontSize = 15.sp)

            Text("₹${product.sellingPrice}", fontWeight = FontWeight.SemiBold,
                color=Color.Black,fontSize = 14.sp)

            Text(
                text = if (isLowStock) "Low Stock" else product.status,
                color = if (isLowStock) Color.Red else secondaryGreen,
                fontSize = 12.sp
            )
        }
        TextButton(
            onClick = { showDialog = true },
            modifier = Modifier
                .background(Color(0xFFF0F0F0), RoundedCornerShape(8.dp))
                .padding(horizontal = 4.dp)
        ) {
            Text(
                text = product.stockQty.toString(),
                color = if (isLowStock) Color.Red else Color.Black,
                fontWeight = FontWeight.Bold
            )
        }


        Spacer(Modifier.padding(10.dp))

        Switch(
            checked = product.status == "ACTIVE",
            onCheckedChange = { /* Add logic to call repository update */ },
            colors = SwitchDefaults.colors(checkedThumbColor = secondaryGreen, checkedTrackColor = secondaryGreen.copy(alpha = 0.3f))
        )
    }

    if (showDialog) {
        QuantityUpdateDialog(
            currentQty = product.stockQty, // Ensure this matches your model's type
            onDismiss = { showDialog = false },
            onConfirm = { changeAmount ->
                // CALLING THE VIEWMODEL HERE
                viewModel.updateStock(
                    variantId = product.variantId?:0,
                    currentQty = product.stockQty,
                    amountToAddOrRemove = changeAmount,
                    storeId = storeId
                ) { resultMessage ->
                    // Show result
                    Toast.makeText(context, resultMessage, Toast.LENGTH_SHORT).show()
                    showDialog = false
                }
            }
        )
    }
}

//@Preview(showBackground = true)
//@Composable
//fun ProductsScreenPreview() {
//    val mockProduct = Product(
//        productId = 1,
//        variantId = 101,
//        productName = "Tomato",
//        variantName = "Default",
//        imageUrl = "tomato.png",
//        stockQty = 10,
//        sellingPrice = "40.00",
//        sku = "QC1001",
//        status = "ACTIVE"
//    )
//
//    ProductsScreen({}, NavCo)
//    ProductsContent(
//        products = listOf(mockProduct),
//        onBackClick = {},
//        vendorNavController = rememberNavController(),
//        // Pass a dummy function for the preview
//        onUpdateStock = { vId, sId, qty, delta, callback ->
//
//        },
//        storeId = 1,
//
//    )
//}