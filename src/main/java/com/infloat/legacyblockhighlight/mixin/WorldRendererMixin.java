package com.infloat.legacyblockhighlight.mixin;

import com.infloat.legacyblockhighlight.BlockHighlightRenderer;
import com.infloat.legacyblockhighlight.LegacyBlockHighlightMod;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {

    @Inject(
            method = "drawBlockOutline",
            at = @At("HEAD"),
            cancellable = true
    )
    private void onDrawBlockOutline(PlayerEntity player, BlockHitResult hit, int mode, float tickDelta, CallbackInfo ci) {
        if (hit.type != BlockHitResult.Type.BLOCK) return;
        if (!LegacyBlockHighlightMod.CONFIG.enabled) return;
        ci.cancel();
        BlockHighlightRenderer.render(hit, tickDelta);
    }
}
