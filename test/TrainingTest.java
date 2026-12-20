import org.junit.jupiter.api.Test;
import src.ui.HomeScreen;
import static org.junit.jupiter.api.Assertions.*;
class TrainingTest {
    @Test void accessible() {
        var home=new HomeScreen(()->{},()->{},()->{},()->{});
        assertTrue(java.util.Arrays.stream(home.getComponents()).anyMatch(c -> ((javax.swing.JButton)c).getText().equals("Luyện tập")));
    }
    private src.main.GamePanel gym() {
        return new src.main.GamePanel(new src.audio.AudioBus(p->null),
            src.app.MatchConfig.DEFAULT.withMode(src.app.MatchConfig.Mode.TRAINING),
            src.settings.Settings.DEFAULT,()->{},()->{},()->{},()->{});
    }
    private void key(src.main.GamePanel g,String stroke) {
        var code=javax.swing.KeyStroke.getKeyStroke(stroke);
        var name=g.getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW).get(code);
        g.getActionMap().get(name).actionPerformed(null);
    }
    @Test void oneTickAndClear() {
        var g=gym();
        key(g,"released F4");
        g.update();
        assertEquals(0,g.engine().tick);
        key(g,"released F5");
        g.update(); g.update();
        assertEquals(1,g.engine().tick);
        g.engine().beams[1].active=true;
        g.engine().shots[0].launch(100,100,1);
        key(g,"released R");
        assertEquals(0,g.engine().tick);
        assertFalse(g.engine().beams[1].active);
        assertFalse(g.engine().shots[0].active);
        assertEquals(src.app.MatchSession.State.FIGHTING,g.state());
        key(g,"released F8");
        assertEquals(100,g.engine().p1.ki);
        assertEquals(0,new src.main.GamePanel().engine().p1.ki);
        key(g,"released F8");
        assertEquals(0,g.engine().p1.ki);
    }
    @Test void distinctStepsBetweenUpdatesAndPause() {
        var g=gym();
        key(g,"released F4");
        key(g,"released F5");
        key(g,"released F5");
        g.update();
        assertEquals(1,g.engine().tick);
        g.update();
        g.update();
        assertEquals(2,g.engine().tick);
    }
    @Test void pauseCancelsPendingStep() {
        var g=gym();
        key(g,"released F4");
        key(g,"released F5");
        g.showPause();
        g.resume();
        g.update();
        assertTrue(g.training().frozen());
        assertEquals(0,g.engine().tick);
    }
    @Test void lessonsBothSides() {
        var g=gym();
        for (int n=1;n<=2;n++) {
            var t=g.training();
            if(n==2) key(g,"released F9");
            var m=g.engine();
            m.p1.y=m.p2.y=535;
            m.p1.x=320; m.p2.x=380;
            String punch=n==1?"J":"7";
            key(g,"pressed "+punch);
            key(g,"released "+punch);
            for(int i=0;i<18;i++)g.update();
            assertTrue(t.done(src.training.TrainingSession.Lesson.PUNCH));
            key(g,"released R");
            while(t.dummy()!=src.training.DummyController.FIRE) t.nextDummy();
            for(int i=0;i<70;i++)g.update();
            String jump=n==1?"W":"UP";
            key(g,"pressed "+jump);
            key(g,"released "+jump);
            for(int i=0;i<80;i++)g.update();
            assertTrue(t.done(src.training.TrainingSession.Lesson.DODGE));
            for(int i=0;i<2500 && t.trainee(g.engine()).ki<100;i++)g.update();
            assertEquals(100,t.trainee(g.engine()).ki);
            for(int i=0;i<12;i++)g.update();
            String beam=n==1?"I":"0";
            key(g,"pressed "+beam);
            key(g,"released "+beam);
            g.update();
            assertTrue(t.done(src.training.TrainingSession.Lesson.BEAM));
            assertTrue(t.done(src.training.TrainingSession.Lesson.PUNCH));
        }
    }

    @Test void refillOnceDoesNotGrantLessonOrInfiniteKi() {
        var g=gym();
        key(g,"released F9");
        key(g,"released F11");
        assertEquals(0,g.engine().p1.ki);
        assertEquals(100,g.engine().p2.ki);
        assertFalse(g.training().infinite());
        g.engine().p2.y=535;
        key(g,"pressed 0");
        key(g,"released 0");
        g.update();
        assertEquals(0,g.engine().p2.ki);
        assertFalse(g.training().done(src.training.TrainingSession.Lesson.BEAM));
    }
}
