package com.example.autoboat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class AutoBoatClient implements ClientModInitializer {
    private static KeyBinding toggleAutoKey;
    private static KeyBinding toggleRecordKey;

    private static boolean autoEnabled = false;
    private static boolean recordingEnabled = false;

    private static final List<Vec3d> waypoints = new ArrayList<>();
    private static int currentIndex = 0;
    private static int tickCounter = 0;

    @Override
    public void onInitializeClient() {
        toggleAutoKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoboat.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.autoboat"
        ));

        toggleRecordKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.autoboat.record",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.autoboat"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (toggleRecordKey.wasPressed()) {
                recordingEnabled = !recordingEnabled;
                if (recordingEnabled) {
                    waypoints.clear();
                    autoEnabled = false;
                    client.player.sendMessage(Text.literal("Nagrywanie toru: WL (jedz stabilnie po torze)"), true);
                } else {
                    currentIndex = 0;
                    client.player.sendMessage(Text.literal("Zapisano punktow trasy: " + waypoints.size()), true);
                }
            }

            while (toggleAutoKey.wasPressed()) {
                if (waypoints.size() < 2) {
                    client.player.sendMessage(Text.literal("Najpierw nagraj trase klawiszem G!"), true);
                    return;
                }
                autoEnabled = !autoEnabled;
                if (autoEnabled) {
                    recordingEnabled = false;
                    currentIndex = findClosestWaypointIndex(client.player.getPos());
                }
                client.player.sendMessage(Text.literal("Auto-Lodka: " + (autoEnabled ? "WL" : "WYL")), true);
            }

            if (!(client.player.getVehicle() instanceof BoatEntity boat)) {
                releaseKeys(client);
                return;
            }

            Vec3d boatPos = boat.getPos();

            if (recordingEnabled) {
                tickCounter++;
                if (tickCounter >= 5) {
                    tickCounter = 0;
                    if (waypoints.isEmpty() || waypoints.get(waypoints.size() - 1).squaredDistanceTo(boatPos) > 4.0) {
                        waypoints.add(boatPos);
                    }
                }
                return;
            }

            if (!autoEnabled) {
                releaseKeys(client);
                return;
            }

            Vec3d target = waypoints.get(currentIndex);
            if (boatPos.squaredDistanceTo(target) < 12.0) {
                currentIndex = (currentIndex + 1) % waypoints.size();
                target = waypoints.get(currentIndex);
            }

            double dx = target.x - boatPos.x;
            double dz = target.z - boatPos.z;
            float targetYaw = (float) (MathHelper.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;
            float yawDiff = MathHelper.wrapDegrees(targetYaw - boat.getYaw());

            boolean sharpTurn = Math.abs(yawDiff) > 35.0f;
            client.options.forwardKey.setPressed(!sharpTurn);

            if (yawDiff > 6.0f) {
                client.options.rightKey.setPressed(true);
                client.options.leftKey.setPressed(false);
            } else if (yawDiff < -6.0f) {
                client.options.leftKey.setPressed(true);
                client.options.rightKey.setPressed(false);
            } else {
                client.options.leftKey.setPressed(false);
                client.options.rightKey.setPressed(false);
            }
        });
    }

    private static int findClosestWaypointIndex(Vec3d pos) {
        int bestIdx = 0;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < waypoints.size(); i++) {
            double d = waypoints.get(i).squaredDistanceTo(pos);
            if (d < bestDist) {
                bestDist = d;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    private static void releaseKeys(MinecraftClient client) {
        client.options.forwardKey.setPressed(false);
        client.options.leftKey.setPressed(false);
        client.options.rightKey.setPressed(false);
    }
}
