package com.supernatural.client;
import com.supernatural.Supernatural;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class SupernaturalClient implements ClientModInitializer {
    public record State(String race,int level,int xp,int points,int skills,boolean transformed,int transition,long received){
        public boolean vamp(){return race.equals("vampire")||race.equals("hybrid");}
        public boolean wolf(){return race.equals("werewolf")||race.equals("hybrid");}
        public int remaining(){MinecraftClient c=MinecraftClient.getInstance();return c.world==null?0:Math.max(0,transition-(int)(c.world.getTime()-received));}
        public boolean changing(){return remaining()>0;}
    }
    public static final Map<UUID,State> states=new HashMap<>();
    public static State get(UUID id){return states.get(id);}
    public static void send(int action){PacketByteBuf b=PacketByteBufs.create();b.writeInt(action);ClientPlayNetworking.send(Supernatural.ACTION,b);}
    @Override public void onInitializeClient(){
        KeyBinding transform=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.supernatural.transform",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_V,"category.supernatural"));
        KeyBinding tree=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.supernatural.tree",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_K,"category.supernatural"));
        ClientPlayNetworking.registerGlobalReceiver(Supernatural.SYNC,(client,handler,buf,response)->{
            UUID id=buf.readUuid();String race=buf.readString();int level=buf.readInt(),xp=buf.readInt(),points=buf.readInt(),skills=buf.readInt();boolean transformed=buf.readBoolean();int transition=buf.readInt();
            client.execute(()->{long now=client.world==null?0:client.world.getTime();states.put(id,new State(race,level,xp,points,skills,transformed,transition,now));});
        });
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            while(transform.wasPressed())if(client.player!=null)send(0);
            while(tree.wasPressed())if(client.player!=null)client.setScreen(new SkillScreen());
        });
        HudRenderCallback.EVENT.register((draw,tickDelta)->{
            MinecraftClient c=MinecraftClient.getInstance();if(c.player==null)return;
            State s=get(c.player.getUuid());if(s==null)return;
            int x=10,y=10;
            draw.fill(x-3,y-3,x+160,y+32,0x99000000);
            draw.drawTextWithShadow(c.textRenderer,Text.literal(s.race.toUpperCase()+"  LV "+s.level),x,y,0xD8A0FF);
            draw.drawTextWithShadow(c.textRenderer,Text.literal("Skill points: "+s.points),x,y+12,0xFFFFFF);
            int w=(int)(150*Math.min(1f,s.xp/(float)(s.level*100)));
            draw.fill(x,y+24,x+150,y+28,0xFF333344);draw.fill(x,y+24,x+w,y+28,0xFF9D50DD);
            if(s.changing()){
                int cx=draw.getScaledWindowWidth()/2,cy=draw.getScaledWindowHeight()/2;
                String text=s.transformed?"RETURN TO HUMAN FORM":"BLOODLINE AWAKENING";
                draw.drawCenteredTextWithShadow(c.textRenderer,Text.literal(text),cx,cy+55,0xFFDFB4FF);
                int progress=(80-s.remaining())*2;
                draw.fill(cx-80,cy+70,cx+80,cy+74,0xFF222233);draw.fill(cx-80,cy+70,cx-80+progress,cy+74,0xFFBD4FFF);
            }
        });
    }
}
