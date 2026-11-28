package pl.kitbot;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("kitbot.json");

    /** Czy bot jest wlaczony (powtarza cykl). */
    public static boolean enabled = false;
    /** Co ile sekund powtarzac caly cykl. */
    public static int intervalSeconds = 65;
    /** Opoznienie miedzy klikniecami (w tickach, 20 = 1s). */
    public static int actionDelayTicks = 8;
    /** Max czas na jeden etap zanim bot przerwie cykl (ticki). */
    public static int stageTimeoutTicks = 100;

    public static String kitCommand = "kit";
    public static String shopCommand = "sklep";

    public static int kitMenuSlot = 12;       // beczka w oknie ZESTAWY
    public static int kitPreviewSlot = 50;    // zielony item w oknie PODGLAD ZESTAWU
    public static int shopMenuSlot = 11;      // sztabka zlota w oknie SKLEP (3 rzedy)

    public static String kitMenuTitle = "ZESTAWY";
    public static String kitPreviewTitle = "PODGL";
    public static String shopTitle = "SKLEP";

    /** Itemy zabierane z kitu i sprzedawane (refy, koxy, perly). */
    public static List<String> items = new ArrayList<>(List.of(
            "minecraft:golden_apple",
            "minecraft:enchanted_golden_apple",
            "minecraft:ender_pearl"
    ));

    public static void load() {
        try {
            if (Files.exists(PATH)) {
                Data d = GSON.fromJson(Files.readString(PATH), Data.class);
                if (d != null) d.apply();
            } else {
                save();
            }
        } catch (Exception e) {
            System.err.println("[KitBot] Blad wczytywania configu: " + e);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(Data.from()));
        } catch (Exception e) {
            System.err.println("[KitBot] Blad zapisu configu: " + e);
        }
    }

    private static class Data {
        boolean enabled;
        int intervalSeconds, actionDelayTicks, stageTimeoutTicks, kitMenuSlot, kitPreviewSlot, shopMenuSlot;
        String kitCommand, shopCommand, kitMenuTitle, kitPreviewTitle, shopTitle;
        List<String> items;

        static Data from() {
            Data d = new Data();
            d.enabled = Config.enabled;
            d.intervalSeconds = Config.intervalSeconds;
            d.actionDelayTicks = Config.actionDelayTicks;
            d.stageTimeoutTicks = Config.stageTimeoutTicks;
            d.kitMenuSlot = Config.kitMenuSlot;
            d.kitPreviewSlot = Config.kitPreviewSlot;
            d.shopMenuSlot = Config.shopMenuSlot;
            d.kitCommand = Config.kitCommand;
            d.shopCommand = Config.shopCommand;
            d.kitMenuTitle = Config.kitMenuTitle;
            d.kitPreviewTitle = Config.kitPreviewTitle;
            d.shopTitle = Config.shopTitle;
            d.items = Config.items;
            return d;
        }

        void apply() {
            // bot zawsze startuje wylaczony po uruchomieniu gry
            Config.enabled = false;
            if (intervalSeconds > 0) Config.intervalSeconds = intervalSeconds;
            if (actionDelayTicks > 0) Config.actionDelayTicks = actionDelayTicks;
            if (stageTimeoutTicks > 0) Config.stageTimeoutTicks = stageTimeoutTicks;
            Config.kitMenuSlot = kitMenuSlot;
            Config.kitPreviewSlot = kitPreviewSlot;
            Config.shopMenuSlot = shopMenuSlot;
            if (kitCommand != null) Config.kitCommand = kitCommand;
            if (shopCommand != null) Config.shopCommand = shopCommand;
            if (kitMenuTitle != null) Config.kitMenuTitle = kitMenuTitle;
            if (kitPreviewTitle != null) Config.kitPreviewTitle = kitPreviewTitle;
            if (shopTitle != null) Config.shopTitle = shopTitle;
            if (items != null) Config.items = items;
        }
    }
}
