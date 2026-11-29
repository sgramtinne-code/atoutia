package tech.devoo.atoutia.offline

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tech.devoo.atoutia.R
import tech.devoo.atoutia.ui.theme.AtoutiaClubPalette as Club
import tech.devoo.atoutia.ui.theme.AtoutiaClubSystemBars
import tech.devoo.atoutia.ui.theme.AtoutiaSpade

/** Passive menu: selecting SOLO delegates to the existing resume flow. No save or runtime is opened here. */
@Composable
internal fun AtoutiaClubHome(modifier: Modifier = Modifier, onSelect: (String) -> Unit) {
    AtoutiaClubSystemBars()
    BoxWithConstraints(modifier.fillMaxSize().background(Club.background).testTag("game-mode-menu")) {
        val largeText = LocalDensity.current.fontScale > 1.5f
        val compact = maxHeight < 380.dp
        val columns = maxWidth >= 600.dp && !largeText
        val content = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState())
            .padding(if (compact) 12.dp else 20.dp)
        if (columns) Column(content, verticalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 16.dp, Alignment.CenterVertically)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                ClubWelcome(compact, false, Modifier.weight(0.48f))
                ClubPlayChoice(compact, false, onSelect, Modifier.weight(0.52f))
            }
            ClubUtilities(onSelect, false)
        } else Column(content, verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            ClubWelcome(compact, largeText, Modifier.fillMaxWidth())
            ClubPlayChoice(compact, largeText, onSelect, Modifier.fillMaxWidth())
            ClubUtilities(onSelect, true)
        }
    }
}

@Composable
private fun ClubWelcome(compact: Boolean, largeText: Boolean, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            AtoutiaSpade(Modifier.size(if (largeText) 28.dp else 36.dp))
            Text("ATOUTIA", Modifier.semantics { heading() }.testTag("club-wordmark"), color = Club.gold,
                fontSize = if (largeText) 26.sp else 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
        }
        if (!largeText) {
            Text("Votre table.\nVotre moment.", color = Club.cream, fontFamily = FontFamily.Serif,
                fontSize = if (compact) 24.sp else 30.sp, lineHeight = if (compact) 28.sp else 36.sp)
            if (!compact) Text("La belote, à votre rythme.", color = Club.muted, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun ClubPlayChoice(compact: Boolean, largeText: Boolean, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = { onSelect("SOLO") }, modifier = modifier.heightIn(min = if (largeText) 96.dp else if (compact) 144.dp else 208.dp).testTag("home-solo"),
        shape = RoundedCornerShape(24.dp), colors = ButtonDefaults.buttonColors(containerColor = Club.gold, contentColor = Club.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = if (compact) 12.dp else 20.dp)) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!largeText) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (portrait in listOf(R.drawable.solo_marcel, R.drawable.solo_eloise, R.drawable.solo_samir)) {
                    Box(Modifier.size(if (compact) 36.dp else 48.dp).clip(CircleShape).background(Club.raised)) {
                        Image(painterResource(portrait), contentDescription = null,
                            modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = 1.1f; scaleY = 1.1f }, contentScale = ContentScale.Crop)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Jouer en solo", Modifier.weight(1f).testTag("club-play-label"), fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold)
                if (!largeText) Text("→", fontSize = 24.sp)
            }
            if (!largeText) Text("Marcel, Éloïse et Samir vous attendent.", fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun ClubUtilities(onSelect: (String) -> Unit, stacked: Boolean) {
    val choices = listOf("Statistiques solo" to "STATS", "Paramètres" to "SETTINGS", "Tutoriel" to "LEARN")
    if (stacked) Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.forEach { (label, mode) -> ClubUtility(label, mode, onSelect, Modifier.fillMaxWidth()) }
    } else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.forEach { (label, mode) -> ClubUtility(label, mode, onSelect, Modifier.weight(1f)) }
    }
}

@Composable
private fun ClubUtility(label: String, mode: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(onClick = { onSelect(mode) }, modifier = modifier.heightIn(min = 64.dp).testTag("home-$mode"),
        shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(8.dp, 10.dp),
        border = BorderStroke(1.dp, Club.muted.copy(alpha = 0.45f)),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Club.raised, contentColor = Club.cream)) {
        Text(label, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}
