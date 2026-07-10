package com.example.dacs3.data.remote

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.sql.Time
import java.text.SimpleDateFormat
import java.util.Locale

private val commonGson: Gson = GsonBuilder()
    .setLenient()
    .setDateFormat("yyyy-MM-dd HH:mm:ss")
    .registerTypeAdapter(Time::class.java, JsonDeserializer { json, _, _ ->
        val timeStr = json.asString
        try {
            val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            Time(sdf.parse(timeStr).time)
        } catch (e: Exception) {
            null
        }
    })
    .create()

object RetrofitTMDB {
    private const val BASE_URL = "https://api.themoviedb.org/3/"
    val instance: MovieApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MovieApiService::class.java)
    }
}

object RetrofitMovie {
    private const val BASE_URL = "http://10.0.2.2:8080/"
    val instance: SQLApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(commonGson))
            .build()
            .create(SQLApiService::class.java)
    }
}

object RetrofitComment {
    private const val BASE_URL = "http://10.0.2.2:8080/"
    val instance: CommentAPI by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(commonGson))
            .build()
            .create(CommentAPI::class.java)
    }
}

object RetrofitShowTime {
    private const val BASE_URL = "http://10.0.2.2:8080/"
    val instant: ShowTimeAPI by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(commonGson))
            .build()
            .create(ShowTimeAPI::class.java)
    }
}

object RetrofitCinema {
    private const val BASE_URL = "http://10.0.2.2:8080/"
    val instance: CinemaAPI by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(commonGson))
            .build()
            .create(CinemaAPI::class.java)
    }
}

object RetrofitPromotion {
    private const val BASE_URL = "http://10.0.2.2:8080/"
    val instance: PromotionAPI by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(commonGson))
            .build()
            .create(PromotionAPI::class.java)
    }
}

object RetrofitTicket{
    private const val BASE_URL = "http://10.0.2.2:8080/"
    val instance: Ticket by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(commonGson))
            .build()
            .create(Ticket::class.java)
    }
}

object RetrofitUser{
    private const val BASE_URL = "http://10.0.2.2:8080/"
    val instance: UserAPI by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create(commonGson))
            .build()
            .create(UserAPI::class.java)
    }
}