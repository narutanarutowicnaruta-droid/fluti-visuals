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
    private static final int W = 350, H = 310, ROW = 25, GAP = 5;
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
        field = new TextFieldWidget(textRenderer, x + 16, y + 252, W - 32 - 82, 24, Text.literal("nick"));
        field.setMaxLength(16);
        field.setPlaceholder(Text.literal(Lang.get("acc.ph")));
        addDrawableChild(field);
        addDrawableChild(ButtonWidget.builder(Text.literal(Lang.get("acc.add")), b -> addAccount())
                .dimensions(x + W - 16 - 74, y + 252, 74, 24).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(Lang.get("acc.back")), b -> close())
                .dimensions(x + W / 2 - 48, y + 280, 96, 24).build());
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
        ctx.fill(x - 3, y - 3, x + W + 3, y + H + 3, 0x66000000);
        ctx.fill(x - 1, y - 1, x + W + 1, y + H + 1, 0xFF2B4059);
        ctx.fillGradient(x, y, x + W, y + H, 0xF0142235, 0xF00C1421);
        ctx.fill(x + 16, y + 42, x + W - 16, y + 43, 0xFF38516D);
        var tr = textRenderer;
        ctx.drawCenteredTextWithShadow(tr, "ACCOUNT MANAGER", width / 2, y + 10, 0xFFF3F7FF);
        ctx.drawCenteredTextWithShadow(tr, Lang.get("acc.warn1") + "  ·  " + Lang.get("acc.warn2"), width / 2, y + 27, 0xFF9AADC4);
        ctx.drawText(tr, Lang.get("acc.current") + ": " + Accounts.currentName(), x + 10, y + 46, 0xFFE8D8FF, true);

        int n = 1 + ConfigManager.get().accounts.size();
        for (int i = 0; i < n; i++) {
            int ry = y + 66 + i * (ROW + GAP);
            boolean hov = mx >= x + 10 && mx <= x + W - 10 && my >= ry && my <= ry + ROW;
            boolean on = rowActive(i);
            int edge = on ? 0xFF3DDC84 : hov ? acc : 0xFF4A3380;
            ctx.fill(x + 12, ry, x + W - 12, ry + ROW, on ? 0xFF174138 : hov ? 0xFF223750 : 0xFF17263A);
            ctx.fill(x + 12, ry, x + 15, ry + ROW, edge);
            String label = (i == 0 ? Lang.get("acc.default") + ": " : "") + rowName(i);
            ctx.drawText(tr, tr.trimToWidth(label, W - 110), x + 22, ry + 8, 0xFFFFFFFF, false);
            if (on) ctx.drawText(tr, Lang.get("acc.active"), x + W - (i == 0 ? 18 : 34) - tr.getWidth(Lang.get("acc.active")), ry + 8, 0xFF55E6B0, false);
            if (i > 0) ctx.drawText(tr, "x", x + W - 22, ry + 8, 0xFFFF7187, false);
        }
        ctx.drawText(tr, Lang.get("acc.count") + " " + ConfigManager.get().accounts.size() + "/" + Accounts.MAX, x + W - 10 - tr.getWidth(Lang.get("acc.count") + " 0/4"), y + 225, 0xFF9999AA, false);
        if (System.currentTimeMillis() < msgUntil) ctx.drawText(tr, tr.trimToWidth(msg, W - 90), x + 10, y + 225, 0xFFFFD27A, true);
        super.render(ctx, mx, my, d);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        double mx = click.x(), my = click.y();
        int x = px(), y = py(), n = 1 + ConfigManager.get().accounts.size();
        for (int i = 0; i < n; i++) {
            int ry = y + 66 + i * (ROW + GAP);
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
