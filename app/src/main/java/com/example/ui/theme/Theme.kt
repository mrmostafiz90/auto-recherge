package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SystemColorScheme = lightColorScheme(
    primary = SysTitleBlue,
    onPrimary = Color.White,
    primaryContainer = SysMainViewBlue,
    onPrimaryContainer = SysTextPrimary,
    secondary = SysCyanDeep,
    onSecondary = Color.White,
    secondaryContainer = SysPanelSurface,
    onSecondaryContainer = SysTextPrimary,
    background = SysBackground,
    onBackground = SysTextPrimary,
    surface = SysInputWhite,
    onSurface = SysTextPrimary,
    surfaceVariant = SysPanelSurface,
    onSurfaceVariant = SysTextHint,
    outline = SysBorder,
    error = SysStatusRed,
    onError = Color.White
)

private val SystemShapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(10.dp)
)

@Composable
fun AutoRechargeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SystemColorScheme,
        typography = AutoRechargeTypography,
        shapes = SystemShapes,
        content = content
    )
}
