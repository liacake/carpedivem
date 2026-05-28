package liacake.carpedivem.data.api

import liacake.carpedivem.data.model.CardApiResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface YgoApiService {

    /**
     * Search or list cards.
     * Leaving [name] null and [num]/[offset] set allows paginated full-db pulls.
     */
    @GET("cardinfo.php")
    suspend fun getCards(
        @Query("name") name: String? = null,
        @Query("fname") fuzzyName: String? = null,
        @Query("type") type: String? = null,
        @Query("race") race: String? = null,
        @Query("attribute") attribute: String? = null,
        @Query("level") level: Int? = null,
        @Query("banlist") banlist: String? = null,
        @Query("archetype") archetype: String? = null,
        @Query("num") num: Int? = null,
        @Query("offset") offset: Int? = null,
    ): CardApiResponse

    /** Fetch every card — used for offline caching. */
    @GET("cardinfo.php")
    suspend fun getAllCards(): CardApiResponse

    /** Fetch a single card by exact ID */
    @GET("cardinfo.php")
    suspend fun getCardById(
        @Query("id") id: Long,
    ): CardApiResponse
}
