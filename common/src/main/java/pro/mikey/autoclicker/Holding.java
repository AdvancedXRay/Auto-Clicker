package pro.mikey.autoclicker;

import net.minecraft.client.KeyMapping;

public class Holding {
    private final KeyMapping key;
    Config.SharedConfig config;
    private int spamTicks;

    public Holding(KeyMapping key, Config.SharedConfig config) {
        this.config = config;
        this.key = key;
    }

    public boolean isRespectCooldown() {
        return this.config instanceof Config.LeftMouseConfig && ((Config.LeftMouseConfig) this.config).isRespectCooldown();
    }

    public void setRespectCooldown(boolean respectCooldown) {
        if (!(this.config instanceof Config.LeftMouseConfig)) {
            return;
        }

        ((Config.LeftMouseConfig) this.config).setRespectCooldown(respectCooldown);
    }

    public boolean isRespectShield() {
        return this.config instanceof Config.LeftMouseConfig && ((Config.LeftMouseConfig) this.config).isRespectShield();
    }

    public void setRespectShield(boolean respectShield) {
        if (!(this.config instanceof Config.LeftMouseConfig)) {
            return;
        }

        ((Config.LeftMouseConfig) this.config).setRespectShield(respectShield);
    }

    public KeyMapping getKey() {
        return this.key;
    }

    public boolean isActive() {
        return this.config.isActive();
    }

    public void setActive(boolean active) {
        this.config.setActive(active);
        if (!active) {
            // The tick handler stops touching this key once inactive, so release it here or it stays held
            this.key.setDown(false);
        }
    }

    public boolean isSpamming() {
        return this.config.isSpamming();
    }

    public void setSpamming(boolean spamming) {
        this.config.setSpamming(spamming);
    }

    public int getSpeed() {
        return this.config.getCpt();
    }

    public void setSpeed(int speed) {
        this.config.setCpt(speed);
    }

    /**
     * Advances the spam timer and logically determines if a click should be sent this tick.
     * @return true if a click should be sent this tick, false otherwise
     */
    public boolean tickSpam() {
        int period = Math.max(2, this.config.getCpt());
        this.spamTicks = (this.spamTicks + 1) % period;
        return this.spamTicks == 0;
    }

    public static class AttackHolding extends Holding {

        public AttackHolding(KeyMapping key, Config.LeftMouseConfig config) {
            super(key, config);
        }

        public boolean isMobMode() {
            return ((Config.LeftMouseConfig) this.config).isMobMode();
        }

        public void setMobMode(boolean mobMode) {
            ((Config.LeftMouseConfig) this.config).setMobMode(mobMode);
        }
    }
}
