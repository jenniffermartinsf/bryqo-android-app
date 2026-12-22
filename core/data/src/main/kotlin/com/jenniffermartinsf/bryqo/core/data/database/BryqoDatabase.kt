package com.jenniffermartinsf.bryqo.core.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.jenniffermartinsf.bryqo.core.data.database.dao.LessonReviewDao
import com.jenniffermartinsf.bryqo.core.data.database.dao.PracticeDao
import com.jenniffermartinsf.bryqo.core.data.database.dao.UserStateDao
import com.jenniffermartinsf.bryqo.core.data.database.model.ChallengeProgressEntity
import com.jenniffermartinsf.bryqo.core.data.database.model.LessonMasteryEntity
import com.jenniffermartinsf.bryqo.core.data.database.model.LessonReviewEntity
import com.jenniffermartinsf.bryqo.core.data.database.model.PracticeAnswerEntity
import com.jenniffermartinsf.bryqo.core.data.database.model.TrainingDayEntity
import com.jenniffermartinsf.bryqo.core.data.database.model.UserStateEntity

/**
 * Banco local, fonte da verdade do progresso. O schema de cada versão fica em `core/data/schemas`:
 * toda mudança sobe a versão e ganha uma migração testada.
 */
@Database(
    entities = [
        UserStateEntity::class,
        LessonReviewEntity::class,
        PracticeAnswerEntity::class,
        LessonMasteryEntity::class,
        TrainingDayEntity::class,
        ChallengeProgressEntity::class,
    ],
    version = 5,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class BryqoDatabase : RoomDatabase() {
    abstract fun userStateDao(): UserStateDao

    abstract fun lessonReviewDao(): LessonReviewDao

    abstract fun practiceDao(): PracticeDao

    companion object {
        const val NAME = "bryqo.db"
    }
}
