val defaultCards: List<Card> =
    Card.entries.flatMap { card -> List(maxOf(card.value, 1)) { card } }

data class FlipSeven(
    val players: List<Player>,
    val totalRounds: Int,
    val turn: Int = 0, // index into players
    val round: Int = 1,
    val deck: List<Card> = defaultCards.shuffled(),
) {
    val currentPlayer get() = players[turn]
    val isOver get() = round > totalRounds

    fun stay(): FlipSeven =
        updateCurrent { it.copy(status = Status.STAYED) }.advance()

    fun hit(): FlipSeven {
        val card = deck.first()
        val next = copy(deck = deck.drop(1))
            .updateCurrent { p ->
                val withCard = p.copy(cards = p.cards + card)
                if (withCard.hasDuplicateCard) withCard.copy(status = Status.BUSTED) else withCard
            }
        return if (next.deck.isEmpty()) next.endRound() else next.advance()
    }

    private fun updateCurrent(f: (Player) -> Player) =
        copy(players = players.mapIndexed { i, p -> if (i == turn) f(p) else p })

    private fun advance(): FlipSeven {
        if (players.none { it.status == Status.ACTIVE }) return endRound()
        val n = players.size
        val next = (1..n).map { (turn + it) % n }.first { players[it].status == Status.ACTIVE }
        return copy(turn = next)
    }

    private fun endRound() = copy(
        players = players.map {
            it.copy(points = it.points + it.roundPoints, cards = emptyList(), status = Status.ACTIVE)
        },
        turn = 0,
        round = round + 1,
        deck = defaultCards.shuffled(),
    )
}