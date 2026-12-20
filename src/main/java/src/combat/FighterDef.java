package src.combat;

public enum FighterDef {
    GOKU("goku"), VEGETA("vegeta"), GOHAN("gohan"), PICCOLO("piccolo"), FRIEZA("frieza"), CELL("cell"), BUU("buu"), KAME_SENNIN("kame-sennin"), NAPPA("nappa"), ANDROID18("android18"), BEERUS("beerus");

    public int reachBonus() { return this==PICCOLO ? Tuning.PICCOLO_REACH : 0; }

    public int kiOnHit() { return this==ANDROID18 ? Tuning.ANDROID_KI_HIT : this==GOHAN ? Tuning.GOHAN_KI_HIT : Tuning.KI_HIT; }
    public int maxHp() {
        return switch (this) {
            case KAME_SENNIN -> Tuning.SENNIN_HP;
            case BEERUS -> Tuning.BEERUS_HP;
            case NAPPA -> Tuning.NAPPA_HP;
            case BUU -> Tuning.BUU_HP;
            case CELL -> Tuning.CELL_HP;
            case FRIEZA -> Tuning.FRIEZA_HP;
            default -> Tuning.MAX_HP;
        };
    }

    public String displayName() { return this==ANDROID18?"ANDROID 18":name().replace('_',' '); }

    public final String id;
    FighterDef(String id) { this.id = id; }
}
