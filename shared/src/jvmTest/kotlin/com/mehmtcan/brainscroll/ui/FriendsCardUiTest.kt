package com.mehmtcan.brainscroll.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import com.mehmtcan.brainscroll.account.AccountState
import com.mehmtcan.brainscroll.account.FakeAccountService
import com.mehmtcan.brainscroll.social.FakeSocialApi
import com.mehmtcan.brainscroll.social.FriendsState
import com.mehmtcan.brainscroll.ui.share.TextSharer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The friends card on the profile tab (empty, with friends, for a guest) and the native share menu behind its buttons. */
@OptIn(ExperimentalTestApi::class)
class FriendsCardUiTest {

    private val google = AccountState.SignedIn("user-1", AccountState.SignedIn.Kind.Google, "a@b.c")

    private fun cloud(member: Boolean = true, username: String? = "carol", configure: FakeSocialApi.() -> Unit = {}) = TestCloud(
        account = FakeAccountService(if (member) google else AccountState.SignedIn("anon", AccountState.SignedIn.Kind.Anonymous, null)),
        social = FakeSocialApi(member = member, username = username).apply(configure),
    )

    private fun androidx.compose.ui.test.ComposeUiTest.has(tag: String) = onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    /** The card, with its whole body above the tab bar (the bar is about 72 dp): it is seen without scrolling. */
    private fun androidx.compose.ui.test.ComposeUiTest.assertCardWithoutScrolling(tag: String = "friendsCard") {
        val rootHeight = onRoot().fetchSemanticsNode().boundsInRoot.height
        val card = onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
        assertTrue(card.top >= 0f && card.bottom <= rootHeight - 72f, "the card ends at ${card.bottom} of $rootHeight")
    }

    /** The friends card sits under the badges on purpose (the bar cuts it, which says the page goes on): scroll it into view. */
    private fun androidx.compose.ui.test.ComposeUiTest.scrollToCard() {
        onNodeWithTag("friendsCard").performScrollTo()
        waitForIdle()
    }

    /** After the scroll the whole card is on the screen. */
    private fun androidx.compose.ui.test.ComposeUiTest.assertCardOnScreen() {
        val rootHeight = onRoot().fetchSemanticsNode().boundsInRoot.height
        val card = onNodeWithTag("friendsCard").fetchSemanticsNode().boundsInRoot
        assertTrue(card.top >= 0f && card.bottom <= rootHeight, "the card is at ${card.top}..${card.bottom} of $rootHeight")
    }

    private fun androidx.compose.ui.test.ComposeUiTest.openProfile() {
        openTab("Profil", "Profile")
        waitForIdle()
    }

    @Test
    fun withNoFriendsTheCardInvitesAndOpensTheShareMenuWithTheCodeAndTheLink() = runComposeUiTest {
        val shared = mutableListOf<String>()
        start(cloud { friendsState = FriendsState() }, screen = 360 to 640, share = TextSharer { shared += it })
        openProfile()
        waitUntil(timeoutMillis = 5_000) { has("friendsAddByName") }
        scrollToCard()
        snap("930_friends_card_empty")
        assertCardOnScreen()
        assertTrue(hasAnyText("Arkadaşını davet et", "Invite a friend"))
        assertTrue(hasAnyText("Kullanıcı adıyla ekle", "Add by username"))

        onNodeWithTag("friendsInvite").performClick()
        waitForIdle()
        assertEquals(1, shared.size, "the share menu opened once")
        assertTrue("ABCD2345" in shared.single() && "code=ABCD2345" in shared.single(), "the message has the code and the link: ${shared.single()}")
    }

    @Test
    fun withFriendsTheCardShowsTheirAvatarsAndAPlusButtonThatShares() = runComposeUiTest {
        val shared = mutableListOf<String>()
        val cloud = cloud { friendsState = FriendsState(friends = listOf("bob", "dora", "erin", "finn", "gina", "hugo")) }
        start(cloud, screen = 360 to 640, share = TextSharer { shared += it })
        openProfile()
        waitUntil(timeoutMillis = 5_000) { has("friendsStrip") }
        scrollToCard()
        snap("931_friends_card_full")
        assertCardOnScreen()
        assertTrue(hasAnyText("+2"), "four avatars and the rest as +N")
        assertTrue(!has("friendsInvite"), "no big invite button once there are friends")

        onNodeWithTag("friendsAdd").performClick()
        waitForIdle()
        assertEquals(1, shared.size)

        // The card as a whole opens the friends page.
        onNodeWithTag("friendsCard").performClick()
        waitUntil(timeoutMillis = 5_000) { hasAnyText("ABCD2345") }
    }

    @Test
    fun waitingRequestsShowTheirNumberOnTheCard() = runComposeUiTest {
        start(cloud { friendsState = FriendsState(incoming = listOf("dora", "erin")) }, screen = 360 to 640)
        openProfile()
        waitUntil(timeoutMillis = 5_000) { has("friendsRequests") }
        scrollToCard()
        assertTrue(hasAnyText("Bekleyen istek: 2", "Requests waiting: 2"))
        assertCardOnScreen()
    }

    @Test
    fun withoutAShareMenuTheInviteButtonOpensTheFriendsPageWhichHasTheCopyButtons() = runComposeUiTest {
        start(cloud { friendsState = FriendsState() }, share = null)
        openProfile()
        waitUntil(timeoutMillis = 5_000) { has("friendsInvite") }
        onNodeWithTag("friendsInvite").performClick()
        waitUntil(timeoutMillis = 5_000) { hasAnyText("ABCD2345") }
        assertTrue(has("copyInvite"))
        assertTrue(!has("shareInvite"), "no share button where the device has no share menu")
    }

    @Test
    fun theFriendsPageHasAShareButtonNextToTheCopyButtons() = runComposeUiTest {
        val shared = mutableListOf<String>()
        start(cloud { friendsState = FriendsState() }, share = TextSharer { shared += it })
        openFriendsPage()
        waitUntil(timeoutMillis = 5_000) { has("shareInvite") }
        snap("932_friends_page_share")
        onNodeWithTag("shareInvite").performClick()
        assertEquals(1, shared.size)
        assertTrue("ABCD2345" in shared.single())
        assertTrue(has("copyInvite") && has("copyCode"), "copying stays")
    }

    @Test
    fun aGuestHasOneCardForSigningInAndNoFriendsCard() = runComposeUiTest {
        start(cloud(member = false, username = null), screen = 360 to 640)
        openProfile()
        waitUntil(timeoutMillis = 5_000) { has("signInCard") }
        snap("933_friends_card_guest")
        assertTrue(!has("friendsCard"), "the sign-in card carries the friends invitation")
        assertTrue(hasAnyText("Oyunlarını yedekle, arkadaşlarınla oyna", "Back up your games and play with friends"))
        assertCardWithoutScrolling("signInCard")
    }

    @Test
    fun largeTextAndTheSmallestScreenStillShowTheEmptyCardsButtons() = runComposeUiTest {
        start(cloud { friendsState = FriendsState() }, screen = 360 to 640, fontScale = 1.6f)
        openProfile()
        waitUntil(timeoutMillis = 5_000) { has("friendsInvite") }
        snap("934_friends_card_large_text")
        // With big text the card can be longer than the room above the bar: it may scroll, but must exist and be tappable.
        onNodeWithTag("friendsInvite").fetchSemanticsNode()
    }
}
