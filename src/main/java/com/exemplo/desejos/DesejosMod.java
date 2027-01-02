/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EntityType$Builder
 *  net.minecraft.world.entity.MobCategory
 *  net.minecraft.world.item.CreativeModeTabs
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraftforge.event.BuildCreativeModeTabContentsEvent
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.fml.common.Mod
 *  net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.IForgeRegistry
 *  net.minecraftforge.registries.RegistryObject
 */
package com.exemplo.desejos;

import com.exemplo.desejos.Dragao;
import com.exemplo.desejos.Orbe;
import com.exemplo.desejos.Rede;
import java.util.ArrayList;
import java.util.List;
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
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

@Mod(value="desejos")
public class DesejosMod {
    public static final String MODID = "desejos";
    private static final DeferredRegister<Item> ITENS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ITEMS, (String)"desejos");
    private static final DeferredRegister<EntityType<?>> ENTIDADES = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ENTITY_TYPES, (String)"desejos");
    private static final DeferredRegister<SoundEvent> SONS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.SOUND_EVENTS, (String)"desejos");
    public static final List<RegistryObject<Item>> ORBES = new ArrayList<RegistryObject<Item>>();
    public static final RegistryObject<Item> RADAR;
    public static final RegistryObject<EntityType<Orbe>> ORBE;
    public static final RegistryObject<EntityType<Dragao>> DRAGAO;
    public static final RegistryObject<SoundEvent> VOZ;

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
            event.accept(RADAR);
            ORBES.forEach(arg_0 -> ((BuildCreativeModeTabContentsEvent)event).accept(arg_0));
        }
    }

    static {
        for (int i = 1; i <= 7; ++i) {
            ORBES.add((RegistryObject<Item>)ITENS.register("orbe_" + i, () -> new Item(new Item.Properties().stacksTo(1).fireResistant())));
        }
        RADAR = ITENS.register("radar", () -> new Item(new Item.Properties().stacksTo(1)));
        ORBE = ENTIDADES.register("orbe", () -> EntityType.Builder.of(Orbe::new, (MobCategory)MobCategory.MISC).sized(0.55f, 0.55f).clientTrackingRange(10).fireImmune().build("orbe"));
        DRAGAO = ENTIDADES.register("dragao", () -> EntityType.Builder.of(Dragao::new, (MobCategory)MobCategory.MISC).sized(2.0f, 2.0f).clientTrackingRange(16).fireImmune().updateInterval().build("dragao"));
        VOZ = SONS.register("voz", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)new ResourceLocation(MODID, "voz")));
    }
}

