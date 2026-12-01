package cn.blockforge.generated.origoldsar.client;

import java.util.Locale;

import cn.blockforge.generated.origoldsar.UnvolunteerDummy;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.monster.witch.WitchModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.WitchRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** 测伤不愿者（1.3.2 彩蛋）：女巫的模型和贴图，头顶读数与测伤志愿者相同。 */
public class UnvolunteerDummyRenderer extends MobRenderer<UnvolunteerDummy, UnvolunteerDummyRenderer.State, WitchModel> {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/witch/witch.png");
    private static final int LINE_HEIGHT = 9;

    public UnvolunteerDummyRenderer(EntityRendererProvider.Context context) {
        super(context, new WitchModel(context.bakeLayer(ModelLayers.WITCH)), 0.5F);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(UnvolunteerDummy entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entityId = entity.getId();
        state.displayActive = entity.isDisplayActive();
        state.dps = entity.getDps();
        state.lastDamage = entity.getLastDamage();
    }

    @Override
    protected boolean shouldShowName(UnvolunteerDummy entity, double distanceToCameraSq) {
        float range = entity.isCrouching() ? 32.0F : 64.0F;
        if (distanceToCameraSq >= (double) (range * range)) {
            return false;
        }
        return entity.isDisplayActive() || entity.isCustomNameVisible();
    }

    @Override
    protected void submitNameDisplay(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.displayActive || state.nameTagAttachment == null) {
            super.submitNameDisplay(state, poseStack, collector, camera);
            return;
        }
        boolean seeThrough = !state.isDiscrete;
        Component line1 = Component.translatable("text.origolds_ar.volunteer_dps", format(state.dps));
        Component line2 = Component.translatable("text.origolds_ar.volunteer_last", format(state.lastDamage));
        collector.submitNameTag(poseStack, state.nameTagAttachment, -LINE_HEIGHT, line1,
                seeThrough, state.lightCoords, state.distanceToCameraSq, camera);
        collector.submitNameTag(poseStack, state.nameTagAttachment, 0, line2,
                seeThrough, state.lightCoords, state.distanceToCameraSq, camera);
    }

    private static String format(float value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    public static final class State extends WitchRenderState {
        boolean displayActive;
        float dps;
        float lastDamage;
    }
}
