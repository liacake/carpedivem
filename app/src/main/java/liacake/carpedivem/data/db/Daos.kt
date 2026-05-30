package liacake.carpedivem.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ── Card Cache DAO ─────────────────────────────────────────────────────────────

@Dao
interface CardDao {

    // ── Base queries (no IN-list filters) ────────────────────────────────────

    @Query("""
        SELECT * FROM cached_cards
        WHERE (name LIKE '%' || :query || '%' OR :query = '')
        AND (:category IS NULL
            OR (:category = 'Monster' AND frameType NOT IN ('spell','trap','skill','token'))
            OR (:category = 'Spell'   AND frameType = 'spell')
            OR (:category = 'Trap'    AND frameType = 'trap'))
        AND (:archetype IS NULL OR archetype = :archetype)
        AND (:level IS NULL OR level = :level OR linkVal = :level)
        ORDER BY name ASC
    """)
    fun _searchBase(
        query: String, category: String?, archetype: String?, level: Int?
    ): Flow<List<CachedCardEntity>>

    @Query("""
        SELECT * FROM cached_cards
        WHERE (name LIKE '%' || :query || '%' OR :query = '')
        AND (:category IS NULL
            OR (:category = 'Monster' AND frameType NOT IN ('spell','trap','skill','token'))
            OR (:category = 'Spell'   AND frameType = 'spell')
            OR (:category = 'Trap'    AND frameType = 'trap'))
        AND frameType IN (:frameTypes)
        AND (:archetype IS NULL OR archetype = :archetype)
        AND (:level IS NULL OR level = :level OR linkVal = :level)
        ORDER BY name ASC
    """)
    fun _searchWithFrameTypes(
        query: String, category: String?, frameTypes: List<String>,
        archetype: String?, level: Int?
    ): Flow<List<CachedCardEntity>>

    @Query("""
        SELECT * FROM cached_cards
        WHERE (name LIKE '%' || :query || '%' OR :query = '')
        AND (:category IS NULL
            OR (:category = 'Monster' AND frameType NOT IN ('spell','trap','skill','token'))
            OR (:category = 'Spell'   AND frameType = 'spell')
            OR (:category = 'Trap'    AND frameType = 'trap'))
        AND race IN (:races)
        AND (:archetype IS NULL OR archetype = :archetype)
        AND (:level IS NULL OR level = :level OR linkVal = :level)
        ORDER BY name ASC
    """)
    fun _searchWithRaces(
        query: String, category: String?, races: List<String>,
        archetype: String?, level: Int?
    ): Flow<List<CachedCardEntity>>

    @Query("""
        SELECT * FROM cached_cards
        WHERE (name LIKE '%' || :query || '%' OR :query = '')
        AND (:category IS NULL
            OR (:category = 'Monster' AND frameType NOT IN ('spell','trap','skill','token'))
            OR (:category = 'Spell'   AND frameType = 'spell')
            OR (:category = 'Trap'    AND frameType = 'trap'))
        AND attribute IN (:attributes)
        AND (:archetype IS NULL OR archetype = :archetype)
        AND (:level IS NULL OR level = :level OR linkVal = :level)
        ORDER BY name ASC
    """)
    fun _searchWithAttributes(
        query: String, category: String?, attributes: List<String>,
        archetype: String?, level: Int?
    ): Flow<List<CachedCardEntity>>

    @Query("""
        SELECT * FROM cached_cards
        WHERE (name LIKE '%' || :query || '%' OR :query = '')
        AND (:category IS NULL
            OR (:category = 'Monster' AND frameType NOT IN ('spell','trap','skill','token'))
            OR (:category = 'Spell'   AND frameType = 'spell')
            OR (:category = 'Trap'    AND frameType = 'trap'))
        AND frameType IN (:frameTypes)
        AND race IN (:races)
        AND (:archetype IS NULL OR archetype = :archetype)
        AND (:level IS NULL OR level = :level OR linkVal = :level)
        ORDER BY name ASC
    """)
    fun _searchWithFrameTypesAndRaces(
        query: String, category: String?, frameTypes: List<String>, races: List<String>,
        archetype: String?, level: Int?
    ): Flow<List<CachedCardEntity>>

    @Query("""
        SELECT * FROM cached_cards
        WHERE (name LIKE '%' || :query || '%' OR :query = '')
        AND (:category IS NULL
            OR (:category = 'Monster' AND frameType NOT IN ('spell','trap','skill','token'))
            OR (:category = 'Spell'   AND frameType = 'spell')
            OR (:category = 'Trap'    AND frameType = 'trap'))
        AND frameType IN (:frameTypes)
        AND attribute IN (:attributes)
        AND (:archetype IS NULL OR archetype = :archetype)
        AND (:level IS NULL OR level = :level OR linkVal = :level)
        ORDER BY name ASC
    """)
    fun _searchWithFrameTypesAndAttributes(
        query: String, category: String?, frameTypes: List<String>, attributes: List<String>,
        archetype: String?, level: Int?
    ): Flow<List<CachedCardEntity>>

    @Query("""
        SELECT * FROM cached_cards
        WHERE (name LIKE '%' || :query || '%' OR :query = '')
        AND (:category IS NULL
            OR (:category = 'Monster' AND frameType NOT IN ('spell','trap','skill','token'))
            OR (:category = 'Spell'   AND frameType = 'spell')
            OR (:category = 'Trap'    AND frameType = 'trap'))
        AND race IN (:races)
        AND attribute IN (:attributes)
        AND (:archetype IS NULL OR archetype = :archetype)
        AND (:level IS NULL OR level = :level OR linkVal = :level)
        ORDER BY name ASC
    """)
    fun _searchWithRacesAndAttributes(
        query: String, category: String?, races: List<String>, attributes: List<String>,
        archetype: String?, level: Int?
    ): Flow<List<CachedCardEntity>>

    @Query("""
        SELECT * FROM cached_cards
        WHERE (name LIKE '%' || :query || '%' OR :query = '')
        AND (:category IS NULL
            OR (:category = 'Monster' AND frameType NOT IN ('spell','trap','skill','token'))
            OR (:category = 'Spell'   AND frameType = 'spell')
            OR (:category = 'Trap'    AND frameType = 'trap'))
        AND frameType IN (:frameTypes)
        AND race IN (:races)
        AND attribute IN (:attributes)
        AND (:archetype IS NULL OR archetype = :archetype)
        AND (:level IS NULL OR level = :level OR linkVal = :level)
        ORDER BY name ASC
    """)
    fun _searchWithAll(
        query: String, category: String?, frameTypes: List<String>,
        races: List<String>, attributes: List<String>,
        archetype: String?, level: Int?
    ): Flow<List<CachedCardEntity>>

    // ── Public dispatcher ────────────────────────────────────────────────────

    fun searchCards(
        query: String,
        category: String? = null,
        frameTypes: List<String>? = null,
        races: List<String>? = null,
        attributes: List<String>? = null,
        archetype: String? = null,
        level: Int? = null
    ): Flow<List<CachedCardEntity>> {
        val ft = if (frameTypes.isNullOrEmpty()) null else frameTypes
        val rc = if (races.isNullOrEmpty()) null else races
        val at = if (attributes.isNullOrEmpty()) null else attributes
        return when {
            ft != null && rc != null && at != null ->
                _searchWithAll(query, category, ft, rc, at, archetype, level)
            ft != null && rc != null ->
                _searchWithFrameTypesAndRaces(query, category, ft, rc, archetype, level)
            ft != null && at != null ->
                _searchWithFrameTypesAndAttributes(query, category, ft, at, archetype, level)
            rc != null && at != null ->
                _searchWithRacesAndAttributes(query, category, rc, at, archetype, level)
            ft != null ->
                _searchWithFrameTypes(query, category, ft, archetype, level)
            rc != null ->
                _searchWithRaces(query, category, rc, archetype, level)
            at != null ->
                _searchWithAttributes(query, category, at, archetype, level)
            else ->
                _searchBase(query, category, archetype, level)
        }
    }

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
