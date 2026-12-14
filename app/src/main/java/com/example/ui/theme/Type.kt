package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val SpaceGrotesk = FontFamily(
    // One static file per weight (Space Grotesk, SIL OFL 1.1). The old single "Light" file made
    // every weight render the same, so headings and buttons had no hierarchy.
    Font(R.font.space_grotesk_regular, FontWeight.Normal),
    Font(R.font.space_grotesk_medium, FontWeight.Medium),
    Font(R.font.space_grotesk_semibold, FontWeight.SemiBold),
    Font(R.font.space_grotesk_bold, FontWeight.Bold),
    Font(R.font.space_grotesk_bold, FontWeight.ExtraBold)
)

// Design system v1 type scale (Figma: Foundations > Type/* text styles).
// Space Grotesk for display, headings and numerals; Roboto (system default) for reading text and labels.
// Nothing renders below 12sp: the audience skews 40+ and v46 used 10sp labels.
private fun grotesk(weight: FontWeight, size: Int, line: Int, tracking: Double = 0.0) = TextStyle(
    fontFamily = SpaceGrotesk, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp, letterSpacing = tracking.sp
)

private fun roboto(weight: FontWeight, size: Int, line: Int, tracking: Double = 0.0) = TextStyle(
    fontFamily = FontFamily.Default, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp, letterSpacing = tracking.sp
)

val Typography = Typography(
    displayLarge = grotesk(FontWeight.Bold, 40, 44, -1.0),          // Type/Display
    displayMedium = grotesk(FontWeight.Bold, 36, 44, -0.75),
    displaySmall = grotesk(FontWeight.Bold, 32, 40, -0.5),
    headlineLarge = grotesk(FontWeight.Bold, 32, 40, -0.5),         // Type/Headline L
    headlineMedium = grotesk(FontWeight.Bold, 28, 36, -0.25),       // Type/Headline M
    headlineSmall = grotesk(FontWeight.Medium, 24, 32),             // Type/Headline S
    titleLarge = grotesk(FontWeight.Medium, 20, 28),                // Type/Title L
    titleMedium = roboto(FontWeight.Medium, 16, 24, 0.1),           // Type/Title M
    titleSmall = roboto(FontWeight.Medium, 14, 20, 0.1),
    bodyLarge = roboto(FontWeight.Normal, 18, 26),                  // Type/Body L
    bodyMedium = roboto(FontWeight.Normal, 16, 24),                 // Type/Body M
    bodySmall = roboto(FontWeight.Normal, 14, 20),                  // Type/Body S
    labelLarge = roboto(FontWeight.SemiBold, 16, 24, 0.1),          // Type/Label L (buttons)
    labelMedium = roboto(FontWeight.Medium, 14, 20, 0.1),           // Type/Label M (chips, inputs)
    labelSmall = roboto(FontWeight.Medium, 12, 16, 0.4)             // Type/Label S (nav, badges)
)

// Numerals use tabular figures so timers and weights don't jitter as digits change.
val TelemetryTimerHeroStyle = grotesk(FontWeight.Bold, 56, 60, -1.0).copy(fontFeatureSettings = "tnum")   // Type/Numeric XL
val TelemetryNumeralLg = grotesk(FontWeight.Bold, 28, 32, -0.5).copy(fontFeatureSettings = "tnum")        // Type/Numeric L
val TelemetryNumeralStyle = grotesk(FontWeight.Bold, 20, 24).copy(fontFeatureSettings = "tnum")           // Type/Numeric M
val TelemetryHeaderStyle = grotesk(FontWeight.Medium, 12, 16, 1.2)                                         // Type/Overline (uppercase the string)
val TelemetryTimerStyle = grotesk(FontWeight.Bold, 16, 20, 0.25).copy(fontFeatureSettings = "tnum")
val TelemetryBadgeStyle = grotesk(FontWeight.Bold, 12, 16, 0.8).copy(fontFeatureSettings = "tnum")
