import core.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ActionTest {
    private fun game(vararg deck: DeckCard) =
        FlipSeven(listOf(Player("a"), Player("b"), Player("c")), totalRounds = 1, deck = deck.toList() + Card.TWELVE)

    @Test
    fun freezeStopsTheTargetAndPassesTheTurn() {
        val drawn = game(Action.FREEZE).hit()
        assertEquals(PendingAction(Action.FREEZE, chooser = 0), drawn.pendingAction)
        assertEquals(listOf(0, 1, 2), drawn.targets())

        val next = drawn.chooseTarget(1)
        assertEquals(Status.STAYED, next.players[1].status)
        assertNull(next.pendingAction)
        assertEquals(2, next.turn) // player 1 is frozen, so player 2 plays
    }

    @Test
    fun flipThreeDrawsThreeCards() {
        val next = game(Action.FLIP_THREE, Card.ONE, Card.TWO, Card.THREE).hit().chooseTarget(1)
        assertEquals(listOf(Card.ONE, Card.TWO, Card.THREE), next.players[1].cards)
        assertEquals(1, next.turn)
    }

    @Test
    fun flipThreeBustsOnlyAfterAllThreeCards() {
        val next = game(Action.FLIP_THREE, Card.FIVE, Card.FIVE, Card.SIX).hit().chooseTarget(1)
        assertEquals(Status.BUSTED, next.players[1].status)
        assertEquals(listOf(Card.FIVE, Card.FIVE, Card.SIX), next.players[1].cards)
    }

    @Test
    fun secondChanceDrawnLastInFlipThreeStillSaves() {
        val next = game(Action.FLIP_THREE, Card.ONE, Card.ONE, Action.SECOND_CHANCE).hit().chooseTarget(1)
        assertEquals(Status.ACTIVE, next.players[1].status)
        assertEquals(listOf(Card.ONE), next.players[1].cards)
        assertTrue(!next.players[1].hasSecondChance)
    }

    @Test
    fun actionDrawnDuringFlipThreeIsResolvedAfterwards() {
        val next = game(Action.FLIP_THREE, Action.FREEZE, Card.ONE, Card.TWO).hit().chooseTarget(1)
        assertEquals(listOf(Card.ONE, Card.TWO), next.players[1].cards)
        assertEquals(PendingAction(Action.FREEZE, chooser = 1), next.pendingAction)
    }

    @Test
    fun secondChanceIsKeptAndSavesFromDuplicate() {
        var g = game(Action.SECOND_CHANCE, Card.FIVE, Card.FIVE)
        g = g.hit()                       // a keeps Second Chance
        assertTrue(g.players[0].hasSecondChance)
        g = g.copy(turn = 0).hit()        // a draws 5
        g = g.copy(turn = 0).hit()        // a draws 5 again: saved
        assertEquals(Status.ACTIVE, g.players[0].status)
        assertEquals(listOf(Card.FIVE), g.players[0].cards)
        assertTrue(!g.players[0].hasSecondChance)
    }

    @Test
    fun extraSecondChanceIsDiscarded() {
        val g = game(Action.SECOND_CHANCE, Action.SECOND_CHANCE).hit().copy(turn = 0).hit()
        assertNull(g.pendingAction)
        assertEquals(listOf(Action.SECOND_CHANCE), g.players[0].actions)
        assertTrue(!g.players[1].hasSecondChance && !g.players[2].hasSecondChance)
    }

    @Test
    fun secondChanceDrawnDuringFlipThreeGoesToTarget() {
        val g = game(Action.FLIP_THREE, Action.SECOND_CHANCE, Card.ONE, Card.ONE).hit().chooseTarget(1)
        assertNull(g.pendingAction)
        assertEquals(Status.ACTIVE, g.players[1].status) // saved from the duplicate 1
        assertEquals(listOf(Card.ONE), g.players[1].cards)
    }

    @Test
    fun drawingTheSameActionTwiceNeverBusts() {
        val g = game(Action.FREEZE).hit().chooseTarget(2)
        assertEquals(Status.ACTIVE, g.players[0].status)
    }

    /** Player "b" already holds a Second Chance and [hand] before the round goes on. */
    private fun gameWithSecondChance(hand: List<Card>, vararg deck: DeckCard) = FlipSeven(
        players = listOf(
            Player("a"),
            Player("b", cards = hand, actions = listOf(Action.SECOND_CHANCE)),
            Player("c"),
        ),
        totalRounds = 1,
        deck = deck.toList() + Card.TWELVE,
    )

    @Test
    fun secondChanceHeldBeforeFlipThreeSavesFromCardInHand() {
        // b has a 5, Flip Three gives them another 5
        val next = gameWithSecondChance(listOf(Card.FIVE), Action.FLIP_THREE, Card.FIVE, Card.ONE, Card.TWO)
            .hit().chooseTarget(1)
        assertEquals(Status.ACTIVE, next.players[1].status)
        assertEquals(listOf(Card.FIVE, Card.ONE, Card.TWO), next.players[1].cards)
        assertTrue(!next.players[1].hasSecondChance)
    }

    @Test
    fun secondChanceHeldBeforeFlipThreeSavesFromDuplicateAmongTheThree() {
        val next = gameWithSecondChance(emptyList(), Action.FLIP_THREE, Card.THREE, Card.THREE, Card.FOUR)
            .hit().chooseTarget(1)
        assertEquals(Status.ACTIVE, next.players[1].status)
        assertEquals(listOf(Card.THREE, Card.FOUR), next.players[1].cards)
        assertTrue(!next.players[1].hasSecondChance)
    }

    @Test
    fun secondChanceOnlyCancelsOneDuplicateInFlipThree() {
        // Two different duplicates: only one can be cancelled
        val next = gameWithSecondChance(listOf(Card.FIVE), Action.FLIP_THREE, Card.FIVE, Card.ONE, Card.ONE)
            .hit().chooseTarget(1)
        assertEquals(Status.BUSTED, next.players[1].status)
    }

    @Test
    fun secondChanceDoesNotSaveFromThreeOfTheSameNumber() {
        val next = gameWithSecondChance(listOf(Card.FIVE), Action.FLIP_THREE, Card.FIVE, Card.FIVE, Card.ONE)
            .hit().chooseTarget(1)
        assertEquals(Status.BUSTED, next.players[1].status)
    }

    @Test
    fun lastPlayerBustStaysVisibleUntilNextRound() {
        val g = FlipSeven(listOf(Player("a")), totalRounds = 2, deck = listOf(Card.FIVE, Card.FIVE, Card.ONE)).hit().hit()
        assertTrue(g.roundOver)
        assertEquals(Status.BUSTED, g.players[0].status)
        assertEquals(listOf(Card.FIVE, Card.FIVE), g.players[0].cards)

        val next = g.nextRound()
        assertTrue(!next.roundOver)
        assertEquals(2, next.round)
        assertEquals(emptyList(), next.players[0].cards)
    }
}
