package homeostatic.overlay;

import java.util.Objects;

import org.joml.Matrix3x2fStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;

import homeostatic.config.ConfigHandler;

public class OverlayManager {

    public static final OverlayManager INSTANCE = new OverlayManager();
    public final WaterHud waterHud = new WaterHud();
    public final WetnessOverlay wetnessOverlay = new WetnessOverlay();
    public final TemperatureGlobeOverlay temperatureGlobeOverlay = new TemperatureGlobeOverlay();
    public final TemperatureInfo temperatureInfo = new TemperatureInfo();
    public final EnhancedVisualsOverlay enhancedVisualsOverlay = new EnhancedVisualsOverlay();
    public final HydrationOverlay hydrationOverlay = new HydrationOverlay();

    private OverlayManager() {}

    public void render(GuiGraphicsExtractor guiGraphics, Overlay overlay, boolean scaled, int rightHeight) {
        Matrix3x2fStack matrix = guiGraphics.pose();
        Minecraft mc = Minecraft.getInstance();
        BlockPos pos = Objects.requireNonNull(mc.getCameraEntity()).blockPosition();
        int scaledWidth;
        int scaledHeight;

        if (mc.level != null && mc.level.isLoaded(pos)) {
            if (scaled) {
                float scale = (float) ConfigHandler.Client.scale();
                scaledWidth = (int) (mc.getWindow().getGuiScaledWidth() / scale);
                scaledHeight = (int) (mc.getWindow().getGuiScaledHeight() / scale);

                matrix.pushMatrix();
                matrix.scale(scale, scale);
            }
            else {
                scaledWidth = mc.getWindow().getGuiScaledWidth();
                scaledHeight = mc.getWindow().getGuiScaledHeight() - rightHeight;
                matrix.pushMatrix();
            }

            overlay.render(guiGraphics, mc, pos, scaledWidth, scaledHeight);

            matrix.popMatrix();
        }

    }

    public void renderOverlay(GuiGraphicsExtractor guiGraphics) {
        render(guiGraphics, temperatureInfo, true, 0);
    }

    public void renderWaterOverlay(GuiGraphicsExtractor guiGraphics, int rightHeight) {
        if (ConfigHandler.Client.newOverlay() || ConfigHandler.Client.forceWaterBarPosition()) {
            rightHeight = 0;
        }

        render(guiGraphics, waterHud, false, rightHeight);
        render(guiGraphics, wetnessOverlay, false, 0);
    }

    public void renderTemperatureOverlay(GuiGraphicsExtractor guiGraphics) {
        render(guiGraphics, temperatureGlobeOverlay, false, 0);
    }

    public void renderEnhancedVisualsOverlay(GuiGraphicsExtractor guiGraphics) {
        render(guiGraphics, enhancedVisualsOverlay, false, 0);
    }

    public void renderHydrationOverlay(GuiGraphicsExtractor guiGraphics, int rightHeight) {
        if (ConfigHandler.Client.newOverlay() || ConfigHandler.Client.forceWaterBarPosition()) {
            rightHeight = 0;
        }

        render(guiGraphics, hydrationOverlay, false, rightHeight);
    }

}
