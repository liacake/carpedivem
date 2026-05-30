package liacake.carpedivem.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ── Card Cache DAO ─────────────────────────────────────────────────────────────

@Dao
interface CardDao {

    @Query("""
        SELECT * FROM cached_cards 
        WHERE (name LIKE '%' || :query || '%' OR :query = '')
        AND (
            :category IS NULL OR
            (:category = 'Monster' AND type NOT LIKE '%Spell%' AND type NOT LIKE '%Trap%' AND type NOT LIKE '%Skill%' AND type NOT LIKE '%Token%') OR
            (:category = 'Spell' AND type = 'Spell Card') OR
            (:category = 'Trap' AND type = 'Trap Card')
        )
        AND (:types IS NULL OR type IN (:types))
        AND (:races IS NULL OR race IN (:races))
        AND (:attributes IS NULL OR attribute IN (:attributes))
        AND (:archetype IS NULL OR archetype = :archetype)
        AND (:level IS NULL OR level = :level OR linkVal = :level)
        ORDER BY name ASC
    """)
    fun searchCards(
        query: String,
        category: String? = null,
        types: List<String>? = null,
        races: List<String>? = null,
        attributes: List<String>? = null,
        archetype: String? = null,
        level: Int? = null
    ): Flow<List<CachedCardEntity>>

    @Query("SELECT DISTINCT archetype FROM cached_cards WHERE archetype IS NOT NULL ORDER BY archetype ASC")
    suspend fun getUniqueArchetypes(): List<String>

    @Query("SELECT * FROM cached_cards WHERE id = :id LIMIT 1")
    suspend fun getCardById(id: Long): CachedCardEntity?

    @Query("SELECT COUNT(*) FROM cached_cards")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<CachedCardEntity>)

    @Query("DELETE FROM cached_cards")
    suspend fun clear()
}

// ── Deck DAO ───────────────────────────────────────────────────────────────────

@Dao
interface DeckDao {

    @Query("SELECT * FROM decks ORDER BY updatedAt DESC")
    fun getAllDecks(): Flow<List<DeckEntity>>

    @Query("SELECT * FROM decks WHERE id = :id")
    suspend fun getDeckById(id: Long): DeckEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeck(deck: DeckEntity): Long

    @Update
    suspend fun updateDeck(deck: DeckEntity)

    @Delete
    suspend fun deleteDeck(deck: DeckEntity)

    // ── Deck Cards ──────────────────────────────────────────────────────────────

    @Query("SELECT * FROM deck_cards WHERE deckId = :deckId")
    fun getDeckCards(deckId: Long): Flow<List<DeckCardEntity>>

    @Query("SELECT * FROM deck_cards WHERE deckId = :deckId AND cardId = :cardId AND zone = :zone LIMIT 1")
    suspend fun getDeckCard(deckId: Long, cardId: Long, zone: String): DeckCardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeckCard(card: DeckCardEntity): Long

    @Update
    suspend fun updateDeckCard(card: DeckCardEntity)

    @Delete
    suspend fun deleteDeckCard(card: DeckCardEntity)

    @Query("DELETE FROM deck_cards WHERE deckId = :deckId")
    suspend fun clearDeckCards(deckId: Long)
}
