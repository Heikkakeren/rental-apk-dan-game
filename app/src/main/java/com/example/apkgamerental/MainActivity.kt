package com.example.apkgamerental

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.apkgamerental.ui.navigation.AppNavigation
import com.example.apkgamerental.ui.theme.ApkGameRentalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApkGameRentalTheme {
                AppNavigation()
            }
        }
    }
}