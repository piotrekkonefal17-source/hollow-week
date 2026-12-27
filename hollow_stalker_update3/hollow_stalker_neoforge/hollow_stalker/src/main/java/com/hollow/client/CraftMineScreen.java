package com.hollow.client;

import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.neoforged.neoforge.client.gui.ModListScreen;

public class CraftMineScreen extends Screen {
    private static final long START = Util.getMillis();
    private static final String[] MORSE = {"- .... . / ... -.- -.-- / .. ...", ".-. . -.. .-.-.- / - .... .", ".-- --- .-. .-.. -.. / .. ... / --. .-. . . -. .-.-.-"};

    public CraftMineScreen() { super(Component.literal("CraftMine")); }

    @Override
    protected void init() {
        int y = height / 2 - 20;
        add("Singleplayer", y, () -> minecraft.setScreen(new SelectWorldScreen(this)));
        add("Multiplayer", y + 24, () -> minecraft.setScreen(new JoinMultiplayerScreen(this)));
        add("Mods", y + 48, () -> minecraft.setScreen(new ModListScreen(this)));
        add("Options", y + 72, () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        add("Quit Game", y + 96, () -> minecraft.stop());
    }

    private void add(String label, int y, Runnable action) {
        addRenderableWidget(new BreakingButton(width / 2 - 100, y, label, action));
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float time = (Util.getMillis() - START) / 1000F;
        float dark = Math.min(1, time / 45F);   // the sky turns over 45 seconds
        g.fillGradient(0, 0, width, height,
            FastColor.ARGB32.lerp(dark, 0xFF78A7FF, 0xFF050000),
            FastColor.ARGB32.lerp(dark, 0xFFC0D8FF, 0xFF6B0505));

        int cloud = FastColor.ARGB32.lerp(dark, 0xCCFFFFFF, 0xDD080000);
        for (int i = 0; i < 6; i++) {
            int x = (int) ((i * 137 + time * (6 + i)) % (width + 120)) - 100;
            int y = height / 2 + (i * 53) % (height / 2);
            g.fill(x, y, x + 70, y + 10, cloud);
            g.fill(x + 14, y - 8, x + 50, y, cloud);
        }

        // the world hangs upside down from the top of the screen
        int b = 12;
        for (int col = 0; col * b < width; col++) {
            int x = col * b;
            int depth = 4 + (int) Math.round(Math.sin(col * 0.23) * 1.6 + Math.sin(col * 0.61));
            for (int row = 0; row < depth; row++) {
                int color = row == depth - 1 ? 0xFF4C9A2A : row >= depth - 3 ? 0xFF7A5230 : 0xFF6E6E6E;
                block(g, x, row * b, b, color);
            }
            if (col % 9 == 4) {                  // hanging trees
                int base = depth * b;
                for (int i = 0; i < 3; i++) block(g, x, base + i * b, b, 0xFF5B3F22);
                for (int dx = -2; dx <= 2; dx++)
                    for (int dy = 3; dy <= 5; dy++)
                        if (Math.abs(dx) + Math.abs(dy - 4) < 3) block(g, x + dx * b, base + dy * b, b, 0xFF2F6B1F);
            }
        }
    }

    private static void block(GuiGraphics g, int x, int y, int size, int color) {
        g.fill(x, y, x + size, y + size, color);
        g.fill(x, y, x + size, y + 1, 0x40000000);
        g.fill(x, y, x + 1, y + size, 0x40000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        g.pose().pushPose();
        g.pose().translate(width / 2F, height / 2F - 68, 0);
        g.pose().scale(5, 5, 1);
        g.drawCenteredString(font, "CraftMine", 1, 1, 0xFF000000);
        g.drawCenteredString(font, "CraftMine", 0, 0, 0xFFD8D8D8);
        g.pose().popPose();

        float pulse = 0.75F + 0.05F * (float) Math.sin(Util.getMillis() / 150.0);
        g.pose().pushPose();
        g.pose().translate(width / 2F + 90, height / 2F - 36, 100);
        g.pose().mulPose(Axis.ZP.rotationDegrees(-12));
        g.pose().scale(pulse, pulse, 1);
        for (int i = 0; i < MORSE.length; i++) g.drawCenteredString(font, MORSE[i], 0, i * 10 - 10, 0xFFFFFF00);
        g.pose().popPose();
    }

    private static class BreakingButton extends AbstractButton {
        private final Runnable action;
        private float crack;
        private long last = Util.getMillis();

        BreakingButton(int x, int y, String label, Runnable action) {
            super(x, y, 200, 20, Component.literal(label));
            this.action = action;
        }

        @Override
        public void onPress() { action.run(); }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            long now = Util.getMillis();
            float step = Math.min(1, (now - last) / 120F);
            last = now;
            crack = isHovered() ? Math.min(1, crack + step) : Math.max(0, crack - step);
            half(g, true);
            half(g, false);
        }

        // each half slides away, tilts and drops; the label is clipped with it
        private void half(GuiGraphics g, boolean left) {
            int dir = left ? -1 : 1;
            int mid = getX() + 100;
            g.pose().pushPose();
            g.pose().translate(mid + dir * 9 * crack, getY() + 10 + 3 * crack, 0);
            g.pose().mulPose(Axis.ZP.rotationDegrees(dir * 7 * crack));
            int x0 = left ? -100 : 0, x1 = left ? 0 : 100;
            g.fill(x0, -10, x1, 10, 0xFF000000);
            g.fill(x0 + (left ? 1 : 0), -9, x1 - (left ? 0 : 1), 9, isHovered() ? 0xFF8A4A4A : 0xFF6F6F6F);
            if (crack > 0) {                      // jagged edge
                for (int y = -9; y < 9; y += 3) {
                    int tooth = (y + 9) % 6 == 0 ? 3 : 1;
                    g.fill(left ? -tooth : 0, y, left ? 0 : tooth, y + 3, 0xFF1A1A1A);
                }
            }
            var font = net.minecraft.client.Minecraft.getInstance().font;
            String s = getMessage().getString();
            int cut = s.length() / 2;
            String part = left ? s.substring(0, cut) : s.substring(cut);
            int split = -font.width(s) / 2 + font.width(s.substring(0, cut));
            g.drawString(font, part, left ? split - font.width(part) : split, -4, 0xFFFFFF);
            g.pose().popPose();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
