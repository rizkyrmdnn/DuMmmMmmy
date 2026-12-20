package net.mehvahdjukaar.dummmmmmy.configs;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.fabricmc.loader.api.FabricLoader;
import net.mehvahdjukaar.dummmmmmy.Dummmmmmy;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static net.mehvahdjukaar.dummmmmmy.Dummmmmmy.*;

public class ClientConfigs {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("dummmmmmy-client.json");

    private static Data data = new Data();
    private static Map<IdOrTagPredicate, Integer> compiledColors = defaultColorMap();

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
        rebuildColorMap();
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

    private static void rebuildColorMap() {
        Map<IdOrTagPredicate, Integer> map = new LinkedHashMap<>();
        for (var entry : data.damage_type_colors.entrySet()) {
            var predResult = IdOrTagPredicate.read(entry.getKey());
            var color = parseHexColor(entry.getValue());
            if (predResult.result().isPresent() && color != null) {
                map.put(predResult.result().get(), color);
            }
        }
        compiledColors = map;
    }

    private static String formatHexColor(int rgb) {
        return String.format(Locale.ROOT, "#%06X", rgb & 0xFFFFFF);
    }

    private static Integer parseHexColor(String value) {
        if (value == null) return null;
        String s = value.trim();
        if (s.startsWith("#")) s = s.substring(1);
        else if (s.startsWith("0x") || s.startsWith("0X")) s = s.substring(2);
        try {
            return (int) (Long.parseLong(s, 16) & 0xFFFFFF);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static final Supplier<Double> ANIMATION_INTENSITY = () -> data.animation_intensity;
    public static final Supplier<Boolean> SHOW_HEARTHS = () -> data.show_hearths;
    public static final Supplier<SkinType> SKIN = () -> data.texture;
    public static final Supplier<Boolean> DAMAGE_NUMBERS = () -> data.damage_numbers;
    public static final Supplier<Boolean> LIT_UP_PARTICLES = () -> data.full_bright;
    public static final Supplier<CritMode> CRIT_MODE = () -> data.crit_mode;
    public static final Supplier<Boolean> CRIT_BOLD = () -> data.crit_bold;
    public static final Supplier<Boolean> HAY_PARTICLES = () -> data.hay_particles;
    public static final Supplier<Map<IdOrTagPredicate, Integer>> DAMAGE_TO_COLORS = () -> compiledColors;

    private static final int COLOR_GENERIC = 0xffffff;
    private static final int COLOR_CRIT = 0xff0000;
    private static final int COLOR_DRAGON = 0xE600FF;
    private static final int COLOR_WITHER = 0x666666;
    private static final int COLOR_EXPLOSION = 0xFFBB29;
    private static final int COLOR_IND_MAGIC = 0x844CE7;
    private static final int COLOR_WATER = 0x1898E3;
    private static final int COLOR_FREEZING = 0x09D2FF;
    private static final int COLOR_TRIDENT = 0x00FF9D;
    private static final int COLOR_FIRE = 0xFF7700;
    private static final int COLOR_LIGHTNING = 0xFFF200;
    private static final int COLOR_CACTUS = 0x0FA209;
    private static final int COLOR_TRUE = 0x910038;
    private static final int COLOR_WARDEN = 0x074550;
    private static final int COLOR_WIND = 0xBEF3FF;
    private static final int COLOR_BLEED = 0x810A0A;

    private static Map<IdOrTagPredicate, Integer> defaultColorMap() {
        Map<IdOrTagPredicate, Integer> map = new LinkedHashMap<>();
        map.put(new IdPredicate(TRUE_DAMAGE.identifier()), COLOR_TRUE);
        map.put(new IdPredicate(CRITICAL_DAMAGE.identifier()), COLOR_CRIT);
        map.put(new IdPredicate("generic"), COLOR_GENERIC);
        map.put(new IdPredicate("trident"), COLOR_TRIDENT);
        map.put(new IdPredicate("dragon_breath"), COLOR_DRAGON);
        map.put(new IdPredicate("sonic_boom"), COLOR_WARDEN);
        map.put(new IdPredicate("wind_charge"), COLOR_WIND);
        map.put(new IdPredicate("attributeslib:bleeding"), COLOR_BLEED);
        map.put(new TagPredicate(IS_EXPLOSION), COLOR_EXPLOSION);
        map.put(new TagPredicate(IS_COLD), COLOR_FREEZING);
        map.put(new TagPredicate(IS_THORN), COLOR_CACTUS);
        map.put(new TagPredicate(IS_FIRE), COLOR_FIRE);
        map.put(new TagPredicate(IS_WITHER), COLOR_WITHER);
        map.put(new TagPredicate(DamageTypeTags.IS_LIGHTNING), COLOR_LIGHTNING);
        map.put(new TagPredicate(DamageTypeTags.IS_DROWNING), COLOR_WATER);
        map.put(new TagPredicate(DamageTypeTags.WITCH_RESISTANT_TO), COLOR_IND_MAGIC);
        return map;
    }

    private static LinkedHashMap<String, String> defaultColorStrings() {
        LinkedHashMap<String, String> map = new LinkedHashMap<>();
        for (var e : defaultColorMap().entrySet()) {
            map.put(e.getKey().toString(), formatHexColor(e.getValue()));
        }
        return map;
    }

    private static final class Data {
        double animation_intensity = 0.75;
        SkinType texture = SkinType.DEFAULT;
        boolean hay_particles = true;

        boolean damage_numbers = true;
        boolean show_hearths = false;
        boolean full_bright = true;
        CritMode crit_mode = CritMode.COLOR_AND_MULTIPLIER;
        boolean crit_bold = false;
        LinkedHashMap<String, String> damage_type_colors = defaultColorStrings();

        void sanitize() {
            animation_intensity = Math.max(0.0, Math.min(2.0, animation_intensity));
            if (texture == null) texture = SkinType.DEFAULT;
            if (crit_mode == null) crit_mode = CritMode.COLOR_AND_MULTIPLIER;
            if (damage_type_colors == null) damage_type_colors = defaultColorStrings();
        }
    }

    // suboptimal but eh
    public static int getDamageColor(Holder<DamageType> damageTypeId) {
        var values = ClientConfigs.DAMAGE_TO_COLORS.get();

        for (var e : values.entrySet()) {
            if (e.getKey().test(damageTypeId)) {
                return e.getValue();
            }
        }
        return -1;
    }

    public enum SkinType {
        DEFAULT("dummy", "dummy_h"),
        ORIGINAL("dummy_1", "dummy_1"),
        ALTERNATIVE("dummy_3", "dummy_3_h"),
        DUNGEONS("dummy_2", "dummy_2_h");

        private final Identifier texture;
        private final Identifier shearedTexture;

        SkinType(String name, String shearedName) {
            texture = Dummmmmmy.res("textures/entity/" + name + ".png");
            shearedTexture = Dummmmmmy.res("textures/entity/" + shearedName + ".png");
        }

        public Identifier getSkin(Boolean sheared) {
            return sheared ? shearedTexture : texture;
        }
    }

    public interface IdOrTagPredicate extends Predicate<Holder<DamageType>> {
        String toString();

        Codec<IdOrTagPredicate> CODEC = Codec.STRING.comapFlatMap(IdOrTagPredicate::read, IdOrTagPredicate::toString).stable();

        static DataResult<IdOrTagPredicate> read(String location) {
            if (location.startsWith("#")) {
                return Identifier.read(location.substring(1)).map(TagPredicate::new);
            } else {
                return Identifier.read(location).map(IdPredicate::new);
            }
        }
    }

    record IdPredicate(Identifier id) implements IdOrTagPredicate {
        public IdPredicate(String name) {
            this(Identifier.tryParse(name));
        }

        @Override
        public String toString() {
            return id.toString();
        }

        @Override
        public boolean test(Holder<DamageType> holder) {
            return holder.unwrapKey().get().identifier().equals(id);
        }
    }

    record TagPredicate(TagKey<DamageType> tag) implements IdOrTagPredicate {

        public TagPredicate(Identifier resourceLocation) {
            this(TagKey.create(Registries.DAMAGE_TYPE, resourceLocation));
        }

        @Override
        public String toString() {
            return "#" + tag.location();
        }

        @Override
        public boolean test(Holder<DamageType> holder) {
            return holder.is(tag);
        }
    }

}
