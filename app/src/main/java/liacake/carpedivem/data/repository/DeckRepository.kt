package liacake.carpedivem.data.repository

import liacake.carpedivem.data.db.DeckCardEntity
import liacake.carpedivem.data.db.DeckDao
import liacake.carpedivem.data.db.DeckEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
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

    //  Add card respecting the yugioh max 3 copies
    suspend fun addCard(deckId: Long, cardId: Long, zone: String, quantity: Int = 1): Boolean {
        val existingInZone = dao.getDeckCard(deckId, cardId, zone)
        
        // Count total copies across all zones in this deck
        val totalCopies = dao.getDeckCards(deckId).first().filter { it.cardId == cardId }.sumOf { it.quantity }
        
        return if (totalCopies + quantity <= 3) {
            if (existingInZone == null) {
                dao.insertDeckCard(DeckCardEntity(deckId = deckId, cardId = cardId, zone = zone, quantity = quantity))
            } else {
                dao.updateDeckCard(existingInZone.copy(quantity = existingInZone.quantity + quantity))
            }
            true
        } else false
    }

    suspend fun updateQuantity(deckCard: DeckCardEntity, delta: Int) {
        val newQuantity = deckCard.quantity + delta
        if (newQuantity <= 0) {
            dao.deleteDeckCard(deckCard)
        } else if (newQuantity <= 3) {
            // Check total copies across other zones if we are adding more copies
            val otherZonesCopies = dao.getDeckCards(deckCard.deckId).first()
                .filter { it.cardId == deckCard.cardId && it.zone != deckCard.zone }
                .sumOf { it.quantity }
            
            if (otherZonesCopies + newQuantity <= 3) {
                dao.updateDeckCard(deckCard.copy(quantity = newQuantity))
            }
        }
    }

    suspend fun clearDeck(deckId: Long) {
        dao.clearDeckCards(deckId)
    }

    suspend fun importYdk(name: String, ydk: String): Long {
        val deckId = createDeck(name)
        replaceDeckWithYdk(deckId, ydk)
        return deckId
    }

    suspend fun replaceDeckWithYdk(deckId: Long, ydk: String) {
        clearDeck(deckId)
        val (main, extra, side) = parseYdk(ydk)
        
        val entities = mutableListOf<DeckCardEntity>()
        
        fun addToList(ids: List<Long>, zone: String) {
            ids.groupBy { it }.forEach { (id, copies) ->
                entities.add(DeckCardEntity(deckId = deckId, cardId = id, zone = zone, quantity = copies.size))
            }
        }
        
        addToList(main, "main")
        addToList(extra, "extra")
        addToList(side, "side")
        
        entities.forEach { dao.insertDeckCard(it) }
    }

    /*
    YDK export/parse

    YDK is a format used by many unofficial yugioh simulators and tools,
    it's a text file with every line being a card ID.
    lines starting with # are comments, but they usually also help differentiate
    between a card being in main vs extra deck. Line `!side` divides the "main" deck
    and the side deck (which is used to swap out cards from main/extra and side before games
    2 and 3 in best of 3 tournaments).
    */


    /**
     * This produces a YDK-format string:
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
     *
     * Btw we rely on the correctness of the YDK file when it comes to
     * destinnguishing cards between main/extra deck.
     * This will mostly always be correct but I should:
     * TODO: Make it verify if cards are in the main or extra deck manually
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
