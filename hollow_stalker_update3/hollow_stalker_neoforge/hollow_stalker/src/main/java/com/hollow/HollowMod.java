package com.hollow;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(HollowMod.ID)
public class HollowMod {
    public static final String ID = "hollow";
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, ID);

    public static final DeferredHolder<EntityType<?>, EntityType<HollowEntity>> STALKER = ENTITIES.register("stalker",
        () -> EntityType.Builder.of(HollowEntity::new, MobCategory.MONSTER).sized(0.7F, 2.1F).clientTrackingRange(10).build("stalker"));
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC = SOUNDS.register("boss_music",
        () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(ID, "boss_music")));

    static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, ID);
    public static final DeferredHolder<MobEffect, MobEffect> TRICK = EFFECTS.register("trick",
        () -> new MobEffect(MobEffectCategory.HARMFUL, 0) {});

    public HollowMod(IEventBus bus) {
        EFFECTS.register(bus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Trick::tick);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Trick::commands);
        ENTITIES.register(bus);
        SOUNDS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(STALKER.get(), HollowEntity.attributes().build()));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Ritual::use);
    }
}
