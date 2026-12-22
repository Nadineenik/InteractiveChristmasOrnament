package com.nadinee.interactivechristmasornament.data

import android.content.Context
import android.content.SharedPreferences
import com.nadinee.interactivechristmasornament.model.OrnamentColor
import com.nadinee.interactivechristmasornament.model.OrnamentConfig
import com.nadinee.interactivechristmasornament.model.OrnamentDecoration
import com.nadinee.interactivechristmasornament.model.OrnamentFinish
import com.nadinee.interactivechristmasornament.model.OrnamentPattern
import com.nadinee.interactivechristmasornament.model.OrnamentShape
import com.nadinee.interactivechristmasornament.model.SavedOrnament
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrnamentRepository(
    private val dao: OrnamentDao,
    private val prefs: SharedPreferences
) {
    val savedOrnaments: Flow<List<SavedOrnament>> =
        dao.getAllOrnaments().map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeeded() {
        if (!prefs.getBoolean(KEY_SEEDED_V1, false)) {
            if (dao.count() == 0) {
                val now = System.currentTimeMillis()
                val seeds = listOf(
                    OrnamentEntity(
                        name = "Emerald Snowflake",
                        dateLabel = "Dec 22, 2026",
                        createdAtMillis = now - 1_000L,
                        shape = OrnamentShape.SPHERE.storageName,
                        color = OrnamentColor.GREEN.storageName,
                        finish = OrnamentFinish.GLOSSY.storageName,
                        pattern = OrnamentPattern.SNOWFLAKE.storageName,
                        decoration = OrnamentDecoration.CLASSIC.storageName
                    ),
                    OrnamentEntity(
                        name = "Royal Burgundy Bell",
                        dateLabel = "Dec 22, 2026",
                        createdAtMillis = now - 2_000L,
                        shape = OrnamentShape.BELL.storageName,
                        color = OrnamentColor.RED.storageName,
                        finish = OrnamentFinish.FROSTED.storageName,
                        pattern = OrnamentPattern.STARS.storageName,
                        decoration = OrnamentDecoration.LUXURY.storageName
                    ),
                    OrnamentEntity(
                        name = "Midnight Starlight",
                        dateLabel = "Dec 21, 2026",
                        createdAtMillis = now - 86_400_000L,
                        shape = OrnamentShape.TEARDROP.storageName,
                        color = OrnamentColor.BLUE.storageName,
                        finish = OrnamentFinish.GLITTER.storageName,
                        pattern = OrnamentPattern.SWIRLS.storageName,
                        decoration = OrnamentDecoration.CLASSIC.storageName
                    ),
                    OrnamentEntity(
                        name = "Champagne Heritage",
                        dateLabel = "Dec 20, 2026",
                        createdAtMillis = now - 172_800_000L,
                        shape = OrnamentShape.SPHERE.storageName,
                        color = OrnamentColor.GOLD.storageName,
                        finish = OrnamentFinish.MATTE.storageName,
                        pattern = OrnamentPattern.STRIPES.storageName,
                        decoration = OrnamentDecoration.LUXURY.storageName
                    )
                )
                dao.insertAll(seeds)
            }
            prefs.edit().putBoolean(KEY_SEEDED_V1, true).apply()
        }
    }

    suspend fun saveOrnament(name: String, config: OrnamentConfig): SavedOrnament {
        val now = System.currentTimeMillis()
        val label = formatDate(now)
        val cleanName = name.trim().ifEmpty { config.suggestedName() }
        val entity = OrnamentEntity(
            name = cleanName,
            dateLabel = label,
            createdAtMillis = now,
            shape = config.shape.storageName,
            color = config.color.storageName,
            finish = config.finish.storageName,
            pattern = config.pattern.storageName,
            decoration = config.decoration.storageName
        )
        val insertedId = dao.insertOrnament(entity)
        return entity.copy(id = insertedId).toDomain()
    }

    suspend fun restoreOrnament(item: SavedOrnament) {
        dao.insertOrnament(OrnamentEntity.fromDomain(item.copy(id = 0L)))
    }

    suspend fun deleteOrnament(id: Long) {
        dao.deleteById(id)
    }

    fun loadActiveConfig(): OrnamentConfig {
        val shape = prefs.getString(KEY_ACTIVE_SHAPE, null)
        val color = prefs.getString(KEY_ACTIVE_COLOR, null)
        val finish = prefs.getString(KEY_ACTIVE_FINISH, null)
        val pattern = prefs.getString(KEY_ACTIVE_PATTERN, null)
        val decoration = prefs.getString(KEY_ACTIVE_DECOR, null)
        if (shape == null || color == null || finish == null || pattern == null || decoration == null) {
            return OrnamentConfig.DEFAULT
        }
        return OrnamentConfig(
            shape = OrnamentShape.fromStorage(shape),
            color = OrnamentColor.fromStorage(color),
            finish = OrnamentFinish.fromStorage(finish),
            pattern = OrnamentPattern.fromStorage(pattern),
            decoration = OrnamentDecoration.fromStorage(decoration)
        )
    }

    fun saveActiveConfig(config: OrnamentConfig) {
        prefs.edit()
            .putString(KEY_ACTIVE_SHAPE, config.shape.storageName)
            .putString(KEY_ACTIVE_COLOR, config.color.storageName)
            .putString(KEY_ACTIVE_FINISH, config.finish.storageName)
            .putString(KEY_ACTIVE_PATTERN, config.pattern.storageName)
            .putString(KEY_ACTIVE_DECOR, config.decoration.storageName)
            .apply()
    }

    fun loadSnowEnabled(): Boolean = prefs.getBoolean(KEY_SNOW_ENABLED, true)

    fun saveSnowEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SNOW_ENABLED, enabled).apply()
    }

    private fun formatDate(millis: Long): String {
        val fmt = SimpleDateFormat("MMM d, yyyy", Locale.US)
        return fmt.format(Date(millis))
    }

    companion object {
        private const val PREFS_NAME = "ornament_studio_prefs"
        private const val KEY_SEEDED_V1 = "has_seeded_v1"
        private const val KEY_ACTIVE_SHAPE = "active_shape"
        private const val KEY_ACTIVE_COLOR = "active_color"
        private const val KEY_ACTIVE_FINISH = "active_finish"
        private const val KEY_ACTIVE_PATTERN = "active_pattern"
        private const val KEY_ACTIVE_DECOR = "active_decor"
        private const val KEY_SNOW_ENABLED = "snow_enabled"

        fun create(context: Context): OrnamentRepository {
            val db = OrnamentDatabase.getInstance(context)
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return OrnamentRepository(db.ornamentDao(), prefs)
        }
    }
}
