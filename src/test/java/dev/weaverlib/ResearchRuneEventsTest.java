package dev.weaverlib;

import com.leclowndu93150.thaumaturge.api.research.ResearchEvent;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;

/** Exercise production subscriptions against the real API without bootstrapping Minecraft. */
public final class ResearchRuneEventsTest {
    @SuppressWarnings("unchecked")
    public static void main(String[] args) {
        Map<Class<?>,Consumer<Event>> handlers=new LinkedHashMap<>();
        IEventBus bus=(IEventBus)Proxy.newProxyInstance(IEventBus.class.getClassLoader(),new Class<?>[]{IEventBus.class},
            (proxy,method,values)->{
                if(!method.getName().equals("addListener") || values.length!=4)throw new AssertionError("Use explicit event classes");
                Class<?> type=(Class<?>)values[2];
                if(Modifier.isAbstract(type.getModifiers()))throw new AssertionError("Abstract event subscription: "+type);
                if(values[0]!=EventPriority.LOWEST || !Boolean.FALSE.equals(values[1]))throw new AssertionError("Priority or cancellation changed");
                if(handlers.put(type,(Consumer<Event>)values[3])!=null)throw new AssertionError("Duplicate listener");
                return null;
            });
        Set<Class<?>> dispatched=new HashSet<>();
        ResearchRuneEvents.register(bus,event->{
            if(!dispatched.add(event.getClass()))throw new AssertionError("Duplicate callback");
        });
        Set<Class<?>> expected=Set.of(ResearchEvent.Completed.class,ResearchEvent.StageAdvanced.class,ResearchEvent.Unlocked.class);
        if(!handlers.keySet().equals(expected))throw new AssertionError("Missing research event types");
        handlers.get(ResearchEvent.Completed.class).accept(new ResearchEvent.Completed(null,null));
        handlers.get(ResearchEvent.StageAdvanced.class).accept(new ResearchEvent.StageAdvanced(null,null,0,1));
        handlers.get(ResearchEvent.Unlocked.class).accept(new ResearchEvent.Unlocked(null,null));
        if(!dispatched.equals(expected))throw new AssertionError("Research changes did not reach callback");
        System.out.println("Passed concrete research event registration and all three callback checks.");
    }
}
