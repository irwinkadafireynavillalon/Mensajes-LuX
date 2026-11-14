package com.example

import com.example.nlp.LocalSmartReplyEngine
import com.example.nlp.LocalSpamClassifier
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testLocalSmartReplies() {
    val engine = LocalSmartReplyEngine.getInstance()
    val replies = engine.generateSmartReplies("Hola, ¿dónde estás?")
    assertNotNull(replies)
    assertTrue(replies.isNotEmpty())
    assertTrue(replies.any { it.contains("camino", ignoreCase = true) || it.contains("oficina", ignoreCase = true) || it.contains("casa", ignoreCase = true) })
  }

  @Test
  fun testLocalSpamClassifier() {
    val classifier = LocalSpamClassifier.getInstance()
    val result = classifier.classifyMessage("+123456", "URGENTE: Su cuenta bancaria ha sido bloqueada. Ingrese a http://bit.ly/123 para validar su clave.")
    assertNotNull(result)
    assertTrue(result.isSpam)
    assertTrue(result.threatScore >= 50)
    assertEquals(LocalSpamClassifier.Verdict.SPAM_CRITICO, result.verdict)
    assertTrue(result.detectedRules.isNotEmpty())
  }

  @Test
  fun testLocalTranslation() {
    val engine = LocalSmartReplyEngine.getInstance()
    val translated = engine.translateOffline("hola")
    assertTrue(translated.contains("hello", ignoreCase = true))
  }
}

