package com.example.ktgkii2
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- 1. ĐỊNH NGHĨA DỮ LIỆU ---

// Lớp dữ liệu cho một công việc
data class TaskItem(
    val id: Long,
    val name: String,
    val isCompleted: Boolean = false
)

// Enum định nghĩa 3 trạng thái lọc (Yêu cầu mở rộng)
enum class FilterStatus {
    TAT_CA, DA_HOAN_THANH, CHUA_HOAN_THANH
}

// --- 2. MAIN ACTIVITY ---

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TaskManagerScreen()
                }
            }
        }
    }
}

// --- 3. GIAO DIỆN CHÍNH ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskManagerScreen() {
    val context = LocalContext.current

    // Các biến trạng thái (State) quản lý dữ liệu lưu tạm trong bộ nhớ
    var tasks by remember { mutableStateOf(listOf<TaskItem>()) }
    var inputText by remember { mutableStateOf("") }
    var currentFilter by remember { mutableStateOf(FilterStatus.TAT_CA) }

    // Tính toán thống kê
    val totalTasks = tasks.size
    val completedTasks = tasks.count { it.isCompleted }

    // Lọc danh sách công việc theo trạng thái
    val filteredTasks = tasks.filter { task ->
        when (currentFilter) {
            FilterStatus.TAT_CA -> true
            FilterStatus.DA_HOAN_THANH -> task.isCompleted
            FilterStatus.CHUA_HOAN_THANH -> !task.isCompleted
        }
    }

    // Giao diện tổng thể sắp xếp theo chiều dọc
    Column(modifier = Modifier.padding(16.dp)) {

        // 1. Hiển thị tiêu đề ứng dụng
        Text(
            text = "Quản lý công việc cá nhân",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 2. Vùng nhập tên công việc và nút Thêm
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                label = { Text("Nhập tên công việc...") },
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    // Kiểm tra không cho phép thêm rỗng
                    if (inputText.trim().isEmpty()) {
                        Toast.makeText(context, "Vui lòng nhập tên công việc!", Toast.LENGTH_SHORT).show()
                    } else {
                        // Thêm công việc mới vào danh sách
                        val newTask = TaskItem(
                            id = System.currentTimeMillis(), // Tạo ID ngẫu nhiên bằng thời gian
                            name = inputText.trim()
                        )
                        tasks = tasks + newTask
                        inputText = "" // Xóa trắng ô nhập sau khi thêm
                    }
                }
            ) {
                Text("Thêm")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Hiển thị thống kê cơ bản
        Text(
            text = "Tổng số công việc = $totalTasks, Đã hoàn thành = $completedTasks",
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 4. Yêu cầu mở rộng: Bộ lọc 3 trạng thái
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FilterButton(
                text = "Tất cả",
                isSelected = currentFilter == FilterStatus.TAT_CA,
                onClick = { currentFilter = FilterStatus.TAT_CA }
            )
            FilterButton(
                text = "Chưa xong",
                isSelected = currentFilter == FilterStatus.CHUA_HOAN_THANH,
                onClick = { currentFilter = FilterStatus.CHUA_HOAN_THANH }
            )
            FilterButton(
                text = "Đã xong",
                isSelected = currentFilter == FilterStatus.DA_HOAN_THANH,
                onClick = { currentFilter = FilterStatus.DA_HOAN_THANH }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 5. Hiển thị danh sách công việc bằng LazyColumn
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(filteredTasks) { task ->
                TaskRowItem(
                    task = task,
                    onCheckedChange = { isChecked ->
                        // Cập nhật trạng thái hoàn thành của công việc
                        tasks = tasks.map {
                            if (it.id == task.id) it.copy(isCompleted = isChecked) else it
                        }
                    }
                )
            }
        }
    }
}

// --- 4. CÁC COMPOSABLE THÀNH PHẦN PHỤ ---

// Nút lọc trạng thái
@Composable
fun FilterButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    ElevatedButton(
        onClick = onClick,
        colors = ButtonDefaults.elevatedButtonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Text(text)
    }
}

// Dòng hiển thị từng công việc (có Checkbox)
@Composable
fun TaskRowItem(task: TaskItem, onCheckedChange: (Boolean) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = onCheckedChange
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = task.name,
                fontSize = 16.sp,
                // Gạch ngang chữ nếu đã hoàn thành (Tính năng làm cho UI đẹp hơn)
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                modifier = Modifier.weight(1f)
            )
        }
    }
}