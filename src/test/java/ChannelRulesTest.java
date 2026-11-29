import dev.weaverlib.spell.ChannelRules;
import java.util.List;

public final class ChannelRulesTest {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Channel check "+checks);}
    private static void close(double actual,double expected){check(Math.abs(actual-expected)<.00001);}
    private record Node(String name,boolean discount,List<Node> children) {
        Node(String name,boolean discount,Node...children){this(name,discount,List.of(children));}
    }
    public static void run() {
        check(ChannelRules.ticks(Integer.MIN_VALUE)==20);
        check(ChannelRules.ticks(Integer.MAX_VALUE)==200);
        for(int seconds=1;seconds<=10;seconds++) {
            int end=ChannelRules.ticks(seconds);check(end==seconds*20);
            for(int nativeInterval=4;nativeInterval<=12;nativeInterval++) {
                int interval=ChannelRules.interval(nativeInterval),pulses=0;double spent=0,power=0;
                for(int tick=interval;tick<=end;tick+=interval) {
                    pulses++;spent+=ChannelRules.share(interval);power+=ChannelRules.channelPower(interval);
                }
                check(pulses==end/interval);
                close(spent,(end-end%interval)/20.0);
                close(power,spent*1.2);
                check(spent<=seconds+.00001 && spent>seconds-.6);
            }
        }
        check(ChannelRules.interval(0)==4 && ChannelRules.interval(1000)==12);
        check(ChannelRules.cooldown(14)==14 && ChannelRules.cooldown(80)==80);
        check(ChannelRules.cooldown(0)==1 && ChannelRules.cooldown(-5)==1);
        close(ChannelRules.charge(20,80),.25);check(ChannelRules.chargedReady(20,80));
        check(!ChannelRules.chargedReady(20,81));
        close(ChannelRules.chargedPower(20,80),.75);close(ChannelRules.chargedCost(20,80),.625);
        close(ChannelRules.chargedPower(200,40),1.5);close(ChannelRules.chargedCost(200,40),1);
        close(ChannelRules.charge(20,0),1);

        var marker=new Node("eternal",false,new Node("effect",false));
        var inside=new Node("efficient-inner",true,marker);
        var outer=new Node("efficient-outer",true,new Node("delivery",false,inside));
        var root=new Node("origin",false,new Node("unrelated",true),outer);
        var path=ChannelRules.ancestors(root,n->n.name().equals("eternal"),Node::children,Node::discount);
        check(path.equals(List.of(outer,inside)));
        check(ChannelRules.ancestors(root,n->n.name().equals("absent"),Node::children,Node::discount)==null);
        check(ChannelRules.ancestors(marker,n->n.name().equals("eternal"),Node::children,Node::discount).isEmpty());
        close(ChannelRules.inheritedPrice(3.2,.7,.7)*3,9.6); // Already discounted quote is not discounted a second time.
        close(ChannelRules.inheritedPrice(3.2,.7,1)*3,6.72);
        close(ChannelRules.inheritedPrice(2.24,.7,.7)*3,6.72); // Equal quoted context inside/outside Eternal.
        close(ChannelRules.inheritedPrice(2.24,.49,.7),1.568); // A global sibling multiplier is retained once.
        close(ChannelRules.inheritedPrice(0,0,0),0);
        check(Double.isNaN(ChannelRules.inheritedPrice(1,1,0)));
        check(Double.isNaN(ChannelRules.inheritedPrice(-1,1,1)));
        check(Double.isNaN(ChannelRules.inheritedPrice(1,Double.NaN,1)));
        check(Double.isNaN(ChannelRules.inheritedPrice(1,1,Double.POSITIVE_INFINITY)));
        System.out.println("Passed "+checks+" timed-channel, charge, cooldown and inherited-price checks.");
    }
    public static void main(String[] args){run();}
}
