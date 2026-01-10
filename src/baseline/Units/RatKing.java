package baseline.Units;
import baseline.Creature;
import battlecode.common.*;
import baseline.Helpers.Comms;
import baseline.Utils.Encoder;
import baseline.Utils.RNG;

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
        if (rc.getRoundNum() == 1) Comms.initGlobalArray(rc);
        ratKingIdx = Comms.addRatKings(robot, rc.getLocation().x, rc.getLocation().y);
        System.out.println(ratKingIdx);
        this.state = RatState.SPAWN;
    }

    @Override
    public void turn() throws GameActionException {
        System.out.println(Comms.readSymmetry(rc));

        Comms.editPair(rc, ratKingIdx, rc.getLocation().x, rc.getLocation().y);
        senseNearby();
        boolean running = runAwayFromCats();

        // if (canSummon()) summonRatKing(15, 15);

        communicate();
        for (Message message: messages) addLocation(message.getBytes());
        
        switch (state) {
            case SPAWN -> {
                if (!running)
                    manageSpawning();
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
            MapLocation mapCenter = new MapLocation(mapData.mapWidth / 2, mapData.mapHeight / 2);
            MapLocation bestSpawnLoc = null;
            double bestScore = Double.NEGATIVE_INFINITY;

            for (int dx = -2; dx <= 2; dx++) {
                for (int dy = -2; dy <= 2; dy++) {
                    if (Math.abs(dx) != 2 && Math.abs(dy) != 2) {
                        continue;
                    }

                    MapLocation spawnLoc = myCenter.translate(dx, dy);
                    
                    if (rc.canBuildRat(spawnLoc)) {
                        int distToCenter = spawnLoc.distanceSquaredTo(mapCenter);
                        double score = -distToCenter;
                        // increase constant to favor non-center spwans more
                        score += RNG.rng.nextDouble() * 10;

                        if (score > bestScore) {
                            bestScore = score;
                            bestSpawnLoc = spawnLoc;
                        }
                    }
                }
            }
            if (bestSpawnLoc != null) {
                rc.buildRat(bestSpawnLoc);
                return;
            }
        }
    }
    
    private boolean runAwayFromCats() throws GameActionException {
        if (cats.length > 0) {
            spawnBaitRat();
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

    private int lastSpawnedBait = -100;
    private void spawnBaitRat() throws GameActionException {
        if (rc.getRoundNum() - lastSpawnedBait > 6) {
            MapLocation catLoc = null;
            if (cats.length != 0) {
                catLoc = cats[0].getLocation();
            }
            if (catLoc == null)
                return;
            rc.turn(rc.getLocation().directionTo(catLoc));
            Direction d = rc.getLocation().directionTo(catLoc);
            d = d.rotateRight();
            System.out.println(rc.getLocation().add(d).add(d));
            if (rc.canBuildRat(rc.getLocation().add(d).add(d))) {
                rc.buildRat(rc.getLocation().add(d).add(d));
                lastSpawnedBait = rc.getRoundNum();
            }
            else if (rc.canBuildRat(rc.getLocation().add(d.rotateLeft().rotateLeft()).add(d.rotateLeft().rotateLeft()))) {
                rc.buildRat(rc.getLocation().add(d.rotateLeft().rotateLeft()).add(d.rotateLeft().rotateLeft()));
                lastSpawnedBait = rc.getRoundNum();
            }
        }
    }
}