package com.example.chess.view

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.R

@Composable
fun MenuScreen(onNavigateToGame: () -> Unit, onNavigateToSettings: () -> Unit) {
    val activity = LocalActivity.current

    WoodScreen {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Шахматы",
                fontSize = 46.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3E2712),
                modifier = Modifier.padding(bottom = 40.dp)
            )

            AssetButton(
                imageRes = R.drawable.btn_new_game,
                contentDescription = "New Game",
                onClick = onNavigateToGame
            )
            Spacer(modifier = Modifier.height(14.dp))
            AssetButton(
                imageRes = R.drawable.btn_settings,
                contentDescription = "Settings",
                onClick = onNavigateToSettings
            )
            Spacer(modifier = Modifier.height(14.dp))
            AssetButton(
                imageRes = R.drawable.btn_exit,
                contentDescription = "Exit",
                onClick = { activity?.finish() }
            )
        }
    }
}
