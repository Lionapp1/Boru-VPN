package app.boru.vpn

import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream

private val Ink = Color(0xFF080B12)
private val Panel = Color(0xFF121927)
private val Muted = Color(0xFF8D9AAF)
private val Mint = Color(0xFF5CE1B6)
private val Blue = Color(0xFF6D8BFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 11, 18)
        window.navigationBarColor = android.graphics.Color.rgb(8, 11, 18)
        setContent { BoruApp() }
    }
}

@Composable
private fun BoruApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var config by remember { mutableStateOf<Config?>(null) }
    var configName by remember { mutableStateOf("Henüz profil eklenmedi") }
    var connected by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Güvenli bağlantı için profil ekle") }
    var page by remember { mutableStateOf("Ana sayfa") }
    var selectedTab by remember { mutableIntStateOf(0) }
    val backend = remember { GoBackend(context.applicationContext) }
    val tunnel = remember {
        object : Tunnel {
            override fun getName() = "boru"
            override fun onStateChange(newState: Tunnel.State) {
                connected = newState == Tunnel.State.UP
            }
        }
    }

    LaunchedEffect(Unit) {
        try {
            val savedText = withContext(Dispatchers.IO) { ProfileVault.load(context) }
            if (savedText != null) {
                config = Config.parse(ByteArrayInputStream(savedText.toByteArray(Charsets.UTF_8)))
                configName = "Kaydedilmiş WireGuard profili"
                message = "Şifreli profil güvenli depodan yüklendi."
            }
            connected = withContext(Dispatchers.IO) { backend.getState(tunnel) == Tunnel.State.UP }
        } catch (e: Exception) {
            message = "Profil yüklenemedi: ${e.localizedMessage ?: "Dosya bozuk veya okunamıyor"}"
        }
    }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val text = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                            ?: error("Dosya okunamadı")
                    }
                    val parsed = withContext(Dispatchers.IO) {
                        val validated = Config.parse(ByteArrayInputStream(text.toByteArray(Charsets.UTF_8)))
                        ProfileVault.save(context, text)
                        validated
                    }
                    config = parsed
                    configName = uri.lastPathSegment?.substringAfterLast('/') ?: "WireGuard profili"
                    message = "Profil doğrulandı ve cihazda şifreli olarak saklandı."
                } catch (e: Exception) {
                    message = "Profil içe aktarılamadı: ${e.localizedMessage ?: "Geçersiz yapılandırma"}"
                }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == android.app.Activity.RESULT_OK) {
            scope.launch {
                busy = true
                try {
                    withContext(Dispatchers.IO) { backend.setState(tunnel, Tunnel.State.UP, config) }
                    connected = true
                    message = "WireGuard tüneli etkin"
                } catch (e: Exception) {
                    message = e.localizedMessage ?: "Bağlantı başlatılamadı"
                } finally { busy = false }
            }
        } else message = "VPN izni verilmedi"
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Mint, secondary = Blue, background = Ink, surface = Panel,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = Color.White) {
                    listOf("Ana sayfa", "Sunucular", "Güvenlik", "Ayarlar").forEachIndexed { index, title ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index; page = title },
                            icon = { Text(listOf("⌂", "◎", "◈", "⚙")[index], fontSize = 20.sp) },
                            label = { Text(title, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Mint, indicatorColor = Color(0xFF203B3A), selectedTextColor = Mint, unselectedTextColor = Muted)
                        )
                    }
                }
            }
        ) { padding ->
            AnimatedContent(targetState = page, label = "page", modifier = Modifier.padding(padding)) { current ->
                when (current) {
                    "Ana sayfa" -> HomeScreen(
                        connected, busy, config != null, configName, message,
                        onImport = { filePicker.launch(arrayOf("*/*")) },
                        onConnect = {
                            if (connected) {
                                scope.launch {
                                    busy = true
                                    try {
                                        withContext(Dispatchers.IO) { backend.setState(tunnel, Tunnel.State.DOWN, null) }
                                        connected = false
                                        message = "Bağlantı kesildi"
                                    } catch (e: Exception) { message = e.localizedMessage ?: "Bağlantı kesilemedi" }
                                    finally { busy = false }
                                }
                            } else if (config == null) {
                                message = "Önce bir .conf WireGuard profili eklemelisin"
                            } else {
                                val intent: Intent? = VpnService.prepare(context)
                                if (intent != null) permissionLauncher.launch(intent)
                                else scope.launch {
                                    busy = true
                                    try {
                                        withContext(Dispatchers.IO) { backend.setState(tunnel, Tunnel.State.UP, config) }
                                        connected = true
                                        message = "WireGuard tüneli etkin"
                                    } catch (e: Exception) { message = e.localizedMessage ?: "Bağlantı başlatılamadı" }
                                    finally { busy = false }
                                }
                            }
                        }
                    )
                    "Sunucular" -> InfoScreen("Sunucu profilleri", "BÖRÜ VPN şu anda içe aktardığın WireGuard sunucu profillerini kullanır. Ülke sunucuları, gerçek sunucu altyapısı kurulduğunda eklenecek.", "＋", "WireGuard profili ekle") { filePicker.launch(arrayOf("*/*")) }
                    "Güvenlik" -> InfoScreen("Güvenlik merkezi", "Tünel trafiği WireGuard protokolüyle şifrelenir. Kill Switch ve uygulama bazlı yönlendirme seçenekleri sonraki sürümde yapılandırılacak.", "盾", "Profil durumunu kontrol et") { message = if (config != null) "Profil yüklü" else "Henüz profil yok" }
                    else -> InfoScreen("Ayarlar", "BÖRÜ VPN • Sürüm 0.1.0\n\nGizlilik odaklı, açık kaynaklı VPN istemcisi.", "⚙", "GitHub deposu") { message = "github.com/Lionapp1/Boru-VPN" }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    connected: Boolean, busy: Boolean, hasConfig: Boolean, configName: String, message: String,
    onImport: () -> Unit, onConnect: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Ink),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("BÖRÜ", fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp, color = Color.White)
                    Text("GİZLİLİK SENİN KONTROLÜNDE", fontSize = 9.sp, color = Muted, letterSpacing = 1.5.sp)
                }
                Box(Modifier.size(44.dp).background(Color(0xFF1B2A35), CircleShape), contentAlignment = Alignment.Center) {
                    Text("B", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Mint)
                }
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF172D35), Color(0xFF151D31), Panel)), RoundedCornerShape(28.dp)).padding(22.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(if (connected) "KORUMA AKTİF" else "BAĞLANTI DURUMU", color = if (connected) Mint else Muted, fontSize = 11.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(22.dp))
                    val scale by animateFloatAsState(if (busy) 0.94f else 1f, label = "connectScale")
                    Box(
                        Modifier.size(164.dp).scale(scale).background(Brush.radialGradient(listOf(Color(0xFF24574F), Color(0xFF162B36), Color(0xFF182131))), CircleShape)
                            .clickable(enabled = !busy, onClick = onConnect),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(Modifier.size(132.dp).background(if (connected) Color(0xFF1B6A59) else Color(0xFF24334A), CircleShape), contentAlignment = Alignment.Center) {
                            Text(if (busy) "…" else if (connected) "✓" else "⏻", fontSize = 48.sp, color = if (connected) Mint else Color.White)
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(if (busy) "İşleniyor…" else if (connected) "Bağlantı güvenli" else "Bağlan", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text(if (connected) "WireGuard tüneli çalışıyor" else "Tek dokunuşla güvenli tünelini başlat", color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = onConnect, enabled = !busy, colors = ButtonDefaults.buttonColors(containerColor = if (connected) Color(0xFF4A2931) else Mint, contentColor = if (connected) Color(0xFFFFA7B2) else Ink), modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
                        Text(if (busy) "LÜTFEN BEKLE" else if (connected) "BAĞLANTIYI KES" else "GÜVENLİ BAĞLAN", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard("ŞİFRELEME", "WireGuard", "Modern protokol", Modifier.weight(1f))
                MetricCard("DURUM", if (connected) "Aktif" else "Hazır değil", if (connected) "Tünel açık" else "Bağlantı kapalı", Modifier.weight(1f))
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(20.dp)).padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("◉", color = Mint, fontSize = 19.sp)
                    Spacer(Modifier.width(10.dp))
                    Text("SUNUCU PROFİLİ", fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
                    Spacer(Modifier.weight(1f))
                    Text(if (hasConfig) "HAZIR" else "EKLENMEDİ", color = if (hasConfig) Mint else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                Text(configName, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Text("Kendi WireGuard .conf dosyanı içe aktar", fontSize = 11.sp, color = Muted)
                Spacer(Modifier.height(15.dp))
                OutlinedButton(onClick = onImport, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Mint)) {
                    Text(if (hasConfig) "BAŞKA PROFİL İÇE AKTAR" else "＋  PROFİL İÇE AKTAR")
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().background(Color(0xFF1C2B2B), RoundedCornerShape(14.dp)).padding(14.dp), verticalAlignment = Alignment.Top) {
                Text("i", color = Mint, fontWeight = FontWeight.Black)
                Spacer(Modifier.width(10.dp))
                Text(message, color = Color(0xFFB8C9C7), fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
        item { Text("BÖRÜ VPN • Açık kaynak • v0.1.0", color = Color(0xFF596579), fontSize = 10.sp, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
    }
}

@Composable
private fun MetricCard(title: String, value: String, detail: String, modifier: Modifier = Modifier) {
    Column(modifier.background(Panel, RoundedCornerShape(18.dp)).padding(15.dp)) {
        Text(title, color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(8.dp))
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(detail, color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun InfoScreen(title: String, description: String, symbol: String, action: String, onAction: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Ink).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("BÖRÜ VPN", color = Mint, fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text(title, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(22.dp)).padding(20.dp)) {
            Text(symbol, color = Mint, fontSize = 30.sp)
            Spacer(Modifier.height(14.dp))
            Text(description, color = Color(0xFFB4C0D0), fontSize = 14.sp, lineHeight = 23.sp)
        }
        OutlinedButton(onClick = onAction, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Mint), shape = RoundedCornerShape(14.dp)) {
            Text(action, fontWeight = FontWeight.Bold)
        }
    }
}
