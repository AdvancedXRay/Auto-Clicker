package pro.mikey.autoclicker;

import java.util.HashMap;
import java.util.Map;

public class Config {

    private final LeftMouseConfig leftClick;
    private final RightMouseConfig rightClick;
    private final JumpConfig jump;
    private final HudConfig hudConfig;
    private StopTriggersConfig stopTriggers;

    public Config(LeftMouseConfig leftClick, RightMouseConfig rightClick, JumpConfig jump, HudConfig hudConfig) {
        this.leftClick = leftClick;
        this.rightClick = rightClick;
        this.jump = jump;
        this.hudConfig = hudConfig;
    }

    public LeftMouseConfig getLeftClick() {
        return this.leftClick;
    }

    public RightMouseConfig getRightClick() {
        return this.rightClick;
    }

    public JumpConfig getJump() {
        return this.jump;
    }

    public HudConfig getHudConfig(){return this.hudConfig;}

    public StopTriggersConfig getStopTriggers() {
        // Missing from configs written by older versions
        if (this.stopTriggers == null) {
            this.stopTriggers = new StopTriggersConfig();
        }
        return this.stopTriggers;
    }

    @Override
    public String toString() {
        return "Config{" +
                "leftClick=" + this.leftClick +
                ", rightClick=" + this.rightClick +
                ", jump=" + this.jump +
                '}';
    }

    public enum TriggerMode {
        OFF, STOP, DISCONNECT;

        public TriggerMode next() {
            return values()[(this.ordinal() + 1) % values().length];
        }
    }

    public enum Trigger {
        DEATH(TriggerMode.DISCONNECT),
        HEALTH(TriggerMode.DISCONNECT, 14, 1, 1024),
        HUNGER(TriggerMode.DISCONNECT, 3, 0, 20),
        TIME(TriggerMode.DISCONNECT, 10, 1, 100000),
        ITEM_PICKUP(TriggerMode.DISCONNECT, 30, 5, 100000),
        DURABILITY(TriggerMode.DISCONNECT, 10, 1, 100000);

        public final TriggerMode defaultMode;
        public final boolean hasThreshold;
        public final int defaultThreshold, min, max;

        Trigger(TriggerMode defaultMode) {
            this.defaultMode = defaultMode;
            this.hasThreshold = false;
            this.defaultThreshold = this.min = this.max = 0;
        }

        Trigger(TriggerMode defaultMode, int defaultThreshold, int min, int max) {
            this.defaultMode = defaultMode;
            this.hasThreshold = true;
            this.defaultThreshold = defaultThreshold;
            this.min = min;
            this.max = max;
        }

        public int clamp(int value) {
            return Math.clamp(value, this.min, this.max);
        }
    }

    public static class StopTriggersConfig {
        private Boolean enabled;
        private Map<String, TriggerMode> modes;
        private Map<String, Integer> thresholds;

        public boolean isEnabled() {
            return this.enabled == null || this.enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public TriggerMode getMode(Trigger trigger) {
            TriggerMode mode = this.modes == null ? null : this.modes.get(trigger.name());
            return mode == null ? trigger.defaultMode : mode;
        }

        public void setMode(Trigger trigger, TriggerMode mode) {
            if (this.modes == null) this.modes = new HashMap<>();
            this.modes.put(trigger.name(), mode);
        }

        public int getThreshold(Trigger trigger) {
            Integer value = this.thresholds == null ? null : this.thresholds.get(trigger.name());
            return value == null ? trigger.defaultThreshold : trigger.clamp(value);
        }

        public void setThreshold(Trigger trigger, int value) {
            if (this.thresholds == null) this.thresholds = new HashMap<>();
            this.thresholds.put(trigger.name(), trigger.clamp(value));
        }
    }

    public static class HudConfig {
        private boolean enabled;
        private String location;

        public HudConfig(Boolean enabled, String location){
            this.enabled = enabled;
            this.location = location;
        }

        public boolean isEnabled() {
            return this.enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getLocation(){
            return this.location;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        public String toString(){
            return "Config{" +
                    "hudEnabled=" + this.enabled +
                    ", hudLocation=" + this.location +
                    '}';
        }
    }

    public static class LeftMouseConfig extends SharedConfig {
        private boolean respectCooldown;
        private boolean respectShield;
        private boolean mobMode;

        public LeftMouseConfig(boolean active, boolean spamming, int cpt, boolean respectCooldown, boolean respectShield, boolean mobMode) {
            super(active, spamming, cpt);

            this.respectCooldown = respectCooldown;
            this.mobMode = mobMode;
        }

        public boolean isRespectCooldown() {
            return this.respectCooldown;
        }

        public void setRespectCooldown(boolean respectCooldown) {
            this.respectCooldown = respectCooldown;
        }

        public boolean isRespectShield() {
            return this.respectShield;
        }

        public void setRespectShield(boolean respectShield) {
            this.respectShield = respectShield;
        }

        public boolean isMobMode() {
            return this.mobMode;
        }

        public void setMobMode(boolean mobMode) {
            this.mobMode = mobMode;
        }
    }

    public static class RightMouseConfig extends SharedConfig {
        public RightMouseConfig(boolean active, boolean spamming, int cpt) {
            super(active, spamming, cpt);
        }
    }

    public static class JumpConfig extends SharedConfig {
        public JumpConfig(boolean active, boolean spamming, int cpt) {
            super(active, spamming, cpt);
        }
    }

    public static class SharedConfig {
        private boolean active;
        private boolean spamming;
        private int cpt;

        public SharedConfig(boolean active, boolean spamming, int cpt) {
            this.active = active;
            this.spamming = spamming;
            this.cpt = cpt;
        }

        public boolean isActive() {
            return this.active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }

        public boolean isSpamming() {
            return this.spamming;
        }

        public void setSpamming(boolean spamming) {
            this.spamming = spamming;
        }

        public int getCpt() {
            return this.cpt;
        }

        public void setCpt(int cpt) {
            this.cpt = cpt;
        }

        @Override
        public String toString() {
            return "SharedConfig{" +
                    "active=" + this.active +
                    ", spamming=" + this.spamming +
                    ", cpt=" + this.cpt +
                    '}';
        }
    }
}
