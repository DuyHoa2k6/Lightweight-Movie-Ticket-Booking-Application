package com.example.dacs3.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.size.Dimension
import com.example.dacs3.data.model.CommentMovie
import com.example.dacs3.data.model.CommentMovieByIDUser
import com.example.dacs3.data.model.CommentReplies
import com.example.dacs3.data.remote.RetrofitComment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class CommentViewModel: ViewModel() {
    var listcomment by mutableStateOf<List<CommentMovie>>(emptyList())
    var listcommentbyID by mutableStateOf<List<CommentMovieByIDUser>>(emptyList())
    var listCommentReply = mutableStateMapOf<Int, List<CommentReplies>>()
    fun getListComment(idMovie: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val comment = RetrofitComment.instance.selectCommentByIdMovie("select", idMovie)
                listcomment = comment
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun InsertComment(Comment: CommentMovie) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                RetrofitComment.instance.insertComment(
                    idMovies = Comment.getIdMovies(),
                    idUser = Comment.getIdUser(),
                    content = Comment.getContent(),
                    rating = Comment.getRating(),
                    commentDate = Comment.getCommentDate()
                )
                getListComment(Comment.getIdMovies())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun InsertCommentReplies(Comment: CommentReplies) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                RetrofitComment.instance.insertCommentReplies(
                    idComment = Comment.getIdComment(),
                    idUser = Comment.getIdUser(),
                    content = Comment.getContentReplies(),
                    releaseDateCR = Comment.getReleaseDateCR()
                )
                getListCommentReplies(Comment.getIdComment())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getListCommentReplies(idComment: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val commentReply = RetrofitComment.instance.getCommentReliesByID("selectCommentReply", idComment)
                listCommentReply[idComment] = commentReply
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getCommentByIdUser(idUser: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            try{
                val comment = RetrofitComment.instance.selectCommentByIdUser("getCommentByIdUser", idUser)
                listcommentbyID = comment
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }
}