package dev.orbes;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public class OrbesClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(GuardianModel.LAYER, GuardianModel::createBodyLayer);
        EntityRendererRegistry.register(OrbesMod.GUARDIAN, GuardianRenderer::new);
        EntityRendererRegistry.register(OrbesMod.THROWN_ORB, ThrownItemRenderer::new);
    }
}
