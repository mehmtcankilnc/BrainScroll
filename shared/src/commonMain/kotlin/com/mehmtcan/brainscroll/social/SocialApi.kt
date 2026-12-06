package com.mehmtcan.brainscroll.social

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Who the server thinks I am. [username] and [inviteCode] are null until a username was chosen. */
@Serializable
data class MyProfile(
    @SerialName("is_member") val isMember: Boolean,
    val username: String? = null,
    @SerialName("invite_code") val inviteCode: String? = null,
)

/** How far back the daily speed table looks. */
enum class DailyScope { Today, AllTime }

enum class StreakKind { Current, Longest }

/** What a table of a game ranks. */
enum class RankKind {
    /** The shortest time first, then the fewest moves. Won puzzles only. Most games. */
    Time,

    /** The most rounds first, then the shortest time. A series of questions or lights: a series that was lost counts for the rounds it cleared. */
    Rounds,

    /** The fewest guesses first, then the shortest time (the word puzzle). */
    Guesses,

    /** The most points first, then the shortest time (angle sense and the other games that give a score). */
    Points,

    /** The most stars first, then the shortest time (the daily one-line puzzle). */
    Stars,
}

/** What the table of this game ranks. */
fun com.mehmtcan.brainscroll.game.GameKind.rankKind(): RankKind = when (this) {
    com.mehmtcan.brainscroll.game.GameKind.FlashGrid,
    com.mehmtcan.brainscroll.game.GameKind.OddOne,
    com.mehmtcan.brainscroll.game.GameKind.ColorSeq,
    com.mehmtcan.brainscroll.game.GameKind.CubeFold,
    -> RankKind.Rounds
    com.mehmtcan.brainscroll.game.GameKind.AngleSense,
    com.mehmtcan.brainscroll.game.GameKind.DotCount,
    com.mehmtcan.brainscroll.game.GameKind.FillRatio,
    com.mehmtcan.brainscroll.game.GameKind.ExitPath,
    com.mehmtcan.brainscroll.game.GameKind.FindCountry,
    com.mehmtcan.brainscroll.game.GameKind.WhichCountry,
    com.mehmtcan.brainscroll.game.GameKind.FindCapital,
    -> RankKind.Points
    com.mehmtcan.brainscroll.game.GameKind.Word -> RankKind.Guesses
    com.mehmtcan.brainscroll.game.GameKind.Line -> RankKind.Stars
    else -> RankKind.Time
}

/** One line of the daily speed table: fewest guesses first, then the shortest time. */
@Serializable
data class DailyRow(
    val rank: Int,
    val username: String,
    val guesses: Int,
    @SerialName("duration_ms") val durationMs: Long,
    @SerialName("is_me") val isMe: Boolean = false,
)

@Serializable
data class StreakRow(
    val rank: Int,
    val username: String,
    val value: Int,
    @SerialName("is_me") val isMe: Boolean = false,
)

/** The top of a table, and my own line when I am not in the top (null when I am not on the table at all). */
@Serializable
data class Board<R>(val rows: List<R> = emptyList(), val me: R? = null)

@Serializable
data class FriendsState(
    val friends: List<String> = emptyList(),
    val incoming: List<String> = emptyList(),
    val outgoing: List<String> = emptyList(),
)

@Serializable
enum class RequestStatus {
    @SerialName("FRIENDS") Friends,
    @SerialName("REQUESTED") Requested,
}

@Serializable
data class FriendResult(val username: String, val status: RequestStatus)

/** Why a player is reported. The server knows them as CHEAT and USERNAME. */
enum class ReportReason { Cheat, Username }

/** What can go wrong when talking to the leaderboards and friends. */
sealed class SocialException(message: String) : Exception(message) {
    /** No network or no answer in time. */
    class Offline : SocialException("offline")

    /** The server answered with an error, or there is no session yet. */
    class Unavailable : SocialException("unavailable")

    /** Anonymous, or no username yet: friends and a place on the tables need Google or Apple and a username. */
    class NotMember : SocialException("not a member")

    class InvalidUsername : SocialException("invalid username")
    class UsernameNotAllowed : SocialException("username not allowed")
    class UsernameTaken : SocialException("username taken")

    /** No such invite code, player or request. */
    class NotFound : SocialException("not found")

    /** The invite code or the name is my own. */
    class IsSelf : SocialException("that is you")

    /** Five reports were sent in the last 24 hours already. */
    class TooMany : SocialException("too many reports")

    /** The account chose its username less than a day ago: reports wait until it is a day old. */
    class TooNew : SocialException("account too new to report")
}

/**
 * The leaderboards and friends on the server (`supabase/migrations/20261007090000_leaderboards_friends.sql`).
 * Implementations throw [SocialException].
 */
interface SocialApi {
    suspend fun profile(): MyProfile

    /** Takes a username or changes it. Returns the new profile, with the invite code. */
    suspend fun setUsername(name: String): MyProfile

    /**
     * Asks the server to give a member who has no username one made of two words and four digits ("SwiftPanda4821"): a free
     * name that passes the word filter is found there in one call. A member who already has a name keeps it.
     */
    suspend fun assignRandomUsername(): MyProfile

    suspend fun dailyBoard(language: com.mehmtcan.brainscroll.game.wordle.Language, scope: DailyScope, friendsOnly: Boolean): Board<DailyRow>

    /**
     * The table of one game at one [difficulty] (the word puzzle in one [language]). What it ranks depends on the game, see [RankKind]:
     * a row is a [DailyRow] whose `guesses` is the rounds of a series, the guesses of the word puzzle, or else the moves.
     */
    suspend fun gameBoard(
        game: com.mehmtcan.brainscroll.game.GameKind,
        scope: DailyScope,
        friendsOnly: Boolean,
        difficulty: com.mehmtcan.brainscroll.game.Difficulty = com.mehmtcan.brainscroll.game.Difficulty.DEFAULT,
        language: com.mehmtcan.brainscroll.game.wordle.Language? = null,
    ): Board<DailyRow>

    suspend fun streakBoard(kind: StreakKind, friendsOnly: Boolean): Board<StreakRow>

    suspend fun friends(): FriendsState

    /** Becomes friends at once with whoever owns the code. Returns their username. */
    suspend fun addFriendByCode(code: String): String

    suspend fun sendRequest(username: String): FriendResult

    suspend fun respond(username: String, accept: Boolean)

    suspend fun removeFriend(username: String)

    suspend fun cancelRequest(username: String)

    /**
     * Reports a player to support (a mail is sent by the server, see `supabase/functions/report-player`). [context] says where the
     * player was looking ("hanoi, Medium, all time"). Reporting the same player for the same reason again is not an error.
     */
    suspend fun reportPlayer(username: String, reason: ReportReason, context: String?)
}

/** The rules for a username, the same as the server's: 3 to 16 letters, digits or underscores. */
fun isValidUsername(name: String): Boolean =
    name.length in 3..16 && name.all { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it == '_' }
