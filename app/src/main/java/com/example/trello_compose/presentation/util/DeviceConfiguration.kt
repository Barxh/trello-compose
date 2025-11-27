package com.example.trello_compose.presentation.util

import androidx.window.core.layout.WindowSizeClass

enum class DeviceConfiguration(val isPhone: Boolean, val isLandscape: Boolean) {
    PHONE_PORTRAIT(isPhone = true, isLandscape = false), PHONE_LANDSCAPE(isPhone = true, isLandscape = true),
    TABLET_PORTRAIT(isPhone = false, isLandscape = false), TABLET_LANDSCAPE(isPhone = false, isLandscape = true);

    companion object {
        const val MIN_TABLET_WIDTH_PORTRAIT = 600
        const val MAX_PHONE_HEIGHT_LANDSCAPE = 411


        fun defineDeviceConfiguration(windowSizeClass: WindowSizeClass): DeviceConfiguration{

            val isLandscape = windowSizeClass.minWidthDp > windowSizeClass.minHeightDp
            val isPhone = if(isLandscape)!windowSizeClass.isHeightAtLeastBreakpoint(MAX_PHONE_HEIGHT_LANDSCAPE) else
                !windowSizeClass.isWidthAtLeastBreakpoint(MIN_TABLET_WIDTH_PORTRAIT)
            return when{
                isPhone && isLandscape -> PHONE_LANDSCAPE
                isPhone && !isLandscape -> PHONE_PORTRAIT
                !isPhone && isLandscape -> TABLET_LANDSCAPE
                else -> TABLET_PORTRAIT
            }
        }
    }
}