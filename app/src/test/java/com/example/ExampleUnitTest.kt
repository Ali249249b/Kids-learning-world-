package com.example

import com.example.data.model.EducationalContent
import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun urduAlphabet_mappingsAreCompleteAndVerified() {
    val items = EducationalContent.urduAlphabet
    assertEquals(38, items.size)
    assertEquals((0..37).toList(), items.map { it.index })
    assertEquals(items.size, items.map { it.artworkKey }.toSet().size)

    items.forEach { item ->
      assertTrue("letter blank at ${item.index}", item.letter.isNotBlank())
      assertTrue("nameUr blank at ${item.index}", item.nameUr.isNotBlank())
      assertTrue("exampleWordUr blank at ${item.index}", item.exampleWordUr.isNotBlank())
      assertTrue("exampleWordEn blank at ${item.index}", item.exampleWordEn.isNotBlank())
      assertTrue("spokenUr blank at ${item.index}", item.spokenUr.isNotBlank())
      assertTrue("spokenLetterUr blank at ${item.index}", item.spokenLetterUr.isNotBlank())
      assertTrue("spokenWordUr blank at ${item.index}", item.spokenWordUr.isNotBlank())
      assertTrue("artworkKey blank at ${item.index}", item.artworkKey.isNotBlank())
    }

    val alif = items.first { it.letter == "ا" }
    assertEquals("انار", alif.exampleWordUr)
    assertEquals("Pomegranate", alif.exampleWordEn)
    assertEquals("pomegranate", alif.artworkKey)
    assertNotEquals("🍎", alif.emoji)

    val appleItems = items.filter { it.artworkKey == "apple" || it.emoji == "🍎" }
    assertEquals(listOf("س"), appleItems.map { it.letter })
    assertEquals("سیب", appleItems.single().exampleWordUr)
  }
}
