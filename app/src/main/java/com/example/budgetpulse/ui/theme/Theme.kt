package com.example.budgetpulse.ui.theme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
private val Dark = darkColorScheme(primary=Color(0xFF08786E), secondary=Color(0xFF4BDBC5), background=Color(0xFF0C1414), surface=Color(0xFF172222), surfaceVariant=Color(0xFF1D2B2A), onSurface=Color(0xFFF5F9F8), onBackground=Color(0xFFF5F9F8), onSurfaceVariant=Color(0xFFA5B7B4), outline=Color(0xFF30413E), error=Color(0xFFFF9D99))
private val Light = lightColorScheme(primary=Color(0xFF08786E), secondary=Color(0xFF006B5C), background=Color(0xFFF0F8F4), surface=Color.White, surfaceVariant=Color(0xFFE1EEE8), onSurface=Color(0xFF172C2A), onBackground=Color(0xFF172C2A), onSurfaceVariant=Color(0xFF4A625B), outline=Color(0xFF748B82), error=Color(0xFFB3261E))
@Composable
fun BudgetPulseTheme(darkTheme: Boolean = isSystemInDarkTheme(), dynamicColor: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme=if(darkTheme) Dark else Light, typography=Typography, content=content)
}
