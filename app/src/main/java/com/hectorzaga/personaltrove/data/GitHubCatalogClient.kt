package com.hectorzaga.personaltrove.data

import com.hectorzaga.personaltrove.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

sealed interface GitHubFetchResponse {
    data class Modified(val rawJson: String, val etag: String?) : GitHubFetchResponse
    data object NotModified : GitHubFetchResponse
    data class Failure(val message: String, val httpCode: Int? = null) : GitHubFetchResponse
}

/**
 * Cliente liviano sobre HttpURLConnection para descargar `data.json`
 * desde la API de GitHub con Fine-Grained PAT (Contents: Read) y caché condicional ETag.
 */
class GitHubCatalogClient {

    suspend fun fetchCatalogJson(
        config: SyncConfig,
        token: String?,
        etag: String?,
        force: Boolean = false
    ): GitHubFetchResponse = withContext(Dispatchers.IO) {
        val encodedPath = config.filePath
            .split('/')
            .filter { it.isNotBlank() }
            .joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
        val encodedBranch = URLEncoder.encode(config.branch, "UTF-8")
        val endpoint = "https://api.github.com/repos/${config.owner}/${config.repo}/contents/$encodedPath?ref=$encodedBranch"

        var connection: HttpURLConnection? = null
        try {
            connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 25_000
                useCaches = false
                setRequestProperty("Accept", "application/vnd.github.raw+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "PersonalTrove-Android/${BuildConfig.VERSION_NAME}")
                if (!token.isNullOrBlank()) {
                    setRequestProperty("Authorization", "Bearer ${token.trim()}")
                }
                if (!force && !etag.isNullOrBlank()) {
                    setRequestProperty("If-None-Match", etag)
                }
            }

            when (val code = connection.responseCode) {
                HttpURLConnection.HTTP_OK -> {
                    val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val newEtag = connection.getHeaderField("ETag")
                    GitHubFetchResponse.Modified(rawJson = body, etag = newEtag)
                }
                HttpURLConnection.HTTP_NOT_MODIFIED -> GitHubFetchResponse.NotModified
                HttpURLConnection.HTTP_UNAUTHORIZED -> GitHubFetchResponse.Failure(
                    message = "Token inválido o expirado (401). Verifica tu Fine-Grained PAT en Ajustes.",
                    httpCode = code
                )
                HttpURLConnection.HTTP_FORBIDDEN -> GitHubFetchResponse.Failure(
                    message = "Acceso denegado o límite de API excedido (403). Confirma permiso Contents: Read.",
                    httpCode = code
                )
                HttpURLConnection.HTTP_NOT_FOUND -> GitHubFetchResponse.Failure(
                    message = if (token.isNullOrBlank()) {
                        "Repositorio no encontrado (404). Si es privado, configura tu PAT en Ajustes."
                    } else {
                        "Archivo o rama no encontrados (404). Revisa owner, repo, rama y ruta."
                    },
                    httpCode = code
                )
                else -> GitHubFetchResponse.Failure(
                    message = "Error de GitHub API (HTTP $code).",
                    httpCode = code
                )
            }
        } catch (e: IOException) {
            GitHubFetchResponse.Failure(
                message = "Sin conexión o error de red: ${e.localizedMessage ?: "verifica tu internet"}"
            )
        } catch (e: Exception) {
            GitHubFetchResponse.Failure(
                message = "Error inesperado al sincronizar: ${e.localizedMessage ?: e.javaClass.simpleName}"
            )
        } finally {
            connection?.disconnect()
        }
    }
}
