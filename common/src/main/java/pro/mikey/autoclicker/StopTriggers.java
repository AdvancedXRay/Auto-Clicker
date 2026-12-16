package pro.mikey.autoclicker;

import pro.mikey.autoclicker.Config.Trigger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class StopTriggers {
    public record Fired(Trigger trigger, Config.TriggerMode mode, Component reason) {}

    private long ticks;
    private long ticksSincePickup;
    private int itemCount;
    private LocalPlayer lastPlayer;
    private Object connection;
    private boolean respawned;

    public void reset(LocalPlayer player) {
        this.ticks = 0;
        this.ticksSincePickup = 0;
        this.itemCount = countItems(player);
        this.lastPlayer = player;
        this.connection = player.connection;
        this.respawned = false;
    }

    public void tick(Minecraft mc) {
        if (mc.player == null) return;

        // With immediate respawn the client never sees health reach 0, it just gets a new player.
        // Dimension changes also replace the player, but only a death changes the last death location
        // or respawns into the same dimension.
        LocalPlayer previous = this.lastPlayer;
        this.respawned = previous != null && previous != mc.player && this.connection == mc.player.connection
                && (previous.level().dimension().equals(mc.player.level().dimension())
                    || !previous.getLastDeathLocation().equals(mc.player.getLastDeathLocation()));
        this.lastPlayer = mc.player;
        this.connection = mc.player.connection;

        if (mc.isPaused()) return;

        this.ticks++;

        int count = countItems(mc.player);
        // Items taken out of a chest or other container are not pickups
        boolean pickedUp = count > this.itemCount && !(mc.gui.screen() instanceof AbstractContainerScreen<?>);
        this.itemCount = count;

        if (pickedUp) {
            this.ticksSincePickup = 0;
        } else if (!mc.player.isDeadOrDying()) {
            this.ticksSincePickup++;
        }
    }

    public @Nullable Fired check(LocalPlayer player, Config.StopTriggersConfig config) {
        Fired result = null;
        for (Trigger trigger : Trigger.values()) {
            // With triggers disabled, behave as the mod did before they existed
            Config.TriggerMode mode = config.isEnabled() ? config.getMode(trigger)
                    : trigger == Trigger.DEATH ? Config.TriggerMode.STOP : Config.TriggerMode.OFF;
            if (mode == Config.TriggerMode.OFF) continue;

            int threshold = config.getThreshold(trigger);
            if (!this.isMet(trigger, threshold, player)) continue;

            if (result == null || (mode == Config.TriggerMode.DISCONNECT && result.mode() != Config.TriggerMode.DISCONNECT)) {
                String key = "autoclicker-fabric.trigger." + trigger.name().toLowerCase() + ".reason";
                result = new Fired(trigger, mode, Component.translatable(key, threshold));
            }
        }
        return result;
    }

    private boolean isMet(Trigger trigger, int threshold, LocalPlayer player) {
        return switch (trigger) {
            case DEATH -> player.isDeadOrDying() || this.respawned;
            case HEALTH -> player.getHealth() <= threshold || this.respawned;
            case HUNGER -> player.getFoodData().getFoodLevel() <= threshold;
            case TIME -> this.ticks >= threshold * 60L * 20L;
            case ITEM_PICKUP -> this.ticksSincePickup >= threshold * 20L;
            case DURABILITY -> isWornOut(player.getMainHandItem(), threshold) || isWornOut(player.getOffhandItem(), threshold);
        };
    }

    private static boolean isWornOut(ItemStack stack, int threshold) {
        return stack.isDamageableItem() && stack.getMaxDamage() - stack.getDamageValue() <= threshold;
    }

    private static int countItems(LocalPlayer player) {
        Inventory inventory = player.getInventory();
        int count = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            count += inventory.getItem(i).getCount();
        }
        return count;
    }

}
