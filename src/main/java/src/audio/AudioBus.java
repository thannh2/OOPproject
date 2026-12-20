package src.audio;

import java.util.*;
import java.util.function.Function;
import javax.sound.sampled.*;
import src.assets.AssetStore;
import src.app.MatchConfig;
import src.app.MatchConfig.StageId;
import src.combat.MatchEngine.Outcome;
import src.combat.FighterDef;
import src.entity.Action;

public final class AudioBus implements AutoCloseable {
    public interface Voice {
        void start(boolean loop);
        void stop();
        void close();
        default void volume(int level) {}
    }

    private final Map<String, Voice> voices = new HashMap<>();
    private final Deque<Voice> effects = new ArrayDeque<>();
    private static final Set<String> LOOPS=Set.of("menu","backmusic","island","ocean","wind","ruins","night","city");
    public static final List<String> ISLAND=List.of(
            "charge","launch","block","hit","finish","swing","beam","island","thunder","gull","gull2",
            "wind","ruins","ocean","goku-punch","goku-kick","goku-shot","goku-beam",
            "vegeta-punch","vegeta-kick","vegeta-shot","vegeta-beam");
    private final Function<String,Voice> loader;
    private final MusicPlayer score;
    private boolean islandLoaded;
    public void loadIsland() {
        if(islandLoaded) return;
        islandLoaded=true;
        for(String name:ISLAND) load(loader,name,"/res/modern/sound/"+name+".wav");
        for(String name:List.of("night","city")) load(loader,name,"/res/music/"+name+".wav");
        levels(musicLevel,effectLevel);
    }
    private Voice music,ambient;

    public void home() { soundtrack("home"); }
    public void selection() { soundtrack("select"); }

    public void match(MatchConfig config) {
        soundtrack(config.mode()==MatchConfig.Mode.SURVIVAL ? "survival"
                : config.stage().name().toLowerCase(Locale.ROOT));
        ambience(config.stage());
    }

    public void result(Outcome outcome) {
        if(outcome==Outcome.DRAW) setMusic(null);
        else soundtrack(outcome==Outcome.P1 ? "win" : "loss");
    }

    private void soundtrack(String name) {
        stopAmbience();
        if(music!=null) {
            run(music,music::stop);
            music=null;
        }
        if(enabled && musicLevel>0) score.play(name);
    }

    public void ambience(StageId stage) {
        stopAmbience();
        if(!enabled || musicLevel==0) return;
        String id=switch(stage) {
            case MAP0 -> voices.containsKey("night") ? "night" : "wind";
            case MAP1 -> voices.containsKey("city") ? "city" : "ruins";
            case MAP2 -> "ocean";
            case MAP3 -> "island";
        };
        Voice next=voices.get(id);
        if(next!=null && next!=music) {
            ambient=next;
            run(next,()->next.start(true));
        }
    }

    private void stopAmbience() {
        Voice old=ambient;
        ambient=null;
        if(old!=null) run(old,old::stop);
    }

    public void shout(FighterDef fighter,Action action) {
        if(!islandLoaded || !enabled || effectLevel==0) return;
        String move=switch(action) {
            case Punch -> "punch";
            case Kick -> "kick";
            case Skill -> "shot";
            case Kame -> "beam";
            default -> null;
        };
        if(move!=null) playEffect(fighter.id+"-"+move);
    }
    private boolean enabled = true;
    private int musicLevel=100, effectLevel=100;

    public AudioBus(Function<String, Voice> loader) {
        this.loader=loader;
        score=new MusicPlayer(loader);
        for (String id : List.of("menu", "s17", "s26", "s27"))
            load(loader, id, "/res/UI/SoundUI/" + id + ".wav");
        for (String id : List.of("backmusic", "kiBlast", "kame"))
            load(loader, id, "/res/sounds/" + id + ".wav");
        for (String name : List.of("goku", "vegeta"))
            for (String hit : List.of("punch", "kick", "getHit"))
                load(loader, name + "/" + hit, "/res/sounds/character/" + name + "/" + hit + ".wav");
    }

    private void load(Function<String, Voice> loader, String id, String path) {
        try {
            Voice voice = loader.apply(path);
            if (voice != null) voices.put(id, voice);
        } catch (RuntimeException ex) {
            System.err.println("Bỏ qua âm thanh " + path + " (" + ex.getMessage() + ")");
        }
    }

    public static AudioBus open() {
        if (Boolean.getBoolean("dragon.mute")) return new AudioBus(path -> null);
        return new AudioBus(path -> {
            try (var input = AudioSystem.getAudioInputStream(AssetStore.url(path))) {
                Clip clip = AudioSystem.getClip();
                try {
                    clip.open(input);
                } catch (Exception e) {
                    clip.close();
                    throw e;
                }
                return new Voice() {
                    public void start(boolean loop) {
                        clip.setFramePosition(0);
                        if (loop) clip.loop(Clip.LOOP_CONTINUOUSLY);
                        else clip.start();
                    }
                    public void volume(int level) {
                        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                            var gain=(FloatControl)clip.getControl(FloatControl.Type.MASTER_GAIN);
                            float db=level==0 ? gain.getMinimum() : (float)(20*Math.log10(level/100.0));
                            gain.setValue(Math.clamp(db,gain.getMinimum(),gain.getMaximum()));
                        } else if (clip.isControlSupported(FloatControl.Type.VOLUME)) {
                            var control=(FloatControl)clip.getControl(FloatControl.Type.VOLUME);
                            control.setValue(Math.clamp(level/100f,control.getMinimum(),control.getMaximum()));
                        }
                    }
                    public void stop() { clip.stop(); }
                    public void close() { clip.close(); }
                };
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        });
    }

    private void run(Voice voice, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            voices.values().remove(voice);
            effects.remove(voice);
            if (voice == music) music = null;
            if (voice == ambient) ambient = null;
            try { voice.close(); } catch (RuntimeException ignored) {}
            System.err.println("Tắt kênh lỗi " + ex);
        }
    }

    public void levels(int musicLevel,int effectLevel) {
        this.musicLevel=musicLevel;
        this.effectLevel=effectLevel;
        score.volume(musicLevel);
        if (musicLevel==0) setMusic(null);
        if (effectLevel==0) stopEffects();
        for (var entry : Map.copyOf(voices).entrySet()) {
            boolean background=LOOPS.contains(entry.getKey());
            Voice voice=entry.getValue();
            run(voice,()->voice.volume(background ? musicLevel : effectLevel));
        }
    }

    public void playEffect(String id) {
        if (id.startsWith("nappa/") || id.startsWith("nappa-")) id="goku"+id.substring("nappa".length());
        if (id.startsWith("android18/") || id.startsWith("android18-")) id="goku"+id.substring("android18".length());
        if (id.startsWith("beerus/") || id.startsWith("beerus-")) id="goku"+id.substring("beerus".length());
        if (id.startsWith("kame-sennin/") || id.startsWith("kame-sennin-")) id="goku"+id.substring("kame-sennin".length());
        if (id.startsWith("buu/") || id.startsWith("buu-")) id="goku"+id.substring(3);
        if (id.startsWith("cell/") || id.startsWith("cell-")) id="goku"+id.substring(4);
        if (id.startsWith("frieza/") || id.startsWith("frieza-")) id="goku"+id.substring(6);
        if (id.startsWith("piccolo/") || id.startsWith("piccolo-")) id="goku"+id.substring(7);
        if (id.startsWith("gohan/") || id.startsWith("gohan-")) id="goku"+id.substring(5);
        Voice voice = voices.get(id);
        if (!enabled || effectLevel==0 || voice == null || voice == music || voice == ambient) return;
        if (effects.remove(voice)) run(voice, voice::stop);
        if (effects.size() >= 8) {
            Voice oldest = effects.removeFirst();
            run(oldest, oldest::stop);
        }
        if (voices.containsKey(id)) {
            effects.addLast(voice);
            run(voice, () -> voice.start(false));
        }
    }

    public void setMusic(String id) {
        score.stop();
        stopAmbience();
        Voice next = enabled && musicLevel>0 ? voices.get(id) : null;
        if (music == next) return;
        if (music != null) run(music, music::stop);
        music = next;
        if (next != null) run(next, () -> next.start(true));
    }

    public void stopEffects() {
        while (!effects.isEmpty()) {
            Voice voice = effects.removeFirst();
            run(voice, voice::stop);
        }
    }

    public void setEnabled(boolean value) {
        enabled = value;
        if (!enabled) {
            stopEffects();
            setMusic(null);
        }
    }

    public void close() {
        setEnabled(false);
        score.close();
        for (var voice : List.copyOf(voices.values())) {
            try { voice.close(); } catch (RuntimeException ex) { System.err.println(ex); }
        }
        voices.clear();
    }
}
