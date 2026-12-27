package dev.fluti.visuals.feature;

import dev.fluti.visuals.config.FlutiConfig;
import dev.fluti.visuals.hud.Projector;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Geometric kill beam and impact ring. Kill visuals themselves do not spawn vanilla particles. */
public final class KillFx {
    private static final List<Fx> LIST = new ArrayList<>();
    private static final int BOLT_N = 24;
    private static final class Fx { double x,y,z; int age; String style; double[] bx=new double[BOLT_N], bz=new double[BOLT_N]; boolean impactSound; }
    private KillFx() {}

    public static void trigger(double x,double y,double z,FlutiConfig c) {
        if (MinecraftClient.getInstance().world==null || "OFF".equals(c.killBeam)) return;
        Fx f=new Fx(); f.x=x; f.y=y; f.z=z; f.style=c.killBeam;
        if("LIGHTNING".equals(f.style)){
            double cx=0,cz=0; var r=ThreadLocalRandom.current();
            for(int i=0;i<BOLT_N;i++){double k=1.0-(double)i/BOLT_N;cx+=(r.nextDouble()-0.5)*0.9*k;cz+=(r.nextDouble()-0.5)*0.9*k;f.bx[i]=cx;f.bz[i]=cz;}
            double ex=f.bx[BOLT_N-1],ez=f.bz[BOLT_N-1];
            for(int i=0;i<BOLT_N;i++){f.bx[i]-=ex*i/(BOLT_N-1.0);f.bz[i]-=ez*i/(BOLT_N-1.0);}
        }
        if(LIST.size()>=8) LIST.remove(0);
        LIST.add(f);
    }

    /** Kept for ambient trails/halos, which are separate optional features. */
    public static void ring(ClientWorld w,double x,double y,double z,ParticleEffect p,double speed){
        for(int a=0;a<20;a++){double ang=a*Math.PI/10.0;w.addParticleClient(p,x,y,z,Math.cos(ang)*speed,0.02,Math.sin(ang)*speed);}
    }

    /** Kept for ambient particle color presets only. */
    public static ParticleEffect beamParticle(String s){
        return switch(s){case "BLUE"->ParticleTypes.SOUL_FIRE_FLAME;case "CYAN"->ParticleTypes.ELECTRIC_SPARK;case "GOLD"->ParticleTypes.FLAME;case "RED"->ParticleTypes.CRIMSON_SPORE;case "GREEN"->ParticleTypes.HAPPY_VILLAGER;case "PURPLE"->ParticleTypes.WITCH;default->ParticleTypes.END_ROD;};
    }

    public static void tick(){
        if(MinecraftClient.getInstance().world==null){LIST.clear();return;}
        Iterator<Fx> it=LIST.iterator();
        while(it.hasNext()){Fx f=it.next();f.age++;if(f.age>24)it.remove();else if(f.age==15&&!f.impactSound){f.impactSound=true;SoundLibrary.ui("entity.lightning_bolt.impact",0.85f,0.8f);}}
    }

    public static void render(DrawContext ctx,float tickProgress){
        if(LIST.isEmpty())return;
        var mc=MinecraftClient.getInstance();if(mc.player==null||mc.world==null||mc.options.hudHidden)return;
        Projector pr=Projector.create(ctx,tickProgress);
        for(Fx f:LIST){
            double progress=Math.min(1.0,f.age/15.0);
            double top=f.y+48.0, bottom=f.y+48.0*(1.0-progress);
            int rgb=color(f.style);
            double[] base=pr.project(f.x,f.y+0.08,f.z);
            if("LIGHTNING".equals(f.style)){
                double[] prev=null;
                for(int i=0;i<BOLT_N;i++){double yy=top-(top-bottom)*i/(BOLT_N-1.0);double[] cur=pr.project(f.x+f.bx[i],yy,f.z+f.bz[i]);if(prev!=null){line(ctx,prev,cur,0x6655AAFF,7);line(ctx,prev,cur,0xEEFFFFFF,2);}prev=cur;}
            }else{
                double[] a=pr.project(f.x,top,f.z),b=pr.project(f.x,bottom,f.z);
                line(ctx,a,b,(rgb&0x00FFFFFF)|0x55000000,12);line(ctx,a,b,(rgb&0x00FFFFFF)|0xCC000000,5);line(ctx,a,b,0xCCFFFFFF,1);
            }
            if(base!=null&&f.age>=13){
                double radius=0.4+(f.age-13)*0.42;double[] prev=null;
                for(int i=0;i<=32;i++){double a=i*Math.PI*2/32;double[] cur=pr.project(f.x+Math.cos(a)*radius,f.y+0.08,f.z+Math.sin(a)*radius);if(prev!=null)line(ctx,prev,cur,(rgb&0x00FFFFFF)|0xCC000000,2);prev=cur;}
            }
        }
    }

    private static int color(String style){return switch(style){case "BLUE"->0xFF4D9FFF;case "CYAN"->0xFF30E6FF;case "GOLD"->0xFFFFC940;case "RED"->0xFFFF5C6C;case "GREEN"->0xFF3DDC84;case "PURPLE"->0xFFB450FF;default->0xFFFFFFFF;};}
    private static void line(DrawContext ctx,double[] a,double[] b,int color,int width){
        if(a==null||b==null)return;int x0=(int)a[0],y0=(int)a[1],x1=(int)b[0],y1=(int)b[1];int steps=Math.max(Math.abs(x1-x0),Math.abs(y1-y0));if(steps>900)return;if(steps==0){ctx.fill(x0,y0,x0+width,y0+width,color);return;}for(int i=0;i<=steps;i++){int x=x0+(x1-x0)*i/steps,y=y0+(y1-y0)*i/steps;ctx.fill(x-width/2,y-width/2,x+(width+1)/2,y+(width+1)/2,color);}
    }
}
