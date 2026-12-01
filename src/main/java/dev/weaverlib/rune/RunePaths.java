package dev.weaverlib.rune;
import dev.weaverlib.rune.AonDrawing.Point;
import java.util.ArrayList;
import java.util.List;
/** Pen paths shared by the component catalog and geometric recognition checks. */
public final class RunePaths {
    private RunePaths() {}
    public static List<Point> stroke(String path) {
        var points = new ArrayList<Point>();
        for (String segment : path.split(" ")) {
            String[] pair = segment.split(":");
            if (pair.length == 1) {
                points.add(point(pair[0]));
                continue;
            }
            Point start = points.getLast();
            Point control = point(pair[0]);
            Point end = point(pair[1]);
            for (int step = 1; step <= 8; step++) {
                double t = step / 8.0;
                double rest = 1 - t;
                points.add(new Point(rest * rest * start.x() + 2 * rest * t * control.x() + t * t * end.x(),
                    rest * rest * start.y() + 2 * rest * t * control.y() + t * t * end.y()));
            }
        }
        return List.copyOf(points);
    }

    private static Point point(String pair) {
        String[] coordinates = pair.split(",");
        return new Point(Integer.parseInt(coordinates[0]) / 100.0, Integer.parseInt(coordinates[1]) / 100.0);
    }
}
