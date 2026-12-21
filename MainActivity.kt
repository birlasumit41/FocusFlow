package com.focusflow.studentplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val ComponentActivity.dataStore by preferencesDataStore(name = "focusflow")
private val TASKS_KEY = stringPreferencesKey("tasks_json")

data class StudyTask(val id: String, val title: String, val done: Boolean = false)

private val Indigo = Color(0xFF5B5FEF)
private val Mint = Color(0xFF21A67A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val scope = rememberCoroutineScope()
            val savedTasks by dataStore.data.map { prefs ->
                decodeTasks(prefs[TASKS_KEY] ?: "[]")
            }.collectAsState(initial = emptyList())
            var tasks by remember { mutableStateOf<List<StudyTask>>(emptyList()) }
            var dark by remember { mutableStateOf(false) }
            var tab by remember { mutableStateOf(0) }
            var input by remember { mutableStateOf("") }
            var focus by remember { mutableStateOf("Computer Science") }

            LaunchedEffect(savedTasks) { tasks = savedTasks }
            fun persist(updated: List<StudyTask>) {
                tasks = updated
                scope.launch { dataStore.edit { it[TASKS_KEY] = encodeTasks(updated) } }
            }

            MaterialTheme(
                colorScheme = if (dark) darkColorScheme(primary = Color(0xFF9B9DFF), secondary = Color(0xFF70DDB8))
                              else lightColorScheme(primary = Indigo, secondary = Mint)
            ) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("FocusFlow", fontSize = 27.sp, fontWeight = FontWeight.Bold)
                                Text("YOUR PERSONAL STUDY PLANNER", fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.2.sp)
                            }
                            IconButton(onClick = { dark = !dark }) {
                                Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, "Toggle theme")
                            }
                        }
                    },
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(selected = tab == 0, onClick = { tab = 0 },
                                icon = { Icon(Icons.Default.TaskAlt, null) }, label = { Text("Today") })
                            NavigationBarItem(selected = tab == 1, onClick = { tab = 1 },
                                icon = { Icon(Icons.Default.CheckCircle, null) }, label = { Text("Goals") })
                        }
                    }
                ) { padding ->
                    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                        if (tab == 0) {
                            val completed = tasks.count { it.done }
                            val progress = if (tasks.isEmpty()) 0f else completed.toFloat() / tasks.size
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 20.dp)
                            ) {
                                Column(Modifier.padding(18.dp)) {
                                    Text("TODAY'S PROGRESS", fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text("${(progress * 100).toInt()}%", fontSize = 34.sp,
                                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(8.dp))
                                        Text("$completed of ${tasks.size} tasks", modifier = Modifier.padding(bottom = 6.dp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp),
                                        color = Mint, trackColor = MaterialTheme.colorScheme.surface, strokeCap = androidx.compose.ui.graphics.StrokeCap.Round)
                                    Spacer(Modifier.height(8.dp))
                                    Text(if (progress == 1f && tasks.isNotEmpty()) "Fantastic! You completed every task."
                                         else "Small steps. Strong progress.", fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text("Today's tasks", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = input, onValueChange = { input = it },
                                    modifier = Modifier.weight(1f),
                                    placeholder = { Text("Add a task...") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = {
                                        if (input.isNotBlank()) { persist(tasks + StudyTask(UUID.randomUUID().toString(), input.trim())); input = "" }
                                    })
                                )
                                Spacer(Modifier.width(8.dp))
                                FilledIconButton(onClick = {
                                    if (input.isNotBlank()) { persist(tasks + StudyTask(UUID.randomUUID().toString(), input.trim())); input = "" }
                                }, modifier = Modifier.size(52.dp)) { Icon(Icons.Default.Add, "Add task") }
                            }
                            Spacer(Modifier.height(10.dp))
                            if (tasks.isEmpty()) {
                                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("✨", fontSize = 36.sp)
                                        Text("Your day, your plan", fontWeight = FontWeight.SemiBold)
                                        Text("Add your first task above.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                                    }
                                }
                            } else {
                                LazyColumn(contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(tasks, key = { it.id }) { task ->
                                        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                            Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically) {
                                                Checkbox(checked = task.done, onCheckedChange = { checked ->
                                                    persist(tasks.map { if (it.id == task.id) it.copy(done = checked) else it })
                                                })
                                                Text(task.title, modifier = Modifier.weight(1f),
                                                    color = if (task.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                                    fontWeight = FontWeight.Medium)
                                                IconButton(onClick = { persist(tasks.filterNot { it.id == task.id }) }) {
                                                    Icon(Icons.Default.Delete, "Delete task", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Text("Your learning focus", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 14.dp, bottom = 6.dp))
                            Text("Choose a subject to focus on today.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(18.dp))
                            listOf("Computer Science", "Mathematics", "Biology", "English", "General Knowledge").forEach { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp).clickable { focus = item },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (focus == item) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(item, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                        RadioButton(selected = focus == item, onClick = { focus = item })
                                    }
                                }
                            }
                            Card(Modifier.fillMaxWidth().padding(top = 12.dp), shape = RoundedCornerShape(18.dp)) {
                                Column(Modifier.padding(18.dp)) {
                                    Text("CURRENT FOCUS", fontSize = 10.sp, letterSpacing = 1.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(focus, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = 5.dp))
                                    Text("Keep showing up. Your progress adds up.", fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun encodeTasks(tasks: List<StudyTask>): String {
    val array = JSONArray()
    tasks.forEach { task ->
        array.put(JSONObject().put("id", task.id).put("title", task.title).put("done", task.done))
    }
    return array.toString()
}

private fun decodeTasks(raw: String): List<StudyTask> = try {
    val array = JSONArray(raw)
    (0 until array.length()).map { i ->
        val item = array.getJSONObject(i)
        StudyTask(item.getString("id"), item.getString("title"), item.optBoolean("done"))
    }
} catch (_: Exception) { emptyList() }
