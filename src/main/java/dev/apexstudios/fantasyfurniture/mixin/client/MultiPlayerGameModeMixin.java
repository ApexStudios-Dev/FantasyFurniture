package dev.apexstudios.fantasyfurniture.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.apexstudios.fantasyfurniture.block.FurnitureBlockHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiPlayerGameMode.class)
@Debug(export = true)
public abstract class MultiPlayerGameModeMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow private BlockPos destroyBlockPos;
    @Shadow private ItemStack destroyingItem;
    @Shadow private boolean isDestroying;

    @ModifyReturnValue(
            method = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;sameDestroyTarget(Lnet/minecraft/core/BlockPos;)Z",
            at = @At("RETURN")
    )
    private boolean sameDestroyTarget$FantasyFurniture(boolean original, BlockPos pos, @Local ItemStack selected) {
        if(!isDestroying || minecraft.level == null) {
            return original;
        }

        if(FurnitureBlockHelper.isSameFurniture(minecraft.level, pos, destroyBlockPos)) {
            return !destroyingItem.shouldCauseBlockBreakReset(selected);
        }

        return original;
    }
}
