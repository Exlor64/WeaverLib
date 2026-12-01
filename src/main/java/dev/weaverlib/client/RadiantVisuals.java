package dev.weaverlib.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.weaverlib.angel.CelestialEntity;
import dev.weaverlib.angel.RadiantRules;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;

/** Glimmer shells, a black/gold aura sink, a solid fire wall, a guide orb and a steered solar aperture. */
final class RadiantVisuals {
    private RadiantVisuals() {}
    static void render(CelestialEntity e,PoseStack stack,MultiBufferSource buffers,double time,float partial) {
        double alpha=AngelWingMotion.smooth(Math.min(e.age(partial)/5,(e.life()-e.age(partial))/6));
        var out=buffers.getBuffer(AngelMesh.layer());var pose=stack.last();
        switch(e.role()) {
            case CelestialEntity.REFLECT, CelestialEntity.ARMOR -> {
                var target=e.target();double width=target==null?.65:target.getBbWidth()*.5+.22,height=target==null?1.1:target.getBbHeight()*.5+.2;
                Vec3 center=new Vec3(0,target==null?1:target.getBbHeight()*.5,0);
                globe(out,pose,center,new Vec3(width,height,width),e.role()==CelestialEntity.REFLECT?AngelPalette.color(0xFFF3CA,e.tomeTheme()):AngelPalette.color(0xF7C94B,e.tomeTheme()),alpha*.15,time);
                for(int i=0;i<6;i++) {
                    double a=i*Math.TAU/6+time*.008;
                    Vec3 right=new Vec3(Math.cos(a)*width,0,Math.sin(a)*width),up=new Vec3(0,height,0);
                    ring(out,pose,center,right,up,.016,AngelPalette.color(0xFFE7A5,e.tomeTheme()),alpha*(.4+.2*Math.sin(time*.13+i)));
                }
                for(int i=0;i<12;i++) {
                    double a=i*Math.TAU/12+time*.025,y=Math.sin(time*.06+i*1.8)*height*.75;
                    Vec3 p=center.add(Math.cos(a)*width,y,Math.sin(a)*width),side=new Vec3(.035,0,0),up=new Vec3(0,.07,0);
                    AngelMesh.quad(out,pose,AngelPalette.color(0xFFFBE0,e.tomeTheme()),0,(float)alpha,0,(float)alpha,p.add(up),p.add(side),p.subtract(up),p.subtract(side));
                }
            }
            case CelestialEntity.VIS_SINK -> {
                Vec3 center=Vec3.ZERO;
                globe(out,pose,center,new Vec3(.7,.7,.7),AngelPalette.color(0x07050C,e.tomeTheme()),alpha*.96,time);
                for(int i=0;i<3;i++) {
                    double a=time*.025+i*Math.TAU/3;
                    ring(out,pose,center,new Vec3(Math.cos(a)*.83,0,Math.sin(a)*.83),new Vec3(0,.83,0),.022,AngelPalette.color(0xE7BC56,e.tomeTheme()),alpha);
                }
                for(int i=0;i<16;i++) {
                    double a=i*Math.TAU/16+time*.006,t=(time*.035+i*.21)%1,r=.9+3*t;
                    Vec3 p=new Vec3(Math.cos(a)*r,Math.sin(i*1.7)*t,Math.sin(a)*r);
                    line(out,pose,p,p.add(Math.cos(a)*.22,0,Math.sin(a)*.22),.012,AngelPalette.color(0xFFE2A0,e.tomeTheme()),alpha*(1-t)*.65);
                }
            }
            case CelestialEntity.LIGHT -> {
                double pulse=1+.06*Math.sin(time*.12);
                globe(out,pose,Vec3.ZERO,new Vec3(.12,.12,.12).scale(pulse),AngelPalette.color(0xFFFFEC,e.tomeTheme()),alpha,time);
                globe(out,pose,Vec3.ZERO,new Vec3(.25,.25,.25).scale(pulse),AngelPalette.color(0xFFE5A0,e.tomeTheme()),alpha*.18,time);
                ring(out,pose,Vec3.ZERO,new Vec3(.19,0,0),new Vec3(0,.19,0),.008,AngelPalette.color(0xFFF3BE,e.tomeTheme()),alpha*.7);
            }
            case CelestialEntity.BARRICADE -> {
                stack.pushPose();stack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-e.getYRot()));pose=stack.last();
                double w=RadiantRules.WALL_WIDTH*.5,h=RadiantRules.WALL_HEIGHT;
                var fire=buffers.getBuffer(PyraFire.layer());
                // Overlapping, tapered tongues make an arched bank of flame with no rectangular frame or sheet.
                for(int i=0;i<36;i++) {
                    double u=(i+.5)/36.0,x=-w+u*2*w,edge=Math.pow(Math.sin(u*Math.PI),.45);
                    double crest=h*(.18+.82*Math.sqrt(Math.max(0,1-Math.pow(x/w,4))));
                    double height=crest*(.87+.10*Math.sin(time*.12+i*1.91)+.025*Math.sin(time*.29-i*2.4));
                    double sway=.12*Math.sin(time*.09+i*.7),width=.17+.04*Math.sin(i*1.7);
                    for(int face=-1;face<=1;face+=2) {
                        double z=face*(.16+.035*Math.sin(i*.8+time*.06));
                        Vec3 a=new Vec3(x-width,.015,z),b=new Vec3(x+width,.015,z);
                        Vec3 c=new Vec3(x+sway+width*.1,height,z),d=new Vec3(x+sway-width*.1,height,z);
                        PyraFire.plumeQuad(fire,pose,PyraFire.GILDED_WING,u,a,b,c,d,0,1,alpha*.9*edge,0,e.tomeTheme());
                        PyraFire.plumeQuad(fire,pose,PyraFire.CORE,u,a,b,c.scale(.72).add(x*.28,0,0),d.scale(.72).add(x*.28,0,0),0,1,alpha*.44*edge,0,e.tomeTheme());
                    }
                }
                stack.popPose();
            }
            case CelestialEntity.SOLAR_GATE -> {
                Vec3 forward=e.getLookAngle(),right=forward.cross(new Vec3(0,1,0));
                if(right.lengthSqr()<.001)right=new Vec3(1,0,0);right=right.normalize();Vec3 up=right.cross(forward).normalize();
                ring(out,pose,Vec3.ZERO,right.scale(.82),up.scale(.82),.07,AngelPalette.color(0xFFF3C2,e.tomeTheme()),alpha);
                ring(out,pose,Vec3.ZERO,right.scale(1),up.scale(1),.018,AngelPalette.color(0xFFD67C,e.tomeTheme()),alpha*.8);
                // The tracked length comes from the same obstruction ray used for server damage.
                var fire=buffers.getBuffer(PyraFire.layer());
                CelestialVisuals.fireTube(fire,pose,Vec3.ZERO,forward.scale(e.size()),.65,time,alpha*.85,e.tomeTheme());
                PyraBeamVisual.sphere(fire,pose,Vec3.ZERO,.64,time,PyraFire.CORE,alpha*.7,e.tomeTheme());
            }
            default -> {}
        }
    }
    private static Vec3 point(Vec3 center,Vec3 radii,double a,double b,double time) {
        double phi=a*Math.TAU,theta=b*Math.PI,r=1+.025*Math.sin(phi*7+theta*5-time*.12);
        return center.add(Math.cos(phi)*Math.sin(theta)*radii.x*r,Math.cos(theta)*radii.y*r,Math.sin(phi)*Math.sin(theta)*radii.z*r);
    }
    private static void globe(VertexConsumer out,PoseStack.Pose pose,Vec3 center,Vec3 radii,int color,double alpha,double time) {
        for(int i=0;i<10;i++)for(int j=0;j<24;j++) {
            double a=j/24.0,b=(j+1)/24.0,u=i/10.0,v=(i+1)/10.0;
            AngelMesh.quad(out,pose,color,(float)alpha,(float)alpha,(float)alpha,(float)alpha,
                point(center,radii,a,u,time),point(center,radii,b,u,time),point(center,radii,b,v,time),point(center,radii,a,v,time));
        }
    }
    private static void ring(VertexConsumer out,PoseStack.Pose pose,Vec3 center,Vec3 right,Vec3 up,double width,int color,double alpha) {
        for(int i=0;i<64;i++) {
            double a=i*Math.TAU/64,b=(i+1)*Math.TAU/64;
            line(out,pose,center.add(right.scale(Math.cos(a))).add(up.scale(Math.sin(a))),center.add(right.scale(Math.cos(b))).add(up.scale(Math.sin(b))),width,color,alpha);
        }
    }
    private static void line(VertexConsumer out,PoseStack.Pose pose,Vec3 from,Vec3 to,double width,int color,double alpha) {
        Vec3 side=to.subtract(from).cross(new Vec3(0,1,0));if(side.lengthSqr()<.001)side=new Vec3(1,0,0);side=side.normalize().scale(width);
        AngelMesh.quad(out,pose,color,(float)alpha,(float)alpha,(float)alpha,(float)alpha,from.subtract(side),from.add(side),to.add(side),to.subtract(side));
    }
}
