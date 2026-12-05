package com.nopalarip.kasflow.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import com.nopalarip.kasflow.domain.util.RupiahFormatter
import com.nopalarip.kasflow.ui.theme.FinanceShapes
import com.nopalarip.kasflow.ui.theme.FinanceSpacing
import com.nopalarip.kasflow.ui.theme.FinanceTheme

@Composable
fun CurrencyInputField(
    rawDigits: String,
    onDigitsChange: (String) -> Unit,
    label: String = "Nominal",
    errorMessage: String? = null,
    modifier: Modifier = Modifier,
) {
    val formatted = RupiahFormatter.formatNumberWithDots(rawDigits)
    val textFieldValue = TextFieldValue(
        text = formatted,
        selection = TextRange(formatted.length),
    )

    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = textFieldValue,
            onValueChange = { updated ->
                val cleanDigits = updated.text.filter { it.isDigit() }.take(13)
                onDigitsChange(cleanDigits)
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = label, style = MaterialTheme.typography.bodySmall) },
            prefix = {
                Text(
                    text = "Rp ",
                    style = FinanceTheme.numbers.amountCard,
                    color = FinanceTheme.colors.onSurfaceMuted,
                )
            },
            placeholder = {
                Text(
                    text = "0",
                    style = FinanceTheme.numbers.amountCard,
                    color = FinanceTheme.colors.onSurfaceMuted.copy(alpha = 0.6f),
                )
            },
            textStyle = FinanceTheme.numbers.amountCard.copy(
                color = MaterialTheme.colorScheme.onSurface,
            ),
            isError = errorMessage != null,
            singleLine = true,
            shape = FinanceShapes.lg,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
        )
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(
                    start = FinanceSpacing.md,
                    top = FinanceSpacing.xxs,
                ),
            )
        }
    }
}
