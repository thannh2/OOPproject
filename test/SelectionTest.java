import org.junit.jupiter.api.Test;
import src.app.*;
import src.assets.*;
import src.combat.*;
import src.input.InputFrame;
import static src.input.InputFrame.Button.PUNCH;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class SelectionTest {
    @Test void enterAndSpaceStillLockTheActiveSeat() throws Exception {
        javax.swing.SwingUtilities.invokeAndWait(()->{
            var model=new SelectionModel();
            var screen=new src.ui.SelectScreen(model,src.input.KeyMap.DEFAULT,()->{},()->{});
            screen.navigate(java.awt.event.KeyEvent.VK_RIGHT);
            screen.navigate(java.awt.event.KeyEvent.VK_ENTER);
            assertSame(FighterCatalog.PLAYABLE.get(3),model.second());
            assertNull(model.first());
            screen.navigate(java.awt.event.KeyEvent.VK_SPACE);
            assertSame(FighterDef.GOKU,model.first());
        });
    }
    private static javax.swing.JButton button(src.ui.SelectScreen screen,String text) {
        return java.util.Arrays.stream(screen.getComponents()).map(javax.swing.JButton.class::cast)
            .filter(b->text.equals(b.getText())).findFirst().orElseThrow();
    }

    @Test void mouseMovesOnlyTheUnlockedCursor() throws Exception {
        javax.swing.SwingUtilities.invokeAndWait(()->{
            for(var mode:new MatchConfig.Mode[]{MatchConfig.Mode.CPU_EASY,MatchConfig.Mode.LOCAL}) {
                var model=new SelectionModel();
                var matches=new java.util.ArrayList<MatchConfig>();
                var screen=new src.ui.SelectScreen(model,src.input.KeyMap.DEFAULT,
                    ()->matches.add(model.lock(MatchConfig.StageId.MAP0).withMode(mode)),matches::clear);
                var p1=button(screen,"Chọn P1");
                var p2=button(screen,"Chọn P2");
                var next=button(screen,"Vào chọn sân");
                screen.navigate(java.awt.event.KeyEvent.VK_RIGHT);
                ((javax.swing.JButton)screen.getComponent(10)).doClick(0);
                assertNull(model.first());
                assertNull(model.second());
                p1.doClick(0);
                assertSame(FighterDef.BEERUS,model.first());
                assertFalse(next.isEnabled());
                ((javax.swing.JButton)screen.getComponent(0)).doClick(0);
                ((javax.swing.JButton)screen.getComponent(11)).doClick(0);
                assertNull(model.second());
                assertFalse(next.isEnabled());
                p2.doClick(0);
                assertTrue(next.isEnabled());
                ((javax.swing.JButton)screen.getComponent(2)).doClick(0);
                next.doClick(0);
                var match=matches.get(0);
                assertSame(mode,match.mode());
                assertSame(FighterDef.BEERUS,match.p1());
                assertSame(FighterDef.GOKU,match.p2());
                p2.doClick(0);
                assertNull(model.second());
                assertFalse(next.isEnabled());
                p2.doClick(0);
                assertSame(FighterDef.GOKU,model.second());
                p1.doClick(0);
                assertNull(model.first());
                assertSame(FighterDef.GOKU,model.second());
                button(screen,"Quay lại").doClick(0);
                assertTrue(matches.isEmpty());
            }
        });
    }

    @Test void accessibleP2LocksItsKeyboardCursor() throws Exception {
        javax.swing.SwingUtilities.invokeAndWait(()->{
            var model=new SelectionModel();
            var screen=new src.ui.SelectScreen(model,src.input.KeyMap.DEFAULT,()->{},()->{});
            screen.navigate(java.awt.event.KeyEvent.VK_J);
            screen.navigate(java.awt.event.KeyEvent.VK_RIGHT);
            var action=button(screen,"Chọn P2").getAccessibleContext().getAccessibleAction();
            assertTrue(action.doAccessibleAction(0));
            assertSame(FighterCatalog.PLAYABLE.get(3),model.second());
        });
    }
    @Test void skipLockedSlots() throws Exception {
        var model=new SelectionModel();
        javax.swing.SwingUtilities.invokeAndWait(()->{
            var screen=new src.ui.SelectScreen(model,src.input.KeyMap.DEFAULT,()->{},()->{});
            for(int i=0;i<12;i++) {
                assertEquals(i<11,screen.getComponent(i).isEnabled());
                if(i>=11) assertFalse(model.pick(i));
            }
            assertEquals("Ô dự phòng",((javax.swing.JComponent)screen.getComponent(11)).getToolTipText());
            screen.navigate(java.awt.event.KeyEvent.VK_A);
            screen.navigate(java.awt.event.KeyEvent.VK_J);
            assertEquals(FighterDef.BEERUS,model.first());
            screen.navigate(java.awt.event.KeyEvent.VK_K);
            screen.navigate(java.awt.event.KeyEvent.VK_D);
            screen.navigate(java.awt.event.KeyEvent.VK_J);
            assertEquals(FighterDef.GOKU,model.first());
        });
    }

    @Test void invalidSlot() {
        var s = new SelectionModel();
        assertFalse(s.pick(11));
        assertThrows(IllegalStateException.class, () -> s.lock(MatchConfig.StageId.MAP0));
        s.pick(0);
        s.pick(2);
        s.undo();
        assertEquals(FighterDef.GOKU,s.first());
        assertNull(s.second());
        assertFalse(s.ready());
    }
    @Test void allConfigurations() {
        int count=0;
        for (int i : new int[]{0,1,2,3,4,5,6,7,8,9,10}) for(int j : new int[]{0,1,2,3,4,5,6,7,8,9,10}) for(var stage : MatchConfig.StageId.values()) {
            var s=new SelectionModel();
            s.pick(i);
            s.pick(j);
            var config=s.lock(stage);
            s.undo();
            var m=config.newMatch();
            assertEquals(FighterCatalog.PLAYABLE.get(i),m.p1.fighter);
            assertEquals(FighterCatalog.PLAYABLE.get(j),m.p2.fighter);
            assertNotSame(m.p1,m.p2);
            assertNotNull(AssetStore.image(config.stage().image()));
            for(var f : new FighterState[]{m.p1,m.p2}) {
                f.y=535;
                assertSame(AssetStore.image("/res/hd/map/"+(f.fighter==FighterDef.GOHAN?"gohanBase":f.fighter.id)+".png"), AssetStore.image(FighterCatalog.avatar(f.fighter)));
            }
            var attack = new InputFrame(0,Set.of(PUNCH),Set.of());
            m.step(attack,attack);
            var events = m.drainEvents();
            assertEquals(m.p1.fighter.id+"/punch",events.get(0).sound());
            assertEquals(m.p2.fighter.id+"/punch",events.get(1).sound());
            count++;
        }
        assertEquals(484,count);
    }
}
