package dev.weaverlib.client;

import dev.weaverlib.AccessRules;
import dev.weaverlib.rune.AonDrawing.Point;
import dev.weaverlib.rune.AonRecognition.Template;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/** Exercise the unchanged client guide's existing research-sync input with the expanded server list. */
public final class ServerAccessGuideTest {
    public static void run() {
        try {
            var directory=Files.createTempDirectory("server-access-guide-");
            try {
                var ids=new ArrayList<>(AccessRules.OUTSIDE_JOURNAL);ids.addAll(List.of("osseous","fire","ward"));
                var catalog=ids.stream().map(id->new Template(id,List.of(List.of(new Point(.1,.1),new Point(.9,.9))))).toList();
                var path=directory.resolve("player.txt");var guide=new RuneGuide(path,catalog);
                guide.learn("fire"); // Existing journal or freehand discovery.
                guide.learnAll(AccessRules.OUTSIDE_JOURNAL);
                var saved=Files.readAllLines(path);
                if(saved.size()!=AccessRules.OUTSIDE_JOURNAL.size()+1 || !saved.containsAll(AccessRules.OUTSIDE_JOURNAL)
                        || !saved.contains("fire") || saved.contains("ward") || saved.contains("osseous"))
                    throw new AssertionError("Server sync hid discoveries or revealed journal/optional runes");
                guide.learnAll(List.of("osseous")); // Only the Goety-enabled server includes this entry.
                var reopened=new RuneGuide(path,catalog);
                for(String id:Files.readAllLines(path)) {
                    if(!reopened.selected().id().equals(id))throw new AssertionError("Guide selection or persistence changed");
                    reopened.browse(1);
                }
                if(!reopened.selected().id().equals("fire"))throw new AssertionError("Unexpected hidden guide entry");
                System.out.println("Passed unchanged-client guide sync, optional-rune and discovery-persistence checks.");
            }finally {
                try(var paths=Files.walk(directory)) {
                    for(var path:paths.sorted(java.util.Comparator.reverseOrder()).toList())Files.deleteIfExists(path);
                }
            }
        }catch(java.io.IOException e){throw new AssertionError(e);}
    }
    public static void main(String[] args){run();}
}
