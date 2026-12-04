package com.novacall.app.telephony.dialer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.ripple.RippleEffect
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.novacall.app.R
import com.novacall.app.core.designsystem.NovaCallTypography
import com.novacall.app.core.navigation.NovaCallScaffold
import com.novacall.app.data.repository.CallHistoryRepository
import com.novacall.app.domain.model.CallRecord
import com.novacall.app.domain.model.Contact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow collectLatest

/**
 * Dialer screen - for making calls from contacts or manual entry
 */
@Composable
fun DialerScreen(
    navController: androidx.navigation.NavController,
    callHistoryRepository: CallHistoryRepository = hiltInstance()
) {
    var dialedNumber by remember { mutableStateOf("") }
    var isCalling by remember { mutableStateOf(false) }
    var callDuration by remember { mutableStateOf(0L) }
    var callStartTime by remember { mutableStateOf(0L) }

    // Collect call records from repository
    val callRecords by remember { mutableStateOf<List<CallRecord>>(emptyList()) }
    LaunchedEffect(Unit) {
        callHistoryRepository.getAllCallRecords().collect { result ->
            when (result) {
                is com.novacall.app.core.common.Result.Success -> {
                    callRecords = result.data
                }
                is com.novacall.app.core.common.Result.Error -> {
                    // Handle error
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    navController.popBackStack()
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
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Nova Call",
                style = NovaCallTypography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.weight(1f))
            // Call button
            if (isCalling) {
                Button(
                    onClick = {
                        // End call
                        isCalling = false
                    },
                    modifier = Modifier
                        .width(48.dp)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NovaCallColorScheme.DarkError,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Filled.CallEnd,
                        contentDescription = "End call",
                        tint = Color.White
                    )
                }
            } else {
                Button(
                    onClick = {
                        if (dialedNumber.isNotEmpty() && !isCalling) {
                            isCalling = true
                            callStartTime = System.currentTimeMillis()
                            // TODO: Make the actual call
                            // navController.navigate("outgoing-sim-call")
                        }
                    },
                    modifier = Modifier
                        .width(48.dp)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Filled.CallMade,
                        contentDescription = "Dial",
                        tint = Color.White
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Search recent contacts
        OutlinedTextField(
            value = dialedNumber,
            onValueChange = { dialedNumber = it },
            label = { Text("Enter number", style = NovaCallTypography.labelLarge) },
            placeholder = { Text("Enter a number", style = NovaCallTypography.bodyMedium) },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Icon(
                    imageVector = androidx.compose.material.icons.Filled.Search,
                    contentDescription = "Search"
                )
            },
            trailingIcon = if (dialedNumber.isNotEmpty()) {
                IconButton(onClick = { dialedNumber = "" }) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Filled.Clear,
                        contentDescription = "Clear",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(
                inputType = android.view.KeyboardType.Number
            ),
            singleLine = true,
            style = NovaCallTypography.displayLarge.copy(
                color = MaterialTheme.colorScheme.primary
            )
        )

        Spacer(Modifier.height(16.dp))

        // Recent calls section
        if (callRecords.isNotEmpty()) {
            Text(
                text = "Recent",
                style = NovaCallTypography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            // Recent calls list placeholder
            // ... implementation
        } else {
            Text(
                text = "No recent calls",
                style = NovaCallTypography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                modifier = Modifier.padding(32.dp)
            )
        }

        // Dialed number display area
        if (dialedNumber.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = dialedNumber,
                    style = NovaCallTypography.displayLarge.copy(
                        color = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.padding(8.dp)
                )
            }
        }

        Spacer(Modifier.weight(1f))

        // Keypad grid
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Row 1: Call, Clear, Del
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                keypadButton("📞", onSelect = {}, enabled = false)
                keypadButton("Clear", onSelect = { dialedNumber = "" })
                keypadButton("←", onSelect = { dialedNumber = dialedNumber.dropLast(1) })
            }

            // Row 2: 1, 2, 3
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                keypadButton("1", onSelect = { dialedNumber += "1" })
                keypadButton("2", onSelect = { dialedNumber += "2" })
                keypadButton("3", onSelect = { dialedNumber += "3" })
            }

            // Row 3: 4, 5, 6
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                keypadButton("4", onSelect = { dialedNumber += "4" })
                keypadButton("5", onSelect = { dialedNumber += "5" })
                keypadButton("6", onSelect = { dialedNumber += "6" })
            }

            // Row 4: 7, 8, 9
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                keypadButton("7", onSelect = { dialedNumber += "7" })
                keypadButton("8", onSelect = { dialedNumber += "8" })
                keypadButton("9", onSelect = { dialedNumber += "9" })
            }

            // Row 5: *, 0, #
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                keypadButton("*", onSelect = { dialedNumber += "*" })
                keypadButton("0", onSelect = { dialedNumber += "0" }, width = 96.dp)
                keypadButton("#", onSelect = { dialedNumber += "#" })
            }
        }
    }
}

/**
 * Keypad button composable
 */
@Composable
fun keypadButton(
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
            .ripple(if (enabled) MaterialTheme.colorScheme.primary else Color.Transparent)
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