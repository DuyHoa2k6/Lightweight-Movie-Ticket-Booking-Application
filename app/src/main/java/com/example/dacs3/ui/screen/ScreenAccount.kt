package com.example.dacs3.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dacs3.ui.viewmodel.CommentViewModel
import com.example.dacs3.ui.viewmodel.MoviesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenAccount(onBack: () -> Unit, onHome: () -> Unit, onClickOrder: ()->Unit, onClickCheckOut:()->Unit, onclick: ()->Unit, onClickHistory: ()-> Unit, onClickAccount:()->Unit) {
    val primaryRed = Color(0xFFE53935)
    val bgPink = Color(0xFFFFEBEE)
    val cardWhite = Color.White
    val viewModel: MoviesViewModel = viewModel()
    LaunchedEffect(Unit) {
        viewModel.ListMovie()
    }
    val movies = viewModel.movies
    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBackIosNew,
                            contentDescription = "Back",
                            tint = Color.Black,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onHome) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home",
                            tint = Color.Black,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(bgPink)
                .verticalScroll(rememberScrollState())
        ) {
            // Phần 1: Thông tin người dùng
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Xin chào ",
                        fontSize = 20.sp,
                        color = Color.Black
                    )
                    Text(
                        text = "Nguyễn Duy Hoà",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black, // Chữ to và nét đậm
                        color = Color.Black
                    )
                }
                Text(
                    text = "Bạn đã mua vé chưa?",
                    fontSize = 15.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Phần 2: Hai nút chức năng chính (Đặt vé & Shop)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AccountMainAction(
                    icon = Icons.Outlined.ConfirmationNumber,
                    label = "Đặt vé",
                    color = primaryRed,
                    onClickOrder
                )
                
                // Vạch ngăn cách dọc
                Box(modifier = Modifier.width(1.dp).height(45.dp).background(Color(0xFFEEEEEE)))
                
                AccountMainAction(
                    icon = Icons.Outlined.Storefront,
                    label = "Shop",
                    color = primaryRed,
                    onClickCheckOut
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Phần 3: Danh sách dịch vụ
            Text(
                text = "Dịch vụ của tôi",
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = cardWhite),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    AccountServiceRow(icon = Icons.Default.History, label = "Lịch sử giao dịch", onClickHistory)
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), thickness = 0.5.dp, color = Color(0xFFF5F5F5))
                    AccountServiceRow(icon = Icons.Default.Movie, label = "Phim của tôi",onclick)
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), thickness = 0.5.dp, color = Color(0xFFF5F5F5))
                    AccountServiceRow(icon = Icons.Default.AccountBox, label = "Thông tin cá nhân", onClickAccount)
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), thickness = 0.5.dp, color = Color(0xFFF5F5F5))
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Nút đăng xuất (Tone màu Đen sang trọng)

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun AccountMainAction(icon: ImageVector, label: String, color: Color, onClickOrder:()->Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(horizontal = 30.dp)
            .clickable { onClickOrder() }
    ) {
        Icon(
            imageVector = icon, 
            contentDescription = label, 
            tint = color, 
            modifier = Modifier.size(40.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = label, 
            fontSize = 16.sp, 
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
    }
}

@Composable
fun AccountServiceRow(icon: ImageVector, label: String, onclick:()->Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onclick()}
            .padding(vertical = 18.dp, horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon, 
            contentDescription = null, 
            tint = Color(0xFF444444), 
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null, 
            tint = Color.LightGray, 
            modifier = Modifier.size(20.dp)
        )
    }
}

