package com.example.giuakilaptrinhdidong

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.*


data class MonHoc(
    val id: String = UUID.randomUUID().toString(),
    val tenMon: String,
    val soTinChi: Int,
    val donGia: Long
) {
    val thanhTien: Long get() = soTinChi * donGia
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
                    UngDungTinhHocPhi()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UngDungTinhHocPhi() {

    var tenMonInput by remember { mutableStateOf("") }
    var soTinChiInput by remember { mutableStateOf("") }
    var donGiaInput by remember { mutableStateOf("") }
    var thongBaoLoi by remember { mutableStateOf("") }

    var monHocDangSua by remember { mutableStateOf<MonHoc?>(null) }

    var tuKhoaTimKiem by remember { mutableStateOf("") }

    val danhSachMonHoc = remember { mutableStateListOf<MonHoc>() }

    val danhSachHienThi = danhSachMonHoc.filter {
        it.tenMon.contains(tuKhoaTimKiem, ignoreCase = true)
    }

    val tongHocPhi = danhSachMonHoc.sumOf { it.thanhTien }
    val tongSoMon = danhSachMonHoc.size
    val dinhDangTien = NumberFormat.getNumberInstance(Locale.US)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Tính học phí đăng ký môn học",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = tenMonInput,
            onValueChange = { tenMonInput = it },
            label = { Text("Tên môn học") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = soTinChiInput,
            onValueChange = { soTinChiInput = it },
            label = { Text("Số tín chỉ") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = donGiaInput,
            onValueChange = { donGiaInput = it },
            label = { Text("Đơn giá / tín chỉ") },
            modifier = Modifier.fillMaxWidth()
        )

        if (thongBaoLoi.isNotEmpty()) {
            Text(
                text = thongBaoLoi,
                color = Color.Red,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = tuKhoaTimKiem,
                onValueChange = { tuKhoaTimKiem = it },
                label = { Text("Tìm kiếm...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Tìm kiếm") },
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = {
                    if (tenMonInput.isBlank() || soTinChiInput.isBlank() || donGiaInput.isBlank()) {
                        thongBaoLoi = "Vui lòng không bỏ trống dữ liệu!"
                        return@Button
                    }

                    val tinChi = soTinChiInput.toIntOrNull()
                    val donGia = donGiaInput.toLongOrNull()

                    if (tinChi == null || tinChi <= 0 || donGia == null || donGia <= 0) {
                        thongBaoLoi = "Thông tin không hợp lệ"
                        return@Button
                    }

                    if (monHocDangSua == null) {
                        danhSachMonHoc.add(
                            MonHoc(
                                tenMon = tenMonInput.trim(),
                                soTinChi = tinChi,
                                donGia = donGia
                            )
                        )
                    } else {
                        val index = danhSachMonHoc.indexOfFirst { it.id == monHocDangSua!!.id }
                        if (index != -1) {
                            danhSachMonHoc[index] = monHocDangSua!!.copy(
                                tenMon = tenMonInput.trim(),
                                soTinChi = tinChi,
                                donGia = donGia
                            )
                        }
                        monHocDangSua = null
                    }

                    tenMonInput = ""
                    soTinChiInput = ""
                    donGiaInput = ""
                    thongBaoLoi = ""
                },
                modifier = Modifier
                    .height(56.dp)
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (monHocDangSua == null) MaterialTheme.colorScheme.primary else Color(0xFF4CAF50)
                )
            ) {
                if (monHocDangSua == null) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Thêm")
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = if (monHocDangSua == null) "Thêm" else "Cập nhật",
                    fontSize = 16.sp
                )
            }
        }

        if (monHocDangSua != null) {
            TextButton(
                onClick = {
                    monHocDangSua = null
                    tenMonInput = ""
                    soTinChiInput = ""
                    donGiaInput = ""
                    thongBaoLoi = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Hủy chỉnh sửa", color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(
                items = danhSachHienThi,
                key = { it.id }
            ) { monHoc ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = monHoc.tenMon,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Số tín chỉ: ${monHoc.soTinChi} - Đơn giá: ${dinhDangTien.format(monHoc.donGia)}")
                            Text(
                                text = "Thành tiền: ${dinhDangTien.format(monHoc.thanhTien)}",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        IconButton(onClick = {
                            monHocDangSua = monHoc
                            tenMonInput = monHoc.tenMon
                            soTinChiInput = monHoc.soTinChi.toString()
                            donGiaInput = monHoc.donGia.toString()
                            thongBaoLoi = ""
                        }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Sửa",
                                tint = Color(0xFF2196F3)
                            )
                        }

                        IconButton(onClick = {
                            danhSachMonHoc.remove(monHoc)
                            if (monHocDangSua?.id == monHoc.id) {
                                monHocDangSua = null
                                tenMonInput = ""
                                soTinChiInput = ""
                                donGiaInput = ""
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Xóa",
                                tint = Color.Red
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Divider()
        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tổng số môn đăng ký:",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "$tongSoMon môn",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tổng học phí:",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${dinhDangTien.format(tongHocPhi)} VNĐ",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Red
                )
            }
        }
    }
}