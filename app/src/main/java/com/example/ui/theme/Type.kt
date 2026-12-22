package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.persistence.FontChoice

private fun singleFileFamily(resId: Int): FontFamily = FontFamily(
    Font(resId, FontWeight.Normal),
    Font(resId, FontWeight.Medium),
    Font(resId, FontWeight.SemiBold),
    Font(resId, FontWeight.Bold)
)

val PoppinsFontFamily = singleFileFamily(R.font.poppins)
val InterFontFamily = singleFileFamily(R.font.inter)
val RobotoFontFamily = singleFileFamily(R.font.roboto)
val PlusJakartaSansFontFamily = singleFileFamily(R.font.plus_jakarta_sans)
val LatoFontFamily = singleFileFamily(R.font.lato)
val NunitoSansFontFamily = singleFileFamily(R.font.nunito_sans)
val OpenSansFontFamily = singleFileFamily(R.font.open_sans)
val MontserratFontFamily = singleFileFamily(R.font.montserrat)
val ManropeFontFamily = singleFileFamily(R.font.manrope)
val DmSansFontFamily = singleFileFamily(R.font.dm_sans)
val SourceSans3FontFamily = singleFileFamily(R.font.source_sans_3)
val IbmPlexSansFontFamily = singleFileFamily(R.font.ibm_plex_sans)
val MerriweatherFontFamily = singleFileFamily(R.font.merriweather)
val JetBrainsMonoFontFamily = singleFileFamily(R.font.jetbrains_mono)
val FiraCodeFontFamily = singleFileFamily(R.font.fira_code)

fun FontChoice.toComposeFontFamily(): FontFamily = when (this) {
    FontChoice.POPPINS -> PoppinsFontFamily
    FontChoice.INTER -> InterFontFamily
    FontChoice.ROBOTO -> RobotoFontFamily
    FontChoice.PLUS_JAKARTA_SANS -> PlusJakartaSansFontFamily
    FontChoice.LATO -> LatoFontFamily
    FontChoice.NUNITO_SANS -> NunitoSansFontFamily
    FontChoice.OPEN_SANS -> OpenSansFontFamily
    FontChoice.MONTSERRAT -> MontserratFontFamily
    FontChoice.MANROPE -> ManropeFontFamily
    FontChoice.DM_SANS -> DmSansFontFamily
    FontChoice.SOURCE_SANS_3 -> SourceSans3FontFamily
    FontChoice.IBM_PLEX_SANS -> IbmPlexSansFontFamily
    FontChoice.MERRIWEATHER -> MerriweatherFontFamily
    FontChoice.JETBRAINS_MONO -> JetBrainsMonoFontFamily
    FontChoice.FIRA_CODE -> FiraCodeFontFamily
}

fun buildAppTypography(fontChoice: FontChoice, scale: Float = 1.0f): Typography {
    val family = fontChoice.toComposeFontFamily()
    val s = scale.coerceIn(0.85f, 1.25f)
    return Typography(
        displaySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = (30 * s).sp, lineHeight = (36 * s).sp, letterSpacing = (-0.5).sp),
        headlineMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = (24 * s).sp, lineHeight = (30 * s).sp, letterSpacing = (-0.3).sp),
        headlineSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = (20 * s).sp, lineHeight = (26 * s).sp),
        titleLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = (18 * s).sp, lineHeight = (24 * s).sp),
        titleMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = (16 * s).sp, lineHeight = (22 * s).sp),
        titleSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = (14 * s).sp, lineHeight = (20 * s).sp),
        bodyLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = (15.5 * s).sp, lineHeight = (23 * s).sp),
        bodyMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = (14 * s).sp, lineHeight = (20.5 * s).sp),
        bodySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = (12.5 * s).sp, lineHeight = (18 * s).sp),
        labelLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = (14 * s).sp, lineHeight = (18 * s).sp),
        labelMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = (12.5 * s).sp, lineHeight = (16 * s).sp),
        labelSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = (11 * s).sp, lineHeight = (14 * s).sp)
    )
}
