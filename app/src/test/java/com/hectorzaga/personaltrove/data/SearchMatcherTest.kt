package com.hectorzaga.personaltrove.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchMatcherTest {

    @Test
    fun matchesIgnoresDiacriticsAndCase() {
        assertTrue(SearchMatcher.matches("Aplicación de música", "aplicacion musica"))
        assertTrue(SearchMatcher.matches("Recuperación", "recuperacion"))
    }

    @Test
    fun matchesUnifiesSeparatorsAndCompactQueries() {
        assertTrue(SearchMatcher.matches("open-seo/tool", "openseo"))
        assertTrue(SearchMatcher.matches("self-hosted", "self hosted"))
        assertTrue(SearchMatcher.matches("D4Vinci/Scrapling", "d4vinci scrapling"))
    }

    @Test
    fun matchesRejectsMissingTokens() {
        assertFalse(SearchMatcher.matches("Rust desktop PDF editor", "rust video"))
    }
}
