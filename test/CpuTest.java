import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.app.MatchConfig.Mode;
import src.ai.*;
import src.combat.*;
import src.input.InputFrame;
import java.util.Set;
import static src.input.InputFrame.Button.*;
import static src.input.InputFrame.EMPTY;
import static src.combat.FighterDef.*;
class CpuTest {
    @Test void levels() { assertNotNull(Mode.valueOf("CPU_EASY")); }
    @Test void repeatableWithReactionDelay() {
        var m=src.app.MatchConfig.DEFAULT.newMatch();
        m.p1.y=m.p2.y=535;
        var view=src.ai.Observation.forSeat(m,2);
        for(boolean easy:new boolean[]{true,false}) {
            var a=new src.ai.CpuController(123,easy);
            var b=new src.ai.CpuController(123,easy);
            for(int i=1;i<=200;i++) {
                var decision=a.decide(view);
                assertEquals(b.decide(view),decision);
                if(i<(easy?30:12)) assertEquals(src.input.InputFrame.EMPTY,decision);
                assertFalse(decision.pressed().contains(src.input.InputFrame.Button.BEAM));
            }
        }
    }

    @Test void ignoresHumanSecondSeatAndResets() {
        var session=new src.app.MatchSession(Mode.CPU_NORMAL,17);
        var game=src.app.MatchConfig.DEFAULT.newMatch();
        var forced=new src.input.InputFrame(1,java.util.Set.of(src.input.InputFrame.Button.BEAM),java.util.Set.of());
        assertEquals(src.input.InputFrame.EMPTY,session.second(game,forced));
        assertEquals(forced,new src.app.MatchSession().second(game,forced));
        game.p2.ki=99;
        game.p2.y=535;
        game.p2.stun=30;
        for(int i=0;i<24;i++) game.step(src.input.InputFrame.EMPTY,session.second(game,forced));
        assertEquals(1000,game.p2.x);
        assertEquals(99,game.p2.ki);
        assertEquals(src.input.InputFrame.EMPTY,new src.app.MatchSession(Mode.CPU_NORMAL,17).second(game,forced));
    }

    @Test void standardFramesFollowKitAndReactionDelay() {
        // Seed 123, Vegeta facing a periodically guarding opponent. Only movement persists.
        checkFrames(new CpuController(123,false),12,"J<U<P<<P<BJJJ<P<<PSPSJJJK<SU<P<SPJJSSBSPSSPJJJ<PBK<BP<PJJP<P");
        checkFrames(new CpuController(123,24),24,"JS<PBJ<<PPJJ<UP<J<BP<SJPKB<JPP<SJJUSS<JUSSSKK<<<UJ<<SUJJ<<PP");
        checkFrames(new CpuController(123,21),21,"UB<SBU<<JJJ<B<BU<B<JJSB<UB<B<UJ<JSUBS<BUBJSBUUSSBUUBJJJUB<<U");
        checkFrames(new CpuController(123,18),18,"<US<J<UJ<PJP<<PJP<JPBPS<P<J<SJ<PS<U<BSSPSB<JP<K<JK<K<<J<PS<J");
        checkFrames(new CpuController(123,15),15,"BPJPPPBBPPJPKJUPJPPKBJPPJKKJUPPPJKUJPPJKPUUJPKJPUUPKKPPUUJKK");
        checkFrames(new CpuController(123,12),12,"J<U<P<<P<BJJJ<P<<PSPSJJJK<SU<P<SPJJSSBSPSSPJJJ<PBK<BP<PJJP<P");
        checkFrames(new CpuController(123,9),9,"<S<UJ<<<KJJ<<UPJ<SKP<J<PU<<<KPSBJPB<SSBPSB<JK<<<JPS<<JJS<<PJ");
        checkFrames(new CpuController(123,8),8,"<K<<K<J<<KJP<JB<PJSPSJ<<JSPBJP<PS<UJPSSPSUSJP<J<BUJK<SJ<BJ<P");
    }

    private static void checkFrames(CpuController cpu,int reaction,String decisions) {
        var m=new MatchEngine(FighterDef.GOKU,FighterDef.VEGETA);
        m.p1.y=m.p2.y=Motion.FLOOR;
        var expected=InputFrame.EMPTY;
        for(int tick=1;tick<=reaction*decisions.length();tick++) {
            m.p1.x=tick%5<2?952:400;
            m.p2.ki=tick%7<2?Tuning.KI_MAX:0;
            var view=new Observation(m.p2.frame(),m.p1.frame(),new Box(800,570,60,20),tick%11<3?1:0,false,tick%13<4,0);
            if(tick%reaction==0) {
                char code=decisions.charAt(tick/reaction-1);
                expected=switch(code) {
                    case '<','>' -> new InputFrame(code=='<'?-1:1,Set.of(),Set.of());
                    default -> new InputFrame(0,Set.of(switch(code) {
                        case 'P' -> InputFrame.Button.PUNCH;
                        case 'K' -> InputFrame.Button.KICK;
                        case 'S' -> InputFrame.Button.SHOT;
                        case 'J' -> InputFrame.Button.JUMP;
                        case 'B' -> InputFrame.Button.BEAM;
                        case 'U' -> InputFrame.Button.SKILL;
                        default -> throw new AssertionError(code);
                    }),Set.of());
                };
            }
            assertEquals(expected,cpu.decide(view),"reaction="+reaction+" tick="+tick);
            if(expected.axis()==0) expected=InputFrame.EMPTY;
        }
    }

    @Test void beginnerBeatsEasyMuchMoreOften() {
        checkAdvantage(24);
    }

    @Test void beginnerAdvantageHoldsAcross120Seeds() {
        checkAdvantage(120);
    }

    private static void checkAdvantage(int samples) {
        for(var player:new CpuScenario.Player[]{CpuScenario.Player.CONTINUOUS,CpuScenario.Player.BURST}) {
            int advantage=0;
            for(int seed=0;seed<samples;seed++) {
                boolean swap=seed%2==0;
                if(CpuScenario.play(true,player,swap,seed).humanWon()) advantage++;
                if(CpuScenario.play(false,player,swap,seed).humanWon()) advantage--;
            }
            assertTrue(advantage*3>=samples,player+" advantage="+advantage);
        }
    }

    @Test void cpuGuardsIncomingKick() {
        var result=CpuScenario.incomingMelee(false,KICK);
        assertTrue(result.guards()>=50,result.toString());
        assertTrue(result.parries()>0 && result.parries()<result.guards(),result.toString());
    }

    @Test void easyRarelyGuards() {
        var result=CpuScenario.incomingMelee(true,KICK);
        assertTrue(result.guards()>0 && result.guards()<=25,result.toString());
        assertEquals(0,result.parries());
    }

    private static InputFrame decision(MatchEngine m,int seat) {
        var cpu=new CpuController(123,false);
        var view=Observation.forSeat(m,seat);
        for(int i=1;i<12;i++) cpu.decide(view);
        return cpu.decide(view);
    }

    @Test void cpuRetreatsWhenTired() {
        var m=new MatchEngine(GOKU,VEGETA);
        m.p1.y=m.p2.y=Motion.FLOOR;
        m.p2.x=160;
        m.p1.stamina=m.p2.stamina=299;
        m.step(decision(m,1),decision(m,2));
        assertTrue(m.p1.x<100 && m.p2.x>160);
        assertEquals(300,m.p1.stamina);
        assertEquals(300,m.p2.stamina);
    }

    @Test void vegetaTransformsInRange() {
        var m=new MatchEngine(GOKU,VEGETA);
        m.p1.y=m.p2.y=Motion.FLOOR;
        m.p2.x=401;
        m.p1.ki=m.p2.ki=50;
        assertFalse(decision(m,2).pressed().contains(SKILL));
        m.p2.x=400;
        m.step(decision(m,1),decision(m,2));
        assertTrue(m.p2.has(Effect.Kind.PRIDE));
        assertTrue(m.p1.has(Effect.Kind.SUPER));
        m.p2.ki=50;
        for(int i=0;i<20;i++) m.step(EMPTY,EMPTY);
        assertFalse(decision(m,2).pressed().contains(SKILL));
    }

    @Test void ultimatesExploitGuardAndRecovery() {
        var m=new MatchEngine(GOKU,VEGETA);
        m.p1.y=m.p2.y=Motion.FLOOR;
        m.p1.ki=m.p2.ki=100;
        assertFalse(decision(m,2).pressed().contains(BEAM));
        m.step(new InputFrame(0,Set.of(),Set.of(),true),EMPTY);
        assertTrue(decision(m,2).pressed().contains(BEAM));
        m.step(EMPTY,new InputFrame(0,Set.of(KICK),Set.of()));
        assertFalse(decision(m,1).pressed().contains(BEAM));
        for(int i=1;i<17;i++) m.step(EMPTY,EMPTY);
        assertTrue(decision(m,1).pressed().contains(BEAM));
    }

    @Test void cpuDoesNotTurtle() {
        var a=new CpuController(123,false);
        var b=new CpuController(456,false);
        var m=new MatchEngine(GOKU,VEGETA);
        int first=0,second=0;
        for(int i=0;i<3600;i++) {
            if(m.outcome()!=MatchEngine.Outcome.ACTIVE) m=new MatchEngine(GOKU,VEGETA);
            m.step(a.decide(Observation.forSeat(m,1)),b.decide(Observation.forSeat(m,2)));
            if(m.p1.guard.guarding()) first++;
            if(m.p2.guard.guarding()) second++;
        }
        assertTrue(first<1440 && second<1440,first+"/"+second);
    }

    @Test void fastPunchDoesNotTurnEveryBlockIntoParry() {
        assertEquals(0,CpuScenario.incomingMelee(true,PUNCH).parries());
        int normal=CpuScenario.incomingMelee(false,PUNCH).parries();
        assertTrue(normal>0 && normal<40,"parries="+normal);
    }

    @Test void attacksGuardOnlyWithinReach() {
        var guard=new InputFrame(0,Set.of(),Set.of(),true);
        for(int gap:new int[]{87,88,89}) {
            var m=new MatchEngine(GOKU,VEGETA);
            m.p1.y=m.p2.y=Motion.FLOOR;
            m.p2.x=m.p1.x+gap;
            m.step(guard,EMPTY);
            var attack=decision(m,2);
            assertTrue(attack.pressed().contains(gap<88?KICK:PUNCH),"gap="+gap);
            m.step(guard,attack);
            for(int t=1;t<13;t++) m.step(guard,EMPTY);
            assertEquals(1,m.snapshot().hits2());
        }
    }
}
