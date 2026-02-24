package com.coordselector;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.BlockPos;
import org.joml.Matrix4f;

import java.awt.Color;

public class SelectionRenderer {

    /**
     * Called from the mixin. cameraX/Y/Z come straight from the mixin args.
     */
    public static void renderInOutlinePass(PoseStack matrices, VertexConsumer lines,
                                           double cameraX, double cameraY, double cameraZ) {
        BlockPos p1 = SelectionState.pos1;
        BlockPos p2 = SelectionState.pos2;
        if (p1 == null) return;

        CoordSelectorConfig cfg = CoordSelectorConfig.get();
        Matrix4f mat = matrices.last().pose();

        if (p2 == null) {
            drawBox(mat, lines,
                    p1.getX() - cameraX, p1.getY() - cameraY, p1.getZ() - cameraZ,
                    p1.getX() - cameraX + 1, p1.getY() - cameraY + 1, p1.getZ() - cameraZ + 1,
                    cfg.pos1Color);
        } else {
            int minX = Math.min(p1.getX(), p2.getX());
            int minY = Math.min(p1.getY(), p2.getY());
            int minZ = Math.min(p1.getZ(), p2.getZ());
            int maxX = Math.max(p1.getX(), p2.getX()) + 1;
            int maxY = Math.max(p1.getY(), p2.getY()) + 1;
            int maxZ = Math.max(p1.getZ(), p2.getZ()) + 1;

            // Selection region box
            drawBox(mat, lines,
                    minX - cameraX, minY - cameraY, minZ - cameraZ,
                    maxX - cameraX, maxY - cameraY, maxZ - cameraZ,
                    cfg.selectionColor);

            // Pos1 marker
            drawBox(mat, lines,
                    p1.getX() - cameraX, p1.getY() - cameraY, p1.getZ() - cameraZ,
                    p1.getX() - cameraX + 1, p1.getY() - cameraY + 1, p1.getZ() - cameraZ + 1,
                    cfg.pos1Color);

            // Pos2 marker
            drawBox(mat, lines,
                    p2.getX() - cameraX, p2.getY() - cameraY, p2.getZ() - cameraZ,
                    p2.getX() - cameraX + 1, p2.getY() - cameraY + 1, p2.getZ() - cameraZ + 1,
                    cfg.pos2Color);
        }
    }

    private static void drawBox(Matrix4f mat, VertexConsumer lines,
                                double x1, double y1, double z1,
                                double x2, double y2, double z2,
                                Color color) {
        float r = color.getRed() / 255f;
        float g = color.getGreen() / 255f;
        float b = color.getBlue() / 255f;

        float fx1 = (float) x1, fy1 = (float) y1, fz1 = (float) z1;
        float fx2 = (float) x2, fy2 = (float) y2, fz2 = (float) z2;

        // 12 edges of a box
        line(mat, lines, fx1, fy1, fz1, fx2, fy1, fz1, r, g, b);
        line(mat, lines, fx2, fy1, fz1, fx2, fy1, fz2, r, g, b);
        line(mat, lines, fx2, fy1, fz2, fx1, fy1, fz2, r, g, b);
        line(mat, lines, fx1, fy1, fz2, fx1, fy1, fz1, r, g, b);

        line(mat, lines, fx1, fy2, fz1, fx2, fy2, fz1, r, g, b);
        line(mat, lines, fx2, fy2, fz1, fx2, fy2, fz2, r, g, b);
        line(mat, lines, fx2, fy2, fz2, fx1, fy2, fz2, r, g, b);
        line(mat, lines, fx1, fy2, fz2, fx1, fy2, fz1, r, g, b);

        line(mat, lines, fx1, fy1, fz1, fx1, fy2, fz1, r, g, b);
        line(mat, lines, fx2, fy1, fz1, fx2, fy2, fz1, r, g, b);
        line(mat, lines, fx2, fy1, fz2, fx2, fy2, fz2, r, g, b);
        line(mat, lines, fx1, fy1, fz2, fx1, fy2, fz2, r, g, b);
    }

    private static void line(Matrix4f mat, VertexConsumer lines,
                              float x1, float y1, float z1,
                              float x2, float y2, float z2,
                              float r, float g, float b) {
        float dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len == 0) return;
        float nx = dx / len, ny = dy / len, nz = dz / len;

        lines.addVertex(mat, x1, y1, z1).setColor(r, g, b, 1f).setNormal(nx, ny, nz).setLineWidth(CoordSelectorConfig.get().lineWidth);
        lines.addVertex(mat, x2, y2, z2).setColor(r, g, b, 1f).setNormal(nx, ny, nz).setLineWidth(CoordSelectorConfig.get().lineWidth);
    }
}
