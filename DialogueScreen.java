package dev.souldialogue;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

/** Non-pausing visual-novel dialogue overlay. */
public class DialogueScreen extends Screen {
    private final List<int[]> choiceBounds = new ArrayList<>();
    private float renderScale = 1.0f;
    public DialogueScreen() { super(Text.literal("Soul Dialogue")); }
    @Override public boolean shouldPause() { return false; }

    private int color(String value, int fallback) {
        try { return 0xFF000000 | Integer.parseInt(value.replace("#", ""), 16); }
        catch (Exception e) { return fallback; }
    }
    private int sx(int p) { return width * p / 100; }
    private int sy(int p) { return height * p / 100; }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        choiceBounds.clear();
        DialogueData.CharacterData character = DialogueData.character();
        DialogueData.Node node = DialogueData.node();
        if (character == null || node == null) { close(); return; }
        float scale = Math.max(.5f, Math.min(2f, DialogueData.PROJECT.uiScale / 100f));
        renderScale = scale;
        ctx.getMatrices().push(); ctx.getMatrices().scale(scale, scale, 1);
        int sw=(int)(width/scale), sh=(int)(height/scale);
        drawWindow(ctx, node.dialogueWindow, sw, sh, null, node.text, 0xFFFFFFFF);
        drawWindow(ctx, node.speakerWindow, sw, sh, node.speaker, null, 0xFFFFFFFF);
        drawPortrait(ctx, node.portraitWindow, sw, sh, character);
        drawChoices(ctx, node.choicesWindow, sw, sh, node.choices, mouseX/scale, mouseY/scale);
        ctx.getMatrices().pop();
        ctx.drawTextWithShadow(textRenderer, Text.literal("Soul Dialogue  •  O: перезагрузить JSON  •  K: следующий персонаж  •  ESC: закрыть"), 6, 6, 0xFFB7A7C9);
    }

    private void drawWindow(DrawContext ctx, DialogueData.Window w, int sw, int sh,
                            String heading, String body, int ignored) {
        if (w == null || !w.visible) return;
        int x=sw*w.x/100, y=sh*w.y/100, ww=Math.max(30,sw*w.width/100), hh=Math.max(18,sh*w.height/100);
        panel(ctx,x,y,ww,hh,color(w.background,0xFF08060D),color(w.border,0xFFD94CFF),w.pixelBorder);
        int tx=x+w.padding, ty=y+w.padding;
        if (heading != null && !heading.isBlank()) {
            ctx.drawTextWithShadow(textRenderer, Text.literal(heading), tx, ty, color(w.textColor,0xFF77CFFF));
            ty += 13;
        }
        if (body != null && !body.isBlank()) wrap(ctx,body,tx,ty,Math.max(20,ww-w.padding*2),color(w.textColor,0xFF77CFFF));
    }

    private void drawPortrait(DrawContext ctx, DialogueData.Window w, int sw, int sh, DialogueData.CharacterData c) {
        if (w == null || !w.visible) return;
        int x=sw*w.x/100,y=sh*w.y/100,ww=Math.max(24,sw*w.width/100),hh=Math.max(24,sh*w.height/100);
        panel(ctx,x,y,ww,hh,color(w.background,0xFF171020),color(w.border,0xFFD94CFF),w.pixelBorder);
        // Each character may point to a separate texture in assets/souldialogue/textures/portraits/.
        Identifier texture = Identifier.tryParse(c.portrait == null ? "" : c.portrait);
        if (texture != null && MinecraftClient.getInstance().getResourceManager().getResource(texture).isPresent()) {
            ctx.drawTexture(texture, x+3, y+3, 0.0f, 0.0f,
                    Math.max(1,ww-6), Math.max(1,hh-6), Math.max(1,ww-6), Math.max(1,hh-6));
        } else {
            int cx=x+ww/2, cy=y+hh/2;
            int r=Math.max(5,Math.min(ww,hh)/5);
            ctx.fill(cx-r,cy-r,cx+r,cy+r,color(w.textColor,0xFF77CFFF));
            String initial=c.name == null || c.name.isEmpty() ? "?" : c.name.substring(0,1);
            ctx.drawTextWithShadow(textRenderer,Text.literal(initial),cx-textRenderer.getWidth(initial)/2,cy-4,0xFF08060D);
        }
    }

    private void drawChoices(DrawContext ctx, DialogueData.Window w, int sw, int sh,
                             List<DialogueData.Choice> choices, double mouseX, double mouseY) {
        if (w == null || !w.visible || choices == null) return;
        int x=sw*w.x/100,y=sh*w.y/100,ww=Math.max(50,sw*w.width/100),hh=Math.max(20,sh*w.height/100);
        List<DialogueData.Choice> visible=choices.stream().filter(c -> c.visible).toList();
        if (visible.isEmpty()) return;
        int gap=5, each=Math.max(22,(hh-gap*(visible.size()-1))/visible.size());
        for (int i=0;i<visible.size();i++) {
            DialogueData.Choice choice=visible.get(i); int yy=y+i*(each+gap);
            int border=color(choice.color, color(w.border,0xFFD94CFF));
            panel(ctx,x,yy,ww,each,color(w.background,0xFF08060D),border,w.pixelBorder);
            int tw=textRenderer.getWidth(choice.text);
            ctx.drawTextWithShadow(textRenderer,Text.literal(choice.text),x+(ww-tw)/2,yy+(each-9)/2,
                    color(choice.color,0xFF75BFFF));
            choiceBounds.add(new int[]{x,yy,x+ww,yy+each});
        }
    }

    private void panel(DrawContext ctx,int x,int y,int w,int h,int fill,int edge,boolean pixel) {
        ctx.fill(x,y,x+w,y+h,edge); ctx.fill(x+2,y+2,x+w-2,y+h-2,fill);
        if(pixel) { ctx.fill(x+7,y+4,x+w-7,y+6,edge); ctx.fill(x+7,y+h-6,x+w-7,y+h-4,edge); }
    }
    private void wrap(DrawContext ctx,String value,int x,int y,int maxWidth,int color) {
        StringBuilder line=new StringBuilder(); int yy=y;
        for(String word:value.split(" ")) {
            String candidate=line.isEmpty()?word:line+" "+word;
            if(textRenderer.getWidth(candidate)>maxWidth && !line.isEmpty()) {
                ctx.drawTextWithShadow(textRenderer,Text.literal(line.toString()),x,yy,color); yy+=12; line.setLength(0);
            }
            if(!line.isEmpty()) line.append(' '); line.append(word);
        }
        if(!line.isEmpty()) ctx.drawTextWithShadow(textRenderer,Text.literal(line.toString()),x,yy,color);
    }

    @Override public boolean mouseClicked(double mouseX,double mouseY,int button) {
        if(button==0) {
            for(int i=0;i<choiceBounds.size();i++) {
                int[] b=choiceBounds.get(i);
                if(mouseX/renderScale>=b[0] && mouseX/renderScale<=b[2] && mouseY/renderScale>=b[1] && mouseY/renderScale<=b[3]) {
                    DialogueData.Node node=DialogueData.node();
                    List<DialogueData.Choice> visible=node.choices.stream().filter(c->c.visible).toList();
                    if(i<visible.size() && !visible.get(i).nextNode.isBlank()) DialogueData.go(visible.get(i).nextNode);
                    else close();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX,mouseY,button);
    }
    @Override public boolean keyPressed(int keyCode,int scanCode,int modifiers) {
        if(keyCode==256) { close(); return true; }
        if(keyCode==257 || keyCode==32) {
            DialogueData.Node node=DialogueData.node();
            if(node!=null && node.choices.isEmpty() && !node.nextNode.isBlank()) DialogueData.go(node.nextNode);
            return true;
        }
        return super.keyPressed(keyCode,scanCode,modifiers);
    }
}
