package com.pokelevel.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { Surface(Modifier.fillMaxSize()) { HomeScreen() } } }
    }
}

@Composable
private fun HomeScreen() {
    var pokemon by remember { mutableStateOf("Pikachu") }
    var level by remember { mutableStateOf("10") }
    var message by remember { mutableStateOf("Inserisci un Pokémon e il suo livello per iniziare.") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("PokéLevel AI", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text("Prototipo Android — versione 0.1")
        Spacer(Modifier.height(24.dp))
        TextField(value = pokemon, onValueChange = { pokemon = it }, label = { Text("Pokémon") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        TextField(value = level, onValueChange = { level = it.filter(Char::isDigit) }, label = { Text("Livello attuale") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            val parsed = level.toIntOrNull()
            message = if (pokemon.isBlank() || parsed == null || parsed !in 1..100) {
                "Controlla il nome e inserisci un livello da 1 a 100."
            } else {
                "$pokemon registrato al livello $parsed. Il simulatore sarà ampliato nelle prossime versioni."
            }
        }) { Text("Registra Pokémon") }
        Spacer(Modifier.height(20.dp))
        Text(message, style = MaterialTheme.typography.bodyLarge)
    }
}
