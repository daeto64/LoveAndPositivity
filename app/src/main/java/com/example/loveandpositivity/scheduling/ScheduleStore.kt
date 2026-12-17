package com.example.loveandpositivity.scheduling

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.loveandpositivity.data.ScheduledMessage
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.store by preferencesDataStore(name="scheduled_messages")
object ScheduleStore {
    private val KEY = stringPreferencesKey("items")
    suspend fun read(context: Context): List<ScheduledMessage> {
        val raw=context.store.data.first()[KEY] ?: "[]"
        return try { val a=JSONArray(raw); (0 until a.length()).map { val o=a.getJSONObject(it); ScheduledMessage(o.getString("id"),o.optString("name"),o.getString("phone"),o.getString("message"),o.getLong("time"),o.optString("status")) } } catch (_:Exception) { emptyList() }
    }
    suspend fun add(context:Context,item:ScheduledMessage) { val all=read(context)+item; write(context,all) }
    suspend fun remove(context:Context,id:String):List<ScheduledMessage> { val all=read(context).filterNot{it.id==id}; write(context,all); return all }
    private suspend fun write(context:Context,items:List<ScheduledMessage>) { val a=JSONArray(); items.forEach { a.put(JSONObject().put("id",it.id).put("name",it.name).put("phone",it.phone).put("message",it.message).put("time",it.time).put("status",it.status)) }; context.store.edit { it[KEY]=a.toString() } }
}
