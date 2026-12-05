package com.japtho.middleclickplus.modules;

import meteordevelopment.meteorclient.events.meteor.MouseClickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringListSetting;
import meteordevelopment.meteorclient.systems.friends.Friend;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.misc.input.KeyAction;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_MIDDLE;

public class MiddleClickPlusModule extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgCommands = settings.createGroup("Commands");
    private final SettingGroup sgMessages = settings.createGroup("Message presets");
    private final SettingGroup sgFriends = settings.createGroup("Friends");

    private final Setting<List<String>> commands = sgCommands.add(new StringListSetting.Builder()
        .name("commands")
        .description("Commands or chat messages to run when you middle-click a player. Supports %player%, %name% and %uuid%.")
        .defaultValue()
        .build()
    );

    private final Setting<Boolean> sendMessagePreset = sgMessages.add(new BoolSetting.Builder()
        .name("send-message-preset")
        .description("Send one message from the message preset list when you middle-click a player.")
        .defaultValue(false)
        .build()
    );

    private final Setting<List<String>> messagePresets = sgMessages.add(new StringListSetting.Builder()
        .name("message-presets")
        .description("Messages to send. Supports %player%, %name% and %uuid%.")
        .defaultValue("Hey %player%!")
        .visible(sendMessagePreset::get)
        .build()
    );

    private final Setting<Boolean> randomMessage = sgMessages.add(new BoolSetting.Builder()
        .name("random-message")
        .description("Choose a random message instead of cycling through the presets.")
        .defaultValue(false)
        .visible(sendMessagePreset::get)
        .build()
    );

    private final Setting<Boolean> copyUsername = sgGeneral.add(new BoolSetting.Builder()
        .name("copy-username")
        .description("Copy the clicked player's username to your clipboard.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> ignoreFriends = sgGeneral.add(new BoolSetting.Builder()
        .name("ignore-friends")
        .description("Do not run actions when the clicked player is already your friend.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> onlyWhileSneaking = sgGeneral.add(new BoolSetting.Builder()
        .name("only-while-sneaking")
        .description("Only run actions while holding the sneak key.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> disableInCreative = sgGeneral.add(new BoolSetting.Builder()
        .name("disable-in-creative")
        .description("Disable the module's actions in Creative mode.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Integer> cooldown = sgGeneral.add(new IntSetting.Builder()
        .name("cooldown")
        .description("Minimum delay between successful clicks, in seconds.")
        .defaultValue(1)
        .min(0)
        .sliderMax(10)
        .build()
    );

    private final Setting<Boolean> notifications = sgGeneral.add(new BoolSetting.Builder()
        .name("notifications")
        .description("Show a confirmation when an action is performed.")
        .defaultValue(true)
        .build()
    );

    private final Setting<FriendAction> friendAction = sgFriends.add(new EnumSetting.Builder<FriendAction>()
        .name("friend-action")
        .description("Optionally add, remove or toggle the clicked player in Meteor's friend list.")
        .defaultValue(FriendAction.None)
        .build()
    );

    private int messageIndex;
    private long lastActionAt;

    public MiddleClickPlusModule() {
        super(com.japtho.middleclickplus.MiddleClickPlus.CATEGORY, "middle-click-plus",
            "Run configurable commands and player actions when you middle-click a player.");
    }

    @EventHandler
    private void onMouseClick(MouseClickEvent event) {
        if (event.action != KeyAction.Press || event.button() != MOUSE_BUTTON_MIDDLE) return;
        if (mc.player == null || mc.level == null || mc.gui.screen() != null) return;
        if (!(mc.crosshairPickEntity instanceof Player target)) return;
        if (disableInCreative.get() && mc.player.gameMode() == GameType.CREATIVE) return;
        if (onlyWhileSneaking.get() && !mc.options.keyShift.isDown()) return;

        Friends friends = Friends.get();
        if (ignoreFriends.get() && friends.isFriend(target)) return;

        long now = System.currentTimeMillis();
        if (cooldown.get() > 0 && now - lastActionAt < cooldown.get() * 1000L) return;

        String playerName = target.getName().getString();
        String uuid = target.getUUID().toString();
        boolean performed = false;

        if (copyUsername.get()) {
            mc.keyboardHandler.setClipboard(playerName);
            performed = true;
        }

        if (friendAction.get() != FriendAction.None) {
            boolean isFriend = friends.isFriend(target);
            switch (friendAction.get()) {
                case Add -> {
                    if (!isFriend) {
                        friends.add(new Friend(target));
                        performed = true;
                    }
                }
                case Remove -> {
                    if (isFriend) {
                        friends.remove(friends.get(target));
                        performed = true;
                    }
                }
                case Toggle -> {
                    if (isFriend) friends.remove(friends.get(target));
                    else friends.add(new Friend(target));
                    performed = true;
                }
            }
        }

        for (String template : commands.get()) {
            if (template == null || template.isBlank()) continue;
            String command = replacePlaceholders(template, playerName, uuid);
            if (command.length() > 256) {
                warning("Skipped a command because it exceeds 256 characters.");
                continue;
            }
            ChatUtils.sendPlayerMsg(command);
            performed = true;
        }

        if (sendMessagePreset.get() && !messagePresets.get().isEmpty()) {
            List<String> presets = messagePresets.get();
            int index;
            if (randomMessage.get()) {
                index = ThreadLocalRandom.current().nextInt(presets.size());
            } else {
                index = Math.floorMod(messageIndex++, presets.size());
            }

            String message = replacePlaceholders(presets.get(index), playerName, uuid);
            if (message.length() <= 256) {
                ChatUtils.sendPlayerMsg(message);
                performed = true;
            } else {
                warning("Skipped a message preset because it exceeds 256 characters.");
            }
        }

        if (performed) {
            lastActionAt = now;
            if (notifications.get()) info("Actions ran for %s.", playerName);
        }
    }

    private String replacePlaceholders(String input, String playerName, String uuid) {
        return input
            .replace("%player%", playerName)
            .replace("%name%", playerName)
            .replace("%uuid%", uuid);
    }

    public enum FriendAction {
        None,
        Add,
        Remove,
        Toggle
    }
}
