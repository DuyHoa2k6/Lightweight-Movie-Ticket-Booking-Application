package com.example.dacs3.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacs3.data.model.Cinema
import com.example.dacs3.data.model.Seat
import com.example.dacs3.data.model.Food
import com.example.dacs3.data.model.MyMovies
import com.example.dacs3.data.model.Order
import com.example.dacs3.data.model.OrdersFood
import com.example.dacs3.data.model.Ticket
import com.example.dacs3.data.remote.RetrofitCinema
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.dacs3.data.model.showTime
import com.example.dacs3.data.model.statusOrder
import com.example.dacs3.data.remote.RetrofitPromotion
import java.sql.Date
import java.sql.Time
import java.sql.Timestamp

class CinemaViewModel: ViewModel(){
    var Cinema by mutableStateOf<Cinema?>(null)
    var listSeatStatus by mutableStateOf<List<Seat>>(emptyList())
    var listSeatStatusNext by mutableStateOf<showTime?>(null)
    var listMyMovies by mutableStateOf<List<MyMovies>>(emptyList())
    var listSeats by mutableStateOf<List<Seat>>(emptyList())
    var listFood by mutableStateOf<List<Food>>(emptyList())

    var listTicKet  by mutableStateOf<List<statusOrder>>(emptyList())

    var listTicket by mutableStateOf<List<Ticket>>(emptyList())

    fun getCinema(city: String){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val cinema = RetrofitCinema.instance.selectCinemaByCity("selectCinemByCinema", city)
                Cinema = cinema
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }

    // CẬP NHẬT: Thêm sắp xếp theo số ghế (A1, A2, B1...)
    fun getListSeatStatus(idRoom: Int, idShowTime: Int, startTime: Time, showDate: Date){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val seat = RetrofitCinema.instance.selectSeat("selectSeatStatus", idRoom, idShowTime, startTime, showDate)
                listSeatStatus = seat.sortedBy { it.getSeatNumber() }
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }

    fun getListSeats(idRoom: Int){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val seats = RetrofitCinema.instance.selectSeats("selectSeats", idRoom)
                listSeats = seats
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }

    fun getListFood(){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val foods = RetrofitCinema.instance.selectFood("selectFood")
                listFood = foods
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }

    fun getMyMovie(idUser: Int, showDate: Date){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val myMovies = RetrofitCinema.instance.getMyMovies("getMyMovies", idUser, showDate)
                listMyMovies = myMovies
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }

    fun selectTicket(idUser: Int, showDate: Date){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val ticket = RetrofitCinema.instance.selectTicket("selectTicket", idUser, showDate)
                listTicket = ticket
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }

    fun insertTicket(idOrder: String, idUser: Int, title: String, totalPrice: Double, seatNumber: String, statusTicket: String, showTime: String, nameFood: String, totalPriceFood: Double, quantity: Int){
        viewModelScope.launch(Dispatchers.IO) {
            try{
                RetrofitCinema.instance.insertTicket(
                    "insertTicket",
                    idOrder,
                    idUser,
                    title,
                    totalPrice,
                    seatNumber,
                    statusTicket,
                    showTime,
                    nameFood,
                    totalPriceFood,
                    quantity)
            }catch(e: Exception){
                e.printStackTrace()
            }
        }
    }

    fun getStatusOrder(idUser: Int, showDate: Date) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val statusOrder = RetrofitCinema.instance.selectStatusOrders("selectStatusOrders", idUser, showDate)
                listTicKet = statusOrder
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteOrder(idOrder: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                RetrofitCinema.instance.deleteOrder("deleteOrder", idOrder)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getSeatStatusNext(idRoom: Int, showDate: Date, startTime: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val seat = RetrofitCinema.instance.selectSeatStatusNext(
                    "selectSeatStatusNext",
                    idRoom,
                    showDate,
                    startTime
                )
                listSeatStatusNext = seat
            } catch (e: Exception) {
            }
        }
    }
        fun completePayment(
            orders: List<Order>,
            ordersFood: List<OrdersFood>,
            promotion: Double,
            idPromotion: Int,
            idUser: Int,
            onSuccess: () -> Unit
        ) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    var mainOrderId = 0
                    if(promotion != 0.0){
                        orders.forEachIndexed { index, order ->
                            val generatedId = RetrofitCinema.instance.insertOrder(
                                action = "insertOrder",
                                idShowTime = order.getIDShowTime(),
                                idUser = order.getIDUser(),
                                idSeat = order.getIDSeat(),
                                price =order.getPrice() - (order.getPrice()*promotion),
                                orderTime = order.getOrderTime().toString()
                            )
                            if (index == 0) mainOrderId = generatedId
                        }
                        updateUserPromotion(idUser, idPromotion)
                        if (mainOrderId != 0 && ordersFood.isNotEmpty()) {
                            for (food in ordersFood) {
                                RetrofitCinema.instance.insertOrderFood(
                                    action = "insertOrderFood",
                                    idOrder = mainOrderId,
                                    idFood = food.getIDFood(),
                                    priceOrderFood = food.getPriceOrderFood() - (food.getPriceOrderFood()*promotion),
                                    orderTimeFood = food.getOrderTimeFood().toString(),
                                    quantity = food.getQuantity()
                                )
                                RetrofitCinema.instance.updateQuantity(
                                    action = "updateQuantity",
                                    idFood = food.getIDFood(),
                                    quantity = food.getQuantity()
                                )
                            }
                        }
                    }else{
                        orders.forEachIndexed { index, order ->
                            val generatedId = RetrofitCinema.instance.insertOrder(
                                action = "insertOrder",
                                idShowTime = order.getIDShowTime(),
                                idUser = order.getIDUser(),
                                idSeat = order.getIDSeat(),
                                price = order.getPrice(),
                                orderTime = order.getOrderTime().toString()
                            )
                            if (index == 0) mainOrderId = generatedId
                        }
                        updateUserPromotion(idUser, idPromotion)
                        if (mainOrderId != 0 && ordersFood.isNotEmpty()) {
                            for (food in ordersFood) {
                                RetrofitCinema.instance.insertOrderFood(
                                    action = "insertOrderFood",
                                    idOrder = mainOrderId,
                                    idFood = food.getIDFood(),
                                    priceOrderFood = food.getPriceOrderFood(),
                                    orderTimeFood = food.getOrderTimeFood().toString(),
                                    quantity = food.getQuantity()
                                )
                                RetrofitCinema.instance.updateQuantity(
                                    action = "updateQuantity",
                                    idFood = food.getIDFood(),
                                    quantity = food.getQuantity()
                                )
                            }
                        }
                    }
                    withContext(Dispatchers.Main) {
                        onSuccess()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

    fun updateUserPromotion(idUser: Int, idPromotion: Int){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                RetrofitPromotion.instance.updateUserPromotion(idUser = idUser, idPromotion = idPromotion)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
