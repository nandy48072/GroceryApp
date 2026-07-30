package com.sbstechnologies.groceryapp.vendor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen

data class Offer(val code: String, val discount: String, val minOrder: String, val expiry: String)

@Composable
fun OffersAndPromotionsScreen() {
    val activeOffers = listOf(
        Offer("SUMMER20", "20% OFF", "Min. order ₹299", "Valid till 31 May 2024"),
        Offer("FREESHIP", "Free Delivery", "Min. order ₹199", "Valid till 25 May 2024")
    )

    Scaffold(
        bottomBar = {
            Button(
                onClick = { /* Handle Create Offer */ },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen)
            ) {
                Text("+ Create New Offer", fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {

            // 1. Featured Banner
            Card(
                modifier = Modifier.fillMaxWidth().height(140.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(Modifier.background(secondaryGreen).fillMaxSize().padding(16.dp)) {
                    Column(verticalArrangement = Arrangement.Center) {
                        Text("FLAT 20% OFF", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
                        Text("On orders above ₹299", color = Color.White.copy(alpha = 0.8f))
                        Text("Valid till 31 May 2024", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("Active Offers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            // 2. Active Offers List
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(activeOffers) { offer ->
                    OfferItemCard(offer)
                }
            }
        }
    }
}

@Composable
fun OfferItemCard(offer: Offer) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(4.dp)) {
                    Text(offer.code, modifier = Modifier.padding(4.dp), color = Color(0xFF2D9358), fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(4.dp))
                Text(offer.minOrder, style = MaterialTheme.typography.bodySmall,color=secondaryGreen)
                Text(offer.expiry, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Spacer(modifier=Modifier.weight(1f))
            Text(offer.discount, fontWeight = FontWeight.Bold, color = secondaryGreen)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OffersScreenPreview()
{
    OffersAndPromotionsScreen()
}