package net.fusejna;

public enum FlockCommand {
    GET_LOCK, SET_LOCK, SET_LOCK_WRITE;
    public static final int F_GETLK = 5;
    public static final int F_SETLK = 6;
    public static final int F_SETLKW = 7;

    public static FlockCommand fromBits(long bits) {
        return switch ((int) bits) {
            case F_GETLK -> GET_LOCK;
            case F_SETLK -> SET_LOCK;
            case F_SETLKW -> SET_LOCK_WRITE;
            default -> null;
        };
    }

    public long getBits() {
        return switch (this) {
            case GET_LOCK -> F_GETLK;
            case SET_LOCK -> F_SETLK;
            case SET_LOCK_WRITE -> F_SETLKW;
        };
    }
}
