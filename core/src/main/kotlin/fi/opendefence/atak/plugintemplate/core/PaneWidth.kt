package fi.opendefence.atak.plugintemplate.core

/**
 * How wide the pane opens, as chosen on the plugin's page in ATAK's Settings. A stored value is only trusted
 * through [of], so a missing, stale or edited one opens the pane at its default width.
 */
enum class PaneWidth(
    val ratio: Double,
) {
    HALF(0.5),
    FULL(1.0),
    ;

    companion object {
        /** The setting's key in the plugin's own preferences file. */
        const val KEY = "pane_width"

        val DEFAULT = HALF

        fun of(value: String?): PaneWidth = entries.firstOrNull { it.name == value } ?: DEFAULT
    }
}
