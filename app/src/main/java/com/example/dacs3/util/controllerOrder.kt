package com.example.dacs3.util

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.LocalDate
import java.time.format.DateTimeFormatter


@RequiresApi(Build.VERSION_CODES.O)
fun getDateString(): String{
    val localDate = LocalDate.now()
    val formatter = DateTimeFormatter.ofPattern("d/M/yyyy")
    val dateString = localDate.format(formatter)
    return dateString
}