package com.vymed.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.launch
import java.math.BigDecimal

private val ComponentActivity.store by preferencesDataStore("vymed")
private val tapsKey = longPreferencesKey("taps")
private val langKey = stringPreferencesKey("lang")
private val themeKey = stringPreferencesKey("theme")
private val accentKey = stringPreferencesKey("accent")
private val styleKey = stringPreferencesKey("style")
private val fontKey = stringPreferencesKey("font")
private val iconKey = stringPreferencesKey("icon")

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  setContent {
   val scope = rememberCoroutineScope()
   val prefs by store.data.collectAsState(initial = emptyPreferences())
   var page by remember { mutableIntStateOf(1) }
   val taps = prefs[tapsKey] ?: 0L
   val lang = prefs[langKey] ?: "ru"
   val theme = prefs[themeKey] ?: "dark"
   val accentName = prefs[accentKey] ?: "purple"
   val accent = when(accentName) { "blue" -> Color(0xFF65A9FF); "green" -> Color(0xFF69D6A2); "pink" -> Color(0xFFFF8FB8); "orange" -> Color(0xFFFFB66D); else -> Color(0xFFAA91FF) }
   val dark = theme != "light"
   val bg = if(dark) Color(0xFF101116) else Color(0xFFF5F4FA)
   val panel = if(dark) Color(0xFF1D1E27) else Color.White
   val fg = if(dark) Color(0xFFF5F2FF) else Color(0xFF191824)
   val w = when(lang) {
    "uk" -> listOf("Налаштування","Головна","Інформація","Мова","Тема","Чорна","Біла","Персональна","Колір","Стиль","Шрифт","Іконка","Мініігри","Тисни на печиво","Натискай, щоб збирати зірки","натискань","Розробники","Версія","Telegram-канали")
    "en" -> listOf("Settings","Home","Information","Language","Theme","Dark","Light","Personal","Accent","Style","Font","Icon","Mini games","Tap the cookie","Tap to collect stars","taps","Developers","Version","Telegram channels")
    else -> listOf("Настройки","Главная","Информация","Язык","Тема","Чёрная","Белая","Персональная","Цвет акцента","Стиль","Шрифт","Иконка","Мини-игры","Тапай печенье","Нажимай, чтобы собирать звёзды","нажатий","Разработчики","Версия","Telegram-каналы")
   }
   MaterialTheme(colorScheme = if(dark) darkColorScheme(primary=accent, background=bg, surface=panel) else lightColorScheme(primary=accent, background=bg, surface=panel)) {
    Surface(Modifier.fillMaxSize(), color=bg) {
     Column(Modifier.fillMaxSize()) {
      Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement=Arrangement.spacedBy(16.dp)) {
       when(page) {
        0 -> {
         Text(w[0], color=fg, fontSize=28.sp)
         Group(w[3], panel, fg) {
          listOf("ru" to "Русский","uk" to "Українська","en" to "English").forEach { (v,l) -> Choice(l, lang==v) { scope.launch { store.edit { it[langKey]=v } } } }
         }
         Group(w[4], panel, fg) {
          listOf("dark" to w[5],"light" to w[6],"personal" to w[7]).forEach { (v,l) -> Choice(l,theme==v) { scope.launch { store.edit { it[themeKey]=v } } } }
          if(theme=="personal") listOf("purple","blue","green","pink","orange").forEach { c -> Choice(c,accentName==c) { scope.launch { store.edit { it[accentKey]=c } } } }
         }
         Group(w[9],panel,fg) { listOf("Material 3","Liquid Glass","Standard").forEach { option ->
           Choice(option,prefs[styleKey]==option) { scope.launch { store.edit { p -> p[styleKey]=option } } }
          } }
         Group(w[10],panel,fg) { listOf("Стандартный","Курсивный","Minecraft-подобный").forEach { option ->
           Choice(option,prefs[fontKey]==option) { scope.launch { store.edit { p -> p[fontKey]=option } } }
          } }
         Group(w[11],panel,fg) { listOf("Violet V","Blue V","Mono V","🍪").forEach { option ->
           Choice(option,prefs[iconKey]==option) { scope.launch { store.edit { p -> p[iconKey]=option } } }
          } }
        }
        1 -> {
         Text("VYMED APP",color=accent,fontSize=14.sp)
         Group("БАЛАНС • ЗВЁЗДЫ",panel,fg) {
          Text(BigDecimal(taps).multiply(BigDecimal("0.00000001")).setScale(8).toPlainString()+" ⭐",color=accent,fontSize=30.sp)
          Text("Внутриигровой счётчик, не деньги и не подлежит выводу.",color=fg)
         }
         Text(w[12],color=fg,fontSize=24.sp)
         Group(w[13],panel,fg) {
          Text(w[14],color=fg)
          Button(onClick={ scope.launch { store.edit { it[tapsKey]=taps+1 } } }, modifier=Modifier.fillMaxWidth().height(170.dp)) { Text("🍪",fontSize=64.sp) }
          Text("+0.00000001 ⭐ за тап",color=accent)
          Text(w[15]+": "+taps,color=fg)
         }
        }
        else -> {
         Text(w[2],color=fg,fontSize=28.sp)
         Group(w[16],panel,fg) {
          Text("fevralsky • vymed",color=fg,fontSize=18.sp)
          Text(w[17]+" 0.1",color=fg)
          Text(w[18],color=fg)
          Text("Vymed: @VymedTelegram",color=accent)
          Text("Fevralsky: @fevralsy",color=accent)
         }
        }
       }
      }
      NavigationBar(containerColor=panel) {
       NavigationBarItem(page==0,{page=0},icon={Text("⚙")},label={Text(w[0])})
       NavigationBarItem(page==1,{page=1},icon={Text("⌂")},label={Text(w[1])})
       NavigationBarItem(page==2,{page=2},icon={Text("ⓘ")},label={Text(w[2])})
      }
     }
    }
   }
  }
 }
}

@Composable private fun Group(title:String, panel:Color, fg:Color, content:@Composable ColumnScope.()->Unit) {
 Column(Modifier.fillMaxWidth().background(panel,RoundedCornerShape(20.dp)).padding(16.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
  Text(title,color=fg,fontSize=17.sp)
  content()
 }
}
@Composable private fun Choice(label:String, selected:Boolean, onClick:()->Unit) {
 Row(Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical=3.dp),verticalAlignment=Alignment.CenterVertically) {
  Text(label,Modifier.weight(1f))
  RadioButton(selected,onClick)
 }
}
