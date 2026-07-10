package com.example.dacs3.util

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.LocalTime
import java.time.format.DateTimeFormatter


fun TotalPrice(price: Double, quantity: Int, sale: Double): Double {
    val total_price = price * quantity * sale
    return total_price
}

@RequiresApi(Build.VERSION_CODES.O)
fun timeFormat(time: String): LocalTime? {
    val format = DateTimeFormatter.ofPattern("HH:mm:ss")
    val formattedTime = LocalTime.parse(time, format)
    return formattedTime
}


