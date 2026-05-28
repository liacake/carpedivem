package liacake.carpedivem.data.repository

import liacake.carpedivem.data.db.DeckCardEntity
import liacake.carpedivem.data.db.DeckDao
import liacake.carpedivem.data.db.DeckEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

data class DeckWithCards(
    val deck: DeckEntity,
    val mainDeck: List<Pair<DeckCardEntity, Int>>,   // entity + cardId
    val extraDeck: List<Pair<DeckCardEntity, Int>>,
    val sideDeck: List<Pair<DeckCardEntity, Int>>,
)

@Singleton
class DeckRepository @Inject constructor(
    private val dao: DeckDao,
) {

    fun getAllDecks(): Flow<List<DeckEntity>> = dao.getAllDecks()

    fun getDeckCards(deckId: Long): Flow<List<DeckCardEntity>> = dao.getDeckCards(deckId)

    suspend fun createDeck(name: String): Long =
        dao.insertDeck(DeckEntity(name = name))

    suspend fun renameDeck(deck: DeckEntity, newName: String) =
        dao.updateDeck(deck.copy(name = newName, updatedAt = System.currentTimeMillis()))

    suspend fun deleteDeck(deck: DeckEntity) = dao.deleteDeck(deck)

    /** Add a card to a zone, respecting copy limits (3 main, 1 extra). */
    suspend fun addCard(deckId: Long, cardId: Long, zone: String): Boolean {
        val existing = dao.getDeckCard(deckId, cardId, zone)
        val maxCopies = if (zone == "extra") 1 else 3
        return if (existing == null) {
            dao.insertDeckCard(DeckCardEntity(deckId = deckId, cardId = cardId, zone = zone, quantity = 1))
            true
        } else if (existing.quantity < maxCopies) {
            dao.updateDeckCard(existing.copy(quantity = existing.quantity + 1))
            true
        } else false
    }

    suspend fun removeCard(deckCard: DeckCardEntity) {
        if (deckCard.quantity > 1) {
            dao.updateDeckCard(deckCard.copy(quantity = deckCard.quantity - 1))
        } else {
            dao.deleteDeckCard(deckCard)
        }
    }

    // ── YDK Export ─────────────────────────────────────────────────────────────

    /**
     * Produces a YDK-format string:
     * #main\n<card ids>\n#extra\n<card ids>\n!side\n<card ids>
     */
    fun exportToYdk(main: List<DeckCardEntity>, extra: List<DeckCardEntity>, side: List<DeckCardEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("#main")
        main.forEach { entry -> repeat(entry.quantity) { sb.appendLine(entry.cardId) } }
        sb.appendLine("#extra")
        extra.forEach { entry -> repeat(entry.quantity) { sb.appendLine(entry.cardId) } }
        sb.appendLine("!side")
        side.forEach { entry -> repeat(entry.quantity) { sb.appendLine(entry.cardId) } }
        return sb.toString()
    }

    /**
     * Parses a YDK string and returns (mainIds, extraIds, sideIds).
     * Each id appears once per copy.
     */
    fun parseYdk(ydk: String): Triple<List<Long>, List<Long>, List<Long>> {
        val main = mutableListOf<Long>()
        val extra = mutableListOf<Long>()
        val side = mutableListOf<Long>()
        var current = main
        ydk.lines().forEach { raw ->
            val line = raw.trim()
            when {
                line == "#main" -> current = main
                line == "#extra" -> current = extra
                line == "!side" -> current = side
                line.startsWith("#") || line.isBlank() -> Unit
                else -> line.toLongOrNull()?.let { current.add(it) }
            }
        }
        return Triple(main, extra, side)
    }
}
