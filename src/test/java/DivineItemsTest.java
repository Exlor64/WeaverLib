import dev.weaverlib.angel.AngelEnergy;
import dev.weaverlib.angel.AngelPayment;
import dev.weaverlib.angel.AngelSpellRules;
import dev.weaverlib.angel.DivineItemRules;
import java.util.List;

/** Item accounting regression scenarios without a Minecraft bootstrap. */
public final class DivineItemsTest {
    private static int checks;
    private static void check(boolean b){checks++;if(!b)throw new AssertionError("Divine item check "+checks);}
    private static void close(double a,double b){check(Math.abs(a-b)<1e-5);}
    private static final class Cell implements AngelPayment.Store {
        double available,staged;int commits;Cell(double value){available=value;}
        public double available(){return available;}
        public boolean stage(double value){staged=value;return value<=available;}
        public void commit(){available-=staged;commits++;}
    }
    public static void run(){
        for(int rank=1;rank<=3;rank++){
            double capacity=AngelEnergy.capacity(rank),regen=AngelEnergy.sunlightPerSecond(rank);
            close(DivineItemRules.amuletCapacity(capacity),capacity*2);
            close(DivineItemRules.regeneration(regen,true,true,true),regen*2);
            close(DivineItemRules.regeneration(regen,true,false,true),regen*.5);
            close(DivineItemRules.regeneration(regen,false,false,true),regen*.25);
            close(DivineItemRules.regeneration(regen,true,false,false),0);
            for(boolean halo:new boolean[]{false,true})for(int cost=0;cost<=1000;cost++){
                double price=DivineItemRules.graceCost(cost,halo);
                close(price,cost*(halo?.75:1));
                close(DivineItemRules.graceCost(DivineItemRules.scrollCost(cost),halo),price*1.5);
            }
        }
        // Each item spends the same 300 sunny seconds even across many pickup/place/reload segments.
        int sun=0;for(int i=0;i<600;i++){int before=sun;sun=DivineItemRules.charge(sun,20,i%2==0);if(i%2!=0)check(before==sun);if(i<598)check(sun<DivineItemRules.SUN_TICKS);}
        check(sun==6000);check(DivineItemRules.stage(sun)==4);
        check(DivineItemRules.charge(5999,20,true)==6000);
        check(DivineItemRules.charge(4000,1000,false)==4000);
        check(DivineItemRules.charge(Integer.MAX_VALUE,Integer.MAX_VALUE,true)==6000);
        close(DivineItemRules.amuletCapacity(Double.NaN),0);
        // Personal Grace -> amulet -> Ember, without charging any reserve on a failed plan.
        var amulet=new Cell(500);var ember=new Cell(250);
        check(AngelPayment.spend(2,DivineItemRules.graceCost(16,true),100,List.of(amulet,ember),true)<0);
        close(amulet.available,500);close(ember.available,250);check(amulet.commits==0 && ember.commits==0);
        double left=AngelPayment.spend(2,DivineItemRules.graceCost(12,true),100,List.of(amulet,ember),true);
        close(left,0);close(amulet.available,0);close(ember.available,50);
        amulet=new Cell(500);ember=new Cell(250);
        close(AngelPayment.spend(2,7,100,List.of(amulet,ember),false),0);close(amulet.available,500);close(ember.available,250);
        for(int spell=0;spell<=AngelSpellRules.RETRIBUTIVE_SMITE;spell++){
            boolean rank2=spell<=AngelSpellRules.FORGE;
            check(DivineItemRules.validScroll(spell,3,1,525,Math.max(1,AngelSpellRules.cost(spell))));
            check(DivineItemRules.validScroll(spell,2,.75,300,Math.max(1,AngelSpellRules.cost(spell)))==rank2);
            check(!DivineItemRules.validScroll(spell,1,1,150,500));
            check(!DivineItemRules.validScroll(spell,3,Double.NaN,525,500));
        }
        check(!DivineItemRules.validScroll(24,3,1,525,100));
        check(!DivineItemRules.validScroll(0,3,1,Double.POSITIVE_INFINITY,100));
        for(float base:new float[]{0,.15F,1,5,25,1000}){
            close(DivineItemRules.runeCost(base),base*4.05);
            close(base*DivineItemRules.inscriptionMultiplier(false),base*1.5*1.35);
            close(base*DivineItemRules.inscriptionMultiplier(true),base*1.2*1.35);
        }
        for(int base=1;base<=2000;base++){
            check(DivineItemRules.inscriptionCost(base,false)==(base*2025+999)/1000);
            check(DivineItemRules.inscriptionCost(base,true)==(base*162+99)/100);
            check(DivineItemRules.soulCost(0,base)==(base*135+99)/100);
        }
        check(DivineItemRules.soulCost(0,0)==0);check(DivineItemRules.soulCost(0,-20)==0);check(DivineItemRules.soulCost(0,Integer.MAX_VALUE)==Integer.MAX_VALUE);
        close(DivineItemRules.graceCost(DivineItemRules.scrollCost(100*.75),true),84.375);
        System.out.println("Passed "+checks+" divine item, sunlight, halo, prepaid scroll and reserve-payment checks.");
    }
    public static void main(String[] args){run();}
}
