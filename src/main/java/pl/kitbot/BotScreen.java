package pl.kitbot;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class BotScreen extends Screen {
    private ButtonWidget toggleBtn;
    private ButtonWidget intervalBtn;

    public BotScreen() {
        super(Text.literal("KitBot"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 55;

        toggleBtn = ButtonWidget.builder(toggleText(), b -> {
            KitBot.setEnabled(!Config.enabled);
            b.setMessage(toggleText());
        }).dimensions(cx - 100, y, 200, 20).build();
        addDrawableChild(toggleBtn);

        y += 28;
        addDrawableChild(ButtonWidget.builder(Text.literal("-5s"), b -> changeInterval(-5))
                .dimensions(cx - 100, y, 40, 20).build());
        intervalBtn = ButtonWidget.builder(intervalText(), b -> {})
                .dimensions(cx - 56, y, 112, 20).build();
        intervalBtn.active = false;
        addDrawableChild(intervalBtn);
        addDrawableChild(ButtonWidget.builder(Text.literal("+5s"), b -> changeInterval(5))
                .dimensions(cx + 60, y, 40, 20).build());

        y += 28;
        addDrawableChild(ButtonWidget.builder(Text.literal("Uruchom cykl teraz"), b -> {
            KitBot.triggerNow();
            toggleBtn.setMessage(toggleText());
            this.close();
        }).dimensions(cx - 100, y, 200, 20).build());

        y += 28;
        addDrawableChild(ButtonWidget.builder(Text.literal("Zamknij"), b -> this.close())
                .dimensions(cx - 100, y, 200, 20).build());
    }

    private void changeInterval(int delta) {
        Config.intervalSeconds = Math.max(10, Math.min(3600, Config.intervalSeconds + delta));
        Config.save();
        intervalBtn.setMessage(intervalText());
    }

    private Text toggleText() {
        return Text.literal("Bot: " + (Config.enabled ? "WLACZONY" : "WYLACZONY"));
    }

    private Text intervalText() {
        return Text.literal("Co " + Config.intervalSeconds + " s");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("KitBot (/kit -> /sklep)"),
                this.width / 2, this.height / 2 - 80, 0xFFFFFFFF);
        String status = KitBot.isRunning() ? "Status: cykl w toku" : "Status: czeka na nastepny cykl";
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(status),
                this.width / 2, this.height / 2 + 62, 0xFFAAAAAA);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
