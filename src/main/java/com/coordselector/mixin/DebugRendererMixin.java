package com.coordselector.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.coordselector.SelectionRenderer;
import com.coordselector.SelectionState;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

@Mixin(DebugRenderer.class)
public class DebugRendererMixin {

    private static final Logger LOGGER = LoggerFactory.getLogger("coordselector");
    private static boolean logged = false;

    @Inject(method = "render", at = @At("HEAD"))
    private void onDebugRender(
            PoseStack matrices,
            @org.spongepowered.asm.mixin.injection.Coerce Object bufferSourceArg,
            double camX, double camY, double camZ,
            CallbackInfo ci) {

        if (!logged) {
            logged = true;
            // Log ALL methods and fields of RenderType
            try {
                var methods = RenderType.class.getMethods();
                for (var m : methods) {
                    LOGGER.info("[cs] RT method: {} ({})", m.getName(), 
                        Arrays.toString(m.getParameterTypes()));
                }
                var fields = RenderType.class.getFields();
                for (var f : fields) {
                    LOGGER.info("[cs] RT field: {} type={}", f.getName(), f.getType().getName());
                }
                // Also check superclass
                LOGGER.info("[cs] RT superclass: {}", RenderType.class.getSuperclass());
                
                // Log what bufferSourceArg is
                LOGGER.info("[cs] bufferSourceArg type: {}", bufferSourceArg.getClass().getName());
                LOGGER.info("[cs] bufferSourceArg interfaces: {}", 
                    Arrays.toString(bufferSourceArg.getClass().getInterfaces()));
            } catch (Exception e) {
                LOGGER.error("[cs] reflection error: {}", e.getMessage());
            }
        }

        if (SelectionState.pos1 == null) return;
        if (!(bufferSourceArg instanceof MultiBufferSource bufferSource)) {
            if (!logged) LOGGER.info("[cs] bufferSourceArg is NOT MultiBufferSource");
            return;
        }

        SelectionState.lastCamX = camX;
        SelectionState.lastCamY = camY;
        SelectionState.lastCamZ = camZ;
    }
}
