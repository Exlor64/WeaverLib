package dev.weaverlib.client;

import dev.weaverlib.angel.AngelAction;
import dev.weaverlib.angel.Angels;
import dev.weaverlib.angel.AngelSpellRules;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

final class AngelWheel extends Screen {
    private static final String[] NAMES = {"Sanctus", "Pyra", "Nemesis"};
    private static final String[] MEANINGS = {"Divinity", "Inferno", "Retribution"};
    private final int[] sequence = new int[3];
    private int count;

    private final java.util.function.BooleanSupplier held;
    private final boolean toggleMode;
    private final boolean grimoireMode;
    private final java.util.Set<Integer> pressed=new java.util.HashSet<>();
    AngelWheel(java.util.function.BooleanSupplier held) {this(held,false,false);}
    AngelWheel(java.util.function.BooleanSupplier held,boolean toggleMode,boolean grimoireMode) {
        super(Component.translatable("weaverlib.angel.wheel"));this.held=held;this.toggleMode=toggleMode;this.grimoireMode=grimoireMode;
    }
    boolean toggleMode(){return toggleMode;}
    private int rank(){return grimoireMode?3:minecraft.player==null?0:Angels.view(minecraft.player).rank();}
    @Override public void tick(){if(!toggleMode && !held.getAsBoolean())onClose();}
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        int part=minecraft.options.keyUp.matches(key,scan)?0:minecraft.options.keyLeft.matches(key,scan)?1:minecraft.options.keyRight.matches(key,scan)?2:-1;
        if(part>=0){if(pressed.add(key))select(part);return true;}
        return super.keyPressed(key,scan,modifiers);
    }
    @Override public boolean keyReleased(int key,int scan,int modifiers){pressed.remove(key);return super.keyReleased(key,scan,modifiers);}
    private void select(int part){
        if(minecraft.player==null || part<0 || part>=rank() || count>=3)return;
        sequence[count++]=part;
        if(count==3){PacketDistributor.sendToServer(new AngelAction(AngelAction.INVOKE,sequence[0]*9+sequence[1]*3+sequence[2]));onClose();}
    }

    @Override protected void init(){
        pressed.clear();
        for(var binding:java.util.List.of(minecraft.options.keyUp,minecraft.options.keyLeft,minecraft.options.keyRight)){
            var key=binding.getKey();if(key.getType()==com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM && key.getValue()>=0
                && com.mojang.blaze3d.platform.InputConstants.isKeyDown(minecraft.getWindow().getWindow(),key.getValue()))pressed.add(key.getValue());
        }
    }
    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int sector(double mouseX, double mouseY) {
        double x = mouseX - width / 2.0;
        double y = mouseY - height / 2.0;
        if (x * x + y * y < 24 * 24 || x * x + y * y > 86 * 86) return -1;
        double angle = Math.atan2(y, x) + Math.PI * 5 / 6;
        if (angle < 0) angle += Math.TAU;
        int sector=Math.min(2,(int)(angle/(Math.TAU/3)));return sector==1?2:sector==2?1:0;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        int part = sector(x, y);
        if (button != 0 || part < 0 || minecraft.player == null || part >= rank()) {
            return super.mouseClicked(x, y, button);
        }
        select(part);
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        graphics.drawCenteredString(font,Component.translatable("weaverlib.angel.wheel_controls",
            minecraft.options.keyUp.getTranslatedKeyMessage(),minecraft.options.keyLeft.getTranslatedKeyMessage(),minecraft.options.keyRight.getTranslatedKeyMessage()),width/2,height/2-116,0xFFFFE2A0);
        int cx = width / 2;
        int cy = height / 2;
        int hover = sector(mouseX, mouseY);
        int rank = rank();
        var buffer = graphics.bufferSource().getBuffer(RenderType.gui());
        var matrix = graphics.pose().last().pose();
        for (int sector = 0; sector < 3; sector++) {
            int part=sector==1?2:sector==2?1:0;
            int color = part >= rank ? 0xDE292631 : part == hover ? 0xF29B672A : 0xED352B29;
            for (int segment = 0; segment < 24; segment++) {
                double a = -Math.PI * 5 / 6 + sector * Math.TAU / 3 + (segment + .09) * Math.TAU / 72;
                double b = -Math.PI * 5 / 6 + sector * Math.TAU / 3 + (segment + .91) * Math.TAU / 72;
                buffer.addVertex(matrix, cx + (float) Math.cos(a) * 24, cy + (float) Math.sin(a) * 24, 0).setColor(color);
                buffer.addVertex(matrix, cx + (float) Math.cos(a) * 86, cy + (float) Math.sin(a) * 86, 0).setColor(color);
                buffer.addVertex(matrix, cx + (float) Math.cos(b) * 86, cy + (float) Math.sin(b) * 86, 0).setColor(color);
                buffer.addVertex(matrix, cx + (float) Math.cos(b) * 24, cy + (float) Math.sin(b) * 24, 0).setColor(color);
            }
        }
        graphics.flush();
        for (int part = 0; part < 3; part++) {
            double angle = part==0?-Math.PI/2:part==1?Math.PI*5/6:Math.PI/6;
            int x = cx + (int) (Math.cos(angle) * 55);
            int y = cy + (int) (Math.sin(angle) * 55);
            int color = part < rank ? 0xFFFFE2A0 : 0xFF77717C;
            rune(graphics, part, x, y - 6, 1, color);
            graphics.drawCenteredString(font, NAMES[part], x, y + 8, color);
            if (part == hover) {
                graphics.drawCenteredString(font, MEANINGS[part], cx, cy + 102, color);
            }
        }
        if (count == 2 && hover >= 0 && hover < rank) {
            int code = sequence[0] * 9 + sequence[1] * 3 + hover;
            int spell = AngelSpellRules.spell(code, rank);
            if (spell >= 0) {
                boolean recording=dev.weaverlib.angel.DivineScroll.blankHeld(minecraft.player);
                // The Grimoire grants the complete spell list, but only at its unmastered base strength.
                int spellLevel=grimoireMode?1
                    :dev.weaverlib.angel.AngelSpellProgression.level(minecraft.player,spell);
                var spellName=Component.translatable(AngelSpellRules.key(spell));
                if(!grimoireMode && spellLevel==dev.weaverlib.angel.AngelSpellProgression.MAX_LEVEL)
                    spellName=spellName.withStyle(net.minecraft.ChatFormatting.GOLD);
                double base=recording && spell==AngelSpellRules.BOON?Angels.view(minecraft.player).energy()/100.0:AngelSpellRules.cost(spell);
                double cost=base*(grimoireMode?dev.weaverlib.angel.AngelicCastingRules.multiplier(false)
                    :dev.weaverlib.angel.AngelicCasting.power(minecraft.player))
                    *(recording?1.5:dev.weaverlib.angel.AngelSpellProgression.graceCostMultiplier(spellLevel));
                var preview = Component.translatable(recording?"weaverlib.angel.scroll_preview":spell == AngelSpellRules.BOON ? Angels.view(minecraft.player).active()?"weaverlib.angel.spell_preview_all":"weaverlib.angel.spell_preview_sacrifice" : spell == AngelSpellRules.FORGE ? "weaverlib.angel.spell_preview_item" : "weaverlib.angel.spell_preview",
                    spellName,String.format(java.util.Locale.ROOT,"%.2f",dev.weaverlib.angel.AngelItems.cost(minecraft.player,cost)));
                graphics.drawCenteredString(font, preview, cx, cy + 118, 0xFFFFE2A0);
                if(!Angels.view(minecraft.player).active())graphics.drawCenteredString(font,
                    Component.translatable("weaverlib.angel.human_spell_hint"),cx,cy+131,0xFFBDAF91);
            }
        }
        for (int i = 0; i < 3; i++) {
            int x = cx - 22 + i * 22;
            if (i < count) rune(graphics, sequence[i], x, cy, .6F, 0xFFFFE2A0);
            else graphics.fill(x - 2, cy - 2, x + 2, cy + 2, 0x80665C57);
        }
    }

    static void rune(GuiGraphics graphics, int rune, int x, int y, float scale, int color) {
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(scale, scale, 1);
        if (rune == 0) {
            line(graphics, -8, 4, 0, -9, color);
            line(graphics, 0, -9, 8, 4, color);
            line(graphics, -8, 4, 8, 4, color);
            line(graphics, 0, -3, 0, 10, color);
            line(graphics, -4, 8, 4, 8, color);
        } else if (rune == 1) {
            line(graphics, -7, 8, -4, -2, color);
            line(graphics, -4, -2, 0, 2, color);
            line(graphics, 0, 2, 2, -10, color);
            line(graphics, 2, -10, 8, 7, color);
            line(graphics, 8, 7, -7, 8, color);
        } else {
            line(graphics, -8, -7, 8, 7, color);
            line(graphics, 8, -7, -8, 7, color);
            line(graphics, 0, -10, 0, 10, color);
            line(graphics, -4, -10, 4, -10, color);
        }
        pose.popPose();
    }

    private static void line(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color) {
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(x1, y1, 0);
        pose.mulPose(com.mojang.math.Axis.ZP.rotation((float) Math.atan2(y2 - y1, x2 - x1)));
        graphics.fill(0, 0, (int) Math.ceil(Math.hypot(x2 - x1, y2 - y1)), 1, color);
        pose.popPose();
    }
}
