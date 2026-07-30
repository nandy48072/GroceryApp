package com.sbstechnologies.groceryapp.vendor.ui.components

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen

@Composable
fun ImageUploadField(
    currentImageUri: Uri?,
    onUploadClick: () -> Unit
) {



    Box(
        modifier = Modifier
        .fillMaxWidth()
        .height(240.dp)
        .background(Color(0xFFF7FDF7), RoundedCornerShape(12.dp))
            .clickable { onUploadClick()}


        .padding(1.dp),
        contentAlignment = Alignment.Center
    ) {

    if (currentImageUri != null) {
            Image(
                painter = rememberAsyncImagePainter(currentImageUri),
                contentDescription = "Selected Image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = secondaryGreen, modifier = Modifier.size(32.dp))
                Text("Upload Images", color = secondaryGreen, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }



    }
}