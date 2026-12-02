package ubcr.distance;

/**
 * Turns a client's render distance into the distances the server uses for that player.
 *
 * <p>A vanilla client only sends its render distance, never a simulation distance, so both values
 * are derived from it. The only limits are the ones Paper's API enforces ({@code 2..32}).
 */
final class DistanceRules {

    /** Lowest and highest value Paper accepts for a player's view and simulation distance. */
    static final int MIN = 2;
    static final int MAX = 32;

    private DistanceRules() {
    }

    /** Simulation distance: the player's render distance. */
    static int simulation(int clientRenderDistance) {
        return clamp(clientRenderDistance);
    }

    /** View distance: the player's render distance. */
    static int view(int clientRenderDistance) {
        return clamp(clientRenderDistance);
    }

    private static int clamp(int value) {
        return Math.max(MIN, Math.min(MAX, value));
    }
}
