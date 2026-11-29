package com.robin.claudeusage.widgets

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.FrameLayout
import androidx.test.core.app.ApplicationProvider
import com.robin.claudeusage.data.AccountTag
import com.robin.claudeusage.data.SummaryFilter
import com.robin.claudeusage.widgets.WidgetFixtures.CHATGPT
import com.robin.claudeusage.widgets.WidgetFixtures.PRODUCT
import com.robin.claudeusage.widgets.WidgetFixtures.TEAMS
import com.robin.claudeusage.widgets.WidgetFixtures.pro
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * CCRM-123 (Widget Group Filter): the Strip faces of wireframe 2026-11-29 §3b — All, Work and an emptied Work, on 4×1
 * and 4×2, light and dark — drawn through the launcher's own path (render → apply → draw). With SHOT_DIR set they are
 * written there as `strip-<bucket>-<group>-<theme>.png` (the build's captures,
 * `design/research/2026-11-29-ccrm123/android/`).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-420dpi")
class StripGroupCaptureTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private val accounts = listOf(pro(), TEAMS.copy(tag = AccountTag.WORK), CHATGPT, PRODUCT.copy(tag = AccountTag.WORK))
    private val personalOnly = listOf(pro(), CHATGPT)

    private fun draw(bucket: Bucket, state: FaceState): Bitmap {
        val d = context.resources.displayMetrics.density
        val w = (bucket.frame.widthDp * d).toInt()
        val h = (bucket.frame.heightDp * d).toInt()
        val v = WidgetFace.render(context, Face.STRIP, bucket, state).apply(context, FrameLayout(context))
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        v.layout(0, 0, w, h)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(bmp))
        return bmp
    }

    /** CCBG-110 (Glyph In The Corner): the dense 4×1 Work Strip (four cells and "+N") at 250 dp, the glyph clear of cell one. */
    @Test
    fun theDenseWorkStrip_drawsWithTheGlyphClear() {
        val many = (1..6).map { pro().copy(key = "w$it", label = "W$it", tag = AccountTag.WORK) }
        val dir = System.getenv("SHOT_DIR")?.let { File(it).apply { mkdirs() } }
        val frame = Frame(Bucket.STRIP_4X1, 250f, 84f)
        val d = context.resources.displayMetrics.density
        val state = FaceStates.of(WidgetFixtures.input(Face.STRIP, many, null, dark = true).copy(group = SummaryFilter.WORK))
        val w = (frame.widthDp * d).toInt()
        val h = (frame.heightDp * d).toInt()
        val v = WidgetFace.render(context, Face.STRIP, frame, state).apply(context, FrameLayout(context))
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        v.layout(0, 0, w, h)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(bmp))
        val colours = (0 until bmp.width step 5).flatMap { x -> (0 until bmp.height step 5).map { y -> bmp.getPixel(x, y) } }.toSet()
        assertTrue("dense drew something", colours.size > 2)
        dir?.let { File(it, "strip-4x1-work-dense-dark.png").outputStream().use { o -> bmp.compress(Bitmap.CompressFormat.PNG, 100, o) } }
    }

    @Test
    fun theFaces_drawAndAreNotBlank() {
        val dir = System.getenv("SHOT_DIR")?.let { File(it).apply { mkdirs() } }
        for (bucket in Bucket.of(Face.STRIP)) for (dark in listOf(false, true)) {
            val cases = listOf(
                "all" to (accounts to SummaryFilter.ALL),
                "work" to (accounts to SummaryFilter.WORK),
                "work-empty" to (personalOnly to SummaryFilter.WORK),
            )
            for ((name, c) in cases) {
                val state = FaceStates.of(WidgetFixtures.input(Face.STRIP, c.first, null, dark = dark).copy(group = c.second))
                val bmp = draw(bucket, state)
                val colours = (0 until bmp.width step 7).flatMap { x -> (0 until bmp.height step 7).map { y -> bmp.getPixel(x, y) } }.toSet()
                assertTrue("$bucket $name dark=$dark drew something", colours.size > 2)
                dir?.let { d ->
                    val b = if (bucket == Bucket.STRIP_4X2) "4x2" else "4x1"
                    File(d, "strip-$b-$name-${if (dark) "dark" else "light"}.png").outputStream().use {
                        bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
                    }
                }
            }
        }
    }
}
