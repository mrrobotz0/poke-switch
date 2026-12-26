package com.pokeswitch.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val Bg = Color(0xFF090D18)
private val Panel = Color(0xFF151D30)
private val Muted = Color(0xFF9BA8C3)
private val Cyan = Color(0xFF55D6FF)
private val Violet = Color(0xFF9B7BFF)

data class GameAccount(
    val id: Long,
    val name: String,
    val provider: String,
    val favorite: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PokeSwitchApp() }
    }
}

@Composable
fun PokeSwitchApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("poke_switch", 0) }
    val accounts = remember {
        mutableStateListOf<GameAccount>().apply {
            val raw = prefs.getString("accounts", "[]") ?: "[]"
            runCatching {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(GameAccount(o.getLong("id"), o.getString("name"),
                        o.getString("provider"), o.optBoolean("favorite", false)))
                }
            }
        }
    }
    fun persist() {
        val arr = JSONArray()
        accounts.forEach { a ->
            arr.put(JSONObject().put("id", a.id).put("name", a.name)
                .put("provider", a.provider).put("favorite", a.favorite))
        }
        prefs.edit().putString("accounts", arr.toString()).apply()
    }

    var query by remember { mutableStateOf("") }
    var providerFilter by remember { mutableStateOf("Todas") }
    var showAdd by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<GameAccount?>(null) }

    val filtered = accounts.filter {
        (providerFilter == "Todas" || it.provider == providerFilter) &&
        it.name.contains(query, ignoreCase = true)
    }.sortedWith(compareByDescending<GameAccount> { it.favorite }.thenBy { it.name.lowercase() })

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg, surface = Panel, primary = Cyan,
            secondary = Violet, onBackground = Color.White, onSurface = Color.White
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
            Box(Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                    Spacer(Modifier.height(24.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(48.dp).background(
                                Brush.linearGradient(listOf(Cyan, Violet)), RoundedCornerShape(16.dp)
                            ), contentAlignment = Alignment.Center
                        ) { Text("⚡", fontSize = 25.sp) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("POKÉ SWITCH", fontWeight = FontWeight.Black, fontSize = 20.sp, letterSpacing = 1.5.sp)
                            Text("TU CENTRO DE CUENTAS", color = Muted, fontSize = 10.sp, letterSpacing = 1.8.sp)
                        }
                        Surface(color = Color(0xFF173B39), shape = CircleShape) {
                            Text("ANDROID", Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                color = Color(0xFF72E6C2), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(26.dp))
                    Box(
                        Modifier.fillMaxWidth().background(
                            Brush.linearGradient(listOf(Color(0xFF202D50), Color(0xFF292044))),
                            RoundedCornerShape(24.dp)
                        ).padding(20.dp)
                    ) {
                        Column {
                            Text("Tus aventuras,\ntus cuentas.", fontSize = 27.sp, lineHeight = 32.sp,
                                fontWeight = FontWeight.ExtraBold)
                            Spacer(Modifier.height(8.dp))
                            Text("${accounts.size} cuentas guardadas", color = Muted, fontSize = 13.sp)
                            Spacer(Modifier.height(18.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.weight(1f).height(5.dp).background(Color(0xFF3B4561), CircleShape)) {
                                    Box(Modifier.fillMaxWidth((accounts.size / 20f).coerceIn(0f, 1f))
                                        .fillMaxHeight().background(Brush.horizontalGradient(listOf(Cyan, Violet)), CircleShape))
                                }
                                Spacer(Modifier.width(10.dp))
                                Text("${accounts.size}/20+", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("MIS CUENTAS", fontSize = 12.sp, letterSpacing = 1.6.sp,
                            color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        TextButton(onClick = { showAdd = true }) {
                            Icon(Icons.Default.Add, null, tint = Cyan)
                            Text("Añadir", color = Cyan, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(horizontal = 13.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, null, tint = Muted)
                        Spacer(Modifier.width(8.dp))
                        BasicTextField(value = query, onValueChange = { query = it },
                            modifier = Modifier.weight(1f), singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                            decorationBox = { inner ->
                                if (query.isEmpty()) Text("Buscar cuenta...", color = Muted, fontSize = 14.sp)
                                inner()
                            })
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf("Todas", "Google", "Facebook", "Club Pokémon").forEach { p ->
                            val active = providerFilter == p
                            Surface(
                                color = if (active) Color(0xFF24445C) else Panel,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.clickable { providerFilter = p }
                            ) {
                                Text(p, Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                    color = if (active) Cyan else Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    if (filtered.isEmpty()) {
                        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("✦", fontSize = 34.sp, color = Violet)
                                Text(if (accounts.isEmpty()) "Aún no tienes cuentas" else "No hay resultados",
                                    fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text("Añade una cuenta para empezar", color = Muted, fontSize = 12.sp)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 18.dp)
                        ) {
                            items(filtered, key = { it.id }) { account ->
                                AccountCard(
                                    account = account,
                                    onSelect = { selected = account },
                                    onFavorite = {
                                        val i = accounts.indexOfFirst { it.id == account.id }
                                        if (i >= 0) accounts[i] = accounts[i].copy(favorite = !accounts[i].favorite)
                                        persist()
                                    },
                                    onDelete = { accounts.removeAll { it.id == account.id }; persist() }
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            val launch = context.packageManager.getLaunchIntentForPackage("com.nianticlabs.pokemongo")
                            if (launch != null) context.startActivity(launch)
                            else android.widget.Toast.makeText(context, "Instala Pokémon GO para abrirlo desde aquí.", android.widget.Toast.LENGTH_LONG).show()
                        },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).height(54.dp),
                        shape = RoundedCornerShape(17.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF246B64))
                    ) {
                        Text("ABRIR POKÉMON GO", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Default.ArrowForward, null)
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddAccountDialog(onDismiss = { showAdd = false }, onSave = { name, provider ->
            accounts.add(GameAccount(System.currentTimeMillis(), name, provider))
            persist()
            showAdd = false
        })
    }
    selected?.let { account ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text("Cuenta seleccionada") },
            text = { Text("Has seleccionado ${account.name}. Poké Switch puede abrir Pokémon GO, pero el inicio de sesión se completa dentro de la aplicación oficial.") },
            confirmButton = {
                TextButton(onClick = {
                    selected = null
                    val launch = context.packageManager.getLaunchIntentForPackage("com.nianticlabs.pokemongo")
                    if (launch != null) context.startActivity(launch)
                    else android.widget.Toast.makeText(context, "No se encuentra Pokémon GO instalado.", android.widget.Toast.LENGTH_LONG).show()
                }) { Text("Abrir Pokémon GO") }
            },
            dismissButton = { TextButton(onClick = { selected = null }) { Text("Cancelar") } },
            containerColor = Panel
        )
    }
}

@Composable
fun AccountCard(
    account: GameAccount,
    onSelect: () -> Unit,
    onFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (expanded) 1.015f else 1f, label = "cardScale")
    val accent = when (account.provider) {
        "Google" -> Color(0xFF70A7FF)
        "Facebook" -> Color(0xFF7E9BFF)
        else -> Color(0xFFFFB45E)
    }
    Surface(
        color = Panel, shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().scale(scale).animateContentSize()
            .clickable { expanded = !expanded }
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).background(accent.copy(alpha = .14f), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center) {
                    Text(when (account.provider) { "Google" -> "G"; "Facebook" -> "f"; else -> "⚡" },
                        color = accent, fontSize = 19.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(account.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(account.provider, color = Muted, fontSize = 11.sp)
                }
                IconButton(onClick = onFavorite) {
                    Icon(if (account.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        null, tint = if (account.favorite) Color(0xFFFF7195) else Muted)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, null, tint = Muted)
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = Color(0xFF29334A))
                    Spacer(Modifier.height(8.dp))
                    Text("Acceso guardado · sin contraseña", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onSelect, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF263B59)),
                        shape = RoundedCornerShape(12.dp)) {
                        Text("Seleccionar esta cuenta")
                    }
                }
            }
        }
    }
}

@Composable
fun AddAccountDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf("Google") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva cuenta") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it },
                    label = { Text("Nombre de la cuenta") }, singleLine = true)
                Text("Método de acceso", color = Muted, fontSize = 12.sp)
                listOf("Google", "Facebook", "Club Pokémon").forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable { provider = option }) {
                        RadioButton(selected = provider == option, onClick = { provider = option })
                        Text(option)
                    }
                }
                Text("No introduzcas aquí tu contraseña. El acceso se realiza en Pokémon GO.",
                    color = Muted, fontSize = 11.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onSave(name.trim(), provider) },
                enabled = name.isNotBlank()) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        containerColor = Panel
    )
}
