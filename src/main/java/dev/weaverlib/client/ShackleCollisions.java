package dev.weaverlib.client;

/** Reused primitive collider storage: six posed body capsules and nearby terrain boxes. */
public final class ShackleCollisions implements ShackleChainPhysics.Collision {
    private final double[] capsules=new double[6*7];
    private double[] boxes=new double[32*6];
    private int capsuleCount,boxCount;
    public void clearCapsules(){capsuleCount=0;}
    public void clearBoxes(){boxCount=0;}
    public void capsule(ShackleChainPhysics.Point a,ShackleChainPhysics.Point b,double radius) {
        if(capsuleCount==6)throw new IllegalStateException("Body collider budget");
        int i=capsuleCount++*7;capsules[i]=a.x();capsules[i+1]=a.y();capsules[i+2]=a.z();
        capsules[i+3]=b.x()-a.x();capsules[i+4]=b.y()-a.y();capsules[i+5]=b.z()-a.z();capsules[i+6]=radius;
    }
    public void box(double minX,double minY,double minZ,double maxX,double maxY,double maxZ) {
        if((boxCount+1)*6>boxes.length)boxes=java.util.Arrays.copyOf(boxes,boxes.length*2);
        int i=boxCount++*6;boxes[i]=minX;boxes[i+1]=minY;boxes[i+2]=minZ;boxes[i+3]=maxX;boxes[i+4]=maxY;boxes[i+5]=maxZ;
    }
    @Override public ShackleChainPhysics.Point project(ShackleChainPhysics.Point p,double radius) {
        double[] xyz={p.x(),p.y(),p.z()};project(xyz,0,radius);return new ShackleChainPhysics.Point(xyz[0],xyz[1],xyz[2]);
    }
    @Override public void project(double[] p,int offset,double radius) {
        double x=p[offset],y=p[offset+1],z=p[offset+2];
        for(int i=0;i<capsuleCount*7;i+=7) {
            double ax=capsules[i],ay=capsules[i+1],az=capsules[i+2],dx=capsules[i+3],dy=capsules[i+4],dz=capsules[i+5];
            double square=dx*dx+dy*dy+dz*dz;
            double t=square<1e-12?0:Math.clamp(((x-ax)*dx+(y-ay)*dy+(z-az)*dz)/square,0,1);
            double cx=ax+dx*t,cy=ay+dy*t,cz=az+dz*t,px=x-cx,py=y-cy,pz=z-cz;
            double distance=px*px+py*py+pz*pz,r=capsules[i+6]+radius;
            if(distance>=r*r)continue;
            if(distance<1e-18){x=cx+r;y=cy;z=cz;}
            else {double scale=r/Math.sqrt(distance);x=cx+px*scale;y=cy+py*scale;z=cz+pz*scale;}
        }
        for(int i=0;i<boxCount*6;i+=6) {
            double a=boxes[i]-radius,b=boxes[i+1]-radius,c=boxes[i+2]-radius,A=boxes[i+3]+radius,B=boxes[i+4]+radius,C=boxes[i+5]+radius;
            if(x<=a || x>=A || y<=b || y>=B || z<=c || z>=C)continue;
            double distance=x-a;int face=0;
            if(A-x<distance){distance=A-x;face=1;}if(y-b<distance){distance=y-b;face=2;}
            if(B-y<distance){distance=B-y;face=3;}if(z-c<distance){distance=z-c;face=4;}if(C-z<distance)face=5;
            switch(face){case 0->x=a;case 1->x=A;case 2->y=b;case 3->y=B;case 4->z=c;default->z=C;}
        }
        p[offset]=x;p[offset+1]=y;p[offset+2]=z;
    }
}
