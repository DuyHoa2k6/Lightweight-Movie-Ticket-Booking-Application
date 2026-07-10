package com.example.dacs3.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.isEmpty
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.dacs3.data.model.MovieEntity
import com.example.dacs3.data.model.Order
import com.example.dacs3.data.model.OrdersFood
import com.example.dacs3.data.model.SessionManager
import com.example.dacs3.data.model.showTime
import com.example.dacs3.ui.viewmodel.CinemaViewModel
import com.example.dacs3.ui.viewmodel.PromotionViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenCheckout(
    orders: List<Order>,
    ordersFood: List<OrdersFood>,
    showTime: showTime? = null,
    movie: MovieEntity? = null,
    onBack: () -> Unit,

    onConfirm: () -> Unit
) {
    val cinemaViewModel: CinemaViewModel = viewModel()
    val promotionViewModel: PromotionViewModel = viewModel()
    var isProcessing by remember { mutableStateOf(false) } // Trạng thái xử lý lưu DB
    val currentContext = LocalContext.current
    val sessionManager = SessionManager(currentContext)
    val idUser = sessionManager.getUserId()
    val currencyFormat = NumberFormat.getIntegerInstance(Locale("vi", "VN"))
    var showPromotionSheet by remember { mutableStateOf(false) } // Trạng thái mở BottomSheet
    var selectedDiscountPercent by remember { mutableStateOf(0.0) }
    var count by remember { mutableStateOf(0) }
    var selectedPromotionTitle by remember { mutableStateOf("Chọn mã") }
    val sheetState = rememberModalBottomSheetState()
    // Tính toán tiền
    val seatTotal = orders.sumOf { it.getPrice() }
    val foodTotal = ordersFood.sumOf { it.getPriceOrderFood() }
    val subTotal = seatTotal + foodTotal
    val discountAmount = (subTotal * selectedDiscountPercent) / 100
    val total = subTotal - discountAmount
    val promotion =  selectedDiscountPercent / 100

    val mainGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFFFFE1E1), Color(0xFFFFFFFF))
    )

    LaunchedEffect(Unit) {
        promotionViewModel.selectUserPromotion(1)
    }

    if (showPromotionSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPromotionSheet = false },
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = "Ưu đãi dành cho bạn",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                // Kiểm tra nếu danh sách trống, hiển thị thông báo hoặc nút thử lại
                if (promotionViewModel.listUserPromotion.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Không có mã giảm giá nào khả dụng")
                    }
                } else {
                    LazyColumn(modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)) {
                        items(promotionViewModel.listUserPromotion) { promo ->
                            ListItem(
                                headlineContent = { Text(promo.getTitle(), fontWeight = FontWeight.Bold) },
                                supportingContent = { Text("Giảm giá ${promo.getDiscountValue().toInt()}%") },
                                leadingContent = {
                                    Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = Color(0xFFE91E63))
                                },
                                modifier = Modifier.clickable {
                                    selectedDiscountPercent = promo.getDiscountValue()
                                    count = promo.getIDPromotion()
                                    selectedPromotionTitle = "Giảm ${promo.getDiscountValue().toInt()}%"
                                    showPromotionSheet = false
                                }
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        }
                    }
                }
            }
        }
    }

    // Hiển thị vòng xoay tải khi đang lưu vào Database
    if (isProcessing) {
        Dialog(onDismissRequest = { }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = Color(0xFFE91E63))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Đang xử lý thanh toán...", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Thanh toán an toàn", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", modifier = Modifier.size(24.dp))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = {
            BottomPaySection(
                total = total,
                discount = discountAmount,
                subTotal = subTotal,
                onConfirm = {
                    if (!isProcessing) {
                        isProcessing = true
                        cinemaViewModel.completePayment(orders, ordersFood, promotion, idUser,count) {
                            isProcessing = false
                            onConfirm()
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(mainGradient)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Section 1: Thông tin vé
            TicketSummaryCard(
                movieTitle = movie?.getTitle() ?: "Tạm Biệt Gohan",
                timeInfo = "${showTime?.getShowDate() ?: "21/05/2026"} - ${showTime?.getShowTime() ?: "11:25"}",
                subTotal = subTotal
            )

            // Section 2: Mã QR Thanh toán
            QRCodeSection(totalAmount = total)
            PromotionSection(
                selectedTitle = selectedPromotionTitle,
                onClick = { promotionViewModel.selectUserPromotion(idUser)
                    showPromotionSheet = true  }
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}


@Composable
fun TicketSummaryCard(movieTitle: String, timeInfo: String, subTotal: Double) {
    val currencyFormat = NumberFormat.getIntegerInstance(Locale("vi", "VN"))
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFEBEE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Movie, contentDescription = null, tint = Color(0xFFE91E63), modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = "Mua vé xem phim", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color.Black)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), thickness = 1.dp, color = Color(0xFFF0F0F0))

            InfoRow(label = "Phim", value = movieTitle, valueColor = Color(0xFFE91E63), fontSize = 18.sp)
            InfoRow(label = "Suất chiếu", value = timeInfo, valueColor = Color(0xFFE91E63), fontSize = 18.sp)
            InfoRow(label = "Tạm tính", value = "${currencyFormat.format(subTotal)}đ", isBold = true, fontSize = 20.sp)
        }
    }
}

@Composable
fun QRCodeSection(totalAmount: Double) {
    val format = NumberFormat.getIntegerInstance(Locale("vi", "VN"))
    Card(
        modifier = Modifier.fillMaxWidth(0.85f),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(32.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Quét mã để thanh toán",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = Color(0xFF333333)
            )

            Spacer(modifier = Modifier.height(15.dp))

            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(2.dp, Color(0xFFF5F5F5), RoundedCornerShape(16.dp))
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = "https://api.qrserver.com/v1/create-qr-code/?size=180x180&data=PaymentAmount:${totalAmount}",
                    contentDescription = "QR Code",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = "Tổng tiền: ${format.format(totalAmount)}đ",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = Color(0xFFE91E63)
            )

        }
    }
}

@Composable
fun InfoRow(label: String, value: String, valueColor: Color = Color.Black, isBold: Boolean = false, fontSize: androidx.compose.ui.unit.TextUnit = 16.sp) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Color.Gray, fontSize = fontSize)
        Text(
            text = value,
            color = valueColor,
            fontSize = fontSize,
            fontWeight = if (isBold) FontWeight.ExtraBold else FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp)
        )
    }
}

@Composable
fun PromotionSection(selectedTitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }, // Cho phép bấm vào để mở danh sách
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "Ưu đãi của bạn", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontSize = 18.sp)
            Text(
                text = selectedTitle, // Hiển thị "Chọn mã" hoặc "Giảm X%"
                color = Color(0xFF2196F3),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF2196F3))
        }
    }
}

@Composable
fun BottomPaySection(total: Double, discount: Double, subTotal: Double, onConfirm: () -> Unit) {
    val format = NumberFormat.getIntegerInstance(Locale("vi", "VN"))
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 25.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Tổng thanh toán", fontSize = 14.sp, color = Color.Gray)
                    Text(
                        text = "Tiết kiệm: ${format.format(discount)}đ",
                        color = Color(0xFF4CAF50),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${format.format(total)}đ",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFE91E63)
                    )
                    Text(
                        text = "${format.format(subTotal)}đ",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textDecoration = TextDecoration.LineThrough
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE91E63)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(text = "Đã hoàn tất thanh toán", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
