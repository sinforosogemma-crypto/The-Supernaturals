package com.supernatural;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.*;
import net.minecraft.entity.*;
import net.minecraft.entity.effect.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.*;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import com.mojang.brigadier.CommandDispatcher;
import static net.minecraft.server.command.CommandManager.*;
import static net.minecraft.command.argument.EntityArgumentType.*;

public class Supernatural implements ModInitializer {
    public static final String MOD = "supernatural";
    public static final Identifier ACTION = id("action"), SYNC = id("sync");
    public static final Item BLOOD_SHARD = Registry.register(Registries.ITEM,id("blood_shard"),new EssenceItem(new Item.Settings(),60));
    public static final Item MOON_FANG = Registry.register(Registries.ITEM,id("moon_fang"),new EssenceItem(new Item.Settings(),60));
    public static Identifier id(String path){return new Identifier(MOD,path);}
    public static class Data {
        public String race="human";
        public int level=1,xp=0,points=0,skills=0;
        public boolean transformed=false;
        public int transition=0;
        public long cooldown=0, lastDrain=-1000;
        public boolean has(int bit){return (skills & bit)!=0;}
        public boolean vamp(){return race.equals("vampire")||race.equals("hybrid");}
        public boolean wolf(){return race.equals("werewolf")||race.equals("hybrid");}
        public NbtCompound write(){
            NbtCompound n=new NbtCompound(); n.putString("race",race); n.putInt("level",level);
            n.putInt("xp",xp); n.putInt("points",points); n.putInt("skills",skills);
            n.putBoolean("transformed",transformed); return n;
        }
        public static Data read(NbtCompound n){
            Data d=new Data(); if(n.contains("race"))d.race=n.getString("race");
            if(n.contains("level"))d.level=n.getInt("level"); d.xp=n.getInt("xp");
            d.points=n.getInt("points"); d.skills=n.getInt("skills"); d.transformed=n.getBoolean("transformed");
            return d;
        }
    }
    public static Data data(ServerPlayerEntity p){return BloodState.get(p.getServer()).players.computeIfAbsent(p.getUuid(),u->new Data());}
    public static void say(ServerPlayerEntity p,String s){p.sendMessage(Text.literal(s),false);}
    public static void choose(ServerPlayerEntity p,String race){
        Data d=data(p);
        if(!d.race.equals("human")){say(p,"You already chose a bloodline.");return;}
        if(race.equals("hybrid") && d.level<10){say(p,"Hybrid requires level 10.");return;}
        d.race=race; say(p,"Bloodline awakened: "+race); sync(p);
    }
    public static void transform(ServerPlayerEntity p){
        Data d=data(p); long now=p.getWorld().getTime();
        if(d.race.equals("human")){say(p,"Choose a bloodline with K first.");return;}
        if(d.transition>0||now<d.cooldown){say(p,"Transformation is recharging.");return;}
        d.transition=80; d.cooldown=now+120;
        say(p,d.transformed?"The beast returns to sleep...":"Your bloodline is awakening...");
        sync(p);
    }
    // Bit 1: blood drain, 2: wings, 4: claws, 8: moon rage.
    public static void skill(ServerPlayerEntity p,int bit){
        Data d=data(p);
        if(bit!=1&&bit!=2&&bit!=4&&bit!=8)return;
        if(d.has(bit)||d.points<1){say(p,"Skill already unlocked or no skill points.");return;}
        if((bit==1||bit==2)&&!d.vamp()){say(p,"Requires vampire blood.");return;}
        if((bit==4||bit==8)&&!d.wolf()){say(p,"Requires werewolf blood.");return;}
        if(bit==2&&!d.has(1)||bit==8&&!d.has(4)){say(p,"Unlock the previous skill first.");return;}
        d.skills|=bit;d.points--;say(p,"Skill unlocked!");sync(p);
    }
    public static void award(ServerPlayerEntity p,int amount){
        Data d=data(p);d.xp+=amount;
        while(d.xp>=d.level*100){d.xp-=d.level*100;d.level++;d.points++;say(p,"Bloodline level "+d.level+"! +1 skill point");}
        sync(p);
    }
    public static void sync(ServerPlayerEntity p){
        Data d=data(p);
        for(ServerPlayerEntity receiver:p.getServer().getPlayerManager().getPlayerList()){
            PacketByteBuf b=PacketByteBufs.create(); b.writeUuid(p.getUuid());b.writeString(d.race);
            b.writeInt(d.level);b.writeInt(d.xp);b.writeInt(d.points);b.writeInt(d.skills);
            b.writeBoolean(d.transformed);b.writeInt(d.transition);
            ServerPlayNetworking.send(receiver,SYNC,b);
        }
        BloodState.get(p.getServer()).markDirty();
    }
    @Override public void onInitialize(){
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(e->{e.add(BLOOD_SHARD);e.add(MOON_FANG);});
        ServerPlayNetworking.registerGlobalReceiver(ACTION,(server,p,handler,buf,response)->{
            int action=buf.readInt();
            server.execute(()->{if(action==0)transform(p);else if(action>=1&&action<=8)skill(p,action);
                else if(action==10)choose(p,"vampire");else if(action==11)choose(p,"werewolf");else if(action==12)choose(p,"hybrid");});
        });
        ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->{
            ServerPlayerEntity p=handler.player;
            server.execute(()->{for(ServerPlayerEntity other:server.getPlayerManager().getPlayerList())sync(other);});
        });
        
        net.fabricmc.fabric.api.event.player.AttackEntityCallback.EVENT.register((player,world,hand,target,hit)->{
            if(player instanceof ServerPlayerEntity p && target instanceof LivingEntity && target.isAlive()){
                Data d=data(p);long now=world.getTime();
                if(d.transformed&&d.has(1)&&now-d.lastDrain>=40){p.heal(2);d.lastDrain=now;}
            }
            return ActionResult.PASS;
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((entity,source)->{
            if(source.getAttacker() instanceof ServerPlayerEntity p && !(entity instanceof PlayerEntity)){
                int xp=entity instanceof net.minecraft.entity.boss.WitherEntity || entity instanceof net.minecraft.entity.boss.dragon.EnderDragonEntity ? 500 : entity instanceof net.minecraft.entity.mob.HostileEntity ? 25 : 5;
                award(p,xp);
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server->{
            for(ServerPlayerEntity p:server.getPlayerManager().getPlayerList()){
                Data d=data(p);
                if(d.transition>0){
                    d.transition--;
                    if(d.transition==0){d.transformed=!d.transformed;say(p,d.transformed?"Transformation complete!":"Human form restored.");sync(p);}
                }
                if(d.transformed){
                    if(d.has(4))p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED,25,0,true,false,true));
                    if(d.has(8))p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH,25,0,true,false,true));
                    if(d.has(2)&&!p.isOnGround()&&p.isSneaking()&&p.getVelocity().y<0){
                        p.setVelocity(p.getVelocity().x*1.03,Math.max(-0.18,p.getVelocity().y),p.getVelocity().z*1.03);p.fallDistance=0;p.velocityModified=true;
                    }
                }
                if(server.getTicks()%20==0)sync(p);
            }
        });
        CommandRegistrationCallback.EVENT.register((dispatcher,registry,environment)->registerCommands(dispatcher));
    }
    private static void registerCommands(CommandDispatcher<ServerCommandSource> d){
        d.register(literal("supernatural")
            .then(literal("choose")
                .then(literal("vampire").executes(c->{choose(c.getSource().getPlayerOrThrow(),"vampire");return 1;}))
                .then(literal("werewolf").executes(c->{choose(c.getSource().getPlayerOrThrow(),"werewolf");return 1;}))
                .then(literal("hybrid").executes(c->{choose(c.getSource().getPlayerOrThrow(),"hybrid");return 1;})))
            .then(literal("transform").executes(c->{transform(c.getSource().getPlayerOrThrow());return 1;}))
            .then(literal("grantxp").requires(s->s.hasPermissionLevel(2))
                .then(argument("player",player()).then(argument("amount",com.mojang.brigadier.arguments.IntegerArgumentType.integer(1))
                    .executes(c->{award(getPlayer(c,"player"),com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c,"amount"));return 1;}))))
            .then(literal("reset").requires(s->s.hasPermissionLevel(2)).executes(c->{ServerPlayerEntity p=c.getSource().getPlayerOrThrow();BloodState.get(p.getServer()).players.put(p.getUuid(),new Data());sync(p);return 1;})));
    }
}
