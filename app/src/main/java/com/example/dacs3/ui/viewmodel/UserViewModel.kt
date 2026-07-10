package com.example.dacs3.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dacs3.data.model.Users
import com.example.dacs3.data.remote.RetrofitUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class UserViewModel: ViewModel() {
    // Sửa User thành mutableStateOf để Compose có thể theo dõi sự thay đổi
    var User by mutableStateOf<Users?>(null)
    var Empty by mutableStateOf(false)

    fun getUser(email: String, password: String){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val userResponse = RetrofitUser.instance.selectUser(email = email, password =  password)
                withContext(Dispatchers.Main) {
                    // Cập nhật state User ngay trên Main Thread
                    User = userResponse
                }
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }

    fun insertUser(email: String, password: String, fullName: String, phoneNumber: String, address: String){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val userResponses = RetrofitUser.instance.insertUser(email = email, password =  password, fullName = fullName, phoneNumber = phoneNumber, address = address)
                withContext(Dispatchers.Main) {
                    if (userResponses != null) {
                        Empty = true
                    }
                }
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }

    fun resetStates() {
        User = null
        Empty = false
    }

    fun selectUserById(idUser: Int){
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val userResponse = RetrofitUser.instance.selectUserById(idUser = idUser)
                withContext(Dispatchers.Main) {
                    User = userResponse
                }
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }
}