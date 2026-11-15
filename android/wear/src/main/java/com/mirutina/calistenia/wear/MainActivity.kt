package com.mirutina.calistenia.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.mirutina.calistenia.wear.data.Almacen
import com.mirutina.calistenia.wear.ui.MiRutinaApp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val guardado by Almacen.flujo(applicationContext).collectAsState(initial = null)
            val scope = rememberCoroutineScope()
            MiRutinaApp(guardado) { modo -> scope.launch { Almacen.guardarModo(applicationContext, modo) } }
        }
    }
}
