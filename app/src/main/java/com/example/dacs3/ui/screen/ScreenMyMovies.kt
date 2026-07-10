package com.example.dacs3.ui.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.dacs3.data.model.CommentMovieByIDUser
import com.example.dacs3.data.model.MyMovies
import com.example.dacs3.data.model.SessionManager
import com.example.dacs3.data.model.Ticket

import com.example.dacs3.data.model.statusOrder
import com.example.dacs3.ui.viewmodel.CinemaViewModel
import com.example.dacs3.ui.viewmodel.CommentViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.util.Calendar
import java.util.Locale
import java.text.NumberFormat

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenMyMovies(onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Đã xem", "Đánh giá", "Đơn hàng")
    
    val primaryRed = Color(0xFFE53935)
    val bgPink = Color(0xFFFFEBEE)

    val calendar = Calendar.getInstance()
    var day by remember { mutableIntStateOf(calendar.get(Calendar.DAY_OF_MONTH)) }
    var month by remember { mutableIntStateOf(calendar.get(Calendar.MONTH) + 1) }
    var year by remember { mutableIntStateOf(calendar.get(Calendar.YEAR)) }
    var showDialog by remember { mutableStateOf(false) }
    var refreshTrigger by remember { mutableIntStateOf(0) }
    val currentContext = LocalContext.current
    val sessionManage = SessionManager(currentContext)
    val idUser = sessionManage.getUserId()
    //var statusTicket by remember { mutableStateOf(false) }
    val myMoviesViewModel: CinemaViewModel = viewModel()
    val commentModel: CommentViewModel = viewModel()
    LaunchedEffect(day, month, year, refreshTrigger) {
        val localDate = LocalDate.of(year, month, day)
        commentModel.getCommentByIdUser(idUser)
        myMoviesViewModel.getMyMovie(idUser, java.sql.Date.valueOf(localDate.toString()))
        myMoviesViewModel.getStatusOrder(idUser, java.sql.Date.valueOf(localDate.toString()))
        myMoviesViewModel.selectTicket(idUser, java.sql.Date.valueOf(localDate.toString()))
    }
    val listComment = commentModel.listcommentbyID
    val listMyMovie = myMoviesViewModel.listMyMovies
    val listTicket = myMoviesViewModel.listTicKet
    val Ticket = myMoviesViewModel.listTicket
    if (showDialog) {
        DatePickerCustom(
            currentDay = day,
            currentMonth = month,
            currentYear = year,
            onDismiss = { showDialog = false },
            onConfirm = { d, m, y ->
                day = d
                month = m
                year = y
                showDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Phim của tôi", fontWeight = FontWeight.Black, fontSize = 22.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", modifier = Modifier.size(24.dp))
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
                .background(bgPink)
        ) {
            FilterBar(day, month, year, onOpenDialog = { showDialog = true })

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = primaryRed,
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            height = 3.dp,
                            color = primaryRed
                        )
                    }
                },
                divider = {}
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { 
                            Text(
                                text = title,
                                fontSize = 16.sp,
                                fontWeight = if (selectedTab == index) FontWeight.ExtraBold else FontWeight.Medium
                            ) 
                        }
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    0 -> WatchedMoviesList(listMyMovie)
                    1 -> RatedCommentsList(listComment)
                    2 -> RecentOrdersList(listTicket, onDelete = { ids ->
                        val idList = ids.split(",").mapNotNull { it.trim().toIntOrNull() }
                        idList.forEach { id -> myMoviesViewModel.deleteOrder(id) }
                        refreshTrigger++
                    }, Ticket, myMoviesViewModel)
                }
            }
        }
    }
}

@Composable
fun RecentOrdersList(orders: List<statusOrder>, onDelete: (String) -> Unit, listTicket: List<Ticket>, CinemaViewModel: CinemaViewModel) {
    val currencyFormat = NumberFormat.getIntegerInstance(Locale("vi", "VN"))

    if (orders.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Bạn chưa có đơn hàng nào", color = Color.Gray)
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(orders) { order ->
                val statusStr = order.getStatusOrders() ?: "Chờ xác nhận"
                val isConfirmed = statusStr == "Đã xác nhận"
                val isWaiting = statusStr == "Chờ xác nhận"
                if(statusStr == "Đã xác nhận"){
                    listTicket.forEach { ticket ->
                        CinemaViewModel.insertTicket(
                            ticket.getIDOrder(),
                            ticket.getIDUser(),
                            ticket.getTitle(),
                            ticket.getTotalPrice(),
                            ticket.getSeatNumber(),
                            "Thành công",
                            ticket.getShowTime(),
                            ticket.getNameFood(),
                            ticket.getTotalPriceFood(),
                            ticket.getQuantity())
                    }
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = order.getTitle() ?: "Không có tên",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                            if (isWaiting) {
                                IconButton(onClick = { onDelete(order.getIDOrder()) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete, 
                                        contentDescription = "Delete", 
                                        tint = Color.Red,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Ngày đặt: ${order.getOrderTime()}", color = Color.Gray, fontSize = 14.sp)
                        Text("Ghế: ${order.getSeatNumber()}", color = Color.Gray, fontSize = 14.sp)
                        Text("Tổng tiền: ${currencyFormat.format(order.getTotalPrice())}đ", fontWeight = FontWeight.Bold, color = Color.Black)
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Surface(
                            color = if (isConfirmed) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = statusStr.uppercase(),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                color = if (isConfirmed) Color(0xFF2E7D32) else Color(0xFFEF6C00),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilterBar(day: Int, month: Int, year: Int, onOpenDialog: () -> Unit) {
    val primaryRed = Color(0xFFE53935)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = primaryRed, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = String.format("%02d/%02d/%d", day, month, year),
                fontSize = 17.sp, 
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
        
        Text(
            text = "Thay đổi",
            color = primaryRed,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.clickable { onOpenDialog() }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DatePickerCustom(
    currentDay: Int,
    currentMonth: Int,
    currentYear: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int, Int) -> Unit
) {
    var tempDay by remember { mutableIntStateOf(currentDay) }
    var tempMonth by remember { mutableIntStateOf(currentMonth) }
    var tempYear by remember { mutableIntStateOf(currentYear) }
    val maxDaysInMonth = remember(tempMonth, tempYear) {
        YearMonth.of(tempYear, tempMonth).lengthOfMonth()
    }
    LaunchedEffect(maxDaysInMonth) {
        if (tempDay > maxDaysInMonth) { tempDay = maxDaysInMonth }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chọn thời gian", fontWeight = FontWeight.Bold) },
        text = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { if (tempDay < maxDaysInMonth) tempDay++ }) { Icon(Icons.Default.KeyboardArrowUp, null) }
                    Text("$tempDay", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { if (tempDay > 1) tempDay-- }) { Icon(Icons.Default.KeyboardArrowDown, null) }
                    Text("Ngày", fontSize = 12.sp, color = Color.Gray)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { if (tempMonth < 12) tempMonth++ }) { Icon(Icons.Default.KeyboardArrowUp, null) }
                    Text("$tempMonth", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { if (tempMonth > 1) tempMonth-- }) { Icon(Icons.Default.KeyboardArrowDown, null) }
                    Text("Tháng", fontSize = 12.sp, color = Color.Gray)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { tempYear++ }) { Icon(Icons.Default.KeyboardArrowUp, null) }
                    Text("$tempYear", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { tempYear-- }) { Icon(Icons.Default.KeyboardArrowDown, null) }
                    Text("Năm", fontSize = 12.sp, color = Color.Gray)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(tempDay, tempMonth, tempYear) }) {
                Text("XÁC NHẬN", color = Color(0xFFE53935), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("HỦY", color = Color.Gray) }
        }
    )
}

@Composable
fun WatchedMoviesList(movies: List<MyMovies>) {
    if (movies.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Không có dữ liệu phim đã xem", color = Color.Gray)
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(movies) { movie ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp)) {
                        AsyncImage(
                            model = "https://image.tmdb.org/t/p/w500${movie.getPosterPath()}",
                            contentDescription = null,
                            modifier = Modifier.size(90.dp, 130.dp).clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(movie.getTitle(), fontWeight = FontWeight.Black, fontSize = 19.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Ngày xem: ${movie.getShowDate()}", color = Color.Gray, fontSize = 15.sp)
                            Text("HS - Phòng ${movie.getHallNumber()}", color = Color.Gray, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RatedCommentsList(comment: List<CommentMovieByIDUser>) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items(comment) {cm->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(cm.getTitle(), fontWeight = FontWeight.Black, fontSize = 18.sp)
                        Row { repeat(cm.getRating().toInt()) { Icon(Icons.Default.Star, null, tint = Color(0xFFFFC107), modifier = Modifier.size(18.dp)) } }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(cm.getContent(), fontSize = 16.sp, color = Color.DarkGray)
                }
            }
        }
    }
}
