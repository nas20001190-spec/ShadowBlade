package be.nassim.shadowblade.world;

public enum BreakableType {
    CRATE('C', 8f),
    FUSE_BOX('F', 10f);

    private final char symbol;
    private final float noiseRadius;

    BreakableType(char symbol, float noiseRadius) {
        this.symbol = symbol;
        this.noiseRadius = noiseRadius;
    }

    public float getNoiseRadius() {
        return noiseRadius;
    }

    public static BreakableType fromSymbol(char c) {
        for (BreakableType type : values()) {
            if (type.symbol == c) return type;
        }
        return null;
    }
}
