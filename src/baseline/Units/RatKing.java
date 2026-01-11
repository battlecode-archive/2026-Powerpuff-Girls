package baseline.Units;
import baseline.Creature;
import battlecode.common.*;
import baseline.Helpers.Comms;
import baseline.Helpers.Global;

public class RatKing extends Creature {
    // ADJUSTABLE VARIABLES
    // prevents king from starving
    static final int SAFETY_BUFFER_ROUNDS = 70;
    // prevents overspending on new rats
    // 110 is about 40 rats
    int MAX_COST_CAP;
    static final int LOW_MAX_COST_CAP = 35;
    static final int HIGH_MAX_COST_CAP = 50;
    // Constants from spec
    static final int KING_UPKEEP = 3;

    static final int SHARED_ARRAY_SLOTS = 64;

    public static final int LOW_CHEESE_THRESHOLD = 400;
    public static final int HIGH_CHEESE_THRESHOLD = 2000;
    MapLocation mine = null;

    static int mineIdx = 10;
    Message[] messages;

    int ratKingIdx;

    public RatKing(RobotController robot) throws GameActionException {
        super(robot);
        if (rc.getRoundNum() == 1) Global.initializeGlobalArray(rc);
        MAX_COST_CAP = (LOW_MAX_COST_CAP) + (HIGH_MAX_COST_CAP - LOW_MAX_COST_CAP) * ((rc.getMapHeight() - 30) / 30);
        Global.updateGlobalArray(rc);
        ratKingIdx = Global.addRatKing(robot, rc.getLocation().x, rc.getLocation().y);
        this.state = RatState.SPAWN;
    }

    @Override
    public void turn() throws GameActionException {
        // System.out.println(Arrays.toString(Global.globalArray));
        Global.updateGlobalArray(rc);

        Global.editRatKingLoc(rc, ratKingIdx, rc.getLocation());
        rc.setIndicatorString("" + rc.getAllCheese());

        senseNearby();

        System.out.println(threatTracker.getDangerLevelEnemies());

        if (threatTracker.getDangerLevelEnemies() > 22) {
            MapLocation closestEnemyLoc = null;
            for (RobotInfo enemy: enemies) {
                if (closestEnemyLoc == null) closestEnemyLoc = enemy.getLocation();
                else if (rc.getLocation().distanceSquaredTo(enemy.getLocation()) < rc.getLocation().distanceSquaredTo(closestEnemyLoc)) 
                    closestEnemyLoc = enemy.getLocation();
            }
            if (closestEnemyLoc != null) {
                Direction toEnemy = rc.getLocation().directionTo(closestEnemyLoc);
                System.out.println(toEnemy);
                Global.writeAlarm(rc, 3 + toEnemy.getDirectionOrderNum());
                System.out.println("ALARM " + Global.readAlarm());
                spawnRatInDefense(toEnemy);
            }
            else
                Global.writeAlarm(rc, 2);
        } else if (cats.length > 0) {
            runAwayFromCats();
            spawnRatInDefense(rc.getLocation().directionTo(cats[0].getLocation()));
            Global.writeAlarm(rc, 1);
        } 
        else {
            Global.writeAlarm(rc, 0);
            moveTowardClosestMine();
        }

        // if (canSummon()) summonRatKing(15, 15);
        switch (state) {
            case RatState.SPAWN -> {
                manageSpawning();
            }
            default -> {
                manageSpawning();
                moveTowardClosestMine();
            }
        }

        // if (rc.getGlobalCheese() > 750) {
        //     placeCatTrap(Direction.NORTHEAST);
        //     placeCatTrap(Direction.NORTHWEST);
        //     placeCatTrap(Direction.SOUTHEAST);
        //     placeCatTrap(Direction.SOUTHWEST);
        //     placeRatTrap(Direction.NORTH);
        //     placeRatTrap(Direction.WEST);
        //     placeRatTrap(Direction.SOUTH);
        //     placeRatTrap(Direction.EAST);
        // }

        communicate();
        for (Message message: messages) Comms.ratKingParse(rc, message.getBytes());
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

        if (rc.isActionReady() && ((wealthyEnough && armyNotTooBig) || rc.getAllCheese() > HIGH_CHEESE_THRESHOLD)) {
            MapLocation myLoc = rc.getLocation();
            MapLocation center = new MapLocation(rc.getMapWidth() / 2, rc.getMapHeight() / 2);
            Direction toCenter = myLoc.directionTo(center);

            // Define our two groups
            Direction[] frontZone = {toCenter, toCenter.rotateLeft(), toCenter.rotateRight()};
            Direction[] backZone = {toCenter.opposite(), toCenter.rotateLeft().rotateLeft(), 
                                    toCenter.rotateRight().rotateRight(), toCenter.opposite().rotateLeft(), 
                                    toCenter.opposite().rotateRight()};

            Direction[] chosenGroup;

            if (Math.random() < 0.7) {
                chosenGroup = frontZone;
            } else {
                chosenGroup = backZone;
            }

            // 2. Try directions in the chosen group randomly
            // We use a simple loop to find the first valid spot in our preferred group
            int startIndex = (int)(Math.random() * chosenGroup.length);
            for (int i = 0; i < chosenGroup.length; i++) {
                Direction dir = chosenGroup[(startIndex + i) % chosenGroup.length];
                MapLocation spawnLoc = myLoc.add(dir).add(dir); // Convert direction to location
                
                if (rc.canBuildRat(spawnLoc)) { // Battlecode check often uses Dir
                    rc.buildRat(spawnLoc);
                    break; // Exit once spawned
                }
            }
        }
    }
    
    private void runAwayFromCats() throws GameActionException {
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
    }

    private boolean canSummon() throws GameActionException {
        int[] summonLocInts = Global.readSummonInts();
        return (summonLocInts[0] == 1023 && summonLocInts[1] == 1023);
    }

    private void summonRatKing(int x, int y) throws GameActionException {
        int summonAtRatCount = 30;
        int ratCount = (rc.getCurrentRatCost() - 10) / 10 * 4;
        if (ratCount >= summonAtRatCount) {
            Global.writeToSummon(rc, x, y);
        }
    }

    private int lastSpawnedBait = -100;
    private void spawnRatInDefense(Direction d) throws GameActionException {
        if (rc.getRoundNum() - lastSpawnedBait > 0) {
            // rc.turn(rc.getLocation().directionTo(catLoc));
            // System.out.println(rc.getLocation().add(d).add(d));
            if (rc.canBuildRat(rc.getLocation().add(d).add(d.rotateLeft()))) {
                rc.buildRat(rc.getLocation().add(d).add(d.rotateLeft()));
                lastSpawnedBait = rc.getRoundNum();
            }
            else if (rc.canBuildRat(rc.getLocation().add(d).add(d))) {
                rc.buildRat(rc.getLocation().add(d).add(d));
                lastSpawnedBait = rc.getRoundNum();
            }
            else{
                Direction right = d.rotateRight();
                Direction left = d.rotateLeft();
                for (int i = 0; i < 4; i++) {
                    MapLocation locRight = rc.getLocation().add(right).add(right);
                    if (rc.canBuildRat(locRight)) {
                        rc.buildRat(locRight);
                        lastSpawnedBait = rc.getRoundNum();
                        return;
                    }
                    MapLocation locLeft = rc.getLocation().add(left).add(left);
                    if (rc.canBuildRat(locLeft)) {
                        rc.buildRat(locLeft);
                        lastSpawnedBait = rc.getRoundNum();
                        return;
                    }
                    right = right.rotateRight();
                    left = left.rotateLeft();
                }
            }
        }
    }

    private void placeRatTrap(Direction d) throws GameActionException {
        MapLocation center = rc.getLocation().add(d).add(d);
        MapLocation left = rc.getLocation().add(d).add(d.rotateLeft());
        MapLocation right = rc.getLocation().add(d).add(d.rotateRight());
        if (rc.canPlaceRatTrap(center)) {
            rc.placeRatTrap(center);
        }
        if (rc.canPlaceRatTrap(left)) {
            rc.placeRatTrap(left);
        }
        if (rc.canPlaceRatTrap(right)) {
            rc.placeRatTrap(right);
        }
    }

    private void placeCatTrap(Direction d) throws GameActionException {
        MapLocation center = rc.getLocation().add(d).add(d);
        // MapLocation left = rc.getLocation().add(d).add(d.rotateLeft());
        // MapLocation right = rc.getLocation().add(d).add(d.rotateRight());
        if (rc.canPlaceCatTrap(center)) {
            rc.placeCatTrap(center);
        }
        // if (rc.canPlaceRatTrap(left)) {
        //     rc.placeCatTrap(left);
        // }
        // if (rc.canPlaceRatTrap(right)) {
        //     rc.placeCatTrap(right);
        // }
    }
    private void moveTowardClosestMine() throws GameActionException {

        if (mine == null) {
            getClosestMine();
        }
        if (mine == null)
            return;
        if (rc.getLocation().distanceSquaredTo(mine) >= 25)
            nav.bugNav(mapData, mine);
    }
    private void getClosestMine() throws GameActionException {
        MapLocation[] mines = Global.readCheeseMineLocations();
        for (MapLocation m : mines) {
            if (mine == null || rc.getLocation().distanceSquaredTo(m) < rc.getLocation().distanceSquaredTo(mine))
                mine = m;
        }
    }
}