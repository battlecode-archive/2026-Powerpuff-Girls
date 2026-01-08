package baseline.Units;
import baseline.Creature;
import battlecode.common.*;

public class RatKing extends Creature {
    // ADJUSTABLE VARIABLES
    // prevents king from starving
    static final int SAFETY_BUFFER_ROUNDS = 50;
    // prevents overspending on new rats
    // 110 is about 40 rats
    static final int MAX_COST_CAP = 110;
    // Constants from spec
    static final int KING_UPKEEP = 3;

    public RatKing(RobotController robot) throws GameActionException {
        super(robot);
        // Start in spawn state
        this.state = RatState.SPAWN;
    }

    @Override
    public void turn() throws GameActionException {
        switch (state) {
            case SPAWN -> {
                manageSpawning();
            }
            case EXPLORE -> {
                // Move to a better location if discovered
            }
            default -> {
                manageSpawning();
            }
        }
    }
    private void manageSpawning() throws GameActionException {
        int currentSpawnCost = rc.getCurrentRatCost();
        int safetyReserves = SAFETY_BUFFER_ROUNDS * KING_UPKEEP;
        int currentCheese = rc.getGlobalCheese();

        // Decision Logic
        boolean wealthyEnough = currentCheese > (currentSpawnCost + safetyReserves);
        boolean armyNotTooBig = currentSpawnCost < MAX_COST_CAP;

        if (rc.isActionReady() && wealthyEnough && armyNotTooBig) {
            MapLocation myCenter = rc.getLocation();
            for (int dx = -2; dx <= 2; dx++) {
                for (int dy = -2; dy <= 2; dy++) {
                    if (Math.abs(dx) != 2 && Math.abs(dy) != 2) {
                        continue;
                    }

                    MapLocation spawnLoc = myCenter.translate(dx, dy);
                    
                    if (rc.canBuildRat(spawnLoc)) {
                        rc.buildRat(spawnLoc);
                        return;
                    }
                }
            }
        }

    }
        
}
