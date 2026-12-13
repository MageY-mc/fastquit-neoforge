package me.contaria.fastquit.plugin;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;
import org.spongepowered.asm.util.Annotations;

import java.util.List;
import java.util.Set;

public class FastQuitMixinConfigPlugin implements IMixinConfigPlugin {

    private static final String WORLD_LIST_ENTRY = "net/minecraft/client/gui/screens/worldselection/WorldSelectionList$WorldListEntry";
    private static final String EXTRACT_CONTENT_264_DESC = "(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Z)V";
    private static final String EXTRACT_CONTENT_263_DESC = "(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIZF)V";

    private Boolean is264ExtractContent;

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.endsWith(".WorldListWidgetWorldEntry263Mixin")) {
            return !has264ExtractContent();
        }
        if (mixinClassName.endsWith(".WorldListWidgetWorldEntry264Mixin")) {
            return has264ExtractContent();
        }
        return true;
    }

    private boolean has264ExtractContent() {
        if (this.is264ExtractContent == null) {
            boolean detected264 = false;
            try {
                ClassNode node = MixinService.getService().getBytecodeProvider().getClassNode(WORLD_LIST_ENTRY, false);
                for (MethodNode method : node.methods) {
                    if ("extractContent".equals(method.name)) {
                        if (EXTRACT_CONTENT_264_DESC.equals(method.desc)) {
                            detected264 = true;
                            break;
                        }
                        if (EXTRACT_CONTENT_263_DESC.equals(method.desc)) {
                            detected264 = false;
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) {
                detected264 = false;
            }
            this.is264ExtractContent = detected264;
        }
        return this.is264ExtractContent;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        for (MethodNode method : targetClass.methods) {
            if (Annotations.getInvisible(method, Synchronized.class) != null) {
                method.access |= Opcodes.ACC_SYNCHRONIZED;
            }
        }
    }
}
