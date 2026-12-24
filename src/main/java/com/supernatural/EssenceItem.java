package com.supernatural;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;

public class EssenceItem extends Item {
    private final int xp;
    public EssenceItem(Settings settings,int xp){super(settings);this.xp=xp;}
    @Override public TypedActionResult<ItemStack> use(World world,PlayerEntity player,Hand hand){
        ItemStack stack=player.getStackInHand(hand);
        if(!world.isClient&&player instanceof ServerPlayerEntity p){
            Supernatural.award(p,xp);Supernatural.say(p,"Ancient essence absorbed: +"+xp+" XP");
            if(!player.getAbilities().creativeMode)stack.decrement(1);
        }
        return TypedActionResult.success(stack,world.isClient());
    }
}
