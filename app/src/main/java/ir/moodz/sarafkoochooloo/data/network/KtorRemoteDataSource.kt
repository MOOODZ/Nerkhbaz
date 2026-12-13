package ir.moodz.sarafkoochooloo.data.network

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.appendPathSegments
import io.ktor.http.contentType
import ir.moodz.sarafkoochooloo.data.mapper.asDomain
import ir.moodz.sarafkoochooloo.data.mapper.toCurrencyOrNull
import ir.moodz.sarafkoochooloo.data.network.model.CheckUpdateResponseDto
import ir.moodz.sarafkoochooloo.data.network.model.PriceDto
import ir.moodz.sarafkoochooloo.data.network.util.constructRoute
import ir.moodz.sarafkoochooloo.data.network.util.safeCall
import ir.moodz.sarafkoochooloo.domain.model.CheckUpdate
import ir.moodz.sarafkoochooloo.domain.model.currency.Currency
import ir.moodz.sarafkoochooloo.domain.remote.RemoteDataSource
import ir.moodz.sarafkoochooloo.domain.util.DataError
import ir.moodz.sarafkoochooloo.domain.util.Result
import ir.moodz.sarafkoochooloo.domain.util.map

class KtorRemoteDataSource(
    private val httpClient: HttpClient
) : RemoteDataSource {

    override suspend fun getCurrencies(): Result<List<Currency>, DataError.Network> {
        return safeCall<List<PriceDto>> {
            httpClient.get {
                url(constructRoute("/api/v1/nerkhbaz/currencies"))
            }
        }.map { list -> list.mapNotNull { it.toCurrencyOrNull() } }
    }

    override suspend fun getCurrencyInfoByDays(currencyTitle: String): Result<List<Currency>, DataError.Network> {
        return safeCall<List<PriceDto>> {
            httpClient.post {
                contentType(ContentType.Application.FormUrlEncoded)
                url {
                    url(constructRoute("/api/v1/nerkhbaz/currencies"))
                    appendPathSegments(currencyTitle)
                }
            }
        }.map { list -> list.mapNotNull { it.toCurrencyOrNull() } }
    }

    override suspend fun isAppVersionValid(versionCode: Int): Result<CheckUpdate, DataError.Network> {
        return safeCall<CheckUpdateResponseDto> {
            httpClient.get {
                url {
                    url(constructRoute("/api/v1/nerkhbaz/update"))
                    appendPathSegments(versionCode.toString())
                }
            }
        }.map { it.asDomain() }
    }
}