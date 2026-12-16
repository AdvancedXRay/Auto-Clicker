package pro.mikey.autoclicker;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public enum Language {
    HUD_HOLDING("autoclicker-fabric.hud.holding"),
    MSG_HOLDING_KEYS("autoclicker-fabric.msg.holding-keys"),
    MSG_RELEASED_KEYS("autoclicker-fabric.msg.released-keys"),
    GUI_SPEED("autoclicker-fabric.gui.speed"),
    GUI_ACTIVE("autoclicker-fabric.gui.active"),
    GUI_SPAMMING("autoclicker-fabric.gui.spamming"),
    GUI_ATTACK("autoclicker-fabric.gui.attack"),
    GUI_USE("autoclicker-fabric.gui.use"),
    GUI_JUMP("autoclicker-fabric.gui.jump"),
    GUI_RESPECT_COOLDOWN("autoclicker-fabric.gui.respect"),
    GUI_RESPECT_SHIELD("autoclicker-fabric.gui.shield"),
    GUI_MOB_MODE("autoclicker-fabric.gui.mob-mode"),
    GUI_HUD_ENABLED("autoclicker-fabric.gui.hud-enabled"),
    GUI_HUD_LOCATION("autoclicker-fabric.gui.hud-location"),
    GUI_TRIGGERS("autoclicker-fabric.gui.triggers"),
    GUI_TRIGGERS_ENABLED("autoclicker-fabric.gui.triggers-enabled"),
    GUI_TRIGGERS_ON("autoclicker-fabric.gui.triggers-on"),
    GUI_TRIGGERS_OFF("autoclicker-fabric.gui.triggers-off"),
    TRIGGERS_TITLE("autoclicker-fabric.trigger.title"),
    TRIGGER_STOPPED("autoclicker-fabric.trigger.stopped"),
    TRIGGER_CANT_START("autoclicker-fabric.trigger.cant-start"),
    TRIGGER_DISCONNECTED("autoclicker-fabric.trigger.disconnected");

    private final String key;

    Language(String langKey) {
        this.key = langKey;
    }

    // Always a fresh component, callers are free to style it
    public MutableComponent getText(Object... args) {
        return Component.translatable(this.key, args);
    }
}
