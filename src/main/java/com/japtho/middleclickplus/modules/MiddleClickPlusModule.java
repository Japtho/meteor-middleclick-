package com.japtho.middleclickplus.modules;

import meteordevelopment.meteorclient.events.entity.player.FinishUsingItemEvent;
import meteordevelopment.meteorclient.events.entity.player.StoppedUsingItemEvent;
import meteordevelopment.meteorclient.events.meteor.MouseClickEvent;
import meteordevelopment.meteorclient.events.packets.PacketEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.KeybindSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;
import meteordevelopment.meteorclient.utils.misc.Keybind;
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
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.tags.ItemTags;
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



    private final Setting<Integer> delay1 = delaySetting(1, action1);
    private final Setting<Integer> delay2 = delaySetting(2, action2);
    private final Setting<Integer> delay3 = delaySetting(3, action3);
    private final Setting<Integer> delay4 = delaySetting(4, action4);
    private final Setting<Integer> delay5 = delaySetting(5, action5);
    private final Setting<Integer> delay6 = delaySetting(6, action6);
    private final Setting<Integer> delay7 = delaySetting(7, action7);
    private final Setting<Integer> delay8 = delaySetting(8, action8);

    private final Setting<String> action1Target = swapToSetting(1, action1);
    private final Setting<String> action2Target = swapToSetting(2, action2);
    private final Setting<String> action3Target = swapToSetting(3, action3);
    private final Setting<String> action4Target = swapToSetting(4, action4);
    private final Setting<String> action5Target = swapToSetting(5, action5);
    private final Setting<String> action6Target = swapToSetting(6, action6);
    private final Setting<String> action7Target = swapToSetting(7, action7);
    private final Setting<String> action8Target = swapToSetting(8, action8);

    private final Setting<Keybind> action1Bind = actionBind(1);
    private final Setting<Keybind> action2Bind = actionBind(2);
    private final Setting<Keybind> action3Bind = actionBind(3);
    private final Setting<Keybind> action4Bind = actionBind(4);
    private final Setting<Keybind> action5Bind = actionBind(5);
    private final Setting<Keybind> action6Bind = actionBind(6);
    private final Setting<Keybind> action7Bind = actionBind(7);
    private final Setting<Keybind> action8Bind = actionBind(8);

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
    private int restorePendingTicks;
    private boolean wasHeld;
    private boolean isUsing;
    private boolean actionInProgress;
    private List<String> queuedActions = List.of();
    private int nextActionIndex;
    private Entity sequenceTarget;
    private long delayUntil;
    private boolean sequenceRunning;
    private boolean sequencePerformed;
    private boolean heldActionStarted;
    private long lastActionAt;
    private ItemStack lastEquippedElytra = ItemStack.EMPTY;
    private ItemStack lastEquippedChestplate = ItemStack.EMPTY;

    public MiddleClickPlusModule() {
        super(com.japtho.middleclickplus.MiddleClickPlus.CATEGORY, "meteor-macro",
            "Run configurable actions, commands and messages with middle-click or custom keybinds.");
    }

    @Override
    public void onDeactivate() {
        sequenceRunning = false;
        queuedActions = List.of();
        delayUntil = 0;
        stopUsing(false);
    }

    @EventHandler
    private void onMouseClick(MouseClickEvent event) {
        if (event.action != KeyAction.Press || event.button() != MOUSE_BUTTON_MIDDLE) return;
        if (mc.player == null || mc.level == null || mc.screen != null || isUsing || sequenceRunning) return;
        if (onlyWhileSneaking.get() && !mc.options.keyShift.isDown()) return;
        long now = System.currentTimeMillis();
        if (cooldown.get() > 0 && now - lastActionAt < cooldown.get() * 1000L) return;
        queuedActions = configuredActions();
        nextActionIndex = 0;
        sequenceTarget = mc.crosshairPickEntity;
        delayUntil = 0;
        sequencePerformed = false;
        heldActionStarted = false;
        sequenceRunning = true;
        processActionSequence();
    }

    private void processActionSequence() {
        if (!sequenceRunning || isUsing || mc.player == null || mc.level == null) return;
        while (nextActionIndex < queuedActions.size()) {
            String rawAction = queuedActions.get(nextActionIndex++);
            if (rawAction == null || rawAction.isBlank()) continue;
            String action = replaceVariables(rawAction.trim(), sequenceTarget);
            String key = action.toLowerCase(Locale.ROOT);
            if (key.equals("delay")) {
                int delay = delayForSlot(nextActionIndex - 1);
                if (delay > 0) {
                    delayUntil = System.currentTimeMillis() + delay;
                    return;
                }
                continue;
            }
            if (key.startsWith("/")) {
                sendChatAction(action);
                sequencePerformed = true;
                continue;
            }
            switch (key) {
                case "pearl" -> { if (runItemAction(Items.ENDER_PEARL, true)) sequencePerformed = true; }
                case "xp" -> { if (runItemAction(Items.EXPERIENCE_BOTTLE, true)) sequencePerformed = true; }
                case "rocket" -> { if (runItemAction(Items.FIREWORK_ROCKET, true)) sequencePerformed = true; }
                case "windcharge" -> { if (runItemAction(Items.WIND_CHARGE, true)) sequencePerformed = true; }
                case "gap" -> {
                    if (!heldActionStarted && runItemAction(Items.GOLDEN_APPLE, false)) {
                        sequencePerformed = true; heldActionStarted = true;
                    }
                }
                case "egap" -> {
                    if (!heldActionStarted && runItemAction(Items.ENCHANTED_GOLDEN_APPLE, false)) {
                        sequencePerformed = true; heldActionStarted = true;
                    }
                }
                case "chorus" -> {
                    if (!heldActionStarted && runItemAction(Items.CHORUS_FRUIT, false)) {
                        sequencePerformed = true; heldActionStarted = true;
                    }
                }
                case "elytraswap", "elytra" -> { if (swapElytra()) sequencePerformed = true; }
                case "elytraequip" -> { if (equipArmor(true)) sequencePerformed = true; }
                case "elytradequip" -> { if (equipArmor(false)) sequencePerformed = true; }
                case "swapto" -> {
                    String target = targetForSlot(nextActionIndex - 1);
                    if (swapTo(target)) sequencePerformed = true;
                }
                case "addfriend" -> {
                    if (sequenceTarget instanceof Player player) {
                        toggleFriend(player); sequencePerformed = true;
                    } else notifyWarning("addfriend requires a player target.");
                }
                default -> {
                    if (key.startsWith("pearl ") || key.startsWith("xp ") || key.startsWith("rocket ")
                        || key.startsWith("windcharge ") || key.startsWith("gap ")
                        || key.startsWith("egap ") || key.startsWith("chorus ") || key.startsWith("addfriend "))
                        notifyWarning("Built-in actions do not accept arguments: " + rawAction);
                    else { sendChatAction(action); sequencePerformed = true; }
                }
            }
            if (isUsing) return;
        }
        sequenceRunning = false;
        queuedActions = List.of();
        delayUntil = 0;
        if (sequencePerformed) lastActionAt = System.currentTimeMillis();
    }

    private List<String> configuredActions() {
        return List.of(configuredAction(0), configuredAction(1), configuredAction(2), configuredAction(3),
            configuredAction(4), configuredAction(5), configuredAction(6), configuredAction(7));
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
            case ElytraEquip -> "elytraequip";
            case ElytraDequip -> "elytradequip";
            case SwapTo -> "swapto";
            case AddFriend -> "addfriend";
            case Delay -> "delay";
            case Chat -> text == null ? "" : text;
        };
    }


    private Setting<Integer> delaySetting(int slot, Setting<Action> action) {
        return sgActions.add(new IntSetting.Builder()
            .name("action-" + slot + "-delay-ms")
            .description("Delay duration for this slot, in milliseconds.")
            .defaultValue(500).min(0).sliderMax(10000)
            .visible(() -> action.get() == Action.Delay)
            .build());
    }

    private Setting<String> swapToSetting(int slot, Setting<Action> action) {
        return sgActions.add(new StringSetting.Builder()
            .name("action-" + slot + "-swap-to")
            .description("For SwapTo: enter a hotbar slot (1-9) or an item ID/name, e.g. minecraft:ender_pearl.")
            .defaultValue("")
            .visible(() -> action.get() == Action.SwapTo)
            .build());
    }

    private Setting<Keybind> actionBind(int slot) {
        return sgActions.add(new KeybindSetting.Builder()
            .name("action-" + slot + "-keybind")
            .description("Optional keybind that runs only this action slot.")
            .defaultValue(Keybind.none())
            .action(() -> runBoundAction(slot - 1))
            .build());
    }

    private int delayForSlot(int slot) {
        return switch (slot) {
            case 0 -> delay1.get();
            case 1 -> delay2.get();
            case 2 -> delay3.get();
            case 3 -> delay4.get();
            case 4 -> delay5.get();
            case 5 -> delay6.get();
            case 6 -> delay7.get();
            case 7 -> delay8.get();
            default -> 500;
        };
    }

    private String targetForSlot(int slot) {
        return switch (slot) {
            case 0 -> action1Target.get();
            case 1 -> action2Target.get();
            case 2 -> action3Target.get();
            case 3 -> action4Target.get();
            case 4 -> action5Target.get();
            case 5 -> action6Target.get();
            case 6 -> action7Target.get();
            case 7 -> action8Target.get();
            default -> "";
        };
    }

    private String configuredAction(int slot) {
        return switch (slot) {
            case 0 -> actionValue(action1.get(), action1Text.get());
            case 1 -> actionValue(action2.get(), action2Text.get());
            case 2 -> actionValue(action3.get(), action3Text.get());
            case 3 -> actionValue(action4.get(), action4Text.get());
            case 4 -> actionValue(action5.get(), action5Text.get());
            case 5 -> actionValue(action6.get(), action6Text.get());
            case 6 -> actionValue(action7.get(), action7Text.get());
            case 7 -> actionValue(action8.get(), action8Text.get());
            default -> "";
        };
    }

    private void runBoundAction(int slot) {
        if (mc.player == null || mc.level == null || mc.screen != null || isUsing || sequenceRunning) return;
        if (onlyWhileSneaking.get() && !mc.options.keyShift.isDown()) return;
        String action = configuredAction(slot);
        if (action == null || action.isBlank()) return;
        queuedActions = List.of(action);
        nextActionIndex = 0;
        sequenceTarget = mc.crosshairPickEntity;
        delayUntil = 0;
        sequencePerformed = false;
        heldActionStarted = false;
        sequenceRunning = true;
        processActionSequence();
    }

    private boolean swapTo(String target) {
        if (mc.player == null || mc.gameMode == null || target == null || target.isBlank()) {
            notifyWarning("SwapTo needs a slot number (1-9) or item ID/name.");
            return false;
        }
        String value = target.trim();
        if (value.matches("[1-9]")) {
            int slot = Integer.parseInt(value) - 1;
            ItemStack stack = mc.player.getInventory().getItem(slot);
            if (isWeaponItem(stack)) {
                notifyWarning("SwapTo is limited to non-weapon items.");
                return false;
            }
            InvUtils.swap(slot, false);
            return true;
        }

        String wanted = value.toLowerCase(Locale.ROOT);
        if (!wanted.contains(":")) wanted = "minecraft:" + wanted.replace(' ', '_');
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack.isEmpty() || isWeaponItem(stack)) continue;
            String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            if (!id.equals(wanted) && !path.equals(wanted.substring(wanted.indexOf(':') + 1))) continue;

            if (i < 9) {
                InvUtils.swap(i, false);
            } else {
                int selected = mc.player.getInventory().getSelectedSlot();
                InvUtils.quickSwap().fromHotbar(selected).to(i);
            }
            return true;
        }
        notifyWarning("SwapTo could not find item: " + target);
        return false;
    }

    private boolean isWeaponItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return path.endsWith("_sword") || path.endsWith("_axe")
            || path.equals("bow") || path.equals("crossbow")
            || path.equals("trident") || path.equals("mace");
    }

    private boolean equipArmor(boolean wantElytra) {
        if (mc.player == null || mc.gameMode == null) return false;
        ItemStack worn = mc.player.getInventory().getItem(38);
        if (wantElytra && worn.is(Items.ELYTRA)) return false;
        if (!wantElytra && worn.is(ItemTags.CHEST_ARMOR)) return false;

        ItemStack desired = findPreferredArmor(!wantElytra);
        if (desired.isEmpty()) {
            notifyWarning("No " + (wantElytra ? "elytra" : "chestplate") + " found in your inventory.");
            return false;
        }
        int inventorySlot = findMatchingInventoryStack(desired);
        if (inventorySlot < 0) return false;
        int sourceMenuSlot = inventorySlot < 9 ? 36 + inventorySlot : inventorySlot;
        int syncId = mc.player.inventoryMenu.containerId;
        mc.gameMode.handleContainerInput(syncId, sourceMenuSlot, 0, ContainerInput.PICKUP, mc.player);
        mc.gameMode.handleContainerInput(syncId, 6, 0, ContainerInput.PICKUP, mc.player);
        mc.gameMode.handleContainerInput(syncId, sourceMenuSlot, 0, ContainerInput.PICKUP, mc.player);
        return true;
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

        ItemStack desired = findPreferredArmor(wearingElytra);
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
        mc.gameMode.handleContainerInput(syncId, sourceMenuSlot, 0, ContainerInput.PICKUP, mc.player);
        mc.gameMode.handleContainerInput(syncId, 6, 0, ContainerInput.PICKUP, mc.player);
        mc.gameMode.handleContainerInput(syncId, sourceMenuSlot, 0, ContainerInput.PICKUP, mc.player);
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
            if (result.isHotbar()) InvUtils.swap(itemSlot, swapBack.get());
            else InvUtils.quickSwap().fromHotbar(selectedSlot).to(itemSlot);
        }

        return true;
    }

    // --- events ---------------------------------------------------------

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null) return;
        rememberEquippedArmor();
        if (isUsing) {
            if (restorePendingTicks > 0 && --restorePendingTicks == 0) {
                restoreSlot(false);
                isUsing = false;
                actionInProgress = false;
            } else {
                mc.options.keyUse.setDown(true);
                return;
            }
        }
        if (sequenceRunning) {
            if (delayUntil > 0 && System.currentTimeMillis() < delayUntil) return;
            delayUntil = 0;
            processActionSequence();
        }
    }

    @EventHandler
    private void onPacketSend(PacketEvent.Send event) {
        if (!(event.packet instanceof ServerboundSetCarriedItemPacket)) return;
        stopUsing(true);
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
            InvUtils.quickSwap().fromHotbar(selectedSlot).to(itemSlot);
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
        ElytraEquip,
        ElytraDequip,
        SwapTo,
        AddFriend,
        Delay,
        Chat
    }
}
