package pro.mikey.autoclicker;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import pro.mikey.autoclicker.Config.Trigger;

public class StopTriggersScreen extends Screen {
    private static final Trigger[] ROWS = {
            Trigger.HUNGER, Trigger.HEALTH, Trigger.TIME, Trigger.ITEM_PICKUP, Trigger.DURABILITY, Trigger.DEATH
    };
    private static final int ROW_HEIGHT = 24;

    private final Screen parent;

    public StopTriggersScreen(Screen parent) {
        super(Language.TRIGGERS_TITLE.getText());
        this.parent = parent;
    }

    private int rowY(int row) {
        return this.height / 2 - 70 + row * ROW_HEIGHT;
    }

    private static String key(Trigger trigger) {
        return "autoclicker-fabric.trigger." + trigger.name().toLowerCase();
    }

    private static Component modeText(Config.TriggerMode mode) {
        return Component.translatable("autoclicker-fabric.trigger-mode." + mode.name().toLowerCase());
    }

    @Override
    protected void init() {
        int x = this.width / 2;
        Config.StopTriggersConfig config = AutoClicker.getInstance().getConfig().getStopTriggers();

        for (int i = 0; i < ROWS.length; i++) {
            Trigger trigger = ROWS[i];
            Tooltip tooltip = Tooltip.create(Component.translatable(key(trigger) + ".help"));

            if (trigger.hasThreshold) {
                EditBox box = new EditBox(this.font, x, rowY(i), 45, 20, Component.translatable(key(trigger)));
                box.setValue(String.valueOf(config.getThreshold(trigger)));
                box.setResponder(s -> {
                    try {
                        config.setThreshold(trigger, Integer.parseInt(s));
                        AutoClicker.getInstance().saveConfig();
                    } catch (NumberFormatException ignored) {
                        // Keep the last valid value while the user is typing
                    }
                });
                box.setTooltip(tooltip);
                this.addRenderableWidget(box);
            }

            this.addRenderableWidget(Button.builder(modeText(config.getMode(trigger)), button -> {
                        config.setMode(trigger, config.getMode(trigger).next());
                        button.setMessage(modeText(config.getMode(trigger)));
                        AutoClicker.getInstance().saveConfig();
                    })
                    .bounds(x + 50, rowY(i), 100, 20)
                    .tooltip(tooltip)
                    .build());
        }

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
                .bounds(x - 65, rowY(ROWS.length) + 12, 130, 20)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        super.extractRenderState(context);

        int x = this.width / 2;
        context.text(this.font, this.title.getVisualOrderText(), x - this.font.width(this.title) / 2, rowY(0) - 26, 0xFFFFFFFF);
        for (int i = 0; i < ROWS.length; i++) {
            context.text(this.font, Component.translatable(key(ROWS[i])).getVisualOrderText(), x - 150, rowY(i) + 6, 0xFFFFFFFF);
        }
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
