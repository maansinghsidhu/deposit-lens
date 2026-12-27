package com.northfield.depositlens.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val InkLightBackground = Color(0xFFFAF7F2)
val InkLightSurfaceContainerLow = Color(0xFFF4EFE6)
val InkLightSurfaceContainer = Color(0xFFEDE7DC)
val InkLightSurfaceContainerHigh = Color(0xFFE4DDD0)
val InkLightOnSurface = Color(0xFF181613)
val InkLightOnSurfaceVariant = Color(0xFF524D45)
val InkLightPrimary = Color(0xFF1E3A8A)
val InkLightOnPrimary = Color(0xFFFFFFFF)
val InkLightPrimaryContainer = Color(0xFFDCE4F8)
val InkLightOnPrimaryContainer = Color(0xFF0F2157)
val InkLightSecondary = Color(0xFFD97706)
val InkLightOnSecondary = Color(0xFF181613)
val InkLightSecondaryContainer = Color(0xFFFEF3C7)
val InkLightOnSecondaryContainer = Color(0xFF5C2804)
val InkLightOutline = Color(0xFFCFC7B8)
val InkLightOutlineVariant = Color(0xFFDFD8CA)
val InkLightError = Color(0xFFB91C1C)

val InkDarkBackground = Color(0xFF141311)
val InkDarkSurfaceContainerLow = Color(0xFF1B1916)
val InkDarkSurfaceContainer = Color(0xFF22201C)
val InkDarkSurfaceContainerHigh = Color(0xFF2C2924)
val InkDarkOnSurface = Color(0xFFF5F1EA)
val InkDarkOnSurfaceVariant = Color(0xFFC8C0B4)
val InkDarkPrimary = Color(0xFF93C5FD)
val InkDarkOnPrimary = Color(0xFF0E2356)
val InkDarkPrimaryContainer = Color(0xFF1E3A8A)
val InkDarkOnPrimaryContainer = Color(0xFFE0EAFF)
val InkDarkSecondary = Color(0xFFF59E0B)
val InkDarkOnSecondary = Color(0xFF181613)
val InkDarkSecondaryContainer = Color(0xFF5C2804)
val InkDarkOnSecondaryContainer = Color(0xFFFDE68A)
val InkDarkOutline = Color(0xFF4A453D)
val InkDarkOutlineVariant = Color(0xFF332F29)
val InkDarkError = Color(0xFFF87171)

val StatusUnchangedLight = Color(0xFF15803D)
val StatusUnchangedDark = Color(0xFF4ADE80)
val StatusFairWearLight = Color(0xFF9A4D00)
val StatusFairWearDark = Color(0xFFFBBF24)
val StatusDamageLight = Color(0xFFB91C1C)
val StatusDamageDark = Color(0xFFF87171)
val StatusMissingLight = Color(0xFF6D28D9)
val StatusMissingDark = Color(0xFFC4B5FD)

val EditorialLightColorScheme = lightColorScheme(
    primary = InkLightPrimary,
    onPrimary = InkLightOnPrimary,
    primaryContainer = InkLightPrimaryContainer,
    onPrimaryContainer = InkLightOnPrimaryContainer,
    secondary = InkLightSecondary,
    onSecondary = InkLightOnSecondary,
    secondaryContainer = InkLightSecondaryContainer,
    onSecondaryContainer = InkLightOnSecondaryContainer,
    background = InkLightBackground,
    onBackground = InkLightOnSurface,
    surface = InkLightBackground,
    onSurface = InkLightOnSurface,
    surfaceVariant = InkLightSurfaceContainer,
    onSurfaceVariant = InkLightOnSurfaceVariant,
    surfaceContainerLow = InkLightSurfaceContainerLow,
    surfaceContainer = InkLightSurfaceContainer,
    surfaceContainerHigh = InkLightSurfaceContainerHigh,
    outline = InkLightOutline,
    outlineVariant = InkLightOutlineVariant,
    error = InkLightError,
    onError = Color.White,
)

val EditorialDarkColorScheme = darkColorScheme(
    primary = InkDarkPrimary,
    onPrimary = InkDarkOnPrimary,
    primaryContainer = InkDarkPrimaryContainer,
    onPrimaryContainer = InkDarkOnPrimaryContainer,
    secondary = InkDarkSecondary,
    onSecondary = InkDarkOnSecondary,
    secondaryContainer = InkDarkSecondaryContainer,
    onSecondaryContainer = InkDarkOnSecondaryContainer,
    background = InkDarkBackground,
    onBackground = InkDarkOnSurface,
    surface = InkDarkBackground,
    onSurface = InkDarkOnSurface,
    surfaceVariant = InkDarkSurfaceContainer,
    onSurfaceVariant = InkDarkOnSurfaceVariant,
    surfaceContainerLow = InkDarkSurfaceContainerLow,
    surfaceContainer = InkDarkSurfaceContainer,
    surfaceContainerHigh = InkDarkSurfaceContainerHigh,
    outline = InkDarkOutline,
    outlineVariant = InkDarkOutlineVariant,
    error = InkDarkError,
    onError = InkDarkOnPrimary,
)
