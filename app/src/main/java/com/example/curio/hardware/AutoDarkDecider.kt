package com.example.curio.hardware

/**
 * Dark below [darkBelowLux], light above [lightAboveLux], unchanged in between.
 * A change happens only after the light stays past the threshold for [holdMs],
 * so a hand passing over the sensor does not flip the theme.
 */
class AutoDarkDecider(
    private val darkBelowLux: Float = 10f,
    private val lightAboveLux: Float = 50f,
    private val holdMs: Long = 3_000L,
    initialDark: Boolean = false,
) {
    var isDark: Boolean = initialDark
        private set
    private var pendingSince: Long? = null

    fun update(lux: Float, timeMs: Long): Boolean {
        val wantsChange = if (isDark) lux > lightAboveLux else lux < darkBelowLux
        if (!wantsChange) {
            pendingSince = null
            return isDark
        }
        val since = pendingSince ?: timeMs.also { pendingSince = it }
        if (timeMs - since >= holdMs) {
            isDark = !isDark
            pendingSince = null
        }
        return isDark
    }
}
