package com.supernatural.client.mixin;
import com.supernatural.client.SupernaturalClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private boolean thirdPerson;
    @Shadow protected abstract void setPos(double x,double y,double z);
    @Shadow protected abstract void setRotation(float yaw,float pitch);
    @Inject(method="update",at=@At("TAIL"))
    private void supernatural$cinematic(BlockView area,Entity entity,boolean thirdPerson,boolean inverse,float delta,CallbackInfo ci){
        MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||entity!=c.player)return;
        var s=SupernaturalClient.get(c.player.getUuid());if(s==null||!s.changing())return;
        double angle=(80-s.remaining()+delta)*0.035+Math.toRadians(entity.getYaw()+90);
        Vec3d eye=entity.getCameraPosVec(delta);double tx=eye.x,ty=eye.y-0.2,tz=eye.z;
        double x=tx+Math.cos(angle)*4.2,y=ty+1.3+Math.sin(angle*1.7)*0.25,z=tz+Math.sin(angle)*4.2;
        double dx=tx-x,dy=ty-y,dz=tz-z;
        this.thirdPerson=true;this.setPos(x,y,z);
        this.setRotation((float)Math.toDegrees(Math.atan2(-dx,dz)),(float)-Math.toDegrees(Math.atan2(dy,Math.sqrt(dx*dx+dz*dz))));
    }
}
