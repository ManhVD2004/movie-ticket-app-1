package com.example.a08_04

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.a08_04.databinding.ItemMovieBinding

class MovieAdapter(
    private var movies: List<Movie>,
    private val onBookClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    class MovieViewHolder(val binding: ItemMovieBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemMovieBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        holder.binding.apply {
            tvTitle.text = movie.title
            tvGenre.text = movie.genre
            tvDuration.text = "${movie.duration} mins"
            // Normally use Glide/Coil here for ivPoster
            // Glide.with(root.context).load(movie.posterUrl).into(ivPoster)
            
            btnBook.setOnClickListener { onBookClick(movie) }
        }
    }

    override fun getItemCount() = movies.size

    fun updateMovies(newMovies: List<Movie>) {
        movies = newMovies
        notifyDataSetChanged()
    }
}