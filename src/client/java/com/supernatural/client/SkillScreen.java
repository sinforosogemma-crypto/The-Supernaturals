package com.supernatural.client;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class SkillScreen extends Screen {
    public SkillScreen(){super(Text.literal("Bloodline Skill Tree"));}
    @Override protected void init(){
        if(client.player==null)return;
        var s=SupernaturalClient.get(client.player.getUuid());if(s==null)return;
        int x=width/2-150,y=height/2-90;
        if(s.race().equals("human")){
            addDrawableChild(ButtonWidget.builder(Text.literal("Become a Vampire"),b->{SupernaturalClient.send(10);close();}).dimensions(x,y+45,145,22).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Become a Werewolf"),b->{SupernaturalClient.send(11);close();}).dimensions(x+155,y+45,145,22).build());
            if(s.level()>=10)addDrawableChild(ButtonWidget.builder(Text.literal("Become a Hybrid"),b->{SupernaturalClient.send(12);close();}).dimensions(x,y+80,300,22).build());
        }else{
            addSkill(x,y+45,"I. Blood Drain",1,s.vamp()&&(s.skills()&1)==0&&s.points()>0);
            addSkill(x,y+75,"II. Night Wings (glide)",2,s.vamp()&&(s.skills()&1)!=0&&(s.skills()&2)==0&&s.points()>0);
            addSkill(x+155,y+45,"I. Feral Claws (speed)",4,s.wolf()&&(s.skills()&4)==0&&s.points()>0);
            addSkill(x+155,y+75,"II. Moon Rage (strength)",8,s.wolf()&&(s.skills()&4)!=0&&(s.skills()&8)==0&&s.points()>0);
        }
    }
    private void addSkill(int x,int y,String name,int bit,boolean active){
        var b=ButtonWidget.builder(Text.literal(name),button->{SupernaturalClient.send(bit);close();}).dimensions(x,y,145,22).build();b.active=active;addDrawableChild(b);
    }
    @Override public void render(DrawContext ctx,int mouseX,int mouseY,float delta){
        renderBackground(ctx);var s=client.player==null?null:SupernaturalClient.get(client.player.getUuid());
        ctx.drawCenteredTextWithShadow(textRenderer,title,width/2,height/2-85,0xE5B3FF);
        if(s!=null){ctx.drawCenteredTextWithShadow(textRenderer,Text.literal("Level "+s.level()+" | XP "+s.xp()+"/"+(s.level()*100)+" | Points "+s.points()),width/2,height/2-65,0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer,Text.literal("Bloodline: "+s.race()),width/2,height/2-53,0xBBBBBB);}
        super.render(ctx,mouseX,mouseY,delta);
    }
    @Override public boolean shouldPause(){return false;}
}
