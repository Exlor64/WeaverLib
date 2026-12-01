import dev.weaverlib.AccessRules;
import dev.weaverlib.angel.AngelRitualRules;
import java.util.Set;

/** Exact role tags, delayed Weaver/native spell separation, fluid contact and committed-death eligibility. */
public final class PaladinRitualRulesTest {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Paladin/ritual check "+checks);}
    public static void run() {
        check(AccessRules.paladin(Set.of("paladin")));
        check(AccessRules.paladin(Set.of("paladin","angel_aligned")));
        for(String tag:new String[]{"Paladin","paladins","paladin_lord","angel_aligned"})check(!AccessRules.paladin(Set.of(tag)));
        check(!AccessRules.paladin(Set.of()));
        check(AccessRules.blocksNode(true,true,false,"thaumaturge")); // Delayed rune/incantation continuation.
        check(!AccessRules.blocksNode(true,false,true,"thaumaturge")); // Any holder may activate a stored inscription.
        check(AccessRules.blocksNode(true,false,false,"weaverlib")); // Native focus using a Weaver part.
        check(!AccessRules.blocksNode(true,false,false,"thaumaturge")); // Other Thaumaturge casting remains available.
        check(!AccessRules.blocksNode(false,true,true,"weaverlib"));
        check(AngelRitualRules.eligible(25,false,false,true,true));
        check(AngelRitualRules.eligible(150,false,false,true,true));
        check(!AngelRitualRules.eligible(24,false,false,true,true));
        check(!AngelRitualRules.eligible(25,true,false,true,true));
        check(!AngelRitualRules.eligible(25,false,true,true,true)); // No reserve-farming repeat ritual.
        check(!AngelRitualRules.eligible(25,false,false,false,true));
        check(!AngelRitualRules.eligible(25,false,false,true,false));
        check(AngelRitualRules.confirmed(true,true,true,false,false));
        check(!AngelRitualRules.confirmed(false,true,true,false,false)); // End-return clone.
        check(!AngelRitualRules.confirmed(true,false,true,false,false)); // Ordinary death.
        check(!AngelRitualRules.confirmed(true,true,false,false,false)); // Canceled death / living original.
        check(!AngelRitualRules.confirmed(true,true,true,true,false));
        check(!AngelRitualRules.confirmed(true,true,true,false,true));
        check(AngelRitualRules.touchesSurface(.2,2,0,1));
        check(AngelRitualRules.touchesSurface(.2,2,0,.5)); // Flowing gold's lower surface.
        check(!AngelRitualRules.touchesSurface(.5,2,0,.5)); // Standing at, rather than in, the surface.
        check(!AngelRitualRules.touchesSurface(.6,2,0,.5));
        check(!AngelRitualRules.touchesSurface(-2,-.1,0,1));
        check(!AngelRitualRules.touchesSurface(1,0,0,1));
        check(!AngelRitualRules.touchesSurface(0,2,0,0));
        check(!AngelRitualRules.touchesSurface(Double.NaN,2,0,1));
        System.out.println("Passed "+checks+" paladin role, spell-origin and awakening ritual checks.");
    }
}
