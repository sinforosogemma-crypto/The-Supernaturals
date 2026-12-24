package com.supernatural;
import java.util.*;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

public class BloodState extends PersistentState {
    public final Map<UUID,Supernatural.Data> players=new HashMap<>();
    public static BloodState get(MinecraftServer server){
        return server.getOverworld().getPersistentStateManager().getOrCreate(BloodState::read,BloodState::new,"supernatural_bloodlines");
    }
    public static BloodState read(NbtCompound n){
        BloodState s=new BloodState();NbtCompound p=n.getCompound("players");
        for(String key:p.getKeys())try{s.players.put(UUID.fromString(key),Supernatural.Data.read(p.getCompound(key)));}catch(IllegalArgumentException ignored){}
        return s;
    }
    @Override public NbtCompound writeNbt(NbtCompound n){
        NbtCompound p=new NbtCompound();players.forEach((u,d)->p.put(u.toString(),d.write()));n.put("players",p);return n;
    }
}
