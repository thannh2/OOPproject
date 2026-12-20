package src.ui;

import java.awt.*;
import java.util.Map;
import src.combat.Tuning;
import src.input.*;
import static src.input.InputFrame.Button.*;
import static src.ui.Theme.*;

public final class ControlsScreen extends Scene {
    static final java.util.List<InputFrame.Button> ROWS=java.util.List.of(
            LEFT,RIGHT,JUMP,PUNCH,KICK,SHOT,SKILL,BEAM);

    private final Map<Integer,KeyMap> keys;
    public ControlsScreen(Map<Integer,KeyMap> keys,Runnable back) {
        this(keys,back,null);
    }
    /** moves, when given, adds a button to the extended move table. */
    public ControlsScreen(Map<Integer,KeyMap> keys,Runnable back,Runnable moves) {
        super(back);
        this.keys=keys;
        button("Quay lại",970,626,255,60,back);
        button("Ghi công",65,636,215,52,()->javax.swing.JOptionPane.showMessageDialog(this,
                """
                Hình ảnh
                Goku và Vegeta · Dự án gốc, DragonBallArena
                Piccolo · Dragon Ball Z Supersonic Warriors 2 (DS)
                Frieza, Cell, Mister Buu, Gohan Super Saiyan, Nappa, Android 18 và Beerus
                    Dragon Ball Z Extreme Butoden (3DS)
                Kame Sennin · Master Roshi của orumaitoobeso (DeviantArt)
                Chủ dự án cung cấp các sheet trên.
                Gohan tóc đen, cảnh sân và lớp nền đảo · OpenAI ImageGen
                Dựng hình và hiệu ứng · Codex, Blender và Java2D

                Âm thanh
                Tiếng chiến đấu · VoiceBosch (OpenGameArt, phối lại, CC BY-SA 4.0)
                Sóng và gió · jasinski, qubodup và SketchMan3 (OpenGameArt)
                Hải âu · avphillips (Wikimedia Commons)
                Nhạc và âm nền · OpenGameArt (CC0)
                    Joth, controllerhead, Ted Kerr (Wolfgang_), nene, Cleyton Kauffman,
                    Juhani Junkala (SubspaceAudio), Komiku, Kistol và PagDev

                ""","Ghi công",javax.swing.JOptionPane.INFORMATION_MESSAGE));
        if (moves!=null) button("Chiêu riêng",970,36,255,60,moves);
    }
    public String key(int seat,InputFrame.Button button) { return KeyMap.label(keys,seat,button); }
    public static String action(InputFrame.Button button) {
        return switch (button) {
            case LEFT -> "Đi trái";
            case RIGHT -> "Đi phải";
            case JUMP -> "Nhảy";
            case PUNCH -> "Đấm";
            case KICK -> "Đá";
            case SHOT -> "Bắn Ki";
            case BEAM -> "Skill 2";
            case SKILL -> "Skill 1";
        };
    }
    @Override protected void paintScene(Graphics2D g) {
        backdrop(g);
        heading(g,"Hướng dẫn","Esc   Tạm dừng / Tiếp tục      •      F3   Xem vùng va chạm");
        center(g,"P1",310,147,31,BLUE);
        center(g,"P2",970,147,31,ORANGE);
        center(g,"Động tác",640,147,26,PAPER);
        for(int row=0;row<ROWS.size();row++) {
            var b=ROWS.get(row);
            int y=169+47*row;
            g.setColor(row%2==0?PANEL:INK);
            g.fillRect(100,y,1080,45);
            center(g,action(b),640,y+33,24,PAPER);
            for(int s=1;s<=2;s++) center(g,key(s,b),s==1?310:970,y+33,25,seat(s));
        }
        String guards=KeyMap.name(KeyMap.guard(keys,1))+" / "+KeyMap.name(KeyMap.guard(keys,2));
        text(g,guards+" đỡ chính diện trên đất. Đấm trúng → đá trong "+Tuning.CHAIN_WINDOW+" tick.",
                65,616,22,BLUE);
        text(g,"Đứng trên đất để dùng Skill 1 ("+Tuning.SKILL_COST+" Ki) hoặc Skill 2 ("+Tuning.ULT_COST+" Ki).",100,581,23,GOLD);
    }
}
