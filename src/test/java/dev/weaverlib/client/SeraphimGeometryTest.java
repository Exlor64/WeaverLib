package dev.weaverlib.client;

/** Compare optimized storage/topology with the 0.2.44 reference, including low-hover floor contact. */
public final class SeraphimGeometryTest {
    private static int checks;
    private static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
    public static void run() {
        var mesh=new RetributionFeatherMesh();var legacy=new LegacyFeatherMesh();
        for(int pose=0;pose<16;pose++) {
            double phase=pose*.7;
            var joints=AngelWingMotion.sample(phase,pose%2,pose%3==0?1:0,.8,pose%4==0?1:0,pose%5==0?.45:-1,pose%3,1);
            if(pose%4==1)joints=AngelWingMotion.resting(joints,1,phase,pose%3);
            if(pose%4==2)joints=AngelWingMotion.aerial(joints,.8,.5,pose%3,1);
            joints=AngelWingMotion.growing(joints,pose<4?pose/3.0:1);
            var oldSurface=LegacyWingSurface.from(joints);double[] sample=new double[3];
            for(int span=-2;span<=13;span++)for(int trail=-3;trail<=15;trail++) {
                double u=span/10.0,v=trail/10.0;
                var expected=oldSurface.surface(u,v);var point=joints.surface(u,v);joints.surface(u,v,sample,0);
                check(Math.abs(expected.x()-point.x())<1e-12 && Math.abs(expected.y()-point.y())<1e-12 && Math.abs(expected.z()-point.z())<1e-12,"Wing surface changed");
                check(Math.abs(sample[0]-point.x())<1e-12 && Math.abs(sample[1]-point.y())<1e-12 && Math.abs(sample[2]-point.z())<1e-12,"Primitive surface differs from public API");
            }
            mesh.build(joints,0);legacy.build(joints);int vertex=0;
            for(int q=0;q<mesh.quadCount();q++) {
                if(!mesh.visible(q))continue;
                for(int corner=0;corner<4;corner++) {
                    int id=mesh.vertex(q,corner);
                    check(mesh.color(q)==legacy.colorAt(vertex),"Feather material changed");
                    for(int axis=0;axis<3;axis++) {
                        check(Math.abs(mesh.coordinate(id,axis)-legacy.coordinate(vertex,axis))<1e-10,"Close-up feather shape changed");
                        check(Math.abs(mesh.normal(q,axis)-legacy.normal(vertex,axis))<.00002,"Feather lighting normal changed");
                    }
                    vertex++;
                }
            }
            check(vertex==legacy.count,"Close-up feather/barb topology changed");
            for(int detail=1;detail<=2;detail++) {
                mesh.build(joints,detail);
                for(int q=0;q<mesh.quadCount();q++)if(mesh.visible(q))for(int corner=0;corner<4;corner++)for(int axis=0;axis<3;axis++) {
                    check(Double.isFinite(mesh.coordinate(mesh.vertex(q,corner),axis)),"Nonfinite distant feather");
                    check(Float.isFinite(mesh.normal(q,axis)),"Nonfinite distant normal");
                }
            }
        }
        check(RetributionFeatherMesh.surfaceSampleBudget(0)*3<RetributionFeatherMesh.quadBudget(0)*4*5,"Surface cache did not reduce work");
        check(RetributionFeatherMesh.quadBudget(1)<RetributionFeatherMesh.quadBudget(0),"Medium LOD did not reduce vertices");
        check(RetributionFeatherMesh.quadBudget(2)*5<RetributionFeatherMesh.quadBudget(0),"Distant LOD still too dense");
        check(RetributionFeatherMesh.detail(143)==0 && RetributionFeatherMesh.detail(144)==1 && RetributionFeatherMesh.detail(1024)==2,"LOD boundaries");

        var zero=new ShackleChainPhysics.Point(0,0,0);var oldZero=new LegacyShackleChainPhysics.Point(0,0,0);
        var terrain=new ShackleCollisions();terrain.box(-10000,-100,-10000,10000,0,10000);
        for(double length:new double[]{.17,.22}) {
            var chain=new ShackleChainPhysics(length);var previous=new LegacyShackleChainPhysics(length);
            for(int tick=0;tick<500;tick++) {
                double height=length==.17?.30:.95;
                var pin=new ShackleChainPhysics.Point(tick*.12,height+.035*Math.sin(tick*.7),Math.sin(tick*.04)*.25);
                var oldPin=new LegacyShackleChainPhysics.Point(pin.x(),pin.y(),pin.z());
                chain.advance(tick,pin,zero,terrain);
                previous.advance(tick,oldPin,oldZero,(p,r)->new LegacyShackleChainPhysics.Point(p.x(),Math.max(r,p.y()),p.z()));
                for(int link=0;link<=6;link++) {
                    var p=chain.point(link);var old=previous.point(link);
                    double error=Math.sqrt(Math.pow(p.x()-old.x(),2)+Math.pow(p.y()-old.y(),2)+Math.pow(p.z()-old.z(),2));
                    check(error<.00001,"Primitive solver changed dragging motion: "+error);
                }
            }
        }
        terrain.clearBoxes();terrain.capsule(new ShackleChainPhysics.Point(0,0,0),new ShackleChainPhysics.Point(0,1,0),.2);
        for(int i=0;i<100;i++) {
            var p=new ShackleChainPhysics.Point(.03,i/100.0,.01);
            var projected=terrain.project(p,.02);
            var expected=ShackleChainPhysics.outsideCapsule(p,zero,new ShackleChainPhysics.Point(0,1,0),.22);
            check(projected.subtract(expected).length()<1e-10,"Capsule projection changed");
        }
        System.out.println("Passed "+checks+" Seraphim mesh, LOD, primitive solver and collision parity checks.");
    }
    public static void main(String[] args){run();}
}
