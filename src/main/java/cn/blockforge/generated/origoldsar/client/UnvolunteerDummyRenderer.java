package cn.blockforge.generated.origoldsar.client;

import cn.blockforge.generated.origoldsar.UnvolunteerDummy;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.WitchModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** 测伤不愿者（1.3.2 彩蛋）：女巫的模型和贴图，头顶读数与测伤志愿者相同。 */
public class UnvolunteerDummyRenderer extends MobRenderer<UnvolunteerDummy, WitchModel<UnvolunteerDummy>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/witch.png");

    public UnvolunteerDummyRenderer(EntityRendererProvider.Context context) {
        super(context, new WitchModel<>(context.bakeLayer(ModelLayers.WITCH)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(UnvolunteerDummy entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(UnvolunteerDummy entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    protected boolean shouldShowName(UnvolunteerDummy entity) {
        double distance = this.entityRenderDispatcher.distanceToSqr(entity);
        float range = entity.isCrouching() ? 32.0F : 64.0F;
        if (distance >= (double) (range * range)) {
            return false;
        }
        return entity.isDisplayActive() || entity.isCustomNameVisible();
    }

    @Override
    protected void renderNameTag(UnvolunteerDummy entity, Component component, PoseStack poseStack,
                                 MultiBufferSource bufferSource, int packedLight, float partialTick) {
        if (!entity.isDisplayActive()) {
            super.renderNameTag(entity, component, poseStack, bufferSource, packedLight, partialTick);
            return;
        }
        VolunteerDummyRenderer.renderReadout(entity, poseStack, bufferSource, packedLight, partialTick,
                this.entityRenderDispatcher, this.getFont());
    }
}
