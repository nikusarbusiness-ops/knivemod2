package at.knifemod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.Random;

public class KnifeMod implements ClientModInitializer {
    private static final Random RANDOM = new Random();
    private static Anims.Anim current;
    private static long start;
    private static int last = -1, slot, material;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("knifemod", "main"));
        KeyBinding inspect = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.knifemod.inspect", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, category));
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.knifemod.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new KnifeScreen());
            if (client.player == null) {
                current = null;
                return;
            }
            int heldSlot = client.player.getInventory().getSelectedSlot();
            int held = Config.material(client.player.getMainHandStack());
            while (inspect.wasPressed()) {
                if (held < 0 || Config.INSTANCE.style[held] < 0) continue;
                // Erneutes Drücken hängt fließend die nächste Combo an
                int i = RANDOM.nextInt(Anims.COUNT);
                if (i == last) i = (i + 1) % Anims.COUNT;
                last = i;
                blendFrom(pose());
                current = Anims.ALL[Config.INSTANCE.style[held]][i];
                start = System.nanoTime();
                slot = heldSlot;
                material = held;
            }
            // Abbrechen bei Angriff oder Itemwechsel
            if (current != null && (client.player.handSwinging || heldSlot != slot || held != material)) {
                blendFrom(pose());
                current = null;
            }
        });
    }

    private static final float BLEND = 0.18f;
    private static float[] from = new float[Anims.N];
    private static long blendStart;

    private static void blendFrom(float[] pose) {
        from = pose;
        // Ganze Umdrehungen weglassen, damit nichts zurückdreht
        for (int c = Anims.RX; c < Anims.N; c++) from[c] -= 360 * Math.round(from[c] / 360);
        blendStart = System.nanoTime();
    }

    /** Aktuelle Pose inklusive weichem Übergang. */
    public static float[] pose() {
        float[] out = new float[Anims.N];
        if (current != null) {
            float t = (System.nanoTime() - start) / 1_000_000_000f;
            if (t >= current.length()) current = null;
            else current.sample(t, out);
        }
        float k = (System.nanoTime() - blendStart) / 1_000_000_000f / BLEND;
        if (k < 1) {
            float w = 1 - k * k * (3 - 2 * k);
            for (int c = 0; c < Anims.N; c++) out[c] += from[c] * w;
        }
        return out;
    }
}
