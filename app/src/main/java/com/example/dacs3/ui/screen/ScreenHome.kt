package com.example.dacs3.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.dacs3.data.model.MovieEntity
import com.example.dacs3.ui.viewmodel.CommentViewModel
import com.example.dacs3.ui.viewmodel.MoviesViewModel
import com.example.dacs3.util.avgRating
import kotlin.math.absoluteValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenHome(onMovieClick: (Int) -> Unit, onClickOrder:(Int) ->Unit, onCLickListMovie:()->Unit, onClickMy:()->Unit, onClickPromotion:()->Unit, onClickShop:()->Unit) {
    val viewModel: MoviesViewModel = viewModel()
    val commentViewModel: CommentViewModel = viewModel()
    LaunchedEffect(Unit) {
        viewModel.ListMovie()
    }
    val movies = viewModel.movies

    Scaffold(
        topBar = { Category("Trang chủ", onBack = {}, onHome={})},
        bottomBar = { HomeBottomNavigation(onCLickListMovie, onClickMy, onClickPromotion, onClickShop) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color.White)
        ) {
            HomeHeaderTabs()
            
            MovieStatusTabs()

            if (movies.isNotEmpty()) {
                FeaturedMovieCarousel(movies, onClickOrder, onMovieClick, commentViewModel)
            } else {
                Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.Red)
                }
            }
        }
    }
}


@Composable
fun HomeHeaderTabs() {
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = { },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
            shape = RoundedCornerShape(20.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            Icon(Icons.Outlined.Movie, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Phim", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun MovieStatusTabs() {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Đang chiếu")
    
    Column {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            tabs.forEachIndexed { index, title ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = title,
                        modifier = Modifier.clickable { selectedTab = index },
                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTab == index) Color.Black else Color.Gray,
                        fontSize = 16.sp
                    )
                    if (selectedTab == index) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .height(2.dp)
                                .width(60.dp)
                                .background(Color.Black)
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
    }
}

@Composable
fun FeaturedMovieCarousel(movies: List<MovieEntity>, onClickOrder: (Int) -> Unit, onMovieClick: (Int) -> Unit, commentViewModel: CommentViewModel) {
    val pagerState = rememberPagerState(pageCount = { movies.size })

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 60.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp),
            pageSpacing = 16.dp
        ) { page ->
            val movie = movies[page]
            LaunchedEffect(page) {
                commentViewModel.getListComment(movie.getIdMovies())
            }
            val comments = commentViewModel.listcomment
            var rating = avgRating(comments)
            if(rating.isNaN()){
                rating = 0.0
            }
            Card(
                modifier = Modifier
                    .graphicsLayer {
                        val pageOffset = (
                                (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                                ).absoluteValue
                        lerp(
                            start = 0.85f,
                            stop = 1f,
                            fraction = 1f - pageOffset.coerceIn(0f, 1f)
                        ).also { scale ->
                            scaleX = scale
                            scaleY = scale
                        }
                        alpha = lerp(
                            start = 0.5f,
                            stop = 1f,
                            fraction = 1f - pageOffset.coerceIn(0f, 1f)
                        )
                    }
                    .fillMaxWidth()
                    .clickable { onMovieClick(movie.getIdMovies()) },
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Box {
                    AsyncImage(
                        model = "https://image.tmdb.org/t/p/w500${movie.getPosterPath()}",
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = (page + 1).toString(),
                            fontSize = 80.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.offset(y = 10.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            }
        }
        
        if (pagerState.currentPage < movies.size) {
            val currentMovie = movies[pagerState.currentPage]
            
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currentMovie.getTitle().uppercase(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1
                )
            }

            OutlinedButton(
                onClick = { onClickOrder(currentMovie.getIdMovies()) },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.width(150.dp),
                border = BorderStroke(1.dp, Color.Gray)
            ) {
                Text("Đặt vé", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}


@Composable
fun HomeBottomNavigation(onCLickListMovie:() ->Unit, onClickMy:()->Unit, onClickPromotion:()->Unit, onClickShop:()->Unit) {
    val pinkColor = Color(0xFFE91E63) // Màu hồng đặc trưng của bạn
    
    // Tạo gradient đỏ nhạt pha trắng cho nền
    val redWhiteGradient = Brush.verticalGradient(
        colors = listOf(Color.White, Color(0xFFFFEBEE), Color(0xFFFFCDD2)) 
    )

    Box(modifier = Modifier.fillMaxWidth().height(125.dp)) { // Tăng chiều cao tổng thể
        // Lớp nền Gradient
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(95.dp) // Tăng chiều cao nền
                .background(redWhiteGradient)
        )

        NavigationBar(
            containerColor = Color.Transparent, // Làm trong suốt để hiện nền gradient
            tonalElevation = 0.dp,
            modifier = Modifier.align(Alignment.BottomCenter).height(95.dp)
        ) {
            NavigationBarItem(
                icon = { Icon(Icons.Outlined.Storefront, null, modifier = Modifier.size(32.dp)) }, // Icon to hơn
                label = { Text("Cửa hàng", fontSize = 16.sp, fontWeight = FontWeight.Black) }, // Chữ to và cực nét
                selected = false,
                onClick =  onClickShop,
                colors = NavigationBarItemDefaults.colors(unselectedTextColor = Color(0xFF333333))
            )
            NavigationBarItem(
                icon = { Icon(Icons.Outlined.ChatBubbleOutline, null, modifier = Modifier.size(32.dp)) },
                label = { Text("Phim", fontSize = 16.sp, fontWeight = FontWeight.Black) },
                selected = false,
                onClick = onCLickListMovie,
                colors = NavigationBarItemDefaults.colors(unselectedTextColor = Color(0xFF333333))
            )

            Spacer(modifier = Modifier.width(85.dp))

            NavigationBarItem(
                icon = { Icon(Icons.Outlined.ConfirmationNumber, null, modifier = Modifier.size(32.dp)) },
                label = { Text("Ưu đãi", fontSize = 16.sp, fontWeight = FontWeight.Black) },
                selected = false,
                onClick = onClickPromotion,
                colors = NavigationBarItemDefaults.colors(unselectedTextColor = Color(0xFF333333))
            )
            NavigationBarItem(
                icon = { Icon(Icons.Outlined.Person, null, modifier = Modifier.size(32.dp)) },
                label = { Text("Tôi", fontSize = 16.sp, fontWeight = FontWeight.Black) },
                selected = false,
                onClick =  onClickMy,
                colors = NavigationBarItemDefaults.colors(unselectedTextColor = Color(0xFF333333))
            )
        }
        
        // Nút Ticketing nổi bật
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 10.dp)
                .size(85.dp),
            shape = CircleShape,
            color = pinkColor,
            shadowElevation = 15.dp,
            onClick = { }
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.ConfirmationNumber, null, tint = Color.White, modifier = Modifier.size(38.dp))
                Text("Vé", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}
