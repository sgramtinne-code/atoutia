package tech.devoo.atoutia.offline

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tech.devoo.atoutia.ui.theme.AtoutiaClubPalette as Club
import tech.devoo.atoutia.ui.theme.AtoutiaClubTheme
import tech.devoo.atoutia.ui.theme.AtoutiaClubSystemBars
import tech.devoo.atoutia.ui.theme.AtoutiaSpade

/** Fixed navigation around independently scrollable, read-only club content. */
@Composable
internal fun ClubReadingLayout(title: String, shortTitle: String, backLabel: String, tag: String,
    onBack: () -> Unit, content: @Composable (Boolean) -> Unit) {
    BackHandler(onBack = onBack)
    AtoutiaClubTheme {
        AtoutiaClubSystemBars()
        Surface(Modifier.fillMaxSize().testTag(tag), color = Club.background) {
            BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
                val largeText = LocalDensity.current.fontScale > 1.5f
                val wide = maxWidth >= 720.dp && !largeText
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth().testTag("club-reading-header"), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            AtoutiaSpade(Modifier.size(24.dp))
                            Text(if (largeText) shortTitle else title, Modifier.semantics { heading() }, color = Club.cream,
                                fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp).testTag("club-reading-back"),
                            shape = RoundedCornerShape(14.dp), contentPadding = PaddingValues(12.dp, 10.dp)) {
                            Text(backLabel, fontSize = 14.sp, lineHeight = 18.sp)
                        }
                    }
                    Box(Modifier.weight(1f).fillMaxWidth()) { content(wide) }
                }
            }
        }
    }
}

@Composable
internal fun ClubReadingCard(modifier: Modifier = Modifier, emphasized: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), color = Club.raised, shape = RoundedCornerShape(20.dp),
        border = BorderStroke(if (emphasized) 2.dp else 1.dp, if (emphasized) Club.gold else MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
internal fun ClubReadingLoad(failed: Boolean, message: String, retry: () -> Unit, errorTag: String) {
    ClubReadingCard {
        if (failed) {
            Text(message, Modifier.fillMaxWidth().testTag(errorTag), color = Club.red, fontSize = 16.sp, lineHeight = 22.sp)
            Button(onClick = retry, modifier = Modifier.heightIn(min = 48.dp), shape = RoundedCornerShape(14.dp)) { Text("Réessayer") }
        } else Row(Modifier.fillMaxWidth().testTag("club-reading-loading"), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            Text("Lecture de vos résultats…", color = Club.muted, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
internal fun ClubReadingNote(text: String) {
    Text(text, Modifier.fillMaxWidth(), color = Club.muted, fontSize = 14.sp, lineHeight = 20.sp)
}
