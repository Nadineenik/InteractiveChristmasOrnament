package com.nadinee.interactivechristmasornament.model

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.nadinee.interactivechristmasornament.R
import kotlin.random.Random

enum class OrnamentShape(@StringRes val labelRes: Int, val storageName: String) {
    SPHERE(R.string.shape_sphere, "Sphere"),
    TEARDROP(R.string.shape_teardrop, "Teardrop"),
    BELL(R.string.shape_bell, "Bell");

    companion object {
        fun fromStorage(value: String): OrnamentShape =
            entries.firstOrNull { it.storageName.equals(value, ignoreCase = true) } ?: SPHERE
    }
}

enum class OrnamentColor(
    @StringRes val labelRes: Int,
    val storageName: String,
    val baseColor: Color,
    val lightColor: Color,
    val darkColor: Color,
    val accentColor: Color
) {
    RED(
        R.string.color_red, "Red",
        baseColor = Color(0xFFB22234),
        lightColor = Color(0xFFEF5364),
        darkColor = Color(0xFF590B16),
        accentColor = Color(0xFFF3D27A)
    ),
    GREEN(
        R.string.color_green, "Green",
        baseColor = Color(0xFF146B49),
        lightColor = Color(0xFF34A879),
        darkColor = Color(0xFF062E1F),
        accentColor = Color(0xFFF3D27A)
    ),
    GOLD(
        R.string.color_gold, "Gold",
        baseColor = Color(0xFFD4AF37),
        lightColor = Color(0xFFFBE38E),
        darkColor = Color(0xFF6E5508),
        accentColor = Color(0xFFFFF8E1)
    ),
    SILVER(
        R.string.color_silver, "Silver",
        baseColor = Color(0xFFAEB8C2),
        lightColor = Color(0xFFF0F5FA),
        darkColor = Color(0xFF4B5560),
        accentColor = Color(0xFFFFFFFF)
    ),
    BLUE(
        R.string.color_blue, "Blue",
        baseColor = Color(0xFF1E4B8A),
        lightColor = Color(0xFF4E86D1),
        darkColor = Color(0xFF0B1E3D),
        accentColor = Color(0xFFDCE8F7)
    ),
    WHITE(
        R.string.color_white, "White",
        baseColor = Color(0xFFEAE4D7),
        lightColor = Color(0xFFFFFFFF),
        darkColor = Color(0xFF9C9484),
        accentColor = Color(0xFFD4AF37)
    );

    companion object {
        fun fromStorage(value: String): OrnamentColor =
            entries.firstOrNull { it.storageName.equals(value, ignoreCase = true) } ?: GREEN
    }
}

enum class OrnamentFinish(@StringRes val labelRes: Int, val storageName: String) {
    GLOSSY(R.string.finish_glossy, "Glossy"),
    MATTE(R.string.finish_matte, "Matte"),
    FROSTED(R.string.finish_frosted, "Frosted"),
    GLITTER(R.string.finish_glitter, "Glitter");

    companion object {
        fun fromStorage(value: String): OrnamentFinish =
            entries.firstOrNull { it.storageName.equals(value, ignoreCase = true) } ?: GLOSSY
    }
}

enum class OrnamentPattern(@StringRes val labelRes: Int, val storageName: String) {
    SNOWFLAKE(R.string.pattern_snowflake, "Snowflake"),
    STARS(R.string.pattern_stars, "Stars"),
    SWIRLS(R.string.pattern_swirls, "Swirls"),
    STRIPES(R.string.pattern_stripes, "Stripes"),
    NONE(R.string.pattern_none, "None");

    companion object {
        fun fromStorage(value: String): OrnamentPattern =
            entries.firstOrNull { it.storageName.equals(value, ignoreCase = true) } ?: SNOWFLAKE
    }
}

enum class OrnamentDecoration(@StringRes val labelRes: Int, val storageName: String) {
    MINIMAL(R.string.decor_minimal, "Minimal"),
    CLASSIC(R.string.decor_classic, "Classic"),
    LUXURY(R.string.decor_luxury, "Luxury");

    companion object {
        fun fromStorage(value: String): OrnamentDecoration =
            entries.firstOrNull { it.storageName.equals(value, ignoreCase = true) } ?: CLASSIC
    }
}

enum class StudioTab(@StringRes val labelRes: Int) {
    SHAPE(R.string.tab_shape),
    COLOR(R.string.tab_color),
    FINISH(R.string.tab_finish),
    PATTERN(R.string.tab_pattern),
    DECOR(R.string.tab_decor)
}

enum class AppScreen {
    STUDIO,
    MY_ORNAMENTS
}

data class OrnamentConfig(
    val shape: OrnamentShape = OrnamentShape.SPHERE,
    val color: OrnamentColor = OrnamentColor.GREEN,
    val finish: OrnamentFinish = OrnamentFinish.GLOSSY,
    val pattern: OrnamentPattern = OrnamentPattern.SNOWFLAKE,
    val decoration: OrnamentDecoration = OrnamentDecoration.CLASSIC
) {
    fun suggestedName(): String {
        val colorWord = when (color) {
            OrnamentColor.RED -> "Ruby"
            OrnamentColor.GREEN -> "Emerald"
            OrnamentColor.GOLD -> "Champagne"
            OrnamentColor.SILVER -> "Silver"
            OrnamentColor.BLUE -> "Midnight"
            OrnamentColor.WHITE -> "Ivory"
        }
        val detailWord = if (pattern == OrnamentPattern.NONE) {
            finish.storageName
        } else {
            pattern.storageName
        }
        return "$colorWord $detailWord"
    }

    companion object {
        val DEFAULT = OrnamentConfig()

        fun random(rng: Random = Random.Default): OrnamentConfig = OrnamentConfig(
            shape = OrnamentShape.entries[rng.nextInt(OrnamentShape.entries.size)],
            color = OrnamentColor.entries[rng.nextInt(OrnamentColor.entries.size)],
            finish = OrnamentFinish.entries[rng.nextInt(OrnamentFinish.entries.size)],
            pattern = OrnamentPattern.entries[rng.nextInt(OrnamentPattern.entries.size)],
            decoration = OrnamentDecoration.entries[rng.nextInt(OrnamentDecoration.entries.size)]
        )
    }
}

data class OrnamentPreset(
    val title: String,
    val config: OrnamentConfig
)

val SIGNATURE_PRESETS = listOf(
    OrnamentPreset(
        title = "Emerald Heritage",
        config = OrnamentConfig(
            shape = OrnamentShape.SPHERE,
            color = OrnamentColor.GREEN,
            finish = OrnamentFinish.GLOSSY,
            pattern = OrnamentPattern.SNOWFLAKE,
            decoration = OrnamentDecoration.CLASSIC
        )
    ),
    OrnamentPreset(
        title = "Royal Burgundy",
        config = OrnamentConfig(
            shape = OrnamentShape.BELL,
            color = OrnamentColor.RED,
            finish = OrnamentFinish.FROSTED,
            pattern = OrnamentPattern.STARS,
            decoration = OrnamentDecoration.LUXURY
        )
    ),
    OrnamentPreset(
        title = "Midnight Star",
        config = OrnamentConfig(
            shape = OrnamentShape.TEARDROP,
            color = OrnamentColor.BLUE,
            finish = OrnamentFinish.GLITTER,
            pattern = OrnamentPattern.SWIRLS,
            decoration = OrnamentDecoration.CLASSIC
        )
    ),
    OrnamentPreset(
        title = "Champagne Frost",
        config = OrnamentConfig(
            shape = OrnamentShape.SPHERE,
            color = OrnamentColor.GOLD,
            finish = OrnamentFinish.MATTE,
            pattern = OrnamentPattern.STRIPES,
            decoration = OrnamentDecoration.LUXURY
        )
    )
)

data class SavedOrnament(
    val id: Long = 0L,
    val name: String,
    val dateLabel: String,
    val createdAtMillis: Long,
    val config: OrnamentConfig
)
