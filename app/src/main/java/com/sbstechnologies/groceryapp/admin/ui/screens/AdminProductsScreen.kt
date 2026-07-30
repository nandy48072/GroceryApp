package com.sbstechnologies.groceryapp.admin.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.model.adminmodel.AdminStore
import com.sbstechnologies.groceryapp.data.model.adminmodel.Product
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AdminViewModel

@Composable
fun ProductsScreen(
    onBackClick: () -> Unit = {},
    vendorNavController: NavController,
    viewModel: AdminViewModel
) {
    val storeItems by viewModel.storeItems.collectAsStateWithLifecycle()
    val allStores by viewModel.allStores.collectAsStateWithLifecycle()
    val selectedStore by viewModel.selectedStore.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadAllStores()
    }

    LaunchedEffect(selectedStore) {
        selectedStore?.let { store ->
            viewModel.loadStoreProducts(store.storeId)
        }
    }

    ProductsContent(
        products = storeItems,
        stores = allStores,
        selectedStore = selectedStore,
        onStoreSelected = { store -> viewModel.onStoreSelected(store) },
        onBackClick = onBackClick,
        adminNavController = vendorNavController,
        searchResults,
        onSearch = { query -> viewModel.searchProducts(query) }
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsContent(
    products: List<Product>,
    stores: List<AdminStore>,
    selectedStore: AdminStore?,
    onStoreSelected: (AdminStore) -> Unit,
    onBackClick: () -> Unit,
    adminNavController: NavController,
    searchResults: List<Product>,
    onSearch: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("All", "ACTIVE", "INACTIVE")

    var searchQuery by remember { mutableStateOf("") }

    // Filter logic
    val displayItems by remember(products, searchResults, searchQuery, selectedTabIndex) {
        derivedStateOf {
            // If user is searching, use searchResults, otherwise use local filtered products
            val baseList = if (searchQuery.isNotEmpty()) searchResults else products

            when (selectedTabIndex) {
                1 -> baseList.filter { it.status == "ACTIVE" }
                2 -> baseList.filter { it.status != "ACTIVE" }
                else -> baseList
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.White).systemBarsPadding()) {
        // Dropdown Store Selector
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .background(secondaryGreen, RoundedCornerShape(12.dp)) // Green Background
        ) {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                TextField(
                    value = selectedStore?.storeName ?: "Select Store",
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    trailingIcon = {
                        Icon(
                            imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                            contentDescription = "Dropdown Arrow",
                            tint = Color.White // This colors the arrow white
                        )
                    },
                    // REMOVE OUTLINE: Use Transparent colors
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent, // Removes bottom line
                        unfocusedIndicatorColor = Color.Transparent, // Removes bottom line
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    textStyle = LocalTextStyle.current.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    stores.forEach { store ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = store.storeName,
                                    color = Color.Black,
                                    fontWeight = FontWeight.Normal
                                )
                            },
                            onClick = {
                                onStoreSelected(store)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
            // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it }, // Update state on change
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            placeholder = { Text("Search products...", fontSize = 14.sp) },
            leadingIcon = {
                // Only show the clear icon if there is text to clear
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = {
                        searchQuery = ""
                        // Optional: Trigger a search for an empty string to reset the list
                        onSearch("")
                    }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search", Modifier.size(20.dp))
                    }
                }
            },
            trailingIcon = {
                IconButton(onClick = { if (searchQuery.isNotEmpty()) onSearch(searchQuery) }) {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                }
            },
            keyboardActions = KeyboardActions(
                onSearch = { if (searchQuery.isNotEmpty()) onSearch(searchQuery) }
            ),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = secondaryGreen,
                unfocusedBorderColor = Color.LightGray
            ),
            singleLine = true
        )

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
        LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp)) {
            items(displayItems.size) { index ->
                ProductItem(product = displayItems[index])
                //Spacer(modifier = Modifier.padding(10.dp))
            }
        }
//
//
        }
    }

@Composable
fun ProductItem(product: Product) {
    val isLowStock = product.stockQty < 5

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = "${NetworkConstants.BASE_URL}images/stock/${product.imageUrl}",
            contentDescription = product.productName,
            modifier = Modifier
                .size(56.dp)
                .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
            Text(
                product.productName,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = Color.Black
            )
            Text(
                "Rs.${product.sellingPrice}",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = Color.Black
            )
        }

        Text(
            text = if (isLowStock) "Low Stock" else product.status,
            color = if (isLowStock) Color.Red else secondaryGreen,
            fontSize = 12.sp
        )

//        Switch(
//            checked = product.status == "ACTIVE",
//            onCheckedChange = { /* Add logic to call repository update */ },
//            colors = SwitchDefaults.colors(checkedThumbColor = secondaryGreen, checkedTrackColor = secondaryGreen.copy(alpha = 0.3f))
//        )
//    }
    }
}

@Preview(showBackground = true)
@Composable
fun ProductsScreenPreview() {
    // 1. Create Mock Data
    val mockProducts = listOf(
        Product(1,"Tomato", "tomato.png", "1kg",1, "40.00", 10, "QC1001", "ACTIVE"),
        Product(2,"Onion", "onion.png", "1kg", 1,"30.00", 2, "QC1002", "INACTIVE" +
                "")
    )

    val mockStores = listOf(
        AdminStore(storeId = 2, storeName = "Chennai Central"),
        AdminStore(storeId = 3, storeName = "Anna Nagar")
    )

    // 2. Pass to the UI Component
    // This allows you to see the dropdown, tabs, and list in the preview
    ProductsContent(
        products = mockProducts,
        stores = mockStores,
        selectedStore = mockStores.first(),
        onStoreSelected = {},
        onBackClick = {},
        adminNavController = rememberNavController(),
        searchResults = emptyList(),
        onSearch = {}
    )
}