import core.*
import kotlin.test.Test
import kotlin.test.assertEquals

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
    fun drawingTheSameBonusTwiceNeverBusts() {
        val game = FlipSeven(listOf(Player("a")), totalRounds = 1, deck = listOf(Bonus.PLUS_TWO, Bonus.PLUS_TWO, Card.ONE))
        val next = game.hit().hit()
        assertEquals(listOf(Bonus.PLUS_TWO, Bonus.PLUS_TWO), next.players[0].bonuses)
        assertEquals(Status.ACTIVE, next.players[0].status)
    }
}
