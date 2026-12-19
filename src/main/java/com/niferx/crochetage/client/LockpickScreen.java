package com.niferx.crochetage.client;

import com.niferx.crochetage.LockMath;
import com.niferx.crochetage.LockTarget;
import com.niferx.crochetage.LockpickMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;

public class LockpickScreen extends AbstractContainerScreen<LockpickMenu> {
    private static final int ATTEMPT_COOLDOWN = 4;

    private long lastAttemptTime = Long.MIN_VALUE;
    private long pulseUntil;
    private int pulseColor = 0xFFF4F7FB;

    public LockpickScreen(LockpickMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 84);
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos;
        int y = this.topPos;
        graphics.fill(x - 2, y - 2, x + this.imageWidth + 2, y + this.imageHeight + 2, 0xFF1A120C);
        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFF3A2A1C);
        graphics.fill(x + 4, y + 4, x + this.imageWidth - 4, y + this.imageHeight - 4, 0xFF24180F);

        Component title = this.getTitle();
        graphics.text(this.font, title, x + (this.imageWidth - this.font.width(title)) / 2, y + 8, 0xFFE7D7B8, false);

        LockTarget target = this.menu.target();
        Component difficulty = Component.translatable(target.difficulty().translation());
        graphics.text(this.font, difficulty, x + (this.imageWidth - this.font.width(difficulty)) / 2, y + 20, target.difficulty().color(), false);

        int pins = target.difficulty().pins();
        int done = this.menu.pinsDone();
        int pinSize = 8;
        int pinsWidth = pins * pinSize + (pins - 1) * 4;
        int pinX = x + (this.imageWidth - pinsWidth) / 2;
        for (int i = 0; i < pins; i++) {
            int color = i < done ? 0xFFE6B84A : 0xFF4A4038;
            int px = pinX + i * (pinSize + 4);
            graphics.fill(px, y + 34, px + pinSize, y + 34 + pinSize, color);
        }

        int misses = this.menu.misses();
        int marks = target.difficulty().maxMisses();
        for (int i = 0; i < marks; i++) {
            int color = i < misses ? 0xFFD45A4A : 0xFF4A4038;
            int mark = x + this.imageWidth - 12 - marks * 7 + i * 7;
            graphics.fill(mark, y + 36, mark + 5, y + 41, color);
        }

        int barX = x + 12;
        int barY = y + 50;
        int barWidth = this.imageWidth - 24;
        int barHeight = 12;
        graphics.fill(barX - 1, barY - 1, barX + barWidth + 1, barY + barHeight + 1, 0xFF0C0907);
        graphics.fill(barX, barY, barX + barWidth, barY + barHeight, 0xFF120E0C);

        float center = LockMath.zoneCenter(target.seed(), done);
        float width = target.difficulty().zone();
        int zoneLeft = barX + Math.round((center - width / 2.0f) * barWidth);
        int zoneRight = barX + Math.round((center + width / 2.0f) * barWidth);
        zoneLeft = Math.max(barX, zoneLeft);
        zoneRight = Math.min(barX + barWidth, zoneRight);
        graphics.fill(zoneLeft, barY, zoneRight, barY + barHeight, 0xFF3D8F4A);

        double needle = this.currentNeedle();
        int needleX = barX + (int) Math.round(needle * (barWidth - 1));
        int needleColor = System.currentTimeMillis() < this.pulseUntil ? this.pulseColor : 0xFFF4F7FB;
        graphics.fill(needleX, barY - 2, needleX + 2, barY + barHeight + 2, needleColor);

        Component hint = Component.translatable("crochetage.hint");
        graphics.text(this.font, hint, x + (this.imageWidth - this.font.width(hint)) / 2, y + 68, 0xFFB7A48A, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        this.attempt();
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.isAttemptKey(event)) {
            this.attempt();
            return true;
        }
        return super.keyPressed(event);
    }

    private boolean isAttemptKey(KeyEvent event) {
        if (this.minecraft != null && this.minecraft.options.keyJump.matches(event)) {
            return true;
        }
        return event.keycode() == 32 || event.key() == 44;
    }

    private void attempt() {
        if (this.minecraft == null || this.minecraft.gameMode == null) {
            return;
        }
        long now = this.minecraft.level == null ? 0L : this.minecraft.level.getGameTime();
        if (this.lastAttemptTime >= 0 && now - this.lastAttemptTime < ATTEMPT_COOLDOWN) {
            return;
        }
        this.lastAttemptTime = now;

        LockTarget target = this.menu.target();
        double needle = this.currentNeedle();
        boolean hit = LockMath.inZone(needle, LockMath.zoneCenter(target.seed(), this.menu.pinsDone()), target.difficulty().zone());
        this.pulseColor = hit ? 0xFF7DFF8A : 0xFFFF6B5A;
        this.pulseUntil = System.currentTimeMillis() + 160L;
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, hit ? 1.25F : 0.7F));
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, LockMath.encodeNeedle(needle));
    }

    private double currentNeedle() {
        LockTarget target = this.menu.target();
        long gameTime = this.minecraft.level == null ? target.startTime() : this.minecraft.level.getGameTime();
        float partial = this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        return LockMath.needle(gameTime, partial, target.startTime(), target.difficulty().period());
    }
}
