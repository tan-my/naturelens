package com.example.a209895_tanzubin_drnazatul_lab05

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
// Imports from your new UI folder
import com.example.a209895_tanzubin_drnazatul_lab05.ui.NatureLensApp
import com.example.a209895_tanzubin_drnazatul_lab05.ui.theme.A209895_TanZuBin_DrNazatul_Lab04Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A209895_TanZuBin_DrNazatul_Lab04Theme {
                NatureLensApp()
            }
        }
    }
}

// Keeping the preview here so you can easily see it when opening MainActivity
@Preview(showBackground = true)
@Composable
fun NatureLensPreview() {
    A209895_TanZuBin_DrNazatul_Lab04Theme {
        NatureLensApp()
    }
}