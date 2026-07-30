package com.sbstechnologies.groceryapp.user.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.sbstechnologies.groceryapp.data.model.usermodel.SubCategory
import com.sbstechnologies.groceryapp.data.network.NetworkConstants


@Composable
fun SubCategoryItem(
    subCategory: SubCategory,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {


    Card(
        modifier = modifier
            .padding(4.dp)
            .aspectRatio(1f) // Keeps it a perfect square
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

               AsyncImage(
                   model = "${NetworkConstants.BASE_URL}images/categories/${subCategory.imageUrl}",
                   contentDescription = subCategory.subCategoryName,
                   modifier = Modifier.size(50.dp).padding(bottom = 8.dp),
                   contentScale = ContentScale.Fit
               )


            Text(
                text = subCategory.subCategoryName,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp
            )
        }
    }
}