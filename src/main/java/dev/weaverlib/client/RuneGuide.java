package dev.weaverlib.client;

import dev.weaverlib.rune.AonRecognition.Template;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

final class RuneGuide {
    private static final System.Logger LOGGER = System.getLogger(RuneGuide.class.getName());
    private final Path path;
    private final List<Template> catalog;
    private final List<Template> learned = new ArrayList<>();
    private int selected;
    private boolean allRunes;
    private java.util.Set<String> warpRunes=java.util.Set.of();
    private List<Template> visibleLearned=List.of();

    RuneGuide(Path path, List<Template> catalog) {
        this.path = path;
        this.catalog = catalog;
        try {
            if (Files.exists(path)) {
                Files.readAllLines(path).forEach(this::add);
            }
        } catch (IOException error) {
            LOGGER.log(System.Logger.Level.WARNING, "Could not open the WeaverLib rune guide", error);
        }
        rebuildVisible();
    }

    Template selected() {
        var visible = visible();
        return visible.isEmpty() ? null : visible.get(selected);
    }

    void browse(int direction) {
        int count = visible().size();
        if (count > 0) {
            selected = Math.floorMod(selected + direction, count);
        }
    }

    void setAllRunes(boolean allRunes) {
        if (this.allRunes != allRunes) {
            Template previous = selected();
            this.allRunes = allRunes;
            selected = previous == null ? 0 : Math.max(0, visible().indexOf(previous));
        }
    }

    private List<Template> visible() {
        return allRunes?catalog:visibleLearned;
    }
    private void rebuildVisible(){visibleLearned=learned.stream().filter(t->dev.weaverlib.spell.WarpComponentRules.required(t.id())==0 || warpRunes.contains(t.id())).toList();}

    void setWarpRunes(List<String> ids) {
        var next=java.util.Set.copyOf(ids);if(next.equals(warpRunes))return;
        Template previous=selected();warpRunes=next;rebuildVisible();
        selected=previous==null?0:Math.max(0,visible().indexOf(previous));
    }

    void learn(String id) {
        if(id!=null)learnAll(List.of(id));
    }

    void learnAll(Iterable<String> ids) {
        boolean changed=false;
        for(String id:ids)if(id!=null && add(id))changed=true;
        if(!changed)return;
        rebuildVisible();
        try {
            Files.createDirectories(path.getParent());
            Path pending = Files.createTempFile(path.getParent(), "runes-", ".tmp");
            try {
                Files.write(pending, learned.stream().map(Template::id).toList());
                Files.move(pending, path, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(pending);
            }
        } catch (IOException error) {
            LOGGER.log(System.Logger.Level.WARNING, "Could not save the WeaverLib rune guide", error);
        }
    }

    private boolean add(String id) {
        for (Template entry : catalog) {
            if (entry.id().equals(id) && !learned.contains(entry)) {
                return learned.add(entry);
            }
        }
        return false;
    }
}
