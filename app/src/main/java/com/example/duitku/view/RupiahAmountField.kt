package com.example.duitku.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.duitku.R
import com.example.duitku.ui.theme.DuitKuLine
import com.example.duitku.ui.theme.DuitKuNavy
import com.example.duitku.ui.theme.DuitKuOrange
import com.example.duitku.ui.theme.DuitKuWhite

@Composable
fun RupiahAmountField(value: String, onValueChange: (String) -> Unit, labelResId: Int, errorResId: Int?, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(normalizeRupiahInput(it)) },
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(dimensionResource(R.dimen.ds_field_radius)),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = DuitKuNavy, fontWeight = FontWeight.ExtraBold),
        label = { Text(stringResource(labelResId)) },
        prefix = { Text(stringResource(R.string.currency_rupiah_prefix) + " ", color = DuitKuNavy, fontWeight = FontWeight.ExtraBold) },
        visualTransformation = RupiahVisualTransformation,
        isError = errorResId != null,
        supportingText = errorResId?.let { { Text(stringResource(it)) } },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = DuitKuOrange,
            unfocusedBorderColor = DuitKuLine,
            focusedContainerColor = DuitKuWhite,
            unfocusedContainerColor = DuitKuWhite,
            cursorColor = DuitKuOrange
        )
    )
}

private object RupiahVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val separatorIndex = raw.indexOfFirst { it == '.' || it == ',' }.let { if (it < 0) raw.length else it }
        val integerDigits = raw.take(separatorIndex).count(Char::isDigit)
        val transformed = StringBuilder()
        val offsets = IntArray(raw.length + 1)
        var digitsSeen = 0

        raw.forEachIndexed { index, char ->
            if (index < separatorIndex && char.isDigit()) {
                val remaining = integerDigits - digitsSeen
                if (digitsSeen > 0 && remaining % 3 == 0) transformed.append('.')
                offsets[index] = transformed.length
                transformed.append(char)
                digitsSeen++
            } else {
                offsets[index] = transformed.length
                transformed.append(if (char == '.' || char == ',') ',' else char)
            }
            offsets[index + 1] = transformed.length
        }

        return TransformedText(AnnotatedString(transformed.toString()), object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = offsets[offset.coerceIn(0, raw.length)]
            override fun transformedToOriginal(offset: Int): Int {
                val target = offset.coerceIn(0, transformed.length)
                return offsets.indices.minByOrNull { kotlin.math.abs(offsets[it] - target) } ?: 0
            }
        })
    }
}

private fun normalizeRupiahInput(value: String): String {
    val trimmed = value.trim()
    val groupedThousands = Regex("^[0-9]{1,3}(\\.[0-9]{3})+$").matches(trimmed)
    val separatorIndex = if (groupedThousands) -1 else trimmed.indexOfLast { it == '.' || it == ',' }
    val integerPart = (if (separatorIndex < 0) trimmed else trimmed.substring(0, separatorIndex)).filter(Char::isDigit)
    if (separatorIndex < 0) return integerPart
    val fraction = trimmed.substring(separatorIndex + 1).filter(Char::isDigit).take(2)
    return "$integerPart,$fraction"
}
