package com.example.movieapp.ui.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.example.movieapp.databinding.FragmentMovieDetailsBinding
import com.example.movieapp.model.CreditsResponse
import com.example.movieapp.model.MovieDetailsResponse
import com.example.movieapp.network.RetrofitInstance
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MovieDetailsFragment : Fragment() {
    private lateinit var binding: FragmentMovieDetailsBinding
    private var movieId: Int = -1


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        movieId = arguments?.getInt("movie_id") ?: -1
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentMovieDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        loadMovieDetails()
        loadActors()
        binding.imgBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun loadMovieDetails() {
        RetrofitInstance.api.getMovieDetails(movieId, "491df247222e1e29b94aac92510a4503")
            .enqueue(object : Callback<MovieDetailsResponse> {
                override fun onResponse(
                    call: Call<MovieDetailsResponse>,
                    response: Response<MovieDetailsResponse>
                ) {
                    val movie = response.body() ?: return

                    binding.tvTitle.text = movie.title
                    binding.tvRating.text = movie.vote_average.toString()
                    binding.tvRuntime.text = "${movie.runtime} min"
                    binding.tvGenres.text = movie.genres.joinToString(", ") { it.name }
                    binding.tvOverview.text = movie.overview

                    Glide.with(requireContext())
                        .load("https://image.tmdb.org/t/p/w500${movie.poster_path}")
                        .into(binding.imgPoster)

                }

                override fun onFailure(call: Call<MovieDetailsResponse?>, t: Throwable) {
                    t.printStackTrace()
                }
            })
    }

    private fun loadActors() {
        RetrofitInstance.api.getMovieCredits(movieId, "491df247222e1e29b94aac92510a4503")
            .enqueue(object : Callback<CreditsResponse> {
                override fun onResponse(
                    call: Call<CreditsResponse>,
                    response: Response<CreditsResponse>
                ) {
                    val actors = response.body()?.cast?.take(4)?.joinToString(", ") { it.name }

                    binding.tvActors.text = actors
                }

                override fun onFailure(call: Call<CreditsResponse>, t: Throwable) {
                    t.printStackTrace()
                }
            })

    }

}