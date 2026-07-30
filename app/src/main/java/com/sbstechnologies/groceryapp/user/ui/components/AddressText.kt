package com.sbstechnologies.groceryapp.user.ui.components


import androidx.compose.material3.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressText(userLocation: String) {
    val tooltipState = rememberTooltipState()
    val scope = rememberCoroutineScope()

    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(),
        tooltip = {
            Surface(
                color = Color.DarkGray,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.padding(4.dp)
            ) {
                Text(
                    text = userLocation,
                    color = Color.White,
                    modifier = Modifier.padding(8.dp),
                    fontSize = 12.sp
                )
            }
        },
        state = tooltipState
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        // 1. Show the tooltip immediately upon touch
                        scope.launch {
                            tooltipState.show()
                        }

                        // 2. Start a 2-second countdown to dismiss it
                        scope.launch {
                            delay(2000)
                            tooltipState.dismiss()
                        }

                        tryAwaitRelease() // Wait for the user to lift their finger
                    }
                )
            }
        ) {
            Text(
                text = userLocation,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
//Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
    }
}