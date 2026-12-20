import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Path;
import src.settings.*;
import src.settings.Settings.Names;
import src.ui.*;
import src.combat.*;
import src.app.MatchConfig;
import src.input.KeyMap;
import src.render.HudRenderer;

class PlayerInfoTest {
    @Test void names(@TempDir Path dir) throws Exception {
        var store=new SettingsStore(dir);
        assertEquals(new Names("Player 1","Player 2"),store.load().settings().names());
        assertEquals(Settings.DEFAULT.names(),new Names("","   "));
        var names=new Names("  Quân  ","123456789012345");
        assertEquals("Quân",names.first());
        assertEquals("123456789012",names.second());
        var s=new Settings(1280,60,70,80,false,false,KeyMap.DEFAULT,names);
        store.save(s);
        assertEquals(s,store.load().settings());
        assertEquals(s,new SettingsScreen(s,x->{},()->{}).value());
    }

    @Test void editAndApply() throws Exception {
        javax.swing.SwingUtilities.invokeAndWait(()->{
            Settings[] saved={null};
            var editor=new SettingsScreen(Settings.DEFAULT,s->saved[0]=s,()->fail());
            var fields=java.util.Arrays.stream(editor.getComponents())
                    .filter(javax.swing.JTextField.class::isInstance)
                    .map(javax.swing.JTextField.class::cast).toList();
            fields.get(0).setText("  Bảo Ngọc  ");
            fields.get(1).setText("   ");
            fields.get(1).postActionEvent();
            editor.navigate(java.awt.event.KeyEvent.VK_ENTER);
            assertEquals(new Names("Bảo Ngọc","Player 2"),saved[0].names());
        });
    }

    @Test void cpuKeepsDifficulty() {
        var names=new Names("Quân","Hà");
        var config=MatchConfig.DEFAULT.withMode(MatchConfig.Mode.CPU_NORMAL);
        var vs=new VersusScreen(config,names,()->{},()->{},()->{},x->{});
        assertEquals("Máy · Thường",vs.player(2));
        var game=new src.main.GamePanel(new src.audio.AudioBus(path->null),config,
                new Settings(1280,60,70,80,false,false,KeyMap.DEFAULT,names),()->{},()->{},()->{},()->{});
        game.engine().p1.hp=0;
        game.update();
        assertEquals("Máy · Thường thắng",((ResultOverlay)game.getComponent(0)).title());
    }

    @Test void labels() {
        var names=new Names("Hà","Linh");
        var m=MatchConfig.DEFAULT.newMatch();
        var hud=new HudRenderer(m.snapshot(),KeyMap.DEFAULT,null,names);
        var vs=new VersusScreen(MatchConfig.DEFAULT,names,()->{},()->{},()->{},x->{});
        assertEquals("Hà · GOKU",hud.label(1));
        assertEquals("Linh · VEGETA",hud.label(2));
        assertEquals("Hà",vs.player(1));
        assertEquals("Linh",vs.player(2));
        assertEquals("Máy · Dễ",names.forMode(MatchConfig.Mode.CPU_EASY).second());
        m.p1.hp=0;
        m.step(src.input.InputFrame.EMPTY,src.input.InputFrame.EMPTY);
        assertEquals("Linh thắng",new ResultOverlay(m.snapshot(),null,()->{},()->{},()->{},false,names).title());
    }

    @Test void navigation() {
        boolean[] back={false};
        var moves=new MovesScreen(KeyMap.DEFAULT,()->back[0]=true);
        moves.navigate(java.awt.event.KeyEvent.VK_DOWN);
        assertEquals(FighterDef.PICCOLO,moves.selected());
        ((javax.swing.JButton)moves.getComponent(9)).doClick(0);
        assertEquals(FighterDef.ANDROID18,moves.selected());
        moves.navigate(java.awt.event.KeyEvent.VK_F4);
        assertFalse(moves.getComponent(0).isVisible());
        moves.navigate(java.awt.event.KeyEvent.VK_F4);
        moves.navigate(java.awt.event.KeyEvent.VK_UP);
        assertEquals(FighterDef.NAPPA,moves.selected());
        moves.navigate(java.awt.event.KeyEvent.VK_ESCAPE);
        assertTrue(back[0]);
    }

    @Test void roster() {
        assertEquals(11,FighterDef.values().length);
        for(var id:FighterDef.values()) {
            var info=FighterInfo.of(id);
            var f=new FighterState(id,0,1);
            assertEquals(id.maxHp(),info.hp());
            assertEquals(f.walkSpeed(),info.walk());
            assertEquals(Tuning.DMG_PUNCH,info.punch());
            assertEquals(Tuning.DMG_KICK,info.kick());
            assertEquals(f.moves.shotDamage(),info.shot());
            assertEquals(f.damageMul(),info.multiplier());
            assertEquals(f.kit.skillName()+" · "+Tuning.SKILL_COST+" Ki",info.skill());
            assertEquals(f.kit.ultimateName()+" · "+Tuning.ULT_COST+" Ki",info.ultimate());
        }
    }
}
