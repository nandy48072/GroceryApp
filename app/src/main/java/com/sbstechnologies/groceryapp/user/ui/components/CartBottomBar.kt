package com.sbstechnologies.groceryapp.user.ui.components

import android.annotation.SuppressLint
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.network.NetworkConstants
import com.sbstechnologies.groceryapp.repository.AuthRepository
import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModelFactory
import kotlin.math.roundToInt


@SuppressLint("DefaultLocale")
@Composable
fun CartBottomBar(
    modifier: Modifier = Modifier,
    itemCount: Int,
    totalPrice: Double,
    imageUrls: List<String>,
    onClick: () -> Unit,
    authViewModel: AuthViewModel
) {


    val cartResponse by authViewModel.cartResponseState.collectAsStateWithLifecycle()

    val count = cartResponse?.globalTotalItems
    val amount = totalPrice
    
    val baseUrl = "${NetworkConstants.BASE_URL}images/stock/"

    var offsetY by remember { mutableFloatStateOf(0f) }

    val draggableState = rememberDraggableState(onDelta = { delta ->

        offsetY += delta
    })
    Surface(
        modifier = modifier
            .wrapContentWidth()
            .offset { IntOffset(0, offsetY.roundToInt()) } // Apply the offset
            .draggable(
                orientation = Orientation.Vertical,
                state = draggableState
            )
            .wrapContentWidth()
            .padding(horizontal = 30.dp)
            .height(50.dp)
            .clip(RoundedCornerShape(30.dp))
            .animateContentSize()
           ,
        color = Color(0xFFDAA520), // Your Green Theme
        shape = RoundedCornerShape(30.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val lastThree = imageUrls.takeLast(3)
            // Overlapping Image Stack
            Box(modifier = Modifier.padding(end = 12.dp)) {

                lastThree.forEachIndexed { index, photo ->

                    AsyncImage(
                        model = "$baseUrl$photo",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .offset(x = (index * 20).dp)
                            .size(35.dp)
                            .border(2.dp, Color.White, CircleShape)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
            Spacer(modifier=Modifier.width(60.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("$count items", color = Color.Black, fontWeight = FontWeight.Bold)
                Text("Rs.${String.format("%.2f", amount)}", color = Color.Black, fontSize = 12.sp)
            }

            Text("View Cart ", color = Color.White, fontWeight = FontWeight.ExtraBold,modifier=Modifier.clickable{ onClick()})
        }
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 100)
@Composable
fun PreviewCartBottomBar() {
    // Dummy data for preview
    val dummyImages = listOf("image1.jpg", "image2.jpg", "image3.jpg")
    val context=LocalContext.current
    val userPrefs = UserPreferencesDataStore(context)
    val repository = AuthRepository(userPrefs = userPrefs)
    val viewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(repository))
    Surface(modifier = Modifier.fillMaxSize(), color = Color.White) {
        Box(contentAlignment = Alignment.BottomCenter) {
            _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.components.CartBottomBar(
                itemCount = 3,
                totalPrice = 450.50,
                imageUrls = dummyImages,
                onClick = { /* Do nothing */ },
                authViewModel = viewModel

            )
        }
    }
}
