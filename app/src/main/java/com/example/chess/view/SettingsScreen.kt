package com.example.chess.view

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.R

@Composable
fun SettingsScreen(onNavigateToGame: (Int) -> Unit, onNavigateBack: () -> Unit) {
    var selectedTime by remember { mutableIntStateOf(5) }

    WoodScreen {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Settings",
                fontSize = 40.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3E2712),
                modifier = Modifier.padding(bottom = 28.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                TimeChoice(3, R.drawable.btn_3min, selectedTime) { selectedTime = 3 }
                TimeChoice(5, R.drawable.btn_5min, selectedTime) { selectedTime = 5 }
                TimeChoice(10, R.drawable.btn_10min, selectedTime) { selectedTime = 10 }
            }

            Spacer(modifier = Modifier.height(28.dp))
            AssetButton(
                imageRes = R.drawable.btn_new_game,
                contentDescription = "Start Game",
                onClick = { onNavigateToGame(selectedTime) }
            )
            Spacer(modifier = Modifier.height(14.dp))
            AssetButton(
                imageRes = R.drawable.btn_back,
                contentDescription = "Back to Menu",
                onClick = onNavigateBack
            )
        }
    }
}

@Composable
private fun TimeChoice(
    minutes: Int,
    imageRes: Int,
    selectedTime: Int,
    onClick: () -> Unit
) {
    AssetButton(
        imageRes = imageRes,
        contentDescription = "$minutes min",
        onClick = onClick,
        modifier = if (selectedTime == minutes) {
            Modifier.border(3.dp, Color(0xFFFFE082), RoundedCornerShape(24.dp))
        } else {
            Modifier
        },
        width = 250.dp
    )
}
