package com.pokelevel.ai

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.floor
import kotlin.math.pow

private const val PREFS = "pokelevel_data"
private const val KEY_POKEMON = "pokemon_list"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = androidx.compose.ui.graphics.Color(0xFF7050A5))) { PokéLevelApp(this) } }
    }
}

private enum class Growth(val label: String) {
    ERRATIC("Erratic"), FAST("Fast"), MEDIUM_FAST("Medium Fast"), MEDIUM_SLOW("Medium Slow"), SLOW("Slow"), FLUCTUATING("Fluctuating");

    fun totalAt(level: Int): Long {
        val n = level.coerceIn(1, 100).toLong()
        val n3 = n * n * n
        val result = when (this) {
            ERRATIC -> when {
                n <= 50 -> n3 * (100 - n) / 50
                n <= 68 -> n3 * (150 - n) / 100
                n <= 98 -> n3 * ((1911 - 10 * n) / 3) / 500
                else -> n3 * (160 - n) / 100
            }
            FAST -> 4 * n3 / 5
            MEDIUM_FAST -> n3
            MEDIUM_SLOW -> (6 * n3 / 5 - 15 * n * n + 100 * n - 140).coerceAtLeast(0)
            SLOW -> 5 * n3 / 4
            FLUCTUATING -> when {
                n <= 15 -> n3 * ((n + 1) / 3 + 24) / 50
                n <= 36 -> n3 * (n + 14) / 50
                else -> n3 * (n / 2 + 32) / 50
            }
        }
        return result.coerceAtLeast(0)
    }
}

private data class PocketMon(
    val id: Long,
    val name: String,
    val level: Int,
    val xp: Long,
    val growth: Growth,
    val region: String,
    val inTeam: Boolean
)

private fun estimateXp(
    baseExp: Int, foeLevel: Int, count: Int, participants: Int,
    trainer: Boolean, expShare: Boolean, luckyEgg: Boolean, traded: Boolean, donor: Boolean
): Long {
    // Approximation based on the classic base-yield x defeated-level / 7 structure.
    // Bonus stacking and rounding can differ in PokeMMO; this is deliberately labelled an estimate.
    var perFoe = floor((baseExp.coerceAtLeast(1).toDouble() * foeLevel.coerceIn(1, 100)) / 7.0)
    if (trainer) perFoe = floor(perFoe * 1.5)
    perFoe = floor(perFoe / participants.coerceIn(1, 6))
    if (expShare) perFoe = floor(perFoe * 0.5)
    if (luckyEgg) perFoe = floor(perFoe * 1.5)
    if (traded) perFoe = floor(perFoe * 1.5)
    if (donor) perFoe = floor(perFoe * 1.25)
    return (perFoe.toLong().coerceAtLeast(1) * count.coerceIn(1, 100)).coerceAtLeast(1)
}

private fun loadPokemon(context: Context): MutableList<PocketMon> {
    val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_POKEMON, "[]") ?: "[]"
    val result = mutableListOf<PocketMon>()
    try {
        val arr = JSONArray(raw)
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            result.add(PocketMon(o.getLong("id"), o.getString("name"), o.getInt("level"), o.getLong("xp"), Growth.valueOf(o.getString("growth")), o.optString("region", "Kanto"), o.optBoolean("inTeam", false)))
        }
    } catch (_: Exception) { }
    return result
}

private fun savePokemon(context: Context, list: List<PocketMon>) {
    val arr = JSONArray()
    list.forEach { p ->
        arr.put(JSONObject().put("id", p.id).put("name", p.name).put("level", p.level).put("xp", p.xp).put("growth", p.growth.name).put("region", p.region).put("inTeam", p.inTeam))
    }
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_POKEMON, arr.toString()).apply()
}

@Composable
private fun PokéLevelApp(context: Context) {
    val pokemon = remember { mutableStateListOf<PocketMon>().apply { addAll(loadPokemon(context)) } }
    var tab by remember { mutableStateOf(0) }
    var selectedId by remember { mutableStateOf<Long?>(null) }
    var name by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("5") }
    var growth by remember { mutableStateOf(Growth.MEDIUM_FAST) }
    var region by remember { mutableStateOf("Kanto") }
    var status by remember { mutableStateOf("") }
    var pcFilter by remember { mutableStateOf("Tutti") }

    fun persist() = savePokemon(context, pokemon)
    val selected = pokemon.firstOrNull { it.id == selectedId }

    Scaffold(bottomBar = {
        NavigationBar {
            NavigationBarItem(selected = tab == 0, onClick = { tab = 0 }, icon = { Text("♙") }, label = { Text("PC") })
            NavigationBarItem(selected = tab == 1, onClick = { tab = 1 }, icon = { Text("＋") }, label = { Text("Aggiungi") })
            NavigationBarItem(selected = tab == 2, onClick = { tab = 2 }, icon = { Text("⚔") }, label = { Text("Stima XP") })
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("PokéLevel AI", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text("PokeMMO companion · versione 0.2", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            when (tab) {
                0 -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Pokémon", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text("${pokemon.size} registrati", color = MaterialTheme.colorScheme.primary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Tutti", "Squadra", "PC").forEach { filter ->
                            FilterChip(selected = pcFilter == filter, onClick = { pcFilter = filter }, label = { Text(filter) })
                        }
                    }
                    val visiblePokemon = pokemon.filter { when (pcFilter) { "Squadra" -> it.inTeam; "PC" -> !it.inTeam; else -> true } }
                    if (visiblePokemon.isEmpty()) {
                        Card { Column(Modifier.padding(18.dp)) { Text(if (pokemon.isEmpty()) "Il PC è vuoto." else "Nessun Pokémon in questa sezione.", fontWeight = FontWeight.Bold); Text("Aggiungi Pokémon dalla scheda Aggiungi oppure cambia filtro.") } }
                    }
                    if (status.isNotBlank()) Text(status, color = MaterialTheme.colorScheme.primary)
                    visiblePokemon.forEach { p ->
                        Card(onClick = { selectedId = p.id; tab = 2 }) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(p.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(if (p.inTeam) "SQUADRA" else "PC", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                                Text("Livello ${p.level} · ${p.region} · ${p.growth.label}")
                                val next = if (p.level < 100) p.growth.totalAt(p.level + 1) else p.xp
                                val current = p.growth.totalAt(p.level)
                                val progress = if (p.level >= 100 || next <= current) 1f else ((p.xp - current).toFloat() / (next - current).toFloat()).coerceIn(0f, 1f)
                                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                                Text(if (p.level >= 100) "Livello massimo" else "${p.xp} XP totali · ${"%.0f".format(progress * 100)}% verso il prossimo livello", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = {
                                        val idx = pokemon.indexOfFirst { it.id == p.id }
                                        if (idx >= 0) {
                                            if (!p.inTeam && pokemon.count { it.inTeam } >= 6) status = "La squadra è già completa: massimo 6 Pokémon."
                                            else { pokemon[idx] = p.copy(inTeam = !p.inTeam); persist(); status = "Posizione aggiornata." }
                                        }
                                    }) { Text(if (p.inTeam) "Sposta nel PC" else "Metti in squadra") }
                                    TextButton(onClick = { pokemon.removeAll { it.id == p.id }; if (selectedId == p.id) selectedId = null; persist() }) { Text("Rimuovi") }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    Text("Registra un Pokémon", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(name, { name = it }, label = { Text("Nome Pokémon") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(level, { level = it.filter(Char::isDigit).take(3) }, label = { Text("Livello attuale (1–100)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    DropdownField("Gruppo di crescita", Growth.values().map { it.label }, growth.label) { value -> growth = Growth.values().first { it.label == value } }
                    DropdownField("Regione", listOf("Kanto", "Johto", "Hoenn", "Sinnoh", "Unova"), region) { region = it }
                    Button(onClick = {
                        val l = level.toIntOrNull()
                        if (name.isBlank() || l == null || l !in 1..100) status = "Inserisci un nome e un livello valido da 1 a 100."
                        else {
                            val mon = PocketMon(System.currentTimeMillis(), name.trim(), l, growth.totalAt(l), growth, region, pokemon.count { it.inTeam } < 6)
                            pokemon.add(mon); persist(); name = ""; level = "5"; status = "${mon.name} aggiunto al PC${if (mon.inTeam) " e alla squadra" else ""}."
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Aggiungi al PC") }
                    if (status.isNotBlank()) Text(status, color = MaterialTheme.colorScheme.primary)
                    Text("Il deposito non ha un limite di Pokémon. La squadra è limitata a 6.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                else -> {
                    Text("Stima esperienza", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    if (pokemon.isEmpty()) Text("Prima aggiungi un Pokémon nel PC.")
                    else {
                        DropdownField("Pokémon da allenare", pokemon.map { "${it.name} · Lv.${it.level}" }, selected?.let { "${it.name} · Lv.${it.level}" } ?: "Seleziona") { value -> selectedId = pokemon.first { "${it.name} · Lv.${it.level}" == value }.id }
                        if (selected != null) {
                            XpEstimator(selected, onApply = { amount ->
                                val idx = pokemon.indexOfFirst { it.id == selected.id }
                                if (idx >= 0) {
                                    val newXp = selected.xp + amount
                                    var newLevel = selected.level
                                    while (newLevel < 100 && newXp >= selected.growth.totalAt(newLevel + 1)) newLevel++
                                    pokemon[idx] = selected.copy(xp = newXp, level = newLevel)
                                    persist(); status = "${selected.name}: +$amount XP · ora livello $newLevel"
                                }
                            })
                            if (status.isNotBlank()) Text(status, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Text("La stima usa una formula base indicativa (resa base × livello avversario ÷ 7) e i moltiplicatori selezionati. Le regole di distribuzione/arrotondamento di PokeMMO possono differire: confronta i risultati con il gioco e correggi gli XP se necessario.", Modifier.padding(14.dp), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun DropdownField(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text(selected, modifier = Modifier.weight(1f)); Text("▾") }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); expanded = false }) }
            }
        }
    }
}

@Composable
private fun XpEstimator(mon: PocketMon, onApply: (Long) -> Unit) {
    var baseExp by remember { mutableStateOf("64") }
    var foeLevel by remember { mutableStateOf("20") }
    var count by remember { mutableStateOf("1") }
    var participants by remember { mutableStateOf("1") }
    var trainer by remember { mutableStateOf(false) }
    var share by remember { mutableStateOf(false) }
    var egg by remember { mutableStateOf(false) }
    var traded by remember { mutableStateOf(false) }
    var donor by remember { mutableStateOf(false) }
    val estimate = estimateXp(baseExp.toIntOrNull() ?: 1, foeLevel.toIntOrNull() ?: 1, count.toIntOrNull() ?: 1, participants.toIntOrNull() ?: 1, trainer, share, egg, traded, donor)
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text("Allenamento di ${mon.name}", fontWeight = FontWeight.Bold)
        OutlinedTextField(baseExp, { baseExp = it.filter(Char::isDigit).take(4) }, label = { Text("Base EXP dell'avversario") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(foeLevel, { foeLevel = it.filter(Char::isDigit).take(3) }, label = { Text("Livello avversario") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(count, { count = it.filter(Char::isDigit).take(3) }, label = { Text("Avversari sconfitti") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(participants, { participants = it.filter(Char::isDigit).take(1) }, label = { Text("Pokémon che hanno partecipato (1–6)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        CheckRow("Battaglia contro allenatore (stima ×1,5)", trainer) { trainer = it }
        CheckRow("Tiene Exp. Share (stima ×0,5)", share) { share = it }
        CheckRow("Lucky Egg (stima ×1,5)", egg) { egg = it }
        CheckRow("Pokémon ricevuto tramite scambio (stima ×1,5)", traded) { traded = it }
        CheckRow("Bonus Donator (stima ×1,25)", donor) { donor = it }
        Card {
            Column(Modifier.padding(14.dp)) {
                Text("XP stimati", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("+$estimate", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                val newXp = mon.xp + estimate
                var newLevel = mon.level
                while (newLevel < 100 && newXp >= mon.growth.totalAt(newLevel + 1)) newLevel++
                Text("Livello previsto: ${mon.level} → $newLevel")
                Button(onClick = { onApply(estimate) }, modifier = Modifier.fillMaxWidth()) { Text("Applica XP al Pokémon") }
            }
        }
    }
}

@Composable
private fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked, onChange)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
