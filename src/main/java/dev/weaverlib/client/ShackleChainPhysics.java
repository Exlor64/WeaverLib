package dev.weaverlib.client;

/** Client-side constrained chain using reusable primitive storage for all solver steps. */
public final class ShackleChainPhysics {
    public record Point(double x, double y, double z) {
        public Point add(Point p) { return new Point(x + p.x, y + p.y, z + p.z); }
        public Point subtract(Point p) { return new Point(x - p.x, y - p.y, z - p.z); }
        public Point scale(double s) { return new Point(x * s, y * s, z * s); }
        public double dot(Point p) { return x * p.x + y * p.y + z * p.z; }
        public double length() { return Math.sqrt(dot(this)); }
        public Point lerp(Point p, double t) { return add(p.subtract(this).scale(t)); }
        public boolean finite() { return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z); }
    }
    @FunctionalInterface public interface Collision {
        Point project(Point point,double radius);
        default void project(double[] xyz,int offset,double radius) {
            Point result=project(new Point(xyz[offset],xyz[offset+1],xyz[offset+2]),radius);
            xyz[offset]=result.x();xyz[offset+1]=result.y();xyz[offset+2]=result.z();
        }
    }
    public static final Collision EMPTY=new Collision() {
        @Override public Point project(Point point,double radius){return point;}
        @Override public void project(double[] xyz,int offset,double radius){}
    };
    public static final int LINKS=6;
    private final double[] points=new double[(LINKS+1)*3],previous=new double[points.length],velocities=new double[points.length];
    private final double[] before=new double[points.length],probe=new double[3];
    private final double length;
    private double time=Double.NaN,anchorX,anchorY,anchorZ;
    public ShackleChainPhysics(double linkLength) {
        if(!Double.isFinite(linkLength) || linkLength<=0)throw new IllegalArgumentException("Link length");
        length=linkLength;
    }
    public Point point(int i) {
        if(!Double.isFinite(time))return null;
        int at=i*3;return new Point(points[at],points[at+1],points[at+2]);
    }
    public Point sample(int i,double partial) {
        if(!Double.isFinite(time))return null;
        int at=i*3;double t=Math.clamp(partial,0,1);
        return new Point(previous[at]+(points[at]-previous[at])*t,previous[at+1]+(points[at+1]-previous[at+1])*t,
            previous[at+2]+(points[at+2]-previous[at+2])*t);
    }
    public double linkLength(){return length;}
    public void advance(double now,Point nextAnchor,Point airflow,Collision collision) {
        if(!Double.isFinite(now) || !nextAnchor.finite() || !airflow.finite())return;
        double dx=nextAnchor.x()-anchorX,dy=nextAnchor.y()-anchorY,dz=nextAnchor.z()-anchorZ;
        if(!Double.isFinite(time) || now<time || now-time>5 || dx*dx+dy*dy+dz*dz>9){reset(now,nextAnchor);return;}
        double elapsed=now-time;if(elapsed<1e-6)return;
        System.arraycopy(points,0,previous,0,points.length);
        int steps=Math.max(1,(int)Math.ceil(elapsed/.25));double h=elapsed/steps;
        double damping=Math.exp(-.60*h),blend=1-Math.exp(-.6*h),inverse=1/h;
        for(int step=1;step<=steps;step++) {
            double t=step/(double)steps,px=anchorX+dx*t,py=anchorY+dy*t,pz=anchorZ+dz*t;
            System.arraycopy(points,0,before,0,points.length);
            points[0]=px;points[1]=py;points[2]=pz;
            for(int i=3;i<points.length;i+=3) {
                velocities[i]=velocities[i]*damping+(airflow.x()-velocities[i])*.12*h;
                velocities[i+1]=velocities[i+1]*damping+(-.075+(airflow.y()-velocities[i+1])*.12)*h;
                velocities[i+2]=velocities[i+2]*damping+(airflow.z()-velocities[i+2])*.12*h;
                points[i]+=velocities[i]*h;points[i+1]+=velocities[i+1]*h;points[i+2]+=velocities[i+2]*h;
            }
            for(int iteration=0;iteration<18;iteration++) {
                for(int i=3;i<points.length;i+=3) {
                    int a=i-3;double x=points[i]-points[a],y=points[i+1]-points[a+1],z=points[i+2]-points[a+2];
                    double distance=Math.sqrt(x*x+y*y+z*z);
                    if(distance<1e-9){x=0;y=-length;z=0;}
                    else {double scale=(distance-length)/distance;x*=scale;y*=scale;z*=scale;}
                    if(i==3){points[i]-=x;points[i+1]-=y;points[i+2]-=z;}
                    else {
                        points[a]+=x*.5;points[a+1]+=y*.5;points[a+2]+=z*.5;
                        points[i]-=x*.5;points[i+1]-=y*.5;points[i+2]-=z*.5;
                    }
                }
                if(iteration==8 || iteration==17)for(int i=3;i<points.length;i+=3)collision.project(points,i,length*.15);
                points[0]=px;points[1]=py;points[2]=pz;
            }
            for(int i=3;i<points.length;i+=3) {
                for(int axis=0;axis<3;axis++)velocities[i+axis]+=((points[i+axis]-before[i+axis])*inverse-velocities[i+axis])*blend;
                probe[0]=points[i];probe[1]=points[i+1]-.004;probe[2]=points[i+2];collision.project(probe,0,length*.15);
                if(probe[1]>points[i+1]-.002) {
                    velocities[i]*=.25;velocities[i+1]=Math.max(0,velocities[i+1])*.1;velocities[i+2]*=.25;
                }
                double speed=Math.sqrt(velocities[i]*velocities[i]+velocities[i+1]*velocities[i+1]+velocities[i+2]*velocities[i+2]);
                if(speed>.25)for(int axis=0;axis<3;axis++)velocities[i+axis]*=.25/speed;
                if(!Double.isFinite(points[i]) || !Double.isFinite(points[i+1]) || !Double.isFinite(points[i+2])){reset(now,nextAnchor);return;}
            }
        }
        time=now;anchorX=nextAnchor.x();anchorY=nextAnchor.y();anchorZ=nextAnchor.z();
    }
    private void reset(double now,Point pin) {
        for(int i=0;i<=LINKS;i++) {
            int at=i*3;points[at]=pin.x()+i*length*.04;points[at+1]=pin.y()-i*length*Math.sqrt(1-.04*.04);points[at+2]=pin.z();
        }
        System.arraycopy(points,0,previous,0,points.length);java.util.Arrays.fill(velocities,0);
        time=now;anchorX=pin.x();anchorY=pin.y();anchorZ=pin.z();
    }

    /** Rounded body collision; the closest point is on the posed limb, including in diving/rolling flight. */
    public static Point outsideCapsule(Point p, Point a, Point b, double radius) {
        Point axis = b.subtract(a);
        double square = axis.dot(axis);
        double t = square < 1e-12 ? 0 : Math.clamp(p.subtract(a).dot(axis) / square, 0, 1);
        Point center = a.add(axis.scale(t)), delta = p.subtract(center);
        double distance = delta.length();
        if (distance >= radius) return p;
        return center.add(distance < 1e-9 ? new Point(radius, 0, 0) : delta.scale(radius / distance));
    }
}
