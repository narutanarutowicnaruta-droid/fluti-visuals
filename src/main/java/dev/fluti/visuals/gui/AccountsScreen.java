package dev.fluti.visuals.gui;

import dev.fluti.visuals.config.ConfigManager;
import dev.fluti.visuals.config.Lang;
import dev.fluti.visuals.feature.Accounts;
import dev.fluti.visuals.feature.Opts;
import dev.fluti.visuals.feature.SoundLibrary;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Екран «Акаунти»: список до 4 нікнеймів, нижче поле вводу й кнопка «Додати». */
public class AccountsScreen extends Screen {
    private static final int W = 300, H = 282, ROW = 22, GAP = 4;
    private final Screen parent;
    private TextFieldWidget field;
    private String msg = "";
    private long msgUntil;

    public AccountsScreen(Screen parent) {
        super(Text.literal("Accounts"));
        this.parent = parent;
    }

    private int px() { return (width - W) / 2; }
    private int py() { return (height - H) / 2; }

    @Override protected void init() {
        int x = px(), y = py();
        field = new TextFieldWidget(textRenderer, x + 10, y + 226, W - 20 - 76, 20, Text.literal("nick"));
        field.setMaxLength(16);
        field.setPlaceholder(Text.literal(Lang.get("acc.ph")));
        addDrawableChild(field);
        addDrawableChild(ButtonWidget.builder(Text.literal(Lang.get("acc.add")), b -> addAccount())
                .dimensions(x + W - 10 - 70, y + 226, 70, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(Lang.get("acc.back")), b -> close())
                .dimensions(x + W / 2 - 40, y + 254, 80, 20).build());
    }

    private void addAccount() {
        int r = Accounts.add(field.getText());
        msg = Lang.get(switch (r) { case 0 -> "acc.added"; case 1 -> "acc.bad"; case 2 -> "acc.full"; default -> "acc.dup"; });
        msgUntil = System.currentTimeMillis() + 3500;
        if (r == 0) field.setText("");
        SoundLibrary.ui(r == 0 ? "block.amethyst_block.chime" : "block.note_block.bass", r == 0 ? 1.6f : 0.8f, 0.5f);
    }

    private String rowName(int i) { return i == 0 ? Accounts.originalName() : ConfigManager.get().accounts.get(i - 1); }

    private boolean rowActive(int i) {
        return i == 0 ? Accounts.originalActive() : !Accounts.originalActive() && rowName(i).equals(Accounts.currentName());
    }

    @Override public void renderBackground(DrawContext ctx, int mx, int my, float d) { FlutiTitleScreen.swirl(ctx, width, height); }

    @Override public void render(DrawContext ctx, int mx, int my, float d) {
        renderBackground(ctx, mx, my, d);
        int x = px(), y = py(), acc = Opts.accent(ConfigManager.get().theme);
        ctx.fill(x - 1, y - 1, x + W + 1, y + H + 1, Opts.dim(acc, 0.7f));
        ctx.fill(x, y, x + W, y + H, 0xE6140A28);
        var tr = textRenderer;
        ctx.drawCenteredTextWithShadow(tr, Lang.get("acc.title"), width / 2, y + 8, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(tr, Lang.get("acc.warn1"), width / 2, y + 22, 0xFF9988BB);
        ctx.drawCenteredTextWithShadow(tr, Lang.get("acc.warn2"), width / 2, y + 32, 0xFF9988BB);
        ctx.drawText(tr, Lang.get("acc.current") + ": " + Accounts.currentName(), x + 10, y + 46, 0xFFE8D8FF, true);

        int n = 1 + ConfigManager.get().accounts.size();
        for (int i = 0; i < n; i++) {
            int ry = y + 60 + i * (ROW + GAP);
            boolean hov = mx >= x + 10 && mx <= x + W - 10 && my >= ry && my <= ry + ROW;
            boolean on = rowActive(i);
            int edge = on ? 0xFF3DDC84 : hov ? acc : 0xFF4A3380;
            ctx.fill(x + 11, ry, x + W - 11, ry + ROW, on ? 0xB014261D : hov ? 0xC02E1E4A : 0xB0221638);
            ctx.fill(x + 10, ry + 1, x + W - 10, ry + ROW - 1, on ? 0xB014261D : hov ? 0xC02E1E4A : 0xB0221638);
            ctx.fill(x + 11, ry, x + W - 11, ry + 1, edge); ctx.fill(x + 11, ry + ROW - 1, x + W - 11, ry + ROW, edge);
            ctx.fill(x + 10, ry + 1, x + 11, ry + ROW - 1, edge); ctx.fill(x + W - 11, ry + 1, x + W - 10, ry + ROW - 1, edge);
            String label = (i == 0 ? Lang.get("acc.default") + ": " : "") + rowName(i);
            ctx.drawText(tr, tr.trimToWidth(label, W - 110), x + 18, ry + 7, 0xFFFFFFFF, false);
            if (on) ctx.drawText(tr, Lang.get("acc.active"), x + W - (i == 0 ? 18 : 34) - tr.getWidth(Lang.get("acc.active")), ry + 7, 0xFF3DDC84, false);
            if (i > 0) ctx.drawText(tr, "x", x + W - 22, ry + 7, 0xFFFF6060, false);
        }
        ctx.drawText(tr, Lang.get("acc.count") + " " + ConfigManager.get().accounts.size() + "/" + Accounts.MAX, x + W - 10 - tr.getWidth(Lang.get("acc.count") + " 0/4"), y + 194, 0xFF9999AA, false);
        if (System.currentTimeMillis() < msgUntil) ctx.drawText(tr, tr.trimToWidth(msg, W - 20), x + 10, y + 208, 0xFFFFD27A, true);
        super.render(ctx, mx, my, d);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        double mx = click.x(), my = click.y();
        int x = px(), y = py(), n = 1 + ConfigManager.get().accounts.size();
        for (int i = 0; i < n; i++) {
            int ry = y + 60 + i * (ROW + GAP);
            if (mx >= x + 10 && mx <= x + W - 10 && my >= ry && my <= ry + ROW) {
                if (i > 0 && mx >= x + W - 28) {
                    Accounts.remove(rowName(i));
                    SoundLibrary.ui("block.glass.break", 1.6f, 0.3f);
                } else {
                    if (i == 0) Accounts.useOriginal(); else Accounts.use(rowName(i));
                    SoundLibrary.ui("block.amethyst_block.chime", 1.8f, 0.5f);
                }
                return true;
            }
        }
        return false;
    }

    @Override public void close() { client.setScreen(parent); }
}
