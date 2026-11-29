import dev.weaverlib.angel.RadiantRules;
import java.util.Random;

/** Aura conservation under uneven/full recipients, wing timing and the specified armor exchange. */
public final class RadiantRulesTest {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Radiant check "+checks);}
    public static void run(){
        for(double reserve:new double[]{Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY,-1,0,299.999999}) {
            check(RadiantRules.boonCost(reserve)<0 && RadiantRules.boonTicks(reserve)==0);
        }
        for(double reserve:new double[]{300,300.25,400,524.999,525}) {
            double cost=RadiantRules.boonCost(reserve);
            check(cost==reserve);
            check(dev.weaverlib.angel.AngelEnergy.afterPayment(reserve,cost)==0);
            check(RadiantRules.boonTicks(reserve)>0);
        }
        check(RadiantRules.boonTicks(300)==1200 && RadiantRules.boonTicks(525)==2100);
        check(RadiantRules.curseSun(true,false,6000,true,false)); // Clear midday in the open.
        check(!RadiantRules.curseSun(true,false,6000,false,false)); // Shelter.
        check(!RadiantRules.curseSun(true,false,18000,true,false)); // Night.
        check(!RadiantRules.curseSun(true,false,6000,true,true)); // Overcast.
        check(!RadiantRules.curseSun(false,false,6000,true,false)); // No sun.
        check(!RadiantRules.curseSun(true,true,6000,true,false)); // Fixed-time dimension.
        check(RadiantRules.curseSun(true,false,11999,true,false));
        check(!RadiantRules.curseSun(true,false,12000,true,false));
        check(RadiantRules.curseSun(true,false,24000,true,false));
        check(RadiantRules.smiteReply(true,10,true,false,false));
        check(!RadiantRules.smiteReply(true,10,true,false,true)); // Counter-smites cannot loop.
        check(!RadiantRules.smiteReply(true,10,true,true,false)); // No self punishment.
        check(!RadiantRules.smiteReply(true,10,false,false,false)); // Environmental damage.
        check(!RadiantRules.smiteReply(false,10,true,false,false)); // Expired buff.
        for(double hit:new double[]{0,-1,Double.NaN,Double.POSITIVE_INFINITY})
            check(!RadiantRules.smiteReply(true,hit,true,false,false));
        var random=new Random(3107);
        for(int trial=0;trial<10000;trial++) {
            double amount=random.nextDouble()*10000,total=0,moved=0;
            double[] room=new double[random.nextInt(20)];
            for(int i=0;i<room.length;i++){room[i]=random.nextBoolean()?0:random.nextDouble()*2000;total+=room[i];}
            double[] plan=RadiantRules.distribution(amount,room);
            for(int i=0;i<room.length;i++){check(plan[i]>=0 && plan[i]<=room[i]+1e-8);moved+=plan[i];}
            check(Math.abs(moved-Math.min(amount,total))<1e-7);
        }
        for(double bad:new double[]{Double.NaN,Double.POSITIVE_INFINITY,-1,0}) {
            check(RadiantRules.armorCost(bad)==0);
            check(RadiantRules.distribution(bad,new double[]{10})[0]==0);
        }
        for(int damage=1;damage<1000;damage++)check(RadiantRules.armorCost(damage)==6*(damage*.5));
        check(RadiantRules.wingScale(0)==1 && RadiantRules.wingScale(400)==1);
        check(RadiantRules.wingScale(392)==2 && RadiantRules.wingScale(8)==2);
        for(int left=0;left<=400;left++)check(RadiantRules.wingScale(left)>=1 && RadiantRules.wingScale(left)<=2);
        check(RadiantRules.SOLAR_TICKS==3*20);
        System.out.println("Passed "+checks+" boon, curse, retributive smite, aura and armor checks.");
    }
}
