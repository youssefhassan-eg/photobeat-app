package com.photobeat.app.ui.i18n

import com.photobeat.app.domain.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The catalogue is the only place words live, so a language that forgets a word is a build
 * failure for the compiler and a test failure here. These checks cover what the compiler cannot:
 * a word that exists but is empty, a list that was never filled, and the rules that pick a language.
 */
class CatalogueTest {

    private val catalogues = AppLanguage.entries.map { it to Catalogues.of(it) }

    @Test
    fun everyLanguageHasItsOwnCatalogueThatKnowsItsLanguage() {
        assertEquals(AppLanguage.entries.size, catalogues.map { it.second }.distinct().size)
        catalogues.forEach { (language, words) ->
            assertEquals("catalogue reports the wrong language", language, words.language)
        }
    }

    @Test
    fun noCatalogueLeavesAWordBlank() {
        catalogues.forEach { (language, words) ->
            Strings::class.java.methods
                .filter { it.name.startsWith("get") && it.parameterCount == 0 && it.returnType == String::class.java }
                .forEach { getter ->
                    val value = getter.invoke(words) as String
                    assertTrue(
                        "${language.code} leaves ${getter.name} blank",
                        value.isNotBlank()
                    )
                }
        }
    }

    @Test
    fun aboutAndGuideAreFilledInEveryLanguage() {
        catalogues.forEach { (language, words) ->
            assertTrue("${language.code}: about text", words.aboutParagraphs.isNotEmpty())
            assertTrue("${language.code}: about text is blank", words.aboutParagraphs.all { it.isNotBlank() })
            assertTrue("${language.code}: guide", words.guideSections.isNotEmpty())
            words.guideSections.forEach { section ->
                assertTrue("${language.code}: guide heading", section.heading.isNotBlank())
                assertTrue("${language.code}: guide paragraphs", section.paragraphs.isNotEmpty())
                assertTrue("${language.code}: guide paragraph blank", section.paragraphs.all { it.isNotBlank() })
            }
        }
    }

    @Test
    fun countsAndDurationsReadInEveryLanguage() {
        catalogues.forEach { (language, words) ->
            listOf(0, 1, 2, 5, 40).forEach { count ->
                assertTrue("${language.code}: photoCount($count)", words.photoCount(count).isNotBlank())
                assertTrue("${language.code}: photosAdded($count)", words.photosAdded(count).isNotBlank())
            }
            listOf(0L, 5_000L, 65_000L, 3_600_000L).forEach { ms ->
                assertTrue("${language.code}: duration($ms)", words.duration(ms).isNotBlank())
            }
            assertTrue("${language.code}: megabytes", words.megabytes(12_582_912L).isNotBlank())
            assertTrue("${language.code}: percent", words.percent(45).isNotBlank())
        }
    }

    @Test
    fun thePhoneLanguageIsUsedWhenTheAppSpeaksItAndEnglishOtherwise() {
        assertEquals(AppLanguage.ARABIC, Catalogues.resolved(null, "ar"))
        assertEquals(AppLanguage.ARABIC, Catalogues.resolved(null, "ar-EG"))
        assertEquals(AppLanguage.FRENCH, Catalogues.resolved(null, "fr"))
        assertEquals(AppLanguage.SPANISH, Catalogues.resolved(null, "es"))
        assertEquals(AppLanguage.JAPANESE, Catalogues.resolved(null, "ja"))
        assertEquals(AppLanguage.GERMAN, Catalogues.resolved(null, "de"))
        assertEquals(AppLanguage.ENGLISH, Catalogues.resolved(null, "sv"))
        assertEquals(AppLanguage.ENGLISH, Catalogues.resolved(null, ""))
    }

    @Test
    fun aChosenLanguageAlwaysWins() {
        AppLanguage.entries.forEach { chosen ->
            assertEquals(chosen, Catalogues.resolved(chosen, "ar"))
            assertEquals(chosen, Catalogues.resolved(chosen, "ja"))
            assertEquals(chosen, Catalogues.of(Catalogues.resolved(chosen, "ar")).language)
        }
    }
}
