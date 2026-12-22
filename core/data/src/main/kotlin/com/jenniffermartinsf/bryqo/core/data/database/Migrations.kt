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

    /**
     * Versão 3: XP de cada dia. Antes só havia o XP do último dia de estudo
     * (`dailyXpEarned`), então é só ele que entra no histórico.
     */
    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `user_state` ADD COLUMN `xpByDate` TEXT NOT NULL DEFAULT '{}'")
            val converters = Converters()
            val seeds = mutableListOf<Pair<Int, String>>()
            db.query("SELECT `id`, `lastActivityDate`, `dailyXpEarned` FROM `user_state`").use { cursor ->
                while (cursor.moveToNext()) {
                    if (cursor.isNull(1) || cursor.getInt(2) <= 0) continue
                    val day = LocalDate.parse(cursor.getString(1))
                    seeds += cursor.getInt(0) to converters.dateMapToJson(mapOf(day to cursor.getInt(2)))
                }
            }
            seeds.forEach { (id, json) ->
                db.execSQL("UPDATE `user_state` SET `xpByDate` = ? WHERE `id` = ?", arrayOf<Any>(json, id))
            }
        }
    }

    /** Versão 4: treino do dia. Tabelas novas, e nada do que já existia muda. */
    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `practice_answer` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`questionId` TEXT NOT NULL, `lessonId` TEXT NOT NULL, `level` INTEGER NOT NULL, " +
                    "`correct` INTEGER NOT NULL, `answeredAt` INTEGER NOT NULL)",
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_practice_answer_lessonId` ON `practice_answer` (`lessonId`)")
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `lesson_mastery` " +
                    "(`lessonId` TEXT NOT NULL, `level` INTEGER NOT NULL, PRIMARY KEY(`lessonId`))",
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `training_day` " +
                    "(`day` TEXT NOT NULL, `completed` INTEGER NOT NULL, PRIMARY KEY(`day`))",
            )
        }
    }

    /** Versão 5: desafios da Oficina, numa tabela nova. */
    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `challenge_progress` (`challengeId` TEXT NOT NULL, " +
                    "`failures` INTEGER NOT NULL, `solvedAt` INTEGER, `revealedAt` INTEGER, PRIMARY KEY(`challengeId`))",
            )
        }
    }

    val ALL: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
}

/** Os [streakDays] dias terminando em [lastActivityDate]; vazio sem sequência. */
internal fun seedActivityDates(lastActivityDate: LocalDate?, streakDays: Int): Set<LocalDate> {
    if (lastActivityDate == null || streakDays <= 0) return emptySet()
    return (0 until streakDays).map { lastActivityDate.minusDays(it.toLong()) }.toSet()
}
