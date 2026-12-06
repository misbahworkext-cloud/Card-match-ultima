package com.ultima.matchcard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ultima.matchcard.core.designsystem.UltimaTheme
import com.ultima.matchcard.navigation.UltimaNavGraph

/**
 * The single Activity of the game. Everything you see is Compose UI
 * drawn inside this one window; screens swap via the navigation graph.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UltimaTheme {
                UltimaNavGraph()
            }
        }
    }
}
