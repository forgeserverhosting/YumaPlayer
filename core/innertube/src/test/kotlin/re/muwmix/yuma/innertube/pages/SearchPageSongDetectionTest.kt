/*
 * YumaPlayer (2026) | Original work by MuwMix / GPL-3.0 License
 */

package re.muwmix.yuma.innertube.pages

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import re.muwmix.yuma.innertube.models.BrowseEndpoint
import re.muwmix.yuma.innertube.models.MusicResponsiveListItemRenderer
import re.muwmix.yuma.innertube.models.Menu
import re.muwmix.yuma.innertube.models.NavigationEndpoint
import re.muwmix.yuma.innertube.models.Runs
import re.muwmix.yuma.innertube.models.Run
import re.muwmix.yuma.innertube.models.SongItem
import re.muwmix.yuma.innertube.models.WatchEndpoint

class SearchPageSongDetectionTest {
    private fun renderer(
        navigationEndpoint: NavigationEndpoint?,
        playlistItemData: MusicResponsiveListItemRenderer.PlaylistItemData? = null,
        overlay: MusicResponsiveListItemRenderer.Overlay? = null,
    ) = MusicResponsiveListItemRenderer(
        badges = null,
        fixedColumns = null,
        flexColumns =
            listOf(
                MusicResponsiveListItemRenderer.FlexColumn(
                    MusicResponsiveListItemRenderer.FlexColumn.MusicResponsiveListItemFlexColumnRenderer(
                        text = Runs(runs = listOf(Run(text = "Test Track", navigationEndpoint = null))),
                    ),
                ),
            ),
        thumbnail = null,
        menu = null,
        playlistItemData = playlistItemData,
        overlay = overlay,
        navigationEndpoint = navigationEndpoint,
    )

    private fun browseNavigation() =
        NavigationEndpoint(browseEndpoint = BrowseEndpoint(browseId = "MPREtestAlbum"))

    @Test
    fun animatedThumbnailBackupProvidesTheSearchSongArtwork() {
        val row =
            Json.decodeFromString<MusicResponsiveListItemRenderer>(
                """
                {
                  "flexColumns": [
                    {
                      "musicResponsiveListItemFlexColumnRenderer": {
                        "text": {
                          "runs": [
                            {
                              "text": "Animated Track"
                            }
                          ]
                        }
                      }
                    }
                  ],
                  "playlistItemData": {
                    "videoId": "animated-video-id"
                  },
                  "thumbnail": {
                    "musicAnimatedThumbnailRenderer": {
                      "backupRenderer": {
                        "thumbnail": {
                          "thumbnails": [
                            {
                              "url": "https://i.ytimg.com/vi/animated-video-id/hq720.jpg"
                            }
                          ]
                        }
                      }
                    }
                  }
                }
                """.trimIndent(),
            )

        val song = SearchPage.toYTItem(row) as? SongItem

        assertEquals(
            "https://i.ytimg.com/vi/animated-video-id/hq720.jpg",
            song?.thumbnail,
        )
    }

    @Test
    fun partialAnimatedThumbnailAndOverlayWrappersCanDecode() {
        val row =
            Json.decodeFromString<MusicResponsiveListItemRenderer>(
                """
                {
                  "flexColumns": [
                    {
                      "musicResponsiveListItemFlexColumnRenderer": {
                        "text": {
                          "runs": [
                            {
                              "text": "Partial Wrapper Track"
                            }
                          ]
                        }
                      }
                    }
                  ],
                  "playlistItemData": {
                    "videoId": "partial-wrapper-video"
                  },
                  "thumbnail": {
                    "musicAnimatedThumbnailRenderer": {}
                  },
                  "overlay": {}
                }
                """.trimIndent(),
            )

        val song = SearchPage.toYTItem(row) as? SongItem

        assertTrue(row.isSong)
        assertEquals("partial-wrapper-video", song?.id)
        assertEquals(
            "https://i.ytimg.com/vi/partial-wrapper-video/hqdefault.jpg",
            song?.thumbnail,
        )
    }

    @Test
    fun menuEntriesCanOmitUnselectedRendererVariants() {
        val menu =
            Json.decodeFromString<Menu>(
                """
                {
                  "menuRenderer": {
                    "items": [
                      {
                        "menuNavigationItemRenderer": {
                          "text": { "runs": [] },
                          "icon": { "iconType": "MORE" },
                          "navigationEndpoint": {}
                        }
                      }
                    ],
                    "topLevelButtons": [{}]
                  }
                }
                """.trimIndent(),
            )

        val item = menu.menuRenderer.items?.singleOrNull()

        assertNull(item?.menuServiceItemRenderer)
        assertNull(item?.toggleMenuServiceItemRenderer)
        assertNull(menu.menuRenderer.topLevelButtons?.singleOrNull()?.buttonRenderer)
    }

    @Test
    fun playlistSetVideoIdFallsBackToTheWatchEndpoint() {
        val endpoint =
            NavigationEndpoint(
                watchEndpoint =
                    WatchEndpoint(
                        videoId = "endpoint-video-id",
                        playlistSetVideoId = "endpoint-set-video-id",
                    ),
            )
        val row = renderer(navigationEndpoint = endpoint)

        val song = SearchPage.toYTItem(row) as? SongItem

        assertEquals("endpoint-video-id", song?.id)
        assertEquals("endpoint-set-video-id", song?.setVideoId)
    }

    @Test
    fun blankPlaylistItemSetVideoIdFallsBackToTheWatchEndpoint() {
        val endpoint =
            NavigationEndpoint(
                watchEndpoint =
                    WatchEndpoint(
                        videoId = "endpoint-video-id",
                        playlistSetVideoId = "endpoint-set-video-id",
                    ),
            )
        val row =
            renderer(
                navigationEndpoint = endpoint,
                playlistItemData =
                    MusicResponsiveListItemRenderer.PlaylistItemData(
                        playlistSetVideoId = "",
                        videoId = "playlist-item-video-id",
                    ),
            )

        val song = SearchPage.toYTItem(row) as? SongItem

        assertEquals("playlist-item-video-id", song?.id)
        assertEquals("endpoint-set-video-id", song?.setVideoId)
    }

    @Test
    fun playlistRowsAlsoFallBackWhenPlaylistItemSetVideoIdIsBlank() {
        val row =
            Json.decodeFromString<MusicResponsiveListItemRenderer>(
                """
                {
                  "flexColumns": [
                    {
                      "musicResponsiveListItemFlexColumnRenderer": {
                        "text": {
                          "runs": [
                            {
                              "text": "Playlist Track"
                            }
                          ]
                        }
                      }
                    }
                  ],
                  "navigationEndpoint": {
                    "watchEndpoint": {
                      "videoId": "endpoint-video-id",
                      "playlistSetVideoId": "endpoint-set-video-id"
                    }
                  },
                  "playlistItemData": {
                    "videoId": "playlist-item-video-id",
                    "playlistSetVideoId": ""
                  },
                  "thumbnail": {
                    "musicThumbnailRenderer": {
                      "thumbnail": {
                        "thumbnails": [
                          {
                            "url": "https://i.ytimg.com/vi/playlist-item-video-id/hqdefault.jpg"
                          }
                        ]
                      }
                    }
                  }
                }
                """.trimIndent(),
            )

        val song = PlaylistPage.fromMusicResponsiveListItemRenderer(row)

        assertEquals("playlist-item-video-id", song?.id)
        assertEquals("endpoint-set-video-id", song?.setVideoId)
    }

    @Test
    fun thumbnailDimensionsCanBeOmittedFromSearchRows() {
        val row =
            Json.decodeFromString<MusicResponsiveListItemRenderer>(
                """
                {
                  "flexColumns": [
                    {
                      "musicResponsiveListItemFlexColumnRenderer": {
                        "text": {
                          "runs": [
                            {
                              "text": "Thumbnail Track"
                            }
                          ]
                        }
                      }
                    }
                  ],
                  "playlistItemData": {
                    "videoId": "thumbnail-video-id"
                  },
                  "thumbnail": {
                    "musicThumbnailRenderer": {
                      "thumbnail": {
                        "thumbnails": [
                          {
                            "url": "https://i.ytimg.com/vi/thumbnail-video-id/hqdefault.jpg"
                          }
                        ]
                      }
                    }
                  }
                }
                """.trimIndent(),
            )

        val song = SearchPage.toYTItem(row) as? SongItem

        assertEquals(
            "https://i.ytimg.com/vi/thumbnail-video-id/hqdefault.jpg",
            song?.thumbnail,
        )
    }

    @Test
    fun fixedColumnDurationIsUsedWhenMetadataColumnsOmitIt() {
        val row =
            renderer(
                navigationEndpoint = null,
                playlistItemData =
                    MusicResponsiveListItemRenderer.PlaylistItemData(
                        playlistSetVideoId = null,
                        videoId = "fixed-duration-video",
                    ),
            ).copy(
                fixedColumns =
                    listOf(
                        MusicResponsiveListItemRenderer.FlexColumn(
                            MusicResponsiveListItemRenderer.FlexColumn.MusicResponsiveListItemFlexColumnRenderer(
                                text = Runs(runs = listOf(Run(text = "3:21", navigationEndpoint = null))),
                            ),
                        ),
                    ),
            )

        val song = SearchPage.toYTItem(row) as? SongItem

        assertEquals(201, song?.duration)
    }

    @Test
    fun sparseSearchRowCanOmitOptionalFieldsAndStillDecodeAsSong() {
        val row =
            Json.decodeFromString<MusicResponsiveListItemRenderer>(
                """
                {
                  "flexColumns": [
                    {
                      "musicResponsiveListItemFlexColumnRenderer": {
                        "text": {
                          "runs": [
                            {
                              "text": "Sparse Track"
                            }
                          ]
                        }
                      }
                    },
                    {
                      "musicResponsiveListItemFlexColumnRenderer": {
                        "text": {}
                      }
                    },
                    {
                      "musicResponsiveListItemFlexColumnRenderer": {}
                    }
                  ],
                  "playlistItemData": {
                    "videoId": "sparse-video-id"
                  },
                  "thumbnail": {
                    "musicThumbnailRenderer": {
                      "thumbnail": {}
                    }
                  },
                  "badges": [{}],
                  "menu": {}
                }
                """.trimIndent(),
            )

        val song = SearchPage.toYTItem(row) as? SongItem

        assertTrue(row.isSong)
        assertEquals("sparse-video-id", song?.id)
        assertEquals("Sparse Track", song?.title)
        assertEquals(
            "https://i.ytimg.com/vi/sparse-video-id/hqdefault.jpg",
            song?.thumbnail,
        )
    }

    @Test
    fun playlistVideoIdKeepsSongWhenRowNavigationPointsToAlbum() {
        val row =
            renderer(
                navigationEndpoint = browseNavigation(),
                playlistItemData =
                    MusicResponsiveListItemRenderer.PlaylistItemData(
                        playlistSetVideoId = "playlist-set-video-id",
                        videoId = "playlist-video-id",
                    ),
            )

        val song = SearchPage.toYTItem(row) as? SongItem

        assertTrue(row.isSong)
        assertEquals("playlist-video-id", song?.id)
        assertEquals("Test Track", song?.title)
        assertEquals("playlist-set-video-id", song?.setVideoId)
        assertEquals(
            "https://i.ytimg.com/vi/playlist-video-id/hqdefault.jpg",
            song?.thumbnail,
        )
    }

    @Test
    fun overlayVideoIdKeepsSongWhenRowNavigationPointsElsewhere() {
        val overlayEndpoint = NavigationEndpoint(watchEndpoint = WatchEndpoint(videoId = "overlay-video-id"))
        val overlay =
            MusicResponsiveListItemRenderer.Overlay(
                MusicResponsiveListItemRenderer.Overlay.MusicItemThumbnailOverlayRenderer(
                    MusicResponsiveListItemRenderer.Overlay.MusicItemThumbnailOverlayRenderer.Content(
                        MusicResponsiveListItemRenderer.Overlay.MusicItemThumbnailOverlayRenderer.Content.MusicPlayButtonRenderer(
                            playNavigationEndpoint = overlayEndpoint,
                        ),
                    ),
                ),
            )
        val row = renderer(navigationEndpoint = browseNavigation(), overlay = overlay)

        val song = SearchPage.toYTItem(row) as? SongItem

        assertTrue(row.isSong)
        assertEquals("overlay-video-id", song?.id)
        assertEquals(
            "https://i.ytimg.com/vi/overlay-video-id/hqdefault.jpg",
            song?.thumbnail,
        )
    }

    @Test
    fun browseOnlyRowIsNotClassifiedAsSong() {
        val row = renderer(navigationEndpoint = browseNavigation())

        assertFalse(row.isSong)
        assertNull(SearchPage.toYTItem(row))
    }

    @Test
    fun blankPlaylistItemVideoIdFallsBackToTheWatchEndpoint() {
        val endpoint = NavigationEndpoint(watchEndpoint = WatchEndpoint(videoId = "endpoint-video-id"))
        val row =
            renderer(
                navigationEndpoint = endpoint,
                playlistItemData =
                    MusicResponsiveListItemRenderer.PlaylistItemData(
                        playlistSetVideoId = null,
                        videoId = " ",
                    ),
            )

        val song = SearchPage.toYTItem(row) as? SongItem

        assertEquals("endpoint-video-id", song?.id)
        assertEquals(
            "https://i.ytimg.com/vi/endpoint-video-id/hqdefault.jpg",
            song?.thumbnail,
        )
    }

    @Test
    fun playlistRowsFallBackWhenPlaylistItemVideoIdIsBlank() {
        val row =
            Json.decodeFromString<MusicResponsiveListItemRenderer>(
                """
                {
                  "flexColumns": [
                    {
                      "musicResponsiveListItemFlexColumnRenderer": {
                        "text": {
                          "runs": [
                            {
                              "text": "Playlist Track"
                            }
                          ]
                        }
                      }
                    }
                  ],
                  "navigationEndpoint": {
                    "watchEndpoint": {
                      "videoId": "endpoint-video-id"
                    }
                  },
                  "playlistItemData": {
                    "videoId": ""
                  },
                  "thumbnail": {
                    "musicThumbnailRenderer": {
                      "thumbnail": {
                        "thumbnails": [
                          {
                            "url": "https://i.ytimg.com/vi/endpoint-video-id/hqdefault.jpg"
                          }
                        ]
                      }
                    }
                  }
                }
                """.trimIndent(),
            )

        val song = PlaylistPage.fromMusicResponsiveListItemRenderer(row)

        assertEquals("endpoint-video-id", song?.id)
    }

}
