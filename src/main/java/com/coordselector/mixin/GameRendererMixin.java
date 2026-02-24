package com.coordselector.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.coordselector.SelectionRenderer;
import com.coordselector.SelectionState;

import java.lang.reflect.Field;

@Mixin(LevelRenderer.class)
public class GameRendererMixin {

    private static final Logger LOGGER = LoggerFactory.getLogger("coordselector");
    private static RenderType capturedLinesType = null;
    private static boolean loggedCapture = false;

    // When renderHitOutline fires, the VertexConsumer was obtained via 
    // outlineBufferSource.getBuffer(linesRenderType). We reflect into the
    // MultiBufferSource to find which RenderType maps to this VertexConsumer,
    // then cache it for use when looking at air.
    @Inject(method = "renderHitOutline", at = @At("HEAD"))
    private void onRenderHitOutline(
            PoseStack matrices,
            VertexConsumer vertexConsumer,
            double camX, double camY, double camZ,
            @org.spongepowered.asm.mixin.injection.Coerce Object hitContext,
            int i, float f,
            CallbackInfo ci) {

        // Try to capture the RenderType by reflecting into the buffer source's internal map
        if (capturedLinesType == null) {
            try {
                // The outline MultiBufferSource (OutlineBufferSource$EntityOutlineGenerator)
                // holds a reference to the outer OutlineBufferSource which has a map of
                // RenderType -> BufferBuilder. Find our VertexConsumer's key in that map.
                MultiBufferSource.BufferSource bs = Minecraft.getInstance().renderBuffers().bufferSource();
                for (Field f2 : bs.getClass().getDeclaredFields()) {
                    f2.setAccessible(true);
                    Object val = f2.get(bs);
                    if (val instanceof java.util.Map<?,?> map) {
                        for (var entry : map.entrySet()) {
                            if (entry.getValue() == vertexConsumer && entry.getKey() instanceof RenderType rt) {
                                capturedLinesType = rt;
                                LOGGER.info("[cs] Captured lines RenderType: {}", rt);
                                break;
                            }
                        }
                    }
                    if (capturedLinesType != null) break;
                }
                // Also try the vertexConsumer itself - it might have a renderType field
                if (capturedLinesType == null) {
                    for (Field f2 : vertexConsumer.getClass().getDeclaredFields()) {
                        f2.setAccessible(true);
                        Object val = f2.get(vertexConsumer);
                        if (val instanceof RenderType rt) {
                            capturedLinesType = rt;
                            LOGGER.info("[cs] Captured from VC field {}: {}", f2.getName(), rt);
                            break;
                        }
                    }
                }
                if (capturedLinesType == null && !loggedCapture) {
                    loggedCapture = true;
                    LOGGER.info("[cs] VC type: {}", vertexConsumer.getClass().getName());
                    for (Field f2 : vertexConsumer.getClass().getDeclaredFields())
                        LOGGER.info("[cs] VC field: {} = {}", f2.getName(), f2.getType().getSimpleName());
                }
            } catch (Exception e) {
                LOGGER.error("[cs] capture error", e);
            }
        }

        SelectionRenderer.renderInOutlinePass(matrices, vertexConsumer, camX, camY, camZ);
    }

    @Inject(method = "method_62210", at = @At("HEAD"), remap = true)
    private void onRenderOutlineAlways(
            @org.spongepowered.asm.mixin.injection.Coerce Object outlineVc,
            PoseStack matrices,
            boolean flag,
            @org.spongepowered.asm.mixin.injection.Coerce Object hitContext,
            CallbackInfo ci) {

        if (SelectionState.pos1 == null) return;
        if (capturedLinesType == null) return; // not captured yet - need to look at a block once first
        if (!(outlineVc instanceof MultiBufferSource mbs)) return;

        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().position();
        VertexConsumer vc = mbs.getBuffer(capturedLinesType);
        SelectionRenderer.renderInOutlinePass(matrices, vc, cam.x, cam.y, cam.z);
    }
}
