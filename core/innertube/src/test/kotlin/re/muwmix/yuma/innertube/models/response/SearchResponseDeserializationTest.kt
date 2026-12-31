/*
 * YumaPlayer (2026) | Original work by MuwMix / GPL-3.0 License
 */

package re.muwmix.yuma.innertube.models.response

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SearchResponseDeserializationTest {
    private val json = Json

    @Test
    fun regularSearchResponseCanOmitContinuationAndOptionalTabFields() {
        val response =
            json.decodeFromString<SearchResponse>(
                """
                {
                  "contents": {
                    "tabbedSearchResultsRenderer": {
                      "tabs": [
                        {
                          "tabRenderer": {
                            "title": "Songs"
                          }
                        }
                      ]
                    }
                  }
                }
                """.trimIndent(),
            )

        assertNotNull(response.contents)
        assertNotNull(response.contents?.tabbedSearchResultsRenderer)
        assertNull(response.continuationContents)
        assertNull(response.contents?.tabbedSearchResultsRenderer?.tabs?.firstOrNull()?.tabRenderer?.content)
        assertNull(response.contents?.tabbedSearchResultsRenderer?.tabs?.firstOrNull()?.tabRenderer?.endpoint)
    }

    @Test
    fun continuationResponseCanOmitRegularContentsAndFinalPageContinuationList() {
        val response =
            json.decodeFromString<SearchResponse>(
                """
                {
                  "continuationContents": {
                    "musicShelfContinuation": {
                      "contents": []
                    }
                  }
                }
                """.trimIndent(),
            )

        assertNull(response.contents)
        assertNotNull(response.continuationContents)
        assertNull(response.continuationContents?.musicShelfContinuation?.continuations)
    }
}
