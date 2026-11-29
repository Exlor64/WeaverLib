package dev.weaverlib.client;
public final class LegacyFeatherMesh {
    private final double[] vertices=new double[RetributionFeatherMesh.quadBudget(0)*4*3];
    private final float[] normals=new float[vertices.length];
    private final int[] colors=new int[vertices.length/3];
    int count;
    void build(AngelWingMotion.Joints joints){count=0;geometry(this,LegacyWingSurface.from(joints),0);}
    double coordinate(int vertex,int axis){return vertices[vertex*3+axis];}
    float normal(int vertex,int axis){return normals[vertex*3+axis];}
    int colorAt(int vertex){return colors[vertex];}
    private void put(V p,V n,int color){int i=count*3;vertices[i]=p.x;vertices[i+1]=p.y;vertices[i+2]=p.z;
        normals[i]=(float)n.x;normals[i+1]=(float)n.y;normals[i+2]=(float)n.z;colors[count++]=color;}
    static int color(AngelFeathers.Feather f){int g=f.covert()?66+f.index()%7*5:23+f.index()%6*5;return g<<16|g<<8|g;}
    static int mix(int a,int b,float f){int r=(a>>16&255)+(int)Math.floor(f*((b>>16&255)-(a>>16&255)));
        int g=(a>>8&255)+(int)Math.floor(f*((b>>8&255)-(a>>8&255)));int z=(a&255)+(int)Math.floor(f*((b&255)-(a&255)));return r<<16|g<<8|z;}
    private record V(double x,double y,double z){
        V subtract(V p){return new V(x-p.x,y-p.y,z-p.z);}V cross(V p){return new V(y*p.z-z*p.y,z*p.x-x*p.z,x*p.y-y*p.x);}
        V scale(double t){return new V(x*t,y*t,z*t);}double lengthSqr(){return x*x+y*y+z*z;}
        V normalize(){double n=Math.sqrt(lengthSqr());return n<1e-4?new V(0,0,0):scale(1/n);}
    }
    static void geometry(LegacyFeatherMesh buffer, LegacyWingSurface.Joints joints, int light) {
        for (var feather : AngelFeathers.ALL) {
            if (growth(joints, feather) <= .001) continue;
            int color = color(feather);
            for (int face : new int[]{-1, 1}) {
                for (int band = 0; band < 7; band++) {
                    double a = band / 7.0, b = (band + 1) / 7.0;
                    double wa = width(joints, feather, a), wb = width(joints, feather, b);
                    for (int side : new int[]{-1, 1}) {
                        // Raised shaft and lowered edges give each vane a shallow three-dimensional profile.
                        V p = point(joints, feather, a, 0, face, .015);
                        V q = point(joints, feather, a, side * wa, face, .004);
                        V r = point(joints, feather, b, side * wb, face, .004);
                        V s = point(joints, feather, b, 0, face, .015);
                        quad(buffer, side < 0 ? color : mix(color, 0, .10F), light, p, q, r, s, face * side);
                    }
                    quad(buffer, mix(color, 0x909090, .18F), light,
                        point(joints, feather, a, -.0025, face, .017), point(joints, feather, a, .0025, face, .017),
                        point(joints, feather, b, .002, face, .017), point(joints, feather, b, -.002, face, .017), face);
                }
                // Fine, non-luminous barbs follow the same bending surface on both faces.
                for (int barb = 0; barb < (feather.covert() ? 4 : 8); barb++) {
                    double start = .16 + barb * (feather.covert() ? .16 : .085);
                    for (int side : new int[]{-1, 1}) {
                        double end = start + .085;
                        double width = side * width(joints, feather, end) * .91;
                        quad(buffer, mix(color, 0, .17F), light,
                            point(joints, feather, start, 0, face, .019), point(joints, feather, start + .006, 0, face, .019),
                            point(joints, feather, end + .006, width, face, .009), point(joints, feather, end, width, face, .009), face * side);
                    }
                }
            }
        }
    }

    private static double growth(LegacyWingSurface.Joints j,AngelFeathers.Feather f) {
        if(j.growth()>=1)return 1;
        double t=Math.clamp((j.growth()-.04-Math.clamp(f.span(),0,1.2)*.50)/.32,0,1);return t*t*(3-2*t);
    }
    private static double width(LegacyWingSurface.Joints j,AngelFeathers.Feather f,double along) {
        return f.width()*(.20+.80*growth(j,f))*Math.sin(Math.PI*Math.pow(Math.clamp(along,0,1),.65));
    }
    private static LegacyWingSurface.Point featherPoint(LegacyWingSurface.Joints j,AngelFeathers.Feather f,double along,double offset) {
        double born=growth(j,f);return j.surface(f.span()+f.lean()*born*along*along+offset,f.start()+f.length()*born*along);
    }
    private static LegacyWingSurface.Point featherNormal(LegacyWingSurface.Joints j,AngelFeathers.Feather f,double along) {
        var a=featherPoint(j,f,along,-.003);var b=featherPoint(j,f,along,.003);var c=featherPoint(j,f,along-.01,0);var d=featherPoint(j,f,along+.01,0);
        double ax=b.x()-a.x(),ay=b.y()-a.y(),az=b.z()-a.z(),bx=d.x()-c.x(),by=d.y()-c.y(),bz=d.z()-c.z();
        double x=ay*bz-az*by,y=az*bx-ax*bz,z=ax*by-ay*bx,n=Math.sqrt(x*x+y*y+z*z);
        return n<1e-8?new LegacyWingSurface.Point(0,0,1):new LegacyWingSurface.Point(x/n,y/n,z/n);
    }
    private static V point(LegacyWingSurface.Joints joints, AngelFeathers.Feather feather,
            double along, double offset, int face, double height) {
        var p = featherPoint(joints, feather, along, offset);
        var n = featherNormal(joints, feather, along);
        return new V(p.x() + n.x() * height * face, p.y() + n.y() * height * face, p.z() + n.z() * height * face);
    }

    private static void quad(LegacyFeatherMesh buffer, int color, int light,
            V p, V q, V r, V s, int orientation) {
        V normal = q.subtract(p).cross(s.subtract(p));
        if (normal.lengthSqr() < 1e-12) normal = r.subtract(q).cross(p.subtract(q));
        normal = normal.normalize().scale(orientation);
        for(var v:new V[]{p,q,r,s})buffer.put(v,normal,color);
    }
}
