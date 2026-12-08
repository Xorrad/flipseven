import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** Test screen showing every card design, with a slider to change the card size. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
@Preview
fun CardGallery() {
    var cardWidth by remember { mutableStateOf(110f) }

    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text("Card width: ${cardWidth.toInt()} dp")
                Slider(
                    value = cardWidth,
                    onValueChange = { cardWidth = it },
                    valueRange = 36f..240f,
                    modifier = Modifier.width(300.dp),
                )

                val width = cardWidth.dp

                Text("Number cards", fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (card in Card.entries) {
                        FlippableCard(width) { NumberCard(card, width) }
                    }
                }

                Text("Modifier cards", fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (text in listOf("×2", "+2", "+4", "+6", "+8", "+10")) {
                        FlippableCard(width) { BonusCard(text, width) }
                    }
                }

                Text("Action cards", fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlippableCard(width) { ActionCard("FREEZE", freezeColor, width) }
                    FlippableCard(width) { ActionCard("FLIP\nTHREE", flipThreeColor, width) }
                    FlippableCard(width) { ActionCard("SECOND\nCHANCE", secondChanceColor, width) }
                }

                Text("Back", fontWeight = FontWeight.Bold)
                Text("Click any card above to flip it.")
                BackCard(width)
            }
        }
    }
}
