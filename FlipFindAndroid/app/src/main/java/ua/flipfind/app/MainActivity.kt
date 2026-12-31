package ua.flipfind.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowOutward
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.net.URLEncoder

private val Black = Color(0xFF080808)
private val Stroke = Color(0xFF303030)
private val Muted = Color(0xFF999999)
private val White = Color(0xFFF6F6F6)

private enum class Category(val title: String, val query: String, val subtitle: String) {
    SCREENS("Дисплеи", "дисплей телефон экран", "Запчасти и экраны для смартфонов"),
    WORKING("Рабочие телефоны", "телефон смартфон рабочий", "Телефоны в рабочем состоянии"),
    BROKEN("Нерабочие телефоны", "телефон нерабочий на запчасти", "Телефоны с дефектами и на запчасти"),
    DEALS("Выгодно для перепродажи", "смартфон телефон срочно дешево", "Объявления, которые стоит сравнить с рыночной ценой")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 8, 8)
        window.navigationBarColor = android.graphics.Color.rgb(8, 8, 8)
        setContent { FlipFindApp() }
    }
}

@Composable
private fun FlipFindApp() {
    var selected by remember { mutableStateOf(Category.SCREENS) }
    var search by remember { mutableStateOf("") }
    val context = LocalContext.current
    val query = (selected.query + " " + search).trim()
    val encoded = remember(query) { URLEncoder.encode(query, "UTF-8").replace("+", "-") }
    val url = "https://www.olx.ua/uk/list/q-$encoded/?search%5Border%5D=filter_float_price%3Aasc"

    MaterialTheme(colorScheme = darkColorScheme(background = Black, surface = Color(0xFF171717), primary = White, onPrimary = Black, onBackground = White, onSurface = White)) {
        Surface(Modifier.fillMaxSize(), color = Black) {
            Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF202020), Black, Black))).statusBarsPadding().padding(horizontal = 18.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 28.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("FLIP", fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                        Text("FIND", fontSize = 21.sp, fontWeight = FontWeight.Light, color = Muted, letterSpacing = 1.5.sp)
                    }
                    Surface(color = Color(0xFF242424), shape = CircleShape, border = BorderStroke(1.dp, Stroke)) {
                        Text("●  ВСЯ УКРАИНА", Modifier.padding(horizontal = 12.dp, vertical = 8.dp), fontSize = 10.sp, color = Color(0xFFDDDDDD), letterSpacing = .7.sp)
                    }
                }
                Text("SMART MARKET WATCH", color = Muted, fontSize = 10.sp, letterSpacing = 2.2.sp)
                Text("Находи дешевле.\nСравнивай умнее.", fontSize = 37.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.5).sp, modifier = Modifier.padding(top = 10.dp))
                Text("Четыре готовых поиска объявлений OLX по всей Украине.", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp, bottom = 20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                    StatTile("04", "поиска", Modifier.weight(1f))
                    StatTile("₴", "цены", Modifier.weight(1f))
                    StatTile("UA", "вся страна", Modifier.weight(1f))
                }
                Spacer(Modifier.height(20.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Category.values().forEach { category ->
                        val active = selected == category
                        Surface(color = if (active) White else Color(0xFF1A1A1A), shape = RoundedCornerShape(13.dp), border = BorderStroke(1.dp, if (active) White else Stroke), modifier = Modifier.clickable { selected = category }) {
                            Text(category.title, color = if (active) Black else Color(0xFFBBBBBB), fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp))
                        }
                    }
                }
                Spacer(Modifier.height(13.dp))
                Surface(color = Color(0xFF171717), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Stroke)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 13.dp)) {
                        Icon(Icons.Outlined.Search, null, tint = Muted, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(9.dp))
                        Box(Modifier.weight(1f)) {
                            if (search.isEmpty()) Text("Добавить модель, например iPhone 12…", color = Muted, fontSize = 13.sp)
                            BasicTextField(value = search, onValueChange = { search = it }, singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 13.sp), modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Surface(color = Color(0xFF191919), shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, Stroke), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("АКТИВНЫЙ ПОИСК", color = Muted, fontSize = 10.sp, letterSpacing = 1.7.sp)
                        Text(selected.title, fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                        Text(selected.subtitle, color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 7.dp))
                        Text("Запрос: $query", color = Color(0xFFCCCCCC), fontSize = 12.sp, modifier = Modifier.padding(top = 16.dp))
                        Spacer(Modifier.height(18.dp))
                        Surface(color = White, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().clickable {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }) {
                            Row(Modifier.padding(horizontal = 14.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                Text("Открыть объявления OLX", color = Black, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(7.dp))
                                Icon(Icons.Outlined.ArrowOutward, null, tint = Black, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("Важно", color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("Поиск бесплатный и без ключей. Объявления и актуальные цены загружаются на стороне OLX после нажатия кнопки. Приложение не показывает выдуманные карточки и не сканирует сайт в фоне.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 6.dp))
                Spacer(Modifier.weight(1f))
                Text("FLIPFIND  ·  БЕСПЛАТНЫЙ ПОИСК", color = Color(0xFF666666), fontSize = 9.sp, letterSpacing = 1.2.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 18.dp))
            }
        }
    }
}

@Composable
private fun StatTile(value: String, caption: String, modifier: Modifier = Modifier) {
    Surface(modifier, color = Color(0xFF191919), shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, Stroke)) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(caption, fontSize = 10.sp, color = Muted)
        }
    }
}
