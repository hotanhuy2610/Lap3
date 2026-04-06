package com.example.ktgkii

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TodoApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoApp() {

    var inputText by remember { mutableStateOf("") }
    var tasks by remember { mutableStateOf(listOf<Task>()) }
    var filter by remember { mutableStateOf("ALL") }
    var searchText by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showDialog by remember { mutableStateOf(false) }
    var pendingTask by remember { mutableStateOf("") }

    val filteredTasks = tasks.filter {
        (filter == "ALL" ||
                (filter == "DONE" && it.isDone) ||
                (filter == "TODO" && !it.isDone))
    }.filter {
        it.name.contains(searchText, ignoreCase = true)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(title = { Text("📋 Todo App Xịn") })
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            Row {
                TextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Nhập công việc...") }
                )

                IconButton(onClick = {
                    when {
                        inputText.isBlank() -> {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "⚠️ Bạn chưa nhập công việc!"
                                )
                            }
                        }

                        tasks.any { it.name == inputText } -> {
                            pendingTask = inputText
                            showDialog = true
                        }

                        else -> {
                            tasks = tasks + Task(inputText)
                            inputText = ""
                        }
                    }
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // SEARCH
            TextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("🔍 Tìm kiếm...") }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.SpaceEvenly) {
                FilterButton("ALL", filter) { filter = "ALL" }
                FilterButton("DONE", filter) { filter = "DONE" }
                FilterButton("TODO", filter) { filter = "TODO" }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // STATS
            Text("Tổng: ${tasks.size} | Hoàn thành: ${tasks.count { it.isDone }}")

            Spacer(modifier = Modifier.height(10.dp))

            // LIST
            LazyColumn {
                items(filteredTasks) { task ->
                    TaskItem(task) {
                        tasks = tasks.map {
                            if (it == task) it.copy(isDone = !it.isDone) else it
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Trùng công việc") },
            text = { Text("Công việc đã tồn tại. Bạn có muốn thêm nữa không?") },
            confirmButton = {
                TextButton(onClick = {
                    tasks = tasks + Task(pendingTask)
                    inputText = ""
                    showDialog = false
                }) {
                    Text("Thêm")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDialog = false
                }) {
                    Text("Hủy")
                }
            }
        )
    }
}

@Composable
fun FilterButton(text: String, selected: String, onClick: () -> Unit) {

    val isSelected = text == selected

    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) Color(0xFF6200EE) else Color.LightGray
        ),
        modifier = Modifier.padding(4.dp)
    ) {
        Text(
            text = text,
            color = Color.White
        )
    }
}
@Composable
fun TaskItem(task: Task, onToggle: () -> Unit) {

    val bgColor by animateColorAsState(
        if (task.isDone) Color(0xFFB2FF59) else Color(0xFFFFCDD2)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .background(bgColor)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Checkbox(
            checked = task.isDone,
            onCheckedChange = { onToggle() }
        )

        Text(
            text = task.name,
            textDecoration = if (task.isDone) TextDecoration.LineThrough else null
        )
    }
}