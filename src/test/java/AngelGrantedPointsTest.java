import dev.weaverlib.angel.AngelLevels;
import dev.weaverlib.angel.AngelRitualRules;

public final class AngelGrantedPointsTest {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Granted point check "+checks);}
    public static void run() {
        check(AngelLevels.points(0,0,25)==25);
        check(AngelLevels.points(24,0,1)==25);
        check(AngelLevels.points(70,2,3)==75);
        check(AngelLevels.points(140,5,5)==150);
        check(AngelLevels.rankAt(AngelLevels.points(20,4,50))==1);
        check(AngelLevels.rankAt(AngelLevels.points(20,4,51))==2);
        check(AngelLevels.rankAt(AngelLevels.points(20,4,126))==3);
        check(AngelLevels.points(Integer.MAX_VALUE,Integer.MAX_VALUE,Integer.MAX_VALUE)==Integer.MAX_VALUE);
        check(AngelLevels.points(-1,-1,-1)==0);
        int credited=0;
        for(int i=1;i<=200;i++) {
            credited=AngelLevels.points(credited,1);
            check(credited==i);
            check(AngelLevels.points(25,4,credited)==29+i);
        }
        check(AngelLevels.points(Integer.MAX_VALUE-5,10)==Integer.MAX_VALUE);
        check(AngelLevels.points(Integer.MAX_VALUE,1)==Integer.MAX_VALUE);
        int eligible=AngelLevels.points(0,0,25);
        check(AngelRitualRules.eligible(eligible,false,false,true,true));
        check(!AngelRitualRules.eligible(eligible,true,false,true,true));
        check(!AngelRitualRules.eligible(eligible,false,false,false,true));
        check(!AngelRitualRules.eligible(eligible,false,false,true,false));
        check(!AngelRitualRules.eligible(eligible,false,true,true,true));
        check(!AngelRitualRules.eligible(AngelLevels.points(0,0,24),false,false,true,true));
        System.out.println("Passed "+checks+" granted-point totals, thresholds, saturation and ritual eligibility checks.");
    }
    public static void main(String[] args){run();}
}
