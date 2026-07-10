package com.example.dacs3.data.model

import android.content.Context
import android.content.SharedPreferences


open class Users(
    private val idUser: Int = 0,
    private val fullName: String,
    private val Password: String,
    private val Email: String,
    private val Address: String,
    private val phoneNumber: String,
    private val roles: String
){
    fun getIDUser(): Int{
        return idUser
    }
    fun getFullName(): String{
        return fullName
    }
    fun getPassword(): String{
        return Password
    }
    fun getEmail(): String{
        return Email
    }
    fun getAddress(): String{
        return Address
    }
    fun getPhoneNumber(): String{
        return phoneNumber
    }
    fun getRoles(): String{
        return roles
    }
}

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    companion object {
        const val USER_ID = "user_id"
    }

    // Lưu ID người dùng
    fun saveUserId(id: Int?) {
        val editor = prefs.edit()
        editor.putInt(USER_ID, id ?: -1)
        editor.apply()
    }

    // Lấy ID người dùng (trả về -1 nếu chưa đăng nhập)
    fun getUserId(): Int {
        return prefs.getInt(USER_ID, -1)
    }

    // Đăng xuất (xóa session)
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}

