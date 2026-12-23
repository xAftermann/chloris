/*
 * Chloris
 * woldan wno91x xafterman xaeonn
 * Copyright 2026. All rights reserved.
 *
 * The life of the jaws of the Venus flytrap.
 * In: what touched it, then the end of each phase. Out: the next phase, its length and how the jaws stand.
 * OPEN, then SNAP over 6 ticks, four quarters of DIGEST, OPENING, RESTING and OPEN again. A player only gets MISS.
 * INVARIANT: every phase but OPEN has a length above zero and leads back to OPEN, a trap can never get stuck.
 * INVARIANT: the order of the constants is the number in the block state, new ones go to the end.
 */
package woldan.chloris.core;

public enum TrapPhase {
    OPEN(0), SNAP_HALF(1), SNAP_SHUT(2), DIGEST_1(3), DIGEST_2(2), DIGEST_3(3), DIGEST_4(2), OPENING(1), RESTING(0),
    MISS_HALF(1), MISS_SHUT(2);

    private static final TrapPhase[] ALL = values();
    public static final int LAST = ALL.length - 1;

    /** 0 open, 1 half shut, 2 shut, 3 shut with a full belly. Digestion goes back and forth between the last two. */
    public final int jaws;

    TrapPhase(int jaws) {
        this.jaws = jaws;
    }

    public static TrapPhase of(int number) {
        return ALL[number];
    }

    public boolean digesting() {
        return this == DIGEST_1 || this == DIGEST_2 || this == DIGEST_3 || this == DIGEST_4;
    }

    /** What an open trap does when something touches it. All other phases ignore the touch. */
    public TrapPhase touched(boolean prey) {
        return this != OPEN ? this : prey ? SNAP_HALF : MISS_HALF;
    }

    public TrapPhase next() {
        return switch (this) {
            case OPEN, RESTING -> OPEN;
            case SNAP_HALF -> SNAP_SHUT;
            case SNAP_SHUT -> DIGEST_1;
            case DIGEST_1 -> DIGEST_2;
            case DIGEST_2 -> DIGEST_3;
            case DIGEST_3 -> DIGEST_4;
            case DIGEST_4, MISS_SHUT -> OPENING;
            case OPENING -> RESTING;
            case MISS_HALF -> MISS_SHUT;
        };
    }

    /** Whether the step from this phase to the next one leaves nutrient dew behind. */
    public boolean leavesDew() {
        return this == DIGEST_4;
    }

    /** Length in ticks. digest is the length of the whole meal, rest the pause before the trap snaps again. */
    public int ticks(int digest, int rest) {
        return switch (this) {
            case OPEN -> 0;
            case SNAP_HALF, MISS_HALF -> 2;
            case SNAP_SHUT -> 4;
            case MISS_SHUT, OPENING -> 12;
            case RESTING -> Math.max(1, rest);
            default -> Math.max(1, digest / 4);
        };
    }
}
