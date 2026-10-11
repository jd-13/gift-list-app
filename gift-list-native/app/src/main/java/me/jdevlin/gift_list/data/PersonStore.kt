package me.jdevlin.gift_list.data

import android.content.Context
import android.util.AtomicFile
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate

/**
 * Persists the list of persons as a JSON file in the app's private storage.
 */
class PersonStore(context: Context) {
    private val file = AtomicFile(File(context.filesDir, FILE_NAME))

    fun load(): List<Person> = synchronized(lock) {
        try {
            if (!file.baseFile.exists()) return emptyList()
            val array = JSONArray(String(file.readFully(), Charsets.UTF_8))
            (0 until array.length()).map { personFromJson(array.getJSONObject(it)) }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load persons", e)
            emptyList()
        }
    }

    fun save(persons: List<Person>) = synchronized(lock) {
        val array = JSONArray()
        persons.forEach { array.put(personToJson(it)) }

        val stream = file.startWrite()
        try {
            stream.write(array.toString().toByteArray(Charsets.UTF_8))
            file.finishWrite(stream)
        } catch (e: Exception) {
            file.failWrite(stream)
            Log.e(TAG, "Failed to save persons", e)
        }
    }

    private fun personToJson(person: Person) = JSONObject().apply {
        put("uuid", person.uuid)
        put("name", person.name)
        put("date", person.date?.toString() ?: JSONObject.NULL)
        put("useYear", person.useYear)
        put("giftIdeas", person.giftIdeas)
    }

    private fun personFromJson(json: JSONObject) = Person(
        uuid = json.getString("uuid"),
        name = json.optString("name"),
        date = if (json.isNull("date")) null else LocalDate.parse(json.getString("date")),
        useYear = json.optBoolean("useYear"),
        giftIdeas = json.optString("giftIdeas"),
    )

    companion object {
        private const val TAG = "PersonStore"
        private const val FILE_NAME = "persons.json"
        private val lock = Any()
    }
}
