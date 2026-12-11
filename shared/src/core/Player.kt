package core


enum class Status { ACTIVE, STAYED, BUSTED }

data class Player(
    val name: String,
    val cards: List<Card> = emptyList(),
    val bonuses: List<Bonus> = emptyList(),
    val actions: List<Action> = emptyList(),
    val points: Int = 0,
    /** Score of each finished round, in order (their sum is [points]). */
    val roundScores: List<Int> = emptyList(),
    val status: Status = Status.ACTIVE,
) {
    val hasSecondChance get() = Action.SECOND_CHANCE in actions
    val hasDuplicateNumber get() = cards.size != cards.toSet().size

    /**
     * Bust rule, checked after drawing: a duplicate number is cancelled by Second Chance
     * (the duplicate and the Second Chance are discarded), otherwise the player busts.
     */
    fun checkBust(): Player {
        if (!hasDuplicateNumber) return this

        if (hasSecondChance) {
            val duplicate = cards.first { card -> cards.count { it == card } > 1 }
            val saved = copy(cards = cards - duplicate, actions = actions - Action.SECOND_CHANCE)
            if (!saved.hasDuplicateNumber) return saved
        }
        return copy(status = Status.BUSTED)
    }

    /** Points scored this round: number cards + bonuses, all doubled by ×2. */
    val roundPoints: Int
        get() {
            if (status == Status.BUSTED) return 0

            var total = cards.sumOf { it.value } + bonuses.sumOf { it.points }
            if (Bonus.TIMES_TWO in bonuses) {
                total *= 2
            }
            return total
        }
}
