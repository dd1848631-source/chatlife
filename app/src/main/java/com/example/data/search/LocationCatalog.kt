package com.example.data.search

/**
 * Curated Indian cities, landmarks, and vibe spots for Universal Search location discovery.
 */
data class PlaceLocation(
    val id: String,
    val name: String,
    val state: String,
    val emoji: String,
    val vibeTag: String,
    val keywords: List<String> = emptyList()
)

object LocationCatalog {
    val popularPlaces: List<PlaceLocation> = listOf(
        PlaceLocation("mumbai", "Mumbai", "Maharashtra", "🌊", "Marine Drive • Bollywood", listOf("bombay", "juhu", "bandra", "bollywood")),
        PlaceLocation("delhi", "Delhi", "Delhi NCR", "🏛️", "India Gate • Street Food", listOf("new delhi", "cp", "hauz khas", "ncr")),
        PlaceLocation("jaipur", "Jaipur", "Rajasthan", "🏰", "Pink City • Heritage", listOf("hawa mahal", "amer", "rajasthan")),
        PlaceLocation("goa", "Goa", "Goa", "🏖️", "Beaches • Nightlife", listOf("baga", "calangute", "beach", "party")),
        PlaceLocation("varanasi", "Varanasi", "Uttar Pradesh", "🪔", "Ganga Aarti • Bhakti", listOf("banaras", "kashi", "ghat", "bhajan")),
        PlaceLocation("manali", "Manali", "Himachal Pradesh", "🏔️", "Snow • Road Trip", listOf("himachal", "solang", "mountain", "pahadi")),
        PlaceLocation("bengaluru", "Bengaluru", "Karnataka", "🌆", "Tech Hub • Cafes", listOf("bangalore", "koramangala", "indiranagar")),
        PlaceLocation("hyderabad", "Hyderabad", "Telangana", "🍗", "Charminar • Biryani", listOf("tollywood", "telugu", "golconda")),
        PlaceLocation("kolkata", "Kolkata", "West Bengal", "🌉", "Howrah Bridge • Culture", listOf("calcutta", "bengali", "park street")),
        PlaceLocation("patna", "Patna", "Bihar", "🔥", "Bhojpuri • Ganga Ghat", listOf("bihar", "bhojpuri")),
        PlaceLocation("lucknow", "Lucknow", "Uttar Pradesh", "🕌", "Nawabi • Shayari", listOf("up", "awadh", "kebab")),
        PlaceLocation("chandigarh", "Chandigarh", "Punjab / Haryana", "🚗", "Punjabi Vibes • Gedi", listOf("punjabi", "mohali", "punjab")),
        PlaceLocation("amritsar", "Amritsar", "Punjab", "✨", "Golden Temple • Lassi", listOf("punjab", "wagah", "bhakti")),
        PlaceLocation("ayodhya", "Ayodhya", "Uttar Pradesh", "🚩", "Ram Mandir • Devotional", listOf("ram", "bhakti", "temple")),
        PlaceLocation("kashmir", "Kashmir", "Jammu & Kashmir", "❄️", "Dal Lake • Paradise", listOf("srinagar", "gulmarg", "snow")),
        PlaceLocation("udaipur", "Udaipur", "Rajasthan", "⛵", "City of Lakes • Royal", listOf("lake", "palace", "rajasthan")),
        PlaceLocation("chennai", "Chennai", "Tamil Nadu", "🌴", "Marina Beach • Kollywood", listOf("tamil", "south", "madras")),
        PlaceLocation("pune", "Pune", "Maharashtra", "🎸", "Hills • College Vibes", listOf("lonavala", "marathi")),
        PlaceLocation("ahmedabad", "Ahmedabad", "Gujarat", "🎡", "Riverfront • Garba", listOf("gujarat", "navratri", "garba")),
        PlaceLocation("indore", "Indore", "Madhya Pradesh", "🌙", "Sarafa • Food Capital", listOf("mp", "ujjain", "mahakal"))
    )

    fun search(query: String): List<PlaceLocation> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return popularPlaces
        return popularPlaces.filter { place ->
            place.name.lowercase().contains(q) ||
                place.state.lowercase().contains(q) ||
                place.vibeTag.lowercase().contains(q) ||
                place.keywords.any { it.contains(q) }
        }
    }
}
