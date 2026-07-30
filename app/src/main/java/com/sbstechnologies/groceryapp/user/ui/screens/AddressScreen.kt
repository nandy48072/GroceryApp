package com.sbstechnologies.groceryapp.user.ui.screens

import androidx.compose.runtime.Composable


import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.IntentSender
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.sbstechnologies.groceryapp.data.model.usermodel.Address
import com.sbstechnologies.groceryapp.repository.AuthRepository
import com.sbstechnologies.groceryapp.repository.UserPreferencesDataStore
import com.sbstechnologies.groceryapp.user.ui.components.*
import com.sbstechnologies.groceryapp.user.ui.theme.secondaryGreen
import com.sbstechnologies.groceryapp.utils.LocationUtils
import com.sbstechnologies.groceryapp.viewmodel.AddressUiState
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModel
import com.sbstechnologies.groceryapp.viewmodel.AuthViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Composable
fun AddressScreen(
    userNavController : NavController,
    viewModel: AuthViewModel,
    userId: Int,
    rootNavController: NavController,


) {

// Change this line at the top of your AddressScreen
    val serviceStatus by viewModel.isServiceAvailable.collectAsStateWithLifecycle()

    val mContext = LocalContext.current

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val session by viewModel.userSessionState.collectAsStateWithLifecycle()
    var mobile = session?.mobile ?: "Not Available"
    var contactName =session?.fullName?:"Guest"
    val token = session?.token ?:""
    var selectedNewAddress by remember { mutableStateOf<Address?>(null) }

    var isAddingNewAddress by remember { mutableStateOf(false) }
    var showMapPicker by remember { mutableStateOf(false) }
    var isEditing by remember { mutableStateOf<Address?>(null) }

    var street by remember { mutableStateOf("")}
    var city by remember { mutableStateOf("Erode") }
    var state by remember { mutableStateOf("Tamil Nadu") }
    var country by remember { mutableStateOf("India") }
    var pinCode by remember { mutableStateOf("") }
    var addressType by remember { mutableStateOf("Home") }

    var houseNo by remember { mutableStateOf("") }
    var landmark by remember { mutableStateOf("") }
   val types = listOf("Home", "Work", "Other")

    val scope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }

    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()



    LaunchedEffect(userId) {
        viewModel.fetchAddresses(userId)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            showMapPicker = true
        }
    }

    val gpsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            showMapPicker = true
        }
    }

    LaunchedEffect(session) {
        if (session == null) {
            rootNavController.navigate("login") {
                popUpTo(0) { inclusive = true } // Clear everything
            }
        }
    }


    if (showMapPicker) {

        EmbeddedMapPicker(
            onLocationChosen = { returnedAddressLine, returnedCity, returnedState,returnedCountry, returnedPinCode ->

                street= returnedAddressLine
                city = returnedCity
                state = returnedState
                country=returnedCountry
                pinCode = returnedPinCode


                   //newAddressInput = "$addressLine, $city, $state - $pinCode"
                showMapPicker = false
            },
            onCancel = { showMapPicker = false }
        )
    } else {

        Column(
            modifier = Modifier.fillMaxSize().background(Color.White).padding(horizontal=16.dp).verticalScroll(scrollState).systemBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Delivery Address",
                        fontSize = 18.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f) // Pushes the icon to the right
                    )

                    IconButton(onClick = {
                        // Trigger your logout logic here
                        viewModel.logout(userId,token)
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout",
                            tint = Color.Red // Often good to make logout red to indicate an action
                        )
                    }
                }
                when (val uiStateValue = uiState) {

                    is AddressUiState.Loading -> CircularProgressIndicator()

                    is AddressUiState.Success -> {

                        if (uiStateValue.addresses.isEmpty()) {

                            Text("No addresses found. Please add one.", color = Color.Gray)
                        } else {
                            uiStateValue.addresses.forEach { address ->

                                    if (address==null)
                                    {
                                        errorMessage ="No addressfound"
                                    }
                                    val isSelected = (address == selectedNewAddress)

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp)
                                            .clickable { selectedNewAddress = address

                                                viewModel.setSelectedAddress(address)

                                                isSaving = true
                                                Log.d("DEBUG_SELECTION", "Attempting to select address: ${address.addressId}")

                                                viewModel.validateAndCheckService(mContext, address) { success, msg ->
                                                    isSaving = false
                                                    if (success) {
                                                        Log.d("DEBUG_SELECTION", "Validation SUCCESS: Address ${address.addressId} is serviceable.")
                                                        selectedNewAddress = address
                                                        isError = false
                                                        errorMessage = "Service available"
                                                    } else {
                                                        Log.w("DEBUG_SELECTION", "Validation FAILED: $msg")
                                                        isError = true
                                                        errorMessage = msg ?: "Service Not Available"
                                                    }
                                                }
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Address Details
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = address.addressType ,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "${address.contactName}\n${address.houseNo},${address.street}, ${address.landmark}, ${address.city}, ${address.state},${address.country} - ${address.pinCode}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = Color.DarkGray
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(onClick = {
                                                    isEditing = address
                                                    isAddingNewAddress = true
                                                   // Show the form
                                                    contactName=address.contactName
                                                    houseNo = address.houseNo
                                                    street =address.street
                                                    landmark=address.landmark
                                                    city = address.city
                                                    state = address.state
                                                    country=address.country
                                                    pinCode = address.pinCode
                                                    addressType = address.addressType
                                                }) {
                                                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                                                }
                                                IconButton(onClick = {
                                                    viewModel.deleteAddress(address.addressId,userId)
                                                }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                                }
                                            }
                                            // Custom Check Circle Icon
                                            Icon(
                                                imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                                                contentDescription = "Select",
                                                tint = if (isSelected) secondaryGreen else Color.LightGray,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }

                            }

                    }

                    is AddressUiState.Error -> Text(uiStateValue.message, color = Color.Red)
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!isAddingNewAddress) {

                    TextButton(
                        onClick = { isAddingNewAddress = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = secondaryGreen),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Icon")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Add a new address")
                    }
                }

                AnimatedVisibility(visible = isAddingNewAddress) {

                    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {

                        Text("Address Type", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            types.forEach { type ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .padding(end = 10.dp)
                                        .clickable { addressType = type }
                                ) {
                                    RadioButton(
                                        selected = (type == addressType),
                                        onClick = { addressType = type },
                                        colors = RadioButtonDefaults.colors(selectedColor = secondaryGreen)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = type)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = contactName,
                            onValueChange = { contactName = it },
                            label = { Text("Contact Name") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = secondaryGreen,
                                focusedLabelColor = secondaryGreen
                            )
                        )
                        OutlinedTextField(
                            value = mobile,
                            onValueChange = { if (it.length <= 15) mobile = it },
                            label = { Text("Mobile Number") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = secondaryGreen,
                                focusedLabelColor = secondaryGreen
                            ),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                        )
                        OutlinedTextField(
                            value = houseNo,
                            onValueChange = { houseNo = it },
                            label = { Text("House/Flat No.") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = secondaryGreen,
                                focusedLabelColor = secondaryGreen
                            )
                        )
                        OutlinedTextField(
                            value = street,
                            onValueChange = { street = it },
                            label = { Text("Street") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = secondaryGreen,
                                focusedLabelColor = secondaryGreen
                            ),
                            isError = isError && street.isBlank()
                        )
                        OutlinedTextField(
                            value = landmark,
                            onValueChange = { landmark = it },
                            label = { Text("Landmark (Optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = secondaryGreen,
                                focusedLabelColor = secondaryGreen
                            )
                        )
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("City") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = secondaryGreen,
                                focusedLabelColor = secondaryGreen
                            ),
                            isError = isError && city.isBlank()
                        )

                        OutlinedTextField(
                            value = state,
                            onValueChange = { state = it },
                            label = { Text("State") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = secondaryGreen,
                                focusedLabelColor = secondaryGreen
                            ),
                            isError = isError && state.isBlank()
                        )
                        OutlinedTextField(
                            value = country,
                            onValueChange = { country = it },
                            label = { Text("State") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = secondaryGreen,
                                focusedLabelColor = secondaryGreen
                            ),
                            isError = isError && country.isBlank()
                        )
                        OutlinedTextField(
                            value = pinCode,
                            onValueChange = { if (it.length <= 6) pinCode = it },
                            label = { Text("Pincode") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedBorderColor = secondaryGreen,
                                focusedLabelColor = secondaryGreen
                            ),
                            isError = isError && pinCode.length != 6
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Choose on Map button
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                val fineLoc = ContextCompat.checkSelfPermission(mContext, Manifest.permission.ACCESS_FINE_LOCATION)
                                val coarseLoc = ContextCompat.checkSelfPermission(mContext, Manifest.permission.ACCESS_COARSE_LOCATION)

                                if (fineLoc == PackageManager.PERMISSION_GRANTED || coarseLoc == PackageManager.PERMISSION_GRANTED) {
                                    checkDeviceGpsSettings(mContext, { showMapPicker = true }) {
                                        gpsLauncher.launch(IntentSenderRequest.Builder(it).build())
                                    }
                                } else {
                                    permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                }
                            }.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.LocationOn, contentDescription = "Location Pin", tint = secondaryGreen)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Choose on Map", color = secondaryGreen, style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.weight(1f))
                            TextButton(

                                onClick = {

                                    Log.d("DEBUG_CLICK", "Button Clicked! Checking validation...")

                                    if (contactName.isBlank()||houseNo.isBlank() || street.isBlank()||
                                        city.isBlank()||pinCode.length != 6) {
                                        Log.d("DEBUG_CLICK", "Validationnull failed.")
                                        isError = true
                                        errorMessage = "Please fill all fields correctly"
                                    } else if (!city.contains("Erode", ignoreCase = true)) {
                                        Log.d("DEBUG_CLICK", "Validation cityfailed.")
                                        isError = true
                                        errorMessage = "Delivery available only in Erode"
                                    }
                                    else
                                     {
                                         Log.d("DEBUG_CLICK", "Validation passed, entering coroutine.")
                                        isSaving = true // Start Loading z

                                     scope.launch(Dispatchers.IO) {
                                         val fullAddress = "$houseNo, $street, $city, $state, $pinCode, $country"
                                         val coords = LocationUtils.getCoordinatesFromAddress(mContext, fullAddress)
                                         val finalLat = coords?.first ?: 0.0
                                         val finalLng = coords?.second ?: 0.0

                                         // Call DB operation
                                         if (isEditing != null) {
                                             viewModel.updateAddress(isEditing!!.addressId, userId, addressType, contactName,
                                                 mobile, houseNo, street, landmark, city, state, country, pinCode, finalLat, finalLng)
                                         } else {
                                             viewModel.addAddress(userId, addressType, contactName, mobile,
                                                 houseNo, street, landmark, city, state, country, pinCode, finalLat, finalLng)
                                         }

                                         // Reset state on Main thread
                                         withContext(Dispatchers.Main) {
                                             isSaving = false
                                             isAddingNewAddress = false
                                             isEditing = null
                                             street = ""
                                             pinCode = ""
                                             isError = false
                                         }
                                     }
                                     }


                                },
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                                // You can set contentColor to your secondaryGreen or similar
                                colors = ButtonDefaults.textButtonColors(contentColor = secondaryGreen)
                            ) {
                                Text(if (isEditing != null) "Update Address" else "Save Address")
                            }
                        }
                        if (isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                        }

                    }
                }

            }
            if(isError)
            {
                Text(text=errorMessage,fontSize=10.sp,color=Color.Red)
            }


                    // Deliver to this address button
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Button(
                        onClick = { selectedNewAddress?.let { address ->
                            // Optionally: Save the selected address ID to DataStore/ViewModel
                            viewModel.setSelectedAddress(address)

                            // Navigate to Home
                            userNavController.navigate("home") {
                                // This clears the backstack so pressing "Back" from Home doesn't return here
                                popUpTo("address") { inclusive = true }
                            }
                        } ?: run {
                            // Optional: show a toast/error if no address is selected
                            errorMessage = "Please select an address first"
                            isError = true
                        } },
                    colors = ButtonDefaults.buttonColors(containerColor = secondaryGreen, contentColor = Color.White),
                    shape = RoundedCornerShape(30.dp),
                    enabled = selectedNewAddress != null  && (isError ==false)
                ) {
                    Text("Confirm Address")
                }
            }
            if (serviceStatus == false) {

                Text(
                    text = viewModel.serviceMessage.collectAsState().value ?: "",
                    color = Color.Red
                )
                isError = true

            }
        }
    }
}


// Inside AuthViewModel or as a helper


private fun checkDeviceGpsSettings(
    currentContext: Context,
    onGpsActive: () -> Unit,
    onPromptGpsSetup: (IntentSender) -> Unit
) {
    val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000).build()
    val settingsRequest = LocationSettingsRequest.Builder()
        .addLocationRequest(locationRequest)
        .build()

    LocationServices.getSettingsClient(currentContext).checkLocationSettings(settingsRequest)
        .addOnSuccessListener { onGpsActive() }
        .addOnFailureListener { exception ->
            if (exception is ResolvableApiException) {
                try {
                    onPromptGpsSetup(exception.resolution.intentSender)
                } catch (_: IntentSender.SendIntentException) { }
            }
        }
}

@Preview(showBackground= true)
@Composable
fun AddressScreenPreview()
{
val context=LocalContext.current
    val userPrefs = UserPreferencesDataStore(context)
    val repository = AuthRepository(userPrefs = userPrefs)
    val viewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(repository))
    AddressScreen(userNavController = rememberNavController(),viewModel, 1, rootNavController = rememberNavController())
}