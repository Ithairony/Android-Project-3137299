package com.griffith.androidproject3137299.ui.addhabit.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

// Daily step target for Steps habits
@Composable
fun StepGoalField(
    stepGoal: String,
    onStepGoalChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldLabel("Step goal")
        OutlinedTextField(
            value = stepGoal,
            // Only keep digits, so the goal is always a valid number
            onValueChange = { onStepGoalChange(it.filter { char -> char.isDigit() }) },
            placeholder = { Text("e.g. 8000") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}