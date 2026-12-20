package net.mehvahdjukaar.dummmmmmy;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.fabricmc.loader.api.FabricLoader;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyItem;
import net.mehvahdjukaar.dummmmmmy.configs.CommonConfigs;
import net.mehvahdjukaar.dummmmmmy.network.ModMessages;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.function.Supplier;

/**
 * Author: MehVahdJukaar
 */
public class Dummmmmmy {

    public static final String MOD_ID = "dummmmmmy";
    public static final Logger LOGGER = LogManager.getLogger();

    public static final boolean CRITICAL_STRIKE = FabricLoader.getInstance().isModLoaded("critical_strike");

    public static Identifier res(String name) {
        return Identifier.fromNamespaceAndPath(MOD_ID, name);
    }

    public static void init() {
        CommonConfigs.init();
        ModMessages.init();
        DispenserBlock.registerBehavior(DUMMY_ITEM.get(), new SpawnDummyBehavior());

        FabricDefaultAttributeRegistry.register(TARGET_DUMMY.get(), TargetDummyEntity.makeAttributes());
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT)
                .register(output -> output.insertBefore(Items.TOTEM_OF_UNDYING, DUMMY_ITEM.get()));

        //TODO: damage numbers for other entities
        // TODO: fix max 100 damage??
    }

    private static class SpawnDummyBehavior implements DispenseItemBehavior {
        @Override
        public ItemStack dispense(BlockSource dispenser, ItemStack itemStack) {
            Level world = dispenser.level();
            Direction direction = dispenser.state().getValue(DispenserBlock.FACING);
            BlockPos pos = dispenser.pos().relative(direction);

            TargetDummyEntity dummy = new TargetDummyEntity(world);
            float rot = direction.toYRot();
            dummy.snapTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, rot, 0.0F);
            dummy.setYHeadRot(rot);

            world.addFreshEntity(dummy);
            itemStack.shrink(1);
            world.levelEvent(1000, dispenser.pos(), 0);
            return itemStack;
        }
    }

    public static final String TARGET_DUMMY_NAME = "target_dummy";
    private static final ResourceKey<EntityType<?>> TARGET_DUMMY_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, res(TARGET_DUMMY_NAME));
    private static final EntityType<TargetDummyEntity> TARGET_DUMMY_TYPE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            TARGET_DUMMY_KEY,
            EntityType.Builder.<TargetDummyEntity>of(TargetDummyEntity::new, MobCategory.MISC)
                    .clientTrackingRange(10)
                    .updateInterval(40)
                    .sized(0.6f, 2f)
                    .build(TARGET_DUMMY_KEY));
    public static final Supplier<EntityType<TargetDummyEntity>> TARGET_DUMMY = () -> TARGET_DUMMY_TYPE;

    private static final ResourceKey<Item> DUMMY_ITEM_KEY =
            ResourceKey.create(Registries.ITEM, res(TARGET_DUMMY_NAME));
    private static final Item DUMMY_ITEM_INSTANCE = Registry.register(
            BuiltInRegistries.ITEM,
            DUMMY_ITEM_KEY,
            new TargetDummyItem(new Item.Properties().setId(DUMMY_ITEM_KEY).stacksTo(16)));
    public static final Supplier<Item> DUMMY_ITEM = () -> DUMMY_ITEM_INSTANCE;

    private static final SimpleParticleType NUMBER_PARTICLE_INSTANCE = Registry.register(
            BuiltInRegistries.PARTICLE_TYPE, res("number"), FabricParticleTypes.simple());
    public static final Supplier<SimpleParticleType> NUMBER_PARTICLE = () -> NUMBER_PARTICLE_INSTANCE;

    private static final SimpleParticleType HAY_PARTICLE_INSTANCE = Registry.register(
            BuiltInRegistries.PARTICLE_TYPE, res("hay"), FabricParticleTypes.simple());
    public static final Supplier<SimpleParticleType> HAY_PARTICLE = () -> HAY_PARTICLE_INSTANCE;

    public static final TagKey<Item> AQUATIC_MOB_HEADS = TagKey.create(Registries.ITEM, res("aquatic_mob_heads"));
    public static final TagKey<Item> ARTHROPOD_HEADS = TagKey.create(Registries.ITEM, res("arthropod_heads"));
    public static final TagKey<Item> NETHER_MOB_HEADS = TagKey.create(Registries.ITEM, res("nether_mob_heads"));
    public static final TagKey<Item> UNDEAD_HEADS = TagKey.create(Registries.ITEM, res("undead_heads"));

    public static final TagKey<DamageType> IS_THORN = TagKey.create(Registries.DAMAGE_TYPE, res("is_thorn"));
    public static final TagKey<DamageType> IS_FIRE = TagKey.create(Registries.DAMAGE_TYPE, res("is_fire"));
    public static final TagKey<DamageType> IS_EXPLOSION = TagKey.create(Registries.DAMAGE_TYPE, res("is_explosion"));
    public static final TagKey<DamageType> IS_WITHER = TagKey.create(Registries.DAMAGE_TYPE, res("is_wither"));
    public static final TagKey<DamageType> IS_COLD = TagKey.create(Registries.DAMAGE_TYPE, res("is_cold"));

    public static final ResourceKey<DamageType> TRUE_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, res("true"));
    public static final ResourceKey<DamageType> CRITICAL_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, res("critical"));

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setDecimalSeparator('.');
        DF1 = new DecimalFormat("#.##", symbols);
        DF2 = new DecimalFormat("#.#", symbols);
    }

    public static final DecimalFormat DF2;
    public static final DecimalFormat DF1;
}
