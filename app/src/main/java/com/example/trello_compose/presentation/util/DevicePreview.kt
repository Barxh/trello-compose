package com.example.trello_compose.presentation.util

import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@Preview(
    name = "Phone – Portrait",
    heightDp = 891,
    widthDp = 411,
    showBackground = true
)
@Preview(
    name = "Phone – Landscape",
    heightDp = 411,
    widthDp = 891,
    showBackground = true
)
@Preview(
    name = "Tablet – Portrait",
    heightDp = 1280,
    widthDp = 800,
    showBackground = true
)
@Preview(
    name = "Tablet – Landscape",
    heightDp = 800,
    widthDp = 1280,
    showBackground = true
)
annotation class AllDevicePreviews