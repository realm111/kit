package pl.kitbot;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.registry.Registries;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;

/**
 * Sciezka:
 * /kit -> ZESTAWY (klik slot 12) -> PODGLAD ZESTAWU (klik slot 50) -> zabierz itemy shiftem -> zamknij
 * /sklep -> SKLEP 3 rzedy (klik slot 11) -> SKLEP 6 rzedow (shift + PPM na refach/koxach/perlach) -> zamknij
 */
public class KitBot {
    enum Stage { IDLE, KIT_MENU, KIT_PREVIEW, KIT_TAKE, SHOP_MENU, SHOP_SELL }

    private static Stage stage = Stage.IDLE;
    private static int countdown = 0;   // ticki do nastepnego cyklu
    private static int wait = 0;        // opoznienie po akcji
    private static int stageTicks = 0;  // czas w obecnym etapie
    private static int cycleTicks = 0;  // czas od startu cyklu
    private static final Map<Integer, Integer> attempts = new HashMap<>();

    public static boolean isRunning() { return stage != Stage.IDLE; }

    public static void setEnabled(boolean on) {
        Config.enabled = on;
        if (on) countdown = 0; // start od razu
        Config.save();
    }

    public static void triggerNow() { countdown = 0; Config.enabled = true; }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.interactionManager == null) { stage = Stage.IDLE; return; }
        if (!Config.enabled) {
            if (stage != Stage.IDLE) abort(mc, "Wylaczono bota.");
            return;
        }
        if (stage != Stage.IDLE) cycleTicks++;
        if (wait > 0) { wait--; return; }

        if (stage == Stage.IDLE) {
            if (countdown > 0) { countdown--; return; }
            start(mc);
            return;
        }
        if (++stageTicks > Config.stageTimeoutTicks) {
            abort(mc, "Timeout na etapie " + stage + ", ponawiam w nastepnym cyklu.");
            return;
        }

        HandledScreen<?> h = mc.currentScreen instanceof HandledScreen<?> hs ? hs : null;

        switch (stage) {
            case KIT_MENU -> {
                if (h != null && title(h).contains(up(Config.kitMenuTitle)) && !title(h).contains(up(Config.kitPreviewTitle))) {
                    click(mc, h, Config.kitMenuSlot, 0, SlotActionType.PICKUP);
                    stage = Stage.KIT_PREVIEW;
                }
            }
            case KIT_PREVIEW -> {
                if (h != null && title(h).contains(up(Config.kitPreviewTitle))) {
                    click(mc, h, Config.kitPreviewSlot, 0, SlotActionType.PICKUP);
                    stage = Stage.KIT_TAKE;
                    wait = Config.actionDelayTicks * 2;
                }
            }
            case KIT_TAKE -> {
                if (h == null) { // okno zamkniete przez serwer - itemy powinny byc w ekwipunku
                    openShop(mc);
                    return;
                }
                int top = topSize(h);
                for (int i = 0; i < top; i++) {
                    if (matches(h.getScreenHandler().slots.get(i).getStack())) {
                        int tries = attempts.merge(i, 1, Integer::sum);
                        if (tries > 3) continue;
                        click(mc, h, i, 0, SlotActionType.QUICK_MOVE); // shift + LPM
                        return;
                    }
                }
                mc.player.closeHandledScreen();
                wait = Config.actionDelayTicks;
                openShop(mc);
            }
            case SHOP_MENU -> {
                if (h != null && title(h).contains(up(Config.shopTitle)) && rows(h) == 3) {
                    click(mc, h, Config.shopMenuSlot, 0, SlotActionType.PICKUP);
                    stage = Stage.SHOP_SELL;
                    attempts.clear();
                    wait = Config.actionDelayTicks * 2;
                }
            }
            case SHOP_SELL -> {
                if (h == null || !title(h).contains(up(Config.shopTitle))) return;
                int top = topSize(h);
                int total = h.getScreenHandler().slots.size();
                for (int i = top; i < total; i++) {
                    if (matches(h.getScreenHandler().slots.get(i).getStack())) {
                        int tries = attempts.merge(i, 1, Integer::sum);
                        if (tries > 3) continue;
                        click(mc, h, i, 1, SlotActionType.QUICK_MOVE); // shift + PPM
                        return;
                    }
                }
                mc.player.closeHandledScreen();
                finish(mc);
            }
            default -> {}
        }
    }

    private static void start(MinecraftClient mc) {
        attempts.clear();
        cycleTicks = 0;
        stageTicks = 0;
        if (mc.currentScreen != null) mc.player.closeHandledScreen();
        mc.getNetworkHandler().sendChatCommand(Config.kitCommand);
        stage = Stage.KIT_MENU;
        wait = Config.actionDelayTicks;
    }

    private static void openShop(MinecraftClient mc) {
        attempts.clear();
        stageTicks = 0;
        mc.getNetworkHandler().sendChatCommand(Config.shopCommand);
        stage = Stage.SHOP_MENU;
        wait = Config.actionDelayTicks;
    }

    private static void finish(MinecraftClient mc) {
        stage = Stage.IDLE;
        countdown = Math.max(0, Config.intervalSeconds * 20 - cycleTicks);
        msg(mc, "Cykl zakonczony. Nastepny za ~" + (countdown / 20) + "s.");
    }

    private static void abort(MinecraftClient mc, String reason) {
        stage = Stage.IDLE;
        countdown = Math.max(0, Config.intervalSeconds * 20 - cycleTicks);
        if (mc.player != null && mc.currentScreen != null) mc.player.closeHandledScreen();
        msg(mc, reason);
    }

    private static void click(MinecraftClient mc, HandledScreen<?> h, int slot, int button, SlotActionType type) {
        if (slot < 0 || slot >= h.getScreenHandler().slots.size()) {
            abort(mc, "Zly numer slotu: " + slot);
            return;
        }
        mc.interactionManager.clickSlot(h.getScreenHandler().syncId, slot, button, type, mc.player);
        stageTicks = 0;
        wait = Config.actionDelayTicks;
    }

    private static boolean matches(ItemStack s) {
        if (s.isEmpty()) return false;
        return Config.items.contains(Registries.ITEM.getId(s.getItem()).toString());
    }

    private static String title(HandledScreen<?> h) { return up(h.getTitle().getString()); }
    private static String up(String s) { return s == null ? "" : s.toUpperCase(); }

    private static int rows(HandledScreen<?> h) {
        return h.getScreenHandler() instanceof GenericContainerScreenHandler g ? g.getRows() : -1;
    }

    /** Liczba slotow samego okna (bez ekwipunku gracza). */
    private static int topSize(HandledScreen<?> h) {
        int r = rows(h);
        return r > 0 ? r * 9 : Math.max(0, h.getScreenHandler().slots.size() - 36);
    }

    private static void msg(MinecraftClient mc, String s) {
        if (mc.player != null) mc.player.sendMessage(Text.literal("[KitBot] " + s), false);
    }
}
