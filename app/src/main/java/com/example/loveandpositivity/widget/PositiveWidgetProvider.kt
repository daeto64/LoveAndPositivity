package com.example.loveandpositivity.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.loveandpositivity.R
import com.example.loveandpositivity.data.MessageLibrary

class PositiveWidgetProvider: AppWidgetProvider() {
    override fun onUpdate(context:Context, manager:AppWidgetManager, ids:IntArray) { ids.forEach { update(context,manager,it) } }
    override fun onReceive(context:Context,intent:Intent) {
        super.onReceive(context,intent)
        if(intent.action=="com.example.loveandpositivity.NEXT") {
            val manager=AppWidgetManager.getInstance(context)
            manager.getAppWidgetIds(ComponentName(context,PositiveWidgetProvider::class.java)).forEach { update(context,manager,it) }
        }
    }
    private fun update(context:Context,manager:AppWidgetManager,id:Int) {
        val prefs=context.getSharedPreferences("widget",Context.MODE_PRIVATE)
        val index=(prefs.getInt("index", -1)+1)%MessageLibrary.all.size
        prefs.edit().putInt("index",index).apply()
        val views=RemoteViews(context.packageName,R.layout.widget_positive)
        views.setTextViewText(R.id.widget_message,MessageLibrary.all[index].text)
        val intent=Intent(context,PositiveWidgetProvider::class.java).setAction("com.example.loveandpositivity.NEXT")
        val pi=PendingIntent.getBroadcast(context,0,intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        views.setOnClickPendingIntent(R.id.widget_message,pi)
        views.setOnClickPendingIntent(R.id.widget_next,pi)
        manager.updateAppWidget(id,views)
    }
}
