package com.example.portfobalance.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

class CurrencyAmountVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val originalText = text.text
        if (originalText.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val decimalIndex = originalText.indexOfAny(charArrayOf(',', '.'))
        val intPartRaw: String
        val decPartRaw: String?
        val decimalChar: Char?

        if (decimalIndex >= 0) {
            intPartRaw = originalText.substring(0, decimalIndex)
            decimalChar = originalText[decimalIndex]
            decPartRaw = originalText.substring(decimalIndex + 1)
        } else {
            intPartRaw = originalText
            decimalChar = null
            decPartRaw = null
        }

        val formattedIntPartBuilder = StringBuilder()
        val intLen = intPartRaw.length
        for (i in 0 until intLen) {
            if (i > 0 && (intLen - i) % 3 == 0) {
                formattedIntPartBuilder.append('.')
            }
            formattedIntPartBuilder.append(intPartRaw[i])
        }

        val formattedTextBuilder = StringBuilder(formattedIntPartBuilder)
        if (decimalChar != null) {
            formattedTextBuilder.append(',')
            if (decPartRaw != null) {
                formattedTextBuilder.append(decPartRaw)
            }
        }

        val formattedText = formattedTextBuilder.toString()

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clampedOffset = offset.coerceIn(0, originalText.length)
                if (decimalIndex >= 0 && clampedOffset > decimalIndex) {
                    val intPartTransformedLength = formattedIntPartBuilder.length
                    val decOffset = clampedOffset - (decimalIndex + 1)
                    return (intPartTransformedLength + 1 + decOffset).coerceIn(0, formattedText.length)
                } else {
                    val dotsBefore = if (clampedOffset <= 0) 0 else {
                        val charsFromRight = intLen - clampedOffset
                        val totalDotsInInt = if (intLen > 0) (intLen - 1) / 3 else 0
                        val dotsAfter = charsFromRight / 3
                        (totalDotsInInt - dotsAfter).coerceAtLeast(0)
                    }
                    return (clampedOffset + dotsBefore).coerceIn(0, formattedText.length)
                }
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clampedOffset = offset.coerceIn(0, formattedText.length)
                val intPartTransformedLength = formattedIntPartBuilder.length

                if (decimalChar != null && clampedOffset > intPartTransformedLength) {
                    val decOffset = clampedOffset - (intPartTransformedLength + 1)
                    return (decimalIndex + 1 + decOffset).coerceIn(0, originalText.length)
                } else {
                    var dotsCount = 0
                    val limit = clampedOffset.coerceAtMost(intPartTransformedLength)
                    for (i in 0 until limit) {
                        if (formattedIntPartBuilder[i] == '.') {
                            dotsCount++
                        }
                    }
                    return (clampedOffset - dotsCount).coerceIn(0, originalText.length)
                }
            }
        }

        return TransformedText(AnnotatedString(formattedText), offsetMapping)
    }

    companion object {
        fun cleanInput(input: String): String {
            val filtered = input.filter { it.isDigit() || it == '.' || it == ',' }
            val firstSep = filtered.indexOfAny(charArrayOf('.', ','))
            return if (firstSep >= 0) {
                val intP = filtered.substring(0, firstSep).filter { it.isDigit() }
                val sep = filtered[firstSep]
                val decP = filtered.substring(firstSep + 1).filter { it.isDigit() }.take(2)
                "$intP$sep$decP"
            } else {
                filtered.filter { it.isDigit() }
            }
        }
    }
}
