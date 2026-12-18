package info.appdev.charting.utils

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertArrayEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransformerPointRangeTest {
    private val viewport = ViewPortHandler().apply {
        matrixTouch.setTranslate(5f, -7f)
    }
    private val transformer = Transformer(viewport).apply {
        valueMatrix.setScale(2f, -3f)
        offsetMatrix.setScale(4f, -2f)
        offsetMatrix.postTranslate(10f, 20f)
    }

    @Test
    fun linearSegmentLeavesSpareCapacityUntouched() {
        checkRange(floatArrayOf(1f, 2f, 3f, 4f), FloatArray(8) { -999f })
    }

    @Test
    fun steppedSegmentTransformsBothLegs() {
        checkRange(floatArrayOf(1f, 2f, 3f, 2f, 3f, 2f, 3f, 4f), FloatArray(16) { -999f })
    }

    @Test
    fun largeBufferPreservesUnusedCoordinatesAcrossDraws() {
        val buffer = FloatArray(32_000) { -999f }
        checkRange(FloatArray(4_000) { it.toFloat() }, buffer)
        checkRange(floatArrayOf(5f, 6f, 7f, 8f), buffer)
    }

    @Test
    fun fullArrayMethodTransformsEveryPoint() {
        val points = floatArrayOf(1f, 2f, 3f, 4f, 5f, 6f)
        transformer.pointValuesToPixel(points)
        assertArrayEquals(floatArrayOf(38f, 46f, 54f, 58f, 70f, 70f), points, 0f)
    }

    private fun checkRange(points: FloatArray, buffer: FloatArray) {
        points.copyInto(buffer)
        val expected = buffer.copyOf()
        val prefix = points.copyOf()
        transformer.pointValuesToPixel(prefix)
        prefix.copyInto(expected)

        transformer.pointValuesToPixel(buffer, points.size / 2)

        assertArrayEquals(expected, buffer, 0f)
    }
}
