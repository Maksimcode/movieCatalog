package com.example.moviecatalog.movieScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun MovieScreen() {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color(0xFF150D0B))
    ) {
        Text(text = "Тут пока ничего нет")
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF150D0B)
@Composable
private fun MovieScreenPreview() {
    MovieScreen()
}
