package src.main;

import java.awt.*;
import java.awt.event.*;
import java.lang.ref.WeakReference;
import java.util.HashSet;
import java.util.Set;
import javax.swing.*;
import src.app.*;
import src.app.MatchConfig.StageId;
import src.audio.AudioBus;
import src.settings.*;
import src.ui.*;

public final class DragonSmashBall extends JFrame {
    private final ScreenRouter screens=new ScreenRouter();
    private final GameClock clock=new GameClock();
    private final Timer timer=pulseTimer(e->pulse());
    private final AudioBus audio;
    private SelectionModel selection;
    private StageId stage;
    private src.combat.RuleSet rules;
    private MatchConfig.Mode mode;
    static final class HeldKeys {
        final Set<Integer> down=new HashSet<>();
        boolean repeat(KeyEvent e) {
            if(e.getID()==KeyEvent.KEY_RELEASED) down.remove(e.getKeyCode());
            return e.getID()==KeyEvent.KEY_PRESSED && !down.add(e.getKeyCode());
        }
        void focusLost(boolean protectEnter) {
            // Retain a pre-KO Enter until release. OS repeats can resume after focus returns.
            if(protectEnter) down.retainAll(Set.of(KeyEvent.VK_ENTER));
            else down.clear();
        }
    }
    private final HeldKeys held=new HeldKeys();
    private final KeyEventDispatcher tracker=this::track;
    private boolean suspended;
    private final SettingsStore store=SettingsStore.local();
    private Settings preferences;
    private boolean available;
    private final RecordStore records=RecordStore.local();
    /** Lives for the whole session; the best is read from and written to disk. */
    private final SurvivalRun survivalRun=new SurvivalRun(records.best(),this::saveBest);
    private src.render.IslandMatch sample;
    private int level=2;

    static Timer pulseTimer(ActionListener listener) {
        var timer=new Timer(1,listener);
        timer.setRepeats(false);
        // A rearmed one-shot can expire before Swing finishes dispatching this pulse.
        timer.setCoalesce(false);
        return timer;
    }

    public DragonSmashBall(AudioBus audio) {
        super("Dragon Smash Ball Z");
        this.audio=audio;
        var icon=getClass().getResource("/res/icon/icon.png");
        if(icon!=null) {
            var image=Toolkit.getDefaultToolkit().getImage(icon);
            setIconImage(image);
            // Dock trên macOS khi chạy bằng java -jar; bản đóng gói đã có icon riêng
            if(Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE))
                Taskbar.getTaskbar().setIconImage(image);
        }
        setContentPane(screens);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowFocusListener(new WindowAdapter() {
            @Override public void windowLostFocus(WindowEvent e) {
                held.focusLost(current() instanceof GamePanel panel && panel.protectEnter());
                suspended=true;
                if(current() instanceof CountdownScreen) return;
                resetClock();
                if (current() instanceof GamePanel game) game.focusLost();
            }
            @Override public void windowGainedFocus(WindowEvent e) {
                suspended=false;
                if(current() instanceof CountdownScreen) return;
                if(current() instanceof GamePanel game) game.focusReturned();
                resetClock();
            }
        });
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(tracker);
        var loaded=store.load();
        preferences=loaded.settings();
        levels();
        available=src.assets.AssetCatalog.MODERN.stream().allMatch(id->src.assets.ModernPack.load(id)!=null);
        home();
        sizeWindow();
        var border=getInsets();
        setMinimumSize(new Dimension(800+border.left+border.right,600+border.top+border.bottom));
        setLocationRelativeTo(null);
        setVisible(true);
        if (!loaded.warning().isEmpty()) JOptionPane.showMessageDialog(this,loaded.warning());
    }

    private boolean track(KeyEvent e) {
        if (e.getComponent()==null || SwingUtilities.getWindowAncestor(e.getComponent())!=this) return false;
        if(held.repeat(e)) return true;
        if (current() instanceof SettingsScreen editor && editor.capturing()) {
            if (e.getID()==KeyEvent.KEY_RELEASED) editor.acceptKey(e.getKeyCode());
            return true;
        }
        return false;
    }
    private Component current() { return screens.getComponent(0); }

    private void route(JPanel next) {
        // A loss on the countdown must not suspend a match that has yet to start.
        if(next instanceof GamePanel && current() instanceof CountdownScreen) suspended=false;
        screens.showScreen(next, audio::stopEffects);
        if(next.isShowing()) initialFocus(next);
        resetClock();
        audio.playEffect(next instanceof GamePanel ? "s26" : "s17");
        if(next.isShowing()) return;
        var target=new WeakReference<>(next);
        SwingUtilities.invokeLater(()->{
            var screen=target.get();
            if (screen==null || current()!=screen) return;
            initialFocus(screen);
        });
    }
    private static void initialFocus(JPanel screen) {
        if(screen instanceof Scene scene && !(screen instanceof CountdownScreen)) scene.initialFocus();
        else screen.requestFocusInWindow();
    }
    private void home() {
        audio.home();
        route(new HomeScreen(()->start(MatchConfig.Mode.LOCAL),
                ()->route(new ControlsScreen(preferences.keys(),this::home)),this::settings,this::dispose,
                ()->start(MatchConfig.Mode.TRAINING),()->start(MatchConfig.Mode.CPU_EASY),available?this::island:null,
                ()->route(new MovesScreen(preferences.keys(),this::home))));

    }
    private void island() {
        try {
            sample=sample==null?new src.render.IslandMatch(level,preferences.reduced())
                    :sample.withEffects(level,preferences.reduced());
        } catch(RuntimeException invalid) {
            available=false;
            System.err.println("Bỏ qua Đảo Kame: "+invalid);
            home();
            return;
        }
        audio.selection();
        audio.loadIsland();
        route(new IslandScreen(sample,this::exhibition,this::survival,()->{
            level=(level+1)%3;
            island();
        },this::islandControls,this::home,survivalRun.best()));
    }
    private void islandControls() {
        route(new ControlsScreen(preferences.keys(),this::island,
                ()->route(new MovesScreen(preferences.keys(),this::islandControls))));
    }
    private void exhibition() {
        play(MatchConfig.DEFAULT.withStage(StageId.MAP3).withRules(src.combat.RuleSet.ROUNDS).withModern(true),null);
    }
    private void survival() {
        survivalRun.restart();
        play(new MatchConfig(src.combat.FighterDef.GOKU,src.combat.FighterDef.VEGETA,StageId.MAP3,
                src.combat.RuleSet.CLASSIC,MatchConfig.Mode.SURVIVAL,true),survivalRun);
    }
    private void play(MatchConfig match,SurvivalRun run) {
        route(new StageScreen(match.stage(),id->extendedCountdown(match.withStage(id),run),this::island));
    }
    private void extendedCountdown(MatchConfig match,SurvivalRun run) {
        route(new CountdownScreen(match,()->{
            audio.match(match);
            var game=new GamePanel(audio,match,preferences,this::home,this::resetClock,this::dispose,this::island,sample,run);
            game.blockHeld(held.down);
            route(game);
        },()->play(match,run),sample));
    }
    private void start(MatchConfig.Mode selected) {
        mode=selected;
        rules=src.combat.RuleSet.CLASSIC;
        selection=new SelectionModel();
        stage=StageId.MAP0;
        select();
    }
    private void select() {
        audio.selection();
        route(new SelectScreen(selection,preferences.keys(),this::stages,this::home));
    }
    private void stages() {
        route(new StageScreen(stage,chosen->{
            stage=chosen;
            versus(selection.lock(stage).withMode(mode).withRules(rules));
        },this::select));
    }
    private void versus(MatchConfig config) {
        mode=config.mode();
        rules=config.rules();
        route(new VersusScreen(config,preferences.names(),()->countdown(config),
                ()->route(new ControlsScreen(preferences.keys(),()->versus(config))),this::stages,this::versus));
    }
    private void countdown(MatchConfig config) {
        route(new CountdownScreen(config,()->{
            if(available) audio.loadIsland();
            audio.match(config);
            var game=new GamePanel(audio,config,preferences,this::home,this::resetClock,this::dispose,()->{
                selection=new SelectionModel();
                select();
            });
            game.blockHeld(held.down);
            route(game);
        },()->versus(config)));
    }

    private void sizeWindow() {
        screens.setPreferredSize(new Dimension(preferences.width(),preferences.height()));
        pack();
        setLocationRelativeTo(null);
    }
    private void levels() {
        audio.setEnabled(!preferences.muted());
        audio.levels(preferences.music(),preferences.effects());
    }
    private void settings() {
        route(new SettingsScreen(preferences, next -> {
            preferences=next;
            levels();
            home();
            sizeWindow();
            try { store.save(next); }
            catch (java.io.IOException | SecurityException ex) {
                JOptionPane.showMessageDialog(this,"Không thể lưu. Cài đặt chỉ áp dụng trong phiên này.");
            }
        },this::home));
    }

    private void saveBest(int best) {
        // Called as a round ends; a failed write only loses the record, so no dialog mid-match.
        try { records.save(best); } catch (java.io.IOException | SecurityException ignored) {}
    }

    public long droppedSteps() { return clock.droppedSteps(); }

    private boolean active(Component screen) {
        return active(screen,suspended,preferences.reduced());
    }

    static boolean active(Component screen,boolean suspended,boolean reduced) {
        return screen instanceof CountdownScreen || !suspended && (screen instanceof HomeScreen && !reduced ||
                screen instanceof GamePanel game && (game.state()==MatchSession.State.FIGHTING || game.state()==MatchSession.State.FINISHING));
    }

    private void resetClock() {
        timer.stop();
        clock.reset();
        if (active(current())) {
            timer.setInitialDelay(1);
            timer.start();
        }
    }

    private void pulse() {
        Component screen=current();
        if (!active(screen)) return;
        long now=System.nanoTime();
        int steps=clock.advance(now);
        var probe=screen instanceof GamePanel game?game.probe():null;
        if(probe!=null) probe.pulse(now,steps);
        for(int i=0;i<steps && current()==screen;i++) {
            if(screen instanceof CountdownScreen count) count.tick();
            else if(screen instanceof HomeScreen home) home.tick();
            else ((GamePanel)screen).update();
        }
        // A transition can reset the clock and arm a new countdown during update.
        if (current()!=screen || !active(screen) || timer.isRunning()) return;
        // Paint the new 60 Hz match snapshot without a second, drifting deadline.
        if(screen instanceof GamePanel ? steps>0 : clock.shouldPaint(now,preferences.fps())) {
            if(probe!=null) probe.request(System.nanoTime());
            screen.repaint();
        }
        timer.setInitialDelay(clock.nextDelayMillis(System.nanoTime()));
        timer.start();
    }

    @Override public void dispose() {
        timer.stop();
        KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(tracker);
        audio.close();
        super.dispose();
    }
}
