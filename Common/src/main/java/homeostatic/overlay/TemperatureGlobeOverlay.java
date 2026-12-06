package homeostatic.overlay;

import java.util.concurrent.atomic.AtomicBoolean;

import org.jspecify.annotations.Nullable;

import org.joml.Matrix3x2fStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

import homeostatic.common.temperature.TemperatureRange;
import homeostatic.config.ConfigHandler;
import homeostatic.Homeostatic;
import homeostatic.platform.Services;
import homeostatic.util.Alignment;
import homeostatic.util.ColorHelper;
import homeostatic.util.FontHelper;
import homeostatic.util.TempHelper;
import homeostatic.util.Tuple;

public class TemperatureGlobeOverlay extends Overlay {

    public final static Identifier SPRITE = Homeostatic.prefix("textures/gui/icons.png");
    protected final static int ICON_WIDTH = 18;
    protected final static int ICON_HEIGHT = 14;

    TemperatureGlobeOverlay() {}

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, Minecraft mc, @Nullable BlockPos pos, int scaledWidth, int scaledHeight) {
        final Player player = mc.player;
        Matrix3x2fStack matrix = guiGraphics.pose();

        if (player == null) return;

        Services.PLATFORM.getTemperatureData(player).ifPresent(data -> {
            Alignment.AlignmentType globePos = ConfigHandler.Client.newOverlay()
                ? ConfigHandler.Client.newOverlayGlobePosition()
                : ConfigHandler.Client.globePosition();
            int globeOffX = ConfigHandler.Client.newOverlay()
                ? ConfigHandler.Client.newOverlayGlobeOffsetX()
                : ConfigHandler.Client.globeOffsetX();
            int globeOffY = ConfigHandler.Client.newOverlay()
                ? ConfigHandler.Client.newOverlayGlobeOffsetY()
                : ConfigHandler.Client.globeOffsetY();
            int globeTextOffY = ConfigHandler.Client.newOverlay()
                ? ConfigHandler.Client.newOverlayGlobeTextOffsetY()
                : ConfigHandler.Client.globeTextOffsetY();

            int offsetX = Alignment.getX(globePos, scaledWidth, ICON_WIDTH, globeOffX);
            int pY = Alignment.getY(globePos, scaledHeight, globeOffY);
            float textScale = 0.5F;
            int textOffsetY = Alignment.getIconTextY(globePos, scaledHeight, globeTextOffY, textScale);
            int pV;
            int localPV;
            int pUOffset = 80; // sprite X offset
            String coreTempFormat = ConfigHandler.Client.showDegreeSymbol() ? "%.1f°" : "%.1f";
            String localTempFormat = ConfigHandler.Client.showDegreeSymbol() ? "%.0f°" : "%.0f";
            String coreTempSmall = String.format(coreTempFormat, TempHelper.convertMcTemp(data.getCoreTemperature(),
                ConfigHandler.Client.useFahrenheit()));
            String localTemp = String.format(localTempFormat, TempHelper.convertMcTemp(data.getLocalTemperature(),
                ConfigHandler.Client.useFahrenheit()));

            AtomicBoolean showTemperature = new AtomicBoolean(ConfigHandler.Common.showTemperatureValues());
            int coreOffsetX = Alignment.getIconTextX(globePos, scaledWidth,
                mc.font.width(coreTempSmall), globeOffX, textScale, ICON_WIDTH);
            int localOffsetX = Alignment.getIconTextX(globePos, scaledWidth,
                mc.font.width(localTemp), globeOffX, textScale, ICON_WIDTH);
            Tuple<TemperatureRange, Integer> localRangeStep = TempHelper.getLocalTemperatureRangeStep(data.getLocalTemperature());
            Tuple<TemperatureRange, Integer> coreRangeStep = TempHelper.getBodyTemperatureRangeStep(data.getCoreTemperature());
            pV = getTempOffset(coreRangeStep);
            localPV = getTempOffset(localRangeStep);

            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, SPRITE, offsetX, pY, pUOffset, pV, ICON_WIDTH, ICON_HEIGHT, 256, 256);
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, SPRITE, offsetX, pY, pUOffset + ICON_WIDTH, localPV, ICON_WIDTH, ICON_HEIGHT, 256, 256);

            if (ConfigHandler.Common.requireThermometer()) {
                Services.PLATFORM.getThermometerCapability(player).ifPresent(thermometer -> {
                    showTemperature.set(thermometer.hasThermometer());
                });
            }

            if (showTemperature.get()) {
                matrix.scale(textScale, textScale);

                FontHelper.draw(mc, guiGraphics, localTemp, localOffsetX - 1, textOffsetY - 19, ColorHelper.getLocalTemperatureColor(localRangeStep), true);
                FontHelper.draw(mc, guiGraphics, coreTempSmall, coreOffsetX - 1, textOffsetY, ColorHelper.getGlobeTemperatureColor(coreRangeStep), true);
            }

        });
    }

    private int getTempOffset(Tuple<TemperatureRange, Integer> rangeStep) {
        TemperatureRange range = rangeStep.getA();
        int step = rangeStep.getB() / 2;
        int offset;

        if (range == TemperatureRange.COLD) {
            offset = 120 + (step * 15);
        }
        else {
            offset = 120 - (step * 15);
        }

        return offset;
    }

}
