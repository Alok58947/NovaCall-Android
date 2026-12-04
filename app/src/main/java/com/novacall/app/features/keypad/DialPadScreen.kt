package com.novacall.app.keypad

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.ripple.RippleEffect
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.novacall.app.R
import com.novacall.app.core.designsystem.NovaCallTypography
import com.novacall.app.core.navigation.NovaCallScaffold

/**
 * Dial pad screen for making SIM calls
 */
@Composable
fun DialPadScreen(
    navController: androidx.navigation.NavController
) {
    var dialedNumber by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // Header with back button
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    navController.navigate("home")
                },
                modifier = Modifier
                    .width(48.dp)
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Filled.ArrowBack,
                    contentDescription = "Back to home",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Keypad",
                style = NovaCallTypography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Number grid
        // Row 1: Call, Clear, Del
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            dialButton("📞", onSelect = {}, enabled = false)
            dialButton("Clear", onSelect = { dialedNumber = "" })
            dialButton("←", onSelect = { dialedNumber = dialedNumber.dropLast(1) })
        }

        // Row 2: 1, 2, 3
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            dialButton("1", onSelect = { dialedNumber += "1" })
            dialButton("2", onSelect = { dialedNumber += "2" })
            dialButton("3", onSelect = { dialedNumber += "3" })
        }

        // Row 3: 4, 5, 6
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            dialButton("4", onSelect = { dialedNumber += "4" })
            dialButton("5", onSelect = { dialedNumber += "5" })
            dialButton("6", onSelect = { dialedNumber += "6" })
        }

        // Row 4: 7, 8, 9
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            dialButton("7", onSelect = { dialedNumber += "7" })
            dialButton("8", onSelect = { dialedNumber += "8" })
            dialButton("9", onSelect = { dialedNumber += "9" })
        }

        // Row 5: *, 0, #
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            dialButton("*", onSelect = { dialedNumber += "*" })
            dialButton("0", onSelect = { dialedNumber += "0" }, width = 96.dp)
            dialButton("#", onSelect = { dialedNumber += "#" })
        }

        // Divider
        Divider(modifier = Modifier.fillMaxWidth().padding(8.dp))

        // Dialed number display
        if (dialedNumber.isNotEmpty()) {
            TextField(
                value = dialedNumber,
                onValueChange = { dialedNumber = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp)),
                label = { Text("Dialed", style = NovaCallTypography.labelMedium) },
                trailingIcon = {
                    IconButton(onClick = { dialedNumber = "" }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Filled.Clear,
                            contentDescription = "Clear number",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    inputType = android.view.KeyboardType.Number
                ),
                singleLine = true,
                style = NovaCallTypography.displayLarge.copy(
                    color = MaterialTheme.colorScheme.primary
                )
            )
        } else {
            Text(
                text = "Enter a number to dial",
                style = NovaCallTypography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                modifier = Modifier.padding(8.dp)
            )
        }

        // Dial action button
        Spacer(Modifier.weight(1f))
        Button(
            onClick = {
                if (dialedNumber.isNotEmpty()) {
                    // TODO: Make the actual call
                    navController.navigate("outgoing-sim-call")
                }
            },
            modifier = Modifier
                .width(120.dp)
                .height(48.dp)
                .background(
                    if (dialedNumber.isNotEmpty()) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                    RoundedCornerShape(24.dp)
                ),
            enabled = dialedNumber.isNotEmpty()
        ) {
            Text(
                text = "CALL",
                style = NovaCallTypography.titleLarge.copy(
                    color = MaterialTheme.colorScheme.onPrimary
                ),
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.weight(1f))
    }
}

/**
 * Dial pad button composable
 */
@Composable
fun dialButton(
    label: String,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    width: Dp = 48.dp
) {
    Box(
        modifier = modifier
            .size(width)
            .background(
                if (enabled) MaterialTheme.colorScheme.surface
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                RoundedCornerShape(12.dp)
            )
            .ripple(MaterialTheme.colorScheme.primary)
            .clickable(onClick = onSelect)
    ) {
        Text(
            text = label,
            style = NovaCallTypography.displayMedium.copy(
                color = if (enabled) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            ),
            textAlign = TextAlign.Center
        )
    }
}