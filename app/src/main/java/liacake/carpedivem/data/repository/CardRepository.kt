package liacake.carpedivem.data.repository

import liacake.carpedivem.data.api.YgoApiService
import liacake.carpedivem.data.db.CardDao
import liacake.carpedivem.data.db.CachedCardEntity
import liacake.carpedivem.data.model.YgoCard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val cause: Throwable? = null) : Result<Nothing>()
    data object Loading : Result<Nothing>()
}

@Singleton
class CardRepository @Inject constructor(
    private val api: YgoApiService,
    private val dao: CardDao,
) {

    /** Search cached cards. Always returns from DB; call [syncAllCards] to warm cache. */
    fun searchCards(
        query: String,
        category: String? = null,
        frameTypes: List<String>? = null,
        races: List<String>? = null,
        attributes: List<String>? = null,
        archetype: String? = null,
        level: Int? = null
    ): Flow<List<YgoCard>> =
        dao.searchCards(query, category, frameTypes, races, attributes, archetype, level)
            .map { entities -> entities.map { it.toModel() } }

    suspend fun getUniqueArchetypes(): List<String> = dao.getUniqueArchetypes()

    /** Get a single card – DB first, then network fallback. */
    suspend fun getCardById(id: Long): Result<YgoCard> {
        val cached = dao.getCardById(id)
        if (cached != null) return Result.Success(cached.toModel())
        return try {
            val response = api.getCardById(id)
            val card = response.data.firstOrNull()
                ?: return Result.Error("Card not found")
            dao.insertAll(listOf(card.toEntity()))
            Result.Success(card)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Network error", e)
        }
    }

    /** Pull all cards from the API and store them in the cache. */
    suspend fun syncAllCards(onProgress: (Int, Int) -> Unit = { _, _ -> }): Result<Int> {
        return try {
            val response = api.getAllCards()
            val total = response.data.size
            val entities = response.data.map { it.toEntity() }
            
            // Insert in batches of 500 to report progress
            entities.chunked(500).forEachIndexed { index, batch ->
                dao.insertAll(batch)
                onProgress((index + 1) * 500, total)
            }
            
            Result.Success(total)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Sync failed", e)
        }
    }

    suspend fun cachedCardCount(): Int = dao.count()
}

// ── Mappers ───────────────────────────────────────────────────────────────────

fun YgoCard.toEntity() = CachedCardEntity(
    id = id,
    name = name,
    type = type,
    frameType = frameType,
    desc = desc,
    atk = atk,
    def = def,
    level = level,
    race = race,
    attribute = attribute,
    archetype = archetype,
    cardSets = cardSets,
    cardImages = cardImages,
    cardPrices = cardPrices,
    banlistInfo = banlistInfo,
    linkVal = linkVal,
    linkMarkers = linkMarkers,
    scale = scale,
)

fun CachedCardEntity.toModel() = YgoCard(
    id = id,
    name = name,
    type = type,
    frameType = frameType,
    desc = desc,
    atk = atk,
    def = def,
    level = level,
    race = race,
    attribute = attribute,
    archetype = archetype,
    cardSets = cardSets,
    cardImages = cardImages,
    cardPrices = cardPrices,
    banlistInfo = banlistInfo,
    linkVal = linkVal,
    linkMarkers = linkMarkers,
    scale = scale,
)
