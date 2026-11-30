import dev.weaverlib.spell.WarpComponentRules;

public final class WarpComponentRulesTest {
    private static int checks;
    private static void check(boolean value){checks++;if(!value)throw new AssertionError("Warp component check "+checks);}
    public static void run() {
        var unlocked=java.util.List.of("mark","recall");
        for(int normal=-1;normal<=10;normal++) {
            check(WarpComponentRules.qualifiesForUnlock("mark",normal)==(normal>=5));
            check(WarpComponentRules.qualifiesForUnlock("recall",normal)==(normal>=5));
            check(WarpComponentRules.qualifiesForUnlock("accelerate",normal)==(normal>=8));
        }
        check(WarpComponentRules.available("mark",unlocked,false));
        check(WarpComponentRules.available("recall",unlocked,false));
        check(!WarpComponentRules.available("accelerate",unlocked,false));
        check(WarpComponentRules.available("accelerate",unlocked,true));
        check(WarpComponentRules.available("heal",unlocked,false));
        check(WarpComponentRules.duration(10,1)==200);
        check(WarpComponentRules.duration(30,4)==2400);
        check(WarpComponentRules.duration(Integer.MAX_VALUE,Float.MAX_VALUE)==2400);
        check(WarpComponentRules.duration(10,Float.NaN)==0);
        check(WarpComponentRules.duration(10,-1)==0);
        check(WarpComponentRules.extraRate(2,1)==1);
        check(WarpComponentRules.extraRate(8,100)==15);
        check(WarpComponentRules.extraRate(8,Float.POSITIVE_INFINITY)==0);
        check(WarpComponentRules.randomExtras(1,0)==0);
        check(WarpComponentRules.randomExtras(1,3)==3/4096.0);
        check(WarpComponentRules.randomExtras(15,Integer.MAX_VALUE)==15);
        for(double rate:new double[]{.1,.25,.5,1,2,7,15}) {
            var credit=new WarpComponentRules.Credit();int sum=0;
            for(int tick=0;tick<1000;tick++){int work=credit.step(rate,64);check(work>=0 && work<=15);sum+=work;}
            check(Math.abs(sum-rate*1000)<=1);
        }
        var starved=new WarpComponentRules.Credit();
        for(int tick=0;tick<10000;tick++)check(starved.step(15,0)==0);
        check(starved.step(15,64)==15);
        check(WarpComponentRules.validMark(1,64,-1,180,-90));
        check(WarpComponentRules.validMark(1,1000,-1,0,0));
        check(!WarpComponentRules.validMark(1,20000001,-1,0,0));
        check(!WarpComponentRules.validMark(Double.NaN,64,0,0,0));
        check(!WarpComponentRules.validMark(30000001,64,0,0,0));
        check(!WarpComponentRules.validMark(0,64,0,Float.NaN,0));
        System.out.println("Passed "+checks+" Normal-Warp unlock, inscription exemption, temporal budget and mark validation checks.");
    }
    public static void main(String[] args){run();}
}
