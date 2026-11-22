package com.example.rescueomar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.rescueomar.ui.navigation.NavGraph
import com.example.rescueomar.ui.theme.RescueOmarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as RescueApplication

        setContent {
            RescueOmarTheme {
                val navController = rememberNavController()
                NavGraph(
                    navController = navController,
                    app = app
                )
            }
        }
    }
}