package com.hollow.client;

import com.hollow.HollowEntity;
import com.hollow.HollowMod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.util.Mth;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class HollowRenderer extends HumanoidMobRenderer<HollowEntity, PlayerModel<HollowEntity>> {
    static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(HollowMod.ID, "textures/entity/" + name + ".png");
    }

    public HollowRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context), 0.6F);
        addLayer(new HumanoidArmorLayer<>(this,
            new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
            new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
            context.getModelManager()));
    }

    @Override
    public ResourceLocation getTextureLocation(HollowEntity entity) { return texture("boss"); }

    @Override
    protected void scale(HollowEntity entity, PoseStack pose, float partialTick) { pose.scale(1.1F, 1.1F, 1.1F); }

    @Override
    public void render(HollowEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        model.rightArmPose = entity.getMainHandItem().is(net.minecraft.world.item.Items.BOW)
            ? HumanoidModel.ArmPose.BOW_AND_ARROW : HumanoidModel.ArmPose.ITEM;
        model.leftArmPose = entity.isUsingItem() ? HumanoidModel.ArmPose.BLOCK : HumanoidModel.ArmPose.ITEM;
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    private static class Model extends PlayerModel<HollowEntity> {
        Model(EntityRendererProvider.Context context) {
            super(context.bakeLayer(ModelLayers.PLAYER), false);
        }

        @Override
        public void setupAnim(HollowEntity e, float swing, float amount, float age, float headYaw, float headPitch) {
            super.setupAnim(e, swing, amount, age, headYaw, headPitch);
            float step = swing * 0.6662F;
            float breathe = Mth.sin(age * 0.09F);
            head.zRot = 0;
            if (e.execTime() >= 0) {                       // kill cutscene
                float t = e.execTime() + (age - e.tickCount);
                if (t < 63) {                              // guard stance
                    lean(0.2F);
                    rightArm.xRot = -0.9F;
                    rightArm.yRot = -0.2F;
                    leftArm.xRot = -0.4F;
                } else if (t < 74) {                       // crouch behind
                    lean(0.6F);
                    rightArm.xRot = 0.7F;
                    leftArm.xRot = 0.7F;
                    head.xRot = -0.4F;
                } else if (t < 98) {                       // lift, draw sword back
                    float k = ease(t, 74, 92);
                    leftArm.xRot = -1.2F - k * 0.9F;
                    rightArm.xRot = -0.5F + k * 1.4F;
                    rightArm.yRot = -0.6F * k;
                    body.yRot = -0.35F * k;
                    head.zRot = 0.5F * k;
                } else {                                   // strike
                    rightArm.xRot = -1.6F;
                    leftArm.xRot = -2.0F + ease(t, 100, 108) * 2.0F;
                    body.yRot = 0.35F;
                    lean(0.25F);
                }
            } else if (e.introTime() >= 0) {               // phase 2 cutscene
                float t = e.introTime() + (age - e.tickCount);
                float shake = Mth.sin(age * 3.1F) * 0.06F;
                if (t < 56) {                              // on one knee, armor slams on
                    float k = ease(t, 0, 12);
                    lean(0.55F * k);
                    head.xRot = 0.7F * k;
                    rightLeg.xRot = -1.4F * k;
                    leftLeg.xRot = 0.9F * k;
                    float hit = t >= 16 ? 1 - ((t - 16) % 10) / 10F : 0;
                    rightArm.xRot = -0.6F * k - hit * 0.5F + shake;
                    leftArm.xRot = -0.6F * k - hit * 0.5F - shake;
                    rightArm.zRot = 0.3F + hit * 0.5F;
                    leftArm.zRot = -0.3F - hit * 0.5F;
                } else {                                   // rise and roar
                    float k = ease(t, 56, 64);
                    lean(-0.2F * k);
                    head.xRot = -0.9F * k + shake;
                    head.zRot = shake * 2;
                    rightArm.zRot = 1.7F * k + shake;
                    leftArm.zRot = -1.7F * k - shake;
                    rightArm.xRot = -0.3F;
                    leftArm.xRot = -0.3F;
                }
            } else if (e.onClimbable()) {                  // wall
                float climb = Mth.sin(age * 0.7F);
                rightArm.xRot = -2.6F + climb * 0.6F;
                leftArm.xRot = -2.6F - climb * 0.6F;
                rightLeg.xRot = -0.6F - climb * 0.6F;
                leftLeg.xRot = -0.6F + climb * 0.6F;
            } else if (!e.onGround()) {                    // jump
                rightArm.zRot = 0.9F;
                leftArm.zRot = -0.9F;
                rightArm.xRot = -0.8F;
                leftArm.xRot = -0.8F;
                rightLeg.xRot = -1.0F;
                leftLeg.xRot = 0.4F;
            } else if (e.isAggressive() && amount > 0.3F) { // run
                lean(0.45F);
                rightLeg.xRot = Mth.cos(step) * 1.5F * amount;
                leftLeg.xRot = -rightLeg.xRot;
                rightArm.xRot = 0.9F;
                leftArm.xRot = 0.9F;
                rightArm.zRot = 0.25F;
                leftArm.zRot = -0.25F;
            } else if (amount > 0.05F) {                   // stalking walk
                lean(0.2F);
                rightArm.xRot = -0.2F + Mth.cos(step) * 0.3F * amount;
                leftArm.xRot = -0.2F - Mth.cos(step) * 0.3F * amount;
                head.zRot = Mth.sin(step * 0.5F) * 0.25F;
            } else {                                       // idle
                lean(0.08F + breathe * 0.03F);
                rightArm.zRot = 0.12F + breathe * 0.06F;
                leftArm.zRot = -0.12F - breathe * 0.06F;
                head.xRot += 0.25F;
                head.zRot = age % 70 < 6 ? 0.7F : breathe * 0.1F;
            }
            if (attackTime > 0) {                          // three slashes
                float swingArc = Mth.sin(Mth.sqrt(attackTime) * Mth.PI);
                if (e.slash() == 0) {
                    rightArm.xRot = -2.4F + attackTime * 2.6F;
                    body.yRot = swingArc * 0.4F;
                } else if (e.slash() == 1) {
                    rightArm.xRot = -1.5F;
                    rightArm.yRot = -1.3F + attackTime * 2.4F;
                    body.yRot = -0.5F + attackTime;
                } else {
                    rightArm.xRot = -3.0F + attackTime * 2.8F;
                    leftArm.xRot = rightArm.xRot;
                    lean(swingArc * 0.5F);
                }
            }
            hat.copyFrom(head);
            jacket.copyFrom(body);
            leftSleeve.copyFrom(leftArm);
            rightSleeve.copyFrom(rightArm);
            leftPants.copyFrom(leftLeg);
            rightPants.copyFrom(rightLeg);
        }

        private static float ease(float t, float from, float to) {
            float k = Mth.clamp((t - from) / (to - from), 0, 1);
            return k * k * (3 - 2 * k);
        }

        private void lean(float angle) {
            body.xRot = angle;
            rightLeg.z = angle * 10;
            leftLeg.z = angle * 10;
        }
    }
}
