package pl.creators.totempop;

public enum TotemAnimation {
    VANILLA("Vanilla"),
    SPIN("Wir"),
    DROP("Spadanie z góry"),
    FALL("Upadek w dół"),
    ZOOM("Zbliżenie"),
    SHAKE("Trzęsienie"),
    SLIDE("Wjazd z boku"),
    FLIP("Obrót 3D"),
    PULSE("Bicie serca"),
    JUMP("Wyskok z dołu"),
    RANDOM("Losowa");

    public final String label;

    TotemAnimation(String label) {
        this.label = label;
    }

    public TotemAnimation next() {
        TotemAnimation[] v = values();
        return v[(ordinal() + 1) % v.length];
    }

    public static TotemAnimation byName(String name) {
        for (TotemAnimation a : values()) {
            if (a.name().equalsIgnoreCase(name)) return a;
        }
        return VANILLA;
    }
}
