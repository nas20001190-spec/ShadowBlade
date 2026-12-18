package be.nassim.shadowblade.world;

public enum LootType {
    COIN('$', 25),
    GOLD('G', 50),
    DIAMOND('*', 200);

    private final char symbol;
    private final int value;

    LootType(char symbol, int value) {
        this.symbol = symbol;
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static LootType fromSymbol(char c) {
        for (LootType type : values()) {
            if (type.symbol == c) return type;
        }
        return null;
    }
}
