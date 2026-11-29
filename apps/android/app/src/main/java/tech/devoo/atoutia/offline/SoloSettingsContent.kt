package tech.devoo.atoutia.offline

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tech.devoo.atoutia.ui.theme.AtoutiaClubPalette as Club
import tech.devoo.atoutia.ui.theme.AtoutiaClubTheme
import tech.devoo.atoutia.ui.theme.AtoutiaClubSystemBars
import tech.devoo.atoutia.ui.theme.AtoutiaSpade

/** Presentation only. Values remain committed by SoloSettingsScreen after a successful write. */
@Composable
internal fun SoloSettingsContent(value: SoloPreferences, saving: Boolean, failed: Boolean,
    onChange: (SoloPreferences) -> Unit, onHome: () -> Unit) {
    AtoutiaClubTheme {
        AtoutiaClubSystemBars()
        Surface(Modifier.fillMaxSize().testTag("solo-settings"), color = Club.background) {
            BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
                val largeText = LocalDensity.current.fontScale > 1.5f
                val columns = maxWidth >= 720.dp && !largeText
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsHeader(saving, largeText, onHome)
                    if (columns) Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(Modifier.weight(0.56f).fillMaxHeight().verticalScroll(rememberScrollState()).testTag("settings-bots-pane"),
                            verticalArrangement = Arrangement.spacedBy(10.dp)) { BotChoices(value, saving, onChange) }
                        Column(Modifier.weight(0.44f).fillMaxHeight().verticalScroll(rememberScrollState()).testTag("settings-comfort-pane"),
                            verticalArrangement = Arrangement.spacedBy(10.dp)) { ComfortChoices(value, saving, failed, onChange) }
                    } else Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).testTag("settings-content"),
                        verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        BotChoices(value, saving, onChange)
                        ComfortChoices(value, saving, failed, onChange)
                    }
                    Row(Modifier.fillMaxWidth().heightIn(min = 28.dp).testTag("settings-save-status")
                        .semantics { liveRegion = LiveRegionMode.Polite }, horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        if (saving) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text(when { saving -> "Enregistrement…"; failed -> "Modification non enregistrée"; else -> "Enregistrement automatique" },
                            color = if (failed) Club.red else Club.muted, fontSize = 12.sp, lineHeight = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsHeader(saving: Boolean, largeText: Boolean, onHome: () -> Unit) {
    val title: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AtoutiaSpade(Modifier.size(24.dp))
            Text(if (largeText) "Réglages" else "Paramètres solo", Modifier.semantics { heading() }, color = Club.cream,
                fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
        }
    }
    val back: @Composable (Modifier) -> Unit = { modifier ->
        OutlinedButton(onClick = onHome, enabled = !saving, modifier = modifier.heightIn(min = 48.dp).testTag("settings-home"),
            shape = RoundedCornerShape(14.dp), contentPadding = PaddingValues(12.dp, 10.dp)) {
            Text("Retour à l’accueil", fontSize = 14.sp, lineHeight = 18.sp)
        }
    }
    Row(Modifier.fillMaxWidth().testTag("settings-header"), horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { title() }
        back(Modifier)
    }
}

@Composable
private fun BotChoices(value: SoloPreferences, saving: Boolean, onChange: (SoloPreferences) -> Unit) {
    val largeText = LocalDensity.current.fontScale > 1.5f
    SettingsHeading(if (largeText) "PNJ · Prochaine partie" else "Styles des PNJ", "settings-bots-heading")
    if (!largeText) SettingsExplanation("Pour la prochaine nouvelle partie. Une partie reprise garde ses PNJ.")
    Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SoloBotTable.entries.forEach { table ->
            SettingsChoice(table.label,
                if (table == SoloBotTable.MIXED) "Marcel prudent · Éloïse solidaire · Samir audacieux" else table.description,
                value.botTable == table, !saving, "solo-bots-${table.name}") { onChange(value.copy(botTable = table)) }
        }
    }
    if (largeText) SettingsExplanation("Pour la prochaine nouvelle partie. Une partie reprise garde ses PNJ.")
}

@Composable
private fun ComfortChoices(value: SoloPreferences, saving: Boolean, failed: Boolean, onChange: (SoloPreferences) -> Unit) {
    val largeText = LocalDensity.current.fontScale > 1.5f
    SettingsHeading("Rythme des PNJ", "settings-pace-heading")
    if (!largeText) SettingsExplanation("Le temps entre leurs actions. Leur manière de jouer reste identique.")
    Column(Modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SoloPace.entries.forEach { pace ->
            SettingsChoice(pace.label, null, value.pace == pace, !saving, "solo-pace-${pace.name}") { onChange(value.copy(pace = pace)) }
        }
    }
    if (largeText) SettingsExplanation("Le temps entre leurs actions. Leur manière de jouer reste identique.")
    Surface(Modifier.fillMaxWidth().toggleable(value.confirmCards, enabled = !saving, role = Role.Switch,
        onValueChange = { onChange(value.copy(confirmCards = it)) }).testTag("solo-confirm-cards"),
        color = Club.raised, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.padding(12.dp).heightIn(min = 48.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Confirmer mes cartes", Modifier.weight(1f), color = Club.cream, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
            Switch(checked = value.confirmCards, onCheckedChange = null, enabled = !saving)
        }
    }
    SettingsExplanation("Demander confirmation avant de jouer une carte en solo. Tu peux annuler et en choisir une autre.")
    if (failed) Text("La modification n’a pas été enregistrée. Réessaie en sélectionnant ton choix.",
        Modifier.fillMaxWidth().testTag("solo-settings-error"), color = Club.red, fontSize = 14.sp, lineHeight = 20.sp)
    SettingsExplanation("Réglages conservés sur cet appareil. Le rythme et la confirmation s’appliquent au prochain accès au solo ; les styles s’appliquent à la prochaine nouvelle partie.")
}

@Composable
private fun SettingsChoice(label: String, description: String?, selected: Boolean, enabled: Boolean, tag: String, onClick: () -> Unit) {
    Surface(Modifier.fillMaxWidth().selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick).testTag(tag),
        color = Club.raised, shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) Club.gold else MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp).heightIn(min = 48.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected, onClick = null, enabled = enabled)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(label, Modifier.testTag("$tag-label"), color = Club.cream, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
                if (description != null) Text(description, Modifier.testTag("$tag-description"), color = Club.muted, fontSize = 14.sp, lineHeight = 20.sp)
            }
        }
    }
}

@Composable
private fun SettingsHeading(text: String, tag: String) {
    Text(text, Modifier.fillMaxWidth().testTag(tag).semantics { heading() }, color = Club.cream, fontSize = 18.sp,
        lineHeight = 24.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun SettingsExplanation(text: String) {
    Text(text, Modifier.fillMaxWidth(), color = Club.muted, fontSize = 14.sp, lineHeight = 20.sp)
}
