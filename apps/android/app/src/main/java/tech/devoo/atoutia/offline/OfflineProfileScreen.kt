package tech.devoo.atoutia.offline

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tech.devoo.atoutia.ui.theme.AtoutiaClubPalette as Club

@Composable
internal fun OfflineProfileScreen(loadStatistics: () -> OfflineStatistics, onBack: () -> Unit, backLabel: String = "Retour aux statistiques") {
    val read = rememberOfflineStatistics(loadStatistics)
    ClubReadingLayout("Profil solo", "Profil", backLabel, "offline-profile-screen", onBack) { wide ->
        val statistics = read.value
        if (statistics == null) Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            ClubReadingLoad(read.failed, "Le profil solo n’a pas pu être chargé.", read.retry, "offline-profile-error")
        } else {
            val profile = SoloProfile.from(statistics)
            if (wide) Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(0.44f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProfileStage(statistics, profile)
                    ProfileNotes()
                }
                Column(Modifier.weight(0.56f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileObjectives(profile)
                }
            } else Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ProfileStage(statistics, profile)
                ProfileObjectives(profile)
                ProfileNotes()
            }
        }
    }
}

@Composable
private fun ProfileStage(statistics: OfflineStatistics, profile: SoloProfile) {
    ClubReadingCard(Modifier.testTag("solo-stage"), emphasized = true) {
        Text("Palier ${profile.stage.number} · ${profile.stage.title}", color = Club.cream, fontSize = 18.sp,
            lineHeight = 24.sp, fontWeight = FontWeight.Bold)
        Text("${statistics.completed} ${if (statistics.completed > 1) "parties terminées" else "partie terminée"}",
            color = Club.muted, fontSize = 16.sp, lineHeight = 22.sp)
        LinearProgressIndicator(progress = { profile.stageFraction }, modifier = Modifier.fillMaxWidth().testTag("solo-stage-progress"), color = Club.gold, trackColor = Club.muted.copy(alpha = 0.22f))
        val next = profile.nextStage
        if (next == null) ClubReadingNote("Tous les paliers sont atteints. Le compteur continue !")
        else {
            ClubReadingNote("Prochain palier : ${next.title}")
            Text(if (profile.remaining == 1L) "Encore une partie à terminer" else "Encore ${profile.remaining} parties à terminer",
                color = Club.cream, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun ProfileObjectives(profile: SoloProfile) {
    Text("Objectifs accomplis : ${profile.objectives.count { it.reached }}/${profile.objectives.size}",
        Modifier.fillMaxWidth().testTag("solo-objective-total").semantics { heading() }, color = Club.cream,
        fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold)
    profile.objectives.forEach { objective ->
        ClubReadingCard {
            Column(Modifier.fillMaxWidth().testTag("solo-goal-${objective.id}").semantics(mergeDescendants = true) {},
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(objective.title, color = Club.cream, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
                Text(if (objective.reached) "Accompli · ${objective.displayed}/${objective.target}" else "En cours · ${objective.displayed}/${objective.target}",
                    color = if (objective.reached) Club.gold else Club.muted, fontSize = 14.sp, lineHeight = 20.sp)
                LinearProgressIndicator(progress = { objective.fraction }, modifier = Modifier.fillMaxWidth(), color = Club.gold, trackColor = Club.muted.copy(alpha = 0.22f))
            }
        }
    }
}

@Composable
private fun ProfileNotes() {
    ClubReadingNote("Les paliers suivent tes parties terminées. Les victoires de ton équipe remplissent les objectifs. Les parties en cours ne sont pas comptées.")
    ClubReadingNote("Progression conservée sur cet appareil avec les statistiques solo. Les résultats déjà enregistrés sont pris en compte.")
}
