package dev.weaverlib.spell;

import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.Set;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public final class BlockWorkRegistrationTest {
    public static void main(String[] args) {
        Set<Class<?>> registered=new HashSet<>();
        var bus=(IEventBus)Proxy.newProxyInstance(IEventBus.class.getClassLoader(),new Class<?>[]{IEventBus.class},
            (proxy,method,values)->{
                if(!method.getName().equals("addListener"))throw new AssertionError(method);
                Class<?> type=null;for(Object value:values)if(value instanceof Class<?> c)type=c;
                if(type==null || Modifier.isAbstract(type.getModifiers()) || !registered.add(type))throw new AssertionError("Invalid event: "+type);
                return null;
            });
        WovenBlockEffects.register(bus);
        if(!registered.equals(Set.of(LevelTickEvent.Post.class,LevelEvent.Unload.class,ServerStoppingEvent.class)))
            throw new AssertionError("Incomplete block-work subscriptions");
        System.out.println("Passed concrete block-work tick and cleanup event registration checks.");
    }
}
