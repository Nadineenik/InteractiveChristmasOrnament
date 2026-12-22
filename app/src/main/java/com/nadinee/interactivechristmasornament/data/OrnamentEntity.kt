package com.nadinee.interactivechristmasornament.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nadinee.interactivechristmasornament.model.OrnamentColor
import com.nadinee.interactivechristmasornament.model.OrnamentConfig
import com.nadinee.interactivechristmasornament.model.OrnamentDecoration
import com.nadinee.interactivechristmasornament.model.OrnamentFinish
import com.nadinee.interactivechristmasornament.model.OrnamentPattern
import com.nadinee.interactivechristmasornament.model.OrnamentShape
import com.nadinee.interactivechristmasornament.model.SavedOrnament

@Entity(tableName = "saved_ornaments")
data class OrnamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val dateLabel: String,
    val createdAtMillis: Long,
    val shape: String,
    val color: String,
    val finish: String,
    val pattern: String,
    val decoration: String
) {
    fun toDomain(): SavedOrnament = SavedOrnament(
        id = id,
        name = name,
        dateLabel = dateLabel,
        createdAtMillis = createdAtMillis,
        config = OrnamentConfig(
            shape = OrnamentShape.fromStorage(shape),
            color = OrnamentColor.fromStorage(color),
            finish = OrnamentFinish.fromStorage(finish),
            pattern = OrnamentPattern.fromStorage(pattern),
            decoration = OrnamentDecoration.fromStorage(decoration)
        )
    )

    companion object {
        fun fromDomain(item: SavedOrnament): OrnamentEntity = OrnamentEntity(
            id = item.id,
            name = item.name,
            dateLabel = item.dateLabel,
            createdAtMillis = item.createdAtMillis,
            shape = item.config.shape.storageName,
            color = item.config.color.storageName,
            finish = item.config.finish.storageName,
            pattern = item.config.pattern.storageName,
            decoration = item.config.decoration.storageName
        )
    }
}
