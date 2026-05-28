package liacake.carpedivem.ui.screens.tools

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import liacake.carpedivem.R
import kotlin.random.Random

// ── Top-level Tools screen with tab navigation ─────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.tools_lp_calculator),
        stringResource(R.string.tools_dice),
        stringResource(R.string.tools_counters),
        stringResource(R.string.tools_coin),
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.tools_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            ScrollableTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, maxLines = 1) },
                    )
                }
            }
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                },
                label = "tools_tab"
            ) { tab ->
                when (tab) {
                    0 -> LifePointCalculator()
                    1 -> DiceRoller()
                    2 -> CountersPanel()
                    3 -> CoinFlipper()
                }
            }
        }
    }
}

// ── Life Point Calculator ──────────────────────────────────────────────────────

@Composable
fun LifePointCalculator() {
    var p1Lp by remember { mutableIntStateOf(8000) }
    var p2Lp by remember { mutableIntStateOf(8000) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        PlayerLpCard(
            label = stringResource(R.string.lp_player1),
            lp = p1Lp,
            onApplyDamage = { p1Lp = maxOf(0, p1Lp - it) },
            onApplyGain = { p1Lp += it },
            onHalve = { p1Lp /= 2 },
            onReset = { p1Lp = 8000 },
        )
        PlayerLpCard(
            label = stringResource(R.string.lp_player2),
            lp = p2Lp,
            onApplyDamage = { p2Lp = maxOf(0, p2Lp - it) },
            onApplyGain = { p2Lp += it },
            onHalve = { p2Lp /= 2 },
            onReset = { p2Lp = 8000 },
        )
    }
}

@Composable
private fun PlayerLpCard(
    label: String,
    lp: Int,
    onApplyDamage: (Int) -> Unit,
    onApplyGain: (Int) -> Unit,
    onHalve: () -> Unit,
    onReset: () -> Unit,
) {
    var amountText by remember { mutableStateOf("") }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(
                text = lp.toString(),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = when {
                    lp <= 0 -> MaterialTheme.colorScheme.error
                    lp <= 2000 -> MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                    else -> MaterialTheme.colorScheme.primary
                },
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                label = { Text(stringResource(R.string.lp_amount_hint)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Button(
                    onClick = { amountText.toIntOrNull()?.let { onApplyDamage(it); amountText = "" } },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(R.string.lp_damage)) }

                Button(
                    onClick = { amountText.toIntOrNull()?.let { onApplyGain(it); amountText = "" } },
                    modifier = Modifier.weight(1f),
                ) { Text(stringResource(R.string.lp_gain)) }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onHalve, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.lp_halve))
                }
                OutlinedButton(onClick = onReset, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.lp_reset))
                }
            }
        }
    }
}

// ── Dice Roller ────────────────────────────────────────────────────────────────

@Composable
fun DiceRoller() {
    var result by remember { mutableStateOf<Int?>(null) }
    var sides by remember { mutableIntStateOf(6) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Default.Casino,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(16.dp))

        result?.let {
            Text(
                text = it.toString(),
                fontSize = 96.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = sides == 6,
                onClick = { sides = 6 },
                label = { Text(stringResource(R.string.dice_six)) },
            )
            FilterChip(
                selected = sides == 20,
                onClick = { sides = 20 },
                label = { Text(stringResource(R.string.dice_custom)) },
            )
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { result = Random.nextInt(1, sides + 1) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.dice_roll), style = MaterialTheme.typography.titleMedium)
        }
    }
}

// ── Counters ───────────────────────────────────────────────────────────────────

data class Counter(val id: Int, val name: String, val value: Int)

@Composable
fun CountersPanel() {
    var counters by remember { mutableStateOf(listOf<Counter>()) }
    var nextId by remember { mutableIntStateOf(0) }
    var newName by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text(stringResource(R.string.counters_name_hint)) },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (newName.isNotBlank()) {
                        counters = counters + Counter(nextId++, newName.trim(), 0)
                        newName = ""
                    }
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.counters_add))
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize().padding(top = 12.dp)) {
            items(counters, key = { it.id }) { counter ->
                CounterRow(
                    counter = counter,
                    onIncrement = {
                        counters = counters.map { if (it.id == counter.id) it.copy(value = it.value + 1) else it }
                    },
                    onDecrement = {
                        counters = counters.map { if (it.id == counter.id) it.copy(value = maxOf(0, it.value - 1)) else it }
                    },
                    onDelete = {
                        counters = counters.filter { it.id != counter.id }
                    },
                )
            }
        }
    }
}

@Composable
private fun CounterRow(
    counter: Counter,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onDelete: () -> Unit,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(counter.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = onDecrement) {
                Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.counter_decrement))
            }
            Text(
                counter.value.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.widthIn(min = 40.dp),
                textAlign = TextAlign.Center,
            )
            IconButton(onClick = onIncrement) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.counter_increment))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.counter_delete),
                    tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

// ── Coin Flipper ───────────────────────────────────────────────────────────────

@Composable
fun CoinFlipper() {
    var result by remember { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Default.MonetizationOn,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.tertiary,
        )
        Spacer(Modifier.height(24.dp))

        result?.let { isHeads ->
            Text(
                text = if (isHeads) stringResource(R.string.coin_heads) else stringResource(R.string.coin_tails),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = { result = Random.nextBoolean() },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.coin_flip), style = MaterialTheme.typography.titleMedium)
        }
    }
}
