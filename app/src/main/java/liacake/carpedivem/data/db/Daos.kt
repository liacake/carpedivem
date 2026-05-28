package liacake.carpedivem.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ── Card Cache DAO ─────────────────────────────────────────────────────────────

@Dao
interface CardDao {

    @Query("""
        SELECT * FROM cached_cards 
        WHERE name LIKE '%' || :query || '%'
        AND (:type IS NULL OR type = :type)
        AND (:race IS NULL OR race = :race)
        AND (:attribute IS NULL OR attribute = :attribute)
        AND (:level IS NULL OR level = :level)
        ORDER BY name ASC LIMIT :limit OFFSET :offset
    """)
    fun searchCards(
        query: String,
        type: String? = null,
        race: String? = null,
        attribute: String? = null,
        level: Int? = null,
        limit: Int = 40,
        offset: Int = 0
    ): Flow<List<CachedCardEntity>>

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
