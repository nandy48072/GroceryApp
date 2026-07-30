package com.sbstechnologies.groceryapp.utils

object PaymentMapper {
    // Map your API short_name to Android Package Names
    fun getPackageName(shortName: String): String? {
        return when (shortName) {
            "GPAY" -> "com.google.android.apps.nbu.paisa.user"
            "PAYTM" -> "net.one97.paytm"
            "PPE" -> "com.phonepe.app"
            else -> null
        }
    }

    // Generate the UPI URI for apps that support it
    fun getUpiUri(amount: Double, payeeAddress: String): String {
        return "upi://pay?pa=$payeeAddress&pn=SBS_Technologies&am=$amount&cu=INR"
    }
}