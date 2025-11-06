package com.example.moviecatalog.mainScreen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.moviecatalog.MainActivity
import com.example.moviecatalog.R
import com.example.moviecatalog.databinding.FragmentMainBinding
import com.example.moviecatalog.network.AppContainer


class MainFragment : Fragment() {

    private lateinit var binding: FragmentMainBinding

    private val appContainer: AppContainer
        get() = (requireActivity() as MainActivity).appContainer

    private val viewModel: MainViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")

                    return MainViewModel(appContainer.apiService, appContainer.tokenRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }

    private lateinit var galleryAdapter: GalleryAdapter
    private lateinit var galleryLayoutManager: LinearLayoutManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentMainBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupGalleryRecyclerView()
        observeViewModel()
    }

    private fun setupGalleryRecyclerView() {

        galleryLayoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)

        galleryAdapter = GalleryAdapter(
            myDataset = mutableListOf(),
            onMovieClick = { movieId ->
                println("Clicked on movie ID: $movieId")
            }
        )

        binding.galleryRecyclerView.apply {
            setHasFixedSize(true)
            layoutManager = galleryLayoutManager
            adapter = galleryAdapter

            addOnScrollListener(paginationScrollListener)
        }
    }

    private fun observeViewModel() {
        viewModel.promotedMovie.observe(viewLifecycleOwner) { movie ->
            movie?.poster?.let { posterUrl ->
                binding.mainImageView.load(posterUrl) {
                    crossfade(true)
                }
            }
        }

        viewModel.galleryMovies.observe(viewLifecycleOwner) { movies ->
            galleryAdapter.submitList(movies)

            binding.mainImageView.visibility = if (movies.isEmpty()) View.GONE else View.VISIBLE
        }

//        viewModel.favoriteMovies.observe(viewLifecycleOwner) { favorites ->
//            binding.favoriteHeader.visibility = if (favorites.isEmpty()) View.GONE else View.VISIBLE
//        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
        }
    }



    private val paginationScrollListener = object : RecyclerView.OnScrollListener() {
        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            super.onScrolled(recyclerView, dx, dy)

            if (dy > 0) {
                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                val isLoading = viewModel.loading.value ?: false

                if (!isLoading && !viewModel.isLastPage) {
                    val threshold = 5
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount - threshold
                        && firstVisibleItemPosition >= 0) {

                        viewModel.loadNextPage()
                    }
                }
            }
        }
    }
}