package com.coordselector;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;

public class SelectionState {
    public static volatile BlockPos pos1 = null;
    public static volatile BlockPos pos2 = null;

    // Set each frame by DebugRendererMixin so SelectionRenderer can draw always-on outlines
    public static double lastCamX, lastCamY, lastCamZ;
    public static MultiBufferSource pendingBufferSource = null;
    public static PoseStack pendingMatrices = null;

    public static long calcVolume() {
        if (pos1 == null || pos2 == null) return 0;
        long dx = Math.abs(pos1.getX() - pos2.getX()) + 1;
        long dy = Math.abs(pos1.getY() - pos2.getY()) + 1;
        long dz = Math.abs(pos1.getZ() - pos2.getZ()) + 1;
        return dx * dy * dz;
    }
}
