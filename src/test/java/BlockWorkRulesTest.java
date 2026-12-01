import dev.weaverlib.spell.BlockWorkRules;

/** Regression cases for the silent mining failure, queued progress and lifecycle cancellation. */
public final class BlockWorkRulesTest {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Block work check "+checks);}
    public static void run() {
        check(!BlockWorkRules.owns(false,false)); // A native focus must keep its original hotbar payment.
        check(BlockWorkRules.owns(true,false));
        check(BlockWorkRules.owns(false,true));
        check(BlockWorkRules.owns(true,true));
        check(BlockWorkRules.valid(1.5F,3));
        check(BlockWorkRules.valid(0,1));
        check(!BlockWorkRules.valid(-1,5));
        check(!BlockWorkRules.valid(Float.NaN,3));
        check(!BlockWorkRules.valid(1,Float.NaN));
        check(!BlockWorkRules.valid(1,0));
        check(!BlockWorkRules.valid(1,-1));
        var stone=new BlockWorkRules.Progress(BlockWorkRules.durability(1.5F),3,0);
        for(int tick=0;tick<4;tick++) {
            check(!stone.delayed());check(!stone.advance());check(stone.cracks()>=0 && stone.cracks()<=9);
        }
        check(stone.advance()); // A Power-3 stone hit finishes after five work ticks, without a wand check.
        var delayed=new BlockWorkRules.Progress(1,1,3);
        for(int tick=0;tick<3;tick++){check(delayed.delayed());check(delayed.cracks()==0);}
        check(!delayed.delayed() && delayed.advance());
        var instant=new BlockWorkRules.Progress(BlockWorkRules.durability(0),1,0);
        check(instant.cracks()==9 && instant.advance());
        for(float hardness:new float[]{.1F,.5F,1.5F,3,50,1000})for(int power=1;power<=5;power++) {
            var progress=new BlockWorkRules.Progress(BlockWorkRules.durability(hardness),power,0);
            int ticks=0;while(!progress.advance()){ticks++;check(progress.cracks()>=0 && progress.cracks()<=9);}
            check(ticks+1==(int)Math.ceil(BlockWorkRules.durability(hardness)/power));
            check(BlockWorkRules.delay(BlockWorkRules.durability(hardness),power,0)==0);
            check(BlockWorkRules.delay(BlockWorkRules.durability(hardness),power,3)>=0);
        }
        check(BlockWorkRules.authorized(true,false,true,true,false,true));
        for(int flag=0;flag<6;flag++) {
            boolean alive=flag!=0,spectator=flag==1,samePlayer=flag!=2,sameLevel=flag!=3,paladin=flag==4,unlocked=flag!=5;
            check(!BlockWorkRules.authorized(alive,spectator,samePlayer,sameLevel,paladin,unlocked));
        }
        System.out.println("Passed "+checks+" woven block-work ownership, mining progression and lifecycle checks.");
    }
}
