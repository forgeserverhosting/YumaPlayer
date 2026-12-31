/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * ArchiveTune (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package re.muwmix.yuma.innertube.pages

import org.junit.Assert.assertEquals
import org.junit.Test

class SearchPageThumbnailFallbackTest {
    @Test
    fun fallbackUsesTheYouTubeVideoThumbnailEndpoint() {
        assertEquals(
            "https://i.ytimg.com/vi/abc123/hqdefault.jpg",
            youtubeSongThumbnailFallback("abc123"),
        )
    }
}
