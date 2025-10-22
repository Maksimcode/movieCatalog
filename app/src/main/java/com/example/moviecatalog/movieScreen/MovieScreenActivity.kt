package com.example.moviecatalog.movieScreen

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.moviecatalog.ui.MovieCatalogTheme

class MovieScreenActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent{
            MovieCatalogTheme {
                MovieScreen()
            }
        }
    }
}