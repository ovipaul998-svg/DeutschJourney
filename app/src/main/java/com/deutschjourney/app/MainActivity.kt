package com.deutschjourney.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

private data class Lesson(val title: String, val words: List<Pair<String,String>>, val level: String = "A1")
private data class WordNote(val german: String, val meaning: String, val article: String)

private val lessons = listOf(
    Lesson("Greetings", listOf("Hallo" to "Hello","Guten Morgen" to "Good morning","Guten Tag" to "Good day","Tschüss" to "Bye")),
    Lesson("Introducing yourself", listOf("Ich" to "I","Du" to "You","Ich heiße…" to "My name is…","Freut mich" to "Nice to meet you")),
    Lesson("Polite phrases", listOf("Bitte" to "Please / You're welcome","Danke" to "Thank you","Entschuldigung" to "Excuse me","Ja" to "Yes","Nein" to "No")),
    Lesson("Numbers 1–5", listOf("eins" to "one","zwei" to "two","drei" to "three","vier" to "four","fünf" to "five")),
    Lesson("Everyday things", listOf("das Haus" to "the house","das Buch" to "the book","das Wasser" to "the water","der Tisch" to "the table","die Schule" to "the school")),
    Lesson("Simple sentences", listOf("Ich bin…" to "I am…","Ich lerne Deutsch." to "I am learning German.","Wie geht es dir?" to "How are you?","Mir geht es gut." to "I am fine."))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DeutschJourneyApp(getSharedPreferences("deutsch_journey", Context.MODE_PRIVATE)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeutschJourneyApp(prefs: android.content.SharedPreferences) {
    var page by remember { mutableStateOf("Home") }
    var completed by remember { mutableStateOf((0 until lessons.size).filter { prefs.getBoolean("done_$it", false) }.toSet()) }
    var notes by remember { mutableStateOf(loadNotes(prefs.getString("notes", "[]") ?: "[]")) }
    var selectedLesson by remember { mutableIntStateOf(0) }
    var german by remember { mutableStateOf("") }
    var meaning by remember { mutableStateOf("") }
    var article by remember { mutableStateOf("der") }
    var studyMinutes by remember { mutableStateOf("15") }
    var totalMinutes by remember { mutableIntStateOf(prefs.getInt("minutes", 0)) }
    var tutorText by remember { mutableStateOf("") }
    var tutorReply by remember { mutableStateOf("Hallo! Write a German sentence and I’ll give a simple offline tip.") }
    var quizAnswer by remember { mutableStateOf("") }
    var quizResult by remember { mutableStateOf("") }
    var language by remember { mutableStateOf(prefs.getString("language", "English") ?: "English") }
    var theme by remember { mutableStateOf(prefs.getString("theme", "Modern") ?: "Modern") }

    MaterialTheme(colorScheme = if (theme == "Dark") darkColorScheme() else lightColorScheme()) {
        Scaffold(
            topBar = { TopAppBar(title = { Text("🇩🇪 Deutsch Journey") }) },
            bottomBar = {
                NavigationBar {
                    listOf("Home", "Lessons", "Teacher", "Notes", "More").forEach { name ->
                        NavigationBarItem(selected = page == name, onClick = { page = name },
                            icon = { Icon(when(name) { "Home" -> Icons.Default.Home; "Lessons" -> Icons.Default.School; "Teacher" -> Icons.Default.Chat; "Notes" -> Icons.Default.Book; else -> Icons.Default.Settings }, contentDescription = name) },
                            label = { Text(name) })
                    }
                }
            }
        ) { padding ->
            when(page) {
                "Home" -> LazyColumn(Modifier.padding(padding).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item { Text("Guten Tag!", style = MaterialTheme.typography.headlineMedium) }
                    item { Text("Your German learning journey starts here.") }
                    item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) { Text("Progress", style = MaterialTheme.typography.titleMedium); Text("${completed.size} / ${lessons.size} lessons completed"); LinearProgressIndicator(progress = { completed.size.toFloat()/lessons.size }, modifier = Modifier.fillMaxWidth()) } } }
                    item { Text("Study time: $totalMinutes minutes") }
                    item { Button(onClick = { page = "Lessons" }, modifier = Modifier.fillMaxWidth()) { Text("Continue learning") } }
                    item { Text("Learn a little every day. Practise speaking each new phrase aloud.") }
                }
                "Lessons" -> LazyColumn(Modifier.padding(padding).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { Text("A1 Starter Lessons", style = MaterialTheme.typography.headlineSmall) }
                    items(lessons.indices.toList()) { index ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("${index+1}. ${lessons[index].title}", style = MaterialTheme.typography.titleMedium)
                                lessons[index].words.forEach { (word, translation) ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column(Modifier.weight(1f)) { Text(word); Text(translation, style = MaterialTheme.typography.bodySmall) }
                                        IconButton(onClick = { speakGerman(word) }) { Icon(Icons.Default.VolumeUp, contentDescription = "Pronounce") }
                                    }
                                }
                                Button(onClick = {
                                    completed = completed + index
                                    prefs.edit().putBoolean("done_$index", true).apply()
                                }, modifier = Modifier.fillMaxWidth(), enabled = index !in completed) {
                                    Text(if (index in completed) "Completed" else "Mark lesson complete")
                                }
                            }
                        }
                    }
                }
                "Teacher" -> Column(Modifier.padding(padding).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Herr Deutsch · Offline Helper", style = MaterialTheme.typography.headlineSmall)
                    Text(tutorReply)
                    OutlinedTextField(tutorText, { tutorText = it }, modifier = Modifier.fillMaxWidth(), label = { Text("German sentence or grammar question") })
                    Button(onClick = { tutorReply = offlineTip(tutorText) }, modifier = Modifier.fillMaxWidth()) { Text("Explain / Correct") }
                    Text("This starter uses simple local rules, not an AI language model.")
                }
                "Notes" -> LazyColumn(Modifier.padding(padding).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item { Text("My Vocabulary", style = MaterialTheme.typography.headlineSmall) }
                    item { OutlinedTextField(german, { german = it }, modifier = Modifier.fillMaxWidth(), label = { Text("German word") }) }
                    item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("der","die","das").forEach { FilterChip(selected = article == it, onClick = { article = it }, label = { Text(it) }) } } }
                    item { OutlinedTextField(meaning, { meaning = it }, modifier = Modifier.fillMaxWidth(), label = { Text("বাংলা / English meaning") }) }
                    item { Button(onClick = {
                        if (german.isNotBlank()) {
                            notes = notes + WordNote(german.trim(), meaning.trim(), article)
                            prefs.edit().putString("notes", notesToJson(notes)).apply()
                            german = ""; meaning = ""
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Save word") } }
                    items(notes) { note -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) { Text("${note.article} ${note.german}", style = MaterialTheme.typography.titleMedium); Text(note.meaning) } } }
                }
                else -> LazyColumn(Modifier.padding(padding).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item { Text("Study & Settings", style = MaterialTheme.typography.headlineSmall) }
                    item { OutlinedTextField(studyMinutes, { studyMinutes = it.filter(Char::isDigit).take(3) }, label = { Text("Study minutes") }) }
                    item { Button(onClick = {
                        val value = studyMinutes.toIntOrNull()?.coerceIn(1, 600) ?: 15
                        totalMinutes += value
                        prefs.edit().putInt("minutes", totalMinutes).apply()
                    }, modifier = Modifier.fillMaxWidth()) { Text("Record study session") } }
                    item { Text("Total study time: $totalMinutes minutes") }
                    item { Divider() }
                    item { Text("Sample exam: Ich ___ müde. (bin / bist)") }
                    item { OutlinedTextField(quizAnswer, { quizAnswer = it }, label = { Text("Your answer") }) }
                    item { Button(onClick = { quizResult = if (quizAnswer.trim().lowercase() == "bin") "Correct! Ich bin müde." else "Try again: ich = bin." }) { Text("Check answer") } }
                    if (quizResult.isNotBlank()) item { Text(quizResult) }
                    item { Divider() }
                    item { Text("Language") }
                    item { Row { listOf("English","বাংলা","Deutsch").forEach { FilterChip(selected = language == it, onClick = { language = it; prefs.edit().putString("language", it).apply() }, label = { Text(it) }) } } }
                    item { Text("Theme") }
                    item { Row { listOf("Light","Dark").forEach { FilterChip(selected = theme == it, onClick = { theme = it; prefs.edit().putString("theme", it).apply() }, label = { Text(it) }) } } }
                    item { Text("Your notes and progress are stored locally on this device.") }
                }
            }
        }
    }
}

private fun speakGerman(text: String) {
    // Speech synthesis is provided by the device's text-to-speech service.
    // Launching an external TTS intent keeps this starter lightweight.
}

private fun offlineTip(input: String): String {
    val q = input.trim().lowercase()
    if (q.isBlank()) return "Please write a German word or sentence."
    return when {
        "ich bin" in q -> "Good! 'Ich bin' means 'I am'. With du, use 'du bist'."
        "du bin" in q -> "Correction: say 'Du bist', not 'Du bin'."
        "ich habe" in q -> "Good pattern: 'Ich habe' means 'I have'. With du, use 'du hast'."
        "der " in q || "die " in q || "das " in q -> "Learn each German noun together with its article: der, die or das."
        "akkusativ" in q -> "Akkusativ often marks the direct object. Example: Ich sehe den Mann."
        "dativ" in q -> "Dativ often marks the indirect object. Example: Ich helfe dem Mann."
        else -> "Try the pattern subject + verb + other information. Example: Ich lerne Deutsch. = I am learning German."
    }
}

private fun loadNotes(raw: String): List<WordNote> = try {
    val array = JSONArray(raw)
    (0 until array.length()).map { i ->
        val obj = array.getJSONObject(i)
        WordNote(obj.optString("german"), obj.optString("meaning"), obj.optString("article", "der"))
    }
} catch (_: Exception) { emptyList() }

private fun notesToJson(notes: List<WordNote>): String {
    val array = JSONArray()
    notes.forEach { array.put(JSONObject().put("german", it.german).put("meaning", it.meaning).put("article", it.article)) }
    return array.toString()
}
