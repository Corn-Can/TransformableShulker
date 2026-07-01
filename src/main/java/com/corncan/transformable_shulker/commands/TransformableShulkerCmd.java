package com.corncan.transformable_shulker.commands;

import com.corncan.transformable_shulker.config.PluginConfig;
import io.fairyproject.bukkit.command.event.BukkitCommandContext;
import io.fairyproject.command.BaseCommand;
import io.fairyproject.command.annotation.Command;
import io.fairyproject.container.Autowired;
import io.fairyproject.container.InjectableComponent;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

@InjectableComponent
@Command({"ts","transformableshulker"})
public class TransformableShulkerCmd extends BaseCommand {

    @Autowired
    private  PluginConfig pluginConfig;

    @Command("reload")
    public void reload(BukkitCommandContext ctx){
        Player player = ctx.getPlayer();
        if(player.hasPermission("ts.admin")){
            pluginConfig.loadAndSave();
            player.sendMessage(ChatColor.translateAlternateColorCodes('&', "&a[Transformable Shulker] Reloaded!"));
        }
        else{
            player.sendMessage(ChatColor.translateAlternateColorCodes('&',"&a[Transformable Shulker] &aYou are not allowed to do this"));
        }
    }
}
