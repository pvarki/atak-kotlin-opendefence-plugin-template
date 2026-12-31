package fi.opendefence.atak.plugintemplate

import android.content.Context
import android.graphics.drawable.Drawable
import android.view.View
import com.atak.plugins.impl.PluginContextProvider
import com.atak.plugins.impl.PluginLayoutInflater
import com.atakmap.app.SettingsActivity
import com.atakmap.app.preferences.ToolsPreferenceFragment
import fi.opendefence.atak.plugintemplate.core.PaneWidth
import fi.opendefence.atak.plugintemplate.core.PluginLog
import gov.tak.api.commons.graphics.Bitmap
import gov.tak.api.plugin.IPlugin
import gov.tak.api.plugin.IServiceController
import gov.tak.api.ui.IHostUIService
import gov.tak.api.ui.Pane
import gov.tak.api.ui.PaneBuilder
import gov.tak.api.ui.ToolbarItem
import gov.tak.api.ui.ToolbarItemAdapter
import gov.tak.platform.marshal.MarshalManager

/**
 * The plugin's composition root. ATAK creates it from assets/plugin.xml;
 * whatever onStart registers, onStop unregisters.
 */
class TemplatePlugin(
    services: IServiceController,
) : IPlugin {
    // Every plugin string, layout and page comes through this context, in the phone's language (PhoneLanguage).
    private val context: Context =
        PhoneLanguage
            .of(requireNotNull(services.getService(PluginContextProvider::class.java)).pluginContext)
            .apply { setTheme(R.style.PluginTheme) }
    private val ui: IHostUIService? = services.getService(IHostUIService::class.java)
    private val log = PluginLog(TAG)
    private var pane: Pane? = null
    private var paneWidth: PaneWidth? = null

    private val toolbarItem =
        ToolbarItem
            .Builder(
                context.getString(R.string.app_name),
                MarshalManager.marshal(context.getDrawable(R.drawable.ic_plugin), Drawable::class.java, Bitmap::class.java),
            ).setIdentifier(context.packageName) // stable, so ATAK keeps the user's toolbar layout
            .setListener(
                // An object, not a SAM lambda: lambdas break in release builds.
                object : ToolbarItemAdapter() {
                    override fun onClick(item: ToolbarItem) = showPane()
                },
            ).build()

    override fun onStart() {
        ui?.addToolbarItem(toolbarItem)
        TemplatePreferences.remember(context)
        ToolsPreferenceFragment.register(
            ToolsPreferenceFragment.ToolPreference(
                context.getString(R.string.prefs_title),
                context.getString(R.string.prefs_summary),
                TemplatePreferences.KEY,
                context.getDrawable(R.drawable.ic_plugin),
                TemplatePreferences(),
            ),
        )
        log.info("started")
    }

    override fun onStop() {
        ToolsPreferenceFragment.unregister(TemplatePreferences.KEY)
        pane?.let { ui?.closePane(it) }
        pane = null
        ui?.removeToolbarItem(toolbarItem)
        log.info("stopped")
    }

    private fun showPane() {
        val host = ui ?: return
        val open = pane
        if (open != null && host.isPaneVisible(open)) return
        // The width is read at each opening, so a change in ATAK's Settings shows the next time the pane opens.
        val width = PaneWidth.of(Prefs.get().getString(PaneWidth.KEY, null))
        val shown =
            open?.takeIf { paneWidth == width }
                ?: PaneBuilder(paneView())
                    .setMetaValue(Pane.RELATIVE_LOCATION, Pane.Location.Default)
                    .setMetaValue(Pane.PREFERRED_WIDTH_RATIO, width.ratio)
                    .setMetaValue(Pane.PREFERRED_HEIGHT_RATIO, 0.5)
                    .build()
                    .also {
                        pane = it
                        paneWidth = width
                    }
        host.showPane(shown, null)
    }

    private fun paneView(): View {
        val view = PluginLayoutInflater.inflate(context, R.layout.pane, null)
        view.findViewById<View>(R.id.pane_settings).setOnClickListener(
            object : View.OnClickListener {
                // Opens the plugin's own page in ATAK's Settings, scrolled to its first row, without the four menu
                // levels of Settings > Tool Preferences.
                override fun onClick(v: View) {
                    SettingsActivity.start(TemplatePreferences.KEY, PaneWidth.KEY)
                }
            },
        )
        return view
    }

    private companion object {
        const val TAG = "OdPluginTemplate"
    }
}
