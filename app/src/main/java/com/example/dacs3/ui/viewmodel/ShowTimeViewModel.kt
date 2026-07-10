package com.example.dacs3.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacs3.data.model.showTime
import com.example.dacs3.data.remote.RetrofitShowTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ShowTimeViewModel: ViewModel(){
    var listShowTime by mutableStateOf<List<showTime>>(emptyList())

    fun getListShowTime(idCinema: Int, idMovies: Int, showDate: String){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val showTime = RetrofitShowTime.instant.selectShowTime("select", idCinema, idMovies, showDate)
                listShowTime = showTime
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }
}