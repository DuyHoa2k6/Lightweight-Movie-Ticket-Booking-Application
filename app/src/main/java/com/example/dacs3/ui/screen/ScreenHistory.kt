package com.example.dacs3.ui.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dacs3.data.model.SessionManager
import com.example.dacs3.data.model.Ticket
import com.example.dacs3.ui.viewmodel.TicketModel
import java.util.Calendar

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenHistory(onBack: () -> Unit) {
    var mainTabSelected by remember { mutableIntStateOf(0) }
    val mainTabs = listOf("Vé phim", "Bắp nước")
    val currentContext = LocalContext.current
    val sessionManager = SessionManager(currentContext)
    val idUser = sessionManager.getUserId()
    val primaryRed = Color(0xFFE53935)
    val bgPink = Color(0xFFFFEBEE)
    val TicketViewModel: TicketModel = viewModel()
    LaunchedEffect(Unit) {
        TicketViewModel.getTicket(idUser)
    }
    val listTicket = TicketViewModel.listTicket

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Lịch sử giao dịch", fontWeight = FontWeight.Black, fontSize = 22.sp) },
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
            // Tab chính: Vé phim | Bắp nước
            TabRow(
                selectedTabIndex = mainTabSelected,
                containerColor = Color.White,
                contentColor = primaryRed,
                indicator = { tabPositions ->
                    if (mainTabSelected < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[mainTabSelected]),
                            height = 3.dp,
                            color = primaryRed
                        )
                    }
                },
                divider = {}
            ) {
                mainTabs.forEachIndexed { index, title ->
                    Tab(
                        selected = mainTabSelected == index,
                        onClick = { mainTabSelected = index },
                        text = { 
                            Text(
                                text = title, 
                                fontSize = 17.sp, 
                                fontWeight = if (mainTabSelected == index) FontWeight.Black else FontWeight.Bold
                            ) 
                        }
                    )
                }
            }

            when (mainTabSelected) {
                0 -> MovieTicketHistory(listTicket)
                1 -> FoodBeverageHistory(listTicket)
            }
        }
    }
}

@Composable
fun MovieTicketHistory(listTicket: List<Ticket>) {
    var subTabSelected by remember { mutableIntStateOf(0) }
    Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(listTicket) {ticket->
                TicketHistoryItem(isCanceled = subTabSelected == 1, ticket)
            }
        }
    }


@Composable
fun TicketHistoryItem(isCanceled: Boolean, ticket: Ticket) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = ticket.getTitle(),
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = if (isCanceled) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (isCanceled) "ĐÃ HỦY" else "THÀNH CÔNG",
                        color = if (isCanceled) Color.Red else Color(0xFF2E7D32),
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text("Suất chiếu: ${ticket.getShowTime()}", color = Color.Gray, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text("Ghế: ${ticket.getSeatNumber()} | Phòng: ${ticket.getNameRoom()}", color = Color.Gray, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            HorizontalDivider(modifier = Modifier.padding(vertical = 15.dp), thickness = 0.5.dp, color = Color(0xFFF0F0F0))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Tổng tiền thanh toán", fontSize = 15.sp, color = Color.Black)
                Text("${ticket.getTotalPrice()}đ", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.Black)
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun FoodBeverageHistory(listTicket: List<Ticket>) {
    Spacer(modifier = Modifier.height(10.dp))
    LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(listTicket) {ticket->
            FoodHistoryItem(ticket)
        }
    }
}

@Composable
fun FoodHistoryItem(ticket: Ticket) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .background(Color(0xFFF9F9F9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Fastfood, contentDescription = null, tint = Color(0xFFE53935), modifier = Modifier.size(35.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(ticket.getNameFood(), fontWeight = FontWeight.Black, fontSize = 17.sp, color = Color.Black)
                Text("Số lượng: ${ticket.getQuantity()} | Suất mua: ${ticket.getTicketTime()}", color = Color.Gray, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Text("${ticket.getTotalPriceFood()}đ", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.Black)
        }
    }
}
