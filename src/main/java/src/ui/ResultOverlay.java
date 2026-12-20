package src.ui;

import java.awt.*;
import src.combat.*;
import static src.ui.Theme.*;

public final class ResultOverlay extends Scene {
    private final src.settings.Settings.Names names;
    private final MatchSnapshot frame;
    private final RoundController rounds;
    private final src.app.SurvivalRun survival;
    public ResultOverlay(MatchSnapshot frame,Runnable rematch,Runnable choose,Runnable menu) {
        this(frame,(RoundController)null,rematch,choose,menu);
    }
    public ResultOverlay(MatchSnapshot frame,RoundController rounds,Runnable rematch,Runnable choose,Runnable menu) {
        this(frame,rounds,rematch,choose,menu,false,src.settings.Settings.DEFAULT.names());
    }
    public ResultOverlay(MatchSnapshot frame,RoundController rounds,Runnable rematch,Runnable choose,Runnable menu,boolean modern,src.settings.Settings.Names names) {
        super(menu);
        this.names=names;
        this.rounds=rounds;
        this.frame=frame;
        this.survival=null;
        setOpaque(false);
        String primary=rounds==null || rounds.finished() ? "Chơi lại"
                : rounds.result()==MatchEngine.Outcome.DRAW ? "Đấu lại hiệp" : "Hiệp tiếp theo";
        button(primary,422,345,436,60,rematch);
        button(modern?"Trở lại Đảo Kame":"Đổi lựa chọn",422,418,436,60,choose);
        button("Quay lại màn hình chính",422,491,436,60,menu);
    }
    public ResultOverlay(MatchSnapshot frame,src.app.SurvivalRun survival,Runnable primary,Runnable island,Runnable menu,src.settings.Settings.Names names) {
        super(menu);
        this.names=names;
        this.rounds=null;
        this.frame=frame;
        this.survival=survival;
        setOpaque(false);
        button(survival.over()?"Chơi lại":"Vòng tiếp",422,345,436,60,primary);
        button("Trở lại Đảo Kame",422,418,436,60,island);
        button("Quay lại màn hình chính",422,491,436,60,menu);
    }
    public String title() {
        if (survival!=null) return survival.over() ? "Hết lượt  ·  "+survival.wins()+" vòng thắng"
                : names.first()+" thắng vòng "+survival.round();
        return switch(rounds==null?frame.outcome():rounds.result()) {
            case P1 -> names.first()+" thắng";
            case P2 -> names.second()+" thắng";
            case DRAW -> "HÒA";
            case ACTIVE -> throw new IllegalStateException("Trận chưa kết thúc");
        };
    }
    @Override protected void paintScene(Graphics2D g) {
        PauseOverlay.shade(g);
        if (survival!=null) center(g,"Sinh tồn    ·    "+(survival.newBest()?"Kỷ lục mới: ":"Kỷ lục: ")+survival.best(),
                640,160,24,survival.newBest()?GOLD:PAPER);
        if (rounds!=null) center(g,(rounds.finished()?"Chung cuộc":"Hiệp "+rounds.number())+
                "    "+rounds.score()+"    ·    "+rounds.reason(),640,160,24,PAPER);
        center(g,title(),640,213,fit(g,title(),42,580),GOLD);
        for (int side=1;side<=2;side++) {
            var f=side==1?frame.p1():frame.p2();
            int hits=side==1?frame.hits1():frame.hits2();
            int x=side==1?488:792;
            center(g,"P"+side+"  "+f.fighter().displayName(),x,266,25,seat(side));
            center(g,f.hp()+" HP   ·   "+hits+" đòn trúng",x,304,22,PAPER);
        }
    }
}
