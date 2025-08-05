public enum GameMode {
    PVP("You vs Your Friend"),
    PVB("You vs Stitch"),
    BVP("Stitch vs You"),
    BVB("Stitch vs Stitch");

    private final String displayName;

    GameMode(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}