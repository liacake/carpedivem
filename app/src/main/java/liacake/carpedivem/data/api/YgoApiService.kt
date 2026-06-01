package liacake.carpedivem.data.api

import liacake.carpedivem.data.model.CardApiResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface YgoApiService {

    // lists cards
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

    /* later on I changed the approach to pull all cards from the database,
    the YGOPRODeck API strongly encourages that as well (to limit the amount of API calls)
     */

    @GET("cardinfo.php")
    suspend fun getAllCards(): CardApiResponse

    // get details of a specific card
    @GET("cardinfo.php")
    suspend fun getCardById(
        @Query("id") id: Long,
    ): CardApiResponse
}
