package id.fourstones;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import java.util.*;

public final class Content {
    public static final Map<Power, Item> STONES = new EnumMap<>(Power.class);
    public static final Map<Power, Item> SUMMONS = new EnumMap<>(Power.class);
    public static final Map<Power, EntityType<BossEntity>> BOSSES = new EnumMap<>(Power.class);
    public static EntityType<ThornSpikeEntity> THORN_SPIKE;
    public static Item WATER_SWORD;
    public static Item TIME_BOW;

    public static void register() {
        List<Item> all = new ArrayList<>();
        for (Power p : Power.values()) {
            EntityType<BossEntity> type = FabricEntityTypeBuilder
                    .<BossEntity>create(SpawnGroup.MONSTER, (t, w) -> new BossEntity(t, w, p))
                    .dimensions(EntityDimensions.fixed(0.9f, 2.9f)).build();
            Registry.register(Registries.ENTITY_TYPE, FourStones.id(p.id + "_boss"), type);
            FabricDefaultAttributeRegistry.register(type, BossEntity.attributes(p));
            BOSSES.put(p, type);
            STONES.put(p, item(p.id + "_stone", new StoneItem(p), all));
            SUMMONS.put(p, item(p.id + "_summon", new SummonItem(p), all));
            item(p.id + "_boss_spawn_egg", new SpawnEggItem(type, 0x222222, p.color, new Item.Settings()), all);
        }
        THORN_SPIKE = Registry.register(Registries.ENTITY_TYPE, FourStones.id("thorn_spike"),
                FabricEntityTypeBuilder.<ThornSpikeEntity>create(SpawnGroup.MISC, ThornSpikeEntity::new)
                        .dimensions(EntityDimensions.fixed(0.4f, 1.8f)).disableSaving().build());
        WATER_SWORD = item("water_sword", new WaterSwordItem(), all);
        TIME_BOW = item("time_bow", new TimeBowItem(), all);
        Registry.register(Registries.ITEM_GROUP, FourStones.id("main"), FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.fourstones"))
                .icon(() -> new ItemStack(STONES.get(Power.MIGHT)))
                .entries((ctx, entries) -> all.stream()
                        .filter(i -> i != WATER_SWORD && i != TIME_BOW).forEach(entries::add))
                .build());
    }

    private static Item item(String name, Item item, List<Item> all) {
        all.add(item);
        return Registry.register(Registries.ITEM, FourStones.id(name), item);
    }
}
