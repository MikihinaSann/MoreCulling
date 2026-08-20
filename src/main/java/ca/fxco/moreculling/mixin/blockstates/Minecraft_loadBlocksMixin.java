package ca.fxco.moreculling.mixin.blockstates;

import ca.fxco.moreculling.MoreCulling;
import ca.fxco.moreculling.api.block.MoreBlockCulling;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class Minecraft_loadBlocksMixin {


    @Inject(
            method = "<init>(Lnet/minecraft/client/Options;)V",
            at = @At("RETURN")
    )
    private void onInit(Options args, CallbackInfo ci) {
        BuiltInRegistries.BLOCK.forEach(block -> {
            ((MoreBlockCulling) block).setCanCull(MoreCulling.CONFIG.modCompatibility.putIfAbsent(
                    BuiltInRegistries.BLOCK.getKey(block).getNamespace(),
                    MoreCulling.CONFIG.useOnModdedBlocksByDefault
            ));
        });
        MoreCulling.LOGGER.info("Cached all modded block culling states");
    }
}
