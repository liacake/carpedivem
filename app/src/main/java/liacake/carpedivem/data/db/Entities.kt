package liacake.carpedivem.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import liacake.carpedivem.data.model.BanlistInfo
import liacake.carpedivem.data.model.CardImage
import liacake.carpedivem.data.model.CardPrice
import liacake.carpedivem.data.model.CardSet

// ── Converters ────────────────────────────────────────────────────────────────

class Converters {
    private val gson = Gson()

    @TypeConverter fun fromStringList(value: String): List<String> =
        gson.fromJson(value, object : TypeToken<List<String>>() {}.type) ?: emptyList()

    @TypeConverter fun toStringList(list: List<String>): String = gson.toJson(list)

    @TypeConverter fun fromCardImages(value: String): List<CardImage> =
        gson.fromJson(value, object : TypeToken<List<CardImage>>() {}.type) ?: emptyList()

    @TypeConverter fun toCardImages(list: List<CardImage>): String = gson.toJson(list)

    @TypeConverter fun fromCardSets(value: String?): List<CardSet>? =
        value?.let { gson.fromJson(it, object : TypeToken<List<CardSet>>() {}.type) }

    @TypeConverter fun toCardSets(list: List<CardSet>?): String? = list?.let { gson.toJson(it) }

    @TypeConverter fun fromCardPrices(value: String?): List<CardPrice>? =
        value?.let { gson.fromJson(it, object : TypeToken<List<CardPrice>>() {}.type) }

    @TypeConverter fun toCardPrices(list: List<CardPrice>?): String? = list?.let { gson.toJson(it) }

    @TypeConverter fun fromBanlistInfo(value: String?): BanlistInfo? =
        value?.let { gson.fromJson(it, BanlistInfo::class.java) }

    @TypeConverter fun toBanlistInfo(info: BanlistInfo?): String? = info?.let { gson.toJson(it) }
}

// ── Entities ──────────────────────────────────────────────────────────────────

@Entity(tableName = "cached_cards")
@TypeConverters(Converters::class)
data class CachedCardEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val type: String,
    val frameType: String,
    val desc: String,
    val atk: Int?,
    val def: Int?,
    val level: Int?,
    val race: String,
    val attribute: String?,
    val archetype: String?,
    val cardSets: List<CardSet>?,
    val cardImages: List<CardImage>,
    val cardPrices: List<CardPrice>?,
    val banlistInfo: BanlistInfo?,
    val linkVal: Int?,
    val linkMarkers: List<String>?,
    val scale: Int?,
)

@Entity(tableName = "decks")
data class DeckEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "deck_cards",
    foreignKeys = [
        ForeignKey(
            entity = DeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("deckId")],
)
data class DeckCardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deckId: Long,
    val cardId: Long,
    val quantity: Int = 1,
    /** "main", "extra", or "side" */
    val zone: String = "main",
)
