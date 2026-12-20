package src.ui;

import java.awt.*;
import src.training.TrainingSession;
import static src.training.TrainingSession.Lesson.*;
import static src.ui.Theme.*;

public final class TrainingPanel {
    private TrainingPanel() {}
    public static void draw(Graphics2D g,TrainingSession t,String reset,java.util.Map<Integer,src.input.KeyMap> keys,int stamina) {
        g.setColor(new Color(9,18,33,225));
        g.fillRoundRect(26,150,1228,114,14,14);
        text(g,"P"+t.student()+"  •  Luyện tập",48,180,23,seat(t.student()));
        text(g,"F6  "+t.dummy().label+"      F7  Hồi HP "+(t.heal()?"bật":"tắt")+
                "      F8  Ki vô hạn "+(t.infinite()?"bật":"tắt")+"      F9  Đổi bên     F11  Nạp đầy Ki",272,180,18,PAPER);
        text(g,"F3  Hộp va chạm     F4  "+(t.frozen()?"Chạy tiếp":"Dừng")+"     F5  Một bước     "+reset+"  Đặt lại",48,216,22,GOLD);
        String inputs=String.join("  ",t.history());
        if(inputs.length()>33) inputs="…"+inputs.substring(inputs.length()-32);
        text(g,inputs,797,216,20,BLUE);
        text(g,"Đấm trúng",48,249,22,t.done(PUNCH)?BLUE:MUTED);
        text(g,"Nhảy né đạn",249,249,22,t.done(DODGE)?BLUE:MUTED);
        text(g,"Tích Ki rồi dùng tia",485,249,22,t.done(BEAM)?BLUE:MUTED);
        text(g,"Màu xanh = đã đạt",940,249,21,BLUE);
        g.setColor(new Color(9,18,33,220));
        g.fillRoundRect(26,269,1228,36,10,10);
        text(g,"Thể lực "+stamina/10+"/"+src.combat.Tuning.STAMINA_MAX/10,977,295,20,PAPER);
        String key=src.input.KeyMap.name(src.input.KeyMap.guard(keys,t.student()));
        text(g,"Giữ "+key+" để đỡ chính diện trên đất. Đấm trúng → đá trong "+src.combat.Tuning.CHAIN_WINDOW+" tick.",48,295,22,GOLD);
    }
}
