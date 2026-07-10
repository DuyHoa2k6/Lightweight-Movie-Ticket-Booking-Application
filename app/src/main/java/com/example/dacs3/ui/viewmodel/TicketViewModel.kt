package com.example.dacs3.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacs3.data.model.Ticket
import com.example.dacs3.data.remote.RetrofitTicket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class TicketModel: ViewModel(){
    var listTicket by mutableStateOf<List<Ticket>>(emptyList())
    fun getTicket(idUser: Int){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val ticket = RetrofitTicket.instance.selectTicket("selectTicket", idUser)
                listTicket = ticket
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}