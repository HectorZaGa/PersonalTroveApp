package com.hectorzaga.personaltrove.data

import java.text.Normalizer
import java.util.Locale

/**
 * Normalización y búsqueda flexible equivalente a `starred-lists/app.js`.
 * Ignora acentos/diacríticos, unifica separadores (- _ / . # : \ espacios),
 * admite coincidencia compacta ("openseo" -> "open-seo") y búsqueda por tokens.
 */
object SearchMatcher {

    private val diacriticsRegex = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val separatorsRegex = Regex("[-_\\s/.#:\\\\]+")

    fun normalize(input: String?): String {
        if (input.isNullOrEmpty()) return ""
        val decomposed = Normalizer.normalize(input.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        return diacriticsRegex.replace(decomposed, "")
    }

    fun matches(target: String?, query: String?): Boolean {
        val normQuery = normalize(query).trim()
        if (normQuery.isEmpty()) return true
        if (target.isNullOrEmpty()) return false

        val normTarget = normalize(target)
        if (normTarget.contains(normQuery)) return true

        val spacedTarget = separatorsRegex.replace(normTarget, " ")
        val spacedQuery = separatorsRegex.replace(normQuery, " ").trim()
        if (spacedQuery.isNotEmpty() && spacedTarget.contains(spacedQuery)) return true

        val compactTarget = separatorsRegex.replace(normTarget, "")
        val compactQuery = separatorsRegex.replace(normQuery, "")
        if (compactQuery.isNotEmpty() && compactTarget.contains(compactQuery)) return true

        val tokens = spacedQuery.split(' ').filter { it.isNotEmpty() }
        if (tokens.size > 1) {
            return tokens.all { token ->
                spacedTarget.contains(token) || compactTarget.contains(token)
            }
        }

        return false
    }

    fun matchesRepo(repo: RepoItem, query: String): Boolean {
        if (query.isBlank()) return true
        if (matches(repo.fullName, query)) return true
        if (matches(repo.description, query)) return true
        if (repo.alternatives.any { matches(it, query) }) return true
        if (repo.tags.any { matches(it, query) }) return true
        if (repo.collections.any { matches(it, query) }) return true
        return false
    }
}
