package com.staryo.campusmews.common.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class CampusColors(
    val paper: Color = Color(0xFFF3ECDF),
    val card: Color = Color(0xFFFBF7F0),
    val ink: Color = Color(0xFF3A332D),
    val soft: Color = Color(0xFF6B6157),
    val line: Color = Color(0xFFE0D4C1),
    val terra: Color = Color(0xFFC27650),
    val terraDeep: Color = Color(0xFFA65D3A),
    val deleteRed: Color = Color(0xFFA8432E),
    val sage: Color = Color(0xFF8EA488),
    val sageTint: Color = Color(0xFFC5D4BE),
    val sageSticker: Color = Color(0xFFDCE3D6),
    val apricot: Color = Color(0xFFF3E2D6),
    val blue: Color = Color(0xFF506B90),
    val blueTint: Color = Color(0xFFCCD6E3),
    val blueSticker: Color = Color(0xFFE3E7EC),
    val sun: Color = Color(0xFFE0B65C),
    val sunNote: Color = Color(0xFFF4EAD2),
    val sunSticker: Color = Color(0xFFF4EAD2),
    val itb: Color = Color(0xFF005AAB),
    val polaroid: Color = Color(0xFFFFFDF8),
    val tape: Color = Color(0x80D6A64C),
    val scrim: Color = Color(0x59281E14),
    val sheetHandle: Color = Color(0xFFCDBFAC),
    val skeleton: Color = Color(0xFFEAE1D1),
    val toastAction: Color = Color(0xFFEBD49A),
    val paperShade: Color = Color(0xFFE9E1D3),
    val faint: Color = Color(0xFFA99D8F),
    val graphPaper: Color = Color(0xFFF6F0E4),
    val graphLine: Color = Color(0x29506B90),
    val graphEdge: Color = Color(0x59506B90),
    val mapGround: Color = Color(0xFFEFE7D9),
    val cameraDark: Color = Color(0xFF231F1C),
    val shutterOffRing: Color = Color(0xFF9A8F84),
    val shutterOffCore: Color = Color(0xFFC9BEAF),
    val catTints: List<Color> = listOf(Color(0xFFD9DEE6), Color(0xFFDCE3D6), Color(0xFFEFD7C8), Color(0xFFF1E3C1)),
    // zone borders: a light tint per zone, edged in the darker ink of the same colour
    val zoneTints: List<Color> = listOf(Color(0xFFC9D8BC), Color(0xFFEDC9AE), Color(0xFFBCCADC), Color(0xFFEBD49A), Color(0xFFDDBFC8)),
    val zoneInks: List<Color> = listOf(Color(0xFF5E7552), Color(0xFF9A6244), Color(0xFF4C6283), Color(0xFF8F7430), Color(0xFF8A5D6A)),
)
