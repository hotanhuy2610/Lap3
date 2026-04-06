package com.example.ktgkii2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.UUID

// Data Class
data class CongViec(
    val id: String = UUID.randomUUID().toString(),
    val tenCongViec: String,
    val daHoanThanh: Boolean = false
)

// Enum Trạng thái lọc
enum class TrangThaiLoc(val tenHienThi: String) {
    TAT_CA("Tất cả"),
    DA_HOAN_THANH("Đã xong"),
    CHUA_HOAN_THANH("Chưa xong")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ManHinhQuanLyCongViec()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManHinhQuanLyCongViec() {
    // Các State quản lý dữ liệu
    var danhSachCongViec by remember { mutableStateOf(listOf<CongViec>()) }
    var tenCongViecNhapVao by remember { mutableStateOf("") }
    var tuKhoaTimKiem by remember { mutableStateOf("") } // <-- State cho từ khóa
    var trangThaiLocHienTai by remember { mutableStateOf(TrangThaiLoc.TAT_CA) }
    var thongBaoLoi by remember { mutableStateOf("") }

    // Thống kê
    val tongSoCongViec = danhSachCongViec.size
    val soCongViecDaXong = danhSachCongViec.count { it.daHoanThanh }

    // logic Lọc: Kết hợp cả Từ khóa VÀ Trạng thái
    val danhSachHienThi = danhSachCongViec.filter { congViec ->
        val khopTuKhoa = congViec.tenCongViec.contains(tuKhoaTimKiem, ignoreCase = true)
        val khopTrangThai = when (trangThaiLocHienTai) {
            TrangThaiLoc.TAT_CA -> true
            TrangThaiLoc.DA_HOAN_THANH -> congViec.daHoanThanh
            TrangThaiLoc.CHUA_HOAN_THANH -> !congViec.daHoanThanh
        }
        khopTuKhoa && khopTrangThai
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Quản Lý Công Việc",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // --- KHU VỰC THỐNG KÊ ---
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Tổng: $tongSoCongViec", fontWeight = FontWeight.Bold)
                Text("Đã xong: $soCongViecDaXong", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
            }
        }

        // --- THANH TÌM KIẾM (MỚI BỔ SUNG) ---
        OutlinedTextField(
            value = tuKhoaTimKiem,
            onValueChange = { tuKhoaTimKiem = it },
            placeholder = { Text("Tìm kiếm công việc...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )

        // --- KHU VỰC NHẬP MỚI ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = tenCongViecNhapVao,
                onValueChange = {
                    tenCongViecNhapVao = it
                    thongBaoLoi = ""
                },
                label = { Text("Thêm công việc mới") },
                isError = thongBaoLoi.isNotEmpty(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    val tenMoi = tenCongViecNhapVao.trim()
                    if (tenMoi.isEmpty()) {
                        thongBaoLoi = "Không được để trống!"
                    } else if (danhSachCongViec.any { it.tenCongViec.equals(tenMoi, ignoreCase = true) }) {
                        thongBaoLoi = "Công việc này đã thêm"
                    } else {
                        danhSachCongViec = danhSachCongViec + CongViec(tenCongViec = tenMoi)
                        tenCongViecNhapVao = ""
                        thongBaoLoi = ""
                    }
                },
                modifier = Modifier.height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("Thêm")
            }
        }

        if (thongBaoLoi.isNotEmpty()) {
            Text(thongBaoLoi, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- BỘ LỌC TRẠNG THÁI ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TrangThaiLoc.values().forEach { trangThai ->
                FilterChip(
                    selected = trangThaiLocHienTai == trangThai,
                    onClick = { trangThaiLocHienTai = trangThai },
                    label = { Text(trangThai.tenHienThi) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // --- DANH SÁCH ---
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items = danhSachHienThi, key = { it.id }) { item ->
                TheCongViec(
                    congViec = item,
                    onCheckChange = { check ->
                        danhSachCongViec = danhSachCongViec.map {
                            if (it.id == item.id) it.copy(daHoanThanh = check) else it
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun TheCongViec(congViec: CongViec, onCheckChange: (Boolean) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (congViec.daHoanThanh) Color.LightGray.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = congViec.tenCongViec,
                modifier = Modifier.weight(1f),
                textDecoration = if (congViec.daHoanThanh) TextDecoration.LineThrough else null,
                color = if (congViec.daHoanThanh) Color.Gray else Color.Unspecified
            )
            Checkbox(checked = congViec.daHoanThanh, onCheckedChange = onCheckChange)
        }
    }
}