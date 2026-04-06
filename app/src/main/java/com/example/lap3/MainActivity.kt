package com.example.lap3

import android.R.attr.value
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lap3.ui.theme.Lap3Theme
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lap3Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    GetLayout(
                        title = "Trang Chu",
                        innerPadding=innerPadding

                    )
                }
            }
        }
    }
}
@Preview
@Composable
fun GetLayout( title : String= " trang Chu ", innerPadding: PaddingValues= PaddingValues(0.dp))  {
    var count by rememberSaveable() { mutableIntStateOf(value=0) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GetTextTitle(count.toString() , innerPadding)
        Button (onClick= {

            count++

        }) {
            Text(text = " Click Me ")
        }
    }

}
@Composable
fun GetTextTitle(title : String= " trang Chu ", innerPadding: PaddingValues= PaddingValues(0.dp)){
    Text(
        text=title,
        modifier = Modifier.padding(innerPadding).fillMaxWidth(),
        fontSize = 30.sp,
        color=Color.Red,
        textAlign = TextAlign.Center
    )
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

