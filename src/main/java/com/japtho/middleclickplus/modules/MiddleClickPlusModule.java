package com.japtho.middleclickplus.modules;

import meteordevelopment.meteorclient.events.entity.player.FinishUsingItemEvent;
import meteordevelopment.meteorclient.events.entity.player.StoppedUsingItemEvent;
import meteordevelopment.meteorclient.events.meteor.MouseClickEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringListSetting;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.systems.friends.Friend;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.misc.input.KeyAction;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemTags;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_MIDDLE;

public class MiddleClickPlusModule extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgActions = settings.createGroup("Actions");
    private final SettingGroup sgVariables = settings.createGroup("Variables");

    private final Setting<List<String>> actions = sgActions.add(new StringListSetting.Builder()
        .name("actions")
        .description("Actions to run on middle-click. Use a leading / for commands; otherwise text is sent as chat. Built-ins: pearl, xp, rocket, windcharge, gap, egap, chorus, elytra, addfriend.")
        .defaultValue()
        .build()
    );

    private final Setting<String> variableReference = sgVariables.add(new StringSetting.Builder()
        .name("reference")
        .description("Reference only. Editing this field does not add or remove variables.")
        .defaultValue("%entity%, %mob%, %player%, %uuid%, %type%, %health%, %maxhealth%, %x%, %y%, %z%, %coords%, %blockpos%, %dimension%, %distance%, %myname%, %mycoords%, %myhealth%, %mydimension%, %biome%, %time%")
        .build()
    );

    private final Setting<Boolean> searchInventory = sgGeneral.add(new BoolSetting.Builder()
        .name("search-inventory")
        .description("Allow item actions to find items in your main inventory as well as your hotbar. Uses a quick swap for inventory items.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> swapBack = sgGeneral.add(new BoolSetting.Builder()
        .name("swap-back")
        .description("Restore your previous hotbar slot after an item action finishes.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> disableInCreative = sgGeneral.add(new BoolSetting.Builder()
        .name("disable-in-creative")
        .description("Disable item actions in Creative mode. Chat actions still run.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> onlyWhileSneaking = sgGeneral.add(new BoolSetting.Builder()
        .name("only-while-sneaking")
        .description("Only run actions while holding the sneak key.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Integer> cooldown = sgGeneral.add(new IntSetting.Builder()
        .name("cooldown")
        .description("Minimum delay between middle-clicks that run an action, in seconds.")
        .defaultValue(0)
        .min(0)
        .sliderMax(10)
        .build()
    );

    private final Setting<Boolean> notifications = sgGeneral.add(new BoolSetting.Builder()
        .name("notifications")
        .description("Show feedback for successful and unavailable actions.")
        .defaultValue(true)
        .build()
    );

    private int selectedSlot;
    private int itemSlot;
    private boolean wasHeld;
    private boolean isUsing;
    private boolean actionInProgress;
    private long lastActionAt;
    private ItemStack lastEquippedElytra = ItemStack.EMPTY;
    private ItemStack lastEquippedChestplate = ItemStack.EMPTY;

    public MiddleClickPlusModule() {
        super(com.japtho.middleclickplus.MiddleClickPlus.CATEGORY, "middle-click-plus",
            "Run configurable actions, commands and messages on middle-click.");
    }

    @Override
    public void onDeactivate() {
        stopUsing(false);
    }

    @EventHandler
    private void onMouseClick(MouseClickEvent event) {
        if (event.action != KeyAction.Press || event.button() != MOUSE_BUTTON_MIDDLE) return;
        if (mc.player == null || mc.level == null || mc.screen != null || isUsing) return;
        if (onlyWhileSneaking.get() && !mc.options.keyShift.isDown()) return;

        long now = System.currentTimeMillis();
        if (cooldown.get() > 0 && now - lastActionAt < cooldown.get() * 1000L) return;

        Entity target = mc.crosshairPickEntity;
        boolean performed = false;
        boolean startedHeldAction = false;

        for (String rawAction : actions.get()) {
            if (rawAction == null || rawAction.isBlank()) continue;

            String action = replaceVariables(rawAction.trim(), target);
            String key = action.toLowerCase(Locale.ROOT);

            if (key.startsWith("/")) {
                sendChatAction(action);
                performed = true;
                continue;
            }

            switch (key) {
                case "pearl" -> {
                    if (runItemAction(Items.ENDER_PEARL, true)) performed = true;
                }
                case "xp" -> {
                    if (runItemAction(Items.EXPERIENCE_BOTTLE, true)) performed = true;
                }
                case "rocket" -> {
                    if (runItemAction(Items.FIREWORK_ROCKET, true)) performed = true;
                }
                case "windcharge" -> {
                    if (runItemAction(Items.WIND_CHARGE, true)) performed = true;
                }
                case "gap" -> {
                    if (!startedHeldAction && runItemAction(Items.GOLDEN_APPLE, false)) {
                        performed = true;
                        startedHeldAction = true;
                    }
                }
                case "egap" -> {
                    if (!startedHeldAction && runItemAction(Items.ENCHANTED_GOLDEN_APPLE, false)) {
                        performed = true;
                        startedHeldAction = true;
                    }
                }
                case "chorus" -> {
                    if (!startedHeldAction && runItemAction(Items.CHORUS_FRUIT, false)) {
                        performed = true;
                        startedHeldAction = true;
                    }
                }
                case "elytra" -> {
                    if (swapElytra()) performed = true;
                }
                case "addfriend" -> {
                    if (target instanceof Player player) {
                        toggleFriend(player);
                        performed = true;
                    } else {
                        notifyWarning("addfriend requires a player target.");
                    }
                }
                default -> {
                    if (key.startsWith("pearl ") || key.startsWith("xp ") || key.startsWith("rocket ")
                        || key.startsWith("windcharge ") || key.startsWith("gap ")
                        || key.startsWith("egap ") || key.startsWith("chorus ") || key.startsWith("addfriend ")) {
                        notifyWarning("Built-in actions do not accept arguments: " + rawAction);
                    } else {
                        sendChatAction(action);
                        performed = true;
                    }
                }
            }
        }

        if (performed) {
            lastActionAt = now;
            if (notifications.get()) info("Middle-click actions executed.");
        }
    }


    private void rememberEquippedArmor() {
        ItemStack chest = mc.player.getInventory().getItem(38);
        if (chest.is(Items.ELYTRA)) lastEquippedElytra = chest.copy();
        else if (chest.is(ItemTags.CHEST_ARMOR)) lastEquippedChestplate = chest.copy();
    }

    private boolean swapElytra() {
        if (mc.player == null || mc.gameMode == null) return false;
        ItemStack worn = mc.player.getInventory().getItem(38);
        ItemStack desired;
        if (worn.is(Items.ELYTRA)) desired = lastEquippedChestplate;
        else if (worn.is(ItemTags.CHEST_ARMOR) || worn.isEmpty()) desired = lastEquippedElytra;
        else {
            notifyWarning("You must be wearing an elytra or chestplate to use this action.");
            return false;
        }

        if (desired.isEmpty()) {
            notifyWarning("No previously equipped " + (worn.is(Items.ELYTRA) ? "chestplate" : "elytra") + " remembered.");
            return false;
        }

        int inventorySlot = -1;
        for (int i = 0; i < 36; i++) {
            ItemStack candidate = mc.player.getInventory().getItem(i);
            if (!candidate.isEmpty() && candidate.getItem() == desired.getItem()
                && candidate.getComponents().equals(desired.getComponents())) {
                inventorySlot = i;
                break;
            }
        }
        if (inventorySlot < 0) {
            notifyWarning("The previously equipped item is no longer in your inventory.");
            return false;
        }

        int menuSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
        int containerId = mc.player.inventoryMenu.containerId;
        mc.gameMode.handleInventoryMouseClick(containerId, 6, 0, ClickType.PICKUP, mc.player);
        mc.gameMode.handleInventoryMouseClick(containerId, menuSlot, 0, ClickType.PICKUP, mc.player);
        mc.gameMode.handleInventoryMouseClick(containerId, 6, 0, ClickType.PICKUP, mc.player);
        return true;
    }

    private void sendChatAction(String text) {
        if (text.length() > 256) {
            notifyWarning("Skipped chat action because it exceeds 256 characters.");
            return;
        }

        ChatUtils.sendPlayerMsg(text);
    }

    private void toggleFriend(Player player) {
        Friends friends = Friends.get();
        if (friends.isFriend(player)) {
            friends.remove(friends.get(player));
            if (notifications.get()) info("Removed %s from friends.", player.getName().getString());
        } else {
            friends.add(new Friend(player));
            if (notifications.get()) info("Added %s to friends.", player.getName().getString());
        }
    }

    private boolean runItemAction(Item item, boolean immediate) {
        if (mc.player == null || mc.gameMode == null) return false;
        if (disableInCreative.get() && mc.player.gameMode() == GameType.CREATIVE) return false;

        FindItemResult result = InvUtils.find(item);
        if (!result.found() || (!result.isHotbar() && !searchInventory.get())) {
            notifyWarning("Unable to find " + item.toString() + (searchInventory.get() ? "." : " in your hotbar."));
            return false;
        }

        selectedSlot = mc.player.getInventory().getSelectedSlot();
        itemSlot = result.slot();
        wasHeld = result.isMainHand();

        if (!wasHeld) {
            if (result.isHotbar()) InvUtils.swap(itemSlot, false);
            else InvUtils.quickSwap().fromId(selectedSlot).to(itemSlot);
        }

        if (immediate) {
            mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            restoreSlot(false);
        } else {
            mc.options.keyUse.setDown(true);
            isUsing = true;
            actionInProgress = true;
        }

        return true;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null) return;\n        rememberEquippedArmor();\n        if (!isUsing) return;

        mc.options.keyUse.setDown(true);
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (event.packet instanceof ServerboundSetCarriedItemPacket) stopUsing(true);
    }

    @EventHandler
    private void onStoppedUsingItem(StoppedUsingItemEvent event) {
        stopUsing(false);
    }

    @EventHandler
    private void onFinishUsingItem(FinishUsingItemEvent event) {
        stopUsing(false);
    }

    private void stopUsing(boolean cancelled) {
        if (!isUsing) return;
        restoreSlot(cancelled);
        if (mc.options != null) mc.options.keyUse.setDown(false);
        isUsing = false;
        actionInProgress = false;
    }

    private void restoreSlot(boolean cancelled) {
        if (wasHeld) return;

        if (itemSlot >= 9 && searchInventory.get()) {
            InvUtils.quickSwap().fromId(selectedSlot).to(itemSlot);
        } else if (swapBack.get() && !cancelled) {
            InvUtils.swapBack();
        }
    }

    private String replaceVariables(String input, Entity target) {
        String myCoords = String.format(Locale.ROOT, "%.2f, %.2f, %.2f",
            mc.player.getX(), mc.player.getY(), mc.player.getZ());
        String dimension = mc.level.dimension().identifier().toString();
        String biome = biomeAt(target != null ? target.blockPosition() : mc.player.blockPosition());

        String entityName = target == null ? "" : target.getName().getString();
        String playerName = target instanceof Player player ? player.getName().getString() : "";
        String mobName = target != null && !(target instanceof Player) ? entityName : "";
        String uuid = target == null ? "" : target.getUUID().toString();
        String type = target == null ? "" : BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).toString();
        String health = target instanceof LivingEntity living ? Float.toString(living.getHealth()) : "";
        String maxHealth = target instanceof LivingEntity living ? Float.toString(living.getMaxHealth()) : "";
        String x = target == null ? "" : String.format(Locale.ROOT, "%.2f", target.getX());
        String y = target == null ? "" : String.format(Locale.ROOT, "%.2f", target.getY());
        String z = target == null ? "" : String.format(Locale.ROOT, "%.2f", target.getZ());
        String coords = target == null ? "" : x + ", " + y + ", " + z;
        String blockPos = target == null ? "" : target.blockPosition().toString();
        String distance = target == null ? "" : String.format(Locale.ROOT, "%.2f", target.distanceTo(mc.player));
        String myHealth = Float.toString(mc.player.getHealth());

        String[][] variables = {
            {"%entity%", entityName}, {"%mob%", mobName}, {"%player%", playerName},
            {"%uuid%", uuid}, {"%type%", type}, {"%health%", health}, {"%maxhealth%", maxHealth},
            {"%x%", x}, {"%y%", y}, {"%z%", z}, {"%coords%", coords}, {"%blockpos%", blockPos},
            {"%dimension%", dimension}, {"%distance%", distance}, {"%myname%", mc.player.getName().getString()},
            {"%mycoords%", myCoords}, {"%myhealth%", myHealth}, {"%mydimension%", dimension},
            {"%biome%", biome}, {"%time%", Long.toString(mc.level.getLevelData().getDayTime())}
        };

        String result = input;
        for (String[] variable : variables) {
            Pattern pattern = Pattern.compile(Pattern.quote(variable[0]), Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(result);
            result = matcher.replaceAll(Matcher.quoteReplacement(variable[1]));
        }
        return result;
    }

    private String biomeAt(BlockPos pos) {
        return mc.level.getBiome(pos).unwrapKey()
            .map(key -> key.identifier().toString())
            .orElse("");
    }

    private void notifyWarning(String message) {
        if (notifications.get()) warning("%s", message);
    }
}
