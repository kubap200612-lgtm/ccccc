package pl.creators.totempop;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class TotemPopScreen extends Screen {
    private static final float[] SPEEDS = {0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f};
    private static final int[] SIZES = {50, 75, 100, 125, 150, 175, 200};
    private static final int[] VOLUMES = {25, 50, 75, 100};
    private static final int PER_PAGE = 6;

    private final Screen parent;
    private int page = 0;

    public TotemPopScreen(Screen parent) {
        super(Text.literal("Totem Pop Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        TotemPopConfig cfg = TotemPopConfig.INSTANCE;
        int cw = 150, gap = 4;
        int left = this.width / 2 - cw - gap / 2;
        int right = this.width / 2 + gap / 2;
        int y = 22;

        // --- rząd 1: animacja + prędkość ---
        TotemAnimation anim = TotemAnimation.byName(cfg.animation);
        addDrawableChild(ButtonWidget.builder(Text.literal("Animacja: " + anim.label), b -> {
            cfg.animation = anim.next().name();
            changed();
        }).dimensions(left, y, cw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Animation speed: " + fmt(cfg.speed) + "x"), b -> {
            cfg.speed = nextFloat(SPEEDS, cfg.speed);
            changed();
        }).dimensions(right, y, cw, 20).build());
        y += 24;

        // --- rząd 2: rozmiar + głośność ---
        addDrawableChild(ButtonWidget.builder(Text.literal("Rozmiar: " + cfg.size + "%"), b -> {
            cfg.size = nextInt(SIZES, cfg.size);
            changed();
        }).dimensions(left, y, cw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Głośność: " + cfg.volume + "%"), b -> {
            cfg.volume = nextInt(VOLUMES, cfg.volume);
            changed();
        }).dimensions(right, y, cw, 20).build());
        y += 24;

        // --- rząd 3: piosenka ---
        addDrawableChild(ButtonWidget.builder(onOff("Play full song", cfg.playFullSong), b -> {
            cfg.playFullSong = !cfg.playFullSong;
            changed();
        }).dimensions(left, y, cw, 20).build());
        addDrawableChild(ButtonWidget.builder(onOff("Stop poprzedniej", cfg.stopPrevious), b -> {
            cfg.stopPrevious = !cfg.stopPrevious;
            changed();
        }).dimensions(right, y, cw, 20).build());
        y += 24;

        // --- rząd 4: wszystkie ---
        List<TotemSounds.SoundOption> all = TotemSounds.all();
        addDrawableChild(ButtonWidget.builder(Text.literal("Enable every song"), b -> {
            cfg.enabledSounds.clear();
            for (TotemSounds.SoundOption o : all) cfg.enabledSounds.add(o.id());
            changed();
        }).dimensions(left, y, cw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Disable every song"), b -> {
            cfg.enabledSounds.clear();
            changed();
        }).dimensions(right, y, cw, 20).build());
        y += 28;

        // --- lista dźwięków (strony) ---
        int pages = Math.max(1, (all.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.floorMod(page, pages);
        for (int i = 0; i < PER_PAGE; i++) {
            int idx = page * PER_PAGE + i;
            if (idx >= all.size()) break;
            TotemSounds.SoundOption o = all.get(idx);
            boolean on = cfg.enabledSounds.contains(o.id());
            int bx = (i % 2 == 0) ? left : right;
            int by = y + (i / 2) * 24;
            addDrawableChild(ButtonWidget.builder(onOff(String.format("%03d_%s", idx + 1, o.label()), on), b -> {
                if (cfg.enabledSounds.contains(o.id())) cfg.enabledSounds.remove(o.id());
                else cfg.enabledSounds.add(o.id());
                changed();
            }).dimensions(bx, by, cw, 20).build());
        }
        y += 3 * 24 + 4;

        // --- strony + test ---
        final int pagesF = pages;
        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> {
            page = Math.floorMod(page - 1, pagesF);
            clearAndInit();
        }).dimensions(left, y, 30, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> {
            page = Math.floorMod(page + 1, pagesF);
            clearAndInit();
        }).dimensions(left + cw - 30, y, 30, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("▶ Test popu").formatted(Formatting.GOLD), b -> {
            TotemPopAnimator.start(new ItemStack(Items.TOTEM_OF_UNDYING));
            TotemSounds.playPopSound();
        }).dimensions(right, y, cw, 20).build());
        y += 24;

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(this.width / 2 - 100, y, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 8, 0xFFFFFF);
        int pages = Math.max(1, (TotemSounds.all().size() + PER_PAGE - 1) / PER_PAGE);
        int y = 22 + 24 * 4 + 4 + 3 * 24 + 4;
        int left = this.width / 2 - 150 - 2;
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Strona " + (page + 1) + "/" + pages), left + 75, y + 6, 0xAAAAAA);
        // animacja testowa rysowana NAD menu
        TotemPopAnimator.render(context);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        TotemPopConfig.save();
        if (this.client != null) this.client.setScreen(parent);
    }

    private void changed() {
        TotemPopConfig.save();
        clearAndInit();
    }

    private static Text onOff(String name, boolean on) {
        MutableText t = Text.literal(name + ": ");
        return t.append(Text.literal(on ? "ON" : "OFF").formatted(on ? Formatting.GREEN : Formatting.RED));
    }

    private static String fmt(float f) {
        return (f == (int) f) ? String.valueOf((int) f) : String.valueOf(f);
    }

    private static float nextFloat(float[] arr, float cur) {
        for (int i = 0; i < arr.length; i++) if (Math.abs(arr[i] - cur) < 0.001f) return arr[(i + 1) % arr.length];
        return 1.0f;
    }

    private static int nextInt(int[] arr, int cur) {
        for (int i = 0; i < arr.length; i++) if (arr[i] == cur) return arr[(i + 1) % arr.length];
        return arr[arr.length - 1] >= 100 ? 100 : arr[0];
    }
}
