package com.example.dacs3.data.model

data class CommentMovie(
    private val idComment: Int = 0,
    private val idMovies: Int,
    private val idUser: Int,
    private var content: String,
    private var rating: Double,
    private var commentDate: String
){
    fun getIdComment(): Int{
        return idComment
    }
    fun getIdMovies(): Int{
        return idMovies
    }
    fun getIdUser(): Int{
        return idUser
    }
    fun getContent(): String{
        return content
    }
    fun getRating(): Double{
        return rating
    }
    fun getCommentDate(): String{
        return commentDate
    }
    fun setRating(newRating: Double){
        rating = newRating
    }
    fun setContent(newContent: String){
        content = newContent
    }
    fun setCommentDate(newCommentDate: String){
        commentDate = newCommentDate
    }
}

data class CommentReplies(
    private val idCommentReplies: Int = 0,
    private val idComment: Int,
    private val idUser: Int,
    private val contentReplies: String,
    private val releaseDateCR: String
){
    fun getContentReplies(): String{
        return contentReplies
    }
    fun getReleaseDateCR(): String{
        return releaseDateCR
    }
    fun getIdComment(): Int{
        return idComment
    }
    fun getIdUser(): Int{
        return idUser
    }
}

data class CommentMovieByIDUser(
    private val idMovies: Int,
    private val idUser: Int,
    private var content: String,
    private var rating: Double,
    private var commentDate: String,
    private val title: String
){
    fun getIdMovies(): Int{
        return idMovies
    }
    fun getIdUser(): Int{
        return idUser
    }
    fun getContent(): String{
        return content
    }
    fun getRating(): Double{
        return rating
    }
    fun getCommentDate(): String{
        return commentDate
    }
    fun setRating(newRating: Double){
        rating = newRating
    }
    fun setContent(newContent: String){
        content = newContent
    }
    fun setCommentDate(newCommentDate: String){
        commentDate = newCommentDate
    }
    fun getTitle(): String{
        return title
    }
}
