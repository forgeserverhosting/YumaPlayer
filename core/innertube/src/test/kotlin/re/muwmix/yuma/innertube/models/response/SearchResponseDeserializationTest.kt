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
    fun regularSearchResponseCanOmitContinuationContents() {
        val response =
            json.decodeFromString<SearchResponse>(
                """
                {
                  "contents": {
                    "tabbedSearchResultsRenderer": {
                      "tabs": [
                        {
                          "tabRenderer": {
                            "title": "Songs",
                            "content": null,
                            "endpoint": null
                          }
                        }
                      ]
                    }
                  }
                }
                """.trimIndent(),
            )

        assertNotNull(response.contents)
        assertNull(response.continuationContents)
    }

    @Test
    fun continuationResponseCanOmitRegularContents() {
        val response =
            json.decodeFromString<SearchResponse>(
                """
                {
                  "continuationContents": {
                    "musicShelfContinuation": {
                      "contents": [],
                      "continuations": null
                    }
                  }
                }
                """.trimIndent(),
            )

        assertNull(response.contents)
        assertNotNull(response.continuationContents)
    }
}
