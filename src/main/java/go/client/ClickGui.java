package go.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Left click: toggle. Right click: open settings. On a setting: left = up, right = down. */
public class ClickGui extends Screen {
    private static Config.Module open;
    private static final int W = 130, H = 16;

    public ClickGui() { super(Text.literal("Go Client Locked")); }

    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext ctx, int mx, int my, float delta) {}

    private int left() { return width / 2 - W - 3; }
    private int top() { return 40; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int x = left(), y = top(), accent = Config.accent();
        ctx.drawCenteredTextWithShadow(textRenderer, "Go Client Locked", width / 2, 20, accent);
        for (Config.Module m : Config.MODULES) {
            row(ctx, x, y, mx, my, m.name, m.on ? accent : 0xFFAAAAAA);
            if (m.on) ctx.fill(x, y, x + 2, y + H - 1, accent);
            y += H;
        }
        if (open == null) return;
        int sx = x + W + 6;
        y = top();
        for (Config.Setting s : open.settings) {
            row(ctx, sx, y, mx, my, s.label(), 0xFFFFFFFF);
            y += H;
        }
        if (open == Config.FRIENDLIST) {
            for (String f : Config.FRIENDS) {
                row(ctx, sx, y, mx, my, "x " + f, 0xFF55FF55);
                y += H;
            }
        }
    }

    private void row(DrawContext ctx, int x, int y, int mx, int my, String label, int color) {
        boolean hover = mx >= x && mx < x + W && my >= y && my < y + H;
        ctx.fill(x, y, x + W, y + H - 1, hover ? 0xE0303040 : 0xD0101018);
        ctx.drawTextWithShadow(textRenderer, label, x + 6, y + 4, color);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (my < top()) return false;
        int i = (int) (my - top()) / H, x = left();
        if (mx >= x && mx < x + W && i < Config.MODULES.size()) {
            Config.Module m = Config.MODULES.get(i);
            if (click.button() == 1) open = open == m ? null : m;
            else if (m != Config.THEME) m.on = !m.on;
            else open = m;
            return true;
        }
        if (open != null && mx >= x + W + 6 && mx < x + 2 * W + 6) {
            if (i < open.settings.size()) open.settings.get(i).change(click.button() == 1 ? -1 : 1);
            else if (open == Config.FRIENDLIST) {
                int f = i - open.settings.size();
                if (f < Config.FRIENDS.size()) Config.FRIENDS.remove(Config.FRIENDS.toArray(String[]::new)[f]);
            }
            return true;
        }
        return false;
    }

    @Override
    public void close() {
        Config.save();
        super.close();
    }
}
