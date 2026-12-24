package com.miir.cartograph.client.gui.components;

import com.miir.cartograph.Cartograph;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Vector2d;
import org.joml.Vector2i;

public class PaintableViewportComponent extends AbstractWidget {

    protected static final int DEFAULT_PAINTING_RES = 1024;

    private Vector2d center;
    private int zoom = 1;
    private NativeImage image;
    private DynamicTexture painting;
    private Tool currentTool = Tool.BRUSH;
    private int brushSize = 1;
    protected int paintingWidth;

    public int currentColor = 0xFFFF0000;
    private static final int BORDER_WIDTH = 4;


    protected static final Identifier TEX_ID = Cartograph.id("painting");

    public PaintableViewportComponent(Minecraft minecraft, int x, int y, int width) {
        this(minecraft, x, y, width, DEFAULT_PAINTING_RES);
    }

    public PaintableViewportComponent(Minecraft minecraft, int x, int y, int width, int paintingResolution) {
        super(x, y, width, width, Component.empty());
        this.paintingWidth = paintingResolution;
        this.center = new Vector2d(0, 0);
        this.image = new NativeImage(NativeImage.Format.RGBA, paintingWidth, paintingWidth, false);
        this.image.fillRect(0, 0, paintingWidth, paintingWidth, 0xFF444444);
        this.image.fillRect(BORDER_WIDTH, BORDER_WIDTH, paintingWidth - BORDER_WIDTH * 2, paintingWidth - BORDER_WIDTH * 2, 0x88000000);
        this.painting = new DynamicTexture(TEX_ID::toString, this.image);
        minecraft.getTextureManager().register(TEX_ID, this.painting);
    }

    public void update() {
    }

    private Vector2i toImageCoords(double x, double y) {
        return this.toImageCoords(new Vector2d(x, y));
    }

    private Vector2i toImageCoords(Vector2d componentCoords) {
        Vector2d offsetPos = componentCoords.sub(this.center).sub(this.getX(), this.getY());
        offsetPos = offsetPos.mul((float) (this.painting.getPixels().getWidth()) / (float) this.width);
        return new Vector2i(Mth.floor(offsetPos.x), Mth.floor(offsetPos.y));
    }

    public NativeImage getPainting() {
        return this.painting.getPixels();
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        if (event.hasControlDown()) {
            this.brushSize++;
            if (event.hasAltDown()) {
                this.brushSize += 4;
            }
        } else if (event.hasShiftDown()) {
            if (this.brushSize > 1) {
                this.brushSize--;
                if (event.hasAltDown() && this.brushSize > 4) {
                    this.brushSize -= 4;
                }
            }
        } else {
            Vector2i px = this.toImageCoords(event.x(), event.y());
            this.paint(px);
        }
    }


    private void applyBrushStroke(Vector2i center, int color, int brushSize) {
        if (brushSize <= 0) return;
        if (brushSize == 1) {
            this.painting.getPixels().setPixel(center.x, center.y, color);
        } else {
            int radius = brushSize - 1;
            this.painting.getPixels().fillRect(
                    Math.max(0, center.x - radius),
                    Math.max(0, center.y - radius),
                    Math.min(paintingWidth - center.x + radius, radius * 2),
                    Math.min(paintingWidth - center.y + radius, radius * 2),
                    color
            );
        }
    }

    private void paint(Vector2i px) {
        if (px.x < 0 || px.x >= paintingWidth || px.y < 0 || px.y >= paintingWidth) {
            return;
        }
        switch (this.currentTool) {
            case BRUSH -> this.applyBrushStroke(px, this.currentColor, this.brushSize);
            case ERASER -> this.applyBrushStroke(px, 0x00_00_00_00, this.brushSize);
        }
        this.painting.upload();

    }

//    @Override
//    public void onRelease(MouseButtonEvent event) {
//        this.painting.upload();
//    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dx, double dy) {
//        if (event.hasShiftDown()) {
//            this.center.add(dx * this.zoom, dy * this.zoom);
//        } else {
            Vector2i px = this.toImageCoords(event.x(), event.y());
            this.paint(px);
//        }
    }

    public int setBrushSize(int size) {
        this.brushSize = size;
        return this.brushSize;
    }

    public int getBrushSize() {
        return this.brushSize;
    }

    public Tool setCurrentTool(Tool tool) {
        this.currentTool = tool;
        return tool;
    }

    public Tool getCurrentTool() {
        return this.currentTool;
    }

    public int getZoom() {
        return this.zoom;
    }

    public int setZoom(int zoom) {
        this.zoom = zoom;
        return this.zoom;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.blit(
                RenderPipelines.GUI_TEXTURED, TEX_ID,
                Mth.floor(this.getX() + center.x),
                Mth.floor(this.getY() + center.y),
                0.0F, 0.0F,
                this.width, this.height,
                this.width, this.height
        );
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {

    }

    public enum Tool {
        ERASER,
        BRUSH,
        PAN
    }
}
