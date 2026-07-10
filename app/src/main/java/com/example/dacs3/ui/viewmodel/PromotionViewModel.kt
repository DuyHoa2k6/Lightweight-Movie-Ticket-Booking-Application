package com.example.dacs3.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacs3.data.model.Promotion
import com.example.dacs3.data.model.UserPromotion
import com.example.dacs3.data.remote.RetrofitPromotion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.sql.Timestamp

class PromotionViewModel : ViewModel() {
    var listPromotions by mutableStateOf<List<Promotion>>(emptyList())
    var listUserPromotion by mutableStateOf<List<UserPromotion>>(emptyList())
    var isLoading by mutableStateOf(false)
    var collectedPromotionIds = mutableStateSetOf<Int>()

    fun getPromotions() {
        viewModelScope.launch(Dispatchers.IO) {
            isLoading = true
            try {
                val promotions = RetrofitPromotion.instance.getPromotions()
                withContext(Dispatchers.Main) {
                    listPromotions = promotions
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    fun check(idUser: Int, idPromotion: Int){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitPromotion.instance.check(idUser = idUser, idPromotion = idPromotion)
                if (response.isNotEmpty()) {
                    withContext(Dispatchers.Main) {
                        collectedPromotionIds.add(idPromotion)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun insertUserPromotion(idUser: Int, idPromotion: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                RetrofitPromotion.instance.insertUserPromotion(idUser = idUser, idPromotion = idPromotion)
                    if (!collectedPromotionIds.contains(idPromotion)) {
                        collectedPromotionIds.add(idPromotion)
                    }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun selectUserPromotion(idUser: Int){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitPromotion.instance.selectUserPromotion(idUser = idUser)
                listUserPromotion = response
                if (response.isNotEmpty()) {
                    withContext(Dispatchers.Main) {
                        for(item in response){
                            collectedPromotionIds.add(item.getIDPromotion())
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

}
