/** Number cards (as many copies as their value, and one 0) plus one of each bonus card. */
val defaultCards: List<DeckCard> = buildList {
    /* Card.entries.forEach { card ->
        repeat(maxOf(card.value, 1)) {
            add(card)
        }
    } */
    addAll(Card.entries.flatMap { card -> List(maxOf(card.value, 1)) { card } })
    addAll(Bonus.entries)
}

data class FlipSeven(
    val players: List<Player>,
    val totalRounds: Int,
    val turn: Int = 0, // index into players
    val round: Int = 1,
    val deck: List<DeckCard> = defaultCards.shuffled(),
) {
    val currentPlayer get() = players[turn]
    val isOver get() = round > totalRounds

    // Current player chooses to stay: they keep their hand and bonuses, and the turn passes to the next active player.
    fun stay(): FlipSeven =
        updateCurrent { it.copy(status = Status.STAYED) }.advance()

    // Current player draws the top card from the deck, which may bust them if it's a number card they already have.
    fun hit(): FlipSeven {
        val card = deck.first()
        val next = copy(deck = deck.drop(1))
            .updateCurrent { p ->
                when (card) {
                    // Bonus cards never bust, even if the player already has the same one
                    is Bonus -> p.copy(bonuses = p.bonuses + card)
                    is Card -> {
                        val withCard = p.copy(cards = p.cards + card)
                        if (withCard.hasDuplicateNumber) withCard.copy(status = Status.BUSTED) else withCard
                    }
                }
            }
        return if (next.deck.isEmpty()) next.endRound() else next.advance()
    }

    // Utility function to update the current player and return a new game state.
    private fun updateCurrent(f: (Player) -> Player): FlipSeven =
        copy(players = players.mapIndexed { i, p -> if (i == turn) f(p) else p })

    // Advance to the next active player, or end the round if none are left.
    private fun advance(): FlipSeven {
        if (players.none { it.status == Status.ACTIVE }) return endRound()
        val n = players.size
        val next = (1..n).map { (turn + it) % n }.first { players[it].status == Status.ACTIVE }
        return copy(turn = next)
    }

    // Reset all players' hands and bonuses, add their round points to their total points, and shuffle the deck for the next round.
    private fun endRound() = copy(
        players = players.map {
            it.copy(
                points = it.points + it.roundPoints,
                cards = emptyList(),
                bonuses = emptyList(),
                status = Status.ACTIVE,
            )
        },
        turn = 0,
        round = round + 1,
        deck = defaultCards.shuffled(),
    )
}