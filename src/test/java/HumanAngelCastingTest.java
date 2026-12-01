import dev.weaverlib.angel.AngelicCastingRules;
import dev.weaverlib.angel.AngelSpellRules;
import dev.weaverlib.angel.AngelPayment;
import dev.weaverlib.angel.OathOfferBook;
import java.util.List;
import java.util.UUID;

/** Human guise, exact fractional payments, utility lifetimes and delayed oath prices. */
public final class HumanAngelCastingTest {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Human angel check "+checks);}
    private static boolean equal(double a,double b){return Math.abs(a-b)<1E-8;}
    private static final class Cell implements AngelPayment.Store {
        double stored,staged;int commits;
        Cell(double value){stored=value;}
        public double available(){return stored;}
        public boolean stage(double value){staged=value;return value<=stored;}
        public void commit(){stored-=staged;commits++;}
    }
    public static void run() {
        check(AngelicCastingRules.allowed(1,true,false,false));
        check(AngelicCastingRules.allowed(3,true,false,false));
        check(!AngelicCastingRules.allowed(0,true,false,false));
        check(!AngelicCastingRules.allowed(3,false,false,false));
        check(!AngelicCastingRules.allowed(3,true,true,false));
        check(!AngelicCastingRules.allowed(3,true,false,true));
        for(int spell=0;spell<=AngelSpellRules.RETRIBUTIVE_SMITE;spell++) {
            double base=AngelSpellRules.cost(spell),human=AngelicCastingRules.scaled(base,AngelicCastingRules.multiplier(false));
            check(equal(human,base*.75));
            check(equal(AngelicCastingRules.scaled(base,AngelicCastingRules.multiplier(true)),base));
            if(spell==AngelSpellRules.BOON)continue;
            // An empty personal reserve can pay the discounted invocation entirely from Ember.
            var cell=new Cell(human*100);
            check(equal(AngelPayment.spend(0,human,100,List.of(cell),false),0));
            check(equal(cell.stored,human*100) && cell.commits==0);
            check(equal(AngelPayment.spend(0,human,100,List.of(cell),true),0));
            check(equal(cell.stored,0) && cell.commits==1);
            // Failed fuel payment leaves inventory unchanged.
            cell=new Cell(human*100-.01);
            check(AngelPayment.spend(0,human,100,List.of(cell),true)<0);
            check(cell.commits==0 && equal(cell.stored,human*100-.01));
        }
        // Boon deliberately bypasses ordinary Ember payment and retains a personal-reserve minimum.
        check(AngelicCastingRules.boonCost(0,false)<0);
        check(AngelicCastingRules.boonCost(224.99,false)<0);
        check(equal(AngelicCastingRules.boonCost(225,false),168.75));
        check(equal(AngelicCastingRules.boonCost(300,false),225));
        check(equal(AngelicCastingRules.boonCost(525,false),393.75));
        check(AngelicCastingRules.boonCost(299.99,true)<0);
        check(equal(AngelicCastingRules.boonCost(300,true),300));
        check(AngelicCastingRules.boonTicks(300,false)==900);
        check(AngelicCastingRules.boonTicks(300,true)==1200);
        check(AngelicCastingRules.boonTicks(225,false)==675);
        check(AngelicCastingRules.boonCost(Double.NaN,false)<0);
        check(AngelicCastingRules.boonCost(Double.POSITIVE_INFINITY,false)<0);
        check(equal(AngelicCastingRules.armoredDamage(10,.75),6.25));
        check(equal(AngelicCastingRules.armoredDamage(10,1),5));
        for(int duration:new int[]{200,600,1200}) {
            check(AngelicCastingRules.ticks(duration,.75)==duration*3/4);
            check(AngelicCastingRules.ticks(duration,1)==duration);
        }
        var offers=new OathOfferBook();var lord=UUID.randomUUID();var paladin=UUID.randomUUID();
        var token=offers.offer(lord,paladin,100,.75);
        var offer=offers.claim(token,paladin,549);
        check(offer!=null && equal(offer.power(),.75) && offer.until()==550);
        check(equal(40*offer.power(),30)); // Payment is still 30 after changing form before acceptance.
        check(offers.claim(token,paladin,550)==null);
        token=offers.offer(lord,paladin,100,.75);
        check(offers.claim(token,paladin,551)==null);
        System.out.println("Passed "+checks+" human angel casting, Ember payment and delayed-price checks.");
    }
}
