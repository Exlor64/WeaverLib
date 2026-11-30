package dev.weaverlib.client;

import dev.weaverlib.rune.AonDrawing.Point;
import dev.weaverlib.rune.AonRecognition.Template;
import java.nio.file.Files;
import java.util.List;

public final class WarpGuideUnlockTest {
    public static void run() {
        try {
            var folder=Files.createTempDirectory("warp-guide-gates-");var path=folder.resolve("runes.txt");
            try {
                var ids=List.of("fire","mark","recall","accelerate");
                var catalog=ids.stream().map(id->new Template(id,List.of(List.of(new Point(.1,.1),new Point(.9,.9))))).toList();
                var guide=new RuneGuide(path,catalog);guide.learnAll(List.of("fire"));
                if(!guide.selected().id().equals("fire"))throw new AssertionError("Base guide rune missing");
                guide.learnAll(List.of("mark","recall"));
                guide.browse(1);if(!guide.selected().id().equals("mark"))throw new AssertionError("Mark not unlocked");
                guide.browse(1);if(!guide.selected().id().equals("recall"))throw new AssertionError("Recall not unlocked");
                guide.browse(1);if(!guide.selected().id().equals("fire"))throw new AssertionError("Chronurgia unlocked early");
                guide.learnAll(List.of("accelerate"));guide.browse(3);if(!guide.selected().id().equals("accelerate"))throw new AssertionError("Chronurgia not unlocked");
                guide.learnAll(List.of("fire"));if(!guide.selected().id().equals("accelerate"))throw new AssertionError("Unlocked rune disappeared after Warp loss");
                guide.setAllRunes(true);if(!guide.selected().id().equals("accelerate"))throw new AssertionError("Operator preview changed");
                guide.setAllRunes(false);if(!guide.selected().id().equals("accelerate"))throw new AssertionError("Unlocked rune was hidden after preview");
                if(!Files.readAllLines(path).equals(ids))throw new AssertionError("Discovery persistence lost");
                System.out.println("Passed Normal-Warp guide unlock persistence, selection and operator-preview checks.");
            }finally{Files.deleteIfExists(path);Files.deleteIfExists(folder);}
        }catch(java.io.IOException e){throw new AssertionError(e);}
    }
    public static void main(String[] args){run();}
}
