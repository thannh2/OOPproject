package src.main;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.HierarchyEvent;
import java.lang.ref.WeakReference;
import java.util.Set;
import javax.swing.*;
import src.app.*;
import src.app.MatchSession.State;

import src.audio.AudioBus;
import src.combat.*;
import src.input.InputRouter;
import src.render.*;
import src.settings.Settings;
import src.ui.*;
import src.training.TrainingSession;

public final class GamePanel extends JPanel {
    private final FrameProbe probe=Boolean.getBoolean("dragon.frameProbe")?new FrameProbe():null;
    private final Rectangle probeClip=probe==null?null:new Rectangle();
    public FrameProbe probe() { return probe; }

    private final Runnable menu, resetClock, exit, choose;
    private final MenuButton pause=new PauseButton(this::showPause);
    private final InputRouter input;
    private final IslandMatch island;
    private final SurvivalRun survival;
    public SurvivalRun survival() { return survival; }
    private FxTimeline fx;
    private FinishSequence finish;
    private int elapsed;
    boolean protectEnter() {
        return island!=null && (state()==State.FINISHING || state()==State.RESULT);
    }
    public void focusLost() {
        if(state()==State.FINISHING) finish.pause(System.nanoTime());
        else showPause();
    }
    public void focusReturned() {
        if(state()==State.FINISHING) finish.resume(System.nanoTime());
    }
    private final FighterRenderer fighters=new FighterRenderer();
    private final SkillRenderer skills=new SkillRenderer();
    private final AudioBus audio;
    private final MatchConfig config;
    private final Settings settings;
    private final StageRenderer background;
    private final InputMap playing;
    private MatchSession session;
    private MatchEngine engine;
    private RoundController rounds;
    public RoundController rounds() { return rounds; }
    private MatchSnapshot frame;
    private Effects effects;
    private HudRenderer hud;
    private Scene overlay;
    private boolean debug;
    private final TrainingSession training;
    private final String resetKey;

    public TrainingSession training() { return training; }
    private void trainingKey(String key,Runnable action) {
        playing.put(KeyStroke.getKeyStroke("released "+key),key);
        getActionMap().put(key,new AbstractAction() {
            public void actionPerformed(ActionEvent event) { action.run(); repaint(); }
        });
    }

    public GamePanel() {
        this(new AudioBus(path->null),MatchConfig.DEFAULT,Settings.DEFAULT,()->{},()->{},()->{},()->{});
    }

    public GamePanel(AudioBus audio,MatchConfig config,Settings settings,Runnable menu,
                     Runnable resetClock,Runnable exit,Runnable choose) {
        this(audio,config,settings,menu,resetClock,exit,choose,null);
    }

    public GamePanel(AudioBus audio,MatchConfig config,Settings settings,Runnable menu,
                     Runnable resetClock,Runnable exit,Runnable choose,IslandMatch island) {
        this(audio,config,settings,menu,resetClock,exit,choose,island,null);
    }

    public GamePanel(AudioBus audio,MatchConfig config,Settings settings,Runnable menu,
                     Runnable resetClock,Runnable exit,Runnable choose,IslandMatch island,SurvivalRun survival) {
        this.island=island;
        this.survival=survival;
        this.audio=audio;
        this.config=config;
        this.settings=settings;
        this.menu=menu;
        this.resetClock=resetClock;
        this.exit=exit;
        this.choose=choose;
        background=StageRenderer.forStage(config.stage(),island==null?1:island.level,settings.reduced());
        input=new InputRouter(settings.keys());
        setPreferredSize(new Dimension(1280,720));
        setLayout(null);
        setBackground(Color.BLACK);
        setFocusable(true);
        input.install(this);
        playing=getInputMap(WHEN_IN_FOCUSED_WINDOW);
        if(probe!=null) settings.keys().forEach((code,binding)->{
            if(binding.seat()!=1 || binding.button()!=src.input.InputFrame.Button.PUNCH) return;
            var id=playing.get(KeyStroke.getKeyStroke(code,0,false));
            var press=getActionMap().get(id);
            getActionMap().put(id,new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) {
                    if(frame.p1().action()==src.entity.Action.Idle) probe.input(System.nanoTime());
                    press.actionPerformed(e);
                }
            });
        });
        playing.put(KeyStroke.getKeyStroke("released F3"),"debug");
        getActionMap().put("debug",new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                debug=!debug;
                repaint();
            }
        });
        playing.put(KeyStroke.getKeyStroke("released ESCAPE"),"pause");
        getActionMap().put("pause",new AbstractAction() {
            public void actionPerformed(ActionEvent e) { showPause(); }
        });
        training=config.mode()==MatchConfig.Mode.TRAINING ? new TrainingSession() : null;
        resetKey=settings.keys().containsKey(java.awt.event.KeyEvent.VK_R) ? "F2" : "R";
        if (training!=null) {
            trainingKey("F4",()->{ training.toggleFreeze(); clearKeys(); });
            trainingKey("F5",training::requestStep);
            trainingKey("F6",training::nextDummy);
            trainingKey("F7",training::toggleHeal);
            trainingKey("F8",()->{ training.toggleKi(engine); frame=engine.snapshot(); });
            trainingKey("F11",()->{ training.refill(engine); frame=engine.snapshot(); });
            trainingKey("F9",()->{ training.swap(); resetMatch(); });
            trainingKey(resetKey,this::resetMatch);
        }
        pause.setFocusable(false);
        add(pause);
        newSeries();
    }

    public MatchEngine engine() { return engine; }
    public MatchConfig config() { return config; }
    public State state() { return session.state(); }
    public void blockHeld(Set<Integer> keys) { input.blockHeld(keys); }

    public void update() {
        if(state()==State.FINISHING) {
            long now=System.nanoTime();
            elapsed=finish.elapsed(now);
            if(finish.finished(now)) result();
            return;
        }
        if (state()!=State.FIGHTING) return;
        if (training!=null && !training.advance()) return;
        MatchSnapshot before=frame;
        var first=input.poll(1);
        var second=input.poll(2);
        if (training!=null) training.step(engine,training.student()==1?first:second);
        else engine.step(first,session.second(engine,second));
        if (survival!=null && engine.tick>=RoundController.LIMIT) engine.clearSkills();
        frame=engine.snapshot();
        if(probe!=null) probe.updated(frame.p1().action()==src.entity.Action.Punch);
        String lastCue=null;
        if(island!=null) {
            if(StageRenderer.thunder(frame.tick())) audio.playEffect("thunder");

            for(var beam:engine.beams) if(beam.age==beam.start && beam.active) {
                audio.playEffect("beam");
                lastCue="beam";
                break;
            }
        }
        if(config.stage()==MatchConfig.StageId.MAP2 || config.stage()==MatchConfig.StageId.MAP3) {
            long local=frame.tick()%RoundController.LIMIT;
            if(local==180 || local==3360) audio.playEffect("gull");
            if(local==880) audio.playEffect("gull2");
        }
        for (var event : engine.drainEvents()) {
            if(event.targetSeat()==0 && event.source()!=null && event.seat()>0)
                audio.shout(event.seat()==1?frame.p1().fighter():frame.p2().fighter(),event.source());
            if(island!=null) fx.accept(event,before,frame);
            if(island==null) audio.playEffect(event.sound());
            else {
                if(event.source()==src.entity.Action.Kame && event.targetSeat()!=0 &&
                        engine.beams[event.seat()-1].age==engine.beams[event.seat()-1].start && lastCue==null)
                    audio.playEffect("beam");
                String cue=fx.sound(event);
                if(!cue.equals(lastCue)) audio.playEffect(cue);
                lastCue=cue;
            }
            effects.accept(event,before,frame);
            if (training!=null) training.observe(event);
        }
        var outcome=survival!=null?survival.resolve(frame):rounds==null?frame.outcome():rounds.resolve(frame);
        if (outcome!=MatchEngine.Outcome.ACTIVE) {
            if (training!=null) { resetMatch(); return; }
            if(island!=null && frame.outcome()!=MatchEngine.Outcome.ACTIVE && outcome!=MatchEngine.Outcome.DRAW) {
                var hit=fx.hit(outcome==MatchEngine.Outcome.P1?2:1);
                if(hit!=null && hit.tick()==frame.tick()) {
                    cinematic(hit);
                    return;
                }
            }
            if(island==null) audio.playEffect("s27");
            result();
        }
    }

    private void cinematic(GameEvent hit) {
        boolean special=FinishSequence.special(hit.source(),rounds==null || rounds.finished());
        finish=new FinishSequence(special,settings.reduced() || !fx.flash(),hit.x(),hit.y());
        finish.start(frame,System.nanoTime());
        session.cinematic();
        audio.playEffect("finish");
        pause.setVisible(false);
        clearKeys();
        var skip=new ComponentInputMap(this);
        skip.put(KeyStroke.getKeyStroke("pressed ENTER"),"skip");
        getActionMap().put("skip",new AbstractAction() {
            public void actionPerformed(ActionEvent e) { if(state()==State.FINISHING) finish.skip(); }
        });
        setInputMap(WHEN_IN_FOCUSED_WINDOW,skip);
        repaint();
    }

    private void result() {
        session.finish();
        audio.result(survival!=null ? (survival.over() ? MatchEngine.Outcome.P2 : MatchEngine.Outcome.P1)
                : rounds!=null ? rounds.result() : frame.outcome());
        if(finish!=null) elapsed=1600;
        if(survival!=null) {
            showOverlay(new ResultOverlay(frame,survival,survival.over()?this::restartGame:this::nextSurvival,choose,menu,settings.names()));
            return;
        }
        boolean more=rounds!=null && !rounds.finished();
        showOverlay(new ResultOverlay(frame,rounds,more?this::nextRound:this::restartGame,choose,menu,island!=null,settings.names().forMode(config.mode())));
    }

    @Override public void paint(Graphics g) {
        if(probe==null) { super.paint(g); return; }
        probeClip.setBounds(0,0,getWidth(),getHeight());
        g.getClipBounds(probeClip);
        boolean full=probeClip.contains(0,0,getWidth(),getHeight());
        super.paint(g);
        if(full) probe.painted(System.nanoTime());
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        var view=Viewport.fit(getWidth(),getHeight()).graphics(g);
        var arena=(Graphics2D)view.create();
        if(finish==null) arena.translate(effects.shake(frame.tick()),0);
        int mid=(frame.p1().x()+frame.p2().x())/2+64;
        background.animate(arena,settings.reduced()?0:(640-mid)/12,frame.tick()+elapsed/170);
        background.ground(arena,frame.p1(),fighters.sprite(frame.p1()));
        background.ground(arena,frame.p2(),fighters.sprite(frame.p2()));
        if(island!=null) island.draw(arena,engine,frame,fx,elapsed,state()==State.FINISHING?finish:null);
        else {
            fighters.draw(arena,frame.p1());
            fighters.draw(arena,frame.p2());
            skills.draw(arena,engine);
            effects.draw(arena,frame);
        }
        if(debug) DebugOverlay.draw(arena,engine);
        if(island!=null) { effects.skills(arena,frame); indicators(arena); }
        arena.dispose();
        if(state()==State.FINISHING) {
            finish.title(view,elapsed);
            view.dispose();
            return;
        }
        hud.draw(view,frame,effects);
        if (rounds!=null) hud.drawRound(view,rounds,frame.tick());
        if (survival!=null) hud.drawSurvival(view,survival,frame.tick());
        if(island==null) indicators(view);
        if (training!=null) TrainingPanel.draw(view,training,resetKey,settings.keys(),training.trainee(engine).stamina);
        view.dispose();
    }

    static Rectangle indicatorBounds(int x,int y,Rectangle previous) {
        var box=new Rectangle(x,y+118,128,30);
        if(previous!=null && box.intersects(previous)) {
            int step=box.height+4;
            box.y=previous.y+(box.y<previous.y?-step:step);
        }
        return box;
    }

    private void indicators(Graphics2D view) {
        Rectangle previous=null;
        for (int side=1;side<=2;side++) {
            var f=side==1?engine.p1:engine.p2;
            var rule=f.guard;
            // Mỗi bên chỉ hiện một nhãn: vỡ thủ > choáng > đỡ > nối đá > miễn nối.
            String indicator=f.hp<=0?"":rule.broken()?"VỠ THỦ":f.stun>0?"CHOÁNG":rule.guarding() && (island==null || f.action==src.entity.Action.Idle)?"ĐỠ":rule.canChain(frame.tick())?"NỐI ĐÁ":
                    rule.protectedAt(frame.tick())?"MIỄN NỐI":"";
            if(!indicator.isEmpty()) {
                view.setColor(src.ui.Theme.INK);
                previous=indicatorBounds(f.x,f.y,previous);
                view.fillRoundRect(previous.x,previous.y,previous.width,previous.height,8,8);
                src.ui.Theme.center(view,indicator,previous.x+64,previous.y+23,Theme.fit(view,indicator,21,previous.width-8),Theme.GOLD);
            }
        }
    }

    @Override public void doLayout() {
        var vp=Viewport.fit(getWidth(),getHeight());
        pause.setBounds(vp.bounds(571,30,138,54));
        pause.setFont(Theme.font(Math.max(14,(int)(22*vp.scale()))));
        if (overlay!=null) overlay.setBounds(0,0,getWidth(),getHeight());
    }

    private void clearKeys() {
        if(probe!=null) probe.cancelInput();
        input.clear();
        resetClock.run();
    }

    private void newSeries() {
        rounds=config.rules().timed() && training==null ? new RoundController() : null;
        resetMatch();
    }

    private void nextRound() {
        rounds.next();
        resetMatch();
        audio.playEffect("s26");
    }

    private void nextSurvival() {
        survival.next();
        resetMatch();
        audio.playEffect("s26");
    }

    public void restartGame() {
        if(survival!=null) survival.restart();
        newSeries();
        audio.playEffect("s26");
    }

    private void resetMatch() {
        if(session!=null && state()==State.RESULT) audio.match(config);
        finish=null;
        elapsed=0;
        engine=config.newMatch();
        if(survival!=null) survival.prepare(engine);
        if (training!=null) {
            training.reset();
            if (training.infinite()) training.trainee(engine).ki=Tuning.KI_MAX;
        }
        frame=engine.snapshot();
        if(island!=null) fx=new FxTimeline(island.level,settings.reduced());
        effects=new Effects(settings.reduced() || island!=null && !fx.flash());
        hud=new HudRenderer(frame,settings.keys(),island,settings.names().forMode(config.mode()));
        session=survival!=null ? new MatchSession(survival.cpu()) : new MatchSession(config.mode(),System.nanoTime());
        session.start();
        audio.stopEffects();
        hideOverlay();
    }

    public void showPause() {
        if (state()!=State.FIGHTING) return;
        if (training!=null) training.cancelSteps();
        session.pause();
        showOverlay(new PauseOverlay(this::resume,menu,exit));
    }

    public void resume() {
        if (state()!=State.PAUSED) return;
        session.resume();
        hideOverlay();
    }

    private void hideOverlay() {
        clearKeys();
        if (overlay!=null) remove(overlay);
        overlay=null;
        setInputMap(WHEN_IN_FOCUSED_WINDOW,playing);
        pause.setVisible(true);
        requestFocusInWindow();
        revalidate();
        repaint();
    }

    private void showOverlay(Scene next) {
        clearKeys();
        setInputMap(WHEN_IN_FOCUSED_WINDOW,new ComponentInputMap(this));
        pause.setVisible(false);
        overlay=next;
        next.addHierarchyListener(event->{
            if ((event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED)==0 || !next.isShowing()) return;
            // The EDT may process many matches before this request runs.
            var target=new WeakReference<>(next);
            SwingUtilities.invokeLater(()->{
                var scene=target.get();
                if (scene!=null && scene.isShowing()) scene.initialFocus();
            });
        });
        add(overlay,0);
        revalidate();
        repaint();
    }
}
