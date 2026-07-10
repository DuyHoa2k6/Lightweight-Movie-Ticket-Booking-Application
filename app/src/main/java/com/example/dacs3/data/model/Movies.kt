package com.example.dacs3.data.model

import com.google.gson.annotations.SerializedName

data class MovieEntity(
    private val idMovies: Int,
    private val title: String,
    private val posterPath: String,
    private val releaseDate: String,
    private val runtime: Int,
    private val genres: String,
    private val overview: String,
    private val trailer: String,
    private val releaseDates: String
){
    fun getIdMovies(): Int{
        return idMovies
    }
    fun getTitle(): String{
        return title
    }
    fun getPosterPath(): String{
        return posterPath
    }
    fun getReleaseDate(): String{
        return releaseDate
    }
    fun getRuntime(): Int{
        return runtime
    }
    fun getGenres(): String{
        return genres
    }
    fun getOverview(): String{
        return overview
    }
    fun getTrailer(): String{
        return trailer
    }
    fun getReleaseDates(): String{
        return releaseDates
    }
}

data class NameMovie(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("poster_path") val posterPath: String,
    @SerializedName("release_date") val releaseDate: String
)

data class MovieDetail(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("runtime") val runtime: Int,
    @SerializedName("overview") val overview: String,
    @SerializedName("poster_path") val posterPath: String,
    @SerializedName("release_date") val releaseDate: String,
    @SerializedName("genres") val genres: List<Genres>,
    @SerializedName("videos") val videoResponse: VideoResponse?,
    @SerializedName("release_dates") val releaseDates: ReleaseDatesResponse?
)

data class ListMovies(
    val results: List<NameMovie>
)
data class Genres(val name: String)

data class ReleaseDatesResponse(val results: List<ReleaseDatesResult>)

data class VideoResponse(
    @SerializedName("iso_3166_1") val countryCode: String,
    val results: List<VideoItem>
)

data class ReleaseDatesResult(val release_dates: List<ReleaseDatesItem>)

data class VideoItem(val key: String, val type: String)

data class ReleaseDatesItem(val certification: String)