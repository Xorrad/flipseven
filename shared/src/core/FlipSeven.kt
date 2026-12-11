package core


/**
 * Number cards (as many copies as their value, and one 0),
 * one of each bonus card and 3 of each action card.
 */
val defaultCards: List<DeckCard> =
    buildList {
        addAll(Card.entries.flatMap { card -> List(maxOf(card.value, 1)) { card } })
        addAll(Bonus.entries)
        addAll(Action.entries.flatMap{ action -> List(3) { action } })
    }

/** An action card that was drawn and waits for [chooser] (player index) to pick a target. */
data class PendingAction(val action: Action, val chooser: Int)

data class FlipSeven(
    val players: List<Player>,
    val totalRounds: Int,
    val turn: Int = 0, // index into players
    val round: Int = 1,
    val deck: List<DeckCard> = defaultCards.shuffled(),
    /** Action cards waiting for a target, resolved one by one. */
    val pending: List<PendingAction> = emptyList(),
    /** True once the round is finished, until [nextRound] is called. */
    val roundOver: Boolean = false,
) {
    val currentPlayer get() = players[turn]
    val isOver get() = round > totalRounds

    /** The action waiting for a target right now, or null if the current player can hit / stay. */
    val pendingAction get() = pending.firstOrNull()

    /** Players that [pendingAction] can be played on: any active player, including yourself. */
    fun targets(): List<Int> {
        if (pendingAction == null) return emptyList()
        return players.indices.filter { players[it].status == Status.ACTIVE }
    }

    fun stay(): FlipSeven =
        updatePlayer(turn) { it.copy(status = Status.STAYED) }.advance()

    /** The current player draws a card. */
    fun hit(): FlipSeven = draw(turn).finishTurn()

    /** Plays [pendingAction] on player [target]. */
    fun chooseTarget(target: Int): FlipSeven {
        val action = pendingAction!!.action
        val game = copy(pending = pending.drop(1))

        val next = when (action) {
            Action.FREEZE -> game.updatePlayer(target) {
                it.copy(actions = it.actions + Action.FREEZE, status = Status.STAYED)
            }
            Action.SECOND_CHANCE -> game // never pending: kept automatically when drawn
            Action.FLIP_THREE -> game.flipThree(target)
        }
        return next.finishTurn()
    }

    /**
     * Player [index] draws the top card of the deck.
     * With [checkBust] = false a duplicate number doesn't bust yet (used by Flip Three).
     */
    private fun draw(index: Int, checkBust: Boolean = true): FlipSeven {
        val card = deck.first()
        val game = copy(deck = deck.drop(1))

        return when (card) {
            is Card -> game.updatePlayer(index) { player ->
                val withCard = player.copy(cards = player.cards + card)
                if (checkBust) withCard.checkBust() else withCard
            }

            // Bonus cards never bust, even if the player already has the same one
            is Bonus -> game.updatePlayer(index) { it.copy(bonuses = it.bonuses + card) }

            is Action -> when {
                // Second Chance goes straight to the player who drew it (max one: extras are discarded)
                card == Action.SECOND_CHANCE && players[index].hasSecondChance -> game
                card == Action.SECOND_CHANCE ->
                    game.updatePlayer(index) { it.copy(actions = it.actions + Action.SECOND_CHANCE) }

                // Freeze / Flip Three: player [index] must choose who it is played on
                else -> game.copy(pending = game.pending + PendingAction(card, chooser = index))
            }
        }
    }

    /**
     * Player [target] draws 3 cards, and only then checks if they bust
     * (so a Second Chance drawn among the 3 can still save them).
     * Actions drawn meanwhile are resolved afterwards, or dropped if the target busted.
     */
    private fun flipThree(target: Int): FlipSeven {
        var game = updatePlayer(target) { it.copy(actions = it.actions + Action.FLIP_THREE) }
        val pendingBefore = game.pending.size

        repeat(3) {
            if (game.deck.isNotEmpty()) {
                game = game.draw(target, checkBust = false)
            }
        }
        game = game.updatePlayer(target) { it.checkBust() }

        if (game.players[target].status == Status.BUSTED) {
            game = game.copy(pending = game.pending.take(pendingBefore))
        }
        return game
    }

    /** Waits for the pending actions to get a target, then moves to the next player. */
    private fun finishTurn(): FlipSeven {
        // Drop actions that can't be played on anyone (no active player left)
        var game = this
        while (game.pendingAction != null && game.targets().isEmpty()) {
            game = game.copy(pending = game.pending.drop(1))
        }

        return when {
            game.pending.isNotEmpty() -> game
            game.deck.isEmpty() -> game.endRound()
            else -> game.advance()
        }
    }

    private fun updatePlayer(index: Int, f: (Player) -> Player) =
        copy(players = players.mapIndexed { i, p -> if (i == index) f(p) else p })

    private fun advance(): FlipSeven {
        if (players.none { it.status == Status.ACTIVE }) return endRound()
        val n = players.size
        val next = (1..n).map { (turn + it) % n }.first { players[it].status == Status.ACTIVE }
        return copy(turn = next)
    }

    /**
     * The round is finished: everything stays on the table (hands, busted players...)
     * until [nextRound] is called, so the players can see how it ended.
     */
    private fun endRound() = copy(roundOver = true, pending = emptyList())

    /** Adds this round's points to the totals and deals the next round (or ends the game). */
    fun nextRound() = copy(
        roundOver = false,
        players = players.map {
            it.copy(
                points = it.points + it.roundPoints,
                roundScores = it.roundScores + it.roundPoints,
                cards = emptyList(),
                bonuses = emptyList(),
                actions = emptyList(),
                status = Status.ACTIVE,
            )
        },
        turn = 0,
        round = round + 1,
        deck = defaultCards.shuffled(),
        pending = emptyList(),
    )
}
