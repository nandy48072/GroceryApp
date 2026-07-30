package com.sbstechnologies.groceryapp.utils

import android.content.Context
import android.os.Build

object DeviceUtils {
    /**
     * Returns a readable device name (e.g., "Samsung SM-G991B")
     */
    fun getDeviceName(): String {
        val manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        val model = Build.MODEL

        return if (model.startsWith(manufacturer, ignoreCase = true)) {
            model
        } else {
            "$manufacturer $model"
        }
    }

    fun getDeviceType(context: Context): String {
        val isTablet = context.resources.configuration.smallestScreenWidthDp >= 600
        return if (isTablet) "TABLET" else "MOBILE"
    }
}

