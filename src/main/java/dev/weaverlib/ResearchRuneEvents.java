package dev.weaverlib;

import com.leclowndu93150.thaumaturge.api.research.ResearchEvent;
import java.util.function.Consumer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;

/** NeoForge requires concrete event types, even when they share one callback. */
final class ResearchRuneEvents {
    private ResearchRuneEvents() {}
    static void register(IEventBus bus,Consumer<ResearchEvent> changed) {
        bus.addListener(EventPriority.LOWEST,false,ResearchEvent.Completed.class,changed::accept);
        bus.addListener(EventPriority.LOWEST,false,ResearchEvent.StageAdvanced.class,changed::accept);
        bus.addListener(EventPriority.LOWEST,false,ResearchEvent.Unlocked.class,changed::accept);
    }
}
