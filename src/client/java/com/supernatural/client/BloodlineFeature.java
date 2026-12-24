package com.supernatural.client;

import com.supernatural.Supernatural;
import net.minecraft.client.model.*;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.feature.*;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class BloodlineFeature extends FeatureRenderer<AbstractClientPlayerEntity,PlayerEntityModel<AbstractClientPlayerEntity>> {
    private final ModelPart left,right,snout,ears,tail,claws;
    private static final Identifier TEX=Supernatural.id("textures/entity/bloodline.png");
    public BloodlineFeature(FeatureRendererContext<AbstractClientPlayerEntity,PlayerEntityModel<AbstractClientPlayerEntity>> context){
        super(context);
        ModelData data=new ModelData();ModelPartData root=data.getRoot();
        ModelPartData l=root.addChild("left",ModelPartBuilder.create()
            .uv(0,0).cuboid(-30,-10,0,30,22,1)
            .uv(0,45).cuboid(-32,-2,-1,32,2,2)
            .uv(0,52).cuboid(-30,-11,-1,2,23,2)
            .uv(0,80).cuboid(-23,-8,-1,1,18,2)
            .uv(0,105).cuboid(-15,-6,-1,1,14,2),ModelTransform.pivot(-2,2,3));
        ModelPartData r=root.addChild("right",ModelPartBuilder.create()
            .uv(0,0).cuboid(0,-10,0,30,22,1)
            .uv(0,45).cuboid(0,-2,-1,32,2,2)
            .uv(0,52).cuboid(28,-11,-1,2,23,2)
            .uv(0,80).cuboid(22,-8,-1,1,18,2)
            .uv(0,105).cuboid(14,-6,-1,1,14,2),ModelTransform.pivot(2,2,3));
        root.addChild("snout",ModelPartBuilder.create().uv(0,0).cuboid(-3,-4,-7,6,4,4),ModelTransform.pivot(0,0,0));
        root.addChild("ears",ModelPartBuilder.create().uv(0,0).cuboid(-4,-12,-2,3,4,3).cuboid(1,-12,-2,3,4,3),ModelTransform.pivot(0,0,0));
        root.addChild("tail",ModelPartBuilder.create().uv(0,0).cuboid(-1,0,0,2,13,2),ModelTransform.pivot(0,9,3));
        root.addChild("claws",ModelPartBuilder.create().uv(0,0)
            .cuboid(-7,9,-2,1,5,1).cuboid(-5,9,-2,1,5,1).cuboid(-3,9,-2,1,5,1)
            .cuboid(3,9,-2,1,5,1).cuboid(5,9,-2,1,5,1).cuboid(7,9,-2,1,5,1),ModelTransform.pivot(0,0,0));
        ModelPart model=TexturedModelData.of(data,128,128).createModel();
        left=model.getChild("left");right=model.getChild("right");snout=model.getChild("snout");ears=model.getChild("ears");tail=model.getChild("tail");claws=model.getChild("claws");
    }
    private void renderPart(ModelPart part,MatrixStack m,VertexConsumerProvider providers,int light,float r,float g,float b){
        part.render(m,providers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEX)),light,OverlayTexture.DEFAULT_UV,r,g,b,1);
    }
    @Override public void render(MatrixStack matrices,VertexConsumerProvider providers,int light,AbstractClientPlayerEntity p,float limbAngle,float limbDistance,float tickDelta,float animationProgress,float headYaw,float headPitch){
        var s=SupernaturalClient.get(p.getUuid());if(s==null||(!s.transformed()&&!s.changing()))return;
        float pulse=(float)Math.sin((p.age+tickDelta)*0.25);
        float amount=s.changing()?Math.max(0.15f,(80-s.remaining())/80f):1;
        matrices.push();
        if(s.vamp()){
            matrices.push();getContextModel().body.rotate(matrices);
            left.roll=(-0.35f+pulse*0.22f)*amount;right.roll=(0.35f-pulse*0.22f)*amount;
            matrices.scale(amount,amount,amount);
            renderPart(left,matrices,providers,light,0.42f,0.12f,0.65f);
            renderPart(right,matrices,providers,light,0.42f,0.12f,0.65f);
            matrices.pop();
        }
        if(s.wolf()){
            matrices.push();getContextModel().head.rotate(matrices);matrices.scale(amount,amount,amount);
            renderPart(snout,matrices,providers,light,0.42f,0.32f,0.25f);
            renderPart(ears,matrices,providers,light,0.30f,0.23f,0.19f);matrices.pop();
            matrices.push();getContextModel().body.rotate(matrices);tail.pitch=0.65f+pulse*0.12f;
            renderPart(tail,matrices,providers,light,0.30f,0.23f,0.19f);
            renderPart(claws,matrices,providers,light,0.75f,0.75f,0.8f);matrices.pop();
        }
        matrices.pop();
    }
}
