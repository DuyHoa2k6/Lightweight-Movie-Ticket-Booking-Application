package com.example.dacs3.data.model

import java.sql.Date
import java.sql.Time
import java.sql.Timestamp

data class Cinema(
    private val idCinema: Int = 0,
    private val addressCinema: String,
    private val nameCinema: String,
    private val city: String,
    private val emailCinema: String,
    private val phoneNumberCinema: String,
    private val openingHours: String
){
    fun getIDCinema(): Int{
        return idCinema
    }
    fun getAddressCinema(): String{
        return addressCinema
    }
    fun getNameCinema(): String{
        return nameCinema
    }
    fun getCity(): String{
        return city
    }
    fun getEmailCinema(): String{
        return emailCinema
    }
    fun getPhoneNumberCinema(): String{
        return phoneNumberCinema
    }
    fun getOpeningHours(): String{
        return openingHours
    }
}

data class showTime(
    private val idShowTime: Int = 0,
    private val idCinema: Int,
    private val idRoom: Int,
    private val idMovies: Int,
    private val showDate: Date,
    private val showTime: String,
    private val startTime: Time,
    private val endTime: Time
){
    fun getStartTime(): Time{
        return startTime
    }
    fun getEndTime(): Time{
        return endTime
    }
    fun getIDShowTime(): Int{
        return idShowTime
    }
    fun getIDRoom(): Int{
        return idRoom
    }
    fun getIDMovies(): Int{
        return idMovies
    }
    fun getShowDate(): Date{
        return showDate
    }
    fun getShowTime(): String{
        return showTime
    }
    fun getIDCinema(): Int{
        return idCinema
    }
}

data class Seat(
    private val idSeat: Int = 0,
    private val idRoom: Int,
    private val seatNumber: String,
    private val seatType: String,
    private val seatStatus: String
){
    fun getIDSeat(): Int{
        return idSeat
    }
    fun getIDRoom(): Int{
        return idRoom
    }
    fun getSeatNumber(): String{
        return seatNumber
    }
    fun getSeatType(): String{
        return seatType
    }
    fun getSeatStatus(): String{
        return seatStatus
    }
}

data class Order(
    private val idOrder: Int = 0,
    private val idShowTime: Int,
    private val idUser: Int,
    private val idSeat: Int,
    private val price: Double,
    private val orderTime: Timestamp
){
    fun getIDOrder(): Int{
        return idOrder
    }
    fun getIDShowTime(): Int{
        return idShowTime
    }
    fun getIDUser(): Int{
        return idUser
    }
    fun getIDSeat(): Int{
        return idSeat
    }
    fun getPrice(): Double{
        return price
    }
    fun getOrderTime(): Timestamp{
        return orderTime
    }
}

data class Food(
    private val idFood: Int = 0,
    private val nameFood: String,
    private val priceFood: Double,
    private val imageUrl: String,
    private val quantity: Int
){
    fun getIDFood(): Int{
        return idFood
    }
    fun getNameFood(): String{
        return nameFood
    }
    fun getPrice(): Double{
        return priceFood
    }
    fun getImageUrl(): String{
        return imageUrl
    }
    fun getQuantity(): Int{
        return quantity
    }
}

data class OrdersFood(
    private val idOrderFood: Int = 0,
    private val idOrder: Int,
    private val idFood: Int,
    private val priceOrderFood: Double,
    private val orderTimeFood: Timestamp,
    private val quantity: Int,
    private val statusOrders: String,
){
    fun getStatusOrders(): String{
        return statusOrders
    }
    fun getIDOrderFood(): Int{
        return idOrderFood
    }
    fun getIDOrder(): Int{
        return idOrder
    }
    fun getIDFood(): Int{
        return idFood
    }
    fun getPriceOrderFood(): Double{
        return priceOrderFood
    }
    fun getOrderTimeFood(): Timestamp{
        return orderTimeFood
    }
    fun getQuantity(): Int{
        return quantity
    }
}

data class MyMovies(
    private val idShowTime: Int,
    private val title: String,
    private val posterPath: String,
    private val runtime: Int,
    private val showDate: Date,
    private val hallNumber: String
){
    fun getIDShowTime(): Int{
        return idShowTime
    }
    fun getTitle(): String{
        return title
    }
    fun getPosterPath(): String{
        return posterPath
    }
    fun getRuntime(): Int{
        return runtime
    }
    fun getShowDate(): Date{
        return showDate
    }
    fun getHallNumber(): String{
        return hallNumber
    }
}

data class statusOrder(
    private val idOrder: String,
    private val title: String,
    private val orderTime: Timestamp,
    private val totalPrice: Double,
    private val seatNumber: String,
    private val statusOrders: String
){
    fun getIDOrder(): String{
        return idOrder
    }
    fun getTitle(): String{
        return title
    }
    fun getOrderTime(): Timestamp{
        return orderTime
    }
    fun getTotalPrice(): Double{
        return totalPrice
    }
    fun getSeatNumber(): String{
        return seatNumber
    }
    fun getStatusOrder(): Boolean{
        return statusOrders == "Đã xác nhận"
    }
    fun getStatusOrders(): String{
        return statusOrders
    }
}
data class Ticket(
    private val idTicket: Int = 0,
    private val idOrder: String,
    private val idUser: Int,
    private val title: String,
    private val nameRoom: String,
    private val ticketTime: Timestamp,
    private val totalPrice: Double,
    private val seatNumber: String,
    private val showTime: String,
    private val statusTicket: String,
    private val nameFood: String,
    private val totalPriceFood: Double,
    private val quantity: Int
){
    fun getIDTicket(): Int{
        return idTicket
    }
    fun getNameRoom(): String{
        return nameRoom
    }
    fun getTicketTime(): Timestamp{
        return ticketTime
    }
    fun getIDOrder(): String{
        return idOrder
    }
    fun getIDUser(): Int{
        return idUser
    }
    fun getTitle(): String{
        return title
    }
    fun getTotalPrice(): Double{
        return totalPrice
    }
    fun getSeatNumber(): String{
        return seatNumber
    }
    fun getStatusTicket(): String{
        return statusTicket
    }
    fun getShowTime(): String{
        return showTime
    }
    fun getNameFood(): String{
        return nameFood
    }
    fun getTotalPriceFood(): Double{
        return totalPriceFood
    }
    fun getQuantity(): Int{
        return quantity
    }
}

data class Promotion(
    private val idPromotion: Int = 0,
    private val title: String,
    private val description: String,
    private val discountValue: Double,
    private val startDate: Date,
    private val expiryDate: Date,
    private val imageUrl: String,
) {
    fun getIDPromotion() = idPromotion
    fun getTitle() = title
    fun getDescription() = description
    fun getDiscountValue() = discountValue
    fun getExpiryDate() = expiryDate
    fun getImageUrl() = imageUrl

    fun startDate() = startDate
}


data class UserPromotion(
    private val idPromotion: Int = 0,
    private val title: String,
    private val descriptions: String,
    private val discountValue: Double
) {
    fun getTitle() = title
    fun getIDPromotion() = idPromotion
    fun getDescription() = descriptions
    fun getDiscountValue() = discountValue
}