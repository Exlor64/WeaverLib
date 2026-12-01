import dev.weaverlib.AccessRules;
import dev.weaverlib.spell.BlockWorkRules;
import java.util.HashSet;
import java.util.Set;

public final class WeaverAccessRulesTest {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Weaver access check "+checks);}
    public static void run() {
        check(AccessRules.warpProgress(0,0,50)==50);
        check(AccessRules.warpProgress(20,15,15)==50);
        check(AccessRules.warpProgress(20,15,14)==49);
        check(AccessRules.warpProgress(50,0,0)==50);
        check(AccessRules.warpProgress(0,50,0)==50);
        check(AccessRules.warpProgress(0,0,0)==0);
        check(AccessRules.warpProgress(-10,0,50)==50);
        check(AccessRules.warpProgress(Integer.MAX_VALUE,Integer.MAX_VALUE,Integer.MAX_VALUE)==6442450941L);
        for(int normal=0;normal<=60;normal+=5)for(int permanent=0;permanent<=60;permanent+=5)for(int temporary=0;temporary<=60;temporary+=5) {
            long actual=AccessRules.warpProgress(normal,permanent,temporary);
            check(actual>=normal+permanent);
            check((actual>=50)==(normal+permanent+temporary>=50));
        }
        check(new HashSet<>(AccessRules.OUTSIDE_JOURNAL).equals(Set.of(
            "lux","sana","pulse","gaze","surge","null","leap","eternal","halt","inscribe","erase","channel")));
        check(AccessRules.OUTSIDE_JOURNAL.size()==new HashSet<>(AccessRules.OUTSIDE_JOURNAL).size());
        check(!AccessRules.OUTSIDE_JOURNAL.contains("break") && !AccessRules.OUTSIDE_JOURNAL.contains("ward"));
        for(boolean paladin:new boolean[]{false,true})for(boolean inscribed:new boolean[]{false,true}) {
            check(AccessRules.restricted(paladin,inscribed)==(paladin && !inscribed));
            check(AccessRules.maximumComplexity(paladin,Integer.MAX_VALUE)==(paladin?40:Integer.MAX_VALUE));
            check(AccessRules.maximumComplexity(paladin,25)==25);
            check(AccessRules.maximumComplexity(paladin,39)==39);
            check(AccessRules.maximumComplexity(paladin,40)==40);
            check(AccessRules.maximumComplexity(paladin,41)==(paladin?40:41));
            for(boolean woven:new boolean[]{false,true})for(String namespace:new String[]{"weaverlib","thaumaturge","other"}) {
                boolean blocked=AccessRules.blocksNode(paladin,woven,inscribed,namespace);
                if(inscribed || !paladin)check(!blocked);
                else check(blocked==(woven || namespace.equals("weaverlib")));
            }
            // Inscribed items remain available to paladins, subject to the lower complexity cap.
            boolean roleBlocked=AccessRules.restricted(paladin,inscribed);
            check(BlockWorkRules.authorized(true,false,true,true,roleBlocked,true)==(!paladin || inscribed));
            check(!BlockWorkRules.authorized(false,false,true,true,roleBlocked,true));
            check(!BlockWorkRules.authorized(true,true,true,true,roleBlocked,true));
            check(!BlockWorkRules.authorized(true,false,false,true,roleBlocked,true));
            check(!BlockWorkRules.authorized(true,false,true,false,roleBlocked,true));
        }
        System.out.println("Passed "+checks+" temporary-Warp, non-journal guide and inscription-role checks.");
    }
    public static void main(String[] args){run();}
}
