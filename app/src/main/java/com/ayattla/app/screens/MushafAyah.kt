package com.ayattla.app.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.ayattla.app.LocalContent
import com.ayattla.app.LocalPrefs
import com.ayattla.app.Routes
import com.ayattla.app.data.Reciter
import com.ayattla.app.audio.Recitation
import com.ayattla.app.data.Ayah
import com.ayattla.app.data.Net
import com.ayattla.app.data.SiteApi
import com.ayattla.app.ui.theme.Fonts
import com.ayattla.app.ui.theme.LocalBrand

/**
 * Tapping an ayah on a mushaf page: its tafsir (التفسير الميسر, fetched once then kept on the device)
 * and the same actions as the surah reader — listen, save, card, path, copy and share.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafAyahSheet(a: Ayah, nav: NavHostController, reciter: Reciter, onDismiss: () -> Unit) {
    val b = LocalBrand.current
    val ctx = LocalContext.current
    val content = LocalContent.current
    val prefs = LocalPrefs.current
    val surah = content.surah(a.surah)
    var tafsir by remember(a.key) { mutableStateOf<String?>(null) }
    var failed by remember(a.key) { mutableStateOf(false) }
    var fav by remember(a.key) { mutableStateOf(a.key in prefs.favorites) }
    LaunchedEffect(a.key) {
        runCatching { SiteApi.words(ctx, a.surah, "en").firstOrNull { it.n == a.ayah || it.key == a.key }?.tafsir }
            .onSuccess { tafsir = it; if (it == null) failed = true }
            .onFailure { failed = true }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = b.surface) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp).verticalScroll(rememberScrollState())) {
            Text("سورة ${surah.shortName} · آية ${a.ayah}", style = MaterialTheme.typography.titleMedium, color = b.ink, modifier = Modifier.fillMaxWidth())
            Text(a.text, fontFamily = Fonts.quran, fontSize = 20.sp, lineHeight = 38.sp, color = b.ink, maxLines = 4, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(vertical = 8.dp))
            Text("التفسير الميسر", style = MaterialTheme.typography.labelLarge, color = b.goldInk)
            when {
                tafsir != null -> Text(tafsir!!, style = MaterialTheme.typography.bodyLarge, color = b.ink, modifier = Modifier.padding(vertical = 6.dp))
                failed -> Text(if (Net.isOnline) "تعذر جلب التفسير، حاول لاحقا" else "التفسير يحتاج اتصال بالإنترنت أول مرة", style = MaterialTheme.typography.bodyMedium, color = b.muted, modifier = Modifier.padding(vertical = 6.dp))
                else -> Text("جار جلب التفسير…", style = MaterialTheme.typography.bodyMedium, color = b.muted, modifier = Modifier.padding(vertical = 6.dp))
            }
            HorizontalDivider(Modifier.padding(vertical = 6.dp), color = b.line)
            val share = a.text + "\n\n[سورة ${surah.shortName} ${a.ayah}]\nayattla.com"
            SheetAction(Icons.Filled.PlayArrow, "استمع من هنا") { Recitation.play(ctx, content, reciter, a.surah, a.ayah, continuous = true); onDismiss() }
            SheetAction(Icons.Filled.Repeat, "استمع لهذه الآية فقط") { Recitation.play(ctx, content, reciter, a.surah, a.ayah, a.ayah); onDismiss() }
            SheetAction(if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, if (fav) "إزالة من المحفوظات" else "حفظ الآية") { prefs.toggleFavorite(a.key); fav = !fav }
            SheetAction(Icons.Filled.School, "مسار الآية: استمع وافهم واحفظ") { onDismiss(); nav.navigate(Routes.path(a.surah, a.ayah)) }
            SheetAction(Icons.Filled.AutoAwesome, "اصنع بطاقة") { onDismiss(); nav.navigate(Routes.studio(a.surah, a.ayah, a.ayah)) }
            SheetAction(Icons.Filled.ContentCopy, "نسخ") { copyText(ctx, share); onDismiss() }
            SheetAction(Icons.Filled.Share, "مشاركة") { shareText(ctx, share); onDismiss() }
        }
    }
}
