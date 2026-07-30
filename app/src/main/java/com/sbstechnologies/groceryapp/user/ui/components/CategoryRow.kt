package com.sbstechnologies.groceryapp.user.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage // <--- This import is mandatory
import com.sbstechnologies.groceryapp.data.model.usermodel.Category
import com.sbstechnologies.groceryapp.data.network.NetworkConstants

@Composable
fun CategoryRow(
    categories: List<Category>,
    selectedId: Int,
    onCategorySelected: (Int) -> Unit,
    port: String
) {

    val baseUrl= NetworkConstants.BASE_URL
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(categories) { category ->

            val isSelected = (category.categoryId.toInt() == selectedId)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onCategorySelected(category.categoryId.toInt()) } // Now it's clickable!
                    .padding(4.dp)
            ) {
                AsyncImage(
                    model = "https://sbstechnologies.in/quickcommerce/uploads/categories/category_1783330530_9cdb11c6.jpg",
                    contentDescription = category.categoryName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        // Change border or color if selected
                        .border(
                            width = if (isSelected) 2.dp else 0.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shape = CircleShape
                        )
                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else _root_ide_package_.com.sbstechnologies.groceryapp.user.ui.theme.mildGreen)
                        .padding(10.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = category.categoryName,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Black
                )
            }
        }
    }
}