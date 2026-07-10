package com.example.dacs3.util

import android.content.Context
import android.widget.Toast
import com.example.dacs3.data.model.CommentMovie
import com.example.dacs3.ui.viewmodel.CommentViewModel

fun checkComment(comment: String, rating: Double, context: Context): Boolean{
    if(comment.isEmpty() || rating == 0.0){
        Toast.makeText(context, "Vui lòng nhập nội dung bình luận", Toast.LENGTH_SHORT).show()
        return false
    }else{
        val badWords = listOf("vcl", "dm", "địt mẹ")
        val containsBadWord = badWords.any{badword ->
            comment.contains(badword, ignoreCase = true)
        }
        if(containsBadWord){
            Toast.makeText(context, "Bình luận không hợp lệ", Toast.LENGTH_SHORT).show()
            return false
        }else{
            return true
        }
    }
}

fun InsertComment(comment: CommentMovie, context: Context, commentViewModel: CommentViewModel){
    val checkcomment = checkComment(comment.getContent(), comment.getRating(), context)
    if(checkcomment){
        commentViewModel.InsertComment(comment)
    }
}

fun avgRating(listcomment: List<CommentMovie>): Double{
    var sum = 0.0
    listcomment.forEach{
        sum += it.getRating()
    }
    return sum/listcomment.size
}




