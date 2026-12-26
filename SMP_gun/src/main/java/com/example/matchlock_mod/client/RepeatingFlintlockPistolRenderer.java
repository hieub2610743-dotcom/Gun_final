package com.example.matchlock_mod.client;

import com.example.matchlock_mod.item.RepeatingFlintlockPistolItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class RepeatingFlintlockPistolRenderer extends GeoItemRenderer<RepeatingFlintlockPistolItem> {
    private ModelTransformationMode currentMode = ModelTransformationMode.NONE;
    private boolean switchedToSkinLayer = false;

    public RepeatingFlintlockPistolRenderer() {
        super(new RepeatingFlintlockPistolModel());
    }

    @Override
    public void render(
        ItemStack stack,
        ModelTransformationMode transformType,
        MatrixStack poseStack,
        VertexConsumerProvider bufferSource,
        int packedLight,
        int packedOverlay
    ) {
        this.currentMode = transformType;
        this.switchedToSkinLayer = false;
        try {
            super.render(stack, transformType, poseStack, bufferSource, packedLight, packedOverlay);
        } finally {
            this.currentMode = ModelTransformationMode.NONE;
            this.switchedToSkinLayer = false;
        }
    }

    @Override
    public void renderRecursively(
        MatrixStack poseStack,
        RepeatingFlintlockPistolItem animatable,
        GeoBone bone,
        RenderLayer renderType,
        VertexConsumerProvider bufferSource,
        VertexConsumer buffer,
        boolean isReRender,
        float partialTick,
        int packedLight,
        int packedOverlay,
        float red,
        float green,
        float blue,
        float alpha
    ) {
        String name = bone.getName();
        boolean isRightArmGroup = name.startsWith("right_arm");
        boolean isLeftArmGroup = name.startsWith("left_arm");

        if (isRightArmGroup || isLeftArmGroup) {
            if (isReRender) {
                return;
            }
            boolean fpRight = this.currentMode == ModelTransformationMode.FIRST_PERSON_RIGHT_HAND;
            boolean fpLeft = this.currentMode == ModelTransformationMode.FIRST_PERSON_LEFT_HAND;

            if (isRightArmGroup && !fpRight) {
                return;
            }
            if (isLeftArmGroup && !fpLeft) {
                return;
            }

            MinecraftClient client = MinecraftClient.getInstance();
            AbstractClientPlayerEntity player = client.player;
            if (player == null) {
                return;
            }

            boolean isSlim = "slim".equals(player.getModel());
            if (name.endsWith("_slim") && !isSlim) {
                return;
            }
            if (name.endsWith("_wide") && isSlim) {
                return;
            }

            if ("right_arm".equals(name) || "left_arm".equals(name)) {
                super.renderRecursively(
                    poseStack, animatable, bone, renderType, bufferSource, buffer,
                    isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha
                );
                return;
            }

            RenderLayer skinLayer = RenderLayer.getEntityTranslucent(player.getSkinTexture());
            VertexConsumer skinBuffer = bufferSource.getBuffer(skinLayer);
            this.switchedToSkinLayer = true;
            super.renderRecursively(
                poseStack, animatable, bone, skinLayer, bufferSource, skinBuffer,
                isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha
            );
            return;
        }

        VertexConsumer activeBuffer = buffer;
        if (this.switchedToSkinLayer && renderType != null) {
            activeBuffer = bufferSource.getBuffer(renderType);
            this.switchedToSkinLayer = false;
        }
        super.renderRecursively(
            poseStack, animatable, bone, renderType, bufferSource, activeBuffer,
            isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha
        );
    }
}
