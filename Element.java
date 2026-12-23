package dev.orbes;

public enum Element {
    FUEGO("fuego", 30, 6, 0.30),
    AGUA("agua", 36, 5, 0.28),
    TIERRA("tierra", 48, 5, 0.23),
    VIENTO("viento", 26, 5, 0.38);

    public final String id;
    public final double health, damage, speed;

    Element(String id, double health, double damage, double speed) {
        this.id = id;
        this.health = health;
        this.damage = damage;
        this.speed = speed;
    }

    /** Fuego > Viento > Tierra > Agua > Fuego */
    public boolean beats(Element other) {
        return switch (this) {
            case FUEGO -> other == VIENTO;
            case VIENTO -> other == TIERRA;
            case TIERRA -> other == AGUA;
            case AGUA -> other == FUEGO;
        };
    }
}
