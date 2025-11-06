package com.example.moviecatalog.mainScreen

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.moviecatalog.databinding.GalleryItemLayoutBinding
import kotlin.math.roundToInt
import android.graphics.drawable.GradientDrawable
import coil.load
import java.util.Locale
import com.example.moviecatalog.R

class GalleryAdapter(
    private val myDataset: MutableList<MovieElementModel>,
    private val onMovieClick: (String) -> Unit
) : RecyclerView.Adapter<GalleryAdapter.MovieViewHolder>() {

    class MovieViewHolder(
        val binding: GalleryItemLayoutBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: MovieElementModel, adapter: GalleryAdapter) {

            println("Poster URL for ${movie.name}: ${movie.poster}")

            binding.moviePoster.load(movie.poster) {
                crossfade(true)
            }

            binding.movieTitle.text = movie.name
            binding.movieYearCountry.text = "${movie.year} • ${movie.country ?: "Неизвестно"}"
            val genresString = movie.genres?.mapNotNull { it.name }?.joinToString(", ")
            binding.movieGenres.text = genresString

            binding.root.setOnClickListener {
                movie.id.let { adapter.onMovieClick(it) }
            }

            val rating = adapter.calculateAverageRating(movie.reviews)

            binding.movieRating.text = if (rating > 0.0) String.format(Locale.US, "%.1f", rating) else ""

            (binding.movieRating.background as? GradientDrawable)?.setColor(
                adapter.getRatingBackgroundColor(rating)
            )
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = GalleryItemLayoutBinding.inflate(inflater, parent, false)
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(myDataset[position], this)
    }

    override fun getItemCount(): Int {
        return myDataset.size
    }

    fun submitList(newMovies: List<MovieElementModel>) {
        myDataset.clear()
        myDataset.addAll(newMovies)
        notifyDataSetChanged()
    }

    private fun calculateAverageRating(reviews: List<ReviewShortModel>?): Double {
        val actualReviews = reviews ?: return 0.0
        if (actualReviews.isEmpty()) return 0.0

        val totalRating = actualReviews.sumOf { it.rating }
        val average = totalRating.toDouble() / actualReviews.size

        return (average * 10).roundToInt() / 10.0
    }

    private fun getRatingBackgroundColor(rating: Double): Int {
        val normalized = (rating / 10.0).toFloat().coerceIn(0f, 1f)
        val hue = normalized * 120f
        return Color.HSVToColor(floatArrayOf(hue, 0.8f, 0.9f))
    }
}