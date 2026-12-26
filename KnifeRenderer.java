package at.knifemod;

import at.knifemod.mixin.HeldItemRendererInvoker;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import java.util.HashMap;
import java.util.Map;

public final class KnifeRenderer {
    private static final Map<String, ItemStack> PARTS = new HashMap<>();
    private static final String[] PREFIX = {"", "karambit_", "knife_", "dagger_", "kunai_"};
    // Position der Faust im Bild
    private static final float HAND_X = 0.42f, HAND_Y = -0.30f, HAND_Z = -0.80f;
    // Haltung je Typ: rx, ry, rz
    private static final float[][] REST = {
            {-12, -20, 14}, {-14, -28, 22}, {-16, -30, 20}, {-16, -30, 20}, {-16, -28, 24}};
    // Modellpunkt in der Faust bzw. Drehpunkt für Spins (x, y in Modellpixeln)
    private static final float[][] GRIP = {{8.65f, 2.5f}, {8.1f, 13}, {8, 6.5f}, {8, 6.5f}, {8, 6.8f}};
    private static final float[][] PIVOT = {{8, 8}, {8, 8}, {8, 6.5f}, {8, 8}, {8, 2.2f}};
    private static final float SCALE = 0.56f;

    // Angriffs-Combo: vier Schläge im Wechsel
    private static int combo = 3;
    private static float lastSwing;
    private static long lastHit;

    public static void render(HeldItemRenderer renderer, AbstractClientPlayerEntity player, Hand hand, int type,
                              int material, float swing, float equip, MatrixStack matrices,
                              OrderedRenderCommandQueue queue, int light) {
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        int side = arm == Arm.RIGHT ? 1 : -1;
        boolean main = hand == Hand.MAIN_HAND;
        float[] p = main ? KnifeMod.pose() : new float[Anims.N];
        if (main) {
            if (swing > 0 && (lastSwing == 0 || swing < lastSwing - 0.3f)) {
                long now = System.currentTimeMillis();
                combo = now - lastHit > 1500 ? 0 : (combo + 1) % 4;
                lastHit = now;
            }
            lastSwing = swing;
        }

        float hit = (float) Math.sin(Math.sqrt(swing) * Math.PI);
        float arc = (float) Math.sin(swing * Math.PI);
        float sx = 0, sy = 0, sz = 0, srx = 0, sry = 0, srz = 0;
        switch (main ? combo : 0) {
            case 0 -> { sx = -0.28f * hit; sy = 0.05f * arc; sry = 30 * hit; srx = -45 * hit; srz = 40 * hit; }
            case 1 -> { sx = -0.34f * hit + 0.2f * arc; sy = 0.1f * hit; sry = -35 * hit; srx = -30 * hit; srz = -65 * hit; }
            case 2 -> { sx = -0.2f * hit; sy = 0.12f * hit; sz = -0.35f * hit; srx = -55 * hit; }
            default -> { sx = -0.14f * hit; sy = 0.22f * arc - 0.12f * hit; srx = -85 * hit; srz = 15 * hit; }
        }

        matrices.push();
        matrices.translate(side * (HAND_X + p[Anims.HX] + sx),
                HAND_Y + p[Anims.HY] + sy - 0.6f * equip,
                HAND_Z + sz);
        rotateY(matrices, side * sry);
        rotateX(matrices, p[Anims.HRX] + srx);
        rotateZ(matrices, side * (p[Anims.HRZ] + srz));

        if (!player.isInvisible()) arm(renderer, arm, side, matrices, queue, light);

        float[] r = REST[type], g = GRIP[type], v = PIVOT[type];
        matrices.translate(side * p[Anims.X], p[Anims.Y], p[Anims.Z] + 0.01f);
        rotateY(matrices, side * (r[1] + p[Anims.RY]));
        rotateX(matrices, r[0] + p[Anims.RX]);
        rotateZ(matrices, side * r[2]);
        matrices.translate((v[0] - g[0]) * SCALE / 16f, (v[1] - g[1]) * SCALE / 16f, 0);
        // Butterfly: Griff B bleibt in der Hand, die Klinge schwingt um ihn herum
        rotateZ(matrices, side * (p[Anims.RZ] - (type == 0 ? p[Anims.B] : 0)));
        matrices.scale(SCALE, SCALE, SCALE);
        matrices.translate(-(v[0] - 8) / 16f, -(v[1] - 8) / 16f, 0);

        String mat = Config.MATERIALS[material];
        if (type == 0) {
            part(renderer, player, "bali_blade_" + mat, matrices, queue, light);
            handle(renderer, player, "bali_handle_a", -0.65f, side * p[Anims.A], 0.002f, matrices, queue, light);
            handle(renderer, player, "bali_handle_b", 0.65f, side * p[Anims.B], -0.002f, matrices, queue, light);
        } else {
            part(renderer, player, PREFIX[type] + mat, matrices, queue, light);
        }
        matrices.pop();
    }

    /** Vanilla-Arm so platzieren, dass die Faust genau am Griff sitzt. */
    private static void arm(HeldItemRenderer renderer, Arm arm, int side, MatrixStack matrices,
                            OrderedRenderCommandQueue queue, int light) {
        matrices.push();
        // Unterarm kommt von unten rechts
        rotateY(matrices, side * 32);
        rotateX(matrices, -62);
        rotateY(matrices, side * 20);
        matrices.scale(0.68f, 0.68f, 0.68f);
        matrices.translate(side * 6.7f / 16f, -10.4f / 16f, 0);
        // Die festen Transformationen von renderArm wieder aufheben (umgekehrte Reihenfolge)
        matrices.translate(-side * 0.3f, 1.1f, -0.45f);
        rotateZ(matrices, side * 41);
        rotateX(matrices, -45);
        rotateY(matrices, -92);
        ((HeldItemRendererInvoker) renderer).knifemod$renderArm(matrices, queue, light, arm);
        matrices.pop();
    }

    private static void rotateX(MatrixStack m, float deg) { m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(deg)); }
    private static void rotateY(MatrixStack m, float deg) { m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(deg)); }
    private static void rotateZ(MatrixStack m, float deg) { m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(deg)); }

    private static void handle(HeldItemRenderer renderer, AbstractClientPlayerEntity player, String name, float px,
                               float angle, float z, MatrixStack matrices, OrderedRenderCommandQueue queue, int light) {
        matrices.push();
        matrices.translate(px / 16f, 0, z);
        rotateZ(matrices, angle);
        part(renderer, player, name, matrices, queue, light);
        matrices.pop();
    }

    private static void part(HeldItemRenderer renderer, AbstractClientPlayerEntity player, String name,
                             MatrixStack matrices, OrderedRenderCommandQueue queue, int light) {
        ItemStack stack = PARTS.computeIfAbsent(name, n -> {
            ItemStack s = new ItemStack(Items.STICK);
            s.set(DataComponentTypes.ITEM_MODEL, Identifier.of("knifemod", n));
            return s;
        });
        renderer.renderItem(player, stack, ItemDisplayContext.NONE, matrices, queue, light);
    }
}
