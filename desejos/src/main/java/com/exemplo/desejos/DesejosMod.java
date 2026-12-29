package com.exemplo.desejos;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

@Mod(DesejosMod.MODID)
public class DesejosMod {
    public static final String MODID = "desejos";

    private static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    private static final DeferredRegister<EntityType<?>> ENTIDADES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    private static final DeferredRegister<SoundEvent> SONS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MODID);

    public static final List<RegistryObject<Item>> ORBES = new ArrayList<>();
    public static final RegistryObject<Item> BUSSOLA;

    static {
        for (int i = 1; i <= 7; i++) {
            ORBES.add(ITENS.register("orbe_" + i, () -> new Item(new Item.Properties().stacksTo(1).fireResistant())));
        }
        BUSSOLA = ITENS.register("bussola", () -> new ItemBussola(new Item.Properties().stacksTo(1)));
    }

    public static final RegistryObject<EntityType<Orbe>> ORBE = ENTIDADES.register("orbe",
            () -> EntityType.Builder.<Orbe>of(Orbe::new, MobCategory.MISC)
                    .sized(0.9F, 0.9F).clientTrackingRange(10).fireImmune().build("orbe"));
    public static final RegistryObject<EntityType<Dragao>> DRAGAO = ENTIDADES.register("dragao",
            () -> EntityType.Builder.<Dragao>of(Dragao::new, MobCategory.MISC)
                    .sized(2, 2).clientTrackingRange(16).fireImmune().noSave().build("dragao"));
    public static final RegistryObject<SoundEvent> VOZ = SONS.register("voz",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, "voz")));

    public DesejosMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITENS.register(bus);
        ENTIDADES.register(bus);
        SONS.register(bus);
        bus.addListener(this::aoMontarAbas);
        Rede.registrar();
    }

    private void aoMontarAbas(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(BUSSOLA);
            ORBES.forEach(event::accept);
        }
    }
}
