package com.example.clearlife.utils

import android.content.Context
import android.provider.Settings
import android.text.TextUtils
import com.example.clearlife.features.appblock.SocialAccessibilityService

object AccessibilityUtils {
    fun isServiceEnabled(context: Context): Boolean {
        val expectedComponentName = "${context.packageName}/${SocialAccessibilityService::class.java.canonicalName}"
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)

        while (splitter.hasNext()) {
            val componentName = splitter.next()
            if (componentName.equals(expectedComponentName, ignoreCase = true)) {
                return true
            }
        }
        return false
    }
}