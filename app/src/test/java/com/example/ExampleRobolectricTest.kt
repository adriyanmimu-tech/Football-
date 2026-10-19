package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.M3uParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Football Live TV", appName)
  }

  @Test
  fun `test m3u parser parses valid playlist correctly`() {
    val testM3u = """
      #EXTM3U
      #EXTINF:-1 tvg-id="test_football" group-title="Football",Premier Football HD
      https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8
    """.trimIndent()

    val channels = M3uParser.parse(testM3u)
    assertEquals(1, channels.size)
    assertEquals("Premier Football HD", channels[0].name)
    assertEquals("Football", channels[0].group)
    assertTrue(channels[0].streamUrl.startsWith("https://"))
  }
}
