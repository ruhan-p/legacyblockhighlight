package com.infloat.legacyblockhighlight;

import com.infloat.legacyblockhighlight.config.BlockHighlightConfig;
import com.infloat.legacyblockhighlight.config.BlockHighlightConfig.FillMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.lwjgl.opengl.GL11;

public class BlockHighlightRenderer {

    public static void render(BlockHitResult hit, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        BlockPos pos = hit.getBlockPos();

        // Skip blocks
        Block block = client.world.getBlockState(pos).getBlock();
        if (block == Blocks.AIR || block == Blocks.WATER || block == Blocks.LAVA) return;

        Entity camera = client.player;
        double cx = camera.prevX + (camera.x - camera.prevX) * tickDelta;
        double cy = camera.prevY + (camera.y - camera.prevY) * tickDelta;
        double cz = camera.prevZ + (camera.z - camera.prevZ) * tickDelta;

        Box selectionBox = block.getSelectionBox(client.world, pos);
        if (selectionBox == null) return;

        Box box = new Box(
                selectionBox.minX - cx - 0.0001,
                selectionBox.minY - cy - 0.0001,
                selectionBox.minZ - cz - 0.0001,
                selectionBox.maxX - cx + 0.0001,
                selectionBox.maxY - cy + 0.0001,
                selectionBox.maxZ - cz + 0.0001
        );

        BlockHighlightConfig cfg = LegacyBlockHighlightMod.CONFIG;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LINE_BIT);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_CULL_FACE);
        if (cfg.otb) {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
        } else {
            GL11.glEnable(GL11.GL_DEPTH_TEST);
        }
        GL11.glDepthMask(false);

        if (cfg.fillEnabled) {
            if (cfg.fillMode == FillMode.VOLUME) {
                renderVolumeFill(box, cfg.fillRed, cfg.fillGreen, cfg.fillBlue, cfg.fillAlpha);
            } else {
                renderFaceFill(box, hit.direction, cfg.fillRed, cfg.fillGreen, cfg.fillBlue, cfg.fillAlpha);
            }
        }

        float or = cfg.outlineRed, og = cfg.outlineGreen, ob = cfg.outlineBlue;
        if (cfg.rainbowOutline) {
            float hue = (System.currentTimeMillis() % 5000) / 5000f;
            float[] rgb = hueToRgb(hue);
            or = rgb[0]; og = rgb[1]; ob = rgb[2];
        }
        renderOutline(box, or, og, ob, cfg.outlineAlpha, cfg.outlineThickness);

        GL11.glPopAttrib();
    }

    private static void renderOutline(Box b, float r, float g, float bl, float a, float thickness) {
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
        GL11.glLineWidth(thickness);
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        int ri = (int)(r * 255), gi = (int)(g * 255), bii = (int)(bl * 255), ai = (int)(a * 255);

        buf.begin(GL11.GL_LINES, VertexFormats.POSITION_COLOR);

        // Bottom face edges
        buf.vertex(b.minX, b.minY, b.minZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.minY, b.minZ).color(ri, gi, bii, ai).next();

        buf.vertex(b.maxX, b.minY, b.minZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();

        buf.vertex(b.maxX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.minX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();

        buf.vertex(b.minX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.minX, b.minY, b.minZ).color(ri, gi, bii, ai).next();

        // Top face edges
        buf.vertex(b.minX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();

        buf.vertex(b.maxX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();

        buf.vertex(b.maxX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.minX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();

        buf.vertex(b.minX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.minX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();

        // Vertical edges
        buf.vertex(b.minX, b.minY, b.minZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.minX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();

        buf.vertex(b.maxX, b.minY, b.minZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();

        buf.vertex(b.maxX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();

        buf.vertex(b.minX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.minX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();

        tess.draw();
    }

    private static float[] hueToRgb(float h) {
        int i = (int)(h * 6);
        float f = h * 6 - i;
        switch (i % 6) {
            case 0: return new float[]{1,     f,     0    };
            case 1: return new float[]{1 - f, 1,     0    };
            case 2: return new float[]{0,     1,     f    };
            case 3: return new float[]{0,     1 - f, 1    };
            case 4: return new float[]{f,     0,     1    };
            default: return new float[]{1,    0,     1 - f};
        }
    }

    private static void renderVolumeFill(Box b, float r, float g, float bl, float a) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        int ri = (int)(r * 255), gi = (int)(g * 255), bii = (int)(bl * 255), ai = (int)(a * 255);

        buf.begin(GL11.GL_QUADS, VertexFormats.POSITION_COLOR);

        // Down
        buf.vertex(b.minX, b.minY, b.minZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.minY, b.minZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.minX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();

        // Up
        buf.vertex(b.minX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.minX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();

        // North (-Z)
        buf.vertex(b.minX, b.minY, b.minZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.minX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.minY, b.minZ).color(ri, gi, bii, ai).next();

        // South (+Z)
        buf.vertex(b.maxX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.minX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.minX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();

        // West (-X)
        buf.vertex(b.minX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.minX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.minX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.minX, b.minY, b.minZ).color(ri, gi, bii, ai).next();

        // East (+X)
        buf.vertex(b.maxX, b.minY, b.minZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();
        buf.vertex(b.maxX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();

        tess.draw();
    }

    private static void renderFaceFill(Box b, Direction side, float r, float g, float bl, float a) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        int ri = (int)(r * 255), gi = (int)(g * 255), bii = (int)(bl * 255), ai = (int)(a * 255);

        buf.begin(GL11.GL_QUADS, VertexFormats.POSITION_COLOR);

        switch (side) {
            case DOWN:
                buf.vertex(b.minX, b.minY, b.minZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.maxX, b.minY, b.minZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.maxX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.minX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();
                break;
            case UP:
                buf.vertex(b.minX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.minX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.maxX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.maxX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();
                break;
            case NORTH:
                buf.vertex(b.minX, b.minY, b.minZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.minX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.maxX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.maxX, b.minY, b.minZ).color(ri, gi, bii, ai).next();
                break;
            case SOUTH:
                buf.vertex(b.maxX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.maxX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.minX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.minX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();
                break;
            case WEST:
                buf.vertex(b.minX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.minX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.minX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.minX, b.minY, b.minZ).color(ri, gi, bii, ai).next();
                break;
            case EAST:
                buf.vertex(b.maxX, b.minY, b.minZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.maxX, b.maxY, b.minZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.maxX, b.maxY, b.maxZ).color(ri, gi, bii, ai).next();
                buf.vertex(b.maxX, b.minY, b.maxZ).color(ri, gi, bii, ai).next();
                break;
        }

        tess.draw();
    }
}
