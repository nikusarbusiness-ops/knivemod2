package at.knifemod;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class KnifeScreen extends Screen {
    public KnifeScreen() {
        super(Text.literal("Messer-Menü"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = 32;
        for (int i = 0; i < Config.MATERIALS.length; i++) {
            final int m = i;
            addDrawableChild(ButtonWidget.builder(label(m), button -> {
                Config.INSTANCE.style[m] = next(Config.INSTANCE.style[m]);
                button.setMessage(label(m));
            }).dimensions(x, y + i * 22, 200, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Alle umschalten"), button -> {
            int style = next(Config.INSTANCE.style[0]);
            java.util.Arrays.fill(Config.INSTANCE.style, style);
            clearAndInit();
        }).dimensions(x, y + 7 * 22 + 4, 98, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Fertig"), button -> close())
                .dimensions(x + 102, y + 7 * 22 + 4, 98, 20).build());
    }

    private static int next(int style) {
        return style >= Anims.TYPES.length - 1 ? -1 : style + 1;
    }

    private static Text label(int m) {
        int s = Config.INSTANCE.style[m];
        return Text.literal(Config.LABELS[m] + "-Schwert: " + (s < 0 ? "Schwert" : Anims.TYPES[s]));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 14, 0xFFFFFFFF);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
