package com.budgetbuddy.android.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Typography = Typography(
	headlineMedium = TextStyle(
		fontFamily = FontFamily.Cursive,
		fontWeight = FontWeight.Bold,
		fontSize = 32.sp,
		lineHeight = 38.sp,
		letterSpacing = 0.1.sp,
	),
	headlineSmall = TextStyle(
		fontFamily = FontFamily.Serif,
		fontWeight = FontWeight.SemiBold,
		fontSize = 25.sp,
		lineHeight = 30.sp,
	),
	titleMedium = TextStyle(
		fontFamily = FontFamily.Serif,
		fontWeight = FontWeight.SemiBold,
		fontSize = 19.sp,
		lineHeight = 25.sp,
	),
	bodyLarge = TextStyle(
		fontFamily = FontFamily.SansSerif,
		fontWeight = FontWeight.Normal,
		fontSize = 16.sp,
		lineHeight = 24.sp,
	),
	labelLarge = TextStyle(
		fontFamily = FontFamily.SansSerif,
		fontWeight = FontWeight.Medium,
		fontSize = 14.sp,
		letterSpacing = 0.4.sp,
	),
)
