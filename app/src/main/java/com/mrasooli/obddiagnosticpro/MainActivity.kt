package com.mrasooli.obddiagnosticpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarkTeal = Color(0xFF006064)
private val DeepTeal = Color(0xFF00838F)
private val Turquoise = Color(0xFF26C6DA)
private val IceWhite = Color(0xFFE0F7FA)
private val Aqua = Color(0xFF4DD0E1)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ObdNovinApp() }
    }
}

private enum class Page { Home, Connect, Live, Faults, Modules, Settings }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ObdNovinApp() {
    var page by remember { mutableStateOf(Page.Home) }
    var persian by remember { mutableStateOf(false) }
    var theme by remember { mutableStateOf("system") }
    val systemDark = isSystemInDarkTheme()
    val dark = when (theme) { "dark" -> true; "light" -> false; else -> systemDark }
    val scheme = if (dark) darkColorScheme(
        primary = Turquoise, secondary = Aqua, background = Color(0xFF071E20),
        surface = Color(0xFF102D30), onPrimary = Color(0xFF002F33),
        onBackground = IceWhite, onSurface = IceWhite
    ) else lightColorScheme(
        primary = DarkTeal, secondary = DeepTeal, background = IceWhite,
        surface = Color.White, onPrimary = Color.White, onBackground = DarkTeal,
        onSurface = DarkTeal
    )
    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("OBD Novin", fontWeight = FontWeight.Bold) },
                    actions = {
                        IconButton(onClick = { page = Page.Settings }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    val destinations = listOf(
                        Page.Home to (if (persian) "خانه" else "Home"),
                        Page.Connect to (if (persian) "اتصال" else "Connect"),
                        Page.Live to (if (persian) "زنده" else "Live"),
                        Page.Faults to (if (persian) "خطاها" else "Faults"),
                        Page.Modules to (if (persian) "واحدها" else "ECUs")
                    )
                    destinations.forEach { (dest, label) ->
                        NavigationBarItem(
                            selected = page == dest,
                            onClick = { page = dest },
                            icon = {
                                Icon(
                                    when (dest) {
                                        Page.Home -> Icons.Default.Dashboard
                                        Page.Connect -> Icons.Default.Bluetooth
                                        Page.Live -> Icons.Default.Speed
                                        Page.Faults -> Icons.Default.Warning
                                        else -> Icons.Default.AccountTree
                                    }, contentDescription = label
                                )
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when (page) {
                    Page.Home -> Home(persian) { page = it }
                    Page.Connect -> Connect(persian)
                    Page.Live -> Live(persian)
                    Page.Faults -> Faults(persian)
                    Page.Modules -> Modules(persian)
                    Page.Settings -> Settings(persian, { persian = it }, theme, { theme = it })
                }
            }
        }
    }
}

@Composable
private fun Home(fa: Boolean, navigate: (Page) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkTeal),
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (fa) "عیب‌یابی هوشمند خودرو" else "SMART VEHICLE DIAGNOSTICS",
                        color = Aqua, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(if (fa) "خودرو را به دستگاه OBD متصل کنید" else "Connect your vehicle",
                        color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(if (fa) "اطلاعات و خطاهای ECU را بررسی کنید" else "Explore supported vehicle data and diagnostic systems",
                        color = IceWhite)
                    Button(onClick = { navigate(Page.Connect) }) {
                        Icon(Icons.Default.Bluetooth, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (fa) "اتصال آداپتور" else "Connect adapter")
                    }
                }
            }
        }
        item { Text(if (fa) "ابزارهای عیب‌یابی" else "Diagnostic tools", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        item {
            ToolCard(if (fa) "داده‌های زنده" else "Live data", if (fa) "پارامترهای استاندارد موتور" else "Standard engine parameters", Icons.Default.Speed) { navigate(Page.Live) }
        }
        item {
            ToolCard(if (fa) "کدهای خطا" else "Fault codes", if (fa) "خواندن و بررسی DTC" else "Read and review diagnostic trouble codes", Icons.Default.Warning) { navigate(Page.Faults) }
        }
        item {
            ToolCard(if (fa) "واحدهای خودرو" else "Vehicle modules", if (fa) "ECM، ABS، SRS و سایر واحدها" else "ECM, ABS, SRS and other systems", Icons.Default.AccountTree) { navigate(Page.Modules) }
        }
        item {
            Text(
                if (fa) "توجه: پشتیبانی از هر واحد به خودرو، پروتکل و سخت‌افزار آداپتور بستگی دارد."
                else "Note: module access depends on the vehicle, protocol and adapter hardware. Unsupported systems will not be reported as scanned.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun ToolCard(title: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector, click: () -> Unit) {
    Card(onClick = click, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold)
                Text(detail, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.Default.ChevronRight, null)
        }
    }
}

@Composable
private fun Connect(fa: Boolean) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(if (fa) "اتصال بلوتوث" else "Bluetooth connection", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(if (fa) "آداپتور ELM327 خود را از تنظیمات بلوتوث گوشی جفت کنید." else "Pair your ELM327 adapter in Android Bluetooth settings, then select it when device discovery is implemented.")
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (fa) "وضعیت اتصال" else "Connection status", fontWeight = FontWeight.Bold)
                Text(if (fa) "متصل نیست" else "Not connected", color = MaterialTheme.colorScheme.secondary)
                Text(if (fa) "کشف دستگاه و تبادل فرمان هنوز در حال توسعه است." else "Bluetooth discovery, adapter session handling and ELM327 command exchange are not implemented in this starter build.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun Live(fa: Boolean) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(if (fa) "داده‌های زنده" else "Live data", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(if (fa) "پس از اتصال و دریافت PID واقعی، مقادیر نمایش داده می‌شوند." else "Live values will appear after a real adapter connection and supported PID polling.")
        listOf("Engine RPM" to "rpm", "Vehicle speed" to "km/h", "Coolant temperature" to "°C", "Engine load" to "%", "Control module voltage" to "V").forEach { (name, unit) ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (fa) name else name, Modifier.weight(1f))
                    Text("— $unit", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun Faults(fa: Boolean) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(if (fa) "کدهای خطا" else "Diagnostic trouble codes", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (fa) "هنوز اسکن انجام نشده است" else "No scan performed", fontWeight = FontWeight.Bold)
                Text(if (fa) "خواندن و پاک‌کردن کدها پس از پیاده‌سازی ارتباط واقعی با ECU فعال می‌شود." else "DTC reading and clearing will be enabled only after real ECU communication is implemented.")
            }
        }
    }
}

@Composable
private fun Modules(fa: Boolean) {
    val systems = listOf("ECM" to "Engine control", "TCU" to "Transmission", "ABS / ESP" to "Braking system", "SRS" to "Airbag system", "BCM" to "Body control", "TPMS" to "Tire pressure", "EPS" to "Power steering", "IPC" to "Instrument cluster")
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(if (fa) "واحدهای خودرو" else "Vehicle systems", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(if (fa) "همه واحدها تا دریافت پاسخ واقعی، اسکن‌نشده هستند." else "All modules remain unverified until an actual ECU response is received.", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(systems.size) { index ->
                val (code, description) = systems[index]
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Memory, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(code, fontWeight = FontWeight.Bold)
                            Text(description, style = MaterialTheme.typography.bodySmall)
                        }
                        AssistChip(onClick = {}, label = { Text(if (fa) "اسکن نشده" else "Not scanned") })
                    }
                }
            }
        }
    }
}

@Composable
private fun Settings(fa: Boolean, setFa: (Boolean) -> Unit, theme: String, setTheme: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(if (fa) "تنظیمات" else "Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(if (fa) "زبان برنامه" else "App language", fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(selected = !fa, onClick = { setFa(false) }, label = { Text("English") })
            FilterChip(selected = fa, onClick = { setFa(true) }, label = { Text("فارسی") })
        }
        Text(if (fa) "پوسته برنامه" else "Appearance", fontWeight = FontWeight.Bold)
        listOf("system" to (if (fa) "پیش‌فرض سیستم" else "System default"), "light" to (if (fa) "روشن" else "Light"), "dark" to (if (fa) "تیره" else "Dark")).forEach { (value, label) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = theme == value, onClick = { setTheme(value) })
                Text(label)
            }
        }
        Text(if (fa) "نسخه آغازین — ارتباط کامل OBD و اسکن اختصاصی سازندگان هنوز پیاده‌سازی نشده است." else "Starter release — full OBD communication and manufacturer-specific scans are not implemented yet.", style = MaterialTheme.typography.bodySmall)
    }
}
