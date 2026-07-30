package com.sbstechnologies.groceryapp.user.ui.components

import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        data?.firstOrNull()?.let { spokenText ->
            onQueryChange(spokenText)
            onSearch(spokenText)
        }
    }

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Search for groceries...", color = Color.Gray) },
        modifier = modifier.height(60.dp).fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(25.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                keyboardController?.hide()
                onSearch(query)
            }
        ),
        leadingIcon = {
            IconButton(onClick = {
                keyboardController?.hide()
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                }
                try {
                    speechLauncher.launch(intent)
                } catch (e: Exception) { e.printStackTrace() }
            }) {
                Icon(Icons.Default.Mic, contentDescription = "Voice Search")
            }
        },
        trailingIcon = {
            IconButton(
                onClick = {
                    keyboardController?.hide()
                    onSearch(query)
                },
                modifier = Modifier
                    .padding(4.dp)
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF2E7D32))
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Color.White
                )
            }
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.DarkGray
        )
    )
}



//package com.sbstechnologies.groceryapp.ui.components
//
//import android.content.Intent
//import android.speech.RecognizerIntent
//import androidx.activity.compose.rememberLauncherForActivityResult
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.foundation.text.KeyboardActions
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalSoftwareKeyboardController
//import androidx.compose.ui.text.input.ImeAction
//import androidx.compose.ui.unit.dp
//
//@Composable
//fun SearchBar(
//    query: String,
//    onQueryChange: (String) -> Unit,
//    onSearch: (String) -> Unit, // Callback for API trigger
//    modifier: Modifier = Modifier
//) {
//    val keyboardController = LocalSoftwareKeyboardController.current
//
//    val speechLauncher = rememberLauncherForActivityResult(
//        contract = ActivityResultContracts.StartActivityForResult()
//    ) { result ->
//        val data = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
//        data?.firstOrNull()?.let { spokenText ->
//            onQueryChange(spokenText)
//            onSearch(spokenText) // Trigger API immediately after voice input
//        }
//    }
//
//    fun startVoiceSearch() {
//        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
//            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
//        }
//        try {
//            speechLauncher.launch(intent)
//        } catch (e: Exception) { /* Handle error */ }
//    }
//
//    OutlinedTextField(
//        value = query,
//        onValueChange = onQueryChange,
//        placeholder = { Text("Search for groceries...", color = Color.Gray) },
//        modifier = modifier.height(60.dp).width(350.dp),
//        singleLine = true,
//        shape = RoundedCornerShape(25.dp),
//        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
//        keyboardActions = KeyboardActions(
//            onSearch = {
//                keyboardController?.hide()
//                onSearch(query)
//            }
//        ),
//        leadingIcon = {
//            IconButton(onClick = {
//                keyboardController?.hide()
//                startVoiceSearch()
//            }) {
//                Icon(Icons.Default.Mic, contentDescription = "Voice Search")
//            }
//        },
//        trailingIcon = {
//                       // Your Custom Green Search Button
//                Box(
//                    modifier = Modifier
//                        .padding(4.dp)
//                        .size(40.dp)
//                        .clip(RoundedCornerShape(8.dp))
//                        .background(Color(0xFF2E7D32))
//                        .clickable {
//                            keyboardController?.hide()
//                            onSearch(query)
//                        },
//                    contentAlignment = Alignment.Center
//                ) {
//                    Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White)
//                }
//
//        },
//        colors = TextFieldDefaults.colors(
//
//            focusedContainerColor = Color.White,
//            unfocusedContainerColor = Color.White,
//            focusedIndicatorColor = Color.Transparent,
//            unfocusedIndicatorColor = Color.Transparent
//
//        ),
//    )
//}