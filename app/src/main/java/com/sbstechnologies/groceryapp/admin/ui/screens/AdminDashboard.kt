package com.sbstechnologies.groceryapp.admin.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.sbstechnologies.groceryapp.viewmodel.AdminViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.model.adminmodel.AdminStore
import com.sbstechnologies.groceryapp.data.model.vendormodel.ChartItem
import com.sbstechnologies.groceryapp.data.model.vendormodel.DashboardCards
import com.sbstechnologies.groceryapp.data.model.vendormodel.DashboardData
import com.sbstechnologies.groceryapp.data.model.vendormodel.StatItem
import com.sbstechnologies.groceryapp.data.model.vendormodel.SubCategory
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.vendor.ui.components.SalesOverviewSection
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    adminViewModel: AdminViewModel,
    adminNavController: NavController,
    authViewModel: AuthViewModel,
    rootNavController: NavController
) {
    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()
    val userId = session?.userId ?: 0
    val token = session?.token ?: ""

    val allStores by adminViewModel.allStores.collectAsStateWithLifecycle()
    val selectedStore by adminViewModel.selectedStore.collectAsStateWithLifecycle()
    val dashboardData by adminViewModel.uiState.collectAsStateWithLifecycle()
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { adminViewModel.loadAllStores() }

    // Drawer removed: Content now directly in the Box
    Box(Modifier.fillMaxSize().background(Color.White).statusBarsPadding()) {
        dashboardData?.let { data ->
            AdminDashboardContent(
                data = data,
                allStores = allStores,
                selectedStore = selectedStore,
                onStoreSelected = { adminViewModel.onStoreSelected(it) },
                expanded = expanded,
                onExpandedChange = { expanded = it },
                currentRange = adminViewModel.currentRange,
                onRangeSelected = {
                    adminViewModel.currentRange = it
                    adminViewModel.loadDashboard(selectedStore?.storeId ?: 0, it)
                },
                onLogoutClick = {
                    authViewModel.logout(userId, token)
                    rootNavController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardContent(
    data: DashboardData,
    allStores: List<AdminStore>,
    selectedStore: AdminStore?,
    onStoreSelected: (AdminStore) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    currentRange: String,
    onRangeSelected: (String) -> Unit,
    onLogoutClick: () -> Unit // Changed from onMenuClick
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        item {
            // Updated Header Row
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Dropdown now takes full width minus the logout button
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = onExpandedChange,
                    modifier = Modifier.weight(1f) // Fill space
                ) {
                    Surface(
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)),
                        color = Color.White,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = selectedStore?.storeName ?: "All Stores",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        }
                    }

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { onExpandedChange(false) },
                        modifier = Modifier.background(Color.White)
                    ) {
                        DropdownMenuItem(
                            text = { Text("All Stores", fontWeight = FontWeight.Bold) },
                            onClick = {
                                onStoreSelected(AdminStore(storeId = 0, storeName = "All Stores"))
                                onExpandedChange(false)
                            }
                        )
                        allStores.forEach { store ->
                            DropdownMenuItem(
                                text = { Text(store.storeName, color = Color.Black) },
                                onClick = {
                                    onStoreSelected(store)
                                    onExpandedChange(false)
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Logout Button in top right
                IconButton(onClick = onLogoutClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Logout",
                        tint = Color.Red // Red for logout action
                    )
                }
            }
        }

        item {
            val salesLabel = if (currentRange == "today") "Today's Sales" else "Sales"
            val ordersLabel = if (currentRange == "today") "Today's Orders" else "Orders"

            Column {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        DashboardStatCard(Modifier.weight(1f), salesLabel, "Rs.${data.cards.sales.value}", data.cards.sales.growth.toString())
                        DashboardStatCard(Modifier.weight(1f), ordersLabel, "${data.cards.orders.value.toInt()}", data.cards.orders.growth.toString())
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        DashboardStatCard(Modifier.weight(1f), "Active Deliveries", "${data.cards.activeDeliveries.value.toInt()}", data.cards.activeDeliveries.growth.toString())
                        DashboardStatCard(Modifier.weight(1f), "New Customers", "${data.cards.newCustomers.value.toInt()}", data.cards.newCustomers.growth.toString())
                    }
                }
            }
        }

        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp)) {
                SalesOverviewSection(
                    currentRange = currentRange,
                    chartData = data.chartData,
                    onRangeSelected = onRangeSelected
                )
            }
        }
    }
}
@Composable
fun DashboardStatCard(modifier: Modifier, title: String, value: String, percent: String) {
    // Convert string to double to determine direction and color
    val growthValue = percent.toDoubleOrNull() ?: 0.0
    val isPositive = growthValue >= 0
    val arrow = if (isPositive) "▲" else "▼"
    val color = if (isPositive) secondaryGreen else Color.Red

    Card(
        modifier = modifier.height(130.dp),
        colors = CardDefaults.cardColors(Color.White), shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(20.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(
                text = "$arrow ${Math.abs(growthValue)}%",
                color = color,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
@Composable
fun CategoryItem(category: SubCategory) {

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        Box(
            Modifier
                .size(60.dp)
                .background(Color.White, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = "${NetworkConstants.BASE_URL}images/categories/${category.imageUrl}",
                contentDescription = category.subCategoryName,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
        }


        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = category.subCategoryName,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            color=Color.Black
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AdminDashboardPreview() {
    MaterialTheme {
        val mockData = DashboardData(
            cards = DashboardCards(
                sales = StatItem(197.5, -87.1),
                orders = StatItem(1.0, -85.7),
                activeDeliveries = StatItem(2.0, 0.0),
                newCustomers = StatItem(0.0, 0.0)
            ),
            chartData = listOf(ChartItem("2026-06-30", 197.50))
        )

        AdminDashboardContent(
            data = mockData,
            allStores = emptyList(),
            selectedStore = null,
            onStoreSelected = {},
            expanded = false,
            onExpandedChange = {},
            currentRange = "today",
            onRangeSelected = {},
            {}
        )
    }
}