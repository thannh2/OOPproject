package src.entity.character;

import src.assets.AssetStore;

public class Vegeta extends Character {
    public Vegeta() {
        getImage();
    }

    public void getImage() {
        up1 = AssetStore.image("/res/hd/vegeta/vegetaUp.png");
        down1 = AssetStore.image("/res/hd/vegeta/vegetaDown.png");
        left1 = AssetStore.image("/res/hd/vegeta/vegetaLeft.png");
        right1 = AssetStore.image("/res/hd/vegeta/vegetaRight.png");
        idle = AssetStore.image("/res/hd/vegeta/vegetaIdle.png");
        idle2 = AssetStore.image("/res/hd/vegeta/vegetaIdle2.png");
        punch1 = AssetStore.image("/res/hd/vegeta/vegetaPunch1.png");
        punch2 = AssetStore.image("/res/hd/vegeta/vegetaPunch2.png");
        punch3 = AssetStore.image("/res/hd/vegeta/vegetaPunch3.png");
        punch4 = AssetStore.image("/res/hd/vegeta/vegetaPunch4.png");
        kick1 = AssetStore.image("/res/hd/vegeta/vegetaKick1.png");
        kick2 = AssetStore.image("/res/hd/vegeta/vegetaKick2.png");
        kick3 = AssetStore.image("/res/hd/vegeta/vegetaKick3.png");
        kick4 = AssetStore.image("/res/hd/vegeta/vegetaKick4.png");

        kiBlast1 = AssetStore.image("/res/hd/vegeta/KiBlast1.png");
        kiBlast2 = AssetStore.image("/res/hd/vegeta/KiBlast2.png");

        kame1 = AssetStore.image("/res/hd/vegeta/kame1.png");
        kame2 = AssetStore.image("/res/hd/vegeta/kame2.png");
        kame3 = AssetStore.image("/res/hd/vegeta/kame3.png");
        kame4 = AssetStore.image("/res/hd/vegeta/kame4.png");

        //reverse image
        rup = AssetStore.image("/res/hd/vegeta/rup.png");
        rdown = AssetStore.image("/res/hd/vegeta/rdown.png");
        ridle = AssetStore.image("/res/hd/vegeta/ridle.png");
        ridle2 = AssetStore.image("/res/hd/vegeta/ridle2.png");
        rpunch1 = AssetStore.image("/res/hd/vegeta/rpunch1.png");
        rpunch2 = AssetStore.image("/res/hd/vegeta/rpunch2.png");
        rpunch3 = AssetStore.image("/res/hd/vegeta/rpunch3.png");
        rpunch4 = AssetStore.image("/res/hd/vegeta/rpunch4.png");
        rkick1 = AssetStore.image("/res/hd/vegeta/rkick1.png");
        rkick2 = AssetStore.image("/res/hd/vegeta/rkick2.png");
        rkick3 = AssetStore.image("/res/hd/vegeta/rkick3.png");
        rkick4 = AssetStore.image("/res/hd/vegeta/rkick4.png");

        rkiBlast1 = AssetStore.image("/res/hd/vegeta/rKiBlast1.png");
        rkiBlast2 = AssetStore.image("/res/hd/vegeta/rKiBlast2.png");

        rkame1 = AssetStore.image("/res/hd/vegeta/rkame1.png");
        rkame2 = AssetStore.image("/res/hd/vegeta/rkame2.png");
        rkame3 = AssetStore.image("/res/hd/vegeta/rkame3.png");
        rkame4 = AssetStore.image("/res/hd/vegeta/rkame4.png");

        //get hit and lose
        getHit = AssetStore.image("/res/hd/vegeta/getHit.png");
        lose2 = AssetStore.image("/res/hd/vegeta/lose2.png");

        rgetHit = AssetStore.image("/res/hd/vegeta/rgetHit.png");
        rlose2 = AssetStore.image("/res/hd/vegeta/rlose2.png");
    }
}
