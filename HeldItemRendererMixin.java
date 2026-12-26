package at.knifemod.mixin;

import at.knifemod.Anims;
import at.knifemod.Config;
import at.knifemod.KnifeRenderer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void knifemod$render(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
                                 float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                                 OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        int material = Config.material(item);
        if (material < 0 || player.isUsingSpyglass()) return;
        int type = Config.INSTANCE.style[material];
        if (type < 0 || type >= Anims.TYPES.length) return;
        KnifeRenderer.render((HeldItemRenderer) (Object) this, player, hand, type, material,
                swingProgress, equipProgress, matrices, queue, light);
        ci.cancel();
    }
}
