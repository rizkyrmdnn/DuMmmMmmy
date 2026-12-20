package net.mehvahdjukaar.dummmmmmy.configs;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.mehvahdjukaar.dummmmmmy.Dummmmmmy;
import net.minecraft.world.BossEvent;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public class CommonConfigs {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("dummmmmmy-common.json");

    private static Data data = new Data();

    public static void init() {
        load();
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                Data loaded = GSON.fromJson(reader, Data.class);
                if (loaded != null) {
                    data = loaded;
                    data.sanitize();
                }
            } catch (Exception e) {
                Dummmmmmy.LOGGER.error("Failed to load {}, using defaults", CONFIG_PATH, e);
                data = new Data();
            }
        }
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException e) {
            Dummmmmmy.LOGGER.error("Failed to save {}", CONFIG_PATH, e);
        }
    }

    public static final Supplier<Boolean> SCARECROW = () -> data.scarecrow;
    public static final Supplier<List<String>> WHITELIST = () -> data.mobs_whitelist;
    public static final Supplier<List<String>> BLACKLIST = () -> data.mobs_blacklist;
    public static final Supplier<Integer> RADIUS = () -> data.scare_radius;
    public static final Supplier<Boolean> DAMAGE_EQUIPMENT = () -> data.disable_equipment_damage;
    public static final Supplier<Boolean> DECOY = () -> data.dummy_decoy;
    public static final Supplier<BossEvent.BossBarColor> BOSS_HEALTH_COLOR = () -> data.health_bar_color;
    public static final Supplier<DpsMode> DYNAMIC_DPS = () -> data.DPS_mode;
    public static final Supplier<Mode> DAMAGE_NUMBERS_MODE = () -> data.damage_mode;
    public static final Supplier<Mode> HEALING_NUMBERS_MODE = () -> data.healing_mode;
    public static final Supplier<Double> DROP_XP = () -> data.xp_per_damage_on_hit;
    public static final Supplier<Integer> BOSS_HEALTH = () -> data.health;

    public enum Mode {
        ALL_ENTITIES, ALL_PLAYERS, LOCAL_PLAYER, NONE;
    }

    public enum DpsMode {
        DYNAMIC,
        STATIC,
        OFF
    }

    private static final class Data {
        boolean scarecrow = true;
        List<String> mobs_whitelist = new ArrayList<>(Collections.singletonList(""));
        List<String> mobs_blacklist = new ArrayList<>(Collections.singletonList(""));
        int scare_radius = 12;

        DpsMode DPS_mode = DpsMode.DYNAMIC;
        boolean disable_equipment_damage = true;
        double xp_per_damage_on_hit = 0d;
        boolean dummy_decoy = false;

        int health = 200;
        BossEvent.BossBarColor health_bar_color = BossEvent.BossBarColor.YELLOW;

        Mode damage_mode = Mode.NONE;
        Mode healing_mode = Mode.NONE;

        void sanitize() {
            if (mobs_whitelist == null) mobs_whitelist = new ArrayList<>(Collections.singletonList(""));
            if (mobs_blacklist == null) mobs_blacklist = new ArrayList<>(Collections.singletonList(""));
            scare_radius = Math.max(0, Math.min(100, scare_radius));
            if (DPS_mode == null) DPS_mode = DpsMode.DYNAMIC;
            xp_per_damage_on_hit = Math.max(0d, Math.min(100d, xp_per_damage_on_hit));
            health = Math.max(1, Math.min(1000000, health));
            if (health_bar_color == null) health_bar_color = BossEvent.BossBarColor.YELLOW;
            if (damage_mode == null) damage_mode = Mode.NONE;
            if (healing_mode == null) healing_mode = Mode.NONE;
        }
    }
}
