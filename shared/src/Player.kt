enum class Status { ACTIVE, STAYED, BUSTED }

data class Player(
    val name: String,
    val cards: List<Card> = emptyList(),
    val points: Int = 0,
    val status: Status = Status.ACTIVE,
) {
    val hasDuplicateCard get() = cards.size != cards.toSet().size
    val roundPoints get() = if (status == Status.BUSTED) 0 else cards.sumOf { it.value }
}