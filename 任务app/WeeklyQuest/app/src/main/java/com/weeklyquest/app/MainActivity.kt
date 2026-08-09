package com.weeklyquest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.weeklyquest.app.ui.home.HomeScreen
import com.weeklyquest.app.ui.home.HomeViewModel
import com.weeklyquest.app.ui.theme.WeeklyQuestTheme

class MainActivity : ComponentActivity() {

    private val viewModel: HomeViewModel by viewModels {
        val container = (application as WeeklyQuestApp).container
        HomeViewModel.factory(container.repository, container.prefs)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeeklyQuestTheme {
                HomeScreen(viewModel = viewModel)
            }
        }
    }
}
