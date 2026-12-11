package core

/** Anything that can be drawn from the deck: a number, bonus or action card. */
sealed interface DeckCard

/** Number card. Drawing the same number twice in a round busts the player. */
enum class Card(val value: Int) : DeckCard {
    ZERO(0),
    ONE(1),
    TWO(2),
    THREE(3),
    FOUR(4),
    FIVE(5),
    SIX(6),
    SEVEN(7),
    EIGHT(8),
    NINE(9),
    TEN(10),
    ELEVEN(11),
    TWELVE(12)
}

/**
 * Bonus card. Never busts the player.
 * The + cards add [points] to the round score; TIMES_TWO doubles the whole round score.
 */
enum class Bonus(val label: String, val points: Int) : DeckCard {
    PLUS_TWO("+2", 2),
    PLUS_FOUR("+4", 4),
    PLUS_SIX("+6", 6),
    PLUS_EIGHT("+8", 8),
    PLUS_TEN("+10", 10),
    TIMES_TWO("×2", 0),
}

/**
 * Action card. Never busts the player, even if drawn several times.
 * For Freeze and Flip Three, the player who draws it chooses who it is played on.
 */
enum class Action : DeckCard {
    /** The chosen active player stops for this round and keeps their points. */
    FREEZE,

    /** The chosen active player must draw the next 3 cards (stops early if they bust). */
    FLIP_THREE,

    /**
     * Kept by the player who drew it: cancels their next duplicate number instead of busting.
     * Max one per player, an extra one is discarded.
     */
    SECOND_CHANCE,
}
