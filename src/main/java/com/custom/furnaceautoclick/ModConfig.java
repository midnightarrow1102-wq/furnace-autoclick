package com.custom.furnaceautoclick;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("furnaceautoclick.json");

    public enum FurnaceMode {
        LOAD_FUEL("Nạp Khối Than"),
        LOAD_INPUT("Nạp nguyên liệu nung"),
        EXTRACT_OUTPUT("Rút thành phẩm về Inv");

        public final String displayName;
        FurnaceMode(String displayName) {
            this.displayName = displayName;
        }
    }

    public enum SmeltInput {
        STONE("Đá", Items.STONE),
        SAND("Cát", Items.SAND),
        POTATO("Khoai Tây", Items.POTATO);

        public final String displayName;
        public final Item item;

        SmeltInput(String displayName, Item item) {
            this.displayName = displayName;
            this.item = item;
        }

        public SmeltInput next() {
            SmeltInput[] vals = values();
            return vals[(this.ordinal() + 1) % vals.length];
        }
    }

    public enum ExtractOutput {
        SMOOTH_STONE("Đá Mịn", Items.SMOOTH_STONE),
        GLASS("Kính", Items.GLASS),
        BAKED_POTATO("Khoai Tây Bỏ Lò", Items.BAKED_POTATO),
        ALL("Tất cả (3 loại)", Items.FURNACE);

        public final String displayName;
        public final Item iconItem;

        ExtractOutput(String displayName, Item iconItem) {
            this.displayName = displayName;
            this.iconItem = iconItem;
        }

        public boolean matches(Item item) {
            if (this == ALL) {
                return item == Items.SMOOTH_STONE
                        || item == Items.GLASS
                        || item == Items.BAKED_POTATO;
            }
            return item == this.iconItem;
        }

        public ExtractOutput next() {
            ExtractOutput[] vals = values();
            return vals[(this.ordinal() + 1) % vals.length];
        }
    }

    public boolean furnaceEnabled = false;
    public FurnaceMode furnaceMode = FurnaceMode.LOAD_FUEL;
    public SmeltInput smeltInput = SmeltInput.STONE;
    public ExtractOutput extractOutput = ExtractOutput.SMOOTH_STONE;

    public boolean autoClickEnabled = false;

    public int openGuiKey = GLFW.GLFW_KEY_K;
    public int toggleFurnaceKey = GLFW.GLFW_KEY_O;
    public int toggleAutoClickKey = GLFW.GLFW_KEY_R;

    private static ModConfig instance;

    public static ModConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    public static ModConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                if (loaded != null) {
                    if (loaded.furnaceMode == null) loaded.furnaceMode = FurnaceMode.LOAD_FUEL;
                    if (loaded.smeltInput == null) loaded.smeltInput = SmeltInput.STONE;
                    if (loaded.extractOutput == null) loaded.extractOutput = ExtractOutput.SMOOTH_STONE;
                    return loaded;
                }
            } catch (IOException ignored) {
            }
        }
        ModConfig cfg = new ModConfig();
        cfg.save();
        return cfg;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException ignored) {
        }
    }
}
