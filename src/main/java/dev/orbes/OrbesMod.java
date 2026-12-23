package dev.orbes;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import java.util.EnumMap;
import java.util.Map;

public class OrbesMod implements ModInitializer {
    public static final String ID = "orbesguardianes";
    public static final Map<Element, Item> ORBS = new EnumMap<>(Element.class);

    public static final EntityType<GuardianEntity> GUARDIAN = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, id("guardian"),
            EntityType.Builder.<GuardianEntity>of(GuardianEntity::new, MobCategory.CREATURE)
                    .sized(0.9f, 1.6f).build("guardian"));

    public static final EntityType<ThrownOrb> THROWN_ORB = Registry.register(
            BuiltInRegistries.ENTITY_TYPE, id("thrown_orb"),
            EntityType.Builder.<ThrownOrb>of(ThrownOrb::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10).build("thrown_orb"));

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }

    @Override
    public void onInitialize() {
        for (Element element : Element.values()) {
            ORBS.put(element, Registry.register(BuiltInRegistries.ITEM, id("orbe_" + element.id),
                    new OrbItem(element, new Item.Properties().stacksTo(1))));
        }
        FabricDefaultAttributeRegistry.register(GUARDIAN, GuardianEntity.createAttributes());
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register(entries -> ORBS.values().forEach(entries::accept));
    }
}
