package com.example.dacs3.ui.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dacs3.data.model.Order
import com.example.dacs3.data.model.Seat
import com.example.dacs3.data.model.showTime
import com.example.dacs3.ui.viewmodel.CinemaViewModel
import com.example.dacs3.util.TotalPrice
import com.example.dacs3.util.timeFormat
import java.sql.Timestamp

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderSeatScreen(showTime: showTime, idUser: Int, movieTitle: String, onBack: () -> Unit, onHome:()->Unit, onClick: (List<Order>) -> Unit) {
    var selectedSeats by remember { mutableStateOf(setOf<String>()) }
    val pricePerSeat = 70000.0
    val totalPrice = TotalPrice(pricePerSeat, selectedSeats.size, 1.0)

    val displayMovieTitle = movieTitle
    val cinemaViewModel: CinemaViewModel = viewModel()
    val idRoom = showTime.getIDRoom()
    val startTimes = showTime.getStartTime()
    val showDate = showTime.getShowDate()
    val idShowTime = showTime.getIDShowTime()
    val startTime = timeFormat(showTime.getStartTime().toString())
    LaunchedEffect(idUser) {
        cinemaViewModel.getListSeatStatus(idRoom, idShowTime, startTimes, showDate)
        cinemaViewModel.getListSeats(idRoom)
        cinemaViewModel.getSeatStatusNext(idRoom, showTime.getShowDate(), startTime.toString())
    }
    val listSeatStatus = cinemaViewModel.listSeatStatus
    listSeatStatus.forEach { seat ->
        println(seat.getSeatStatus())
    }
    val listSeats = cinemaViewModel.listSeats
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "HoaSon", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", modifier = Modifier.size(20.dp))
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFF5F5F5))
                            .padding(horizontal = 10.dp, vertical = 5.dp).clickable { onHome() },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(Icons.Default.Home, contentDescription = "Home", modifier = Modifier.size(20.dp))
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            BottomOrderSection(
                movieTitle = displayMovieTitle,
                showTime = showTime,
                totalPrice = totalPrice,
                onContinue = {
                    val orders = selectedSeats.map { seatId ->
                        Order(
                            idShowTime = showTime.getIDShowTime(),
                            idUser = idUser,
                            idSeat = seatId.toInt(),
                            price = pricePerSeat,
                            orderTime = Timestamp(System.currentTimeMillis())
                        )
                    }
                    if (orders.isNotEmpty()) {
                        onClick(orders)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            ScreenCurve()

            Spacer(modifier = Modifier.height(30.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if(listSeatStatus.isEmpty()){
                    SeatBlocks(
                        listSeat = listSeats,
                        selectedSeats = selectedSeats,
                        onSeatClick = { seatId ->
                            selectedSeats = if (selectedSeats.contains(seatId)) selectedSeats - seatId else selectedSeats + seatId
                        }
                    )
                }else{
                    SeatBlocks(
                        listSeat = listSeatStatus,
                        selectedSeats = selectedSeats,
                        onSeatClick = { seatId ->
                            selectedSeats = if (selectedSeats.contains(seatId)) selectedSeats - seatId else selectedSeats + seatId
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            SeatLegend()

            Spacer(modifier = Modifier.height(20.dp))

        }
    }
}

@Composable
fun ScreenCurve() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        androidx.compose.foundation.Canvas(modifier = Modifier
            .width(300.dp)
            .height(20.dp)) {
            val path = Path().apply {
                moveTo(0f, size.height)
                quadraticBezierTo(size.width / 2, -10f, size.width, size.height)
            }
            drawPath(
                path = path,
                color = Color(0xFFE91E63),
                style = Stroke(width = 3.dp.toPx())
            )
        }
        Text(
            text = "MÀN HÌNH",
            fontSize = 20.sp,
            color = Color.Gray,
            letterSpacing = 4.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeatBlocks(
    listSeat: List<Seat>,
    selectedSeats: Set<String>,
    onSeatClick: (String) -> Unit
) {
        FlowRow(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            maxItemsInEachRow = 7
        ) {
            listSeat.forEach { seat ->
                val seatId = "${seat.getIDSeat()}"
                val seatName = seat.getSeatNumber()
                val isSelected = selectedSeats.contains(seatId)
                val seatColor = when {
                    isSelected -> Color(0xFFE91E63)
                    seat.getSeatStatus() == "Disabled" -> Color(0xFF7C7A7A)
                    seat.getSeatType() == "Standard" -> Color(0xFFE1BEE7)
                    seat.getSeatType() == "VIP" -> Color(0xFFDEABA0)
                    else -> Color(0xFFFAA7BF)
                }

                Box(
                    modifier = Modifier
                        .size(35.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(seatColor)
                        .clickable(enabled = seat.getSeatStatus() != "Disabled") {
                            onSeatClick(seatId)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = seatName,
                        fontSize = 11.sp,
                        color = if (isSelected) Color.White else Color.Black.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }


@Composable
fun SeatLegend() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        LegendItem("Đã đặt", Color(0xFF7C7A7A))
        LegendItem("Ghế bạn chọn", Color(0xFFE91E63))
        LegendItem("Ghế thường", Color(0xFFE1BEE7))
        LegendItem("Ghế VIP", Color(0xFFFFCCBC))
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier
            .size(18.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(color))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, fontSize = 15.sp, color = Color.Black)
    }
}

@Composable
fun BottomOrderSection(movieTitle: String, showTime: showTime, totalPrice: Double, onContinue: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 10.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = movieTitle, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f))
              //  Text(text = "Đổi suất", color = Color(0xFFE91E63), fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {  })
            }
            
            Text(text = showTime.getShowTime(), fontSize = 15.sp, color = Color.Black, modifier = Modifier.padding(top = 4.dp))
            Spacer(modifier = Modifier.height(15.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Tạm tính", fontSize = 17.sp, color = Color.Black)
                Text(
                    text = "${java.text.DecimalFormat("#,###").format(totalPrice).replace(",", ".")}đ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }
            
            Spacer(modifier = Modifier.height(15.dp))
            
            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63)),
                shape = RoundedCornerShape(8.dp),
                enabled = totalPrice > 0
            ) {
                Text(text = "Tiếp tục", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

enum class SeatType {
    STANDARD, VIP, BOOKED
}
