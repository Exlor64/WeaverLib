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
                var guide=new RuneGuide(path,catalog);guide.learnAll(ids);
                guide.browse(1);if(!guide.selected().id().equals("fire"))throw new AssertionError("Unqualified guide bypass");
                guide.setWarpRunes(List.of("mark","recall"));
                guide.browse(1);if(!guide.selected().id().equals("mark"))throw new AssertionError("Mark not unlocked");
                guide.browse(1);if(!guide.selected().id().equals("recall"))throw new AssertionError("Recall not unlocked");
                guide.browse(1);if(!guide.selected().id().equals("fire"))throw new AssertionError("Chronurgia unlocked early");
                guide.setWarpRunes(ids);guide.browse(3);if(!guide.selected().id().equals("accelerate"))throw new AssertionError("Chronurgia not unlocked");
                guide.setWarpRunes(List.of());if(!guide.selected().id().equals("fire"))throw new AssertionError("Revoked selection invalid");
                guide.setAllRunes(true);guide.browse(3);if(!guide.selected().id().equals("accelerate"))throw new AssertionError("Operator preview changed");
                guide.setAllRunes(false);if(!guide.selected().id().equals("fire"))throw new AssertionError("Locked rune survived preview");
                if(!Files.readAllLines(path).equals(ids))throw new AssertionError("Discovery persistence lost");
                System.out.println("Passed Normal-Warp guide unlock, revocation, selection and operator-preview checks.");
            }finally{Files.deleteIfExists(path);Files.deleteIfExists(folder);}
        }catch(java.io.IOException e){throw new AssertionError(e);}
    }
    public static void main(String[] args){run();}
}
