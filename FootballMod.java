package com.abnosy.footballmod;

import com.abnosy.footballmod.entity.FootballBot;
import com.abnosy.footballmod.entity.FootballEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(FootballMod.MODID)
public class FootballMod {
    public static final String MODID = "footballmod";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    public static final RegistryObject<Item> FOOTBALL = ITEMS.register("football",
            () -> new FootballItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> PITCH = ITEMS.register("pitch_builder",
            () -> new PitchItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> BOT_ITEM = ITEMS.register("bot",
            () -> new BotItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<EntityType<FootballEntity>> FOOTBALL_ENTITY = ENTITIES.register("football",
            () -> EntityType.Builder.<FootballEntity>of(FootballEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(8).updateInterval(1).build(MODID + ":football"));
    public static final RegistryObject<EntityType<FootballBot>> BOT = ENTITIES.register("bot",
            () -> EntityType.Builder.<FootballBot>of(FootballBot::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F).clientTrackingRange(8).build(MODID + ":bot"));

    public FootballMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        ENTITIES.register(bus);
        bus.addListener(this::addToTab);
        bus.addListener(this::addAttributes);
    }

    private void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(FOOTBALL);
            event.accept(PITCH);
            event.accept(BOT_ITEM);
        }
    }

    private void addAttributes(EntityAttributeCreationEvent event) {
        event.put(BOT.get(), FootballBot.createAttributes().build());
    }
}
