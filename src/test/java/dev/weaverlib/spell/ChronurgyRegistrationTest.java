package dev.weaverlib.spell;

import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.Set;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public final class ChronurgyRegistrationTest {
    public static void main(String[] args) {
        var registered=new HashSet<Class<?>>();
        var bus=(IEventBus)Proxy.newProxyInstance(IEventBus.class.getClassLoader(),new Class<?>[]{IEventBus.class},(p,m,v)->{
            if(!m.getName().equals("addListener"))throw new AssertionError(m);
            Class<?> event=null;for(var value:v)if(value instanceof Class<?> c)event=c;
            if(event==null || Modifier.isAbstract(event.getModifiers()) || !registered.add(event))throw new AssertionError("Bad event: "+event);
            return null;
        });
        Chronurgy.register(bus);
        if(!registered.equals(Set.of(LevelTickEvent.Post.class,LevelEvent.Unload.class,ServerStoppingEvent.class,LivingDeathEvent.class,
                PlayerEvent.PlayerLoggedOutEvent.class,PlayerEvent.PlayerChangedDimensionEvent.class)))throw new AssertionError(registered);
        System.out.println("Passed concrete Chronurgia tick and cleanup event registration checks.");
    }
}
