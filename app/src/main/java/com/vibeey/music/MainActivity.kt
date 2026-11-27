package com.vibeey.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Obsidian = Color(0xFF09090B)
private val SoftWhite = Color(0xFFF5F5F5)
private val Muted = Color(0xFF85858D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.rgb(9, 9, 11)
        window.navigationBarColor = android.graphics.Color.rgb(9, 9, 11)

        setContent {
            VibeeyApp()
        }
    }
}

@Composable
fun VibeeyApp() {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Obsidian,
            surface = Color(0xFF151519),
            primary = SoftWhite,
            onBackground = SoftWhite,
            onSurface = SoftWhite
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Obsidian
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                Text(
                    text = "VIBEEY",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                    color = SoftWhite
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "FEEL THE SONG. SEE THE COLOURS.",
                    fontSize = 10.sp,
                    letterSpacing = 1.5.sp,
                    color = Muted
                )

                Spacer(Modifier.height(54.dp))

                Text(
                    text = "YOUR SOUND.",
                    fontSize = 13.sp,
                    color = Muted,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Your music,\nyour atmosphere.",
                    fontSize = 34.sp,
                    lineHeight = 41.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SoftWhite
                )

                Spacer(Modifier.height(28.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .background(
                            Color(0xFF191923),
                            RoundedCornerShape(24.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "MOODSYNC",
                        color = Color(0xFFB5A4FF),
                        letterSpacing = 5.sp,
                        fontSize = 13.sp
                    )
                }

                Spacer(Modifier.weight(1f))

                Text(
                    text = "HOME       LIBRARY       PLAYLISTS       SETTINGS",
                    color = Muted,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
