package com.corncan.transformable_shulker;

import com.corncan.transformable_shulker.config.PluginConfig;
import io.fairyproject.FairyLaunch;
import io.fairyproject.container.Autowired;
import io.fairyproject.log.Log;
import io.fairyproject.plugin.Plugin;
import org.bstats.bukkit.Metrics;

@FairyLaunch
public class TransformableShulkerPlugin extends Plugin {

    @Autowired
    private PluginConfig config;

    @Override
    public void onPluginEnable() {
        this.config.loadAndSave();
        Log.info("Plugin Enabled.");

        int pluginId = 32311;
        Metrics metrics = new Metrics((org.bukkit.plugin.Plugin) this, pluginId);

    }
}
