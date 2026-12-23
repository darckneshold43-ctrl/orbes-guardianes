package dev.orbes;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GuardianRenderer extends MobRenderer<GuardianEntity, GuardianModel> {
    public GuardianRenderer(EntityRendererProvider.Context context) {
        super(context, new GuardianModel(context.bakeLayer(GuardianModel.LAYER)), 0.6f);
    }

    @Override
    public ResourceLocation getTextureLocation(GuardianEntity entity) {
        return OrbesMod.id("textures/entity/" + entity.element().id + ".png");
    }
}
