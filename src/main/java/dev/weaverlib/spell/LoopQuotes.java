package dev.weaverlib.spell;

import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPartKind;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPart;

/** Reconstruct cost-bearing ancestors for quotations without executing their modifiers twice. */
final class LoopQuotes {
    record Scope(List<SpellNode> ancestors,double multiplier) {}
    private LoopQuotes() {}
    static Scope capture(SpellNode root,ResourceKey<SpellPart> marker,HolderLookup.Provider registries) {
        var path=ChannelRules.ancestors(root,n->n.part().equals(marker),SpellNode::children,
            n->Spells.part(registries,n.part()).filter(p->p.kind()==SpellPartKind.MODIFIER && p.visMultiplier()!=1).isPresent());
        return new Scope(path==null?List.of():path,multiplier(root,registries));
    }
    static Spell quotation(List<SpellNode> continuation,Scope scope) {
        var nodes=continuation;
        for(int i=scope.ancestors().size()-1;i>=0;i--)nodes=List.of(scope.ancestors().get(i).withChildren(nodes));
        return Spell.empty().withRoot(SpellNode.of(Spell.ORIGIN).withChildren(nodes));
    }
    static float price(float quote,Spell spell,Scope scope,HolderLookup.Provider registries) {
        return (float)ChannelRules.inheritedPrice(quote,scope.multiplier(),multiplier(spell.root(),registries));
    }
    private static double multiplier(SpellNode root,HolderLookup.Provider registries) {
        double[] value={1};root.forEach(n->value[0]*=Spells.part(registries,n.part()).map(SpellPart::visMultiplier).orElse(1F));return value[0];
    }
}
