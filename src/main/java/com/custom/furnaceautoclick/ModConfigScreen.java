package com.custom.furnaceautoclick;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ModConfigScreen extends Screen {
    private static final int PANEL_W = 290;
    private static final int PANEL_H = 312;

    private static final int COLOR_BG = 0xF21A1B26;
    private static final int COLOR_BORDER = 0xFFE8921F;
    private static final int COLOR_ROW = 0xFF25283A;
    private static final int COLOR_ROW_ACTIVE = 0xFF2E354F;
    private static final int COLOR_TITLE = 0xFFFFB84D;
    private static final int COLOR_TEXT = 0xFFFFFFFF;
    private static final int COLOR_SUBTEXT = 0xFFB8C0D4;
    private static final int COLOR_TOGGLE_ON = 0xFF2ECC71;
    private static final int COLOR_TOGGLE_OFF = 0xFF6B7280;

    private enum ListeningKey {
        NONE, OPEN_GUI, TOGGLE_FURNACE, TOGGLE_AUTOCLICK
    }

    private ListeningKey listeningKey = ListeningKey.NONE;

    private int panelX;
    private int panelY;

    private int rowFurnaceEnableY;
    private int rowModeFuelY;
    private int rowModeInputY;
    private int rowModeExtractY;
    private int rowAutoClickY;

    private ButtonWidget smeltInputBtn;
    private ButtonWidget extractOutputBtn;
    private ButtonWidget keyGuiBtn;
    private ButtonWidget keyFurnaceBtn;
    private ButtonWidget keyAutoClickBtn;

    public ModConfigScreen() {
        super(Text.literal("Furnace & AutoClick"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    protected void init() {
        panelX = (this.width - PANEL_W) / 2;
        panelY = (this.height - PANEL_H) / 2;

        rowFurnaceEnableY = panelY + 28;
        rowModeFuelY = panelY + 56;
        rowModeInputY = panelY + 84;
        rowModeExtractY = panelY + 112;

        int btnY = panelY + 142;
        int halfW = (PANEL_W - 28) / 2;
        ModConfig cfg = ModConfig.get();

        smeltInputBtn = ButtonWidget.builder(getSmeltButtonText(), btn -> {
            cfg.smeltInput = cfg.smeltInput.next();
            cfg.save();
            btn.setMessage(getSmeltButtonText());
        }).dimensions(panelX + 12, btnY, halfW, 20).build();
        this.addDrawableChild(smeltInputBtn);

        extractOutputBtn = ButtonWidget.builder(getExtractButtonText(), btn -> {
            cfg.extractOutput = cfg.extractOutput.next();
            cfg.save();
            btn.setMessage(getExtractButtonText());
        }).dimensions(panelX + 16 + halfW, btnY, halfW, 20).build();
        this.addDrawableChild(extractOutputBtn);

        rowAutoClickY = panelY + 174;

        int keyBtnY1 = panelY + 216;
        int keyBtnY2 = panelY + 240;

        keyGuiBtn = ButtonWidget.builder(getKeyButtonText("Mở GUI", cfg.openGuiKey, ListeningKey.OPEN_GUI), btn -> {
            listeningKey = ListeningKey.OPEN_GUI;
            refreshKeyButtons();
        }).dimensions(panelX + 12, keyBtnY1, halfW, 20).build();
        this.addDrawableChild(keyGuiBtn);

        keyFurnaceBtn = ButtonWidget.builder(getKeyButtonText("Lò Nung", cfg.toggleFurnaceKey, ListeningKey.TOGGLE_FURNACE), btn -> {
            listeningKey = ListeningKey.TOGGLE_FURNACE;
            refreshKeyButtons();
        }).dimensions(panelX + 16 + halfW, keyBtnY1, halfW, 20).build();
        this.addDrawableChild(keyFurnaceBtn);

        keyAutoClickBtn = ButtonWidget.builder(getKeyButtonText("Auto Click", cfg.toggleAutoClickKey, ListeningKey.TOGGLE_AUTOCLICK), btn -> {
            listeningKey = ListeningKey.TOGGLE_AUTOCLICK;
            refreshKeyButtons();
        }).dimensions(panelX + 12, keyBtnY2, PANEL_W - 24, 20).build();
        this.addDrawableChild(keyAutoClickBtn);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Xong"), btn -> this.close())
                .dimensions(panelX + (PANEL_W - 110) / 2, panelY + PANEL_H - 30, 110, 20)
                .build());
    }

    private Text getSmeltButtonText() {
        return Text.literal("Nạp: " + ModConfig.get().smeltInput.displayName);
    }

    private Text getExtractButtonText() {
        return Text.literal("Rút: " + ModConfig.get().extractOutput.displayName);
    }

    private Text getKeyButtonText(String label, int keyCode, ListeningKey target) {
        if (listeningKey == target) {
            return Text.literal(label + ": > Nhấn phím <");
        }
        String keyName = (keyCode == GLFW.GLFW_KEY_UNKNOWN)
                ? "Không"
                : InputUtil.Type.KEYSYM.createFromCode(keyCode).getLocalizedText().getString();
        return Text.literal(label + ": [" + keyName + "]");
    }

    private void refreshKeyButtons() {
        ModConfig cfg = ModConfig.get();
        if (keyGuiBtn != null) {
            keyGuiBtn.setMessage(getKeyButtonText("Mở GUI", cfg.openGuiKey, ListeningKey.OPEN_GUI));
        }
        if (keyFurnaceBtn != null) {
            keyFurnaceBtn.setMessage(getKeyButtonText("Lò Nung", cfg.toggleFurnaceKey, ListeningKey.TOGGLE_FURNACE));
        }
        if (keyAutoClickBtn != null) {
            keyAutoClickBtn.setMessage(getKeyButtonText("Auto Click", cfg.toggleAutoClickKey, ListeningKey.TOGGLE_AUTOCLICK));
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        context.fill(0, 0, this.width, this.height, 0x88000000);
        context.fill(panelX - 2, panelY - 2, panelX + PANEL_W + 2, panelY + PANEL_H + 2, COLOR_BORDER);
        context.fill(panelX, panelY, panelX + PANEL_W, panelY + PANEL_H, COLOR_BG);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        super.render(context, mouseX, mouseY, deltaTicks);

        ModConfig cfg = ModConfig.get();

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("★ FURNACE & AUTO CLICK ★"),
                panelX + PANEL_W / 2,
                panelY + 10,
                COLOR_TITLE
        );

        drawToggleRow(context, rowFurnaceEnableY, new ItemStack(Items.FURNACE),
                "Bật Auto Lò Nung", cfg.furnaceEnabled, false);

        drawToggleRow(context, rowModeFuelY, new ItemStack(Items.COAL_BLOCK),
                "Chế độ: Nạp Khối Than (Full)", cfg.furnaceMode == ModConfig.FurnaceMode.LOAD_FUEL, true);

        drawToggleRow(context, rowModeInputY, new ItemStack(cfg.smeltInput.item),
                "Chế độ: Nạp đồ nung (Full)", cfg.furnaceMode == ModConfig.FurnaceMode.LOAD_INPUT, true);

        drawToggleRow(context, rowModeExtractY, new ItemStack(cfg.extractOutput.iconItem),
                "Chế độ: Rút thành phẩm về Inv", cfg.furnaceMode == ModConfig.FurnaceMode.EXTRACT_OUTPUT, true);

        context.fill(panelX + 12, panelY + 167, panelX + PANEL_W - 12, panelY + 168, 0x55E8921F);

        drawToggleRow(context, rowAutoClickY, new ItemStack(Items.DIAMOND_SWORD),
                "Bật Auto Click (100% Cooldown)", cfg.autoClickEnabled, false);

        context.drawTextWithShadow(
                this.textRenderer,
                Text.literal("Phím tắt (Bấm nút để đổi, ESC để bỏ):"),
                panelX + 12,
                panelY + 204,
                COLOR_SUBTEXT
        );

        String modeSummary = "Lò nung: " + (cfg.furnaceEnabled ? cfg.furnaceMode.displayName : "Tắt")
                + " | AutoClick: " + (cfg.autoClickEnabled ? "Bật" : "Tắt");
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal(modeSummary),
                panelX + PANEL_W / 2,
                panelY + PANEL_H - 44,
                COLOR_TITLE
        );
    }

    private void drawToggleRow(DrawContext context, int y, ItemStack icon, String label, boolean active, boolean isModeRow) {
        int x1 = panelX + 12;
        int x2 = panelX + PANEL_W - 12;
        int h = 24;

        context.fill(x1, y, x2, y + h, (active && isModeRow) ? COLOR_ROW_ACTIVE : COLOR_ROW);

        context.drawItem(icon, x1 + 6, y + 4);

        context.drawTextWithShadow(this.textRenderer, Text.literal(label), x1 + 28, y + 8, COLOR_TEXT);

        int swW = 30;
        int swH = 14;
        int swX = x2 - swW - 8;
        int swY = y + 5;

        context.fill(swX, swY, swX + swW, swY + swH, active ? COLOR_TOGGLE_ON : COLOR_TOGGLE_OFF);
        int knobX = active ? (swX + swW - 12) : (swX + 2);
        context.fill(knobX, swY + 2, knobX + 10, swY + swH - 2, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (listeningKey != ListeningKey.NONE) {
            return true;
        }

        double mx = click.x();
        double my = click.y();
        ModConfig cfg = ModConfig.get();

        if (isInsideRow(mx, my, rowFurnaceEnableY)) {
            cfg.furnaceEnabled = !cfg.furnaceEnabled;
            cfg.save();
            return true;
        }
        if (isInsideRow(mx, my, rowModeFuelY)) {
            cfg.furnaceMode = ModConfig.FurnaceMode.LOAD_FUEL;
            cfg.save();
            return true;
        }
        if (isInsideRow(mx, my, rowModeInputY)) {
            cfg.furnaceMode = ModConfig.FurnaceMode.LOAD_INPUT;
            cfg.save();
            return true;
        }
        if (isInsideRow(mx, my, rowModeExtractY)) {
            cfg.furnaceMode = ModConfig.FurnaceMode.EXTRACT_OUTPUT;
            cfg.save();
            return true;
        }
        if (isInsideRow(mx, my, rowAutoClickY)) {
            cfg.autoClickEnabled = !cfg.autoClickEnabled;
            cfg.save();
            return true;
        }

        return super.mouseClicked(click, doubled);
    }

    private boolean isInsideRow(double mx, double my, int rowY) {
        return mx >= panelX + 12 && mx <= panelX + PANEL_W - 12
                && my >= rowY && my <= rowY + 24;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (listeningKey != ListeningKey.NONE) {
            ModConfig cfg = ModConfig.get();
            int newKey = input.isEscape() ? GLFW.GLFW_KEY_UNKNOWN : input.key();

            switch (listeningKey) {
                case OPEN_GUI -> cfg.openGuiKey = newKey;
                case TOGGLE_FURNACE -> cfg.toggleFurnaceKey = newKey;
                case TOGGLE_AUTOCLICK -> cfg.toggleAutoClickKey = newKey;
                default -> {}
            }

            cfg.save();
            listeningKey = ListeningKey.NONE;
            refreshKeyButtons();
            return true;
        }
        return super.keyPressed(input);
    }
}
