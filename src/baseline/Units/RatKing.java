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
        if (runAwayFromCats()) {
            return;
        }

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

                if (tryMove(awayDir)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean tryMove(Direction dir) throws GameActionException {
        if (rc.canMove(dir)) {
            rc.move(dir);
            return true;
        }
        if (rc.canMove(dir.rotateLeft())) {
            rc.move(dir.rotateLeft());
            return true;
        }
        if (rc.canMove(dir.rotateRight())) {
            rc.move(dir.rotateRight());
            return true;
        }
        return false;
    }


    // coords should be a combination of x and y 
    // ex. 10, 01 -> 1001
    // ex. 00, 01 -> 0001
    // ex. 03, 30 -> 0330
    public void addMineLocation(int coords) throws GameActionException {
        String str = Integer.toString(coords);
        String[] parts = str.split("");
        String x = "";
        String y = "";
        boolean addY = true;
        for (int i = parts.length - 1; i >= 0; i--) {
            if (y.length() >= 2 && addY) {
                addY = false;
            }
            if (addY)
                y = parts[i] + y;
            else
                x = parts[i] + x;
        }
        y = "0" + y;
        x = "0" + x;
        
        int numX = Integer.parseInt(x);
        int numY = Integer.parseInt(y);

        // make sure we don't crash if array is full
        if (mineIdx >= SHARED_ARRAY_SLOTS - 1) {
            return;
        }

        for (int i = 10; i < mineIdx; i += 2) {
            if (rc.readSharedArray(i) == numX && rc.readSharedArray(i + 1) == numY)
                return;
        }
        rc.writeSharedArray(mineIdx, numX);
        rc.writeSharedArray(mineIdx + 1, numY);
        mineIdx += 2;  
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
        
}
