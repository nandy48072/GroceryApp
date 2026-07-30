package com.sbstechnologies.groceryapp.user.ui.screens


import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.sbstechnologies.groceryapp.R
import com.sbstechnologies.groceryapp.repository.AuthRepository
import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
import com.sbstechnologies.groceryapp.user.ui.theme.primaryGreen
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.viewmodel.AuthState
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.LocationViewModel

@Composable
fun LoginRegisterScreen(navController: NavController, authViewModel: AuthViewModel) {

    var mobile by remember { mutableStateOf("") }

    val isError = mobile.isNotEmpty() && mobile.length != 10

    val authState by authViewModel.authState.observeAsState()
    val context = LocalContext.current
    var showPolicyDialog by remember { mutableStateOf(false) }


    LaunchedEffect(authState) {
        if (authState is AuthState.OtpSent) {
            navController.navigate("otp/$mobile")
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Spacer(modifier = Modifier.height(42.dp))

        Image(
            painter = painterResource(id = R.drawable.app_image),
            contentDescription = "App Logo",
            modifier = Modifier.size(50.dp)
                .align(Alignment.CenterHorizontally),
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text("Welcome Back!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = primaryGreen)

        Spacer(modifier = Modifier.height(32.dp))

        Text("Enter mobile number", style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)

        Text("to get an OTP", style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(

            value = mobile,
            onValueChange = { mobile=it },
            textStyle = LocalTextStyle.current.copy(
                color = Color.Black,
                fontWeight = FontWeight.Normal
            ),
            prefix = { Text("+91 ", fontWeight = FontWeight.Bold, color = Color.Black) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            isError = isError,
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = secondaryGreen,
                unfocusedBorderColor = secondaryGreen,
                disabledBorderColor = secondaryGreen,
                errorBorderColor = Color.Red, // Handle error color explicitly

                // Text Colors (The important part!)
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,

                // Label Colors
                focusedLabelColor = secondaryGreen,
                unfocusedLabelColor = Color.Gray,

                // Cursor and Caret
                cursorColor = secondaryGreen,
                errorCursorColor = Color.Red
            )

        )

        if (isError) {

            Text("Mobile number must be 10 digits", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
             //   authViewModel.resetState() // Clear old errors
                authViewModel.sendUserOtp(mobile)
                navController.navigate("otp/$mobile")

            },
            enabled = mobile.length == 10,
            modifier = Modifier
                .wrapContentWidth()
                .height(50.dp)
                .align (Alignment.CenterHorizontally),
            colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen)
        ) {

            if (authState is AuthState.Loading) {

                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))

            } else {

                Text("Send OTP", color = Color.White, fontWeight = FontWeight.Bold)
            }

        }

        Spacer(modifier = Modifier.height(70.dp))

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = 1.dp,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(70.dp))

        val annotatedString = buildAnnotatedString {
            append("By continuing, you agree to our\n")
            withStyle(style = SpanStyle(color = secondaryGreen, fontWeight = FontWeight.Bold)) {
                append("Terms & Conditions & Privacy Policy")
            }
        }

        Text(
            text = annotatedString,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .clickable {
                    showPolicyDialog=true
                }
        )

        if (showPolicyDialog) {
            AlertDialog(
                onDismissRequest = { showPolicyDialog = false },
                title = { Text(text = "Privacy Policy") },
                text = {
                    PrivacyPolicyScreen()
                },
                confirmButton = {
                    TextButton(
                        onClick = { showPolicyDialog = false },
                        colors= ButtonDefaults.buttonColors(containerColor = secondaryGreen,
                            contentColor = Color.White)
                    ) {
                        Text("OK")
                    }
                }
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
fun LoginRegisterPreview()
{
    val navController = rememberNavController()
    val context = LocalContext.current
    val userPrefs = remember { UserPreferencesDataStore(context) }
    val repository = remember { AuthRepository(userPrefs = userPrefs) }
    val viewModel = remember { AuthViewModel(repository) }
    val locationViewModel: LocationViewModel = viewModel()


    LoginRegisterScreen(navController, viewModel)
}