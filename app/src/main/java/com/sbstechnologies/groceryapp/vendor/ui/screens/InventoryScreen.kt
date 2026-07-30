package com.sbstechnologies.groceryapp.vendor.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.model.vendormodel.InventoryResponse
import com.sbstechnologies.groceryapp.data.model.vendormodel.InventorySummary
import com.sbstechnologies.groceryapp.data.model.vendormodel.ProductItem
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.VendorViewModel


@Composable
fun InventoryScreen(viewModel: VendorViewModel) {

    val inventoryState by viewModel.inventoryState.collectAsState()

    val storeId = viewModel.store.value?.storeId?:0

    LaunchedEffect(storeId) {
        if (storeId != 0) viewModel.loadInventory(storeId)
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        inventoryState?.let { data ->
            InventoryContent(data)
        } ?: CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
    }
}
@Composable
fun InventoryContent(data: InventoryResponse) {

    LazyColumn(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {

            InventorySummaryItem(
                "Total Products",
                data.summary.totalProducts.toString(),
                Color(0xFFE3F2FD),
                Icons.Default.Inventory, // Icon for Total
                Color(0xFF1565C0)
            )
            InventorySummaryItem(
                "In Stock",
                data.summary.inStock.toString(),
                Color(0xFFE8F5E9),
                Icons.Default.CheckCircle, // Icon for In Stock
                secondaryGreen
            )
            InventorySummaryItem(
                "Low Stock",
                data.summary.lowStock.toString(),
                Color(0xFFFFF3E0),
                Icons.Default.Warning, // Icon for Low Stock
                Color(0xFFEF6C00)
            )
            InventorySummaryItem(
                "Out of Stock",
                data.summary.outOfStock.toString(),
                Color(0xFFFFEBEE),
                Icons.Default.Close, // Icon for Out of Stock
                Color(0xFFD32F2F)
            )
        }
        item {

            Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("All Products", fontWeight = FontWeight.Medium,
                    color=Color.Black,fontSize = 16.sp)
            }
        }
        items(data.allProducts.size) { index ->

            LowStockProductItem(data.allProducts[index])
        }
    }
}
@Composable
fun InventorySummaryItem(title: String, count: String, bgColor: Color,
                         icon: ImageVector, iconColor: Color) {

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).background(Color(0xFFF9F9F9), RoundedCornerShape(12.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = bgColor,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(title, modifier = Modifier.padding(start = 12.dp).weight(1f),
            fontWeight = FontWeight.Medium,
            color=Color.Black)

        Text(count, fontWeight = FontWeight.Bold, fontSize = 18.sp,
            color=Color.Black)
    }
}

@Composable
fun LowStockProductItem(product: ProductItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Image box (you can replace this with an AsyncImage from Coil)
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(Color(0xFFF0F0F0), RoundedCornerShape(8.dp))
        ){
            AsyncImage(
                model = "${NetworkConstants.BASE_URL}images/stock/${product.imageUrl}", // Update the base URL to your server path
                contentDescription = product.productName,
                modifier = Modifier
                    .size(50.dp)
                    .background(Color(0xFFF0F0F0), RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop // Ensures the image fills the 50dp box nicely
            )
        }

        Column(modifier = Modifier.padding(start = 12.dp)) {
            // Use dynamic product name
            Text(product.productName, fontWeight = FontWeight.Medium,color=Color.Black)

            // Use dynamic stock quantity
            Text("Stock: ${product.stockQty} pcs", color = Color.DarkGray, fontSize = 14.sp)
        }
    }
    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
}



@Preview(showBackground = true)
@Composable
fun InventoryScreenPreview() {

    val dummyData = InventoryResponse(
        status = true,
        summary = InventorySummary(25, 23, 2, 0),
        allProducts = listOf(
            ProductItem("Apple", 3, "url", 5),
            ProductItem("Samsung New", 10, "url", 2)
        )
    )

    // Render only the content
    Surface {
        InventoryContent(dummyData)
    }
}