package com.corncan.transformable_shulker.listeners;

import com.corncan.transformable_shulker.config.PluginConfig;
import io.fairyproject.bukkit.listener.RegisterAsListener;
import io.fairyproject.container.Autowired;
import io.fairyproject.container.InjectableComponent;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;

@InjectableComponent
@RegisterAsListener
public class ClickOn implements Listener {

    @Autowired
    private PluginConfig config;

    private static final int SHELL_COST = 2;

    @EventHandler
    public void onInteract(PlayerInteractEvent event){

        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getHand() != EquipmentSlot.HAND) return;

        Player player = event.getPlayer();
        if (!player.isSneaking()) return;

        Block block = event.getClickedBlock();
        ItemStack hand = event.getItem();
        if (block == null || hand == null) return;

        Material blockType = block.getType();
        Material handType = hand.getType();

        // 變為界伏盒的判定
        if (blockType == Material.CHEST && handType == Material.SHULKER_SHELL){
            event.setCancelled(true);
            if (!config.isAllowChestToShulker){
                msg(player, config.notAllowed);
                return;
            }
            handleChestToShulker(player, block, hand);
        }

        // 界伏盒染色的判定
        if (Tag.SHULKER_BOXES.isTagged(blockType)){
            boolean isDye = handType.name().endsWith("_DYE");
            boolean isWater = handType == Material.WATER_BUCKET;
            if (!isDye && !isWater) return;

            event.setCancelled(true);
            if (!config.isAllowColoringShulkerByDyes && isDye){
                msg(player, config.notAllowed);
                return;
            }
            if (!config.isAllowResetShulkerColor && isWater){
                msg(player, config.notAllowed);
                return;
            }

            handleRecolor(player, block, hand, isWater);
        }
    }

    private void handleChestToShulker(Player player, Block block, ItemStack handItem){
        if(handItem.getAmount() < SHELL_COST) {
            msg(player, config.shellNotEnough);
            return;
        }

        BlockState state = block.getState();
        if (!(state instanceof Container container)){
            msg(player, config.isNotChest);
            return;
        }

        // 大箱子的問題
        if (container.getInventory().getHolder() instanceof DoubleChest){
            if(!config.isAllowDoubleChestToShulker){
                msg(player, config.isDoubleChest);
                return;
            }
        }

        for (ItemStack item : container.getInventory().getContents()) {
            if (item != null && Tag.SHULKER_BOXES.isTagged(item.getType())) {
                msg(player, config.containShulker);
                return;
            }
        }


        ItemStack[] saved = {};

        // return copy
        if(container.getInventory().getHolder() instanceof DoubleChest doubleChest && container instanceof Chest chest){
            saved = cloneConents(chest.getBlockInventory().getContents());
        }
        else{
            saved = cloneConents(container.getInventory().getContents());
        }

        BlockFace facing = BlockFace.UP;

        block.setType(Material.SHULKER_BOX, false);
        applyState(block, saved, facing);

        handItem.setAmount(handItem.getAmount() - SHELL_COST);
        msg(player, config.transformToShulker);
        effects(block, Sound.BLOCK_ANVIL_USE, 0.8f, Particle.HAPPY_VILLAGER, 0d);
    }


    private void handleRecolor(Player player, Block block, ItemStack handItem, boolean isWater){

        BlockState state = block.getState();
        if (!(state instanceof Container container)) return;

        Material target;
        if (isWater){
            if (block.getType() == Material.SHULKER_BOX) {
                return;
            }

            target = Material.SHULKER_BOX;
        }
        else{
            String color = handItem.getType().name().replace("_DYE","");
            target = Material.getMaterial(color + "_SHULKER_BOX");
            if (target == null) return;
        }

        // return copy
        ItemStack[] saved = cloneConents(container.getInventory().getContents());

        BlockFace facing = facingOf(block);

        block.setType(target);

        applyState(block, saved, facing);

        if (isWater) {
            handItem.setType(Material.BUCKET);
            msg(player, config.restoreShelkerColor);
            effects(block, Sound.ITEM_BUCKET_EMPTY, 0.8f, Particle.DRIPPING_WATER, 0d);
        } else {
            handItem.setAmount(handItem.getAmount() - 1);
            msg(player, config.reColorShelker);
            effects(block, Sound.ITEM_HONEYCOMB_WAX_ON, 1.0f, Particle.END_ROD, 0.02d);
        }
    }

    private void applyState(Block block, ItemStack[] items, BlockFace facing){

        BlockState state = block.getState();

        if (state instanceof Container container) {
            // 把備份好的物品塞進去
            container.getInventory().setContents(items);

            BlockData data = block.getBlockData();

            if (data instanceof Directional directional){
                directional.setFacing(facing);

                System.out.println(block.getBlockData());

                block.setBlockData(directional,false);

                System.out.println(block.getBlockData());
            }

            // 單純只更新物品欄到世界上！(因為外觀剛剛已經處理完了，所以 update 不會再觸發重置)
            // container.update(true, false);

            Container shulker = (ShulkerBox) block.getState();
            shulker.getInventory().setContents(items);

            shulker.update(true, false);
        }
    }

    private ItemStack[] cloneConents(ItemStack[] original){
        ItemStack[] copy = new ItemStack[original.length];

        for (int i = 0; i < original.length; i++ ){
            if (original[i] != null){
                copy[i] = original[i].clone();
            }
        }
        return copy;
    }

    private BlockFace facingOf(Block block){
        BlockData data = block.getBlockData();
        return (data instanceof Directional directional) ? directional.getFacing() : BlockFace.UP;
    }

    private void effects(Block block, Sound sound, float pitch, Particle particle, double extra) {
        World world = block.getWorld();
        Location loc = block.getLocation().add(0.5d, 0.5d, 0.5d);
        world.playSound(loc, sound, SoundCategory.BLOCKS, 1.0f, pitch);
        world.spawnParticle(particle, loc, 20, 1d, 1d, 1d, extra);
    }

    private void msg(Player player, String message){
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', config.prefix + message));
    }

}
