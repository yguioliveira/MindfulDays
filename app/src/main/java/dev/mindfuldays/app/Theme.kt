package dev.mindfuldays.app

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color

private val light = lightColorScheme(primary=Color(0xff536d1c), onPrimary=Color.White,
    primaryContainer=Color(0xff8fa853), background=Color(0xfffbf9f5), surface=Color.White,
    onBackground=Color(0xff2c3e35), onSurface=Color(0xff2c3e35), onSurfaceVariant=Color(0xff5c6f64),
    outline=Color(0xff79867a), outlineVariant=Color(0xffe8dfd8), surfaceVariant=Color(0xffe8dfd8))
private val dark = darkColorScheme(primary=Color(0xffa8c673), onPrimary=Color(0xff15201a),
    primaryContainer=Color(0xff2e4239), background=Color(0xff15201a), surface=Color(0xff22322a),
    onBackground=Color(0xfff1efea), onSurface=Color(0xfff1efea), onSurfaceVariant=Color(0xffa3b5a8),
    outline=Color(0xff82988b), outlineVariant=Color(0xff3b5045), surfaceVariant=Color(0xff3b5045))
@Composable fun PracticeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) dark else light, content = content)
}
