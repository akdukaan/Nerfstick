package com.birdflop.nerfstick;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.DebugStickState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;

public class NerfstickListener implements Listener {
    // HIGHEST so that other protection plugins get to deny the interaction first
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        // Check if the player is holding a debug stick
        ItemStack itemStack = event.getItem();
        if (itemStack == null || itemStack.getType() != Material.DEBUG_STICK) return;

        // Get the block the player is looking at
        Block block = event.getClickedBlock();
        if (block == null) return;

        // Get the action
        Action action = event.getAction();
        if (action != Action.LEFT_CLICK_BLOCK && action != Action.RIGHT_CLICK_BLOCK) return;

        // Get the player
        Player player = event.getPlayer();

        // The game never uses items for spectators, so let them look inside containers like normal
        if (player.getGameMode() == GameMode.SPECTATOR) return;

        // Another plugin may have denied only the block or only the item. Cancelling denies both, otherwise the vanilla
        // debug stick can still run and skip all of our checks
        boolean denied = event.useInteractedBlock() == Event.Result.DENY || event.useItemInHand() == Event.Result.DENY;
        event.setCancelled(true);
        if (denied) return;

        // Get NMS player, whose action bar method exists on both Paper and Spigot
        ServerPlayer nmsPlayer = ((CraftPlayer) player).getHandle();

        // Check if the modification is allowed
        String denyReason = Permission.getBlockProtection(player, block.getLocation(), block.getType());
        if (denyReason != null && !denyReason.isEmpty()) {
            // Tell player about the error
            nmsPlayer.sendOverlayMessage(
                    Component.empty()
                            .append(Component.literal("Interaction denied! Reason: ").withStyle(ChatFormatting.GOLD))
                            .append(Component.literal(denyReason).withStyle(ChatFormatting.RED))
            );
            return;
        }

        // Get NMS data
        net.minecraft.world.item.ItemStack nmsItemStack = event.getHand() == EquipmentSlot.OFF_HAND ? nmsPlayer.getOffhandItem() : nmsPlayer.getMainHandItem();
        Level nmsWorld = ((CraftWorld) block.getWorld()).getHandle();
        BlockPos blockPos = new BlockPos(block.getX(), block.getY(), block.getZ());
        BlockState blockState = ((CraftBlockData) block.getBlockData()).getState();
        net.minecraft.world.level.block.Block nmsBlock = blockState.getBlock();
        StateDefinition<net.minecraft.world.level.block.Block, BlockState> stateDefinition = nmsBlock.getStateDefinition();

        // Adventure mode players can only modify blocks that the item allows, same as vanilla
        if (action == Action.RIGHT_CLICK_BLOCK && !nmsPlayer.getAbilities().mayBuild
                && !nmsItemStack.canPlaceOnBlockInAdventureMode(new BlockInWorld(nmsWorld, blockPos, false))) return;

        // Filter properties
        Collection<Property<?>> properties = stateDefinition.getProperties();
        String blockId = block.getType().getKey().toString();
        List<Property<?>> propertyList = properties.stream().filter(property -> {
            String propertyName = property.getName();
            return Permission.allowBlockState(player, blockId, propertyName);
        }).toList();

        // Check if the block has any block state
        if (propertyList.isEmpty()) {
            // Tell player about the error
            nmsPlayer.sendOverlayMessage(
                    Component.empty()
                            .append(Component.literal("Block ").withStyle(ChatFormatting.GOLD))
                            .append(Component.literal(blockId).withStyle(ChatFormatting.RED))
                            .append(Component.literal(" does not have any modifiable block state!").withStyle(ChatFormatting.GOLD))
            );
            return;
        }

        // Get the property
        DebugStickState debugStickState = nmsItemStack.get(DataComponents.DEBUG_STICK_STATE);
        if (debugStickState == null) return;
        Property<?> property = debugStickState.properties().getOrDefault(blockState.typeHolder(), propertyList.getFirst());
        String propertyName = property.getName();
        if (propertyList.stream().noneMatch(p -> p.getName().equals(propertyName))) {
            property = propertyList.getFirst();
        }

        boolean inverse = player.isSneaking();
        if (action == Action.LEFT_CLICK_BLOCK) {
            property = getRelative(propertyList, property, inverse);

            // Update property name
            debugStickState = debugStickState.withProperty(blockState.typeHolder(), property);

            // Update the item in the player's hand
            nmsItemStack.set(DataComponents.DEBUG_STICK_STATE, debugStickState);

            // Tell player about new selected state
            nmsPlayer.sendOverlayMessage(
                    Component.empty()
                            .append(Component.literal("Selected state ").withStyle(ChatFormatting.GOLD))
                            .append(Component.literal(property.getName()).withStyle(ChatFormatting.RED))
                            .append(Component.literal(" for ").withStyle(ChatFormatting.GOLD))
                            .append(Component.literal(blockId).withStyle(ChatFormatting.RED))
            );
        } else {
            // Cycle the state
            blockState = cycleState(blockState, property, inverse);

            // Set the block state
            nmsWorld.setBlock(blockPos, blockState, 18); // I have no idea what the 18 flag does, but it works

            // Tell player about new state
            nmsPlayer.sendOverlayMessage(
                    Component.empty()
                            .append(Component.literal("Set state ").withStyle(ChatFormatting.GOLD))
                            .append(Component.literal(property.getName()).withStyle(ChatFormatting.RED))
                            .append(Component.literal(" to ").withStyle(ChatFormatting.GOLD))
                            .append(Component.literal(getName(blockState, property)).withStyle(ChatFormatting.RED))
            );
        }
    }

    // Weird workaround for Java generics
    private static <T extends Comparable<T>> BlockState cycleState(BlockState state, Property<T> property, boolean inverse) {
        return state.setValue(property, getRelative(property.getPossibleValues(), state.getValue(property), inverse));
    }

    private static <T> T getRelative(Iterable<T> elements, @Nullable T current, boolean inverse) {
        return inverse ? Util.findPreviousInIterable(elements, current) : Util.findNextInIterable(elements, current);
    }

    private static <T extends Comparable<T>> String getName(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }
}
