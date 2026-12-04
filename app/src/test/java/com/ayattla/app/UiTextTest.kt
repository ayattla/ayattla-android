package com.ayattla.app

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Interface strings are written without tashkeel (Quran, dhikr and hadith texts come from data files, not code). */
class UiTextTest {
    @Test fun noTashkeelInUiStrings() {
        val src = generateSequence(File("").absoluteFile) { it.parentFile }.map { File(it, "app/src/main/java") }.firstOrNull { it.isDirectory }
            ?: File("src/main/java")
        val literal = Regex("\"([^\"\\n]*[\\u064B-\\u0652][^\"\\n]*)\"")
        val bad = src.walk().filter { it.extension == "kt" && it.name != "Content.kt" }.flatMap { f ->
            f.readLines().withIndex().filter { literal.containsMatchIn(it.value) }.map { "${f.name}:${it.index + 1}" }
        }.toList()
        assertTrue("UI strings with tashkeel: $bad", bad.isEmpty())
    }
}
