package com.jenniffermartinsf.bryqo.core.data.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.time.LocalDate

/** Migrações do [BryqoDatabase], uma por versão. Cada uma tem teste em `androidTest`. */
object Migrations {
    /**
     * Versão 2: histórico de dias de estudo. Antes só havia a sequência e o último dia, então o
     * histórico começa com os dias da sequência atual, que são os únicos que dá para afirmar.
     */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `user_state` ADD COLUMN `activityDates` TEXT NOT NULL DEFAULT '[]'")
            val converters = Converters()
            val seeds = mutableListOf<Pair<Int, String>>()
            db.query("SELECT `id`, `lastActivityDate`, `streakDays` FROM `user_state`").use { cursor ->
                while (cursor.moveToNext()) {
                    val last = if (cursor.isNull(1)) null else LocalDate.parse(cursor.getString(1))
                    val dates = seedActivityDates(last, cursor.getInt(2))
                    if (dates.isNotEmpty()) seeds += cursor.getInt(0) to converters.dateSetToJson(dates)
                }
            }
            seeds.forEach { (id, json) ->
                db.execSQL("UPDATE `user_state` SET `activityDates` = ? WHERE `id` = ?", arrayOf<Any>(json, id))
            }
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2)
}

/** Os [streakDays] dias terminando em [lastActivityDate]; vazio sem sequência. */
internal fun seedActivityDates(lastActivityDate: LocalDate?, streakDays: Int): Set<LocalDate> {
    if (lastActivityDate == null || streakDays <= 0) return emptySet()
    return (0 until streakDays).map { lastActivityDate.minusDays(it.toLong()) }.toSet()
}
