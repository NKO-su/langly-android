package com.langly.langly_android.dictionary.lookup

import java.text.Normalizer

object VietnameseText {

    private const val TONES = "\u0300\u0301\u0303\u0309\u0323"
    private const val SYLLABLE_END = "(?![^\\s\\-,.])"

    private val toneOnSecond = Regex(
        "(?<!q)(?:(o)([ae])|(u)(y))([$TONES])$SYLLABLE_END"
    )
    private val combiningMarks = Regex("\\p{Mn}+")
    private val spaces = Regex("\\s+")

    private val classifiers = setOf(
        "con", "cái", "quả", "trái", "cây", "chiếc", "quyển", "cuốn", "bức", "tờ", "ngôi"
    )

    private val unmarkedClassifiers = classifiers.map { stripMarks(it) }.toSet()

    fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(
            text.trim().lowercase().replace(spaces, " "),
            Normalizer.Form.NFD
        )
        val moved = toneOnSecond.replace(decomposed) { match ->
            val (o, aOrE, u, y, tone) = match.destructured
            o + u + tone + aOrE + y
        }
        return Normalizer.normalize(moved, Normalizer.Form.NFC)
    }

    fun stripMarks(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD)
            .replace(combiningMarks, "")
            .replace('đ', 'd')

    fun withoutClassifier(text: String): String? {
        val first = text.substringBefore(' ')
        val rest = text.substringAfter(' ', "")
        val isClassifier = first in classifiers || first in unmarkedClassifiers
        return rest.takeIf { isClassifier && it.isNotEmpty() }
    }
}