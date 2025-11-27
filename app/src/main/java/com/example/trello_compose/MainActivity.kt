package com.example.trello_compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.trello_compose.data.util.Constants.SHARED_PREFERENCES_NAME
import com.example.trello_compose.presentation.navigation.NavGraph
import com.example.trello_compose.presentation.navigation.Route
import com.example.trello_compose.presentation.theme.TrelloComposeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrelloComposeTheme {
                val navController = rememberNavController()
                val token = getSharedPreferences(SHARED_PREFERENCES_NAME, MODE_PRIVATE).getString("token", "") ?: ""
                val startDestination = if(token.isEmpty()) Route.IntroScreen else Route.MainScreen(token)
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavGraph(navController, innerPadding, startDestination)
                }
            }
        }
    }
}



