package com.example.movieapp.ui.fragment

import android.os.Bundle
import android.os.Looper
import android.os.Handler
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.movieapp.databinding.FragmentMoviesListBinding
import com.example.movieapp.model.Category
import com.example.movieapp.model.MoviesResponse
import com.example.movieapp.network.RetrofitInstance
import com.example.movieapp.ui.adapter.CategoryAdapter
import com.example.movieapp.ui.adapter.MoviesAdapter
import com.example.movieapp.ui.adapter.PopularMoviesAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import android.text.Editable
import android.text.TextWatcher
import com.example.movieapp.R

class MoviesListFragment : Fragment() {

    private lateinit var binding: FragmentMoviesListBinding
    private val sliderHandler = Handler(Looper.getMainLooper())
    private var currentPage = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentMoviesListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerViews()
        setupCategories()
        loadMovies()

        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString()
                if (query.isEmpty()) {
                    binding.recyclerAllMovies.layoutManager = LinearLayoutManager(
                        requireContext(),
                        LinearLayoutManager.HORIZONTAL,
                        false
                    )

                    binding.viewPagerPopular.visibility = View.VISIBLE
                    binding.recyclerCategories.visibility = View.VISIBLE
                    binding.tvPopular.visibility = View.VISIBLE
                    binding.tvCategories.visibility = View.VISIBLE
                    loadMovies()
                } else {
                    searchMovies(query)
                }
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })

    }

    private fun searchMovies(query: String) {
        RetrofitInstance.api.searchMovies("491df247222e1e29b94aac92510a4503", query)
            .enqueue(object : Callback<MoviesResponse> {
                override fun onResponse(
                    call: Call<MoviesResponse>,
                    response: Response<MoviesResponse>
                ) {
                    if (response.isSuccessful) {
                        val movies = response.body()?.results ?: emptyList()

                        binding.recyclerAllMovies.layoutManager = LinearLayoutManager(requireContext(),
                            LinearLayoutManager.HORIZONTAL,false)

                        binding.recyclerAllMovies.adapter = MoviesAdapter(movies) { movie -> openMovieDetails(movie.id)}

                        binding.viewPagerPopular.visibility = View.GONE
                        binding.recyclerCategories.visibility = View.GONE
                        binding.tvPopular.visibility = View.GONE
                        binding.tvCategories.visibility = View.GONE
                    }
                }

                override fun onFailure(call: Call<MoviesResponse>, t: Throwable) {
                    t.printStackTrace()
                }
            })
    }

    private fun setupRecyclerViews() {
        binding.recyclerCategories.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        binding.recyclerAllMovies.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
    }

    private fun startAutoScroll(){
        sliderHandler.postDelayed(object : Runnable {
            override fun run() {
                val adapter = binding.viewPagerPopular.adapter ?:return
                currentPage = (currentPage + 1) % adapter.itemCount
                binding.viewPagerPopular.setCurrentItem(currentPage,true)
                sliderHandler.postDelayed(this,5000)
            }

        }, 5000)
    }
    private fun setupCategories() {
        val categories = listOf(
            Category(80, "Crime"),
            Category(18, "Drama"),
            Category(28, "Action"),
            Category(35, "Comedy"),
            Category(36, "History"),
            Category(99, "Documentary")
        )
        binding.recyclerCategories.adapter = CategoryAdapter(categories) { category -> loadMoviesByCategory(category.id)}
    }

    private fun loadMovies() {

        RetrofitInstance.api.getPopularMovies("491df247222e1e29b94aac92510a4503")
            .enqueue(object : Callback<MoviesResponse> {

                override fun onResponse(
                    call: Call<MoviesResponse>,
                    response: Response<MoviesResponse>
                ) {
                    if (response.isSuccessful) {
                        val movies = response.body()?.results ?: emptyList()

                        binding.viewPagerPopular.adapter = PopularMoviesAdapter(movies.take(5)) {movie -> openMovieDetails(movie.id)}

                        binding.recyclerAllMovies.adapter = MoviesAdapter(movies) { movie -> openMovieDetails(movie.id)}

                        startAutoScroll()
                    }
                }

                override fun onFailure(call: Call<MoviesResponse>, t: Throwable) {
                    t.printStackTrace()
                }
            })
    }

    private fun loadMoviesByCategory(genreId: Int){
        RetrofitInstance.api.getMoviesByGenre("491df247222e1e29b94aac92510a4503",genreId)
            .enqueue(object : Callback<MoviesResponse>{
                override fun onResponse(call: Call<MoviesResponse>, response: Response<MoviesResponse?>) {
                    if(response.isSuccessful){
                        val movies = response.body()?.results ?: emptyList()

                        binding.recyclerAllMovies.adapter = MoviesAdapter(movies) {movie -> openMovieDetails(movie.id)}
                    }

                    binding.viewPagerPopular.visibility = View.GONE
                    binding.recyclerCategories.visibility = View.GONE
                    binding.tvPopular.visibility = View.GONE
                    binding.tvCategories.visibility = View.GONE

                }


                override fun onFailure(call: Call<MoviesResponse?>, t: Throwable) {
                    t.printStackTrace()
                }
            })
    }

    private fun openMovieDetails(movieId: Int){
        val bundle = Bundle().apply {
            putInt("movie_id",movieId)
        }

        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, MovieDetailsFragment().apply {
                arguments = bundle
            })
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        sliderHandler.removeCallbacksAndMessages(null)
    }

}
