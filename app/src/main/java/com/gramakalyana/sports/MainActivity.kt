package com.gramakalyana.sports

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.filled.SportsVolleyball
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GramaKalyanaSportsApp()
        }
    }
}

enum class Sport(
    val label: String,
    val scoreName: String,
    val icon: ImageVector
) {
    Kabaddi("Kabaddi", "Points", Icons.Default.SportsKabaddi),
    Volleyball("Volleyball", "Points", Icons.Default.SportsVolleyball),
    Cricket("Cricket", "Runs", Icons.Default.SportsCricket)
}

enum class MatchStatus {
    Scheduled,
    Live,
    Completed
}

data class Team(
    val name: String,
    val village: String
)

data class Player(
    val name: String,
    val team: String,
    val sport: Sport,
    val matches: Int,
    val points: Int,
    val manOfTheMatch: Int
)

data class Match(
    val id: Int,
    val tournament: String,
    val sport: Sport,
    val teamA: Team,
    val teamB: Team,
    val venue: String,
    val time: String,
    val scoreA: Int,
    val scoreB: Int,
    val status: MatchStatus,
    val wicketsA: Int = 0,
    val wicketsB: Int = 0,
    val oversA: String = "0.0",
    val oversB: String = "0.0",
    val setA: Int = 0,
    val setB: Int = 0,
    val manOfTheMatch: String = ""
)

enum class AppTab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Default.Leaderboard),
    Setup("Setup", Icons.Default.CalendarMonth),
    Live("Live", Icons.Default.SportsKabaddi),
    Scorer("Scorer", Icons.Default.Add),
    Teams("Teams", Icons.Default.Groups),
    Players("Players", Icons.Default.Person)
}

private val StadiumBlack = Color(0xFF101214)
private val Panel = Color(0xFF1B1F24)
private val PanelSoft = Color(0xFF242A31)
private val SunYellow = Color(0xFFFFD84D)
private val FieldGreen = Color(0xFF0E7A3D)
private val AlertRed = Color(0xFFE53935)
private val PaperWhite = Color(0xFFF8FAFC)
private val Ink = Color(0xFF111827)

@Composable
fun GramaKalyanaSportsApp() {
    var selectedTab by remember { mutableStateOf(AppTab.Home) }
    var tournamentName by remember { mutableStateOf("Grama Kalyana Cup 2026") }
    var selectedMatchId by remember { mutableStateOf(1) }
    var lastScore by remember { mutableStateOf<Match?>(null) }

    val teams = remember {
        mutableStateListOf(
            Team("Veera Warriors", "Halehalli"),
            Team("Rising Bulls", "Hosapete"),
            Team("Halehalli Spikers", "Halehalli"),
            Team("Kalyana XI", "Kalyanapura")
        )
    }
    val players = remember {
        mutableStateListOf(
            Player("Arun Kumar", "Veera Warriors", Sport.Kabaddi, 18, 146, 5),
            Player("Manju Gowda", "Rising Bulls", Sport.Kabaddi, 16, 132, 4),
            Player("Ravi S", "Halehalli Spikers", Sport.Volleyball, 21, 188, 7),
            Player("Naveen R", "Kalyana XI", Sport.Cricket, 12, 341, 3)
        )
    }
    val matches = remember {
        mutableStateListOf(
            Match(1, tournamentName, Sport.Kabaddi, teams[0], teams[1], "Government School Ground", "Live: 2nd Half", 22, 19, MatchStatus.Live, manOfTheMatch = "Arun Kumar"),
            Match(2, tournamentName, Sport.Volleyball, teams[2], teams[1], "Panchayat Court", "Today 7:30 PM", 17, 15, MatchStatus.Scheduled),
            Match(3, tournamentName, Sport.Cricket, teams[3], teams[0], "Main Ground", "Tomorrow 4:00 PM", 64, 58, MatchStatus.Scheduled, wicketsA = 3, wicketsB = 4, oversA = "7.2", oversB = "7.0")
        )
    }
    val matchesRef = remember {
        runCatching {
            FirebaseDatabase.getInstance()
                .reference
                .child("tournaments")
                .child("grama-kalyana-cup-2026")
                .child("matches")
        }.getOrNull()
    }
    var syncStatus by remember {
        mutableStateOf(
            if (matchesRef == null) "Firebase not ready yet. Local demo mode is active."
            else "Firebase connected. Live sync is active."
        )
    }

    DisposableEffect(matchesRef) {
        if (matchesRef == null) {
            onDispose { }
        } else {
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val remoteMatches = snapshot.children.mapNotNull { it.toMatch() }.sortedBy { it.id }
                        if (remoteMatches.isNotEmpty()) {
                            matches.clear()
                            matches.addAll(remoteMatches)
                            if (matches.none { it.id == selectedMatchId }) {
                                selectedMatchId = matches.first().id
                            }
                        }
                        syncStatus = "Firebase connected. Live sync is active."
                    } else {
                        matchesRef.setValue(matches.associate { it.id.toString() to it.toFirebaseMap() })
                        syncStatus = "Firebase connected. Sample matches uploaded."
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    syncStatus = "Firebase sync error: ${error.message}"
                }
            }
            matchesRef.addValueEventListener(listener)
            onDispose { matchesRef.removeEventListener(listener) }
        }
    }

    val selectedMatch = matches.firstOrNull { it.id == selectedMatchId } ?: matches.first()

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = SunYellow,
            secondary = FieldGreen,
            background = StadiumBlack,
            surface = Panel
        )
    ) {
        Scaffold(
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF181B20)) {
                    AppTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        ) { padding ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                color = StadiumBlack
            ) {
                when (selectedTab) {
                    AppTab.Home -> HomeScreen(tournamentName, matches, selectedMatch, syncStatus)
                    AppTab.Setup -> SetupScreen(
                        tournamentName = tournamentName,
                        teams = teams,
                        matches = matches,
                        onTournamentChange = { name ->
                            tournamentName = name
                            matches.replaceAll { it.copy(tournament = name) }
                            matchesRef?.setValue(matches.associate { it.id.toString() to it.toFirebaseMap() })
                        },
                        onAddTeam = { teams.add(it) },
                        onAddMatch = {
                            val newMatch = it.copy(id = (matches.maxOfOrNull { match -> match.id } ?: 0) + 1, tournament = tournamentName)
                            matches.add(newMatch)
                            matchesRef?.child(newMatch.id.toString())?.setValue(newMatch.toFirebaseMap())
                            selectedMatchId = newMatch.id
                            selectedTab = AppTab.Live
                        }
                    )
                    AppTab.Live -> LiveScoreScreen(
                        matches = matches,
                        selectedMatch = selectedMatch,
                        onSelect = { selectedMatchId = it }
                    )
                    AppTab.Scorer -> ScorerScreen(
                        match = selectedMatch,
                        matches = matches,
                        onUpdate = { updated ->
                            lastScore = selectedMatch
                            val index = matches.indexOfFirst { it.id == updated.id }
                            if (index >= 0) matches[index] = updated
                            matchesRef?.child(updated.id.toString())?.setValue(updated.toFirebaseMap())
                        },
                        onUndo = {
                            lastScore?.let { previous ->
                                val index = matches.indexOfFirst { it.id == previous.id }
                                if (index >= 0) matches[index] = previous
                                matchesRef?.child(previous.id.toString())?.setValue(previous.toFirebaseMap())
                            }
                        }
                    )
                    AppTab.Teams -> TeamsScreen(teams)
                    AppTab.Players -> PlayersScreen(players)
                }
            }
        }
    }
}

@Composable
fun HomeScreen(tournamentName: String, matches: List<Match>, selectedMatch: Match, syncStatus: String) {
    ScreenColumn {
        Header("Grama Kalyana Sports", "Digital scoreboard for local tournaments")
        StatusStrip("Tournament", tournamentName)
        StatusStrip("Live Sync", syncStatus)
        LiveMatchCard(selectedMatch)
        SectionTitle("Project Features")
        InfoCard("Live Fan View", "Fans in nearby villages can follow the current score.")
        InfoCard("Scorer Console", "Large scoring controls designed for fast outdoor updates.")
        InfoCard("Career Records", "Player history keeps local sports achievements visible.")
        SectionTitle("Supported Sports")
        Sport.entries.forEach { sport ->
            SportRow(sport.label, "${sport.scoreName} scoring supported", sport.icon)
        }
        SectionTitle("Upcoming Matches")
        matches.forEach { MatchMiniCard(it) }
    }
}

@Composable
fun SetupScreen(
    tournamentName: String,
    teams: List<Team>,
    matches: List<Match>,
    onTournamentChange: (String) -> Unit,
    onAddTeam: (Team) -> Unit,
    onAddMatch: (Match) -> Unit
) {
    var tournamentDraft by remember(tournamentName) { mutableStateOf(tournamentName) }
    var teamName by remember { mutableStateOf("") }
    var villageName by remember { mutableStateOf("") }
    var selectedSport by remember { mutableStateOf(Sport.Kabaddi) }
    var teamA by remember { mutableStateOf(teams.first()) }
    var teamB by remember { mutableStateOf(teams.getOrElse(1) { teams.first() }) }
    var venue by remember { mutableStateOf("Government School Ground") }
    var time by remember { mutableStateOf("Today 6:00 PM") }

    ScreenColumn {
        Header("Tournament Setup", "Add teams, players, and match schedule")
        SetupCard("Tournament") {
            OutlinedTextField(
                value = tournamentDraft,
                onValueChange = { tournamentDraft = it },
                label = { Text("Tournament name") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { if (tournamentDraft.isNotBlank()) onTournamentChange(tournamentDraft) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = SunYellow, contentColor = Ink),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Save Tournament", fontWeight = FontWeight.Black)
            }
        }

        SetupCard("Add Team") {
            OutlinedTextField(teamName, { teamName = it }, label = { Text("Team name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(villageName, { villageName = it }, label = { Text("Village") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (teamName.isNotBlank() && villageName.isNotBlank()) {
                        onAddTeam(Team(teamName.trim(), villageName.trim()))
                        teamName = ""
                        villageName = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = FieldGreen),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add team")
                Spacer(Modifier.width(8.dp))
                Text("Add Team", fontWeight = FontWeight.Black)
            }
        }

        SetupCard("Create Match") {
            SportSelector(selectedSport, onSelect = { selectedSport = it })
            TeamSelector("Team A", teams, teamA) { teamA = it }
            TeamSelector("Team B", teams, teamB) { teamB = it }
            OutlinedTextField(venue, { venue = it }, label = { Text("Venue") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(time, { time = it }, label = { Text("Time") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (teamA != teamB && venue.isNotBlank() && time.isNotBlank()) {
                        onAddMatch(
                            Match(
                                id = 0,
                                tournament = tournamentName,
                                sport = selectedSport,
                                teamA = teamA,
                                teamB = teamB,
                                venue = venue,
                                time = time,
                                scoreA = 0,
                                scoreB = 0,
                                status = MatchStatus.Scheduled
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = SunYellow, contentColor = Ink),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Add Match to Schedule", fontWeight = FontWeight.Black)
            }
        }

        SectionTitle("Current Schedule")
        matches.forEach { MatchMiniCard(it) }
    }
}

@Composable
fun LiveScoreScreen(matches: List<Match>, selectedMatch: Match, onSelect: (Int) -> Unit) {
    val context = LocalContext.current
    ScreenColumn {
        Header("Live Fan View", "Public scoreboard for the community")
        MatchSelector(matches, selectedMatch, onSelect)
        Scoreboard(selectedMatch, compact = false)
        SportDetails(selectedMatch)
        Button(
            onClick = {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, selectedMatch.toShareText())
                }
                context.startActivity(Intent.createChooser(sendIntent, "Share scorecard"))
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = SunYellow, contentColor = Ink),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(Icons.Default.Share, contentDescription = "Export scorecard")
            Spacer(Modifier.width(8.dp))
            Text("Export Scorecard for WhatsApp", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ScorerScreen(
    match: Match,
    matches: List<Match>,
    onUpdate: (Match) -> Unit,
    onUndo: () -> Unit
) {
    var selectedMatch by remember(match.id) { mutableStateOf(match) }
    ScreenColumn {
        Header("Scorer Console", "Large controls for fast scoring")
        MatchSelector(matches, match, onSelect = { id ->
            selectedMatch = matches.first { it.id == id }
        })
        Scoreboard(selectedMatch, compact = true)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            ScoreButton("+ ${selectedMatch.teamA.name}", Icons.Default.Add, { onUpdate(selectedMatch.copy(scoreA = selectedMatch.scoreA + 1, status = MatchStatus.Live)) }, Modifier.weight(1f), FieldGreen)
            ScoreButton("+ ${selectedMatch.teamB.name}", Icons.Default.Add, { onUpdate(selectedMatch.copy(scoreB = selectedMatch.scoreB + 1, status = MatchStatus.Live)) }, Modifier.weight(1f), FieldGreen)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            ScoreButton("- ${selectedMatch.teamA.name}", Icons.Default.Remove, { onUpdate(selectedMatch.copy(scoreA = (selectedMatch.scoreA - 1).coerceAtLeast(0))) }, Modifier.weight(1f), AlertRed)
            ScoreButton("- ${selectedMatch.teamB.name}", Icons.Default.Remove, { onUpdate(selectedMatch.copy(scoreB = (selectedMatch.scoreB - 1).coerceAtLeast(0))) }, Modifier.weight(1f), AlertRed)
        }
        SportScorerControls(selectedMatch, onUpdate)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onUndo,
                modifier = Modifier.weight(1f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF374151)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                Spacer(Modifier.width(8.dp))
                Text("Undo", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { onUpdate(selectedMatch.copy(status = MatchStatus.Completed)) },
                modifier = Modifier.weight(1f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SunYellow, contentColor = Ink),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("End Match", fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
fun TeamsScreen(teams: List<Team>) {
    ScreenColumn {
        Header("Teams", "Tournament team directory")
        teams.forEach { team ->
            InfoCard(team.name, "Village: ${team.village}")
        }
    }
}

@Composable
fun PlayersScreen(players: List<Player>) {
    ScreenColumn {
        Header("Player Stats", "Career records for local sports heroes")
        players.sortedByDescending { it.points }.forEachIndexed { index, player ->
            PlayerCard(index + 1, player)
        }
    }
}

@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

@Composable
fun Header(title: String, subtitle: String) {
    Column {
        Text(title, color = PaperWhite, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Text(subtitle, color = Color(0xFFCBD5E1), fontSize = 14.sp)
    }
}

@Composable
fun StatusStrip(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SunYellow, RoundedCornerShape(8.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label.uppercase(), color = Ink, fontWeight = FontWeight.Black)
        Text(value, color = Ink, fontWeight = FontWeight.Black, textAlign = TextAlign.End)
    }
}

@Composable
fun LiveMatchCard(match: Match) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SunYellow),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(match.status.name.uppercase(), color = Ink, fontWeight = FontWeight.Black, fontSize = 14.sp)
            Scoreboard(match, compact = true, light = true)
        }
    }
}

@Composable
fun Scoreboard(match: Match, compact: Boolean, light: Boolean = false) {
    val background = if (light) Color.White else Color(0xFF050608)
    val foreground = if (light) Ink else PaperWhite
    val accent = if (light) FieldGreen else SunYellow

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(8.dp))
            .border(2.dp, accent, RoundedCornerShape(8.dp))
            .padding(if (compact) 12.dp else 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(match.sport.label.uppercase(), color = accent, fontWeight = FontWeight.Black)
            Text("${match.status.name} | ${match.time}", color = foreground, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TeamScore(match.teamA.name, match.teamA.village, match.scoreA, foreground, accent, Modifier.weight(1f))
            Text("VS", color = accent, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp))
            TeamScore(match.teamB.name, match.teamB.village, match.scoreB, foreground, accent, Modifier.weight(1f))
        }
    }
}

@Composable
fun TeamScore(name: String, village: String, score: Int, foreground: Color, accent: Color, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(name, color = foreground, fontWeight = FontWeight.Black, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
        Text(village, color = accent, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(score.toString(), color = foreground, fontWeight = FontWeight.Black, fontSize = 58.sp)
    }
}

@Composable
fun SportDetails(match: Match) {
    when (match.sport) {
        Sport.Cricket -> InfoCard("Cricket Details", "${match.teamA.name}: ${match.scoreA}/${match.wicketsA} in ${match.oversA} overs\n${match.teamB.name}: ${match.scoreB}/${match.wicketsB} in ${match.oversB} overs")
        Sport.Volleyball -> InfoCard("Volleyball Details", "Sets: ${match.teamA.name} ${match.setA} - ${match.setB} ${match.teamB.name}")
        Sport.Kabaddi -> InfoCard("Kabaddi Details", "Raid, bonus, and tackle points are reflected in the live total.")
    }
}

@Composable
fun SportScorerControls(match: Match, onUpdate: (Match) -> Unit) {
    when (match.sport) {
        Sport.Kabaddi -> {
            SectionTitle("Kabaddi Quick Actions")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ScoreButton("Raid +2", Icons.Default.Add, { onUpdate(match.copy(scoreA = match.scoreA + 2, status = MatchStatus.Live)) }, Modifier.weight(1f), FieldGreen)
                ScoreButton("Tackle +2", Icons.Default.Add, { onUpdate(match.copy(scoreB = match.scoreB + 2, status = MatchStatus.Live)) }, Modifier.weight(1f), FieldGreen)
            }
        }
        Sport.Volleyball -> {
            SectionTitle("Volleyball Sets")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ScoreButton("+ Set A", Icons.Default.Add, { onUpdate(match.copy(setA = match.setA + 1)) }, Modifier.weight(1f), FieldGreen)
                ScoreButton("+ Set B", Icons.Default.Add, { onUpdate(match.copy(setB = match.setB + 1)) }, Modifier.weight(1f), FieldGreen)
            }
        }
        Sport.Cricket -> {
            SectionTitle("Cricket Extras")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ScoreButton("+ Wicket A", Icons.Default.Add, { onUpdate(match.copy(wicketsA = (match.wicketsA + 1).coerceAtMost(10))) }, Modifier.weight(1f), AlertRed)
                ScoreButton("+ Wicket B", Icons.Default.Add, { onUpdate(match.copy(wicketsB = (match.wicketsB + 1).coerceAtMost(10))) }, Modifier.weight(1f), AlertRed)
            }
        }
    }
}

@Composable
fun ScoreButton(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier, color: Color) {
    Button(
        onClick = onClick,
        modifier = modifier.height(72.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(8.dp)
    ) {
        Icon(icon, contentDescription = label)
        Spacer(Modifier.width(6.dp))
        Text(label, fontWeight = FontWeight.Black, maxLines = 2, textAlign = TextAlign.Center)
    }
}

@Composable
fun MatchSelector(matches: List<Match>, selected: Match, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
            Text("${selected.sport.label}: ${selected.teamA.name} vs ${selected.teamB.name}", color = PaperWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            matches.forEach { match ->
                DropdownMenuItem(
                    text = { Text("${match.sport.label}: ${match.teamA.name} vs ${match.teamB.name}") },
                    onClick = {
                        onSelect(match.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun SportSelector(selected: Sport, onSelect: (Sport) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Sport.entries.forEach { sport ->
            val isSelected = selected == sport
            Button(
                onClick = { onSelect(sport) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = if (isSelected) SunYellow else PanelSoft, contentColor = if (isSelected) Ink else PaperWhite),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(sport.icon, contentDescription = sport.label)
            }
        }
    }
}

@Composable
fun TeamSelector(label: String, teams: List<Team>, selected: Team, onSelect: (Team) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(label, color = Color(0xFFCBD5E1), fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                Text("${selected.name} (${selected.village})", color = PaperWhite, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                teams.forEach { team ->
                    DropdownMenuItem(
                        text = { Text("${team.name} (${team.village})") },
                        onClick = {
                            onSelect(team)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SetupCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(8.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle(title)
            content()
        }
    }
}

@Composable
fun SportRow(name: String, detail: String, icon: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(8.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(SunYellow, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = name, tint = Ink)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(name, color = PaperWhite, fontWeight = FontWeight.Black)
            Text(detail, color = Color(0xFFCBD5E1), fontSize = 13.sp)
        }
    }
}

@Composable
fun InfoCard(title: String, detail: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(8.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = PaperWhite, fontWeight = FontWeight.Black)
            Text(detail, color = Color(0xFFCBD5E1), fontSize = 13.sp)
        }
    }
}

@Composable
fun MatchMiniCard(match: Match) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(8.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(match.sport.label, color = SunYellow, fontWeight = FontWeight.Black)
                Text(match.status.name, color = PaperWhite, fontWeight = FontWeight.Bold)
            }
            Text("${match.teamA.name} vs ${match.teamB.name}", color = PaperWhite, fontWeight = FontWeight.Black)
            Text("${match.venue} | ${match.time}", color = Color(0xFFCBD5E1), fontSize = 13.sp)
        }
    }
}

@Composable
fun PlayerCard(rank: Int, player: Player) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(8.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("#$rank ${player.name}", color = PaperWhite, fontWeight = FontWeight.Black)
                    Text("${player.team} | ${player.sport.label}", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                }
                Text("${player.points}", color = SunYellow, fontSize = 28.sp, fontWeight = FontWeight.Black)
            }
            HorizontalDivider(color = Color(0xFF374151))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Stat("Matches", player.matches.toString())
                Stat("MOTM", player.manOfTheMatch.toString())
                Stat("Career Pts", player.points.toString())
            }
        }
    }
}

@Composable
fun Stat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = PaperWhite, fontWeight = FontWeight.Black)
        Text(label, color = Color(0xFFCBD5E1), fontSize = 12.sp)
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, color = SunYellow, fontWeight = FontWeight.Black, fontSize = 18.sp)
}

fun Match.toShareText(): String {
    val winner = when {
        scoreA > scoreB -> teamA.name
        scoreB > scoreA -> teamB.name
        else -> "Match tied"
    }
    return """
        $tournament
        ${sport.label} Scorecard

        ${teamA.name} (${teamA.village}): $scoreA
        ${teamB.name} (${teamB.village}): $scoreB

        Status: $status
        Venue: $venue
        Result: $winner
        Man of the Match: ${manOfTheMatch.ifBlank { "To be announced" }}

        Shared from Grama Kalyana Sports
    """.trimIndent()
}

fun Match.toFirebaseMap(): Map<String, Any> {
    return mapOf(
        "id" to id,
        "tournament" to tournament,
        "sport" to sport.name,
        "teamAName" to teamA.name,
        "teamAVillage" to teamA.village,
        "teamBName" to teamB.name,
        "teamBVillage" to teamB.village,
        "venue" to venue,
        "time" to time,
        "scoreA" to scoreA,
        "scoreB" to scoreB,
        "status" to status.name,
        "wicketsA" to wicketsA,
        "wicketsB" to wicketsB,
        "oversA" to oversA,
        "oversB" to oversB,
        "setA" to setA,
        "setB" to setB,
        "manOfTheMatch" to manOfTheMatch,
        "updatedAt" to System.currentTimeMillis()
    )
}

fun DataSnapshot.toMatch(): Match? {
    val sport = child("sport").stringValue()?.let { name ->
        Sport.entries.firstOrNull { it.name == name || it.label == name }
    } ?: return null
    val status = child("status").stringValue()?.let { name ->
        MatchStatus.entries.firstOrNull { it.name == name }
    } ?: MatchStatus.Scheduled

    return Match(
        id = child("id").intValue() ?: key?.toIntOrNull() ?: return null,
        tournament = child("tournament").stringValue() ?: "Grama Kalyana Cup 2026",
        sport = sport,
        teamA = Team(
            child("teamAName").stringValue() ?: "Team A",
            child("teamAVillage").stringValue() ?: "Village A"
        ),
        teamB = Team(
            child("teamBName").stringValue() ?: "Team B",
            child("teamBVillage").stringValue() ?: "Village B"
        ),
        venue = child("venue").stringValue() ?: "Village Ground",
        time = child("time").stringValue() ?: "Scheduled",
        scoreA = child("scoreA").intValue() ?: 0,
        scoreB = child("scoreB").intValue() ?: 0,
        status = status,
        wicketsA = child("wicketsA").intValue() ?: 0,
        wicketsB = child("wicketsB").intValue() ?: 0,
        oversA = child("oversA").stringValue() ?: "0.0",
        oversB = child("oversB").stringValue() ?: "0.0",
        setA = child("setA").intValue() ?: 0,
        setB = child("setB").intValue() ?: 0,
        manOfTheMatch = child("manOfTheMatch").stringValue().orEmpty()
    )
}

fun DataSnapshot.stringValue(): String? = getValue(String::class.java)

fun DataSnapshot.intValue(): Int? {
    return when (val value = value) {
        is Long -> value.toInt()
        is Int -> value
        is Double -> value.toInt()
        is String -> value.toIntOrNull()
        else -> null
    }
}
