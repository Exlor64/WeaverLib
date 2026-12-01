import dev.weaverlib.client.AngelKeyInput;
import dev.weaverlib.client.AngelKeyInput.Action;

public final class AngelKeyInputTest {
    private static int checks;
    private static void expect(Action expected,boolean ready,boolean held,boolean previous,boolean crouch,boolean wheel,boolean other){
        checks++;var actual=AngelKeyInput.action(ready,held,previous,crouch,wheel,other);
        if(actual!=expected)throw new AssertionError("Angel input "+checks+": "+actual+", expected "+expected);
    }
    public static void run(){
        // Crouch first: one request, no menu and no repeated payment while holding both keys.
        expect(Action.RECAST,true,true,false,true,false,false);
        for(int tick=0;tick<40;tick++)expect(Action.NONE,true,true,true,true,false,false);
        expect(Action.NONE,true,false,true,true,false,false);
        expect(Action.RECAST,true,true,false,true,false,false);
        // Angel key first: opening the wheel can clear KeyMapping state, but a physical crouch
        // press must still close that wheel and repeat exactly once.
        expect(Action.OPEN,true,true,false,false,false,false);
        expect(Action.NONE,true,true,true,false,true,false);
        expect(Action.RECAST,true,true,true,true,true,false);
        expect(Action.NONE,true,true,true,true,false,false);
        // A completed/closed invocation cannot turn into another cast until the key is released.
        expect(Action.NONE,true,true,true,false,false,false);
        expect(Action.NONE,true,true,true,true,false,false);
        // No shortcut steals input from chat, inventory, another screen, or a disconnected player.
        for(boolean crouch:new boolean[]{false,true}){
            expect(Action.NONE,true,true,false,crouch,false,true);
            expect(Action.NONE,false,true,false,crouch,false,false);
            expect(Action.NONE,false,true,true,crouch,true,false);
            expect(Action.NONE,true,false,false,crouch,false,false);
        }
        System.out.println("Passed "+checks+" angel shortcut, press-order, screen-focus and repeat-debounce checks.");
    }
    public static void main(String[] args){run();}
}
