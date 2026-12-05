package com.ymgc.maga.client;

import com.ymgc.maga.network.MagaNetwork;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.IOException;

@SideOnly(Side.CLIENT)
public class GuiGearTeleport extends GuiScreen {

    private GuiTextField dimField;
    private GuiTextField xField;
    private GuiTextField yField;
    private GuiTextField zField;
    private String status = "";

    @Override
    public void initGui() {
        this.buttonList.clear();
        int centerX = this.width / 2;
        int top = this.height / 2 - 50;

        this.dimField = new GuiTextField(0, this.fontRenderer, centerX + 10, top, 100, 18);
        this.xField = new GuiTextField(1, this.fontRenderer, centerX + 10, top + 24, 100, 18);
        this.yField = new GuiTextField(2, this.fontRenderer, centerX + 10, top + 48, 100, 18);
        this.zField = new GuiTextField(3, this.fontRenderer, centerX + 10, top + 72, 100, 18);

        this.dimField.setMaxStringLength(4);
        this.xField.setMaxStringLength(16);
        this.yField.setMaxStringLength(16);
        this.zField.setMaxStringLength(16);
        this.dimField.setFocused(true);

        if (this.mc.player != null) {
            this.dimField.setText(String.valueOf(this.mc.player.dimension));
            this.xField.setText(String.format("%.1f", this.mc.player.posX));
            this.yField.setText(String.format("%.1f", this.mc.player.posY));
            this.zField.setText(String.format("%.1f", this.mc.player.posZ));
        }

        this.buttonList.add(new GuiButton(0, centerX - 100, top + 108, 95, 20, I18n.format("gui.maga.teleport")));
        this.buttonList.add(new GuiButton(1, centerX + 5, top + 108, 95, 20, I18n.format("gui.maga.cancel")));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, I18n.format("gui.maga.teleport.title"),
                this.width / 2, this.height / 2 - 78, 0xFFD700);

        int centerX = this.width / 2;
        int top = this.height / 2 - 50;
        this.fontRenderer.drawString(I18n.format("gui.maga.teleport.dim"), centerX - 100, top + 5, 0xFFAAAAAA);
        this.fontRenderer.drawString(I18n.format("gui.maga.teleport.x"), centerX - 100, top + 29, 0xFFAAAAAA);
        this.fontRenderer.drawString(I18n.format("gui.maga.teleport.y"), centerX - 100, top + 53, 0xFFAAAAAA);
        this.fontRenderer.drawString(I18n.format("gui.maga.teleport.z"), centerX - 100, top + 77, 0xFFAAAAAA);

        this.dimField.drawTextBox();
        this.xField.drawTextBox();
        this.yField.drawTextBox();
        this.zField.drawTextBox();

        if (!this.status.isEmpty()) {
            this.drawCenteredString(this.fontRenderer, this.status, this.width / 2, top + 134, 0xFF5555);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) {
            submit();
        } else {
            this.mc.displayGuiScreen(new GuiGearConfig());
        }
    }

    private void submit() {
        if (this.mc.player == null) {
            return;
        }
        if (this.mc.player.getItemStackFromSlot(net.minecraft.inventory.EntityEquipmentSlot.HEAD).getItem()
                != morph.avaritia.init.ModItems.infinity_helmet) {
            this.status = I18n.format("gui.maga.need_helmet");
            return;
        }
        try {
            int dim = Integer.parseInt(this.dimField.getText().trim());
            double x = Double.parseDouble(this.xField.getText().trim());
            double y = Double.parseDouble(this.yField.getText().trim());
            double z = Double.parseDouble(this.zField.getText().trim());
            MagaNetwork.CHANNEL.sendToServer(new MagaNetwork.MessageTeleportC2S(dim, x, y, z));
            if (this.mc.player != null) {
                this.mc.player.sendStatusMessage(new TextComponentTranslation("gui.maga.teleport.sent"), true);
            }
            this.mc.displayGuiScreen(null);
        } catch (NumberFormatException exception) {
            this.status = I18n.format("gui.maga.teleport.invalid");
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        super.keyTyped(typedChar, keyCode);
        if (this.dimField.textboxKeyTyped(typedChar, keyCode)
                || this.xField.textboxKeyTyped(typedChar, keyCode)
                || this.yField.textboxKeyTyped(typedChar, keyCode)
                || this.zField.textboxKeyTyped(typedChar, keyCode)) {
            return;
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        this.dimField.mouseClicked(mouseX, mouseY, mouseButton);
        this.xField.mouseClicked(mouseX, mouseY, mouseButton);
        this.yField.mouseClicked(mouseX, mouseY, mouseButton);
        this.zField.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void updateScreen() {
        this.dimField.updateCursorCounter();
        this.xField.updateCursorCounter();
        this.yField.updateCursorCounter();
        this.zField.updateCursorCounter();
    }
}
