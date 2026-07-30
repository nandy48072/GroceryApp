package com.sbstechnologies.groceryapp.user.ui.components



import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import androidx.compose.ui.zIndex
import com.sbstechnologies.groceryapp.R
import com.sbstechnologies.groceryapp.user.ui.theme.primaryGreen
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen


@Composable
fun HeaderSection(
    username: String,
    userLocation: String,
    onMenuClick: () -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    val headerShape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)



    Box(modifier = modifier
        .fillMaxWidth()
        .padding(bottom = 20.dp)
        .background(Color.White)
        .clip(headerShape) ){ // Add bottom padding for the overlap space

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, top = 16.dp,  bottom = 40.dp) // Extra bottom padding for overlap
        ) {

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {


                var visible by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { visible = true }

                val alpha by animateFloatAsState(
                    targetValue = if (visible) 1f else 0f,
                    animationSpec = tween(durationMillis = 800)
                )

                val offsetY by animateDpAsState(
                    targetValue = if (visible) 0.dp else 10.dp,
                    animationSpec = tween(durationMillis = 800))

                Column(modifier = Modifier.padding(start = 8.dp).weight(1f)) {

                    Text(
                        text = "Hi, $username",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                }

             }

            Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp,start=10.dp)) {

                Column(modifier = Modifier.weight(1f)) {
                    Spacer(modifier=Modifier.height(10.dp))
                    Text("Fresh Groceries", color = _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen, fontWeight = FontWeight.Bold)
                    Text("Delivered to You 🌿", fontSize = 20.sp, fontWeight = FontWeight.SemiBold,color = _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.theme.primaryGreen)
                    Spacer(modifier=Modifier.height(8.dp))
                    Text("Get everything you need", color = Color.DarkGray, fontSize = 12.sp)
                    Text("fresh and fast", color = Color.DarkGray, fontSize = 12.sp)

                }

                Image(

                    painter = painterResource(id = R.drawable.women_shopping),
                    contentDescription = null,
                    modifier = Modifier.width(150.dp).height(150.dp)
                        .size(150.dp)
                        .graphicsLayer {
                            // This fades the edges of the image to blend into the green
                            alpha = 0.9f
                        }// Adjusted height to sit better
                )
            }
        }

        // 2. Overlapping Search Bar
        _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.components.SearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            onSearch = onSearch,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 16.dp)
                .zIndex(1f) // Ensure it's on top
        )
    }
}


@Preview(showBackground = true)
@Composable
fun HeaderPreview()
{
    _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.components.HeaderSection(
        "Nandhini",
        "Erode",
        {},
        "",
        { },
        { },
        Modifier
    )
}

