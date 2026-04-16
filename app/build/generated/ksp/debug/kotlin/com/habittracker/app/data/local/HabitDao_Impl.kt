package com.habittracker.app.`data`.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class HabitDao_Impl(
  __db: RoomDatabase,
) : HabitDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfHabitEntity: EntityInsertAdapter<HabitEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfHabitEntity = object : EntityInsertAdapter<HabitEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `habits` (`id`,`name`,`icon`,`color`,`streak`,`lastCompletedDate`,`createdAt`) VALUES (?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: HabitEntity) {
        statement.bindText(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.icon)
        statement.bindText(4, entity.color)
        statement.bindLong(5, entity.streak.toLong())
        val _tmpLastCompletedDate: String? = entity.lastCompletedDate
        if (_tmpLastCompletedDate == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpLastCompletedDate)
        }
        statement.bindLong(7, entity.createdAt)
      }
    }
  }

  public override suspend fun insertHabit(habit: HabitEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __insertAdapterOfHabitEntity.insert(_connection, habit)
  }

  public override fun getAllHabits(): Flow<List<HabitEntity>> {
    val _sql: String = "SELECT * FROM habits ORDER BY createdAt ASC"
    return createFlow(__db, false, arrayOf("habits")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIcon: Int = getColumnIndexOrThrow(_stmt, "icon")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _columnIndexOfStreak: Int = getColumnIndexOrThrow(_stmt, "streak")
        val _columnIndexOfLastCompletedDate: Int = getColumnIndexOrThrow(_stmt, "lastCompletedDate")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<HabitEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: HabitEntity
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIcon: String
          _tmpIcon = _stmt.getText(_columnIndexOfIcon)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpStreak: Int
          _tmpStreak = _stmt.getLong(_columnIndexOfStreak).toInt()
          val _tmpLastCompletedDate: String?
          if (_stmt.isNull(_columnIndexOfLastCompletedDate)) {
            _tmpLastCompletedDate = null
          } else {
            _tmpLastCompletedDate = _stmt.getText(_columnIndexOfLastCompletedDate)
          }
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item =
              HabitEntity(_tmpId,_tmpName,_tmpIcon,_tmpColor,_tmpStreak,_tmpLastCompletedDate,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getHabitById(id: String): HabitEntity? {
    val _sql: String = "SELECT * FROM habits WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIcon: Int = getColumnIndexOrThrow(_stmt, "icon")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _columnIndexOfStreak: Int = getColumnIndexOrThrow(_stmt, "streak")
        val _columnIndexOfLastCompletedDate: Int = getColumnIndexOrThrow(_stmt, "lastCompletedDate")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: HabitEntity?
        if (_stmt.step()) {
          val _tmpId: String
          _tmpId = _stmt.getText(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIcon: String
          _tmpIcon = _stmt.getText(_columnIndexOfIcon)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpStreak: Int
          _tmpStreak = _stmt.getLong(_columnIndexOfStreak).toInt()
          val _tmpLastCompletedDate: String?
          if (_stmt.isNull(_columnIndexOfLastCompletedDate)) {
            _tmpLastCompletedDate = null
          } else {
            _tmpLastCompletedDate = _stmt.getText(_columnIndexOfLastCompletedDate)
          }
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _result =
              HabitEntity(_tmpId,_tmpName,_tmpIcon,_tmpColor,_tmpStreak,_tmpLastCompletedDate,_tmpCreatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateHabit(
    id: String,
    name: String,
    icon: String,
    color: String,
    streak: Int,
    lastCompletedDate: String?,
  ) {
    val _sql: String = """
        |
        |        UPDATE habits
        |        SET name              = ?,
        |            icon              = ?,
        |            color             = ?,
        |            streak            = ?,
        |            lastCompletedDate = ?
        |        WHERE id = ?
        |    
        """.trimMargin()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, name)
        _argIndex = 2
        _stmt.bindText(_argIndex, icon)
        _argIndex = 3
        _stmt.bindText(_argIndex, color)
        _argIndex = 4
        _stmt.bindLong(_argIndex, streak.toLong())
        _argIndex = 5
        if (lastCompletedDate == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, lastCompletedDate)
        }
        _argIndex = 6
        _stmt.bindText(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteHabitById(id: String) {
    val _sql: String = "DELETE FROM habits WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
