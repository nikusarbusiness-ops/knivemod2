package at.knifemod;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import java.nio.file.*;
import java.util.*;

public final class Config {
    public static final String[] MATERIALS = {"wooden", "stone", "copper", "iron", "golden", "diamond", "netherite"};
    public static final String[] LABELS = {"Holz", "Stein", "Kupfer", "Eisen", "Gold", "Diamant", "Netherit"};

    /** -1 = normales Schwert, sonst 0 Butterfly, 1 Karambit, 2 Messer */
    public int[] style = {0, 0, 0, 0, 0, 0, 0};

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("knifemod.json");
    public static Config INSTANCE = new Config();

    public static void load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            if (c != null && c.style != null && c.style.length == MATERIALS.length) INSTANCE = c;
        } catch (Exception ignored) {
            // Noch keine oder kaputte Datei: Standardwerte
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(INSTANCE));
        } catch (Exception e) {
            System.err.println("[knifemod] Speichern fehlgeschlagen: " + e);
        }
    }

    /** Materialindex eines Vanilla-Schwerts oder -1. */
    public static int material(ItemStack stack) {
        if (stack.isEmpty()) return -1;
        String id = Registries.ITEM.getId(stack.getItem()).toString();
        for (int i = 0; i < MATERIALS.length; i++) {
            if (id.equals("minecraft:" + MATERIALS[i] + "_sword")) return i;
        }
        return -1;
    }
}
