package dev.weaverlib.client;

/** Resolves the angel shortcut before opening a screen releases vanilla key mappings. */
public final class AngelKeyInput {
    public enum Action { NONE, OPEN, RECAST }
    private AngelKeyInput() {}
    public static Action action(boolean ready,boolean held,boolean previouslyHeld,boolean crouching,
            boolean wheelOpen,boolean otherScreenOpen){
        if(!ready || !held || otherScreenOpen)return Action.NONE;
        if(crouching && (wheelOpen || !previouslyHeld))return Action.RECAST;
        if(!previouslyHeld && !wheelOpen)return Action.OPEN;
        return Action.NONE;
    }
}
