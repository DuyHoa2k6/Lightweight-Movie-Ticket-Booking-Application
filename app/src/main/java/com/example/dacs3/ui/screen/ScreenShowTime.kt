package com.example.dacs3.ui.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.dacs3.data.model.showTime
import com.example.dacs3.ui.viewmodel.CinemaViewModel
import com.example.dacs3.ui.viewmodel.MoviesViewModel
import com.example.dacs3.ui.viewmodel.ShowTimeViewModel
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ShowTime(idMovies: Int, onBack:()-> Unit, onHome:()-> Unit, onClickOrder: (showTime, String) ->Unit) {
    val listDay = getSmartDateList()
    var selectedDate by remember { mutableStateOf(listDay[0]) }
    var selectedCinema by remember { mutableStateOf("Đà Nẵng") }
    var selectedCategory by remember { mutableStateOf("Tất cả") }
    var idCinema by remember { mutableStateOf(1) }
    val localTime = LocalTime.now()
    val viewModel: ShowTimeViewModel = viewModel()
    val movieViewModel: MoviesViewModel = viewModel()
    val cinemaViewModel: CinemaViewModel = viewModel()

    LaunchedEffect(selectedCinema) {
        cinemaViewModel.getCinema(selectedCinema)
    }

    val currentCinema = cinemaViewModel.Cinema
    LaunchedEffect(currentCinema, selectedDate, idMovies) {
        movieViewModel.getDetailMovies(idMovies)

        currentCinema?.let {
            idCinema = it.getIDCinema()
            viewModel.getListShowTime(idCinema, idMovies, selectedDate.toString())
        }
    }

    val movie = movieViewModel.detailmovie

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mua vé", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { onBack() }) {
                        Icon(Icons.Default.ArrowBackIosNew, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                },
                actions = {
                    IconButton(onClick = { onHome() }) {
                        Icon(Icons.Default.Home, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
        ) {
            HorizontalDivider(thickness = 1.dp, color = Color.LightGray.copy(alpha = 0.8f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Rạp chiếu phim", color = Color.Gray, fontSize = 16.sp)
//                Surface(
//                    onClick = { /* TODO */ },
//                    border = BorderStroke(1.dp, Color.LightGray),
//                    shape = RoundedCornerShape(20.dp),
//                    color = Color.White
//                ) {
//                    Text(
//                        text = "Đổi rạp",
//                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
//                        fontSize = 14.sp,
//                        fontWeight = FontWeight.Medium
//                    )
//                }
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val cinemas = listOf("Đà Nẵng", "Bảo Lộc", "Hội An")
                items(cinemas) { cinema ->
                    CinemaTab(cinema, isSelected = selectedCinema == cinema) {
                        selectedCinema = cinema
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listDay) { date ->
                    DateItem(date, isSelected = selectedDate == date) {
                        selectedDate = date
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryChip("Tất cả", isSelected = selectedCategory == "Tất cả") {
                    selectedCategory = "Tất cả"
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(thickness = 0.8.dp, color = Color.LightGray)

            if (movie != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.width(80.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box {
                            AsyncImage(
                                model = "https://image.tmdb.org/t/p/w500${movie.getPosterPath()}",
                                contentDescription = null,
                                modifier = Modifier
                                    .size(70.dp, 100.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Surface(
                                color = Color(0xFFE91E63),
                                shape = RoundedCornerShape(2.dp),
                                modifier = Modifier.align(Alignment.TopEnd).padding(2.dp)
                            ) {
                                Text(
                                    text = "16",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = movie.getTitle().uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "2D | Phụ đề tiếng Anh", fontSize = 13.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(12.dp))
                        val formatTime = DateTimeFormatter.ofPattern("HH:mm:ss")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(viewModel.listShowTime) { timeItem ->
                                val timeString = timeItem.getStartTime().toString()
                                val startTime = LocalTime.parse(timeString, formatTime)
                                val showtimeDateTime = LocalDateTime.of(selectedDate, startTime)
                                if(localTime.isBefore(startTime) && showtimeDateTime.isAfter(LocalDateTime.now())){
                                    ShowtimeBlock(timeItem, onClick = { movie?.let { onClickOrder(timeItem, it.getTitle()) } })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CinemaTab(name: String, isSelected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(25.dp),
            color = if (isSelected) Color(0xFFFF4081) else Color.White,
            border = BorderStroke(1.dp, if (isSelected) Color(0xFFFF4081) else Color.LightGray)
        ) {
            Text(
                text = name,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                color = if (isSelected) Color.White else Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DateItem(date: LocalDate, isSelected: Boolean, onClick: () -> Unit) {
    val dayName = when (date.dayOfWeek) {
        java.time.DayOfWeek.SUNDAY -> "CN"
        else -> date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("vi")).replace("Th ", "T")
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) Color.Black else Color.White,
        border = BorderStroke(1.dp, if (isSelected) Color.Black else Color.LightGray),
        modifier = Modifier.size(55.dp, 80.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color(0xFF00BCD4) else Color(0xFF00BCD4)
            )
            Text(
                text = dayName,
                fontSize = 13.sp,
                color = if (isSelected) Color.White else Color.Gray,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun CategoryChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(25.dp),
        color = if (isSelected) Color(0xFFFF4081) else Color.White,
        border = BorderStroke(2.dp, if (isSelected) Color(0xFFFF4081) else Color.LightGray)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 10.dp),
            color = if (isSelected) Color.White else Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
    }
}

//Thiếu số phòng và số lượng ghế
@Composable
fun ShowtimeBlock(showTime: showTime, onClick: ()->Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.7f)),
        color = Color(0xFFF8F8F8),
        modifier = Modifier.width(115.dp).clickable{
            onClick()
        }
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = "04", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = showTime.getShowTime(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "135/141",
                fontSize = 13.sp,
                color = Color(0xFF4CAF50),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun getSmartDateList(range: Int = 10): List<LocalDate> {
    val today = LocalDate.now()
    return (0 until range).map { today.plusDays(it.toLong()) }
}

