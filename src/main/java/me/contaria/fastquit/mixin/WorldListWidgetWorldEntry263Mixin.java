package me.contaria.fastquit.mixin;

import me.contaria.fastquit.FastQuit;
import me.contaria.fastquit.FastQuitConfig;
import me.contaria.fastquit.WorldInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldSelectionList.WorldListEntry.class)
public abstract class WorldListWidgetWorldEntry263Mixin extends WorldSelectionList.Entry {
    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    @Final
    LevelSummary summary;

    @Inject(
            method = "extractContent(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIZF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/StringWidget;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
                    ordinal = 0,
                    shift = At.Shift.AFTER
            ),
            remap = false
    )
    private void fastquit$renderSavingTimeOnWorldList263(GuiGraphicsExtractor context, int mouseX, int mouseY, boolean hovered, float deltaTicks, CallbackInfo ci) {
        if (FastQuitConfig.showSavingTime() != FastQuitConfig.ShowSavingTime.TRUE || FastQuit.hasWorldPlaytime()) {
            return;
        }
        FastQuit.getSavingWorld(this.minecraft.getLevelSource().getBaseDir().resolve(this.summary.getLevelId())).ifPresent(server -> {
            WorldInfo info = FastQuit.savingWorlds.get(server);
            if (info != null) {
                String time = info.getTimeSaving() + " ⌛";
                context.text(this.minecraft.font, time, this.getX() + this.getWidth() - this.minecraft.font.width(time) - 4, this.getY() + 1, -6939106, false);
            }
        });
    }
}
