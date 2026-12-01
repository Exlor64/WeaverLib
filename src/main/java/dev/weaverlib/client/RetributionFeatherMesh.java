package dev.weaverlib.client;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Fixed feather topology with shared surface samples and reusable model-space vertex storage. */
public final class RetributionFeatherMesh {
    private record RowKey(int feather,double along) {}
    private record OffsetKey(double amount,boolean scaled) {}
    private record Vertex(int index,double height) {}
    private record Offset(double amount,boolean scaled,Vertex[] vertices) {}
    private record Row(AngelFeathers.Feather feather,double along,Offset[] offsets) {}
    private record Quad(int a,int b,int c,int d,int color,int orientation,int feather) {}
    private record Topology(Row[] rows,Quad[] quads,int vertices,int samples) {}
    private static final Topology[] TOPOLOGY={topology(7,8,true),topology(4,2,true),topology(2,0,false)};
    private final double[] positions=new double[TOPOLOGY[0].vertices()*3];
    private final float[] normals=new float[TOPOLOGY[0].quads().length*3];
    private final boolean[] visible=new boolean[AngelFeathers.ALL.size()];
    private final double[] rowNormal=new double[3],sample=new double[3],scratch=new double[12];
    private Topology mesh=TOPOLOGY[0];
    public static int detail(double squareDistance){return squareDistance<144?0:squareDistance<1024?1:2;}
    public static int quadBudget(int detail){return TOPOLOGY[Math.clamp(detail,0,2)].quads().length;}
    public static int surfaceSampleBudget(int detail){return TOPOLOGY[Math.clamp(detail,0,2)].samples();}
    public int quadCount(){return mesh.quads().length;}
    public boolean visible(int quad){return visible[mesh.quads()[quad].feather()];}
    public int color(int quad){return mesh.quads()[quad].color();}
    public int vertex(int quad,int corner){var q=mesh.quads()[quad];return switch(corner){case 0->q.a();case 1->q.b();case 2->q.c();default->q.d();};}
    public double coordinate(int vertex,int axis){return positions[vertex*3+axis];}
    public float normal(int quad,int axis){return normals[quad*3+axis];}
    public void build(AngelWingMotion.Joints joints,int detail) {
        mesh=TOPOLOGY[Math.clamp(detail,0,2)];
        for(var f:AngelFeathers.ALL)visible[f.index()]=AngelFeathers.growth(joints,f)>.001;
        for(var row:mesh.rows()) {
            if(!visible[row.feather().index()])continue;
            AngelFeathers.normal(joints,row.feather(),row.along(),rowNormal,scratch);
            double width=AngelFeathers.width(joints,row.feather(),row.along());
            for(var offset:row.offsets()) {
                AngelFeathers.point(joints,row.feather(),row.along(),offset.scaled()?offset.amount()*width:offset.amount(),sample,0);
                for(var v:offset.vertices()) {
                    int i=v.index()*3;double h=v.height();
                    positions[i]=sample[0]+rowNormal[0]*h;positions[i+1]=sample[1]+rowNormal[1]*h;positions[i+2]=sample[2]+rowNormal[2]*h;
                }
            }
        }
        for(int index=0;index<mesh.quads().length;index++) {
            var q=mesh.quads()[index];if(!visible[q.feather()])continue;
            int p=q.a()*3,b=q.b()*3,c=q.c()*3,d=q.d()*3;
            double ax=positions[b]-positions[p],ay=positions[b+1]-positions[p+1],az=positions[b+2]-positions[p+2];
            double bx=positions[d]-positions[p],by=positions[d+1]-positions[p+1],bz=positions[d+2]-positions[p+2];
            double x=ay*bz-az*by,y=az*bx-ax*bz,z=ax*by-ay*bx;
            if(x*x+y*y+z*z<1e-12) {
                ax=positions[c]-positions[b];ay=positions[c+1]-positions[b+1];az=positions[c+2]-positions[b+2];
                bx=positions[p]-positions[b];by=positions[p+1]-positions[b+1];bz=positions[p+2]-positions[b+2];
                x=ay*bz-az*by;y=az*bx-ax*bz;z=ax*by-ay*bx;
            }
            double length=Math.sqrt(x*x+y*y+z*z),scale=length<1e-4?0:q.orientation()/length;
            int i=index*3;normals[i]=(float)(x*scale);normals[i+1]=(float)(y*scale);normals[i+2]=(float)(z*scale);
        }
    }
    private static final class RowBuilder {
        final AngelFeathers.Feather feather;final double along;
        final Map<OffsetKey,Map<Double,Integer>> offsets=new LinkedHashMap<>();
        RowBuilder(AngelFeathers.Feather feather,double along){this.feather=feather;this.along=along;}
        Row freeze(){return new Row(feather,along,offsets.entrySet().stream().map(e->new Offset(e.getKey().amount(),e.getKey().scaled(),
            e.getValue().entrySet().stream().map(v->new Vertex(v.getValue(),v.getKey())).toArray(Vertex[]::new))).toArray(Offset[]::new));}
    }
    private static final class Builder {
        final Map<RowKey,RowBuilder> rows=new LinkedHashMap<>();final List<Quad> quads=new ArrayList<>();int vertices;
        int vertex(AngelFeathers.Feather feather,double along,double offset,boolean scaled,double height) {
            var row=rows.computeIfAbsent(new RowKey(feather.index(),along),key->new RowBuilder(feather,along));
            return row.offsets.computeIfAbsent(new OffsetKey(offset,scaled),key->new LinkedHashMap<>()).computeIfAbsent(height,key->vertices++);
        }
        void quad(int a,int b,int c,int d,int color,int orientation,int feather){quads.add(new Quad(a,b,c,d,color,orientation,feather));}
    }
    private static int gray(int color){return color<<16|color<<8|color;}
    private static int mix(int a,int b,float f){return gray(a+(int)Math.floor((b-a)*f));}
    private static Topology topology(int bands,int barbs,boolean shaft) {
        var mesh=new Builder();
        for(var feather:AngelFeathers.ALL) {
            int shade=feather.covert()?66+feather.index()%7*5:23+feather.index()%6*5;
            int color=gray(shade),dark=mix(shade,0,.10F),quill=mix(shade,144,.18F),barbColor=mix(shade,0,.17F);
            for(int face=-1;face<=1;face+=2) {
                for(int band=0;band<bands;band++) {
                    double a=band/(double)bands,b=(band+1)/(double)bands;
                    for(int side=-1;side<=1;side+=2)mesh.quad(
                        mesh.vertex(feather,a,0,false,face*.015),mesh.vertex(feather,a,side,true,face*.004),
                        mesh.vertex(feather,b,side,true,face*.004),mesh.vertex(feather,b,0,false,face*.015),side<0?color:dark,face*side,feather.index());
                    if(shaft)mesh.quad(mesh.vertex(feather,a,-.0025,false,face*.017),mesh.vertex(feather,a,.0025,false,face*.017),
                        mesh.vertex(feather,b,.002,false,face*.017),mesh.vertex(feather,b,-.002,false,face*.017),quill,face,feather.index());
                }
                int count=feather.covert()?barbs/2:barbs;
                for(int barb=0;barb<count;barb++) {
                    double start=.16+barb*(feather.covert()?.16:.085)*(barbs==8?1:4),end=start+.085;
                    for(int side=-1;side<=1;side+=2)mesh.quad(
                        mesh.vertex(feather,start,0,false,face*.019),mesh.vertex(feather,start+.006,0,false,face*.019),
                        barbVertex(mesh,feather,end+.006,end,side,face),barbVertex(mesh,feather,end,end,side,face),barbColor,face*side,feather.index());
                }
            }
        }
        int samples=0;for(var row:mesh.rows.values())samples+=4+row.offsets.size();
        return new Topology(mesh.rows.values().stream().map(RowBuilder::freeze).toArray(Row[]::new),mesh.quads.toArray(Quad[]::new),mesh.vertices,samples);
    }
    private static int barbVertex(Builder mesh,AngelFeathers.Feather feather,double along,double widthAt,int side,int face) {
        // Original barbs use width at end for both end vertices; growth cancels in the shared ratio.
        double width=Math.sin(Math.PI*Math.pow(Math.clamp(widthAt,0,1),.65));
        double own=Math.sin(Math.PI*Math.pow(Math.clamp(along,0,1),.65));
        return mesh.vertex(feather,along,side*.91*(own==0?0:width/own),true,face*.009);
    }
}
