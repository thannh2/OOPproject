import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.app.MatchConfig.StageId;
import src.assets.FighterCatalog;
import src.combat.FighterDef;

class CatalogTest {
    @Test void rosterOrder() {
        assertEquals(List.of("Goku","Piccolo","Vegeta","Kame Sennin","Frieza","Buu","Cell","Gohan","Nappa","Android 18","Beerus","Chưa công bố"),
                FighterCatalog.ROSTER.stream().map(FighterCatalog.Slot::name).toList());
        for (int i=0;i<12;i++) {
            var expected=i==0?FighterDef.GOKU:i==1?FighterDef.PICCOLO:i==2?FighterDef.VEGETA:i==3?FighterDef.KAME_SENNIN:i==4?FighterDef.FRIEZA:i==5?FighterDef.BUU:i==6?FighterDef.CELL:i==7?FighterDef.GOHAN:i==8?FighterDef.NAPPA:i==9?FighterDef.ANDROID18:i==10?FighterDef.BEERUS:null;
            assertEquals(expected,FighterCatalog.ROSTER.get(i).fighter(),"slot "+i);
        }
        var expected=new java.util.HashMap<>(Map.of(0,FighterDef.GOKU,1,FighterDef.PICCOLO,2,FighterDef.VEGETA,3,FighterDef.KAME_SENNIN,4,FighterDef.FRIEZA,5,FighterDef.BUU,6,FighterDef.CELL,7,FighterDef.GOHAN,8,FighterDef.NAPPA,9,FighterDef.ANDROID18));
        expected.put(10,FighterDef.BEERUS);
        assertEquals(expected,FighterCatalog.PLAYABLE);
    }

    @Test void stagePaths() {
        String[] labels={"Thảo nguyên đêm","Thành phố đổ nát","Biển xanh","Đảo Kame"};
        for (var stage:StageId.values()) {
            assertEquals("/res/imagesUI/map/map"+stage.ordinal()+".gif",stage.image());
            assertEquals(labels[stage.ordinal()],stage.label());
        }
    }
}
