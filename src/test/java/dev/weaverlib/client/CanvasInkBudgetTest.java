package dev.weaverlib.client;

import dev.weaverlib.rune.AonDrawing;
import dev.weaverlib.rune.AonDrawing.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public final class CanvasInkBudgetTest {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Canvas budget check "+checks);}
    public static void run() {
        var curve=IntStream.range(0,160).mapToObj(i->new Point(i/159.0,.5+.4*Math.sin(i*.12))).toList();
        var small=List.of(List.of(curve));
        var normal=StrokeInk.packetInk(small);check(normal.size()==1);
        check(normal.getFirst().getFirst().size()<=48);
        check(normal.getFirst().getFirst().getFirst().equals(curve.getFirst()));
        check(normal.getFirst().getFirst().getLast().equals(curve.getLast()));
        var maximum=new ArrayList<List<List<Point>>>();
        for(int glyph=0;glyph<64;glyph++)maximum.add(java.util.Collections.nCopies(16,curve));
        var compressed=StrokeInk.packetInk(maximum);
        check(compressed.size()==64);
        int total=0;
        for(int glyph=0;glyph<64;glyph++) {
            var strokes=compressed.get(glyph);check(strokes.size()==16);
            AonDrawing.copyStrokes(strokes);
            for(var stroke:strokes) {
                total+=stroke.size();check(stroke.size()>=2 && stroke.size()<=48);
                check(stroke.getFirst().equals(curve.getFirst()) && stroke.getLast().equals(curve.getLast()));
            }
        }
        check(total<=4096);
        check(1+2*64+64*16+4096*4+64*192<32768); // Includes maximum UTF-8 setting bytes.
        var endpoints=List.of(new Point(.1,.2),new Point(.8,.9));
        check(StrokeInk.packetInk(List.of(List.of(endpoints))).equals(List.of(List.of(endpoints))));
        var corner=List.of(new Point(.1,.1),new Point(.1,.9),new Point(.9,.9));
        check(StrokeInk.reduce(corner,3).equals(corner));
        check(AonDrawing.MAX_GLYPHS==64 && AonDrawing.MAX_TOTAL_POINTS==4096);
        System.out.println("Passed "+checks+" canvas ink-budget, endpoint and maximum-payload checks.");
    }
    public static void main(String[] args){run();}
}
