package com.example.moviecatalog.movieScreen

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.moviecatalog.movieScreen.MovieFragmentArgs
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.moviecatalog.MainActivity
import com.example.moviecatalog.network.AppContainer

class MovieFragment : Fragment() {

    private val args: MovieFragmentArgs by navArgs()
    private val movieId: String by lazy { args.movieId }

    private val appContainer: AppContainer
        get() = (requireActivity() as MainActivity).appContainer

    private val viewModel: MovieViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(MovieViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return MovieViewModel(movieId, appContainer.apiService, appContainer.tokenRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return ComposeView(requireContext()).apply {
            setContent {
                MovieScreen(
                    viewModel = viewModel,
                    onBackClick = { findNavController().popBackStack() }
                )
            }
        }
    }
}