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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.net.URLEncoder

private val Black = Color(0xFF080808)
private val Stroke = Color(0xFF303030)
private val Muted = Color(0xFF999999)
private val White = Color(0xFFF6F6F6)
private enum class Category(val title: String) {
    ALL("Все"), SCREENS("Дисплеи"), WORKING("Целые телефоны"), BROKEN("Разбитые"), DEALS("Ниже рынка")
}
private data class Listing(val title: String, val category: Category, val price: Int, val market: Int, val city: String, val query: String, val symbol: String)
private val demoListings = listOf(
    Listing("Дисплей iPhone 11 · пример", Category.SCREENS, 650, 1100, "Киев", "дисплей iPhone 11", "▣"),
    Listing("Экран Samsung A52 · пример", Category.SCREENS, 780, 1250, "Одесса", "дисплей Samsung A52", "▣"),
    Listing("iPhone XR, рабочий · пример", Category.WORKING, 2400, 3300, "Киев", "iPhone XR рабочий", "▯"),
    Listing("Samsung A32, целый · пример", Category.WORKING, 1700, 2400, "Львов", "Samsung A32 рабочий", "▯"),
    Listing("iPhone 12, разбит экран · пример", Category.BROKEN, 1800, 3100, "Днепр", "iPhone 12 разбитый экран", "▯"),
    Listing("Redmi Note 10, на запчасти · пример", Category.BROKEN, 500, 950, "Харьков", "Redmi Note 10 разбитый", "▯"),
    Listing("Наушники Bluetooth · пример", Category.DEALS, 250, 700, "Киев", "наушники bluetooth", "◖"),
    Listing("Игровая мышь · пример", Category.DEALS, 180, 520, "Винница", "игровая мышь", "◉")
)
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
    var selected by remember { mutableStateOf(Category.ALL) }
    var search by remember { mutableStateOf("") }
    var sortByDiscount by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val filtered = remember(selected, search, sortByDiscount) {
        demoListings.filter { (selected == Category.ALL || it.category == selected) && it.title.contains(search, ignoreCase = true) }
            .let { list -> if (sortByDiscount) list.sortedByDescending { it.market - it.price } else list.sortedBy { it.price } }
    }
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
                Text("Дисплеи, телефоны и выгодные предложения со всей Украины.", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp, bottom = 20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                    StatTile("04", "категории", Modifier.weight(1f)); StatTile("UAH", "валюта", Modifier.weight(1f)); StatTile("UA", "вся страна", Modifier.weight(1f))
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
                        Icon(Icons.Outlined.Search, null, tint = Muted, modifier = Modifier.size(19.dp)); Spacer(Modifier.width(9.dp))
                        Box(Modifier.weight(1f)) {
                            if (search.isEmpty()) Text("Поиск модели или товара…", color = Muted, fontSize = 13.sp)
                            BasicTextField(value = search, onValueChange = { search = it }, singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 13.sp), modifier = Modifier.fillMaxWidth())
                        }
                        Text(if (sortByDiscount) "Выгода ↓" else "Цена ↑", color = White, fontSize = 11.sp, modifier = Modifier.clip(CircleShape).clickable { sortByDiscount = !sortByDiscount }.background(Color(0xFF303030)).padding(horizontal = 10.dp, vertical = 7.dp))
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 19.dp, bottom = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (selected == Category.ALL) "Все находки" else selected.title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("\${filtered.size} примера", color = Muted, fontSize = 11.sp)
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    filtered.forEach { listing ->
                        ListingCard(listing) {
                            val q = URLEncoder.encode(listing.query, "UTF-8").replace("+", "-")
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.olx.ua/uk/list/q-$q/")))
                        }
                    }
                    if (filtered.isEmpty()) Text("Ничего не найдено. Измени запрос.", color = Muted, modifier = Modifier.fillMaxWidth().padding(30.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("ДЕМО-ДАННЫЕ", color = White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Text("Цены и карточки пока демонстрационные, это не реальные объявления. Кнопка открывает поиск OLX по всей Украине. Автоматическая загрузка появится после подключения разрешённого источника данных.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(bottom = 18.dp))
                }
            }
        }
    }
}
@Composable
private fun StatTile(value: String, caption: String, modifier: Modifier = Modifier) {
    Surface(modifier, color = Color(0xFF191919), shape = RoundedCornerShape(15.dp), border = BorderStroke(1.dp, Stroke)) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) { Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold); Text(caption, fontSize = 10.sp, color = Muted) }
    }
}
@Composable
private fun ListingCard(item: Listing, onOpen: () -> Unit) {
    val percent = ((1f - item.price.toFloat() / item.market) * 100).toInt()
    Surface(color = Color(0xFF191919), shape = RoundedCornerShape(19.dp), border = BorderStroke(1.dp, Stroke), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Color(0xFF292929), shape = RoundedCornerShape(13.dp), modifier = Modifier.size(55.dp)) { Box(contentAlignment = Alignment.Center) { Text(item.symbol, fontSize = 29.sp, color = White) } }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) { Text(item.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis); Text(item.city, color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp)) }
                Surface(color = Color(0xFFEDEDED), shape = RoundedCornerShape(8.dp)) { Text("-$percent%", color = Black, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) }
            }
            Spacer(Modifier.height(13.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column { Text("\${item.price} ₴", fontSize = 23.sp, fontWeight = FontWeight.Bold); Text("Ориентир рынка: \${item.market} ₴", fontSize = 10.sp, color = Muted) }
                Surface(color = Color(0xFFEEEEEE), shape = RoundedCornerShape(11.dp), modifier = Modifier.clickable(onClick = onOpen)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text("Найти на OLX", color = Black, fontSize = 11.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.width(5.dp)); Icon(Icons.Outlined.ArrowOutward, null, tint = Black, modifier = Modifier.size(13.dp))
                    }
                }
            }
        }
    }
}
