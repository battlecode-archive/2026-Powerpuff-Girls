package baseline.Units;
import baseline.Creature;
import battlecode.common.*;
import baseline.Helpers.Comms;
import baseline.Utils.Encoder;

public class RatKing extends Creature {
    // ADJUSTABLE VARIABLES
    // prevents king from starving
    static final int SAFETY_BUFFER_ROUNDS = 50;
    // prevents overspending on new rats
    // 110 is about 40 rats
    static final int MAX_COST_CAP = 110;
    // Constants from spec
    static final int KING_UPKEEP = 3;

    static final int SHARED_ARRAY_SLOTS = 64;

    static int mineIdx = 10;
    Message[] messages;

    public RatKing(RobotController robot) throws GameActionException {
        super(robot);
        // Start in spawn state
        this.state = RatState.SPAWN;
    }

    @Override
    public void turn() throws GameActionException {
        senseNearby();
        runAwayFromCats();

        if (rc.getRoundNum() == 1) { Comms.initSharedArray(rc); }
        communicate();
        if (messages.length > 0) {
            addMineLocation(messages[0].getBytes());
        }
        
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

    public void addMineLocation(int coords) throws GameActionException {
        int[] cheeseMineInts = Comms.readCheeseMines(rc);
        Comms.addToGlobalArray(rc, coords);
    }
    private void communicate() {
        messages = rc.readSqueaks(rc.getRoundNum() - 1);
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
    
    private boolean runAwayFromCats() throws GameActionException {
        if (cats.length > 0) {
            RobotInfo closestCat = null;
            int closestDist = Integer.MAX_VALUE;
            for (RobotInfo cat : cats) {
                int dist = rc.getLocation().distanceSquaredTo(cat.location);
                if (dist < closestDist) {
                    closestDist = dist;
                    closestCat = cat;
                }
            }
            if (closestCat != null && rc.isMovementReady()) {
                Direction awayDir = closestCat.location.directionTo(rc.getLocation());
                if (rc.canMove(awayDir)) rc.move(awayDir);
            }
            return true;
        } return false;
    }
}