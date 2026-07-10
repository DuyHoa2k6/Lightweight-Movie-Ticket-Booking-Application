package com.example.dacs3.data.remote

import com.example.dacs3.data.model.*
import com.example.dacs3.data.model.Ticket
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.POST
import java.sql.Date
import java.sql.Time

interface MovieApiService{

    @GET("movie/now_playing")
    suspend fun getMovieNow(
        @Query("api_key") apiKey: String = "a95e357d0340d69e30d47b1c63df4fcd",
        @Query("language") language: String = "vi-VN"
    ): ListMovies

    @GET("movie/{movie_id}")
    suspend fun getDetailMovies(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String = "a95e357d0340d69e30d47b1c63df4fcd",
        @Query("append_to_response") append: String = "videos,release_dates",
        @Query("language") language: String = "vi-VN"
    ): MovieDetail

}


interface SQLApiService{

    @FormUrlEncoded
    @POST("dacs3/movies.php")
    suspend fun getListMovie(
        @Field("action") action: String = "select",
    ): List<MovieEntity>

    @FormUrlEncoded
    @POST("dacs3/movies.php")
    suspend fun insertMovies(
        @Field("action") action: String = "insert",
        @Field("idMovies") idMovies: Int,
        @Field("title") title: String,
        @Field("runtime") runtime: Int,
        @Field("overview") overview: String,
        @Field("posterPath") posterPath: String,
        @Field("releaseDate") releaseDate: String,
        @Field("genres") genres: String,
        @Field("trailer") trailer: String,
        @Field("releaseDates") releaseDates: String
    )

    @FormUrlEncoded
    @POST("dacs3/movies.php")
    suspend fun getDetailMovie(
        @Field("action") action: String,
        @Field("idMovies") idMovies: Int
    ): MovieEntity

    @FormUrlEncoded
    @POST("dacs3/movies.php")
    suspend fun searchMovies(
        @Field("action") action: String = "search",
        @Field("keyword") keyword: String
    ): List<MovieEntity>
}

interface CommentAPI {
    @FormUrlEncoded
    @POST("dacs3/comment.php")
    suspend fun selectCommentByIdMovie(
        @Field("action") action: String,
        @Field("idMovies") idMovies: Int
    ): List<CommentMovie>

    @FormUrlEncoded
    @POST("dacs3/comment.php")
    suspend fun insertComment(
        @Field("action") action: String = "insert",
        @Field("idMovies") idMovies: Int,
        @Field("idUser") idUser: Int,
        @Field("content") content: String,
        @Field("rating") rating: Double,
        @Field("commentDate") commentDate: String
    )

    @FormUrlEncoded
    @POST("dacs3/comment.php")
    suspend fun insertCommentReplies(
        @Field("action") action: String = "insertCommentReply",
        @Field("idComment") idComment: Int,
        @Field("idUser") idUser: Int,
        @Field("contentReplies") content: String,
        @Field("releaseDateCR") releaseDateCR: String
    )

    @FormUrlEncoded
    @POST("dacs3/comment.php")
    suspend fun getCommentReliesByID(
        @Field("action") action: String = "selectCommentReply",
        @Field("idComment") idComment:  Int
    ):List<CommentReplies>

    @FormUrlEncoded
    @POST("dacs3/comment.php")
    suspend fun selectCommentByIdUser(
        @Field("action") action: String = "getCommentByIdUser",
        @Field("idUser") idUser: Int
    ): List<CommentMovieByIDUser>
}

interface ShowTimeAPI {
    @FormUrlEncoded
    @POST("dacs3/showtime.php")
    suspend fun selectShowTime(
        @Field("action") action: String,
        @Field("idCinema") idCinema: Int,
        @Field("idMovies") idMovies: Int,
        @Field("showDate") showDate: String
    ): List<showTime>
}

interface CinemaAPI {
    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun selectCinema(
        @Field("action") action: String,
        @Field("addressCinema") addressCinema: String,
        @Field("nameCinema") nameCinema: String,
        @Field("city") city: String
    ): Cinema

    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun selectCinemaByCity(
        @Field("action") action: String,
        @Field("city") city: String
    ): Cinema

    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun selectSeat(
        @Field("action") action: String,
        @Field("idRoom") idRoom: Int,
        @Field("idShowTime") idShowTime: Int,
        @Field("startTimes") startTime: Time,
        @Field("showDate") showDate: Date
    ): List<Seat>

    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun selectSeats(
        @Field("action") action: String,
        @Field("idRoom") idRoom: Int,
    ): List<Seat>

    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun selectOrder(
        @Field("action") action: String,
        @Field("idShowTime") idShowTime: Int,
        @Field("idUser") idUser: Int
    ): List<Order>

    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun selectFood(
        @Field("action") action: String,
    ): List<Food>

    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun insertOrder(
        @Field("action") action: String,
        @Field("idShowTime") idShowTime: Int,
        @Field("idUser") idUser: Int,
        @Field("idSeat") idSeat: Int,
        @Field("price") price: Double,
        @Field("orderTime") orderTime: String
    ): Int

    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun insertOrderFood(
        @Field("action") action: String,
        @Field("idOrder") idOrder: Int,
        @Field("idFood") idFood: Int,
        @Field("priceOrderFood") priceOrderFood: Double,
        @Field("orderTimeFood") orderTimeFood: String,
        @Field("quantity") quantity: Int
    )

    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun selectOrder(
        @Field("action") action: String,
        @Field("idShowTime") idShowTime: Int,
        @Field("idUser") idUser: Int,
        @Field("idSeat") idSeat: Int
    ): Order

    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun selectSeatStatusNext(
        @Field("action") action: String,
        @Field("idRoom") idRoom: Int,
        @Field("showDate") ShowDate: Date,
        @Field("startTime") startTime: String
    ): showTime

    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun updateQuantity(
        @Field("action") action: String,
        @Field("idFood") idFood: Int,
        @Field("quantity") quantity: Int
    )
    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun getMyMovies(
        @Field("action") action: String,
        @Field("idUser") idUser: Int,
        @Field("showDate") showDate: Date
    ): List<MyMovies>

    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun getTicket(
        @Field("action") action: String,
        @Field("idUser") idUser: Int
    ): List<Ticket>
    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun insertTicket(
        @Field("action") action: String,
        @Field("idOrder") idOrder: String,
        @Field("idUser") idUser: Int,
        @Field("title") title: String,
        @Field("totalPrice") totalPrice: Double,
        @Field("seatNumber") seatNumber: String,
        @Field("statusTicket") statusTicket: String,
        @Field("showTime") showTime: String,
        @Field("nameFood") nameFood: String,
        @Field("totalPriceFood") totalPriceFood: Double,
        @Field("quantity") quantity: Int
    )

    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun selectTicket(
        @Field("action") action: String,
        @Field("idUser") idUser: Int,
        @Field("showDate") showDate: Date
    ): List<Ticket>

    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun selectStatusOrders(
        @Field("action") action: String,
        @Field("idUser") idUser: Int,
        @Field("showDate") showDate: Date
    ): List<statusOrder>

    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun deleteOrder(
        @Field("action") action: String,
        @Field("idOrder") idOrder: Int
    )
}

interface PromotionAPI {
    @FormUrlEncoded
    @POST("dacs3/promotion.php")
    suspend fun getPromotions(
        @Field("action") action: String = "selectPromotion",
    ): List<Promotion>

    @FormUrlEncoded
    @POST("dacs3/promotion.php")
    suspend fun collectPromotion(
        @Field("action") action: String = "collect",
        @Field("idUser") idUser: Int,
        @Field("idPromotion") idPromotion: Int
    )

    @FormUrlEncoded
    @POST("dacs3/promotion.php")
    suspend fun insertUserPromotion(
        @Field("action") action: String = "insertUserPromotion",
        @Field("idUser") idUser: Int,
        @Field("idPromotion") idPromotion: Int,
    )

    @FormUrlEncoded
    @POST("dacs3/promotion.php")
    suspend fun check(
        @Field("action") action: String = "check",
        @Field("idUser") idUser: Int,
        @Field("idPromotion") idPromotion: Int,
    ): List<Promotion>

    @FormUrlEncoded
    @POST("dacs3/promotion.php")
    suspend fun selectUserPromotion(
        @Field("action") action: String = "selectUserPromotion",
        @Field("idUser") idUser: Int,
    ): List<UserPromotion>

    @FormUrlEncoded
    @POST("dacs3/promotion.php")
    suspend fun updateUserPromotion(
        @Field("action") action: String = "updateUserPromotion",
        @Field("idUser") idUser: Int,
        @Field("idPromotion") idPromotion: Int,
    )

}

interface Ticket{
    @FormUrlEncoded
    @POST("dacs3/cinema.php")
    suspend fun selectTicket(
        @Field("action") action: String = "selectTicket",
        @Field("idUser") idUser: Int,
    ):List<Ticket>

}



interface UserAPI{
    @FormUrlEncoded
    @POST("dacs3/user.php")
    suspend fun selectUser(
        @Field("action") action: String = "selectUser",
        @Field("email") email: String,
        @Field("password") password: String
    ): Users?

    @FormUrlEncoded
    @POST("dacs3/user.php")
    suspend fun insertUser(
        @Field("action") action: String = "insertUser",
        @Field("email") email: String,
        @Field("password") password: String,
        @Field("fullName") fullName: String,
        @Field("phoneNumber") phoneNumber: String,
        @Field("address") address: String
    )

    @FormUrlEncoded
    @POST("dacs3/user.php")
    suspend fun selectUserById(
        @Field("action") action: String = "selectUserById",
        @Field("idUser") idUser: Int
    ): Users?
}