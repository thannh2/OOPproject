package src.entity.character;

import src.assets.AssetStore;

public class Goku extends Character {
    public Goku() {
        this("goku");
    }

    protected Goku(String folder) {
        this.folder = "/res/hd/" + folder + "/";
        getImage();
    }

    private final String folder;

    public final void getImage() {
        up1 = AssetStore.image(folder + "up_1.png");
        down1 = AssetStore.image(folder + "down_1.png");
        left1 = AssetStore.image(folder + "left_1.png");
        right1 = AssetStore.image(folder + "right_1.png");
        idle = AssetStore.image(folder + "idle.png");
        idle2 = AssetStore.image(folder + "idle2.png");
        punch1 = AssetStore.image(folder + "punch1.png");
        punch2 = AssetStore.image(folder + "punch2.png");
        punch3 = AssetStore.image(folder + "punch3.png");
        punch4 = AssetStore.image(folder + "punch4.png");
        kick1 = AssetStore.image(folder + "kick1.png");
        kick2 = AssetStore.image(folder + "kick2.png");
        kick3 = AssetStore.image(folder + "kick3.png");
        kick4 = AssetStore.image(folder + "kick4.png");

        kiBlast1 = AssetStore.image(folder + "kiBlast1.png");
        kiBlast2 = AssetStore.image(folder + "kiBlast2.png");

        kame1 = AssetStore.image(folder + "kame1.png");
        kame2 = AssetStore.image(folder + "kame2.png");
        kame3 = AssetStore.image(folder + "kame3.png");
        kame4 = AssetStore.image(folder + "kame4.png");

        //reverse image
        rup = AssetStore.image(folder + "rup.png");
        rdown = AssetStore.image(folder + "rdown.png");
        ridle = AssetStore.image(folder + "ridle.png");
        ridle2 = AssetStore.image(folder + "ridle2.png");
        rpunch1 = AssetStore.image(folder + "rpunch1.png");
        rpunch2 = AssetStore.image(folder + "rpunch2.png");
        rpunch3 = AssetStore.image(folder + "rpunch3.png");
        rpunch4 = AssetStore.image(folder + "rpunch4.png");
        rkick1 = AssetStore.image(folder + "rkick1.png");
        rkick2 = AssetStore.image(folder + "rkick2.png");
        rkick3 = AssetStore.image(folder + "rkick3.png");
        rkick4 = AssetStore.image(folder + "rkick4.png");

        rkiBlast1 = AssetStore.image(folder + "rkiBlast1.png");
        rkiBlast2 = AssetStore.image(folder + "rkiBlast2.png");

        rkame1 = AssetStore.image(folder + "rkame1.png");
        rkame2 = AssetStore.image(folder + "rkame2.png");
        rkame3 = AssetStore.image(folder + "rkame3.png");
        rkame4 = AssetStore.image(folder + "rkame4.png");

        //get hit and lose
        getHit = AssetStore.image(folder + "getHit.png");
        lose2 = AssetStore.image(folder + "lose2.png");

        rgetHit = AssetStore.image(folder + "rgetHit.png");
        rlose2 = AssetStore.image(folder + "rlose2.png");
    }
}
