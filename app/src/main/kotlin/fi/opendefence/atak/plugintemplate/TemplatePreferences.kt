package fi.opendefence.atak.plugintemplate

import android.content.Context
import com.atakmap.android.preference.PluginPreferenceFragment
import com.atakmap.android.util.PdfHelper
import com.atakmap.coremap.filesystem.FileSystemUtils
import fi.opendefence.atak.plugintemplate.core.PaneWidth
import java.lang.ref.WeakReference

/**
 * The plugin's page in ATAK's Settings > Tool Preferences: the pane's width and a row that opens the user manual.
 * Android recreates a fragment through its no-argument constructor, so the plugin's context is set once in [remember]
 * and held weakly; the plugin keeps it alive while it is loaded.
 *
 * The page's own PreferenceManager writes under the plugin's package, which ATAK's process cannot create, so no row
 * persists itself: each choice is written into [Prefs] here, and read back through `:core`'s checks.
 */
class TemplatePreferences : PluginPreferenceFragment(context(), R.xml.preferences) {
    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION") // ATAK's Tool Preferences host android.preference fragments
    override fun onResume() {
        super.onResume()
        bindWidth()
        bindManual()
    }

    // A dialog text set as a resource in the XML shows as its number in ATAK's dialog (ATAK-NOTES.md), so the list
    // is filled here.
    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION") // as onResume
    private fun bindWidth() {
        val c = context()
        val names = listOf(c.getString(R.string.pane_width_half), c.getString(R.string.pane_width_full))
        val values = PaneWidth.entries.map { it.name }
        val chosen = PaneWidth.of(Prefs.get().getString(PaneWidth.KEY, null))
        (findPreference(PaneWidth.KEY) as? android.preference.ListPreference)?.apply {
            isPersistent = false
            dialogTitle = c.getString(R.string.pane_width)
            entries = names.toTypedArray()
            entryValues = values.toTypedArray()
            value = chosen.name
            summary = names[chosen.ordinal]
            onPreferenceChangeListener =
                object : android.preference.Preference.OnPreferenceChangeListener {
                    override fun onPreferenceChange(
                        preference: android.preference.Preference,
                        newValue: Any?,
                    ): Boolean {
                        val width = PaneWidth.of(newValue as? String)
                        Prefs
                            .get()
                            .edit()
                            .putString(PaneWidth.KEY, width.name)
                            .apply()
                        preference.summary = names[width.ordinal]
                        return true
                    }
                }
        }
    }

    /**
     * The user manual row: ATAK's PdfHelper copies the PDF from the plugin's assets under ATAK's tools folder and opens
     * it in the device's PDF viewer. Only TPP builds carry the PDF (README, Release), so elsewhere the row says so.
     */
    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION") // as onResume
    private fun bindManual() {
        val row = findPreference(MANUAL) ?: return
        val c = context()
        if (c.assets.list("")?.contains(MANUAL_ASSET) != true) {
            row.summary = c.getString(R.string.prefs_manual_missing)
            row.isEnabled = false
            return
        }
        row.onPreferenceClickListener =
            object : android.preference.Preference.OnPreferenceClickListener {
                override fun onPreferenceClick(row: android.preference.Preference): Boolean {
                    // Dialogs and viewers open on the settings page's own window, not the map's (ATAK-NOTES.md).
                    val host = activity ?: return true
                    PdfHelper.extractAndShow(c, host, MANUAL_ASSET, FileSystemUtils.getItem(MANUAL_FILE).path, true)
                    return true
                }
            }
    }

    companion object {
        const val KEY = "fi.opendefence.atak.plugintemplate.preferences"
        private const val MANUAL = "user_manual"
        private const val MANUAL_ASSET = "usermanual.pdf"
        private const val MANUAL_FILE = "tools/plugintemplate/usermanual.pdf"

        private var plugin = WeakReference<Context>(null)

        fun remember(context: Context) {
            plugin = WeakReference(context)
        }

        internal fun context(): Context = checkNotNull(plugin.get()) { "the plugin is not loaded" }
    }
}
