package com.example.loveandpositivity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.loveandpositivity.navigation.AppRoot
import com.example.loveandpositivity.ui.theme.LoveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LoveTheme { AppRoot() } }
    }
}
