package com.ymgc.maga.client;

import com.ymgc.maga.MagaConfig;
import com.ymgc.maga.config.GearSettings;
import com.ymgc.maga.config.SettingsManager;
import com.ymgc.maga.network.MagaNetwork;
import morph.avaritia.init.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

@SideOnly(Side.CLIENT)
public class GuiGearConfig extends GuiScreen {

    private static final int HEADER_ROW = 20;
    private static final int OPTION_ROW = 24;
    private static final int PANEL_WIDTH = 430;
    private static final int TITLE_H = 40;
    private static final int FOOTER_H = 40;

    private static final int COLOR_LABEL = 0xFFE4E4E4;
    private static final int COLOR_VALUE = 0xFFFFD700;
    private static final int COLOR_ACCENT = 0xFFFFC64D;
    private static final int COLOR_SECTION_BG = 0xFF26263A;
    private static final int COLOR_ROW_BG = 0x14FFFFFF;
    private static final int COLOR_ROW_HOVER = 0x33FFFFFF;
    private static final int COLOR_TRACK = 0xFF2A2A3E;
    private static final int COLOR_TRACK_FILL = 0xFF8E7C1E;
    private static final int COLOR_ON = 0xFF2E7D32;
    private static final int COLOR_OFF = 0xFF7F2E2E;

    private final List<Row> rows = new ArrayList<>();
    private final List<Integer> rowY = new ArrayList<>();
    private int totalHeight;

    private GearSettings settings;
    private int scroll;
    private int dragging = -1;

    @Override
    public void initGui() {
        this.settings = SettingsManager.get(this.mc.player);
        this.rows.clear();
        this.rowY.clear();
        this.buttonList.clear();

        boolean sword = isInHand(ModItems.infinity_sword);
        boolean bow = isInHand(ModItems.infinity_bow);
        boolean pickaxe = isInHand(ModItems.infinity_pickaxe);
        boolean hoe = isInHand(ModItems.infinity_hoe);
        boolean helmet = isWorn(EntityEquipmentSlot.HEAD, ModItems.infinity_helmet);
        boolean chest = isWorn(EntityEquipmentSlot.CHEST, ModItems.infinity_chestplate);
        boolean legs = isWorn(EntityEquipmentSlot.LEGS, ModItems.infinity_pants);
        boolean boots = isWorn(EntityEquipmentSlot.FEET, ModItems.infinity_boots);

        if (sword) {
            addHeader("gui.maga.cat.sword");
            addInt("gui.maga.sword.radius", MagaConfig.swordRadiusMin, MagaConfig.swordRadiusMax,
                    () -> settings.swordRadius, v -> settings.swordRadius = v);
            addBool("gui.maga.sword.drops", () -> settings.swordDrops, v -> settings.swordDrops = v);
            addBool("gui.maga.sword.exp", () -> settings.swordExp, v -> settings.swordExp = v);
            addBool("gui.maga.sword.shift_players", () -> settings.swordShiftHitsPlayers,
                    v -> settings.swordShiftHitsPlayers = v);
        }
        if (bow) {
            addHeader("gui.maga.cat.bow");
            addBool("gui.maga.bow.no_gravity", () -> settings.bowNoGravity, v -> settings.bowNoGravity = v);
            addBool("gui.maga.bow.arrow_rain", () -> settings.bowArrowRain, v -> settings.bowArrowRain = v);
            addBool("gui.maga.bow.explosion", () -> settings.bowExplosion, v -> settings.bowExplosion = v);
            addInt("gui.maga.bow.explosion_radius", MagaConfig.explosionRadiusMin, MagaConfig.explosionRadiusMax,
                    () -> settings.bowExplosionRadius, v -> settings.bowExplosionRadius = v);
            addInt("gui.maga.bow.draw_speed", MagaConfig.bowDrawSpeedMin, MagaConfig.bowDrawSpeedMax,
                    () -> settings.bowDrawSpeed, v -> settings.bowDrawSpeed = v);
            addInt("gui.maga.bow.aim_box", MagaConfig.aimBoxMin, MagaConfig.aimBoxMax,
                    () -> settings.bowAimBox, v -> settings.bowAimBox = v);
            addBool("gui.maga.bow.phase", () -> settings.bowPhaseBlocks, v -> settings.bowPhaseBlocks = v);
            addBool("gui.maga.bow.pierce", () -> settings.bowPierceEntities, v -> settings.bowPierceEntities = v);
        }
        if (pickaxe) {
            addHeader("gui.maga.cat.pickaxe");
            addInt("gui.maga.pick.speed", MagaConfig.digSpeedMin, MagaConfig.digSpeedMax,
                    () -> settings.pickSpeedLevel, v -> settings.pickSpeedLevel = v);
            addInt("gui.maga.pick.hammer_radius", MagaConfig.hammerRadiusMin, MagaConfig.hammerRadiusMax,
                    () -> settings.hammerRadius, v -> settings.hammerRadius = v);
            addBool("gui.maga.pick.silk", () -> settings.pickSilkTouch, v -> settings.pickSilkTouch = v);
            addBool("gui.maga.pick.drops", () -> settings.pickDrops, v -> settings.pickDrops = v);
            addBool("gui.maga.pick.clusters", () -> settings.hammerClusters, v -> settings.hammerClusters = v);
        }
        if (helmet) {
            addHeader("gui.maga.cat.helmet");
            addBool("gui.maga.helmet.night_vision", () -> settings.helmetNightVision, v -> settings.helmetNightVision = v);
            addBool("gui.maga.helmet.feed", () -> settings.helmetFeed, v -> settings.helmetFeed = v);
        }
        if (chest) {
            addHeader("gui.maga.cat.chestplate");
            addBool("gui.maga.chest.clear_debuffs", () -> settings.chestClearDebuffs, v -> settings.chestClearDebuffs = v);
            addBool("gui.maga.chest.clear_buffs", () -> settings.chestClearBuffs, v -> settings.chestClearBuffs = v);
            addBool("gui.maga.chest.flight", () -> settings.chestAllowFlight, v -> settings.chestAllowFlight = v);
            addInt("gui.maga.chest.fly_speed", MagaConfig.flySpeedMin, MagaConfig.flySpeedMax,
                    () -> settings.chestFlySpeed, v -> settings.chestFlySpeed = v);
            addInt("gui.maga.chest.vertical", MagaConfig.verticalSpeedMin, MagaConfig.verticalSpeedMax,
                    () -> settings.chestVerticalSpeed, v -> settings.chestVerticalSpeed = v);
            addBool("gui.maga.chest.no_inertia", () -> settings.chestNoInertia, v -> settings.chestNoInertia = v);
            addBool("gui.maga.chest.lock_flight", () -> settings.chestLockFlight, v -> settings.chestLockFlight = v);
            addBool("gui.maga.chest.penetration", () -> settings.chestPenetration, v -> settings.chestPenetration = v);
        }
        if (legs) {
            addHeader("gui.maga.cat.leggings");
            addBool("gui.maga.legs.liquid_inertia", () -> settings.legsNoLiquidInertia, v -> settings.legsNoLiquidInertia = v);
            addBool("gui.maga.legs.sneak_slow", () -> settings.legsNoSneakSlow, v -> settings.legsNoSneakSlow = v);
        }
        if (boots) {
            addHeader("gui.maga.cat.boots");
            addInt("gui.maga.boots.jump", MagaConfig.jumpMin, MagaConfig.jumpMax,
                    () -> settings.bootsJump, v -> settings.bootsJump = v);
            addInt("gui.maga.boots.speed", MagaConfig.bootsSpeedMin, MagaConfig.bootsSpeedMax,
                    () -> settings.bootsSpeed, v -> settings.bootsSpeed = v);
            addBool("gui.maga.boots.auto_step", () -> settings.bootsAutoStep, v -> settings.bootsAutoStep = v);
        }
        if (hoe) {
            addHeader("gui.maga.cat.hoe");
            addInt("gui.maga.hoe.growth", MagaConfig.hoeGrowthMin, MagaConfig.hoeGrowthMax,
                    () -> settings.hoeGrowth, v -> settings.hoeGrowth = v);
        }

        rebuildLayout();

        int bottom = panelBottom() - FOOTER_H + 10;
        this.buttonList.add(new GuiButton(0, panelRight() - 100, bottom, 90, 20, I18n.format("gui.maga.done")));
        if (helmet) {
            this.buttonList.add(new GuiButton(1, panelLeft() + 10, bottom, 120, 20, I18n.format("gui.maga.teleport_look")));
            this.buttonList.add(new GuiButton(2, panelLeft() + 136, bottom, 120, 20, I18n.format("gui.maga.teleport_coords")));
        }
    }

    private boolean isInHand(net.minecraft.item.Item item) {
        if (this.mc.player == null || item == null) {
            return false;
        }
        return this.mc.player.getHeldItemMainhand().getItem() == item
                || this.mc.player.getHeldItemOffhand().getItem() == item;
    }

    private boolean isWorn(EntityEquipmentSlot slot, net.minecraft.item.Item item) {
        if (this.mc.player == null || item == null) {
            return false;
        }
        ItemStack stack = this.mc.player.getItemStackFromSlot(slot);
        return !stack.isEmpty() && stack.getItem() == item;
    }

    private void addHeader(String key) {
        Row row = new Row();
        row.key = key;
        row.isHeader = true;
        row.height = HEADER_ROW;
        rows.add(row);
    }

    private void addBool(String key, BooleanSupplier get, Consumer<Boolean> set) {
        Row row = new Row();
        row.key = key;
        row.isBool = true;
        row.boolGet = get;
        row.boolSet = set;
        row.height = OPTION_ROW;
        rows.add(row);
    }

    private void addInt(String key, int min, int max, IntSupplier get, IntConsumer set) {
        Row row = new Row();
        row.key = key;
        row.intGet = get;
        row.intSet = set;
        row.min = Math.min(min, max);
        row.max = Math.max(min, max);
        row.height = OPTION_ROW;
        rows.add(row);
    }

    private void rebuildLayout() {
        rowY.clear();
        int y = viewTop();
        for (Row row : rows) {
            rowY.add(y);
            y += row.height;
        }
        totalHeight = y - viewTop();
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
    }

    private int panelWidth() {
        return Math.min(PANEL_WIDTH, this.width - 24);
    }

    private int panelLeft() {
        return (this.width - panelWidth()) / 2;
    }

    private int panelRight() {
        return panelLeft() + panelWidth();
    }

    private int panelTop() {
        return 8;
    }

    private int panelBottom() {
        return this.height - 8;
    }

    private int viewTop() {
        return panelTop() + TITLE_H + 4;
    }

    private int viewBottom() {
        return panelBottom() - FOOTER_H;
    }

    private int labelX() {
        return panelLeft() + 14;
    }

    private int ctrlX() {
        return panelLeft() + panelWidth() - 196;
    }

    private int ctrlWidth() {
        return 172;
    }

    private int maxScroll() {
        return Math.max(0, totalHeight - (viewBottom() - viewTop()));
    }

    private int rowAt(int mouseY) {
        if (mouseY < viewTop() || mouseY >= viewBottom()) {
            return -1;
        }
        int absolute = mouseY + scroll;
        for (int i = 0; i < rows.size(); i++) {
            int y = rowY.get(i);
            if (absolute >= y && absolute < y + rows.get(i).height) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();

        int left = panelLeft();
        int right = panelRight();
        int top = panelTop();
        int bottom = panelBottom();

        drawRect(left, top, right, bottom, 0xE8101018);
        drawRect(left, top, right, top + 1, 0xFF3A3A55);
        drawRect(left, top, left + 1, bottom, 0xFF3A3A55);
        drawRect(right - 1, top, right, bottom, 0xFF3A3A55);
        drawRect(left, bottom - 1, right, bottom, 0xFF3A3A55);

        drawRect(left, top, right, top + TITLE_H, 0xFF1B1B2A);
        drawRect(left, top + TITLE_H - 1, right, top + TITLE_H, 0xFF3A3A55);
        this.drawCenteredString(this.fontRenderer, I18n.format("gui.maga.title"),
                this.width / 2, top + 8, COLOR_VALUE);
        this.drawCenteredString(this.fontRenderer, I18n.format("gui.maga.subtitle"),
                this.width / 2, top + 22, 0xFF8A8A9A);

        scroll = Math.max(0, Math.min(scroll, maxScroll()));

        if (rows.isEmpty()) {
            this.drawCenteredString(this.fontRenderer, I18n.format("gui.maga.empty"),
                    this.width / 2, (viewTop() + viewBottom()) / 2, 0xFF8A8A9A);
        } else {
            applyScissor(left, viewTop(), panelWidth(), viewBottom() - viewTop());
            int controlLeft = ctrlX();
            int controlWidth = ctrlWidth();

            for (int i = 0; i < rows.size(); i++) {
                Row row = rows.get(i);
                int y = rowY.get(i) - scroll;
                if (y + row.height <= viewTop() || y >= viewBottom()) {
                    continue;
                }
                if (row.isHeader) {
                    drawRect(left + 6, y + 2, right - 6, y + row.height - 2, COLOR_SECTION_BG);
                    drawRect(left + 6, y + 2, left + 8, y + row.height - 2, COLOR_ACCENT);
                    this.fontRenderer.drawString(I18n.format(row.key), left + 14, y + 6, COLOR_ACCENT);
                    continue;
                }

                boolean hover = mouseX >= left && mouseX < right && mouseY >= y && mouseY < y + row.height;
                if (i % 2 == 0) {
                    drawRect(left + 6, y + 1, right - 6, y + row.height - 1, COLOR_ROW_BG);
                }
                if (hover) {
                    drawRect(left + 6, y + 1, right - 6, y + row.height - 1, COLOR_ROW_HOVER);
                }

                this.fontRenderer.drawString(I18n.format(row.key), labelX(), y + 8, COLOR_LABEL);

                if (row.isBool) {
                    boolean value = row.boolGet.getAsBoolean();
                    drawRect(controlLeft, y + 5, controlLeft + controlWidth, y + 19, 0xFF101018);
                    drawRect(controlLeft + 1, y + 6, controlLeft + controlWidth - 1, y + 18,
                            value ? COLOR_ON : COLOR_OFF);
                    this.drawCenteredString(this.fontRenderer,
                            value ? I18n.format("gui.maga.on") : I18n.format("gui.maga.off"),
                            controlLeft + controlWidth / 2, y + 8, 0xFFFFFFFF);
                } else {
                    int min = row.min;
                    int max = row.max;
                    int value = row.intGet.getAsInt();
                    int range = Math.max(1, max - min);
                    int knob = controlLeft + (int) Math.round((value - min) / (double) range * (controlWidth - 6));

                    drawRect(controlLeft, y + 10, controlLeft + controlWidth, y + 16, 0xFF101018);
                    drawRect(controlLeft + 1, y + 11, knob + 3, y + 15, COLOR_TRACK_FILL);
                    drawRect(knob, y + 7, knob + 6, y + 19, COLOR_VALUE);

                    String text = String.valueOf(value);
                    this.fontRenderer.drawString(text, controlLeft - 8 - this.fontRenderer.getStringWidth(text),
                            y + 8, COLOR_VALUE);
                }
            }
            clearScissor();
        }

        if (maxScroll() > 0) {
            int barX = right - 7;
            int viewH = viewBottom() - viewTop();
            drawRect(barX, viewTop(), barX + 3, viewBottom(), 0xFF232338);
            int barH = Math.max(20, viewH * viewH / Math.max(1, totalHeight));
            int barY = viewTop() + (int) ((viewH - barH) * (scroll / (double) Math.max(1, maxScroll())));
            drawRect(barX, barY, barX + 3, barY + barH, COLOR_VALUE);
        }

        drawRect(left, bottom - FOOTER_H, right, bottom, 0xFF1B1B2A);
        drawRect(left, bottom - FOOTER_H, right, bottom - FOOTER_H + 1, 0xFF3A3A55);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void applyScissor(int x, int y, int width, int height) {
        ScaledResolution resolution = new ScaledResolution(this.mc);
        int scale = resolution.getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x * scale, this.mc.displayHeight - (y + height) * scale, width * scale, height * scale);
    }

    private void clearScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            scroll -= Integer.signum(wheel) * OPTION_ROW * 2;
            scroll = Math.max(0, Math.min(scroll, maxScroll()));
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton != 0) {
            return;
        }
        int index = rowAt(mouseY);
        if (index < 0) {
            return;
        }
        Row row = rows.get(index);
        if (row.isHeader) {
            return;
        }
        int controlLeft = ctrlX();
        if (mouseX < controlLeft - 40 || mouseX > controlLeft + ctrlWidth()) {
            return;
        }
        if (row.isBool) {
            if (mouseX >= controlLeft) {
                row.boolSet.accept(!row.boolGet.getAsBoolean());
                onChanged();
            }
        } else {
            dragging = index;
            setFromMouse(row, mouseX);
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        if (dragging >= 0 && dragging < rows.size()) {
            Row row = rows.get(dragging);
            if (!row.isHeader && !row.isBool) {
                setFromMouse(row, mouseX);
            }
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        if (dragging >= 0) {
            dragging = -1;
            onChanged();
        }
    }

    private void setFromMouse(Row row, int mouseX) {
        int controlLeft = ctrlX();
        double ratio = (mouseX - controlLeft) / (double) Math.max(1, ctrlWidth() - 6);
        ratio = Math.max(0.0D, Math.min(1.0D, ratio));
        int value = row.min + (int) Math.round(ratio * (row.max - row.min));
        row.intSet.accept(value);
        settings.clamp();
        send();
    }

    private void onChanged() {
        settings.clamp();
        send();
    }

    private void send() {
        MagaNetwork.CHANNEL.sendToServer(new MagaNetwork.MessageSettingsC2S(settings));
    }

    public void refresh() {
        this.settings = SettingsManager.get(this.mc.player);
        this.initGui();
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 0:
                this.mc.displayGuiScreen(null);
                return;
            case 1:
                teleportToLook();
                return;
            case 2:
                this.mc.displayGuiScreen(new GuiGearTeleport());
                return;
            default:
                super.actionPerformed(button);
        }
    }

    private void teleportToLook() {
        if (this.mc.player == null) {
            return;
        }
        if (ClientTeleport.tryTeleportToLook()) {
            this.mc.displayGuiScreen(null);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private static final class Row {
        String key;
        boolean isHeader;
        boolean isBool;
        BooleanSupplier boolGet;
        Consumer<Boolean> boolSet;
        IntSupplier intGet;
        IntConsumer intSet;
        int min;
        int max;
        int height;
    }
}
