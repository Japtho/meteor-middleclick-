package com.japtho.middleclickplus.modules;

import meteordevelopment.meteorclient.events.entity.player.FinishUsingItemEvent;
import meteordevelopment.meteorclient.events.entity.player.StoppedUsingItemEvent;
import meteordevelopment.meteorclient.events.meteor.MouseClickEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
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
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_MIDDLE;

public class MiddleClickPlusModule extends Module {
    private static final List<Item> WEAPON_PRIORITY = List.of(
        Items.MACE, Items.NETHERITE_SWORD, Items.NETHERITE_AXE, Items.TRIDENT,
        Items.DIAMOND_SWORD, Items.DIAMOND_AXE, Items.IRON_SWORD, Items.IRON_AXE,
        Items.STONE_SWORD, Items.STONE_AXE, Items.GOLDEN_SWORD, Items.GOLDEN_AXE,
        Items.WOODEN_SWORD, Items.WOODEN_AXE);

    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgActions = settings.createGroup("Actions");
    private final SettingGroup sgCombat = settings.createGroup("Combat");
    private final SettingGroup sgVariables = settings.createGroup("Variables");

    private final Setting<Action> action1 = sgActions.add(new EnumSetting.Builder<Action>()
        .name("action-1")
        .description("Action to execute in slot 1. Select None to leave this slot unused.")
        .defaultValue(Action.Pearl)
        .build()
    );

    private final Setting<String> action1Text = sgActions.add(new StringSetting.Builder()
        .name("action-1-chat-text")
        .description("Text or command for this Chat action. Start with / to send a command. Supports variables.")
        .defaultValue("")
        .visible(() -> action1.get() == Action.Chat)
        .build()
    );

    private final Setting<Action> action2 = sgActions.add(new EnumSetting.Builder<Action>()
        .name("action-2")
        .description("Action to execute in slot 2. Select None to leave this slot unused.")
        .defaultValue(Action.None)
        .build()
    );

    private final Setting<String> action2Text = sgActions.add(new StringSetting.Builder()
        .name("action-2-chat-text")
        .description("Text or command for this Chat action. Start with / to send a command. Supports variables.")
        .defaultValue("")
        .visible(() -> action2.get() == Action.Chat)
        .build()
    );

    private final Setting<Action> action3 = sgActions.add(new EnumSetting.Builder<Action>()
        .name("action-3")
        .description("Action to execute in slot 3. Select None to leave this slot unused.")
        .defaultValue(Action.None)
        .build()
    );

    private final Setting<String> action3Text = sgActions.add(new StringSetting.Builder()
        .name("action-3-chat-text")
        .description("Text or command for this Chat action. Start with / to send a command. Supports variables.")
        .defaultValue("")
        .visible(() -> action3.get() == Action.Chat)
        .build()
    );

    private final Setting<Action> action4 = sgActions.add(new EnumSetting.Builder<Action>()
        .name("action-4")
        .description("Action to execute in slot 4. Select None to leave this slot unused.")
        .defaultValue(Action.None)
        .build()
    );

    private final Setting<String> action4Text = sgActions.add(new StringSetting.Builder()
        .name("action-4-chat-text")
        .description("Text or command for this Chat action. Start with / to send a command. Supports variables.")
        .defaultValue("")
        .visible(() -> action4.get() == Action.Chat)
        .build()
    );

    private final Setting<Action> action5 = sgActions.add(new EnumSetting.Builder<Action>()
        .name("action-5")
        .description("Action to execute in slot 5. Select None to leave this slot unused.")
        .defaultValue(Action.None)
        .build()
    );

    private final Setting<String> action5Text = sgActions.add(new StringSetting.Builder()
        .name("action-5-chat-text")
        .description("Text or command for this Chat action. Start with / to send a command. Supports variables.")
        .defaultValue("")
        .visible(() -> action5.get() == Action.Chat)
        .build()
    );

    private final Setting<Action> action6 = sgActions.add(new EnumSetting.Builder<Action>()
        .name("action-6")
        .description("Action to execute in slot 6. Select None to leave this slot unused.")
        .defaultValue(Action.None)
        .build()
    );

    private final Setting<String> action6Text = sgActions.add(new StringSetting.Builder()
        .name("action-6-chat-text")
        .description("Text or command for this Chat action. Start with / to send a command. Supports variables.")
        .defaultValue("")
        .visible(() -> action6.get() == Action.Chat)
        .build()
    );

    private final Setting<Action> action7 = sgActions.add(new EnumSetting.Builder<Action>()
        .name("action-7")
        .description("Action to execute in slot 7. Select None to leave this slot unused.")
        .defaultValue(Action.None)
        .build()
    );

    private final Setting<String> action7Text = sgActions.add(new StringSetting.Builder()
        .name("action-7-chat-text")
        .description("Text or command for this Chat action. Start with / to send a command. Supports variables.")
        .defaultValue("")
        .visible(() -> action7.get() == Action.Chat)
        .build()
    );

    private final Setting<Action> action8 = sgActions.add(new EnumSetting.Builder<Action>()
        .name("action-8")
        .description("Action to execute in slot 8. Select None to leave this slot unused.")
        .defaultValue(Action.None)
        .build()
    );

    private final Setting<String> action8Text = sgActions.add(new StringSetting.Builder()
        .name("action-8-chat-text")
        .description("Text or command for this Chat action. Start with / to send a command. Supports variables.")
        .defaultValue("")
        .visible(() -> action8.get() == Action.Chat)
        .build()
    );

    private final Setting<Boolean> targetPlayers = sgCombat.add(new BoolSetting.Builder()
        .name("target-players")
        .description("Include players when picking an automatic target.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> targetMobs = sgCombat.add(new BoolSetting.Builder()
        .name("target-mobs")
        .description("Include mobs when picking an automatic target.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> ignoreFriends = sgCombat.add(new BoolSetting.Builder()
        .name("ignore-friends")
        .description("Skip players on your friends list.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Double> meleeRange = sgCombat.add(new DoubleSetting.Builder()
        .name("melee-range")
        .description("Maximum distance for automatic melee attacks.")
        .defaultValue(3)
        .min(1)
        .sliderMax(6)
        .build()
    );

    private final Setting<Double> projectileRange = sgCombat.add(new DoubleSetting.Builder()
        .name("projectile-range")
        .description("Maximum distance for automatic bow and crossbow shots.")
        .defaultValue(20)
        .min(3)
        .sliderMax(60)
        .build()
    );

    private final Setting<SortMode> sortMode = sgCombat.add(new EnumSetting.Builder<SortMode>()
        .name("sort-mode")
        .description("How to choose between multiple valid targets.")
        .defaultValue(SortMode.Closest)
        .build()
    );

    private final Setting<Integer> attackTime = sgCombat.add(new IntSetting.Builder()
        .name("attack-time")
        .description("Ticks to keep attacking one target. 0 keeps going until it dies or leaves range.")
        .defaultValue(20)
        .min(0)
        .sliderMax(100)
        .build()
    );

    private final Setting<WeaponMode> weaponMode = sgCombat.add(new EnumSetting.Builder<WeaponMode>()
        .name("weapon-mode")
        .description("How the attack action picks a weapon. Auto uses the built-in priority list, Weapon uses the whitelist, Slot uses one fixed hotbar slot.")
        .defaultValue(WeaponMode.Auto)
        .build()
    );

    private final Setting<List<String>> weaponWhitelist = sgCombat.add(new StringListSetting.Builder()
        .name("weapon-whitelist")
        .description("Weapons to use in Weapon mode, in preference order. Accepts ids (minecraft:diamond_sword) or display names. Searches your whole inventory.")
        .defaultValue()
        .visible(() -> weaponMode.get() == WeaponMode.Weapon)
        .build()
    );

    private final Setting<Integer> weaponSlot = sgCombat.add(new IntSetting.Builder()
        .name("weapon-slot")
        .description("Hotbar slot (1-9) used in Slot mode. Does nothing if that slot is empty.")
        .defaultValue(1)
        .min(1)
        .sliderRange(1, 9)
        .visible(() -> weaponMode.get() == WeaponMode.Slot)
        .build()
    );

    private final Setting<Boolean> switchWeapon = sgCombat.add(new BoolSetting.Builder()
        .name("switch-weapon")
        .description("Auto mode only. Equip the best weapon in your inventory instead of requiring one in hand.")
        .defaultValue(true)
        .visible(() -> weaponMode.get() == WeaponMode.Auto)
        .build()
    );

    private final Setting<Integer> bowCharge = sgCombat.add(new IntSetting.Builder()
        .name("bow-charge-ticks")
        .description("Ticks to hold the bow before releasing. 20 is a full draw.")
        .defaultValue(20)
        .min(3)
        .sliderMax(20)
        .build()
    );

    private final Setting<Integer> crossbowTimeout = sgCombat.add(new IntSetting.Builder()
        .name("crossbow-timeout")
        .description("Ticks to wait for a crossbow to finish loading before giving up.")
        .defaultValue(60)
        .min(20)
        .sliderMax(200)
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

    private CombatMode combatMode = CombatMode.NONE;
    private Entity combatTarget;
    private int combatTicks;
    private int chargeTicks;
    private int crossbowStage;
    private int fireTicks;
    private int weaponWaitTicks;
    private int weaponReadyTicks;
    private int restorePendingTicks;
    private boolean combo;

    public MiddleClickPlusModule() {
        super(com.japtho.middleclickplus.MiddleClickPlus.CATEGORY, "middle-click-plus",
            "Run configurable actions, commands and messages on middle-click.");
    }

    @Override
    public void onDeactivate() {
        endCombat();
        stopUsing(false);
    }

    @EventHandler
    private void onMouseClick(MouseClickEvent event) {
        if (event.action != KeyAction.Press || event.button() != MOUSE_BUTTON_MIDDLE) return;
        if (mc.player == null || mc.level == null || mc.screen != null || isUsing) return;
        if (combatMode != CombatMode.NONE) return;
        if (onlyWhileSneaking.get() && !mc.options.keyShift.isDown()) return;

        long now = System.currentTimeMillis();
        if (cooldown.get() > 0 && now - lastActionAt < cooldown.get() * 1000L) return;

        Entity target = mc.crosshairPickEntity;
        boolean performed = false;
        boolean startedHeldAction = false;

        for (String rawAction : configuredActions()) {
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
                case "elytraswap", "elytra" -> {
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
                case "attack" -> {
                    if (startCombat(target, CombatMode.MELEE)) {
                        performed = true;
                        startedHeldAction = true;
                    }
                }
                case "bow" -> {
                    if (startCombat(target, CombatMode.BOW)) {
                        performed = true;
                        startedHeldAction = true;
                    }
                }
                case "crossbow" -> {
                    if (startCombat(target, CombatMode.CROSSBOW)) {
                        performed = true;
                        startedHeldAction = true;
                    }
                }
                case "combo" -> {
                    if (startCombo(target)) {
                        performed = true;
                        startedHeldAction = true;
                    }
                }
                default -> {
                    if (key.startsWith("pearl ") || key.startsWith("xp ") || key.startsWith("rocket ")
                        || key.startsWith("windcharge ") || key.startsWith("gap ")
                        || key.startsWith("egap ") || key.startsWith("chorus ") || key.startsWith("addfriend ")
                        || key.startsWith("attack ") || key.startsWith("bow ") || key.startsWith("crossbow ")
                        || key.startsWith("combo ")) {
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

    private List<String> configuredActions() {
        return List.of(
            actionValue(action1.get(), action1Text.get()),
            actionValue(action2.get(), action2Text.get()),
            actionValue(action3.get(), action3Text.get()),
            actionValue(action4.get(), action4Text.get()),
            actionValue(action5.get(), action5Text.get()),
            actionValue(action6.get(), action6Text.get()),
            actionValue(action7.get(), action7Text.get()),
            actionValue(action8.get(), action8Text.get())
        );
    }

    private String actionValue(Action action, String text) {
        return switch (action) {
            case None -> "";
            case Pearl -> "pearl";
            case XP -> "xp";
            case Rocket -> "rocket";
            case WindCharge -> "windcharge";
            case GoldenApple -> "gap";
            case EnchantedGoldenApple -> "egap";
            case ChorusFruit -> "chorus";
            case ElytraSwap -> "elytraswap";
            case AddFriend -> "addfriend";
            case Attack -> "attack";
            case Bow -> "bow";
            case Crossbow -> "crossbow";
            case Combo -> "combo";
            case Chat -> text == null ? "" : text;
        };
    }

    private void rememberEquippedArmor() {
        ItemStack chest = mc.player.getInventory().getItem(38);
        if (chest.is(Items.ELYTRA)) lastEquippedElytra = chest.copy();
        else if (chest.is(ItemTags.CHEST_ARMOR)) lastEquippedChestplate = chest.copy();
    }

    private boolean swapElytra() {
        if (mc.player == null || mc.gameMode == null) return false;

        ItemStack worn = mc.player.getInventory().getItem(38);
        boolean wearingElytra = worn.is(Items.ELYTRA);
        boolean wearingChestplate = worn.is(ItemTags.CHEST_ARMOR);
        if (!wearingElytra && !wearingChestplate && !worn.isEmpty()) {
            notifyWarning("You must be wearing an elytra or chestplate to use this action.");
            return false;
        }

        ItemStack desired = findPreferredArmor(!wearingElytra);
        if (desired.isEmpty()) {
            notifyWarning("No " + (wearingElytra ? "chestplate" : "elytra") + " found in your inventory.");
            return false;
        }

        int inventorySlot = findMatchingInventoryStack(desired);
        if (inventorySlot < 0) {
            notifyWarning("The selected armor item is no longer in your inventory.");
            return false;
        }

        // Chest armor is menu slot 6. Main inventory slots are 9-35;
        // hotbar indices 0-8 map to menu slots 36-44.
        int sourceMenuSlot = inventorySlot < 9 ? 36 + inventorySlot : inventorySlot;
        int syncId = mc.player.inventoryMenu.containerId;
        mc.gameMode.handleInventoryMouseClick(syncId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
        mc.gameMode.handleInventoryMouseClick(syncId, 6, 0, ClickType.PICKUP, mc.player);
        mc.gameMode.handleInventoryMouseClick(syncId, sourceMenuSlot, 0, ClickType.PICKUP, mc.player);
        return true;
    }

    private ItemStack findPreferredArmor(boolean chestplate) {
        ItemStack remembered = chestplate ? lastEquippedChestplate : lastEquippedElytra;
        if (!remembered.isEmpty()) {
            int rememberedSlot = findMatchingInventoryStack(remembered);
            if (rememberedSlot >= 0) return mc.player.getInventory().getItem(rememberedSlot).copy();
        }

        if (!chestplate) {
            for (int i = 0; i < 36; i++) {
                ItemStack stack = mc.player.getInventory().getItem(i);
                if (stack.is(Items.ELYTRA)) return stack.copy();
            }
            return ItemStack.EMPTY;
        }

        Item[] priority = {
            Items.NETHERITE_CHESTPLATE, Items.DIAMOND_CHESTPLATE, Items.IRON_CHESTPLATE,
            Items.CHAINMAIL_CHESTPLATE, Items.GOLDEN_CHESTPLATE, Items.LEATHER_CHESTPLATE
        };
        for (Item preferred : priority) {
            for (int i = 0; i < 36; i++) {
                ItemStack stack = mc.player.getInventory().getItem(i);
                if (stack.is(preferred)) return stack.copy();
            }
        }
        return ItemStack.EMPTY;
    }

    private int findMatchingInventoryStack(ItemStack desired) {
        for (int i = 0; i < 36; i++) {
            ItemStack candidate = mc.player.getInventory().getItem(i);
            if (!candidate.isEmpty() && ItemStack.isSameItemSameComponents(candidate, desired)) return i;
        }
        return -1;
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
        if (!equip(item)) return false;

        if (immediate) {
            mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            actionInProgress = true;
            isUsing = true;
            restorePendingTicks = 1;
        } else {
            mc.options.keyUse.setDown(true);
            isUsing = true;
            actionInProgress = true;
        }

        return true;
    }

    private boolean equip(Item item) {
        if (mc.player == null || mc.gameMode == null) return false;

        FindItemResult result = InvUtils.find(item);
        if (!result.found() || (!result.isHotbar() && !searchInventory.get())) {
            notifyWarning("Unable to find " + item + (searchInventory.get() ? "." : " in your hotbar."));
            return false;
        }

        selectedSlot = mc.player.getInventory().getSelectedSlot();
        itemSlot = result.slot();
        wasHeld = result.isMainHand();

        if (!wasHeld) {
            if (result.isHotbar()) InvUtils.swap(itemSlot, false);
            else InvUtils.quickSwap().fromId(selectedSlot).to(itemSlot);
        }

        return true;
    }

    // --- combat ---------------------------------------------------------

    private boolean startCombat(Entity target, CombatMode mode) {
        if (mc.player == null || mc.gameMode == null || mc.level == null) return false;
        if (disableInCreative.get() && mc.player.gameMode() == GameType.CREATIVE) return false;

        double range = mode == CombatMode.MELEE ? meleeRange.get() : projectileRange.get();
        Entity resolved = target != null && isValidTarget(target, range) ? target : findTarget(range);
        if (resolved == null) {
            notifyWarning("No valid target in range.");
            return false;
        }

        if (mode == CombatMode.MELEE) {
            if (!ensureWeapon()) return false;
            combatTarget = resolved;
            combatMode = mode;
            combatTicks = 0;
            weaponWaitTicks = 0;
            weaponReadyTicks = 0;
            return true;
        }

        if (!hasAmmo(mode)) {
            notifyWarning("No ammunition found.");
            return false;
        }

        Item weapon = mode == CombatMode.BOW ? Items.BOW : Items.CROSSBOW;
        if (!equip(weapon)) return false;

        combatTarget = resolved;
        combatMode = mode;
        combatTicks = 0;
        chargeTicks = 0;
        crossbowStage = 0;
        fireTicks = 0;
        mc.options.keyUse.setDown(true);
        isUsing = true;
        return true;
    }

    private boolean startCombo(Entity target) {
        Entity resolved = target != null && isValidTarget(target, projectileRange.get())
            ? target : findTarget(projectileRange.get());
        if (resolved == null) {
            notifyWarning("No valid target in range.");
            return false;
        }

        boolean rangedAllowed = switch (weaponMode.get()) {
            case Auto -> true;
            case Weapon -> whitelistContains(Items.BOW) || whitelistContains(Items.CROSSBOW);
            case Slot -> false;
        };

        if (rangedAllowed && resolved.distanceTo(mc.player) > meleeRange.get()) {
            if (InvUtils.find(Items.BOW).found() && hasAmmo(CombatMode.BOW) && startCombat(resolved, CombatMode.BOW)) {
                combo = true;
                return true;
            }
            if (InvUtils.find(Items.CROSSBOW).found() && hasAmmo(CombatMode.CROSSBOW) && startCombat(resolved, CombatMode.CROSSBOW)) {
                combo = true;
                return true;
            }
        }

        if (!startCombat(resolved, CombatMode.MELEE)) return false;
        combo = true;
        return true;
    }

    private void endCombat() {
        if (combatMode == CombatMode.NONE) return;

        CombatMode previous = combatMode;
        Entity previousTarget = combatTarget;
        boolean chain = combo && previous != CombatMode.MELEE && previousTarget != null
            && isValidTarget(previousTarget, meleeRange.get());

        combatMode = CombatMode.NONE;
        combatTarget = null;
        crossbowStage = 0;
        fireTicks = 0;
        chargeTicks = 0;

        if (mc.options != null) mc.options.keyUse.setDown(false);
        if (mc.player != null && mc.player.isUsingItem() && mc.gameMode != null) {
            mc.gameMode.releaseUsingItem(mc.player);
        }

        isUsing = false;
        actionInProgress = false;
        if (mc.player != null) restoreSlot(false);

        if (chain) {
            combo = true;
            if (!startCombat(previousTarget, CombatMode.MELEE)) combo = false;
        } else {
            combo = false;
        }
    }

    private void tickCombat() {
        if (mc.player == null || mc.gameMode == null) {
            endCombat();
            return;
        }

        combatTicks++;

        switch (combatMode) {
            case MELEE -> tickMelee();
            case BOW -> tickBow();
            case CROSSBOW -> tickCrossbow();
            default -> endCombat();
        }
    }

    private void tickMelee() {
        if (!isValidTarget(combatTarget, meleeRange.get())) {
            endCombat();
            return;
        }
        if (attackTime.get() > 0 && combatTicks > attackTime.get()) {
            endCombat();
            return;
        }

        if (!isWeapon(mc.player.getMainHandItem())) {
            ensureWeapon();
            weaponReadyTicks = 0;
            if (++weaponWaitTicks > 12) {
                notifyWarning("Weapon did not reach your hand in time.");
                endCombat();
            }
            return;
        }

        if (++weaponReadyTicks < 2) return;
        if (mc.player.getAttackStrengthScale(0.5f) < 1.0f) return;
        mc.gameMode.attack(mc.player, combatTarget);
        mc.player.swing(InteractionHand.MAIN_HAND);
    }

    private void tickBow() {
        if (!isValidTarget(combatTarget, projectileRange.get())) {
            endCombat();
            return;
        }
        if (mc.player.getMainHandItem().getItem() != Items.BOW) {
            endCombat();
            return;
        }

        if (mc.player.isUsingItem()) {
            chargeTicks++;
            if (chargeTicks >= bowCharge.get()) {
                mc.gameMode.releaseUsingItem(mc.player);
                mc.options.keyUse.setDown(false);
            }
            return;
        }

        if (chargeTicks > 0) {
            endCombat();
            return;
        }
        if (combatTicks > 10) {
            notifyWarning("Bow failed to draw.");
            endCombat();
        }
    }

    private void tickCrossbow() {
        if (!isValidTarget(combatTarget, projectileRange.get())) {
            endCombat();
            return;
        }

        ItemStack held = mc.player.getMainHandItem();
        if (held.getItem() != Items.CROSSBOW) {
            endCombat();
            return;
        }

        switch (crossbowStage) {
            case 0 -> {
                if (isCrossbowCharged(held)) {
                    mc.options.keyUse.setDown(false);
                    crossbowStage = 1;
                    fireTicks = 0;
                    return;
                }
                if (mc.player.isUsingItem()) {
                    chargeTicks++;
                    fireTicks = 0;
                } else if (++fireTicks > 5) {
                    notifyWarning("Crossbow stopped loading before it was charged.");
                    endCombat();
                    return;
                }
                if (chargeTicks > crossbowTimeout.get()) {
                    notifyWarning("Crossbow failed to load.");
                    endCombat();
                }
            }
            case 1 -> {
                mc.options.keyUse.setDown(false);
                mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
                crossbowStage = 2;
                fireTicks = 0;
            }
            case 2 -> {
                if (!isCrossbowCharged(mc.player.getMainHandItem())) {
                    endCombat();
                    return;
                }
                if (++fireTicks > 10) {
                    notifyWarning("Crossbow remained charged after the shot attempt.");
                    endCombat();
                }
            }
            default -> endCombat();
        }
    }

    private void releaseUse() {
        if (mc.options != null) mc.options.keyUse.setDown(false);
        if (mc.player != null && mc.player.isUsingItem() && mc.gameMode != null) {
            mc.gameMode.releaseUsingItem(mc.player);
        }
    }

    private boolean isCrossbowCharged(ItemStack stack) {
        var charged = stack.get(DataComponents.CHARGED_PROJECTILES);
        return charged != null && !charged.isEmpty();
    }

    private boolean ensureWeapon() {
        return switch (weaponMode.get()) {
            case Auto -> autoWeapon();
            case Weapon -> whitelistWeapon();
            case Slot -> slotWeapon();
        };
    }

    private boolean autoWeapon() {
        if (!switchWeapon.get()) return isWeapon(mc.player.getMainHandItem());

        FindItemResult best = findBestWeapon();
        if (best == null) {
            notifyWarning("No melee weapon found.");
            return false;
        }
        return swapTo(best);
    }

    private boolean whitelistWeapon() {
        List<String> whitelist = weaponWhitelist.get();
        if (whitelist.isEmpty()) {
            notifyWarning("Weapon whitelist is empty.");
            return false;
        }

        for (String entry : whitelist) {
            if (entry == null || entry.isBlank()) continue;
            Item item = resolveItem(entry);
            if (item == null) continue;

            FindItemResult result = InvUtils.find(item);
            if (result.found()) return swapTo(result);
        }

        notifyWarning("None of the whitelisted weapons are in your inventory.");
        return false;
    }

    private boolean slotWeapon() {
        int slot = weaponSlot.get() - 1;
        if (mc.player.getInventory().getItem(slot).isEmpty()) {
            notifyWarning("Weapon slot %s is empty.", weaponSlot.get());
            return false;
        }

        selectedSlot = mc.player.getInventory().getSelectedSlot();
        itemSlot = slot;
        wasHeld = slot == selectedSlot;

        if (!wasHeld) InvUtils.swap(slot, false);
        return true;
    }

    private boolean swapTo(FindItemResult result) {
        if (result.isMainHand()) return true;

        selectedSlot = mc.player.getInventory().getSelectedSlot();
        itemSlot = result.slot();
        wasHeld = false;

        if (result.isHotbar()) InvUtils.swap(itemSlot, false);
        else InvUtils.quickSwap().fromId(selectedSlot).to(itemSlot);
        return true;
    }

    private FindItemResult findBestWeapon() {
        for (Item weapon : WEAPON_PRIORITY) {
            FindItemResult result = InvUtils.find(weapon);
            if (!result.found()) continue;
            if (result.isHotbar() || searchInventory.get()) return result;
        }
        return null;
    }

    private boolean isWeapon(ItemStack stack) {
        if (stack.isEmpty()) return false;

        return switch (weaponMode.get()) {
            case Auto -> WEAPON_PRIORITY.contains(stack.getItem());
            case Weapon -> matchesWhitelist(stack.getItem());
            case Slot -> mc.player.getInventory().getSelectedSlot() == weaponSlot.get() - 1;
        };
    }

    private boolean matchesWhitelist(Item item) {
        String path = BuiltInRegistries.ITEM.getKey(item).getPath();

        for (String entry : weaponWhitelist.get()) {
            if (entry == null || entry.isBlank()) continue;
            if (itemPath(entry).equals(path)) return true;
        }
        return false;
    }

    private boolean whitelistContains(Item item) {
        return matchesWhitelist(item);
    }

    private String itemPath(String entry) {
        String raw = entry.trim().toLowerCase(Locale.ROOT);
        int colon = raw.indexOf(':');
        return colon >= 0 ? raw.substring(colon + 1) : raw;
    }

    private Item resolveItem(String entry) {
        String path = itemPath(entry);
        if (path.isEmpty()) return null;

        for (Item item : BuiltInRegistries.ITEM) {
            if (BuiltInRegistries.ITEM.getKey(item).getPath().equals(path)) return item;
        }
        for (Item item : BuiltInRegistries.ITEM) {
            if (item.getName(new ItemStack(item)).getString().equalsIgnoreCase(entry.trim())) return item;
        }
        return null;
    }

    private boolean hasAmmo(CombatMode mode) {
        if (mode == CombatMode.BOW) {
            return InvUtils.find(Items.ARROW, Items.SPECTRAL_ARROW).found();
        }
        return InvUtils.find(Items.ARROW, Items.SPECTRAL_ARROW, Items.FIREWORK_ROCKET).found();
    }

    private Entity findTarget(double range) {
        if (mc.level == null || mc.player == null) return null;

        AABB box = mc.player.getBoundingBox().inflate(range);
        LivingEntity best = null;
        double bestValue = Double.MAX_VALUE;

        for (LivingEntity candidate : mc.level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (!isValidTarget(candidate, range)) continue;

            double value = sortMode.get() == SortMode.LowestHealth
                ? candidate.getHealth()
                : candidate.distanceToSqr(mc.player);

            if (value < bestValue) {
                bestValue = value;
                best = candidate;
            }
        }
        return best;
    }

    private boolean isValidTarget(Entity entity, double range) {
        if (entity == null || mc.player == null || entity == mc.player) return false;
        if (!entity.isAlive() || entity.isRemoved()) return false;

        if (entity instanceof Player player) {
            if (!targetPlayers.get()) return false;
            if (ignoreFriends.get() && Friends.get().isFriend(player)) return false;
        } else if (entity instanceof LivingEntity) {
            if (!targetMobs.get()) return false;
        } else {
            return false;
        }

        return entity.distanceTo(mc.player) <= range;
    }

    // --- events ---------------------------------------------------------

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null) return;
        rememberEquippedArmor();

        if (combatMode != CombatMode.NONE) {
            tickCombat();
            return;
        }

        if (!isUsing) return;

        if (restorePendingTicks > 0 && --restorePendingTicks == 0) {
            restoreSlot(false);
            isUsing = false;
            actionInProgress = false;
            return;
        }

        mc.options.keyUse.setDown(true);
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (!(event.packet instanceof ServerboundSetCarriedItemPacket)) return;
        if (combatMode != CombatMode.NONE) return;
        stopUsing(true);
    }

    @EventHandler
    private void onStoppedUsingItem(StoppedUsingItemEvent event) {
        if (combatMode != CombatMode.NONE) {
            onCombatRelease();
            return;
        }
        stopUsing(false);
    }

    @EventHandler
    private void onFinishUsingItem(FinishUsingItemEvent event) {
        if (combatMode != CombatMode.NONE) {
            onCombatRelease();
            return;
        }
        stopUsing(false);
    }

    private void onCombatRelease() {
        if (combatMode == CombatMode.BOW) endCombat();
        // Crossbows finish loading through vanilla's use lifecycle.
        // tickCrossbow observes the charged-projectiles component and fires it.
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
        restorePendingTicks = 0;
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
        Entity positionSource = target != null ? target : mc.player;
        String x = String.format(Locale.ROOT, "%.2f", positionSource.getX());
        String y = String.format(Locale.ROOT, "%.2f", positionSource.getY());
        String z = String.format(Locale.ROOT, "%.2f", positionSource.getZ());
        String coords = x + ", " + y + ", " + z;
        String blockPos = positionSource.blockPosition().toString();
        String distance = target == null ? "" : String.format(Locale.ROOT, "%.2f", target.distanceTo(mc.player));
        String myHealth = Float.toString(mc.player.getHealth());

        String[][] variables = {
            {"%entity%", entityName}, {"%mob%", mobName}, {"%player%", playerName},
            {"%uuid%", uuid}, {"%type%", type}, {"%health%", health}, {"%maxhealth%", maxHealth},
            {"%x%", x}, {"%y%", y}, {"%z%", z}, {"%coords%", coords}, {"%blockpos%", blockPos},
            {"%dimension%", dimension}, {"%distance%", distance}, {"%myname%", mc.player.getName().getString()},
            {"%mycoords%", myCoords}, {"%myhealth%", myHealth}, {"%mydimension%", dimension},
            {"%biome%", biome}, {"%time%", Long.toString(mc.level.getDefaultClockTime())}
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

private void notifyWarning(String message, Object... args) {
        if (!notifications.get()) return;
        if (args.length == 0) warning("%s", message);
        else warning(message, args);
    }

    private enum CombatMode {
        NONE, MELEE, BOW, CROSSBOW
    }

    public enum Action {
        None,
        Pearl,
        XP,
        Rocket,
        WindCharge,
        GoldenApple,
        EnchantedGoldenApple,
        ChorusFruit,
        ElytraSwap,
        AddFriend,
        Attack,
        Bow,
        Crossbow,
        Combo,
        Chat
    }

    public enum SortMode {
        Closest, LowestHealth
    }

    public enum WeaponMode {
        Auto, Weapon, Slot
    }
}
