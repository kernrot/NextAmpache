package luci.sixsixsix.powerampache2

import luci.sixsixsix.powerampache2.common.Pa2Config
import luci.sixsixsix.powerampache2.domain.common.Constants
import luci.sixsixsix.powerampache2.player.MusicPlaylistManager
import luci.sixsixsix.powerampache2.presentation.models.SongUI
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class MusicPlaylistManagerTest {
    private lateinit var manager: MusicPlaylistManager

    @Before
    @Suppress("DEPRECATION") // the app still sets Constants.config this way
    fun setUp() {
        // Pa2Config has no defaults for these, the values do not matter for the queue
        Constants.config = Pa2Config(
            queueResetOnNewSession = false, dogmazicDemoUser = "", forceLoginDialogsOnAllVersions = false,
            enableTokenLogin = false, dogmazicDemoToken = "", dogmazicDemoUrl = "",
            playlistsUserFetch = false, smartlistsUserFetch = false, playlistsAdminFetch = false,
            smartlistsAdminFetch = false, playlistsServerAllFetch = false, useIncrementalLimitForAlbums = false
        )
        manager = MusicPlaylistManager()
    }

    private fun queueKeys() = manager.currentQueueState.value.map { it.key }

    private fun testSong(id: String) = SongUI.mockSongUI.copy(mediaId = id)

    @Test
    fun firstItemBecomesCurrent() {
        manager.addToCurrentQueue(listOf(testSong("1"), testSong("2")))
        assertEquals(testSong("1").key, manager.currentItemState.value?.key)
    }

    @Test
    fun playNextInsertsAfterTheCurrentItem() {
        manager.addToCurrentQueue(listOf(testSong("1"), testSong("2")))
        manager.addToCurrentQueueNext(testSong("3"))
        assertEquals(listOf(testSong("1").key, testSong("3").key, testSong("2").key), queueKeys())
    }

    @Test
    fun updateTopSongMovesTheItemToTheTop() {
        manager.addToCurrentQueue(listOf(testSong("1"), testSong("2")))
        manager.updateTopSong(testSong("2"))
        assertEquals(listOf(testSong("2").key, testSong("1").key), queueKeys())
        assertEquals(testSong("2").key, manager.currentItemState.value?.key)
    }

    @Test
    fun songPlayNextWhenTheCurrentSongIsNotInTheQueueInsertsAtTheTop() {
        manager.replaceQueuePlaySong(listOf(testSong("1"), testSong("2")), testSong("9"))
        manager.addToCurrentQueueNext(testSong("3"))
        assertEquals(listOf(testSong("3").key, testSong("1").key, testSong("2").key), queueKeys())
    }

    @Test
    fun songAddToQueueTopKeepsOneCopyOfADuplicate() {
        manager.addToCurrentQueue(listOf(testSong("1"), testSong("2")))
        manager.addToCurrentQueueTop(listOf(testSong("1")))
        assertEquals(listOf(testSong("1").key, testSong("2").key), queueKeys())
    }

    @Test
    fun replacingTheQueueWithDuplicatesKeepsOneCopy() {
        manager.replaceCurrentQueue(listOf(testSong("1"), testSong("1"), testSong("2")))
        assertEquals(listOf(testSong("1").key, testSong("2").key), queueKeys())
    }

    @Test
    fun replaceQueuePlaySongKeepsOneCopyOfADuplicate() {
        manager.replaceQueuePlaySong(listOf(testSong("1"), testSong("1")), testSong("1"))
        assertEquals(listOf(testSong("1").key), queueKeys())
        assertEquals(testSong("1").key, manager.currentItemState.value?.key)
    }
}
