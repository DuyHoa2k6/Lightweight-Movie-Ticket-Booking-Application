package com.example.dacs3.ui.screen

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.example.dacs3.data.model.*
import com.example.dacs3.ui.viewmodel.CommentViewModel
import com.example.dacs3.ui.viewmodel.MoviesViewModel
import com.example.dacs3.ui.viewmodel.UserViewModel
import com.example.dacs3.util.avgRating
import com.example.dacs3.util.checkComment
import com.example.dacs3.util.getDateString
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Category(nameCategory: String, onBack: () -> Unit, onHome: () -> Unit) {
    CenterAlignedTopAppBar(
        modifier = Modifier.clip(RoundedCornerShape(bottomStart = 25.dp, bottomEnd = 25.dp)),
        title = {
            Text(nameCategory, color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp)
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", tint = Color.White)
            }
        },
        actions = {
            IconButton(onClick = onHome) {
                Icon(Icons.Default.Home, contentDescription = "Home", tint = Color.White)
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color(0xFFE53935)
        )
    )
}

@Composable
fun ScreenMovies(movies: List<MovieEntity>, name: String, onBack: () -> Unit,
                 onHome: () -> Unit, onMovieClick: (Int) -> Unit) {
    var query by remember { mutableStateOf("") }
    val filteredMovies = remember(movies, query) {
        if (query.isBlank()) {
            movies
        } else {
            movies.filter {
                it.getTitle().contains(query, ignoreCase = true) ||
                        it.getGenres().contains(query, ignoreCase = true)
            }
        }
    }

    Scaffold(
        topBar = { Category(name, onBack, onHome) }
    ) { values ->
        Column(
            modifier = Modifier
                .padding(values)
                .padding(10.dp)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Tìm kiếm phim theo tên hoặc thể loại") }
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (filteredMovies.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Không tìm thấy phim phù hợp", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    items(filteredMovies) { movie ->
                        CardMovie(movie, onMovieClick = { onMovieClick(movie.getIdMovies()) })
                    }
                }
            }
        }
    }
}

@Composable
fun CardMovie(movie: MovieEntity, onMovieClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w500${movie.getPosterPath()}",
                contentDescription = null,
                modifier = Modifier.size(width = 120.dp, height = 180.dp).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(movie.getTitle(), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
                Text("Thời lượng: ${movie.getRuntime()} Phút", fontSize = 14.sp)
                Text("Khởi chiếu: ${movie.getReleaseDate()}", fontSize = 14.sp)
                Text("Thể loại: ${movie.getGenres()}", fontSize = 13.sp, color = Color.Gray, maxLines = 2)
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onMovieClick, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                    Text("Mua vé", color = Color.White)
                }
            }
        }
    }
}

@SuppressLint("NewApi")
@Composable
fun AppNavigation(movies: List<MovieEntity>){
    val navController = rememberNavController()
    val goHome = {
        navController.navigate("home") {
            popUpTo("home") { inclusive = true }
        }
    }


    NavHost(navController = navController, startDestination = "auth") {
        composable("home"){
            ScreenHome(
                onMovieClick = { id -> navController.navigate("detail/$id") },
                onClickOrder = { id -> navController.navigate("showtime/$id") },
                onCLickListMovie = { navController.navigate("listmovie") },
                onClickMy = { navController.navigate("my") },
                onClickPromotion = { navController.navigate("promotion") },
                onClickShop = {navController.navigate("checkout")}
            )
        }
        composable("auth") {
            val userViewModel: UserViewModel = viewModel()
            val currentContext = LocalContext.current
            val sessionManager = SessionManager(currentContext)

            val user = userViewModel.User
            LaunchedEffect(user) {
                if (user != null) {
                    sessionManager.saveUserId(user.getIDUser())
                    Toast.makeText(currentContext, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()
                    navController.navigate("home") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            }

            LaunchedEffect(userViewModel.Empty) {
                if (userViewModel.Empty) {
                    Toast.makeText(currentContext, "Đăng ký thành công!", Toast.LENGTH_SHORT).show()
                    userViewModel.Empty = false
                    navController.navigate("auth")
                }
            }

            ScreenAuth(
                onLogIn = { email, password ->
                    if (email.isNotEmpty() && password.isNotEmpty()) {
                        userViewModel.getUser(email, password)
                    } else {
                        Toast.makeText(currentContext, "Vui lòng nhập Email và Mật khẩu", Toast.LENGTH_SHORT).show()
                    }
                },
                onSignUp = { users ->
                    if (users.getEmail().isNotEmpty() && users.getPassword().isNotEmpty() &&
                        users.getFullName().isNotEmpty() && users.getPhoneNumber().isNotEmpty() &&
                        users.getAddress().isNotEmpty()
                    ) {
                        userViewModel.insertUser(
                            users.getEmail(),
                            users.getPassword(),
                            users.getFullName(),
                            users.getPhoneNumber(),
                            users.getAddress()
                        )
                    } else {
                        Toast.makeText(currentContext, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
        composable("my"){
            ScreenAccount(
                onBack = { navController.popBackStack() }, onHome = { navController.navigate("home") }, onClickOrder = { navController.navigate("listmovie") }, onClickCheckOut = {navController.navigate("checkout")}, onClickHistory = { navController.navigate("history") }, onClickAccount = { navController.navigate("profile") }, onclick = { navController.navigate("myMovies") }
            )
        }

        composable("history"){ ScreenHistory(onBack = { navController.popBackStack() }) }

        composable("myMovies"){ ScreenMyMovies(onBack = { navController.popBackStack() }) }
        composable("promotion"){ ScreenPromotions(onBack = { navController.popBackStack() }, onHome = goHome) }
        composable("profile"){ ScreenProfile(onBack = { navController.popBackStack() }) }

        composable("listmovie") {
            ScreenMovies(movies = movies, name = "Phim", onBack = { navController.popBackStack() },
                onHome = goHome, onMovieClick = { id ->
                navController.navigate("detail/$id")
            })
        }

        composable(
            route = "detail/{idMovies}",
            arguments = listOf(navArgument("idMovies") { type = NavType.IntType })
        ) { backStackEntry ->
            val movieID = backStackEntry.arguments?.getInt("idMovies") ?: 0
            val viewModel: MoviesViewModel = viewModel()
            val comment: CommentViewModel = viewModel()
            LaunchedEffect(movieID){ viewModel.getDetailMovies(movieID) }
            val movie = viewModel.detailmovie
            if (movie != null) {
                detailMovie(movie, comment, ClickOrder = { id -> navController.navigate("showtime/$id") })
            }
        }

        composable(
            route = "showtime/{movieID}",
            arguments = listOf(navArgument("movieID") { type = NavType.IntType })
        ){ backStackEntry ->
            val idMovies = backStackEntry.arguments?.getInt("movieID") ?: 0
            val movieViewModel: MoviesViewModel = viewModel()
            LaunchedEffect(idMovies) { movieViewModel.getDetailMovies(idMovies) }
            val movieTitle = movieViewModel.detailmovie?.getTitle() ?: "Phim"
            ShowTime(idMovies,onBack= { navController.popBackStack() }, onHome = goHome, onClickOrder = { showTimeObj, title ->
                val json = Uri.encode(Gson().toJson(showTimeObj))
                navController.navigate("order/$json/${Uri.encode(title)}")
            })
        }

        composable(
            route = "order/{showTime}/{movieTitle}",
            arguments = listOf(
                navArgument("showTime") { type = NavType.StringType },
                navArgument("movieTitle") { type = NavType.StringType }
            )
        ){ backStackEntry ->
            val json = backStackEntry.arguments?.getString("showTime")
            val showTimeObj = Gson().fromJson(json, showTime::class.java)
            OrderSeatScreen(
                showTime = showTimeObj,
                idUser = 1,
                movieTitle = backStackEntry.arguments?.getString("movieTitle") ?: "Tạm Biệt Gohan",
                onBack = { navController.popBackStack() },
                onHome = goHome,
                onClick = { orders ->
                    val orderJson = Uri.encode(Gson().toJson(orders))
                    val stJson = Uri.encode(Gson().toJson(showTimeObj))
                    navController.navigate("checkout?Orders=$orderJson&showTime=$stJson")
                }
            )
        }

        composable(
            route = "checkout?Orders={Orders}&showTime={showTime}",
            arguments = listOf(
                navArgument("Orders") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("showTime") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ){ backStackEntry ->
            val jsonO = backStackEntry.arguments?.getString("Orders")
            val jsonS = backStackEntry.arguments?.getString("showTime")
            val gson = Gson()

            // Parse an toàn: Nếu chuỗi là null thì trả về null
            val ordersList: List<Order>? = jsonO?.let {
                gson.fromJson(it, object : TypeToken<List<Order>>() {}.type)
            }
            val stObj: showTime? = jsonS?.let {
                gson.fromJson(it, showTime::class.java)
            }

            ScreenFood(
                orders = ordersList,
                onBack = { navController.popBackStack() },
                goHome = goHome,
                onContinue = { orders, foods ->
                    val oJson = if (orders != null) Uri.encode(gson.toJson(orders)) else "null"
                    val fJson = Uri.encode(gson.toJson(foods))
                    val sJson = if (stObj != null) Uri.encode(gson.toJson(stObj)) else "null"
                    navController.navigate("pay/$oJson/$fJson/$sJson")
                }
            )
        }

        composable(
            route = "pay/{Orders}/{Foods}/{showTime}",
            arguments = listOf(
                navArgument("Orders") { type = NavType.StringType },
                navArgument("Foods") { type = NavType.StringType },
                navArgument("showTime") { type = NavType.StringType }
            )
        ){ backStackEntry ->
            val jsonO = backStackEntry.arguments?.getString("Orders")
            val jsonF = backStackEntry.arguments?.getString("Foods")
            val jsonS = backStackEntry.arguments?.getString("showTime")

            val gson = Gson()
            val ordersList: List<Order> = jsonO?.let { gson.fromJson(it, object : TypeToken<List<Order>>() {}.type) } ?: emptyList()
            val foodsList: List<OrdersFood> = jsonF?.let { gson.fromJson(it, object : TypeToken<List<OrdersFood>>() {}.type) } ?: emptyList()
            val stObj: showTime? = jsonS?.let { gson.fromJson(it, showTime::class.java) }

            if (stObj != null) {
                val mViewModel: MoviesViewModel = viewModel()
                LaunchedEffect(stObj.getIDMovies()) { mViewModel.getDetailMovies(stObj.getIDMovies()) }

                ScreenCheckout(
                    orders = ordersList,
                    ordersFood = foodsList,
                    showTime = stObj,
                    movie = mViewModel.detailmovie,
                    onBack = { navController.popBackStack() },
                    onConfirm = { navController.navigate("home") }
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun detailMovie(Movie: MovieEntity, Comment: CommentViewModel, ClickOrder: (Int) -> Unit) {
    val idMovies = Movie.getIdMovies()
    var targetId by remember { mutableIntStateOf(0) }
    LaunchedEffect(idMovies) {
        Comment.getListComment(idMovies)
    }
    val listComments = Comment.listcomment
    var avgRating = avgRating(listComments)
    if (avgRating.isNaN()) avgRating = 0.0
    val formattedRating = "%.1f".format(avgRating)
    
    var isShowingComment by remember { mutableStateOf(false) }
    var isShowingTrailer by remember { mutableStateOf(false) }
    var inputMode by remember { mutableStateOf("") } // "Comment" or "Reply"
    var showSheet by remember { mutableStateOf(false) }

    LazyColumn(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        item {
            Box(contentAlignment = Alignment.BottomCenter) {
                AsyncImage(
                    model = "https://image.tmdb.org/t/p/w500${Movie.getPosterPath()}",
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(550.dp),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier.matchParentSize().background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f)),
                            startY = 400f
                        )
                    )
                )
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(
                        text = Movie.getTitle(),
                        fontSize = 45.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        lineHeight = 55.sp,
                        modifier = Modifier.padding(horizontal = 15.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MovieTag("Phụ đề", Color.White)
                        MovieTag("2D", Color.White)
                        MovieTag("${formattedRating}★", Color.Yellow)
                    }
                }
            }
        }
        
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(5.dp),
                horizontalArrangement = Arrangement.Center
            ) {
//                ActionButton("Quan tâm", Color.Transparent, Color.White, Color.White, 50, 20) {}
//                Spacer(modifier = Modifier.width(12.dp))
                ActionButton("Mua vé ngay", Color.Red, Color.Red, Color.White, 50, 20) { ClickOrder(idMovies) }
            }
        }

        item {
            Text(Movie.getOverview(), fontSize = 23.sp, color = Color.LightGray, modifier = Modifier.padding(16.dp))
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text(
                    "Đánh giá",
                    fontSize = 25.sp,
                    color = if (isShowingComment) Color.Red else Color.White,
                    modifier = Modifier.clickable { isShowingComment = true; isShowingTrailer = false }.padding(20.dp),
                    fontWeight = if (isShowingComment) FontWeight.Bold else FontWeight.Normal
                )
                Text(
                    "Trailer",
                    fontSize = 25.sp,
                    color = if (isShowingTrailer) Color.Red else Color.White,
                    modifier = Modifier.clickable { isShowingTrailer = true; isShowingComment = false }.padding(20.dp),
                    fontWeight = if (isShowingTrailer) FontWeight.Bold else FontWeight.Normal
                )
            }
        }

        if (isShowingTrailer) {
            item { YouTubePlayerScreen(videoId = Movie.getTrailer()) }
        }

        if (isShowingComment) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    ActionButton("Viết đánh giá", Color.Transparent, Color.White, Color.White, 50, 20) {
                        inputMode = "Comment"
                        targetId = idMovies
                        showSheet = true
                    }
                }
            }

            if (listComments.isEmpty()) {
                item { Text("Chưa có đánh giá nào.", color = Color.Gray, modifier = Modifier.fillMaxWidth().padding(20.dp), textAlign = TextAlign.Center) }
            } else {
                items(listComments) { itemComment ->
                    CommentItem(
                        item = itemComment,
                        onReply = {
                            inputMode = "Reply"
                            targetId = itemComment.getIdComment()
                            showSheet = true
                        }
                    )

                    // Hiển thị các câu trả lời cho bình luận này
                    val replies = Comment.listCommentReply[itemComment.getIdComment()]
                    LaunchedEffect(itemComment.getIdComment()) {
                        Comment.getListCommentReplies(itemComment.getIdComment())
                    }

                    replies?.forEach { reply ->
                        ReplyItem(reply)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(50.dp)) }
        }
    }

    if (showSheet) {
        CommentSection(
            mode = inputMode,
            id = targetId,
            idUser = 1, // Giả định user hiện tại
            isShow = showSheet,
            viewModel = Comment,
            onDismiss = { showSheet = false }
        )
    }
}

@Composable
fun CommentItem(item: CommentMovie, onReply: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Nguyễn Duy Hòa", color = Color.Gray, fontSize = 16.sp)
                Text("${item.getRating()} ★", color = Color.Yellow, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(item.getContent(), color = Color.White, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable { onReply() }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Reply, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Trả lời", color = Color.White, fontSize = 14.sp)
                }
                Text(item.getCommentDate(), color = Color.Gray, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun ReplyItem(reply: CommentReplies) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(start = 40.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2C)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Người dùng ẩn danh", color = Color.Gray, fontSize = 14.sp)
                Text(reply.getReleaseDateCR(), color = Color.Gray, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(reply.getContentReplies(), color = Color.White, fontSize = 16.sp)
        }
    }
}

@Composable
fun ActionButton(name: String, color: Color, bordercolor: Color, colorWord: Color, height: Int, fontsize: Int, onDetailMovie: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val bgColor = if (isPressed) color.copy(alpha = 0.7f) else color
    Button(
        onClick = onDetailMovie,
        modifier = Modifier.height(height.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bgColor),
        border = BorderStroke(1.dp, bordercolor),
        interactionSource = interactionSource,
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(text = name, fontSize = fontsize.sp, color = colorWord, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun YouTubePlayerScreen(videoId: String) {
    AndroidView(
        factory = { context ->
            YouTubePlayerView(context).apply {
                addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                    override fun onReady(youTubePlayer: YouTubePlayer) {
                        youTubePlayer.loadVideo(videoId, 0f)
                    }
                })
            }
        },
        modifier = Modifier.fillMaxWidth().height(250.dp)
    )
}

@Composable
fun MovieTag(text: String, color: Color) {
    Surface(
        color = Color.Transparent,
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(text, color = color, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentSection(
    mode: String,
    id: Int,
    idUser: Int,
    isShow: Boolean,
    viewModel: CommentViewModel,
    onDismiss: () -> Unit
) {
    var rating by remember { mutableIntStateOf(10) }
    var textInput by remember { mutableStateOf("") }
    val context = LocalContext.current

    if (isShow) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (mode == "Comment") "Viết đánh giá" else "Trả lời bình luận",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                if (mode == "Comment") {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Đánh giá của bạn: $rating sao", color = Color.Gray)
                    RatingBar(rating = rating, onRatingSelected = { rating = it })
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Nhập nội dung...") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF5F5F5),
                        unfocusedContainerColor = Color(0xFFF5F5F5)
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (mode == "Comment") {
                            val newComment = CommentMovie(
                                idMovies = id,
                                idUser = idUser,
                                content = textInput,
                                rating = rating.toDouble(),
                                commentDate = getDateString()
                            )
                            if (checkComment(newComment.getContent(), newComment.getRating(), context)) {
                                viewModel.InsertComment(newComment)
                                onDismiss()
                            }
                        } else {
                            val newReply = CommentReplies(
                                idComment = id,
                                idUser = idUser,
                                contentReplies = textInput,
                                releaseDateCR = getDateString()
                            )
                            if (checkComment(newReply.getContentReplies(), 1.0, context)) {
                                viewModel.InsertCommentReplies(newReply)
                                onDismiss()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                ) {
                    Text("Gửi", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun RatingBar(rating: Int, onRatingSelected: (Int) -> Unit) {
    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        items(10) { index ->
            val starValue = index + 1
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = if (starValue <= rating) Color(0xFFFFC107) else Color.LightGray,
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onRatingSelected(starValue) }
            )
        }
    }
}
