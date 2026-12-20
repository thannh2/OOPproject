package src.ui;

import src.combat.*;
import static src.combat.Tuning.*;

public record FighterInfo(int hp,int walk,int punch,int kick,int shot,double multiplier,
                          String skill,String ultimate,String trait,String first,String second,
                          String weakness,String tip) {
    public static FighterInfo of(FighterDef id) {
        var f=new FighterState(id,0,1);
        var m=f.moves;
        String trait,first,second,weakness,tip;
        switch(id) {
            case GOKU -> {
                trait="Cân bằng công và thủ";
                first="Trong "+BUFF_TICKS+" tick, lực ×"+SUPER_DAMAGE+", tốc độ ×"+SUPER_WALK+".";
                second=m.beamDamage()+" HP/nhịp, làm chậm "+SLOW_TICKS+" tick. Đỡ vẫn mất "+KAME_CHIP+"%.";
                weakness="Hụt thể lực khi hết biến hình.";
                tip="Áp sát khi biến hình. Lùi lại trước khi hiệu lực kết thúc.";
            }
            case VEGETA -> {
                trait="Đá vào thủ hao lực ×"+VEGETA_KICK_DRAIN;
                first="Bào thủ ×"+PRIDE_DRAIN+", trúng hồi "+PRIDE_HEAL+" HP. Nhận sát thương ×"+PRIDE_RECEIVED+".";
                second=m.beamDamage()+" HP/nhịp, phá thủ. Nhịp đầu gây choáng "+FLASH_STUN+" tick.";
                weakness="Dễ bị phản công khi tăng lực.";
                tip="Ép đối thủ thủ bằng đạn Ki rồi áp sát đá.";
            }
            case GOHAN -> {
                trait="Bị đánh nhận "+f.fighter.kiOnHit()+" Ki";
                first=m.beamLength()+" px, "+m.beamDamage()+" HP/nhịp. Làm chậm "+SLOW_TICKS+" tick.";
                second="Miễn choáng "+RAGE_TICKS+" tick. Càng mất máu càng mạnh.";
                weakness="Masenko có tầm ngắn.";
                tip="Dùng Masenko để giữ đối thủ trong tầm đá.";
            }
            case PICCOLO -> {
                trait="Tầm đấm +"+id.reachBonus()+" px";
                first="Hồi "+REGEN_HP+" HP mỗi "+REGEN_INTERVAL+" tick trong "+REGEN_TICKS+" tick. Đi ×"+REGEN_WALK_MUL+".";
                second="Tụ "+m.beamStart()+" tick, "+m.beamDamage()+" HP/nhịp. Xuyên thủ hoàn toàn.";
                weakness="Bị đánh sẽ ngắt hồi máu.";
                tip="Đẩy đối thủ ra xa trước khi hồi máu hoặc tụ tia.";
            }
            case FRIEZA -> {
                trait="Đạn nhanh "+m.shotSpeed()+" px/tick";
                first=m.beamLength()+" px, "+m.beamDamage()+" HP, ngắt tụ và hồi. Choáng "+DEATH_BEAM_STUN+" tick.";
                second="Cầu gây "+DEATH_BALL_DAMAGE+" HP, choáng "+DEATH_BALL_STUN+" tick. Đỡ mất "+DEATH_BALL_CHIP+"%.";
                weakness="Nhảy né cầu bay chậm.";
                tip="Giữ khoảng cách và chờ đối thủ tụ chiêu để bắn tia.";
            }
            case CELL -> {
                trait="Đánh trúng +"+CELL_EXTRA_KI+" Ki";
                first="Hút "+ABSORB_PERCENT+"% sát thương thành máu trong "+ABSORB_TICKS+" tick.";
                second=EXPLOSION_RADIUS+" px, "+m.beamDamage()+" HP xuyên thủ. Tự mất "+EXPLOSION_COST+" HP, còn ít nhất 1.";
                weakness="Nhảy hoặc rời vùng nổ.";
                tip="Dồn đối thủ vào góc để hạn chế đường thoát.";
            }
            case BUU -> {
                trait="Nhiều máu, đi ×"+BUU_WALK;
                first="Hồi ngay "+BUU_HEAL+" HP, tự khựng "+BUU_STUN+" tick.";
                second=CANDY_LENGTH+" px, khóa "+CANDY_TICKS+" tick. Chạm kẹo hồi "+BUU_HEAL+" HP và giải phép.";
                weakness="Chậm, dễ bị ép sau khi hồi.";
                tip="Tiến sát trước khi hóa kẹo để kịp chạm đối thủ.";
            }
            case KAME_SENNIN -> {
                trait="Phản đòn trong "+SENNIN_PARRY_WINDOW+" tick";
                first="Tụ "+SENZU_TICKS+" tick, hồi "+SENZU_HP+" HP và "+SENZU_STAMINA/10+" thể lực.";
                second="Tầm "+MAFUBA_LENGTH+" px, xóa Ki và cấm chiêu "+SILENCE_TICKS+" tick.";
                weakness="Trúng đòn khi tụ mất đậu.";
                tip="Dành Mafuba cho lúc đối thủ sắp đầy Ki.";
            }
            case NAPPA -> {
                trait="Đấm, đá không bị đấm ngắt";
                first="Sau "+STORM_TICK+" tick, nổ tại vị trí cũ của đối thủ, "+STORM_DAMAGE+" HP.";
                second=CANNON_PULSES+" nhịp × "+CANNON_DAMAGE+" HP. Đẩy thủ "+CANNON_PUSH+" px.";
                weakness="Hở "+CANNON_RECOVERY+" tick sau tia.";
                tip="Dùng cột nổ khi đối thủ đứng yên tụ chiêu.";
            }
            case ANDROID18 -> {
                trait="Hồi lực ×"+ANDROID_REGEN+", đấm tốn "+ANDROID_PUNCH_COST/10.0+" lực";
                first=BARRAGE_COUNT+" viên × "+BARRAGE_DAMAGE+" HP, cách nhau "+BARRAGE_INTERVAL+" tick.";
                second="Lao "+DANCE_RANGE+" px, "+DANCE_HITS+" đòn tổng "+DANCE_DAMAGE+" HP. Đỡ sẽ ngắt.";
                weakness="Lao hụt hở "+DANCE_RECOVERY+" tick.";
                tip="Bắn loạt đạn ép thủ, chờ đối thủ thả thủ rồi lao vào.";
            }
            case BEERUS -> {
                trait="Phản đòn "+BEERUS_PARRY_WINDOW+" tick, hồi "+BEERUS_REFUND/10+" lực";
                first="Cầu "+ORB_SPEED+" px/tick, "+ORB_DAMAGE+" HP, chậm "+ORB_SLOW+" tick. Đỡ được.";
                second="Tụ "+HAKAI_START+" tick, "+HAKAI_RANGE+" px, "+HAKAI_DAMAGE+" HP. Khóa hồi lực "+HAKAI_LOCK+" tick.";
                weakness="Hakai ngắn, có thể phản đòn.";
                tip="Làm chậm bằng cầu rồi áp sát dùng Hakai.";
            }
            default -> throw new IllegalArgumentException(id.name());
        }
        return new FighterInfo(id.maxHp(),f.walkSpeed(),DMG_PUNCH,DMG_KICK,m.shotDamage(),f.damageMul(),
                f.kit.skillName()+" · "+SKILL_COST+" Ki",f.kit.ultimateName()+" · "+ULT_COST+" Ki",
                trait,first,second,weakness,tip);
    }

    String stats() { return hp+" HP    ·    Đi "+walk+" px/tick"; }
    String damage() { return "Đấm "+punch+"    Đá "+kick+"    Đạn Ki "+shot; }
}
