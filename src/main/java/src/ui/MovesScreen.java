package src.ui;

import java.awt.*;
import java.util.List;
import java.util.function.ToIntFunction;
import src.app.SurvivalRun;
import src.assets.FighterCatalog;
import src.assets.AssetStore;
import src.input.*;
import java.util.Map;
import static java.awt.event.KeyEvent.*;
import src.combat.*;
import static src.combat.FighterDef.*;
import static src.ui.Theme.*;

public final class MovesScreen extends Scene {
    private static final FighterDef[] ORDER={GOHAN,GOKU,VEGETA,PICCOLO,FRIEZA,CELL,BUU,KAME_SENNIN,NAPPA,ANDROID18,BEERUS};
    private static final MoveSet[] SETS=java.util.Arrays.stream(ORDER).map(MoveSet::of).toArray(MoveSet[]::new);

    private final transient Map<Integer,KeyMap> keys;
    private final MenuButton toggle;
    private final MenuButton[] roster=new MenuButton[FighterCatalog.PLAYABLE.size()];
    private FighterDef selected;
    private transient FighterInfo info;
    private boolean comparison;

    public MovesScreen(Map<Integer,KeyMap> keys,Runnable back) {
        super(back);
        this.keys=keys;
        for(int i=0;i<roster.length;i++) {
            var slot=FighterCatalog.ROSTER.get(i);
            int index=i;
            roster[i]=button(slot.name(),56,103+49*i,277,46,()->{
                focus(roster[index]);
                select(slot.fighter());
            });
        }
        toggle=button("F4 · So sánh",700,644,255,52,this::compare);
        button("Quay lại",970,644,255,52,back);
        bind(VK_F4);
        select(FighterCatalog.PLAYABLE.get(0));
    }

    public FighterDef selected() { return selected; }

    private void select(FighterDef fighter) {
        selected=fighter;
        info=FighterInfo.of(fighter);
        repaint();
    }

    private void compare() {
        comparison=!comparison;
        for(var b:roster) {
            b.setEnabled(!comparison);
            b.setVisible(!comparison);
        }
        toggle.setText(comparison?"F4 · Chi tiết":"F4 · So sánh");
        if(comparison) focus(toggle);
        else for(int i=0;i<roster.length;i++) if(FighterCatalog.PLAYABLE.get(i)==selected) focus(roster[i]);
        repaint();
    }

    @Override public void navigate(int key) {
        if(key==VK_F4) { compare(); return; }
        super.navigate(key);
        if(key==VK_UP || key==VK_DOWN || key==VK_LEFT || key==VK_RIGHT)
            for(int i=0;i<roster.length;i++) if(roster[i]==currentButton()) select(FighterCatalog.PLAYABLE.get(i));
    }

    private static String[] row(String label,ToIntFunction<MoveSet> value) {
        var cells=new String[SETS.length+1];
        cells[0]=label;
        for (int i=0;i<SETS.length;i++) cells[i+1]=""+value.applyAsInt(SETS[i]);
        return cells;
    }

    public static List<String[]> rows() {
        return List.of(
                row("Tốc độ đạn Ki",MoveSet::shotSpeed),
                row("Sát thương đạn Ki",MoveSet::shotDamage),
                row("Hồi đạn Ki (tick)",MoveSet::shotCooldown),
                row("Chiêu bắt đầu (tick)",MoveSet::beamStart),
                row("Chiêu kết thúc (tick)",MoveSet::beamEnd),
                row("Sát thương mỗi nhịp",MoveSet::beamDamage));
    }

    public static List<String> skills() {
        var lines=new java.util.ArrayList<String>();
        for(var id:ORDER) {
            var data=FighterInfo.of(id);
            lines.add(data.skill()+" — "+data.first());
            lines.add(data.ultimate()+" — "+data.second());
        }
        return lines;
    }

    public static String survivalRules() {
        return "Sinh tồn: thắng một vòng hồi "+SurvivalRun.HEAL+" máu. Máy phản xạ "+SurvivalRun.START_REACTION
                +" tick, mỗi vòng nhanh thêm "+SurvivalRun.STEP+", thấp nhất "+SurvivalRun.MIN_REACTION+".";
    }

    @Override protected void paintScene(Graphics2D g) {
        backdrop(g);
        if(!comparison) {
            heading(g,"Chiêu thức","↑ ↓   Chọn võ sĩ       Esc   Quay lại");
            g.setColor(PANEL);
            g.fillRoundRect(355,103,868,533,20,20);
            g.drawImage(AssetStore.image(FighterCatalog.avatar(selected)),379,122,126,126,null);
            text(g,selected.displayName(),528,153,32,GOLD);
            text(g,info.stats()+"    ·    "+info.damage(),528,188,22,PAPER);
            text(g,"Hệ số sát thương × "+info.multiplier()+"    ·    "+info.trait(),528,224,20,BLUE);
            var m=MoveSet.of(selected);
            text(g,"Đạn Ki   "+m.shotSpeed()+" px/tick    ·    Hồi "+m.shotCooldown()+" tick    ·    Bị đánh nhận "+selected.kiOnHit()+" Ki",380,280,20,MUTED);
            move(g,324,info.skill(),info.first(),InputFrame.Button.SKILL);
            move(g,419,info.ultimate(),info.second(),InputFrame.Button.BEAM);
            String tip="Mẹo    "+info.tip();
            text(g,tip,380,517,fit(g,tip,21,812),BLUE);
            text(g,"Điểm yếu    "+info.weakness(),380,555,21,ORANGE);
            text(g,"Sát thương cơ bản thay đổi theo thể lực và hiệu ứng.    "+Tuning.TICKS_PER_SECOND+" tick = 1 giây",380,606,18,MUTED);
            return;
        }
        heading(g,"Chiêu riêng","");
        text(g,SETS.length+" võ sĩ  ·  "+(2*SETS.length)+" chiêu  ·  Mọi chế độ",380,72,22,MUTED);
        int[] xs={195,325,397,469,541,613,685,757,852,950,1046,1150};
        String[] head={"Thông số","Gohan","Goku","Vegeta","Piccolo","Frieza","Cell","Buu","Kame Sennin","Nappa","Android 18","Beerus"};
        Color[] tone={PAPER,PAPER,BLUE,ORANGE,GOLD,PAPER,GOLD,PAPER,BLUE,GOLD,BLUE,GOLD};
        for (int c=0;c<head.length;c++) center(g,head[c],xs[c],108,c>=8?16:17,tone[c]);
        var rows=rows();
        for (int r=0;r<rows.size();r++) {
            int y=115+25*r;
            g.setColor(r%2==0?PANEL:INK);
            g.fillRect(75,y,1130,24);
            for (int c=0;c<head.length;c++) {
                var cell=rows.get(r)[c];
                boolean changed=c>1 && !cell.equals(rows.get(r)[1]);
                center(g,cell,xs[c],y+19,c==0?18:19,changed?GOLD:c==0?PAPER:tone[c]);
            }
        }
        var skills=skills();
        for(int i=0;i<skills.size();i++) {
            int y=282+i*17;
            if(i%2==0) {
                g.setColor(i%4==0?INK:PANEL);
                g.fillRect(75,y-13,1130,34);
                text(g,head[1+i/2],88,y+8,15,tone[1+i/2]);
            }
            text(g,skills.get(i),205,y,15,PAPER);
        }
        text(g,survivalRules(),78,662,fit(g,survivalRules(),17,605),PAPER);
        text(g,"Thua hoặc hòa là hết lượt. Kỷ lục được lưu lại sau khi tắt game.",78,687,15,PAPER);
    }

    private void move(Graphics2D g,int y,String title,String description,InputFrame.Button button) {
        text(g,title,380,y,fit(g,title,23,452),GOLD);
        String bindings="P1   "+KeyMap.label(keys,1,button)+"     P2   "+KeyMap.label(keys,2,button);
        text(g,bindings,850,y,fit(g,bindings,20,350),MUTED);
        text(g,description,380,y+34,fit(g,description,21,810),PAPER);
    }
}
