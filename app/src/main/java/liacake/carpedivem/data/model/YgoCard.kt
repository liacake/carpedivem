package liacake.carpedivem.data.model

import com.google.gson.annotations.SerializedName

data class CardApiResponse(
    val data: List<YgoCard>
)

data class YgoCard(
    val id: Long,
    val name: String,
    val type: String,
    @SerializedName("frameType") val frameType: String,
    val desc: String,
    val atk: Int? = null,
    val def: Int? = null,
    val level: Int? = null,
    val race: String,
    val attribute: String? = null,
    val archetype: String? = null,
    @SerializedName("card_sets") val cardSets: List<CardSet>? = null,
    @SerializedName("card_images") val cardImages: List<CardImage>,
    @SerializedName("card_prices") val cardPrices: List<CardPrice>? = null,
    @SerializedName("banlist_info") val banlistInfo: BanlistInfo? = null,
    @SerializedName("linkval") val linkVal: Int? = null,
    @SerializedName("linkmarkers") val linkMarkers: List<String>? = null,
    val scale: Int? = null,
    val pend_desc: String? = null,
    val monster_desc: String? = null,
)

data class CardSet(
    @SerializedName("set_name") val setName: String,
    @SerializedName("set_code") val setCode: String,
    @SerializedName("set_rarity") val setRarity: String,
    @SerializedName("set_price") val setPrice: String,
)

data class CardImage(
    val id: Long,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("image_url_small") val imageUrlSmall: String,
    @SerializedName("image_url_cropped") val imageUrlCropped: String,
)

data class CardPrice(
    @SerializedName("cardmarket_price") val cardmarketPrice: String,
    @SerializedName("tcgplayer_price") val tcgplayerPrice: String,
    @SerializedName("ebay_price") val ebayPrice: String,
    @SerializedName("amazon_price") val amazonPrice: String,
    @SerializedName("coolstuffinc_price") val coolstuffincPrice: String,
)

data class BanlistInfo(
    @SerializedName("ban_tcg") val banTcg: String? = null,
    @SerializedName("ban_ocg") val banOcg: String? = null,
    @SerializedName("ban_goat") val banGoat: String? = null,
)
