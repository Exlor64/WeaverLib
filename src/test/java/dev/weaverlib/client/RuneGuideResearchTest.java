package dev.weaverlib.client;

import dev.weaverlib.rune.AonDrawing.Point;
import dev.weaverlib.rune.AonRecognition.Template;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.Arrays;
import java.util.List;

/** Research batches merge with drawing discoveries, persist, and do not rewrite files every client tick. */
public final class RuneGuideResearchTest {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Research guide check "+checks);}
    public static void run() {
        Path directory=null;
        try {
            directory=Files.createTempDirectory("weaver-guide-research-");Path path=directory.resolve("player.txt");
            var catalog=List.of("lux","fire","beam","chain","spray","eternal").stream()
                .map(id->new Template(id,List.of(List.of(new Point(.1,.1),new Point(.9,.9))))).toList();
            var guide=new RuneGuide(path,catalog);check(guide.selected()==null);
            guide.learn("lux");
            guide.learnAll(Arrays.asList("fire","beam","fire",null,"missing"));
            check(Files.readAllLines(path).equals(List.of("lux","fire","beam")));
            guide.browse(1);check(guide.selected().id().equals("fire"));
            guide.learnAll(List.of("beam","chain","spray"));
            check(guide.selected().id().equals("fire"));
            check(Files.readAllLines(path).equals(List.of("lux","fire","beam","chain","spray")));
            var timestamp=FileTime.fromMillis(123456000);Files.setLastModifiedTime(path,timestamp);
            for(int frame=0;frame<200;frame++)guide.learnAll(List.of("fire","beam","chain","spray","missing"));
            check(Files.getLastModifiedTime(path).equals(timestamp));
            var reopened=new RuneGuide(path,catalog);
            for(String id:List.of("lux","fire","beam","chain","spray")){check(reopened.selected().id().equals(id));reopened.browse(1);}
            check(reopened.selected().id().equals("lux")); // Research did not reveal an unrelated rune.
            reopened.setAllRunes(true);reopened.browse(5);check(reopened.selected().id().equals("eternal"));
            reopened.learnAll(List.of("fire","chain"));check(reopened.selected().id().equals("eternal"));
            reopened.setAllRunes(false);check(reopened.selected().id().equals("lux"));
            check(!Files.readAllLines(path).contains("eternal")); // Operator preview remains independent of discovery.
            try(var files=Files.list(directory)){check(files.count()==1);}
            System.out.println("Passed "+checks+" research guide merge, selection and persistence checks.");
        }catch(java.io.IOException error){throw new AssertionError(error);}
        finally {
            if(directory!=null)try(var files=Files.walk(directory)){
                for(Path path:files.sorted(java.util.Comparator.reverseOrder()).toList())Files.deleteIfExists(path);
            }catch(java.io.IOException error){throw new AssertionError(error);}
        }
    }
    public static void main(String[] args){run();}
}
