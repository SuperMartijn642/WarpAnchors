package com.supermartijn642.warpanchors;

import com.supermartijn642.core.ClientUtils;
import com.supermartijn642.core.gui.WidgetScreen;
import com.supermartijn642.core.registry.ClientRegistrationHandler;
import com.supermartijn642.warpanchors.content.WarpAnchorBlock;
import com.supermartijn642.warpanchors.content.WarpAnchorBlockEntity;
import com.supermartijn642.warpanchors.content.WarpAnchorItemModel;
import com.supermartijn642.warpanchors.content.particle.WarpParticleProvider;
import com.supermartijn642.warpanchors.content.screen.WarpAnchorScreen;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;

import java.util.List;

public class WarpAnchorsClient {

    public static void init(FMLJavaModLoadingContext context){
        ClientRegistrationHandler handler = ClientRegistrationHandler.get(WarpAnchors.MODID);
        handler.registerItemModelType("colorable", WarpAnchorItemModel.CODEC);
        RegisterColorHandlersEvent.Block.BUS.addListener(e -> {
            e.register(
                List.of(state -> state.getValue(WarpAnchorBlock.COLOR).getTint()),
                WarpAnchors.warpAnchor
            );
        });
        // Client registries are only writable during their RegisterEvent
        RegisterEvent.getBus(context.getModBusGroup()).addListener(WarpAnchorsClient::onRegister);
    }

    private static void onRegister(RegisterEvent e){
        if(e.getRegistryKey().equals(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE.key()))
            Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, WarpAnchors.identifier("color"), WarpAnchorItemModel.TINT_CODEC);
        else if(e.getRegistryKey().equals(BuiltInClientRegistries.PARTICLE_PROVIDER.key()))
            ParticleResources.register((WritableRegistry)BuiltInClientRegistries.PARTICLE_PROVIDER, WarpAnchors.warpParticle, WarpParticleProvider::new);
    }

    public static void showAnchorScreen(BlockPos pos, boolean editable){
        if(ClientUtils.getWorld().getBlockEntity(pos) instanceof WarpAnchorBlockEntity anchor)
            ClientUtils.displayScreen(WidgetScreen.of(new WarpAnchorScreen(anchor, editable)));
    }
}
