package com.example.dacs3.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacs3.data.model.MovieEntity
import com.example.dacs3.data.remote.RetrofitMovie
import com.example.dacs3.data.remote.RetrofitTMDB
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class MoviesViewModel: ViewModel(){
    var movies by mutableStateOf<List<MovieEntity>>(emptyList())
    var detailmovie by mutableStateOf<MovieEntity?>(null)
    fun ListMovie(){
        viewModelScope.launch(Dispatchers.IO) {
            try{
                movies = RetrofitMovie.instance.getListMovie()
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }

    fun searchMovies(keyword: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                movies = if (keyword.isBlank()) {
                    RetrofitMovie.instance.getListMovie()
                } else {
                    RetrofitMovie.instance.searchMovies(keyword = keyword.trim())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun InsertMovie(){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitTMDB.instance.getMovieNow()

                response.results.forEach { movie ->
                    val detail = RetrofitTMDB.instance.getDetailMovies(movie.id)
                    val trailerKey = detail.videoResponse?.results?.firstOrNull { it.type == "Trailer" }?.key ?: ""
                    val releaseDates = detail.releaseDates?.results?.flatMap{it.release_dates}?.firstOrNull{it.certification.isNotEmpty()}?.certification ?: "NR"
                    val genresStr = detail.genres.joinToString("/") { it.name }

                    RetrofitMovie.instance.insertMovies(
                        idMovies = movie.id,
                        title = movie.title,
                        runtime = detail.runtime,
                        overview = detail.overview,
                        posterPath = movie.posterPath,
                        releaseDate = movie.releaseDate,
                        genres = genresStr,
                        trailer = trailerKey,
                        releaseDates = releaseDates
                    )
                }
                movies = RetrofitMovie.instance.getListMovie()
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }

    fun getDetailMovies(idMovie: Int){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val movie = RetrofitMovie.instance.getDetailMovie("detailMovie", idMovie)
                detailmovie = movie
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }
}