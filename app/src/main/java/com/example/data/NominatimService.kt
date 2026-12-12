package com.example.data

import com.example.model.TamilNaduLocations
import com.example.model.TamilNaduPlace
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.coroutines.CancellationException
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.Locale
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class NominatimSearchDto(
    @Json(name = "display_name") val displayName: String = "",
    @Json(name = "lat") val lat: String = "0.0",
    @Json(name = "lon") val lon: String = "0.0",
    @Json(name = "name") val name: String? = null
)

@JsonClass(generateAdapter = true)
data class NominatimReverseDto(
    @Json(name = "display_name") val displayName: String? = null,
    @Json(name = "name") val name: String? = null
)

interface NominatimApi {
    @GET("search")
    suspend fun search(
        @Query("q") query: String,
        @Query("format") format: String = "json",
        @Query("countrycodes") countryCodes: String = "in",
        @Query("viewbox") viewbox: String = "76.1,13.6,80.4,8.0",
        @Query("bounded") bounded: Int = 0,
        @Query("limit") limit: Int = 8
    ): List<NominatimSearchDto>

    @GET("reverse")
    suspend fun reverse(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("format") format: String = "json"
    ): NominatimReverseDto
}

class NominatimRepository {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "DriveBeeTaxiAndroid/1.0 (TamilNadu)")
                .build()
            chain.proceed(request)
        }
        .build()

    private val api: NominatimApi = Retrofit.Builder()
        .baseUrl("https://nominatim.openstreetmap.org/")
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create())
        .build()
        .create(NominatimApi::class.java)

    suspend fun searchTamilNaduPlaces(rawQuery: String): List<TamilNaduPlace> {
        val trimmed = rawQuery.trim()
        if (trimmed.length < 2) return TamilNaduLocations.popularHubs

        val localMatches = TamilNaduLocations.popularHubs.filter {
            it.name.contains(trimmed, ignoreCase = true) ||
                it.address.contains(trimmed, ignoreCase = true)
        }

        return try {
            val queryWithState = if (trimmed.contains("tamil nadu", ignoreCase = true)) {
                trimmed
            } else {
                "$trimmed, Tamil Nadu"
            }
            val remote = api.search(query = queryWithState).mapNotNull { dto ->
                val lat = dto.lat.toDoubleOrNull()
                val lng = dto.lon.toDoubleOrNull()
                if (lat == null || lng == null || dto.displayName.isBlank()) {
                    null
                } else {
                    val shortName = dto.name?.takeIf { it.isNotBlank() }
                        ?: dto.displayName.substringBefore(",").trim()
                    TamilNaduPlace(
                        name = shortName,
                        address = dto.displayName.take(220),
                        lat = lat,
                        lng = lng
                    )
                }
            }
            (localMatches + remote).distinctBy { "${it.name}_${String.format(Locale.US, "%.3f", it.lat)}" }
                .take(10)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            localMatches.ifEmpty { TamilNaduLocations.popularHubs.take(6) }
        }
    }

    suspend fun reverseGeocode(lat: Double, lng: Double): TamilNaduPlace {
        return try {
            val dto = api.reverse(lat = lat, lon = lng)
            val fullAddress = dto.displayName?.takeIf { it.isNotBlank() }?.take(220)
                ?: String.format(Locale.US, "Pinned Location (%.4f, %.4f), Tamil Nadu", lat, lng)
            val shortName = dto.name?.takeIf { it.isNotBlank() }
                ?: fullAddress.substringBefore(",").trim().ifBlank { "Selected Pin" }
            TamilNaduPlace(
                name = shortName,
                address = fullAddress,
                lat = lat,
                lng = lng
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            val formatted = String.format(Locale.US, "Tamil Nadu Pin (%.4f, %.4f)", lat, lng)
            TamilNaduPlace(
                name = "Selected Map Pin",
                address = formatted,
                lat = lat,
                lng = lng
            )
        }
    }
}
