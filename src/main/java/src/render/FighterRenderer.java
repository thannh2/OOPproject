package src.render;

import java.awt.*;
import src.entity.Action;
import src.ui.Theme;
import java.awt.image.BufferedImage;
import src.combat.*;
import src.assets.AssetStore;
import src.entity.character.Character;
import src.entity.character.Goku;
import src.entity.character.Gohan;
import src.entity.character.Vegeta;

public final class FighterRenderer {
    private final DeviceImages images=new DeviceImages(32);
    private final Character goku = new Goku();
    private final Character gohan = new Gohan();
    private static final class GohanSsj extends Goku {
        static final GohanSsj INSTANCE=new GohanSsj();
        private GohanSsj() { super("gohan-ssj"); }
    }
    private static final class Sennin extends Goku {
        static final Sennin INSTANCE=new Sennin();
        private Sennin() { super("kame-sennin"); }
    }
    private static final class Beerus extends Goku {
        static final Beerus INSTANCE=new Beerus();
        private Beerus() { super("beerus"); }
    }
    private static final class Android18 extends Goku {
        static final Android18 INSTANCE=new Android18();
        private Android18() { super("android18"); }
    }
    private static final class Nappa extends Goku {
        static final Nappa INSTANCE=new Nappa();
        private Nappa() { super("nappa"); }
    }
    private static final class Buu extends Goku {
        static final Buu INSTANCE=new Buu();
        private Buu() { super("buu"); }
    }
    private static final class Cell extends Goku {
        static final Cell INSTANCE=new Cell();
        private Cell() { super("cell"); }
    }
    private static final class Frieza extends Goku {
        static final Frieza INSTANCE=new Frieza();
        private Frieza() { super("frieza"); }
    }
    private final Character piccolo = new src.entity.character.Piccolo();
    private final Character vegeta = new Vegeta();

    static {
        for(var fighter:FighterDef.values()) for(boolean left:new boolean[]{false,true}) {
            arena(fighter.id,"basic",left,"TouchedSimple_1");
            arena(fighter.id,"basic",left,"TouchedMedium_1");
        }
    }

    private Character character(FighterDef fighter) {
        return switch(fighter) {
            case GOKU -> goku;
            case KAME_SENNIN -> Sennin.INSTANCE;
            case BEERUS -> Beerus.INSTANCE;
            case ANDROID18 -> Android18.INSTANCE;
            case NAPPA -> Nappa.INSTANCE;
            case BUU -> Buu.INSTANCE;
            case CELL -> Cell.INSTANCE;
            case FRIEZA -> Frieza.INSTANCE;
            case PICCOLO -> piccolo;
            case GOHAN -> gohan;
            case VEGETA -> vegeta;
        };
    }

    public BufferedImage sprite(FrameState f) {
        boolean rage=f.fighter()==FighterDef.GOHAN && f.effects().contains(Effect.Kind.RAGE);
        Character c=rage?GohanSsj.INSTANCE:character(f.fighter());
        boolean left = f.direction() < 0;
        int age = Math.max(0, f.age()-1);
        if (rage || f.fighter()==FighterDef.BEERUS || f.fighter()==FighterDef.ANDROID18 || f.fighter()==FighterDef.NAPPA || f.fighter()==FighterDef.KAME_SENNIN || f.fighter()==FighterDef.BUU || f.fighter()==FighterDef.CELL || f.fighter()==FighterDef.PICCOLO || f.fighter()==FighterDef.FRIEZA) {
            String folder="/res/hd/"+(rage?"gohan-ssj":f.fighter().id)+"/";
            if (f.fighter()==FighterDef.BEERUS && f.action()==Action.Kame) {
                int pose=f.age()<Tuning.HAKAI_START ? 1+f.age()*3/Tuning.HAKAI_START
                        : f.age()<=Tuning.HAKAI_START*3/2 ? 4 : 3;
                return AssetStore.image(folder+(left?"r":"")+"kame"+pose+".png");
            }
            if (f.fighter()==FighterDef.ANDROID18 && !f.guarding()) {
                String pose=switch(f.action()) {
                    case Buff -> age%Tuning.BARRAGE_INTERVAL<Tuning.BARRAGE_INTERVAL/2?"regen":"kiBlast1";
                    case Kame -> f.age()<Tuning.DANCE_TICKS?"kame2":f.age()>Tuning.DANCE_END?
                            (f.age()<=Tuning.DANCE_END+Tuning.DANCE_RECOVERY/3?"kame1":"idle"):
                            (f.age()-Tuning.DANCE_TICKS)/Tuning.DANCE_INTERVAL%2==0?"kame4":"kame3";
                    default -> null;
                };
                if (pose!=null) return AssetStore.image(folder+(left?"r":"")+pose+".png");
            }
            if (f.fighter()==FighterDef.NAPPA && f.action()==Action.Kame) {
                int end=Kit.NAPPA.beam().beamEnd();
                String pose=f.age()<Tuning.CANNON_START/2?"kame1":f.age()<Tuning.CANNON_START?"kame3":
                        f.age()<=end?"kame4":f.age()<=end+Tuning.CANNON_RECOVERY/3?"kame2":"idle";
                return AssetStore.image(folder+(left?"r":"")+pose+".png");
            }
            if (f.fighter()==FighterDef.KAME_SENNIN && f.action()==Action.Kame) {
                int phase=age/Tuning.MAFUBA_START;
                int pose=switch (phase) {
                    case 0 -> 1+f.age()*3/Tuning.MAFUBA_START;
                    case 1 -> 4;
                    case 2 -> 3;
                    default -> 2;
                };
                return AssetStore.image(folder+(left?"r":"")+"kame"+pose+".png");
            }
            if (f.guarding() || f.action()==Action.Buff) {
                String pose=f.guarding()?"guard":rage?"buff":f.fighter()==FighterDef.FRIEZA?"ball":f.fighter()==FighterDef.CELL?"absorb":"regen";
                return AssetStore.image(folder+(left?"r":"")+pose+".png");
            }
            if ((f.action()==Action.Left || f.action()==Action.Right) && age/8%2==1)
                return AssetStore.image(folder+(f.action()==Action.Left?"left":"right")+"_2.png");
        }
        boolean powered=f.effects().contains(Effect.Kind.SUPER) || f.effects().contains(Effect.Kind.PRIDE);
        if (!rage && (powered || f.guarding() || f.action()==Action.Hit || f.action()==Action.Kame || f.action()==Action.Buff)) {
            boolean goku=Kit.of(f.fighter())==Kit.GOKU;
            String pose;
            if (f.guarding()) pose=f.blockTicks()==0?"Block_1":"Def_"+(1+(Tuning.BLOCK_POSE-f.blockTicks())*4/Tuning.BLOCK_POSE);
            else pose=switch(f.action()) {
                case Buff -> age<6?"KiCharge1_"+(1+age/3):age<18?"KiCharge2_"+(1+(age-6)/3):"KiCharge3_1";
                case Kame -> beamPose(goku,powered,f.age());
                case Idle -> age/16%2==0?"Idle_1":"Idle_3";
                case Left,Right -> "Rush_1";
                case Up -> "Jump1_2";
                case Down -> "Fall_1";
                case Hit -> f.stun()>0?"TouchedMedium_1":"TouchedSimple_1";
                case Lose -> goku?"Loose_3":"Loose_5";
                case Skill -> age<3?"KiBlast1_1":goku?"KiBlast1_3":"KiBlast1_2";
                case Punch -> (goku?"HandAttack1_":"HandAttack_")+(1+age/(Tuning.PUNCH_TICKS/4)%4);
                case Kick -> (goku?"JumpKick1_":"KickAttack2_")+(1+age/(Tuning.KICK_TICKS/4)%4);
            };
            String form=powered && (f.action()!=Action.Buff || age>=18)?"S1":"basic";
            var image=arena(f.fighter().id,form,left,pose);
            if (image==null && f.fighter()==FighterDef.GOHAN && powered)
                image=arena("goku",form,left,pose);
            if (image!=null) return image;
            if (f.guarding()) return left?c.ridle:c.idle;
        }
        return switch (f.action()) {
            case Buff, Idle -> age/16%2 == 0 ? (left ? c.ridle : c.idle) : (left ? c.ridle2 : c.idle2);
            case Up -> left ? c.rup : c.up1;
            case Down -> left ? c.rdown : c.down1;
            case Left -> c.left1;
            case Right -> c.right1;
            case Hit -> left ? c.rgetHit : c.getHit;
            case Lose -> left ? c.rlose2 : c.lose2;
            case Skill -> age<3 ? (left ? c.rkiBlast1 : c.kiBlast1) : (left ? c.rkiBlast2 : c.kiBlast2);
            case Punch -> switch (age/(Tuning.PUNCH_TICKS/4)) {
                case 0 -> left ? c.rpunch1 : c.punch1;
                case 1 -> left ? c.rpunch2 : c.punch2;
                case 2 -> left ? c.rpunch3 : c.punch3;
                default -> left ? c.rpunch4 : c.punch4;
            };
            case Kick -> switch (age/(Tuning.KICK_TICKS/4)) {
                case 0 -> left ? c.rkick1 : c.kick1;
                case 1 -> left ? c.rkick2 : c.kick2;
                case 2 -> left ? c.rkick3 : c.kick3;
                default -> left ? c.rkick4 : c.kick4;
            };
            case Kame -> switch (f.fighter()==FighterDef.GOHAN && f.age()>=Tuning.MASENKO_START && f.age()<=Tuning.MASENKO_END ? 2 : age/15) {
                case 0 -> left ? c.rkame1 : c.kame1;
                case 1 -> left ? c.rkame2 : c.kame2;
                case 2 -> left ? c.rkame3 : c.kame3;
                default -> left ? c.rkame4 : c.kame4;
            };
        };
    }

    private static BufferedImage arena(String id,String form,boolean left,String pose) {
        String path="/res/hd/arena/"+id+"/"+form+"/"+(left?"r":"")+id+pose+".png";
        return AssetStore.class.getResource(path)==null?null:AssetStore.image(path);
    }

    private static String beamPose(boolean goku,boolean powered,int tick) {
        if (goku) {
            if (powered) return "MegaKameha_"+(tick<Tuning.KAME_START?1+tick/3:
                    tick<=Tuning.KAME_END?9+(tick-Tuning.KAME_START)/6:14);
            return "Kamehameha_"+(tick<Tuning.KAME_START?1+tick/5:tick<=Tuning.KAME_END?6+(tick-Tuning.KAME_START)/6:10);
        }
        if (powered) return "BigBang_"+(tick<Tuning.FLASH_START?1+tick/8:5+(tick-Tuning.FLASH_START)/8);
        return "FinalFlash_"+(tick<Tuning.FLASH_START?1+tick/6:tick<=Tuning.FLASH_END?6+(tick-Tuning.FLASH_START)/6:11);
    }

    public void idle(Graphics2D g,int seat,int x,int y) {
        draw(g,new FrameState(seat==1?FighterDef.GOKU:FighterDef.VEGETA,x,y,
                seat==1?1:-1,100,0,Tuning.STAMINA_MAX,src.entity.Action.Idle,0));
    }

    public void draw(Graphics2D g, FrameState f) {
        if (f.effects().contains(Effect.Kind.CANDY)) {
            int x=f.x()+64,y=f.y()+93;
            g.setColor(new Color(0xffb535));
            for (int d : new int[]{-1,1})
                g.fillPolygon(new int[]{x+12*d,x+34*d,x+34*d},new int[]{y,y-15,y+15},3);
            g.setColor(new Color(0xde246c));
            g.fillOval(x-20,y-20,40,40);
            g.setColor(Color.WHITE);
            g.fillArc(x-17,y-17,34,34,45,55);
            g.fillArc(x-17,y-17,34,34,225,55);
            return;
        }
        var image=sprite(f);
        images.draw(g,image, f.x(), f.y(), 128,120);
        var c=character(f.fighter());
        if (f.guarding() && (image==c.idle || image==c.ridle)) {
            g.setColor(Theme.BLUE);
            g.setStroke(new BasicStroke(5));
            g.drawArc(f.x()+34+30*f.direction(),f.y()+12,60,96,f.direction()>0?-72:108,144);
        }
        if (f.stun()>0 && f.hp()>0) {
            for(int i=0;i<3;i++) {
                double angle=i*2*Math.PI/3+f.stun()*.12;
                Theme.center(g,"★",f.x()+64+(int)(35*Math.cos(angle)),f.y()+17+(int)(7*Math.sin(angle)),18,Theme.GOLD);
            }
        }
    }
}
