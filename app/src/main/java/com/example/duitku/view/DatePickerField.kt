package com.example.duitku.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.duitku.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(value: String, labelResId: Int, errorResId: Int?, topPaddingResId: Int, onDateSelected: (String) -> Unit) {
    var showPicker by remember { mutableStateOf(false) }
    val displayedDate = remember(value) {
        parseUtcDate(value)?.let { SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(it) } ?: value
    }
    OutlinedTextField(
        value = displayedDate,
        onValueChange = {},
        modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(topPaddingResId)).clickable { showPicker = true },
        readOnly = true,
        singleLine = true,
        label = { Text(stringResource(labelResId)) },
        trailingIcon = { TextButton(onClick = { showPicker = true }) { Text(stringResource(R.string.date_picker_action)) } },
        isError = errorResId != null,
        supportingText = errorResId?.let { { Text(stringResource(it)) } }
    )
    if (showPicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = parseUtcDate(value)?.time)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { onDateSelected(formatUtcDate(Date(it))) }
                    showPicker = false
                }) { Text(stringResource(R.string.btn_save)) }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text(stringResource(R.string.btn_cancel)) } }
        ) { DatePicker(state = pickerState) }
    }
}

private fun parseUtcDate(value: String): Date? = runCatching {
    SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false; timeZone = TimeZone.getTimeZone("UTC") }.parse(value)
}.getOrNull()

private fun formatUtcDate(value: Date): String = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(value)
