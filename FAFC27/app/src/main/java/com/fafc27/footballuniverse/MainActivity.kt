package com.fafc27.footballuniverse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import kotlin.random.Random

private val Ink = Color(0xFF09090D)
private val Panel = Color(0xFF17171E)
private val Crimson = Color(0xFFE13D55)
private val Muted = Color(0xFFAAAAB5)
private val comps = listOf(
    "UEFA Champions League", "UEFA Europa League", "UEFA Conference League",
    "Domestic League", "Domestic Cup", "FIFA World Cup"
)
private val pathways = listOf(
    "Domestic League Route",
    "Domestic Cup Route",
    "Champions League Route",
    "Europa League Route",
    "Conference League Route",
    "International Route • World Cup"
)
data class Player(val name:String, val pos:String, val rating:Int, val value:Int, val nation:String, val age:Int = 25, val era:String = "Today’s Stars") {
    val nationality:String get() = nation.substringBefore(" • ")
    val currentClub:String get() = nation.substringAfter(" • ", "Club information unavailable")
    val imageSearchName:String get() = name
}
data class Manager(
    val name:String,
    var budget:Int,
    val squad:MutableList<Player> = mutableListOf(),
    var competition:String = comps[0],
    var pathway:String = pathways[0],
    var league:String = "Spain • La Liga",
    var club:String = "Choose a club",
    val lineup:MutableMap<Int,String> = mutableMapOf(),
    var tactic:String = "Balanced"
)
data class AIRival(val name:String, var budget:Int = 500, val squad:MutableList<Player> = mutableListOf())
data class AIClubRoster(val club:String, val league:String, val squad:List<Player>)
data class LoadedAuctionDatabase(val auctionPlayers:List<Player>, val aiClubRosters:List<AIClubRoster>)

// 2026/27 club membership snapshot for the six selected European leagues.
private val leagueClubs = linkedMapOf(
    "England • Premier League" to listOf(
        "Arsenal", "Aston Villa", "Bournemouth", "Brentford", "Brighton & Hove Albion", "Chelsea",
        "Coventry City", "Crystal Palace", "Everton", "Fulham", "Hull City", "Ipswich Town",
        "Leeds United", "Liverpool", "Manchester City", "Manchester United", "Newcastle United",
        "Nottingham Forest", "Sunderland", "Tottenham Hotspur"
    ),
    "Spain • La Liga" to listOf(
        "Alavés", "Athletic Club", "Atlético Madrid", "Barcelona", "Celta Vigo", "Deportivo de La Coruña",
        "Elche", "Espanyol", "Getafe", "Levante", "Málaga", "Osasuna", "Racing Santander",
        "Rayo Vallecano", "Real Betis", "Real Madrid", "Real Sociedad", "Sevilla", "Valencia", "Villarreal"
    ),
    "Italy • Serie A" to listOf(
        "Atalanta", "Bologna", "Cagliari", "Como", "Fiorentina", "Frosinone", "Genoa", "Inter Milan",
        "Juventus", "Lazio", "Lecce", "AC Milan", "Monza", "Napoli", "Parma", "Roma", "Sassuolo",
        "Torino", "Udinese", "Venezia"
    ),
    "Germany • Bundesliga" to listOf(
        "FC Augsburg", "Bayern Munich", "Bayer Leverkusen", "Borussia Dortmund", "Borussia Mönchengladbach",
        "Eintracht Frankfurt", "Hamburger SV", "1. FC Köln", "1. FC Union Berlin", "Mainz 05",
        "RB Leipzig", "SC Freiburg", "SC Paderborn", "FC Schalke 04", "SV Elversberg",
        "TSG Hoffenheim", "VfB Stuttgart", "Werder Bremen"
    ),
    "France • Ligue 1" to listOf(
        "AJ Auxerre", "Angers", "AS Monaco", "ESTAC Troyes", "Le Havre", "Le Mans", "Lens", "Lille",
        "Lorient", "Lyon", "Marseille", "Nice", "Paris FC", "Paris Saint-Germain", "Rennes",
        "Stade Brestois", "Strasbourg", "Toulouse"
    ),
    "Netherlands • Eredivisie" to listOf(
        "ADO Den Haag", "Ajax", "AZ", "Excelsior", "FC Groningen", "FC Twente", "FC Utrecht",
        "Feyenoord", "Fortuna Sittard", "Go Ahead Eagles", "NEC Nijmegen", "PEC Zwolle",
        "PSV Eindhoven", "SC Cambuur", "SC Heerenveen", "Sparta Rotterdam", "Telstar", "Willem II"
    )
)
private val leagues = leagueClubs.keys.toList()
data class Standing(val name:String, val played:Int, val won:Int, val drawn:Int, val lost:Int, val gf:Int, val ga:Int, val points:Int)

private val pool = listOf(
    Player("Michael Olise","RW/CAM",90,95,"France • Club to verify",24,"Today’s Stars"),
    Player("Lamine Yamal","RW",92,150,"Spain • Club to verify",19,"Today’s Stars"),
    Player("Jamal Musiala","CAM/CM",91,110,"Germany • Club to verify",23,"Today’s Stars"),
    Player("Florian Wirtz","CAM/CM",91,120,"Germany • Club to verify",23,"Today’s Stars"),
    Player("Cole Palmer","CAM/RW",90,105,"England • Club to verify",24,"Today’s Stars"),
    Player("Bukayo Saka","RW",90,110,"England • Club to verify",25,"Today’s Stars"),
    Player("Jude Bellingham","CM/CAM",93,150,"England • Club to verify",23,"Today’s Stars"),
    Player("Kylian Mbappé","ST/LW",95,180,"France • Club to verify",28,"Today’s Stars"),
    Player("Erling Haaland","ST",94,170,"Norway • Club to verify",26,"Today’s Stars"),
    Player("Vinícius Júnior","LW",93,155,"Brazil • Club to verify",26,"Today’s Stars"),
    Player("Rodri","CDM",92,110,"Spain • Club to verify",30,"Today’s Stars"),
    Player("Pedri","CM",90,110,"Spain • Club to verify",24,"Today’s Stars"),
    Player("Gavi","CM",87,80,"Spain • Club to verify",22,"Today’s Stars"),
    Player("Declan Rice","CDM/CM",90,105,"England • Club to verify",27,"Today’s Stars"),
    Player("Federico Valverde","CM/RM",91,120,"Uruguay • Club to verify",28,"Today’s Stars"),
    Player("Raphinha","RW/LW",89,95,"Brazil • Club to verify",29,"Today’s Stars"),
    Player("Ousmane Dembélé","RW",90,100,"France • Club to verify",29,"Today’s Stars"),
    Player("Khvicha Kvaratskhelia","LW",89,95,"Georgia • Club to verify",25,"Today’s Stars"),
    Player("Victor Osimhen","ST",89,100,"Nigeria • Club to verify",27,"Today’s Stars"),
    Player("Lautaro Martínez","ST",90,105,"Argentina • Club to verify",29,"Today’s Stars"),
    Player("William Saliba","CB",90,95,"France • Club to verify",25,"Today’s Stars"),
    Player("Pau Cubarsí","CB",87,75,"Spain • Club to verify",19,"Today’s Stars"),
    Player("Achraf Hakimi","RB",90,90,"Morocco • Club to verify",28,"Today’s Stars"),
    Player("Alphonso Davies","LB",88,80,"Canada • Club to verify",26,"Today’s Stars"),
    Player("Gianluigi Donnarumma","GK",90,70,"Italy • Club to verify",27,"Today’s Stars"),
    Player("Julián Álvarez","ST/CF",89,95,"Argentina • Club to verify",26,"Today’s Stars"),
    Player("Alexander Isak","ST",89,100,"Sweden • Club to verify",27,"Today’s Stars"),
    Player("Moisés Caicedo","CDM",88,90,"Ecuador • Club to verify",25,"Today’s Stars"),
    Player("João Neves","CM/CDM",88,90,"Portugal • Club to verify",22,"Today’s Stars"),
    Player("Desire Doue","LW/CAM",87,85,"France • Club to verify",21,"Today’s Stars"),
    Player("Endrick","ST",85,75,"Brazil • Club to verify",20,"Today’s Stars"),
    Player("Cristiano Ronaldo","ST",96,100,"Portugal • Icon / club history",41,"Our Era"),
    Player("Lionel Messi","RW/CAM",96,100,"Argentina • Icon / club history",39,"Our Era"),
    Player("Neymar Jr","LW/CAM",94,90,"Brazil • Icon / club history",34,"Our Era"),
    Player("Luis Suárez","ST",92,75,"Uruguay • Icon / club history",39,"Our Era"),
    Player("Luka Modrić","CM",94,70,"Croatia • Icon / club history",41,"Our Era"),
    Player("Toni Kroos","CM",93,65,"Germany • Retired",36,"Our Era"),
    Player("Karim Benzema","ST",93,70,"France • Icon / club history",38,"Our Era"),
    Player("Robert Lewandowski","ST",94,80,"Poland • Icon / club history",38,"Our Era"),
    Player("Sergio Ramos","CB",92,55,"Spain • Icon / club history",40,"Our Era"),
    Player("Sergio Busquets","CDM",91,45,"Spain • Retired",38,"Our Era"),
    Player("Gareth Bale","RW",92,60,"Wales • Retired",37,"Our Era"),
    Player("Eden Hazard","LW",91,50,"Belgium • Retired",35,"Our Era"),
    Player("Mohamed Salah","RW",92,95,"Egypt • Club to verify",34,"Our Era"),
    Player("Kevin De Bruyne","CM/CAM",93,85,"Belgium • Club to verify",35,"Our Era"),
    Player("Virgil van Dijk","CB",91,70,"Netherlands • Club to verify",35,"Our Era"),
    Player("Harry Kane","ST",92,95,"England • Club to verify",33,"Our Era"),
    Player("Antoine Griezmann","CF/CAM",91,65,"France • Club to verify",35,"Our Era"),
    Player("Manuel Neuer","GK",92,45,"Germany • Club to verify",40,"Our Era"),
    Player("Thibaut Courtois","GK",92,65,"Belgium • Club to verify",34,"Our Era"),
    Player("Sadio Mané","LW",90,45,"Senegal • Club to verify",34,"Our Era"),
    Player("Alessandro Del Piero","CF/SS",94,80,"Italy • Icon / retired",52,"Dad’s Era"),
    Player("Andrea Pirlo","CM/CDM",94,75,"Italy • Icon / retired",47,"Dad’s Era"),
    Player("Zinedine Zidane","CAM/CM",97,120,"France • Icon / retired",54,"Dad’s Era"),
    Player("Ronaldinho","LW/CAM",96,110,"Brazil • Icon / retired",46,"Dad’s Era"),
    Player("Ronaldo Nazário","ST",97,120,"Brazil • Icon / retired",50,"Dad’s Era"),
    Player("Thierry Henry","ST/LW",95,100,"France • Icon / retired",49,"Dad’s Era"),
    Player("Kaká","CAM",94,85,"Brazil • Icon / retired",44,"Dad’s Era"),
    Player("Francesco Totti","CF/CAM",94,75,"Italy • Icon / retired",50,"Dad’s Era"),
    Player("Paolo Maldini","CB/LB",97,100,"Italy • Icon / retired",58,"Dad’s Era"),
    Player("Gianluigi Buffon","GK",96,65,"Italy • Icon / retired",48,"Dad’s Era"),
    Player("Fabio Cannavaro","CB",94,65,"Italy • Icon / retired",53,"Dad’s Era"),
    Player("Alessandro Nesta","CB",94,65,"Italy • Icon / retired",50,"Dad’s Era"),
    Player("Steven Gerrard","CM",95,85,"England • Icon / retired",46,"Dad’s Era"),
    Player("Frank Lampard","CM",94,80,"England • Icon / retired",48,"Dad’s Era"),
    Player("Wayne Rooney","ST/CAM",95,85,"England • Icon / retired",41,"Dad’s Era"),
    Player("Paul Scholes","CM",94,70,"England • Icon / retired",52,"Dad’s Era"),
    Player("David Beckham","RM/CM",94,75,"England • Icon / retired",51,"Dad’s Era"),
    Player("Xavi","CM",95,90,"Spain • Icon / retired",46,"Dad’s Era"),
    Player("Andrés Iniesta","CM/CAM",95,90,"Spain • Icon / retired",42,"Dad’s Era"),
    Player("Carles Puyol","CB",93,55,"Spain • Icon / retired",48,"Dad’s Era"),
    Player("Iker Casillas","GK",94,60,"Spain • Icon / retired",45,"Dad’s Era"),
    Player("Didier Drogba","ST",93,65,"Ivory Coast • Icon / retired",48,"Dad’s Era"),
    Player("Samuel Eto’o","ST",94,65,"Cameroon • Icon / retired",45,"Dad’s Era"),
    Player("Clarence Seedorf","CM",93,60,"Netherlands • Icon / retired",50,"Dad’s Era"),
    Player("Andrea Barzagli","CB",91,40,"Italy • Icon / retired",45,"Dad’s Era"),
    Player("Pelé","ST/CF",99,150,"Brazil • Icon / deceased",82,"Grandpa’s Era"),
    Player("Diego Maradona","CAM/SS",99,150,"Argentina • Icon / deceased",60,"Grandpa’s Era"),
    Player("Johan Cruyff","CF/CAM",98,130,"Netherlands • Icon / deceased",68,"Grandpa’s Era"),
    Player("Franz Beckenbauer","CB/Libero",98,120,"Germany • Icon / deceased",78,"Grandpa’s Era"),
    Player("Alfredo Di Stéfano","CF",97,110,"Argentina • Icon / deceased",88,"Grandpa’s Era"),
    Player("Ferenc Puskás","ST",97,100,"Hungary • Icon / deceased",79,"Grandpa’s Era"),
    Player("Garrincha","RW",96,90,"Brazil • Icon / deceased",49,"Grandpa’s Era"),
    Player("Eusébio","ST",96,90,"Portugal • Icon / deceased",71,"Grandpa’s Era"),
    Player("George Best","RW",96,90,"Northern Ireland • Icon / deceased",59,"Grandpa’s Era"),
    Player("Bobby Charlton","CM/AM",96,85,"England • Icon / deceased",86,"Grandpa’s Era"),
    Player("Gerd Müller","ST",97,95,"Germany • Icon / deceased",75,"Grandpa’s Era"),
    Player("Michel Platini","CAM/CM",96,90,"France • Icon / retired",71,"Grandpa’s Era"),
    Player("Zico","CAM",96,90,"Brazil • Icon / retired",73,"Grandpa’s Era"),
    Player("Sócrates","CM/CAM",94,75,"Brazil • Icon / deceased",57,"Grandpa’s Era"),
    Player("Lev Yashin","GK",98,90,"Soviet Union • Icon / deceased",60,"Grandpa’s Era"),
    Player("Bobby Moore","CB",96,80,"England • Icon / deceased",51,"Grandpa’s Era"),
    Player("Paolo Rossi","ST",94,70,"Italy • Icon / deceased",64,"Grandpa’s Era"),
    Player("Rivelino","LW/CAM",95,75,"Brazil • Icon / retired",80,"Grandpa’s Era"),
    Player("Raymond Kopa","CAM/RW",94,70,"France • Icon / deceased",85,"Grandpa’s Era"),
    Player("Gianni Rivera","CAM",93,65,"Italy • Icon / retired",83,"Grandpa’s Era"),
)

private const val AUCTION_DATABASE_URL = "https://raw.githubusercontent.com/RonGO4/Football-Player-Dataset-2022-2023-/main/Football%20player_stats%20.csv"

private fun normalizePlayerName(name:String):String = java.text.Normalizer.normalize(name, java.text.Normalizer.Form.NFD)
    .replace(Regex("\\p{Mn}+"), "")
    .lowercase()
    .replace(Regex("[^a-z0-9]"), "")

private fun parseCsvRow(line:String):List<String> {
    val fields=mutableListOf<String>()
    val cell=StringBuilder()
    var quoted=false
    var i=0
    while(i<line.length) {
        val c=line[i]
        when {
            c=='"' && quoted && i+1<line.length && line[i+1]=='"' -> { cell.append('"'); i++ }
            c=='"' -> quoted=!quoted
            c==',' && !quoted -> { fields.add(cell.toString().trim()); cell.setLength(0) }
            else -> cell.append(c)
        }
        i++
    }
    fields.add(cell.toString().trim())
    return fields
}

private fun csvNumber(row:List<String>, index:Int):Double = row.getOrNull(index)?.replace(",", "")?.toDoubleOrNull() ?: 0.0

private suspend fun loadExpandedAuctionPlayers():LoadedAuctionDatabase = withContext(Dispatchers.IO) {
    val connection=URL(AUCTION_DATABASE_URL).openConnection()
    connection.connectTimeout=15000
    connection.readTimeout=20000
    val csv=connection.getInputStream().bufferedReader().use { it.readText() }
    val bestByName=linkedMapOf<String,Pair<List<String>,Double>>()
    csv.lineSequence().drop(1).forEach { line ->
        if(line.isBlank()) return@forEach
        val row=parseCsvRow(line)
        val name=row.getOrNull(0)?.trim().orEmpty()
        if(name.isBlank() || row.size<8) return@forEach
        val key=normalizePlayerName(name)
        if(key.isBlank()) return@forEach
        val minutes=csvNumber(row,7)
        val previous=bestByName[key]
        if(previous==null || minutes>previous.second) bestByName[key]=row to minutes
    }
    fun makePlayer(row:List<String>):Player {
        val name=row.getOrNull(0)?.trim().orEmpty()
        val code=row.getOrNull(1)?.trim().orEmpty().ifBlank { "INT" }
        val rawPos=row.getOrNull(2).orEmpty().uppercase()
        val positions=rawPos.split(',').map { it.trim() }.filter { it.isNotBlank() }
        val mapped=positions.map { p -> when(p) { "GK" -> "GK"; "DF" -> "CB"; "MF" -> "CM"; "FW" -> "ST"; else -> p } }.distinct()
        val position=mapped.joinToString("/").ifBlank { "CM" }
        val club=row.getOrNull(3)?.trim().orEmpty().ifBlank { "Unknown club" }
        val born=row.getOrNull(5)?.toIntOrNull() ?: 2000
        val age=(2026-born).coerceIn(16,45)
        val appearances=csvNumber(row,6)
        val minutes=csvNumber(row,7)
        val goals=csvNumber(row,9)
        val assists=csvNumber(row,10)
        val rating=(62 + (appearances/4.0).toInt().coerceAtMost(6) + (goals*0.7).toInt().coerceAtMost(8) + (assists*0.5).toInt().coerceAtMost(5) + (minutes/1800.0).toInt().coerceAtMost(4)).coerceIn(60,89)
        val value=((rating-55)*2).coerceIn(1,75)
        return Player(name,position,rating,value,"$code • $club (2022/23 snapshot)",age,"2022/23 Archive")
    }
    val baseKeys=pool.map { normalizePlayerName(it.name) }.toSet()
    val archiveRows=bestByName.values.map { it.first }.filter { row -> normalizePlayerName(row[0]) !in baseKeys }
    val archivePlayers=archiveRows.map { makePlayer(it) }
    // Seed four real AI clubs with their own archived squads. These players are removed from the auction pool.
    val aiClubRosters=archiveRows.groupBy { it.getOrNull(3)?.trim().orEmpty() }
        .filter { (club,rows) -> club.isNotBlank() && rows.size>=11 }
        .entries
        .sortedByDescending { it.value.size }
        .take(4)
        .map { (club,rows) ->
            AIClubRoster(club, rows.firstOrNull()?.getOrNull(4).orEmpty(), rows.sortedByDescending { csvNumber(it,7) }.take(15).map { makePlayer(it) })
        }
    val reservedNames=aiClubRosters.flatMap { it.squad }.map { normalizePlayerName(it.name) }.toSet()
    val auctionPlayers=archivePlayers.filterNot { normalizePlayerName(it.name) in reservedNames }
        .sortedWith(compareByDescending<Player> { it.rating }.thenBy { it.name })
        .take(1200)
    LoadedAuctionDatabase(auctionPlayers,aiClubRosters)
}


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FAFC27App() }
    }
}

@Composable
fun FAFC27App() {
    var screen by remember { mutableStateOf("home") }
    var playerCount by remember { mutableIntStateOf(4) }
    var budget by remember { mutableIntStateOf(500) }
    var squadSize by remember { mutableIntStateOf(18) }
    var managers by remember { mutableStateOf(listOf<Manager>()) }
    var managerNames by remember { mutableStateOf((1..10).map { "Player $it" }) }
    var available by remember { mutableStateOf(pool.shuffled()) }
    var turn by remember { mutableIntStateOf(0) }
    var current by remember { mutableStateOf<Player?>(null) }
    var bid by remember { mutableIntStateOf(1) }
    var log by remember { mutableStateOf("Welcome to the auction room.") }
    var table by remember { mutableStateOf(emptyList<Standing>()) }
    var selectedComp by remember { mutableStateOf(comps[0]) }
    var aiRivals by remember { mutableStateOf(listOf<AIRival>()) }
    var aiRivalTemplates by remember { mutableStateOf(listOf<AIRival>()) }
    var passCount by remember { mutableIntStateOf(0) }
    var selectedManager by remember { mutableIntStateOf(0) }
    var selectedProfile by remember { mutableStateOf<Player?>(null) }
    var matchReport by remember { mutableStateOf("Set your tactics, then simulate a match.") }
    var transferFeed by remember { mutableStateOf(listOf("Transfer market opened. Player movements in this session appear here.")) }
    var auctionPool by remember { mutableStateOf(pool) }
    var databaseStatus by remember { mutableStateOf("CONNECTING TO PLAYER DATABASE...") }
    var databaseReady by remember { mutableStateOf(false) }
    var databaseAttempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(databaseAttempt) {
        databaseReady=false
        databaseStatus="LOADING REAL PLAYER DATABASE..."
        val loaded=runCatching { loadExpandedAuctionPlayers() }.getOrNull()
        if(loaded!=null && loaded.auctionPlayers.size>=804 && loaded.aiClubRosters.size>=4) {
            auctionPool=(pool+loaded.auctionPlayers).distinctBy { normalizePlayerName(it.name) }
            aiRivalTemplates=loaded.aiClubRosters.map { AIRival("AI • ${it.club}",500,it.squad.toMutableList()) }
            aiRivals=aiRivalTemplates.map { it.copy(squad=it.squad.toMutableList()) }
            databaseReady=auctionPool.size>=900
            databaseStatus=if(databaseReady) "DATABASE READY • ${auctionPool.size} AUCTION PLAYERS • ${aiRivalTemplates.size} AI CLUB SQUADS EXCLUDED" else "DATABASE INCOMPLETE • ${auctionPool.size} PLAYERS"
        } else {
            databaseStatus="DATABASE LOAD FAILED • CHECK INTERNET AND RETRY"
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary=Crimson, background=Ink, surface=Panel, onBackground=Color.White, onSurface=Color.White)) {
        Surface(Modifier.fillMaxSize(), color=Ink) {
            when(screen) {
                "home" -> HomeScreen(playerCount, {playerCount=it}, budget, {onBudgetValue -> budget=onBudgetValue}, squadSize, {squadSize=it}, managerNames, {managerNames=it}, databaseStatus, databaseReady, {databaseAttempt++}, {
                    managers = (0 until playerCount).map { Manager(managerNames[it].ifBlank { "Player ${it+1}" }, budget) }
                    available = auctionPool.shuffled(); turn=0; current=available.firstOrNull(); bid=1; passCount=0; aiRivals=aiRivalTemplates.map { it.copy(budget=500,squad=it.squad.toMutableList()) }; log="Auction opened. ${managers[0].name}, you're up."
                    screen="auction"
                })
                "auction" -> AuctionScreen(managers, available, turn, current, bid, log, squadSize, auctionPool.size,
                    onBid={ amount ->
                        val p=current ?: return@AuctionScreen
                        val m=managers[turn]
                        if(amount <= m.budget && m.squad.size < squadSize) {
                            m.budget-=amount; m.squad.add(p); available=available.filterNot { it.name==p.name }; passCount=0
                            log="${m.name} signed ${p.name} for $${amount}M."
                            advance(managers, available, turn, squadSize) { t,p2 -> turn=t; current=p2; bid=1; if(p2==null) screen="competitions" }
                        } else log="Not enough budget or squad is full."
                    },
                    onPass={
                        passCount += 1
                        log="${managers[turn].name} passed on ${current?.name ?: "the player"}."
                        if(passCount >= managers.size && current != null) {
                            val p=current!!
                            val interested=aiRivals.filter { it.squad.size < squadSize && it.budget >= p.value }.maxByOrNull { it.budget - p.value }
                            if(interested != null && Random.nextInt(100) < (p.rating + 5).coerceAtMost(95)) {
                                val updated=aiRivals.map { rival -> if(rival.name==interested.name) rival.apply { budget-=p.value; squad.add(p) } else rival }
                                aiRivals=updated
                                log="All human managers passed. ${interested.name} entered late and signed ${p.name} for $${p.value}M."
                                transferFeed=listOf("${p.name} → ${interested.name} for $${p.value}M") + transferFeed
                            } else log="All human managers passed. AI rivals declined ${p.name}."
                            val remaining=available.filterNot { it.name==p.name }; available=remaining; passCount=0
                            advance(managers, remaining, turn, squadSize) { t,p2 -> turn=t; current=p2; bid=1; if(p2==null) screen="competitions" }
                        } else {
                            advance(managers, available, turn, squadSize) { t,p2 -> turn=t; current=p2; bid=1; if(p2==null) screen="competitions" }
                        }
                    },
                    onBack={screen="home"})
                "competitions" -> CompetitionScreen(managers, { idx,comp -> managers[idx].competition=comp; managers=managers.toList() }, { idx,path -> managers[idx].pathway=path; managers=managers.toList() }, { idx,league,club ->
                    managers[idx].league=league; managers[idx].club=club; managers=managers.toList()
                }, {
                    table = simulate(managers); screen="season"
                })
                "season" -> SeasonScreen(managers, table, {screen="competitions"}, {screen="home"}, { selectedManager=it; screen="tactics" }, { screen="market" }, { matchReport=runMatch(managers); screen="match" })
                "tactics" -> TacticalScreen(managers, selectedManager, { idx -> selectedManager=idx }, { screen="season" }, { matchReport=runMatch(managers); screen="match" })
                "market" -> TransferMarketScreen(managers, aiRivals, transferFeed, { transferFeed=it }, { rivalIndex, sellerIndex, playerName ->
                    val p=managers[sellerIndex].squad.firstOrNull { it.name==playerName }
                    val rival=aiRivals.getOrNull(rivalIndex)
                    if(p!=null && rival!=null && rival.budget>=p.value) {
                        managers[sellerIndex].squad.remove(p); managers[sellerIndex].budget+=p.value
                        rival.squad.add(p); rival.budget-=p.value
                        transferFeed=listOf("${p.name}: ${managers[sellerIndex].name} → ${rival.name} · $${p.value}M")+transferFeed
                    }
                }, { screen="season" })
                "match" -> MatchScreen(matchReport, { screen="tactics" }, { screen="season" })
                else -> SeasonScreen(managers, table, {screen="competitions"}, {screen="home"}, { selectedManager=it; screen="tactics" }, { screen="market" }, { matchReport=runMatch(managers); screen="match" })
            }
            selectedProfile?.let { PlayerProfileDialog(it) { selectedProfile=null } }
        }
    }
}

private fun advance(ms:List<Manager>, avail:List<Player>, oldTurn:Int, max:Int, update:(Int,Player?)->Unit) {
    if(avail.isEmpty() || ms.all { it.squad.size>=max }) { update(oldTurn,null); return }
    var next=(oldTurn+1)%ms.size
    var tries=0
    while(ms[next].squad.size>=max && tries<ms.size) { next=(next+1)%ms.size; tries++ }
    update(next,avail.firstOrNull())
}

@Composable
fun Header(sub:String) {
    Column(Modifier.fillMaxWidth().background(Panel).padding(20.dp)) {
        Text("FAFC27", color=Color.White, fontSize=25.sp, fontWeight=FontWeight.Black, letterSpacing=5.sp)
        Row(verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(6.dp).background(Crimson, RoundedCornerShape(50)))
            Spacer(Modifier.width(7.dp))
            Text("FOOTBALL UNIVERSE  /  $sub", color=Muted, fontSize=9.sp, fontWeight=FontWeight.Bold, letterSpacing=2.sp)
        }
    }
}

@Composable
fun Card(content:@Composable ColumnScope.()->Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp), content=content)
}
@Composable
fun HomeScreen(count:Int,onCount:(Int)->Unit,budget:Int,onBudget:(Int)->Unit,size:Int,onSize:(Int)->Unit,names:List<String>,onNames:(List<String>)->Unit,databaseStatus:String,databaseReady:Boolean,onRetryDatabase:()->Unit,start:()->Unit) {
    Column(Modifier.fillMaxSize()) {
        Header("CREATE YOUR DYNASTY")
        LazyColumn(Modifier.weight(1f).padding(16.dp), verticalArrangement=Arrangement.spacedBy(14.dp)) {
            item { Text("BUILD YOUR DYNASTY.", fontSize=29.sp, fontWeight=FontWeight.Black, letterSpacing=(-1).sp); Text("Real players. Real clubs. Your football universe.", color=Muted) }
            item { Card {
                Text("MANAGERS", color=Crimson, fontWeight=FontWeight.Bold)
                Text("$count players", fontSize=26.sp, fontWeight=FontWeight.Bold)
                Slider(value=count.toFloat(), onValueChange={onCount(it.toInt())}, valueRange=2f..10f, steps=7, colors=SliderDefaults.colors(thumbColor=Crimson,activeTrackColor=Crimson))
                Row(horizontalArrangement=Arrangement.SpaceBetween, modifier=Modifier.fillMaxWidth()) { Text("2"); Text("10") }
            } }
            item { Card {
                Text("MANAGER NAMES", color=Crimson, fontWeight=FontWeight.Bold)
                (0 until count).forEach { i ->
                    OutlinedTextField(value=names[i], onValueChange={v->onNames(names.toMutableList().also{it[i]=v})}, label={Text("Manager ${i+1}")}, modifier=Modifier.fillMaxWidth().padding(top=5.dp), singleLine=true)
                }
            } }
            item { Card {
                Text("STARTING BUDGET", color=Crimson, fontWeight=FontWeight.Bold)
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { listOf(100,250,500,1000).forEach { v -> FilterChip(selected=budget==v,onClick={onBudget(v)},label={Text(if(v==1000) "$1B" else "$${v}M")}) } }
                Spacer(Modifier.height(12.dp)); Text("SQUAD SIZE", color=Crimson, fontWeight=FontWeight.Bold)
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { listOf(18,22,26,30).forEach { v -> FilterChip(selected=size==v,onClick={onSize(v)},label={Text("$v players")}) } }
            } }
            item { Card {
                Text("AUCTION DATABASE", color=Crimson, fontWeight=FontWeight.Bold)
                Text(databaseStatus, color=if(databaseReady) Color(0xFF77D6A0) else Muted, fontSize=12.sp, fontWeight=FontWeight.Bold)
                Text("Includes the hand-curated stars and legends plus a distinct 2022/23 top-league player archive. Archive ratings and values are game estimates, not official ratings.", color=Muted, fontSize=10.sp)
                if(!databaseReady) TextButton(onClick=onRetryDatabase) { Text("RETRY DATABASE LOAD", color=Crimson) }
            } }
            item { Button(onClick=start, enabled=databaseReady, modifier=Modifier.fillMaxWidth().height(54.dp), colors=ButtonDefaults.buttonColors(containerColor=Crimson, disabledContainerColor=Color.DarkGray)) { Icon(Icons.Default.SportsSoccer,null); Spacer(Modifier.width(8.dp)); Text(if(databaseReady) "CREATE FOOTBALL UNIVERSE" else "WAITING FOR 900+ PLAYERS",fontWeight=FontWeight.Bold) } }
            item { Text("Internet required to load the expanded player archive • No account required", color=Muted, fontSize=11.sp) }
        }
    }
}

@Composable
fun AuctionScreen(ms:List<Manager>,available:List<Player>,turn:Int,current:Player?,bid:Int,log:String,max:Int,totalPlayers:Int,onBid:(Int)->Unit,onPass:()->Unit,onBack:()->Unit) {
    var amount by remember(current,turn) { mutableIntStateOf(maxOf(1,current?.value?.div(10) ?: 1)) }
    var showProfile by remember(current) { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Header("LIVE AUCTION")
        Column(Modifier.weight(1f).padding(16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween) {
                Text("LOT ${totalPlayers-available.size+1}", color=Muted); Text("${available.size} PLAYERS LEFT", color=Crimson, fontWeight=FontWeight.Bold)
            }
            Card {
                Text("ON THE BLOCK", color=Crimson, fontWeight=FontWeight.Bold)
                current?.let { PlayerCard(it) }
                current?.let { TextButton(onClick={ showProfile=true }) { Text("PLAYER PROFILE  ↗", color=Crimson) } }
                current?.let { Text("${it.pos}  •  ${it.nationality}  •  OVR ${it.rating}  •  Est. $${it.value}M", color=Muted) }
            }
            Card {
                Text("CURRENT MANAGER", color=Crimson, fontWeight=FontWeight.Bold)
                Text(ms.getOrNull(turn)?.name ?: "Complete", fontSize=22.sp, fontWeight=FontWeight.Bold)
                Text("Budget: $${ms.getOrNull(turn)?.budget ?: 0}M  |  Squad: ${ms.getOrNull(turn)?.squad?.size ?: 0}/$max", color=Muted)
                Spacer(Modifier.height(10.dp))
                Text("Offer: $$amount M", fontSize=25.sp, fontWeight=FontWeight.Bold)
                Slider(value=amount.toFloat(), onValueChange={amount=it.toInt().coerceAtLeast(1)}, valueRange=1f..500f, colors=SliderDefaults.colors(thumbColor=Crimson,activeTrackColor=Crimson))
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick={amount=(amount-5).coerceAtLeast(1)}) { Text("-5") }
                    OutlinedButton(onClick={amount+=5}) { Text("+5") }
                    Button(onClick={onBid(amount)}, colors=ButtonDefaults.buttonColors(containerColor=Crimson), modifier=Modifier.weight(1f)) { Icon(Icons.Default.Gavel,null); Text(" SIGN PLAYER") }
                }
                TextButton(onClick=onPass, modifier=Modifier.fillMaxWidth()) { Text("PASS THIS PLAYER", color=Muted) }
            }
            Card { Text("AUCTION FEED", color=Crimson, fontWeight=FontWeight.Bold); Text(log, color=Muted) }
            Text("This first build uses turn-based offers. Competitive AI bidding and real-time multiplayer are planned for the next build.", color=Muted, fontSize=11.sp)
        }
        TextButton(onClick=onBack, modifier=Modifier.align(Alignment.Start)) { Icon(Icons.Default.ArrowBack,null); Text("Setup") }
    }
    if(showProfile && current!=null) PlayerProfileDialog(current) { showProfile=false }
}

@Composable
fun CompetitionScreen(ms:List<Manager>,onCompetition:(Int,String)->Unit,onPathway:(Int,String)->Unit,onClubSetup:(Int,String,String)->Unit,finish:()->Unit) {
    Column(Modifier.fillMaxSize()) {
        Header("BUILD YOUR CLUBS")
        LazyColumn(Modifier.weight(1f).padding(16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
            item {
                Text("CLAIM A PLACE IN FOOTBALL.", fontSize=25.sp, fontWeight=FontWeight.Black)
                Text("Choose from all clubs in the six selected European top divisions for the 2026/27 season: Premier League, La Liga, Serie A, Bundesliga, Ligue 1 and Eredivisie. Each manager replaces one club.", color=Muted)
            }
            items(ms.indices.toList()) { i ->
                Card {
                    Text(ms[i].name, fontSize=19.sp, fontWeight=FontWeight.Bold)
                    Text("${ms[i].squad.size} players • $${ms[i].budget}M remaining", color=Muted, fontSize=12.sp)
                    var leagueExpanded by remember { mutableStateOf(false) }
                    var clubExpanded by remember { mutableStateOf(false) }
                    var compExpanded by remember { mutableStateOf(false) }
                    var pathwayExpanded by remember { mutableStateOf(false) }
                    val usedByOthers = ms.filterIndexed { index, _ -> index != i }.map { it.club }.filter { it != "Choose a club" }.toSet()
                    val options = leagueClubs[ms[i].league].orEmpty().filterNot { it in usedByOthers }
                    Text("COUNTRY / LEAGUE", color=Crimson, fontSize=10.sp, fontWeight=FontWeight.Bold)
                    Box {
                        OutlinedButton(onClick={leagueExpanded=true}, modifier=Modifier.fillMaxWidth()) { Text(ms[i].league); Spacer(Modifier.weight(1f)); Text("⌄") }
                        DropdownMenu(expanded=leagueExpanded,onDismissRequest={leagueExpanded=false}) {
                            leagues.forEach { league -> DropdownMenuItem(text={Text(league)},onClick={onClubSetup(i,league,"Choose a club");leagueExpanded=false}) }
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                    Text("REAL CLUB TO REPLACE", color=Crimson, fontSize=10.sp, fontWeight=FontWeight.Bold)
                    Box {
                        OutlinedButton(onClick={clubExpanded=true}, modifier=Modifier.fillMaxWidth()) { Text(ms[i].club); Spacer(Modifier.weight(1f)); Text("⌄") }
                        DropdownMenu(expanded=clubExpanded,onDismissRequest={clubExpanded=false}) {
                            options.forEach { club -> DropdownMenuItem(text={Text(club)},onClick={onClubSetup(i,ms[i].league,club);clubExpanded=false}) }
                        }
                    }
                    if (ms[i].club == "Choose a club") Text("Your custom club will take this club's place. A real club can only be replaced once per game.", color=Muted, fontSize=11.sp)
                    else Text("${ms[i].club} will be replaced by ${ms[i].name} in ${ms[i].league}.", color=Crimson, fontSize=11.sp)
                    Divider(color=Color.DarkGray, modifier=Modifier.padding(vertical=8.dp))
                    Text("PLAYER CAREER PATHWAY", color=Crimson, fontSize=10.sp, fontWeight=FontWeight.Bold)
                    Box {
                        OutlinedButton(onClick={pathwayExpanded=true}, modifier=Modifier.fillMaxWidth()) { Text(ms[i].pathway); Spacer(Modifier.weight(1f)); Text("⌄") }
                        DropdownMenu(expanded=pathwayExpanded,onDismissRequest={pathwayExpanded=false}) {
                            pathways.forEach { path -> DropdownMenuItem(text={Text(path)},onClick={onPathway(i,path);pathwayExpanded=false}) }
                        }
                    }
                    Text("TARGET COMPETITION", color=Crimson, fontSize=10.sp, fontWeight=FontWeight.Bold)
                    Box {
                        OutlinedButton(onClick={compExpanded=true}, modifier=Modifier.fillMaxWidth()) { Text(ms[i].competition); Spacer(Modifier.weight(1f)); Text("⌄") }
                        DropdownMenu(expanded=compExpanded,onDismissRequest={compExpanded=false}) {
                            comps.forEach { c -> DropdownMenuItem(text={Text(c)},onClick={onCompetition(i,c);compExpanded=false}) }
                        }
                    }
                    Text(
                        if (ms[i].competition == "FIFA World Cup" || ms[i].pathway.contains("World Cup"))
                            "WORLD CUP PATH: your club players can be selected for their national teams by nationality. International tournament simulation is a separate mode."
                        else "PATHWAY: progress through the selected route and target competition.",
                        color=Muted, fontSize=10.sp
                    )
                }
            }
            item {
                val ready = ms.all { it.club != "Choose a club" }
                Button(onClick=finish, enabled=ready, modifier=Modifier.fillMaxWidth().height(54.dp), colors=ButtonDefaults.buttonColors(containerColor=Crimson)) { Text(if(ready) "SIMULATE SEASON" else "CHOOSE A CLUB FOR EVERY MANAGER", fontWeight=FontWeight.Bold) }
            }
        }
    }
}

private fun simulate(ms:List<Manager>):List<Standing> {
    return ms.map { m ->
        val strength: Double = if (m.squad.isEmpty()) 65.0 else m.squad.map { it.rating }.average()
        val w = (strength / 14.0).toInt().coerceIn(2, 8)
        val d = Random.nextInt(1, 4)
        val l = (10 - w - d).coerceAtLeast(0)
        val gf = Random.nextInt(12, 30) + (strength - 75.0).toInt().coerceAtLeast(0) / 4
        val ga = Random.nextInt(8, 25)
        Standing(m.name, 10, w, d, l, gf, ga, w * 3 + d)
    }.sortedWith(compareByDescending<Standing> { it.points }.thenByDescending { it.gf - it.ga })
}

@Composable
fun SeasonScreen(ms:List<Manager>,table:List<Standing>,back:()->Unit,home:()->Unit,openTactics:(Int)->Unit,openMarket:()->Unit,playMatch:()->Unit) {
    var profile by remember { mutableStateOf<Player?>(null) }
    Column(Modifier.fillMaxSize()) {
        Header("SEASON RESULTS")
        LazyColumn(Modifier.weight(1f).padding(16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
            item { Text("THE TABLE", fontSize=28.sp, fontWeight=FontWeight.Black); Text("A simulated ten-match competition snapshot", color=Muted) }
            item { Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { Button(onClick=openMarket, modifier=Modifier.weight(1f), colors=ButtonDefaults.buttonColors(containerColor=Crimson)) { Text("TRANSFER MARKET") }; OutlinedButton(onClick=playMatch, modifier=Modifier.weight(1f)) { Text("PLAY MATCH") } } }
            items(table.indices.toList()) { i ->
                val s=table[i]
                Card {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("#${i+1}", color=Crimson, fontSize=22.sp, fontWeight=FontWeight.Black, modifier=Modifier.width(42.dp))
                        Column(Modifier.weight(1f)) { Text(s.name, fontWeight=FontWeight.Bold); Text("P ${s.played}  W ${s.won}  D ${s.drawn}  L ${s.lost}  GD ${s.gf-s.ga}", color=Muted, fontSize=11.sp) }
                        Text("${s.points} PTS", color=Crimson, fontWeight=FontWeight.Black)
                    }
                }
            }
            item { Text("CLUB SQUADS", fontSize=23.sp, fontWeight=FontWeight.Black) }
            items(ms) { m ->
                Card {
                    Text(m.name, fontWeight=FontWeight.Bold)
                    Text("Replaces ${m.club}  •  ${m.league}", color=Crimson, fontSize=12.sp)
                    Text("PATHWAY: ${m.pathway}  •  TARGET: ${m.competition}", color=Muted, fontSize=10.sp)
                    Text("${m.squad.size} players • Remaining $${m.budget}M", color=Muted, fontSize=12.sp)
                    TextButton(onClick={openTactics(ms.indexOf(m))}) { Text("EDIT FORMATION & TACTICS  ↗", color=Crimson) }
                    m.squad.forEach { p -> TextButton(onClick={profile=p}, contentPadding=PaddingValues(vertical=1.dp)) { Text("• ${p.name} (${p.pos}, ${p.rating})", fontSize=12.sp, color=Color.White) } }
                }
            }
            item {
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick=back, modifier=Modifier.weight(1f)) { Text("Competitions") }
                    Button(onClick=home, modifier=Modifier.weight(1f), colors=ButtonDefaults.buttonColors(containerColor=Crimson)) { Text("New game") }
                }
            }
        }
    }
    profile?.let { PlayerProfileDialog(it) { profile=null } }
}

data class LivePlayerInfo(val photo:String?, val club:String?, val nationality:String?, val age:Int?)

suspend fun fetchPlayerInfo(name:String):LivePlayerInfo = withContext(Dispatchers.IO) {
    runCatching {
        val key = java.net.URLEncoder.encode(name, "UTF-8")
        val connection=URL("https://www.thesportsdb.com/api/v1/json/3/searchplayers.php?p=$key").openConnection()
        connection.connectTimeout=6000
        connection.readTimeout=6000
        val json = JSONObject(connection.getInputStream().bufferedReader().use { it.readText() })
        val item=json.optJSONArray("player")?.optJSONObject(0)
        val born=item?.optString("dateBorn").orEmpty()
        val age=runCatching { java.time.Period.between(java.time.LocalDate.parse(born.take(10)), java.time.LocalDate.now()).years }.getOrNull()
        LivePlayerInfo(item?.optString("strThumb")?.takeIf { it.startsWith("https://") }, item?.optString("strTeam")?.takeIf { it.isNotBlank() && it!="null" }, item?.optString("strNationality")?.takeIf { it.isNotBlank() && it!="null" }, age)
    }.getOrElse { LivePlayerInfo(null,null,null,null) }
}

@Composable
fun PlayerPortrait(player:Player, modifier:Modifier=Modifier) {
    var photo by remember(player.name) { mutableStateOf<String?>(null) }
    LaunchedEffect(player.name) { photo=fetchPlayerInfo(player.name).photo }
    Box(modifier.background(Color(0xFF25232B), RoundedCornerShape(14.dp)), contentAlignment=Alignment.Center) {
        if (photo != null) AsyncImage(model=photo, contentDescription=player.name, modifier=Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)), contentScale=ContentScale.Crop)
        else Text(player.name.split(" ").take(2).mapNotNull { it.firstOrNull()?.toString() }.joinToString(""), color=Crimson, fontSize=25.sp, fontWeight=FontWeight.Black)
    }
}

@Composable
fun PlayerCard(player:Player, modifier:Modifier=Modifier, onClick:(()->Unit)?=null) {
    Row(modifier.fillMaxWidth().then(if(onClick!=null) Modifier.clickable { onClick() } else Modifier).background(Panel, RoundedCornerShape(14.dp)).padding(10.dp), verticalAlignment=Alignment.CenterVertically) {
        PlayerPortrait(player, Modifier.size(68.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(player.name, fontWeight=FontWeight.Bold, fontSize=16.sp, maxLines=1, overflow=TextOverflow.Ellipsis)
            Text("${player.pos}  •  ${player.nationality}  •  ${player.era}", color=Muted, fontSize=10.sp)
            Text(player.currentClub, color=Crimson, fontSize=11.sp)
        }
        Column(horizontalAlignment=Alignment.End) {
            Text("${player.rating}", color=Color.White, fontWeight=FontWeight.Black, fontSize=22.sp)
            Text("OVR", color=Muted, fontSize=9.sp)
        }
    }
}

@Composable
fun PlayerProfileDialog(player:Player,onClose:()->Unit) {
    var live by remember(player.name) { mutableStateOf<LivePlayerInfo?>(null) }
    LaunchedEffect(player.name) { live=fetchPlayerInfo(player.name) }
    AlertDialog(onDismissRequest=onClose, containerColor=Panel, title={Text("PLAYER PROFILE", color=Crimson, fontWeight=FontWeight.Black)}, text={
        Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
            PlayerPortrait(player, Modifier.fillMaxWidth().height(170.dp))
            Text(player.name, fontSize=23.sp, fontWeight=FontWeight.Black)
            Text("${live?.nationality ?: player.nationality}  •  Age ${live?.age ?: player.age}  •  ${player.pos}", color=Muted)
            Text("ERA  /  ${player.era}", color=Crimson, fontWeight=FontWeight.Bold)
            Text("CURRENT CLUB  /  ${live?.club ?: player.currentClub}", color=Crimson, fontWeight=FontWeight.Bold)
            Text(if(live?.club!=null) "Live profile lookup available" else "Using saved club information; live lookup unavailable", color=Muted, fontSize=9.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween) {
                Column { Text("OVERALL", color=Muted, fontSize=10.sp); Text("${player.rating}", fontSize=25.sp, fontWeight=FontWeight.Black) }
                Column { Text("EST. VALUE", color=Muted, fontSize=10.sp); Text("$${player.value}M", fontSize=25.sp, fontWeight=FontWeight.Black) }
            }
            Text("Profile portrait is retrieved from TheSportsDB when available. Club and player data in this prototype are curated and should be refreshed before a real-world season.", color=Muted, fontSize=10.sp)
        }
    }, confirmButton={ TextButton(onClick=onClose) { Text("CLOSE", color=Crimson) } })
}

@Composable
fun TacticalScreen(ms:List<Manager>,managerIndex:Int,onManager:(Int)->Unit,onBack:()->Unit,onPlay:()->Unit) {
    val manager=ms.getOrNull(managerIndex) ?: return
    var chosen by remember(managerIndex) { mutableStateOf(manager.squad.firstOrNull()?.name ?: "") }
    var menu by remember { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Header("TACTICAL LAB")
        Row(Modifier.fillMaxWidth().padding(horizontal=14.dp, vertical=8.dp), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            ms.forEachIndexed { i,m -> FilterChip(selected=i==managerIndex,onClick={onManager(i)},label={Text(m.name.take(10))}) }
        }
        Column(Modifier.weight(1f).padding(14.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Text("${manager.name.uppercase()} / FORMATION BUILDER", color=Crimson, fontWeight=FontWeight.Black, fontSize=12.sp)
            Text("Choose a player, then tap a pitch position. Tap a filled position to clear it.", color=Muted, fontSize=11.sp)
            Box {
                OutlinedButton(onClick={menu=true}, modifier=Modifier.fillMaxWidth()) { Text("SELECT PLAYER: ${chosen.ifBlank { "Choose from squad" }}"); Spacer(Modifier.weight(1f)); Text("⌄") }
                DropdownMenu(expanded=menu,onDismissRequest={menu=false}) { manager.squad.forEach { p -> DropdownMenuItem(text={Text("${p.name} · ${p.pos}")},onClick={chosen=p.name;menu=false}) } }
            }
            Card {
                Text("PITCH / FREE POSITIONING", color=Crimson, fontWeight=FontWeight.Bold)
                Text("Tap any of 25 pitch zones to place the selected player. Tap again to remove.", color=Muted, fontSize=9.sp)
                for(row in 0..4) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceEvenly) {
                        for(col in 0..4) {
                            val index=row*5+col
                            val placed=manager.lineup[index]
                            val p=manager.squad.firstOrNull { it.name==placed }
                            Box(Modifier.weight(1f).padding(3.dp).height(48.dp).background(if(p!=null) Crimson.copy(alpha=.22f) else Color(0xFF193B2C), RoundedCornerShape(8.dp)).border(1.dp,if(p!=null) Crimson else Color(0xFF47745B),RoundedCornerShape(8.dp)).clickable {
                                if(p!=null) manager.lineup.remove(index) else if(chosen.isNotBlank() && manager.squad.any { it.name==chosen }) {
                                    val old=manager.lineup.filterValues { it==chosen }.keys.firstOrNull()
                                    if(old!=null) manager.lineup.remove(old)
                                    if(manager.lineup.size<11) manager.lineup[index]=chosen
                                }
                                refresh++
                            }, contentAlignment=Alignment.Center) {
                                Column(horizontalAlignment=Alignment.CenterHorizontally) {
                                    Text(p?.name?.split(" ")?.lastOrNull()?.take(8) ?: listOf("DEF","MID","ATT","MID","DEF")[row], fontSize=9.sp, fontWeight=FontWeight.Bold, color=Color.White, maxLines=1)
                                    Text(p?.pos ?: "ZONE", color=Muted, fontSize=7.sp)
                                }
                            }
                        }
                    }
                }
            }
            Text("${manager.lineup.size}/11 positions filled  •  ${manager.squad.size} players in squad  •  Edit $refresh", color=Muted, fontSize=11.sp)
            Text("TEAM STYLE", color=Crimson, fontWeight=FontWeight.Bold)
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) { listOf("Balanced","Possession","High Press","Counter","Direct").forEach { style -> FilterChip(selected=manager.tactic==style,onClick={manager.tactic=style},label={Text(style,fontSize=10.sp)}) } }
            val shape=manager.lineup.keys.groupingBy { it/5 }.eachCount().toSortedMap().entries.joinToString("-") { it.value.toString() }
            Text("YOUR SHAPE: ${shape.ifBlank { "Not set" }}  •  Formation follows the number of players placed in each pitch band.", color=Muted, fontSize=10.sp)
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick=onBack, modifier=Modifier.weight(1f)) { Text("BACK") }
            Button(onClick=onPlay, modifier=Modifier.weight(1f), colors=ButtonDefaults.buttonColors(containerColor=Crimson)) { Text("SIMULATE MATCH") }
        }
    }
}

@Composable
fun TransferMarketScreen(ms:List<Manager>,ai:List<AIRival>,feed:List<String>,onFeed:(List<String>)->Unit,onAiBuy:(Int,Int,String)->Unit,onBack:()->Unit) {
    var seller by remember { mutableIntStateOf(0) }
    var buyer by remember { mutableIntStateOf(1.coerceAtMost(ms.lastIndex)) }
    var playerName by remember { mutableStateOf("") }
    var playerMenu by remember { mutableStateOf(false) }
    val available=ms.getOrNull(seller)?.squad.orEmpty()
    Column(Modifier.fillMaxSize()) {
        Header("TRANSFER MARKET")
        LazyColumn(Modifier.weight(1f).padding(14.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
            item { Text("CLUB-TO-CLUB TRANSFERS", fontSize=23.sp, fontWeight=FontWeight.Black); Text("Negotiate transfers between manager-owned clubs. The player's club changes immediately after confirmation.", color=Muted, fontSize=11.sp) }
            item { Card {
                Text("SELLING CLUB", color=Crimson, fontWeight=FontWeight.Bold)
                Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) { ms.forEachIndexed { i,m -> FilterChip(selected=seller==i,onClick={seller=i;playerName=""},label={Text(m.name.take(9))}) } }
                Text("BUYING CLUB", color=Crimson, fontWeight=FontWeight.Bold)
                Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) { ms.forEachIndexed { i,m -> FilterChip(selected=buyer==i && i!=seller,onClick={buyer=i},enabled=i!=seller,label={Text(m.name.take(9))}) } }
                Box {
                    OutlinedButton(onClick={playerMenu=true}, modifier=Modifier.fillMaxWidth(), enabled=available.isNotEmpty()) { Text(playerName.ifBlank { "SELECT PLAYER TO TRANSFER" }); Spacer(Modifier.weight(1f)); Text("⌄") }
                    DropdownMenu(expanded=playerMenu,onDismissRequest={playerMenu=false}) { available.forEach { p -> DropdownMenuItem(text={Text("${p.name} · $${p.value}M")},onClick={playerName=p.name;playerMenu=false}) } }
                }
                val p=available.firstOrNull { it.name==playerName }
                Button(onClick={ if(p!=null && buyer!=seller && ms[buyer].budget>=p.value) { ms[seller].squad.remove(p); ms[buyer].squad.add(p); ms[seller].budget+=p.value; ms[buyer].budget-=p.value; onFeed(listOf("${p.name}: ${ms[seller].name} → ${ms[buyer].name} · $${p.value}M")+feed); playerName="" } }, enabled=p!=null && buyer!=seller && ms.getOrNull(buyer)?.budget?.let { it>= (p?.value ?: 0) }==true, modifier=Modifier.fillMaxWidth(), colors=ButtonDefaults.buttonColors(containerColor=Crimson)) { Text("CONFIRM TRANSFER") }
                Text("Transfer fee uses the player's estimated market value. This prototype does not yet negotiate wages, contracts or clauses.", color=Muted, fontSize=10.sp)
            } }
            item { Text("AI RIVAL CLUBS", fontWeight=FontWeight.Black, fontSize=20.sp) }
            items(ai) { rival ->
                val rivalIndex=ai.indexOf(rival)
                Card {
                    Text(rival.name, fontWeight=FontWeight.Bold)
                    Text("${rival.squad.size} players · $${rival.budget}M budget", color=Muted)
                    rival.squad.forEach { Text("${it.name} · ${it.pos} · OVR ${it.rating}", fontSize=11.sp) }
                    ms.forEachIndexed { managerIndex,manager ->
                        manager.squad.filter { it.rating>=80 && it.value<=rival.budget }.forEach { p ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                                Text("${p.name} · $${p.value}M", modifier=Modifier.weight(1f), fontSize=10.sp, color=Muted)
                                TextButton(onClick={onAiBuy(rivalIndex,managerIndex,p.name)}) { Text("AI BUY", color=Crimson, fontSize=10.sp) }
                            }
                        }
                    }
                }
            }
            item { Text("LATEST TRANSFERS", fontWeight=FontWeight.Black, fontSize=20.sp) }
            items(feed) { item -> Text("• $item", color=Muted, fontSize=12.sp) }
        }
        TextButton(onClick=onBack) { Icon(Icons.Default.ArrowBack,null); Text("BACK TO UNIVERSE") }
    }
}

fun runMatch(ms:List<Manager>):String {
    if(ms.size<2) return "Create at least two clubs to simulate a match."
    val a=ms[0]; val b=ms[1]
    fun strength(m:Manager):Double {
        val chosen=m.lineup.values.mapNotNull { n -> m.squad.firstOrNull { it.name==n } }
        val base=(if(chosen.isNotEmpty()) chosen else m.squad).map { it.rating }.average().let { if(it.isNaN()) 65.0 else it }
        val tacticBonus=when(m.tactic) { "Possession"->1.5; "High Press"->1.0; "Counter"->1.2; "Direct"->0.7; else->0.0 }
        return base + tacticBonus + minOf(m.lineup.size,11)*0.35
    }
    val sa=strength(a); val sb=strength(b)
    val ga=(Random.nextInt(0,3)+(sa-sb).coerceAtLeast(0.0).toInt()/18).coerceAtMost(5)
    val gb=(Random.nextInt(0,3)+(sb-sa).coerceAtLeast(0.0).toInt()/18).coerceAtMost(5)
    val winner=when { ga>gb -> a.name; gb>ga -> b.name; else -> "Draw" }
    return "FULL TIME\n${a.name}  $ga – $gb  ${b.name}\n\nResult: $winner\n\nTactical report\n${a.name}: ${a.tactic} · squad strength ${"%.1f".format(sa)}\n${b.name}: ${b.tactic} · squad strength ${"%.1f".format(sb)}\n\nMatch engine uses squad ratings, assigned lineup and tactical style. This is an early statistical simulation, not a full 3D match engine."
}

@Composable
fun MatchScreen(report:String,onTactics:()->Unit,onBack:()->Unit) {
    Column(Modifier.fillMaxSize()) {
        Header("MATCH CENTRE")
        Column(Modifier.weight(1f).padding(18.dp), verticalArrangement=Arrangement.spacedBy(16.dp)) {
            Text("MATCH REPORT", color=Crimson, fontWeight=FontWeight.Black)
            Text(report, fontSize=21.sp, fontWeight=FontWeight.Bold, lineHeight=30.sp)
            Text("Results are calculated from squad ratings, your selected tactical style and the players assigned to the starting lineup.", color=Muted, fontSize=12.sp)
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick=onTactics, modifier=Modifier.weight(1f)) { Text("EDIT TACTICS") }
            Button(onClick=onBack, modifier=Modifier.weight(1f), colors=ButtonDefaults.buttonColors(containerColor=Crimson)) { Text("BACK") }
        }
    }
}
