package me.jdevlin.gift_list

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.jdevlin.gift_list.data.Person
import me.jdevlin.gift_list.data.PersonStore
import me.jdevlin.gift_list.data.sortPersonsByDate
import me.jdevlin.gift_list.notifications.ReminderScheduler
import me.jdevlin.gift_list.ui.EditPersonDialog
import me.jdevlin.gift_list.ui.PersonListScreen
import me.jdevlin.gift_list.ui.theme.GiftlistTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        ReminderScheduler.createNotificationChannel(this)
        ReminderScheduler.scheduleNextCheck(this)

        val store = PersonStore(applicationContext)
        setContent {
            GiftlistTheme {
                GiftListApp(store)
            }
        }
    }
}

@Composable
private fun GiftListApp(store: PersonStore) {
    var persons by remember { mutableStateOf<List<Person>>(emptyList()) }
    var editingPerson by remember { mutableStateOf<Person?>(null) }
    val scope = rememberCoroutineScope()
    // Single-threaded so saves are written in order
    val saveDispatcher = remember { Dispatchers.IO.limitedParallelism(1) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        // Load saved data on launch
        persons = sortPersonsByDate(withContext(Dispatchers.IO) { store.load() })
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun update(newPersons: List<Person>) {
        persons = sortPersonsByDate(newPersons)
        scope.launch(saveDispatcher) { store.save(newPersons) }
    }

    PersonListScreen(
        persons = persons,
        onAdd = { editingPerson = Person() },
        onEdit = { editingPerson = it },
        onDelete = { person -> update(persons.filter { it.uuid != person.uuid }) },
    )

    editingPerson?.let { person ->
        EditPersonDialog(
            person = person,
            isNew = persons.none { it.uuid == person.uuid },
            onDismiss = { editingPerson = null },
            onSubmit = { edited ->
                val index = persons.indexOfFirst { it.uuid == edited.uuid }
                update(if (index >= 0) persons.toMutableList().also { it[index] = edited } else persons + edited)
                editingPerson = null
            },
        )
    }
}
