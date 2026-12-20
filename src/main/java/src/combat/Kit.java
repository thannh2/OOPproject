package src.combat;

import src.ai.Observation;
import src.input.InputFrame.Button;
import static src.combat.Tuning.*;

public interface Kit {
    String skillName();
    String ultimateName();
    void buff(FighterState self);
    default Button beamButton() { return Button.BEAM; }
    default int beamCost() { return beamButton()==Button.BEAM?ULT_COST:SKILL_COST; }
    MoveSet beam();
    int beamHeight();
    void onBeamHit(FighterState target,boolean firstPulse);
    void onBeamBlocked(FighterState target);

    Button cpuWants(Observation view);

    private static Button choose(Observation v,Effect.Kind buff,boolean opening) {
        if (opening && v.self().ki()>=ULT_COST && v.cooldown()<=1 && v.distance()<=BEAM_LENGTH)
            return Button.BEAM;
        return v.self().ki()>=SKILL_COST && v.distance()<=CPU_SKILL_RANGE && !v.self().effects().contains(buff)
                ? Button.SKILL : null;
    }

    Kit GOKU=new Kit() {
        private final MoveSet moves=new MoveSet.Goku();
        public Button cpuWants(Observation v) {
            var opponent=v.other();
            boolean recovering=switch(opponent.action()) {
                case Punch -> opponent.age()>=PUNCH_END;
                case Kick -> opponent.age()>=KICK_END;
                case Kame -> opponent.age()>=MoveSet.of(opponent.fighter()).beamEnd();
                default -> false;
            };
            return choose(v,Effect.Kind.SUPER,recovering);
        }
        public String skillName() { return "Super Saiyan"; }
        public String ultimateName() { return "Kamehameha"; }
        public void buff(FighterState self) { self.add(new Effect(Effect.Kind.SUPER,BUFF_TICKS)); }
        public MoveSet beam() { return moves; }
        public int beamHeight() { return KAME_HEIGHT; }
        public void onBeamHit(FighterState target,boolean firstPulse) {
            target.add(new Effect(Effect.Kind.SLOW,SLOW_TICKS));
        }
        public void onBeamBlocked(FighterState target) {}
    };

    Kit VEGETA=new Kit() {
        private final MoveSet moves=new MoveSet.Vegeta();
        public Button cpuWants(Observation v) {
            return choose(v,Effect.Kind.PRIDE,v.otherGuarding());
        }
        public String skillName() { return "Niềm kiêu hãnh Saiyan"; }
        public String ultimateName() { return "Final Flash"; }
        public void buff(FighterState self) { self.add(new Effect(Effect.Kind.PRIDE,BUFF_TICKS)); }
        public MoveSet beam() { return moves; }
        public int beamHeight() { return FLASH_HEIGHT; }
        public void onBeamHit(FighterState target,boolean firstPulse) {
            if (firstPulse && !target.has(Effect.Kind.RAGE)) target.stun=Math.max(target.stun,FLASH_STUN);
        }
        public void onBeamBlocked(FighterState target) { target.stamina=0; }
    };

    Kit GOHAN=new Kit() {
        private final MoveSet moves=new MoveSet.Gohan();
        public Button cpuWants(Observation v) {
            if (v.self().ki()>=ULT_COST && !v.self().effects().contains(Effect.Kind.RAGE)) return Button.BEAM;
            return v.self().ki()>=SKILL_COST && v.cooldown()<=1 && !v.otherGuarding()
                    && v.distance()<=MASENKO_LENGTH ? Button.SKILL : null;
        }
        public String skillName() { return "Masenko"; }
        public String ultimateName() { return "Bộc phát tiềm năng"; }
        public Button beamButton() { return Button.SKILL; }
        public void buff(FighterState self) { self.add(new Effect(Effect.Kind.RAGE,RAGE_TICKS)); }
        public MoveSet beam() { return moves; }
        public int beamHeight() { return KAME_HEIGHT; }
        public void onBeamHit(FighterState target,boolean firstPulse) {
            target.add(new Effect(Effect.Kind.SLOW,SLOW_TICKS));
        }
        public void onBeamBlocked(FighterState target) {}
    };

    Kit PICCOLO=new Kit() {
        private final MoveSet moves=new MoveSet.Piccolo();
        public Button cpuWants(Observation v) {
            if (v.self().ki()>=ULT_COST && v.cooldown()<=1 && v.distance()<=BEAM_LENGTH)
                return Button.BEAM;
            return v.self().ki()>=SKILL_COST && v.self().hp()<MAX_HP && v.distance()>=CPU_REGEN_RANGE
                    && !v.self().effects().contains(Effect.Kind.REGEN) ? Button.SKILL : null;
        }
        public String skillName() { return "Tái sinh Namek"; }
        public String ultimateName() { return "Makankosappo"; }
        public void buff(FighterState self) { self.add(new Effect(Effect.Kind.REGEN,REGEN_TICKS)); }
        public MoveSet beam() { return moves; }
        public int beamHeight() { return MAKANKO_HEIGHT; }
        public void onBeamHit(FighterState target,boolean firstPulse) {}
        public void onBeamBlocked(FighterState target) {}
    };

    Kit SENNIN=new Kit() {
        private final MoveSet moves=new MoveSet.Sennin();
        public String skillName() { return "Đậu thần"; }
        public String ultimateName() { return "Mafuba"; }
        public MoveSet beam() { return moves; }
        public int beamHeight() { return KAME_HEIGHT; }
        public void onBeamHit(FighterState target,boolean firstPulse) {
            target.ki=0;
            target.add(new Effect(Effect.Kind.SILENCE,SILENCE_TICKS));
        }
        public void onBeamBlocked(FighterState target) {}
        public void buff(FighterState self) {
            // The channel resolves only after contacts on its final tick.
        }
        public Button cpuWants(Observation v) {
            if (v.self().ki()>=ULT_COST && v.cooldown()<=1 && !v.otherGuarding() && v.distance()<=MAFUBA_LENGTH)
                return Button.BEAM;
            return v.self().ki()>=SKILL_COST && v.self().hp()<=SENNIN_HP-SENZU_HP && v.distance()>=SENZU_RANGE
                    ? Button.SKILL : null;
        }
    };

    Kit BEERUS=new Kit() {
        private final MoveSet moves=new MoveSet.Beerus();
        public String skillName() { return "Quả cầu hủy diệt"; }
        public String ultimateName() { return "Hakai"; }
        public MoveSet beam() { return moves; }
        public int beamHeight() { return KAME_HEIGHT; }
        public void onBeamHit(FighterState target,boolean firstPulse) {
            target.add(new Effect(Effect.Kind.NO_REGEN,HAKAI_LOCK));
        }
        public void onBeamBlocked(FighterState target) {}
        public void buff(FighterState self) {
            int radius=ORB_SIZE/2;
            self.ball.launch(self.x+64+self.direction*radius-radius,self.y+55-radius,self.direction,ORB_SPEED);
        }
        public Button cpuWants(Observation v) {
            if (v.self().ki()>=ULT_COST && v.cooldown()<=1 && v.distance()<=HAKAI_RANGE)
                return Button.BEAM;
            return v.self().ki()>=SKILL_COST && !v.otherGuarding() && v.distance()<=ORB_RANGE ? Button.SKILL : null;
        }
    };

    Kit ANDROID18=new Kit() {
        private final MoveSet moves=new MoveSet.Android18();
        public String skillName() { return "Liên hoàn đạn Ki"; }
        public String ultimateName() { return "Accel Dance"; }
        public MoveSet beam() { return moves; }
        public int beamHeight() { return 0; }
        public void onBeamHit(FighterState target,boolean firstPulse) {}
        public void onBeamBlocked(FighterState target) {}
        public void buff(FighterState self) {}
        public Button cpuWants(Observation v) {
            if (v.otherGuarding()) return null;
            if (v.self().ki()>=ULT_COST && v.cooldown()<=1 && v.distance()<=DANCE_RANGE)
                return Button.BEAM;
            return v.self().ki()>=SKILL_COST && v.distance()<=BARRAGE_RANGE ? Button.SKILL : null;
        }
    };

    Kit NAPPA=new Kit() {
        private final MoveSet moves=new MoveSet.Nappa();
        public String skillName() { return "Giant Storm"; }
        public String ultimateName() { return "Break Cannon"; }
        public MoveSet beam() { return moves; }
        public int beamHeight() { return CANNON_HEIGHT; }
        public void onBeamHit(FighterState target,boolean firstPulse) {}
        public void onBeamBlocked(FighterState target) {}
        public void buff(FighterState self) { self.stormAge=1; }
        public Button cpuWants(Observation v) {
            if (v.self().ki()>=ULT_COST && v.cooldown()<=1 && v.distance()<=CANNON_LENGTH)
                return Button.BEAM;
            return v.self().ki()>=SKILL_COST && v.distance()<=STORM_RANGE ? Button.SKILL : null;
        }
    };

    Kit BUU=new Kit() {
        private final MoveSet moves=new MoveSet.Buu();
        public String skillName() { return "Tái tạo"; }
        public String ultimateName() { return "Biến thành kẹo"; }
        public MoveSet beam() { return moves; }
        public int beamHeight() { return KAME_HEIGHT; }
        public void onBeamHit(FighterState target,boolean firstPulse) {
            target.enter(src.entity.Action.Idle);
            target.add(new Effect(Effect.Kind.CANDY,CANDY_TICKS));
        }
        public void onBeamBlocked(FighterState target) {}
        public void buff(FighterState self) {
            self.healBuu();
            self.stun=BUU_STUN;
        }
        public Button cpuWants(Observation v) {
            if (v.self().ki()>=ULT_COST && v.cooldown()<=1 && !v.otherGuarding() && v.distance()<=CANDY_LENGTH)
                return Button.BEAM;
            return v.self().ki()>=SKILL_COST && v.self().hp()<=BUU_HP-BUU_HEAL && v.distance()>=CANDY_LENGTH
                    ? Button.SKILL : null;
        }
    };

    Kit CELL=new Kit() {
        private final MoveSet moves=new MoveSet.Cell();
        public String skillName() { return "Hấp thụ"; }
        public String ultimateName() { return "Vụ nổ hoàn hảo"; }
        public MoveSet beam() { return moves; }
        public int beamHeight() { return 2*EXPLOSION_RADIUS; }
        public void onBeamHit(FighterState target,boolean firstPulse) {}
        public void onBeamBlocked(FighterState target) {}
        public void buff(FighterState self) { self.add(new Effect(Effect.Kind.ABSORB,ABSORB_TICKS)); }
        public Button cpuWants(Observation v) {
            if (v.self().ki()>=ULT_COST && v.cooldown()<=1 && v.distance()<=EXPLOSION_RADIUS)
                return Button.BEAM;
            return v.self().ki()>=SKILL_COST && !v.self().effects().contains(Effect.Kind.ABSORB)
                    ? Button.SKILL : null;
        }
    };

    Kit FRIEZA=new Kit() {
        private final MoveSet moves=new MoveSet.Frieza();
        public String skillName() { return "Death Beam"; }
        public String ultimateName() { return "Death Ball"; }
        public Button beamButton() { return Button.SKILL; }
        public MoveSet beam() { return moves; }
        public int beamHeight() { return DEATH_BEAM_HEIGHT; }
        public void onBeamHit(FighterState target,boolean firstPulse) {
            if (!target.has(Effect.Kind.RAGE)) target.stun=Math.max(target.stun,DEATH_BEAM_STUN);
        }
        public void onBeamBlocked(FighterState target) {}
        public void buff(FighterState self) {
            int radius=DEATH_BALL_SIZE/2;
            self.ball.launch(self.x+64+self.direction*radius-radius,self.y+120-DEATH_BALL_SIZE,
                    self.direction,DEATH_BALL_SPEED);
        }
        public Button cpuWants(Observation v) {
            if (v.self().ki()>=ULT_COST) return Button.BEAM;
            return v.self().ki()>=SKILL_COST && v.cooldown()<=1 && !v.otherGuarding()
                    && v.distance()<=DEATH_BEAM_LENGTH ? Button.SKILL : null;
        }
    };

    static Kit of(FighterDef fighter) {
        return switch (fighter) {
            case GOKU -> GOKU;
            case PICCOLO -> PICCOLO;
            case KAME_SENNIN -> SENNIN;
            case BEERUS -> BEERUS;
            case ANDROID18 -> ANDROID18;
            case NAPPA -> NAPPA;
            case BUU -> BUU;
            case CELL -> CELL;
            case FRIEZA -> FRIEZA;
            case GOHAN -> GOHAN;
            case VEGETA -> VEGETA;
        };
    }
}
