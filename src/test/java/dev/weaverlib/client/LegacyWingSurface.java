package dev.weaverlib.client;

/** Model-space wing skeleton, in blocks. +Y is down and -Z is in front of the chest. */
public final class LegacyWingSurface {
    private static double smooth(double t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
    private static final double WING_SCALE = 1.30;
    static Joints from(AngelWingMotion.Joints j) {
        return new Joints(point(j.root()),point(j.elbow()),point(j.wrist()),point(j.tip()),j.recovery(),j.guard(),j.strikeRoll(),j.growth(),j.streamline(),j.resting());
    }
    private static Point point(AngelWingMotion.Point p){return new Point(p.x(),p.y(),p.z());}


    public record Point(double x, double y, double z) {
        Point add(Point p) { return new Point(x + p.x, y + p.y, z + p.z); }
        Point scale(double s) { return new Point(x * s, y * s, z * s); }
        Point blend(Point p, double t) { return scale(1 - t).add(p.scale(t)); }
    }

    public record Joints(Point root, Point elbow, Point wrist, Point tip, double recovery, double guard,
                         double strikeRoll, double growth, double streamline, double resting) {
        public Joints(Point root, Point elbow, Point wrist, Point tip, double recovery, double guard,
                double strikeRoll, double growth, double streamline) {
            this(root, elbow, wrist, tip, recovery, guard, strikeRoll, growth, streamline, 0);
        }
        /** Curved, feathered surface following the articulated bones, rather than a rigid panel. */
        public Point surface(double span, double trail) {
            double s = Math.clamp(span, 0, 1) * 3;
            int i = Math.min(2, (int) s);
            double t = s - i, t2 = t * t, t3 = t2 * t;
            Point a = i == 0 ? root : i == 1 ? root : elbow;
            Point b = i == 0 ? root : i == 1 ? elbow : wrist;
            Point c = i == 0 ? elbow : i == 1 ? wrist : tip;
            Point d = i == 0 ? wrist : tip;
            double wa = -.5 * t + t2 - .5 * t3, wb = 1 - 2.5 * t2 + 1.5 * t3;
            double wc = .5 * t + 2 * t2 - 1.5 * t3, wd = -.5 * t2 + .5 * t3;
            double x = a.x * wa + b.x * wb + c.x * wc + d.x * wd;
            double y = a.y * wa + b.y * wb + c.y * wc + d.y * wd;
            double z = a.z * wa + b.z * wb + c.z * wc + d.z * wd;
            if (span > 1) {
                double extra = (span - 1) * 3;
                x += (tip.x - wrist.x) * extra;
                y += (tip.y - wrist.y) * extra;
                z += (tip.z - wrist.z) * extra;
            }
            double length = .62 + .24 * Math.sin(Math.min(1, span) * Math.PI);
            // Closed feathers scoop around the chest; open feathers flex on the recovery stroke.
            double dx = (.06 * (1 - guard) * (1 - streamline) - .14 * streamline) * trail;
            double dy = trail * length * (1 - streamline * .25);
            double dz = ((.10 - guard * .20) * (1 - streamline) - .18 * streamline) * trail
                + .10 * recovery * Math.sin(trail * Math.PI) * (1 - streamline);
            // Resting feathers lie down the back rather than adopting the forward-curling dash fan.
            dz += (trail * .20 - dz) * resting;
            if (strikeRoll > 0) {
                // Roll the feather fan around its curved leading edge. The shoulder stays anchored;
                // the outer wing turns edge-first, with the feathers trailing behind the strike.
                double da = -.5 + 2 * t - 1.5 * t2, db = -5 * t + 4.5 * t2;
                double dc = .5 + 4 * t - 4.5 * t2, dd = -t + 1.5 * t2;
                double tx = a.x * da + b.x * db + c.x * dc + d.x * dd;
                double ty = a.y * da + b.y * db + c.y * dc + d.y * dd;
                double tz = a.z * da + b.z * db + c.z * dc + d.z * dd;
                double inverse = 1 / Math.sqrt(Math.max(1.0E-12, tx * tx + ty * ty + tz * tz));
                tx *= inverse; ty *= inverse; tz *= inverse;
                double angle = strikeRoll * smooth(span / .22);
                double cosine = Math.cos(angle), sine = Math.sin(angle);
                double along = (tx * dx + ty * dy + tz * dz) * (1 - cosine);
                double rolledX = dx * cosine + (ty * dz - tz * dy) * sine + tx * along;
                double rolledY = dy * cosine + (tz * dx - tx * dz) * sine + ty * along;
                dz = dz * cosine + (tx * dy - ty * dx) * sine + tz * along;
                dx = rolledX; dy = rolledY;
            }
            // Enlarge around the attachment, then apply body/arm clearance at the final size.
            // This keeps the roots close to the back in both first- and third-person views.
            Point enlarged = new Point(root.x + (x + dx - root.x) * WING_SCALE,
                root.y + (y + dy - root.y) * WING_SCALE, root.z + (z + dz - root.z) * WING_SCALE);
            return clearArms(clearBody(enlarged), span);
        }
    }

    private static Point clearBody(Point p) {
        // Keep transitions and feather width outside the torso, including intermediate attack frames.
        // A close attachment behind the actual torso is allowed; forward-sweeping feathers still
        // clear its sides. The back margin also allows for the feather's raised luminous shaft.
        if (p.y > -.3 && p.y < 1.45 && Math.abs(p.x) < .32 && p.z > -.25 && p.z < .15) {
            return new Point(.32, p.y, p.z);
        }
        return p;
    }

    private static Point clearArms(Point p, double span) {
        // Include arms and sleeves, plus clearance for the feather's raised luminous shaft.
        // Keep root feathers behind the arm, the elbow outside it, and crossed primaries in front.
        // Applying the same clearance at rest avoids a jump as blocking starts or finishes.
        double x = Math.abs(p.x);
        if (p.y > -.12 && p.y < 1.02 && x > .23 && x < .64 && p.z > -.32 && p.z < .30) {
            if (span <= 1.0 / 3) return new Point(p.x, p.y, .34);
            if (span < .56) return new Point(Math.copySign(.70, p.x), p.y, p.z);
            return new Point(p.x, p.y, -.38);
        }
        return p;
    }
}
