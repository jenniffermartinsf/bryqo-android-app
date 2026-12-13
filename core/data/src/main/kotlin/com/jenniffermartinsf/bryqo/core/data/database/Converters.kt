package com.jenniffermartinsf.bryqo.core.data.database

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDate
import kotlinx.serialization.json.Json

/** Datas viram números/texto ISO e listas viram JSON, para caber numa coluna. */
class Converters {
    @TypeConverter
    fun instantToMillis(value: Instant?): Long? = value?.toEpochMilli()

    @TypeConverter
    fun millisToInstant(value: Long?): Instant? = value?.let(Instant::ofEpochMilli)

    @TypeConverter
    fun localDateToString(value: LocalDate?): String? = value?.toString()

    @TypeConverter
    fun stringToLocalDate(value: String?): LocalDate? = value?.let(LocalDate::parse)

    @TypeConverter
    fun listToJson(value: List<String>): String = Json.encodeToString(value)

    @TypeConverter
    fun jsonToList(value: String): List<String> = Json.decodeFromString(value)

    @TypeConverter
    fun setToJson(value: Set<String>): String = Json.encodeToString(value.sorted())

    @TypeConverter
    fun jsonToSet(value: String): Set<String> = Json.decodeFromString<List<String>>(value).toSet()

    @TypeConverter
    fun dateSetToJson(value: Set<LocalDate>): String = Json.encodeToString(value.sorted().map(LocalDate::toString))

    @TypeConverter
    fun jsonToDateSet(value: String): Set<LocalDate> =
        Json.decodeFromString<List<String>>(value).map(LocalDate::parse).toSet()

    @TypeConverter
    fun dateMapToJson(value: Map<LocalDate, Int>): String =
        Json.encodeToString(value.toSortedMap().mapKeys { (date, _) -> date.toString() })

    @TypeConverter
    fun jsonToDateMap(value: String): Map<LocalDate, Int> =
        Json.decodeFromString<Map<String, Int>>(value).mapKeys { (date, _) -> LocalDate.parse(date) }
}
