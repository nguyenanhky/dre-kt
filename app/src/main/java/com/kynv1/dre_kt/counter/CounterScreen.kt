package com.kynv1.dre_kt.counter

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kynv1.dre_kt.dre.DreStore
import com.kynv1.dre_kt.ui.theme.DrektTheme

/**
 * DRE — UI Layer (Counter Screen)
 *
 * UI chỉ có 2 nhiệm vụ:
 * 1. OBSERVE state từ Store (collect StateFlow)
 * 2. DISPATCH actions khi user tương tác
 *
 * UI không biết gì về business logic — nó chỉ render State và gọi dispatch.
 */
@Composable
fun CounterScreen(
    store: DreStore<CounterState, CounterAction>
) {
    // UI collect state từ Store — tự động re-compose khi state thay đổi
    val state by store.state.collectAsState()

    CounterContent(
        state = state,
        onIncrement = { store.dispatch(CounterAction.Increment) },
        onDecrement = { store.dispatch(CounterAction.Decrement) },
        onReset = { store.dispatch(CounterAction.Reset) },
        onIncrementBy5 = { store.dispatch(CounterAction.IncrementBy(5)) }
    )
}

@Composable
private fun CounterContent(
    state: CounterState,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onReset: () -> Unit,
    onIncrementBy5: () -> Unit
) {
    val isNegative = state.count < 0
    val countColor = when {
        state.count > 0 -> Color(0xFF00C853)   // xanh lá
        state.count < 0 -> Color(0xFFFF1744)   // đỏ
        else -> Color(0xFF90A4AE)              // xám
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0D1117), Color(0xFF161B22))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            // Header
            Text(
                text = "DRE Counter",
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFFE6EDF3),
                fontWeight = FontWeight.Bold
            )

            // Architecture label
            Text(
                text = "Dispatch → Reduce → Effects",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF6E7681),
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Counter Display
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF21262D))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "COUNT",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF6E7681),
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Animated counter number
                    AnimatedContent(
                        targetState = state.count,
                        transitionSpec = {
                            if (targetState > initialState) {
                                slideInVertically { -it } togetherWith slideOutVertically { it }
                            } else {
                                slideInVertically { it } togetherWith slideOutVertically { -it }
                            }
                        },
                        label = "counter_animation"
                    ) { count ->
                        Text(
                            text = count.toString(),
                            fontSize = 72.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            color = countColor,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Last action badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF30363D))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Last: ${state.lastAction}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF79C0FF),
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // Primary Actions
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Decrement
                Button(
                    onClick = onDecrement,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF1744)
                    )
                ) {
                    Text(
                        text = "−",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Increment
                Button(
                    onClick = onIncrement,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00C853)
                    )
                ) {
                    Text(
                        text = "+",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Secondary Actions
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilledTonalButton(
                    onClick = onIncrementBy5,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color(0xFF1F6FEB).copy(alpha = 0.3f),
                        contentColor = Color(0xFF58A6FF)
                    )
                ) {
                    Text(text = "+5", fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFF6E7681)
                    )
                ) {
                    Text(text = "Reset", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // DRE Flow Diagram
            DreFlowDiagram()
        }
    }
}

/**
 * Visual diagram cho thấy luồng DRE đang hoạt động
 */
@Composable
private fun DreFlowDiagram() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161B22))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DreNode(label = "D", sublabel = "Dispatch", color = Color(0xFF1F6FEB))
            Text("→", color = Color(0xFF6E7681), fontSize = 20.sp)
            DreNode(label = "R", sublabel = "Reduce", color = Color(0xFF8B5CF6))
            Text("→", color = Color(0xFF6E7681), fontSize = 20.sp)
            DreNode(label = "E", sublabel = "Effects", color = Color(0xFFF59E0B))
        }
    }
}

@Composable
private fun DreNode(label: String, sublabel: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = color,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = sublabel,
            color = Color(0xFF6E7681),
            fontSize = 10.sp
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D1117)
@Composable
private fun CounterScreenPreview() {
    DrektTheme {
        CounterContent(
            state = CounterState(count = 7, lastAction = "Increment"),
            onIncrement = {},
            onDecrement = {},
            onReset = {},
            onIncrementBy5 = {}
        )
    }
}
