import core.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BonusTest {
    @Test
    fun plusBonusesAreAdded() {
        val player = Player("p", cards = listOf(Card.THREE, Card.FIVE), bonuses = listOf(Bonus.PLUS_FOUR))
        assertEquals(3 + 5 + 4, player.roundPoints)
    }

    @Test
    fun timesTwoDoublesWholeRoundScore() {
        val player = Player("p", cards = listOf(Card.THREE, Card.FIVE), bonuses = listOf(Bonus.TIMES_TWO, Bonus.PLUS_TEN))
        assertEquals((3 + 5 + 10) * 2, player.roundPoints)
    }

    @Test
    fun bustedPlayerScoresNothing() {
        val player = Player("p", cards = listOf(Card.FIVE), bonuses = listOf(Bonus.PLUS_TEN), status = Status.BUSTED)
        assertEquals(0, player.roundPoints)
    }

    @Test
    fun drawingABonusNeverBusts() {
        val game = FlipSeven(listOf(Player("a"), Player("b")), totalRounds = 1, deck = listOf(Bonus.PLUS_TWO, Card.ONE))
        val next = game.hit()
        assertEquals(listOf(Bonus.PLUS_TWO), next.players[0].bonuses)
        assertEquals(Status.ACTIVE, next.players[0].status)
    }

    @Test
    fun roundScoresAreKeptForEachRound() {
        var game = FlipSeven(listOf(Player("a")), totalRounds = 2, deck = listOf(Card.FIVE, Card.TWELVE))
        game = game.hit().stay()   // round 1: 5 points
        assertTrue(game.roundOver)
        assertEquals(emptyList(), game.players[0].roundScores) // not counted until the next round starts
        game = game.nextRound()    // new shuffled deck
        assertEquals(listOf(5), game.players[0].roundScores)
        game = game.stay().nextRound() // round 2: 0 points
        assertEquals(listOf(5, 0), game.players[0].roundScores)
        assertEquals(5, game.players[0].points)
    }

    @Test
    fun drawingTheSameBonusTwiceNeverBusts() {
        val game = FlipSeven(listOf(Player("a")), totalRounds = 1, deck = listOf(Bonus.PLUS_TWO, Bonus.PLUS_TWO, Card.ONE))
        val next = game.hit().hit()
        assertEquals(listOf(Bonus.PLUS_TWO, Bonus.PLUS_TWO), next.players[0].bonuses)
        assertEquals(Status.ACTIVE, next.players[0].status)
    }
}
