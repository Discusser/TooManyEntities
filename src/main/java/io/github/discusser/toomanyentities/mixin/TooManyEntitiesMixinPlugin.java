package io.github.discusser.toomanyentities.mixin;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public class TooManyEntitiesMixinPlugin implements IMixinConfigPlugin {
    static boolean isModPresent(String modid) {
        return ModList.get() == null ? FMLLoader.getCurrent().getLoadingModList().getModFileById(modid) != null :
               ModList.get().isLoaded(modid);
    }

    private static final Supplier<Boolean> entityCullingLoaded = () -> isModPresent("entityculling");

    private static final Map<String, Supplier<Boolean>> CONDITIONS = Map.of(
            "io.github.discusser.toomanyentities.mixin.client.EntityCullingWorldRendererMixin", entityCullingLoaded,
            "io.github.discusser.toomanyentities.mixin.client.LevelRendererMixin", () -> !entityCullingLoaded.get());

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return CONDITIONS.getOrDefault(mixinClassName, () -> true).get();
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

    }
}
