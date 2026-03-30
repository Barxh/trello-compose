package com.example.trello_compose.data.remote

import com.example.quizapp.domain.util.DataError
import com.example.quizapp.domain.util.Result
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.serialization.JsonConvertException
import io.ktor.util.network.UnresolvedAddressException
import retrofit2.Response
import java.net.UnknownHostException

suspend inline fun <reified T> safeCall(
    execute: suspend () -> Response<T>
): Result<T, DataError> {
    val response = try {
        execute()
    } catch (_: UnknownHostException) {
        return Result.Failure(DataError.NoInternet)
    } catch (_: UnresolvedAddressException) {
        return Result.Failure(DataError.NoInternet)
    } catch (_: SocketTimeoutException) {
        return Result.Failure(DataError.RequestTimeout)
    } catch (e: Exception) {
        e.printStackTrace()
        return Result.Failure(DataError.Unknown(e.message))
    }
    return when (response.code()) {
        in 200..299 -> {
            try {
                if (T::class == Unit::class) {
                    return Result.Success(Unit as T)
                }
                val dto = response.body()
                if (dto != null) {
                    Result.Success(dto)

                } else
                    Result.Failure(DataError.Serialization)
            } catch (_: JsonConvertException) {
                Result.Failure(DataError.Serialization)
            } catch (_: NoTransformationFoundException) {
                Result.Failure(DataError.Serialization)
            } catch (e: Exception) {
                e.printStackTrace()
                return Result.Failure(DataError.Unknown(e.message))
            }

        }

        401 -> Result.Failure(DataError.Unauthorized)
        408 -> Result.Failure(DataError.RequestTimeout)
        429 -> Result.Failure(DataError.TooManyRequests)
        in 500..599 -> Result.Failure(DataError.Server)
        else -> Result.Failure(DataError.Unknown())
    }
}