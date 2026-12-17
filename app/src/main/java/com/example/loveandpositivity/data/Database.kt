package com.example.loveandpositivity.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages ORDER BY id") fun observeAll(): Flow<List<MessageEntity>>
    @Query("SELECT * FROM messages ORDER BY id") suspend fun all(): List<MessageEntity>
    @Query("SELECT COUNT(*) FROM messages") suspend fun count(): Int
    @Insert suspend fun insert(m: MessageEntity): Long
    @Insert suspend fun insertAll(list: List<MessageEntity>)
    @Update suspend fun update(m: MessageEntity)
    @Delete suspend fun delete(m: MessageEntity)
}

@Dao
interface ScheduledDao {
    @Query("SELECT * FROM scheduled ORDER BY triggerAt DESC") fun observeAll(): Flow<List<ScheduledEntity>>
    @Query("SELECT * FROM scheduled WHERE id = :id") suspend fun get(id: Long): ScheduledEntity?
    @Query("SELECT * FROM scheduled WHERE status = 'SCHEDULED' OR status = 'WAITING_PERMISSION'")
    suspend fun active(): List<ScheduledEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(s: ScheduledEntity): Long
    @Delete suspend fun delete(s: ScheduledEntity)
}

@Database(entities = [MessageEntity::class, ScheduledEntity::class], version = 1, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun messages(): MessageDao
    abstract fun scheduled(): ScheduledDao
}
