import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import src.ui.MovesScreen;
import src.combat.*;

class MovesScreenTest {
    @Test void rowsComeFromMoveSets() {
        var rows=MovesScreen.rows();
        assertEquals(6,rows.size());
        assertEquals(List.of("Hồi đạn Ki (tick)","60","60","30","60","60","60","60","60","60","60","60"),List.of(rows.get(2)));
        assertEquals(List.of("Chiêu bắt đầu (tick)","10","24","30","60","1","60","44","15","18","1","30"),List.of(rows.get(3)));
        assertEquals(List.of("Sát thương mỗi nhịp","5","6","5","9","6","25","0","0","9","5","18"),List.of(rows.get(5)));
    }

    @Test void survivalRulesFollowConstants() {
        assertTrue(MovesScreen.survivalRules().contains("hồi 20 máu"));
        assertTrue(MovesScreen.survivalRules().contains("24 tick"));
    }

    @Test void everyFighterHasOnePairOfSkills() {
        var lines=MovesScreen.skills();
        assertEquals(2*FighterDef.values().length,lines.size());
        for(var fighter:FighterDef.values()) {
            var kit=Kit.of(fighter);
            int matches=0;
            for(int i=0;i<lines.size();i+=2)
                if(lines.get(i).contains(kit.skillName()) &&
                   lines.get(i+1).contains(kit.ultimateName())) matches++;
            assertEquals(1,matches,fighter.name());
        }
    }

    @Test void movesScreenListsBothSkills() {
        var skills=String.join(" ",MovesScreen.skills());
        for(String label:List.of("Masenko","Bộc phát tiềm năng","Super Saiyan","Kamehameha","Niềm kiêu hãnh Saiyan","Final Flash","Tái sinh Namek","Makankosappo","Death Beam","Death Ball","Hấp thụ","Vụ nổ hoàn hảo","Tái tạo","Biến thành kẹo","Đậu thần","Mafuba","Giant Storm","Break Cannon","Liên hoàn đạn Ki","Accel Dance","Quả cầu hủy diệt","Hakai","50 Ki","100 Ki"))
            assertTrue(skills.contains(label),label);
    }
}
