enum class Status { ACTIVE, STAYED, BUSTED }

data class Player(
    val name: String,
    val cards: List<Card> = emptyList(),
    val bonuses: List<Bonus> = emptyList(),
    val points: Int = 0,
    val status: Status = Status.ACTIVE,
) {
    /** Only number cards can bust: drawing the same bonus or action card twice is fine. */
    val hasDuplicateNumber get() = cards.size != cards.toSet().size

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
