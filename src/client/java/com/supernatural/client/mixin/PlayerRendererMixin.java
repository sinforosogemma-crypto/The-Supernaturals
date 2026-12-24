package com.supernatural.client.mixin;
import com.supernatural.client.BloodlineFeature;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.*;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerRendererMixin extends LivingEntityRenderer<AbstractClientPlayerEntity,PlayerEntityModel<AbstractClientPlayerEntity>> {
    public PlayerRendererMixin(EntityRendererFactory.Context ctx,PlayerEntityModel<AbstractClientPlayerEntity> model,float shadow){super(ctx,model,shadow);}
    @Inject(method="<init>",at=@At("TAIL"))
    private void supernatural$addFeature(EntityRendererFactory.Context ctx,boolean slim,CallbackInfo ci){this.addFeature(new BloodlineFeature((FeatureRendererContext)this));}
}
