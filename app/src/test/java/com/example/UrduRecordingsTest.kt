package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.EducationalContent
import java.util.Locale
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class UrduRecordingsTest {
    @Test
    fun `every urdu letter has a bundled recording`() {
        val assets = ApplicationProvider.getApplicationContext<Context>().assets
        EducationalContent.urduAlphabet.forEach { item ->
            val path = "audio/ur_letter_%02d.mp3".format(Locale.US, item.index)
            assertTrue("$path missing", assets.openFd(path).use { it.length > 0 })
        }
    }
}
