package com.example.dacs3.ui.screen

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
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
import coil.map.Mapper
import com.example.dacs3.data.model.Food
import com.example.dacs3.data.model.Order
import com.example.dacs3.data.model.OrdersFood
import com.example.dacs3.ui.viewmodel.CinemaViewModel
import java.sql.Timestamp
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenFood(orders: List<Order>?, onBack: () -> Unit, goHome:() -> Unit, onContinue: (List<Order>?, List<OrdersFood>) -> Unit) {
    val cinemaViewModel: CinemaViewModel = viewModel()
    val idOrder = orders?.getOrNull(0)?.getIDOrder() ?: 0
    LaunchedEffect(Unit) {
        cinemaViewModel.getListFood()
    }
    
    val listFood = cinemaViewModel.listFood
    val selectedFoodCounts = remember { mutableStateMapOf<Int, Int>() }
    val context = LocalContext.current
    val seatTotal = orders?.sumOf { it.getPrice() } ?: 0.0
    val orderTime = orders?.getOrNull(0)?.getOrderTime()

    val foodTotal = selectedFoodCounts.entries.sumOf { (id, count) ->
        val food = listFood.find { it.getIDFood() == id }
        (food?.getPrice() ?: 0.0) * count
    }
    val handleFoodAction = { action: () -> Unit ->
        if (orders == null || orders.isEmpty()) {
            Toast.makeText(context, "Bạn cần đặt phim trước khi mua", Toast.LENGTH_SHORT).show()
        } else {
            action()
        }
    }
    val totalTemp = seatTotal + foodTotal

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Combo - Bắp nước", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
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
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .clickable { goHome() },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Home, contentDescription = "Home", modifier = Modifier.size(18.dp))
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            if(orders != null){
                BottomFoodSection(totalPrice = totalTemp) {
                    val ordersFood = selectedFoodCounts.filter { it.value > 0 }.map{ entry ->
                        OrdersFood(
                            idOrder = idOrder,
                            idFood = entry.key,
                            priceOrderFood = entry.value * (listFood.find { it.getIDFood() == entry.key }?.getPrice() ?: 0.0),
                            orderTimeFood = orderTime ?: Timestamp(System.currentTimeMillis()),
                            quantity = entry.value,
                            statusOrders = "Chờ xác nhận"
                        )
                    }
                    onContinue(orders, ordersFood)
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF8F8F8))
        ) {
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Danh sách bắp nước", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(text = "Bắp thơm nước ngọt mời bạn xơi nha!", color = Color.Gray, fontSize = 14.sp)
                }
            }

            items(listFood) { food ->
                FoodCard(
                    food = food,
                    count = selectedFoodCounts[food.getIDFood()] ?: 0,
                    onIncrease = { handleFoodAction {
                        selectedFoodCounts[food.getIDFood()] = (selectedFoodCounts[food.getIDFood()] ?: 0) + 1
                    } },
                    onDecrease = {
                        handleFoodAction {
                            val current = selectedFoodCounts[food.getIDFood()] ?: 0
                            if (current > 0) selectedFoodCounts[food.getIDFood()] = current - 1
                        }
                    }
                )
            }
            
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
fun FoodCard(food: Food, count: Int, onIncrease: () -> Unit, onDecrease: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = food.getImageUrl(),
                contentDescription = null,
                modifier = Modifier
                    .size(140.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color.LightGray),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = food.getNameFood(), fontWeight = FontWeight.SemiBold, fontSize = 18.sp, maxLines = 1)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${NumberFormat.getIntegerInstance(Locale("vi", "VN")).format(food.getPrice())}đ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.Black
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onDecrease,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            Icons.Default.Remove,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = if (count > 0) Color(0xFFE91E63) else Color.LightGray
                        )
                    }
                    
                    Text(
                        text = count.toString(),
                        modifier = Modifier.padding(horizontal = 16.dp),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                    
                    IconButton(
                        onClick = onIncrease,
                        modifier = Modifier
                            .size(18.dp)
                            .background(Color(0xFFE91E63), CircleShape)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun BottomFoodSection(totalPrice: Double, onContinue: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 15.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Tạm tính", fontSize = 16.sp, color = Color.Black)
                Text(
                    text = "${NumberFormat.getIntegerInstance(Locale("vi", "VN")).format(totalPrice)}đ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.Black
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = "Tiếp tục", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
