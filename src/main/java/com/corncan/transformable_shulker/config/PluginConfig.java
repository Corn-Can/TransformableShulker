package com.corncan.transformable_shulker.config;

import io.fairyproject.config.annotation.Comment;
import io.fairyproject.config.yaml.YamlConfiguration;
import io.fairyproject.container.InjectableComponent;

import java.nio.file.Path;

@InjectableComponent
public class PluginConfig extends YamlConfiguration {

    public PluginConfig() {
        super(Path.of("plugins/transformable_shulker/config.yml"));
    }

    // Rules //
    @Comment("Function Switches\n# ------------------------------------------\n# Setting it to 'true' will enable the function of converting the Chest into ShulkerBox.")
    public boolean isAllowChestToShulker = true;
    @Comment("Setting it to 'true' will enable the function of converting the DoubleChest into ShulkerBox.")
    public boolean isAllowDoubleChestToShulker = false;
    @Comment("Setting it to 'true' will enable the function of using Dyes to change the color of the ShulkerBox.")
    public boolean isAllowColoringShulkerByDyes = true;
    @Comment("Setting it to 'true' will enable the function of using WaterBucket to change the color of the ShulkerBox.")
    public boolean isAllowResetShulkerColor = true;

    @Comment("------------------------------------------\n# Notification Settings (You can color the messages by using '&')\n# ------------------------------------------")
    public String prefix = "&a[Transformable Shulker] ";
    public String notAllowed = "&cThe action is Forbidden by the server.";
    public String shellNotEnough = "&cYou need at least 2 ShulkerShells to perform the conversion.";
    public String isNotChest = "&cSpecifies that the convertible block is not a Chest.";
    public String isDoubleChest = "&cDouble-Chest not allowed to be converted. You can change the setting in config.";
    public String containShulker = "&cConverting a chest contains is not allowed.";
    public String transformToShulker = "&aTwo ShulkerShells have been used to convert the Chest into a ShulkerBox.";
    public String restoreShelkerColor = "&aRestored the color of the ShulkerBox.";
    public String reColorShelker = "&aRecolored the ShulkerBox.";
}
