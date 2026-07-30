package com.sbstechnologies.groceryapp.vendor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.model.vendormodel.ChartItem
import com.sbstechnologies.groceryapp.data.model.vendormodel.DashboardCards
import com.sbstechnologies.groceryapp.data.model.vendormodel.DashboardData
import com.sbstechnologies.groceryapp.data.model.vendormodel.StatItem
import com.sbstechnologies.groceryapp.data.model.vendormodel.SubCategory
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.vendor.ui.components.SalesOverviewSection
import com.sbstechnologies.groceryapp.viewmodel.*
import kotlinx.coroutines.launch



enum class Screen(val route: String) {

//    Profile("profile"),
    Inventory("inventory"),
    DeliveryPartners("delivery_partners"),
    Earnings("earnings"),
    Customers("customers"),
//    Offers("offers"),
//    Reports("reports"),
//    Notifications("notifications"),
//    Settings("settings"),
    Logout("logout")

}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorDashboardScreen(
    vendorViewModel: VendorViewModel,
    authViewModel: AuthViewModel,
    vendorNavController: NavController,
    rootNavController: NavController
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val session by authViewModel.userSessionState.collectAsStateWithLifecycle()
    // Ensure the ViewModel has a state for the selected range
    val timeRange = vendorViewModel.currentRange
    val dashboardData by vendorViewModel.uiState.collectAsStateWithLifecycle()
    val chartData= dashboardData?.chartData?:emptyList()

    val categories by vendorViewModel.categories.observeAsState(emptyList())

    val storeId = vendorViewModel.store.value?.storeId?:0

    val storeName = vendorViewModel.store.value?.storeName?:""

    LaunchedEffect(storeId, timeRange) {
        vendorViewModel.store?.let { store ->
            vendorViewModel.loadDashboard(storeId, timeRange)
            vendorViewModel.loadTopCategories()
            vendorViewModel.fetchOrders(storeId)
        }
    }

    val userId = session?.userId ?: 0
    val token = session?.token ?: ""
    val vendorName = session?.fullName ?: ""

    if (vendorViewModel.store == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Please register your store details in your profile.")
        }
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(modifier = Modifier.width(300.dp)) {
                    Text("Menu", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge)
                    HorizontalDivider()
                    Screen.entries.forEach { screen -> // Use .entries for Enum (replaces .values())
                        NavigationDrawerItem(
                            label = { Text(screen.name.replace("_", " ")) },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                if (screen == Screen.Logout) {
                                    authViewModel.logout(userId, token)
                                    rootNavController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                } else {
                                    vendorNavController.navigate(screen.route) { launchSingleTop = true }
                                }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                }
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .statusBarsPadding()
            ) {
                dashboardData?.let { data ->
                    VendorDashboardContent(
                        data = data,
                        storeName = storeName,
                        vendorName = vendorName,
                        currentRange = timeRange, // Pass the reactive state
                        onRangeSelected = { newRange ->
                            vendorViewModel.onRangeSelected(newRange) // Update the ViewModel state
                        },
                        onMenuClick = { scope.launch { drawerState.open() } },
                        chartData,
                        categories
                    )
                }?: run {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}
@Composable
fun VendorDashboardContent(
    data: DashboardData,
    storeName: String,
    vendorName: String,
    currentRange: String,            // NEW
    onRangeSelected: (String) -> Unit, // NEW
    onMenuClick: () -> Unit,
    chartData: List<ChartItem>,
    categories: List<SubCategory>,

    ) {

    var isExpanded by remember { mutableStateOf(false) }

    val salesLabel = when (currentRange) {
        "today" -> "Today's Sales"
        "week" -> "Week's Sales"
        else -> "Month's Sales"
    }

    val ordersLabel = when (currentRange) {
        "today" -> "Today's Orders"
        "week" -> "Week's Orders"
        else -> "This Month's Orders"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                    IconButton(onClick = onMenuClick) {

                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = secondaryGreen)
                    }

                    Column {

                        Text(storeName, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black)

                        Text("Hello, .$vendorName", style = MaterialTheme.typography.bodyLarge, color = Color.Black)
                    }
                }

            // 👋
        }

        item {
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DashboardStatCard(Modifier.weight(1f), salesLabel, "Rs.${data.cards.sales.value}", data.cards.sales.growth.toString())
                    DashboardStatCard(Modifier.weight(1f), ordersLabel, "${data.cards.orders.value.toInt()}", data.cards.orders.growth.toString())
                }

                Spacer(Modifier.height(8.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DashboardStatCard(Modifier.weight(1f), "Active Deliveries", "${data.cards.activeDeliveries.value.toInt()}", data.cards.activeDeliveries.growth.toString())
                    DashboardStatCard(Modifier.weight(1f), "New Customers", "${data.cards.newCustomers.value.toInt()}", data.cards.newCustomers.growth.toString())
                }
            }
        }


        item {

            SalesOverviewSection(
                currentRange = currentRange,
                chartData = chartData,
                onRangeSelected = onRangeSelected
            )
        }


        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Top Categories",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                TextButton(
                    onClick = {

                        isExpanded = !isExpanded
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFF2D9358) // Fresh Green
                    ),
                    contentPadding = PaddingValues(0.dp) // Removes default button padding for better alignment
                ) {

                    Text(
                        text = if (isExpanded) "Shrink" else "View All",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge.copy(
                            textDecoration = TextDecoration.Underline
                        )
                    )
                }

            }
            Spacer(Modifier.height(8.dp))

            if (isExpanded) {
                // 2. Show all items in a Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 500.dp)
                ) {
                    items(categories) { category ->
                        CategoryItem(category)
                    }
                }
            } else {
                // 3. Show only the first 4 items in a Row
                LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                    items(categories.take(4)) { category ->
                        CategoryItem(category)
                    }
                }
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
        modifier = modifier,
        colors = CardDefaults.cardColors(Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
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
fun VendorDashboardPreview() {
    MaterialTheme {
        val mockData = DashboardData(
            cards = DashboardCards(
                sales = StatItem(197.5, -87.1),
                orders = StatItem(1.0, -85.7),
                activeDeliveries = StatItem(2.0, 0.0),
                newCustomers = StatItem(0.0, 0.0)
            ),
            chartData = listOf(
                ChartItem("2026-06-30", 197.50)
            )
        )

        VendorDashboardContent(
            data = mockData,
            storeName = "FreshMart Store",
            vendorName = "Admin",
            currentRange = "today", // Pass initial state
            onRangeSelected = {},   // Pass empty lambda for preview
            onMenuClick = {},
            emptyList(),
            emptyList()
        )
    }
}