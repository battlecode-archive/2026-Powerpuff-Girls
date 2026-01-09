package baseline.Units;
import baseline.Creature;
import battlecode.common.*;
import baseline.Helpers.Comms;
import baseline.Utils.Encoder;

public class RatKing extends Creature {
    // ADJUSTABLE VARIABLES
    // prevents king from starving
    static final int SAFETY_BUFFER_ROUNDS = 70;
    // prevents overspending on new rats
    // 110 is about 40 rats
    static final int MAX_COST_CAP = 110;
    // Constants from spec
    static final int KING_UPKEEP = 3;

    static final int SHARED_ARRAY_SLOTS = 64;

    static int mineIdx = 10;
    Message[] messages;

    int ratKingIdx;

    public RatKing(RobotController robot) throws GameActionException {
        super(robot);
        Comms.initSharedArray(rc);
        ratKingIdx = Comms.addRatKings(robot, rc.getLocation().x, rc.getLocation().y);
        System.out.println(ratKingIdx);
        this.state = RatState.SPAWN;
    }

    @Override
    public void turn() throws GameActionException {
        Comms.editPair(rc, ratKingIdx, rc.getLocation().x, rc.getLocation().y);
        senseNearby();
        runAwayFromCats();
        if (canSummon())
            summonRatKing(15, 15);

        communicate();
        if (messages.length > 0) {
            addLocation(messages[0].getBytes());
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

    public void addLocation(int coords) throws GameActionException {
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
            if (closestCat != null) {
                nav.oppositeBugNav(mapData, closestCat.getLocation());
            }
            return true;
        } return false;
    }

    private boolean canSummon() throws GameActionException {
        int[] summonLocInts = Comms.readSummonLoc(rc);
        return (summonLocInts[0] == 1023 && summonLocInts[1] == 1023);
    }

    private void summonRatKing(int x, int y) throws GameActionException {
        int summonAtRatCount = 30;
        int ratCount = (rc.getCurrentRatCost() - 10) / 10 * 4;
        if (ratCount >= summonAtRatCount) {
            Comms.writeToSummon(rc, x, y);
        }
    }
}