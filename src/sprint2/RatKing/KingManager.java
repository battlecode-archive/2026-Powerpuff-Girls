package sprint2.RatKing;

import sprint2.Utils.RNG;
import battlecode.common.*;
import battlecode.schema.GameplayConstants;
import sprint2.Rat;
import sprint2.Actions.Combine;
import sprint2.DataStructures.Gain;
import sprint2.Rat;
import sprint2.Helpers.BugNavigator;
import sprint2.Helpers.Constants;
import sprint2.Managers.Global;
import sprint2.Managers.VisionManager;
import sprint2.Rats.RatKing;



public class KingManager {
    private static RobotController rc;
    private static Direction[] directions;
    private static Direction lastSeenCat;

    private static int[] heartbeats = new int[5];
    private static int[] livingKings;


    public static int consecutiveHighAlarmRounds = 0;
    
    public static void init(RobotController robot) {
        rc = robot;
        directions = Direction.values();
        livingKings = new int[5];
    }

    static boolean newloc = true;
        
    public static void buildKing(int myIdx, MapLocation location, int spawnTurn) throws GameActionException {
                // this to manage number of kings in global array
        Global.pumpHeartbeat(myIdx);
        int[] newHeartbeats = Global.readHeartbeats();
        for (int i = 0; i < 5; i ++) {
            if (newHeartbeats[i] == heartbeats[i]) {
                livingKings[i] = 0;
                Global.editRatKingLoc(i, new MapLocation(1023, 1023));
            }
            else {
                livingKings[i] = 1;
                //System.out.println("living king with idx: " + i);
            }
            System.out.println(Global.readRatKingLoc(i));
        }
        heartbeats = newHeartbeats;
        int idx = -1;
        for (int i = 0; i < 5; i ++) {
            if (livingKings[i] == 0) {
                idx = i;
                break;
            }
        }

        if (idx != -1)
            KingManager.tryKing(idx, location, spawnTurn);
    }


    public static void fleeCat() throws GameActionException {
        if (VisionManager.closestCat == null) {
            if (RatKing.turnsSinceLastCat < Constants.ROUNDS_AFTER_CAT)
                BugNavigator.fuzzyMove(Rat.dirTo(VisionManager.lastSeenClosestCat.getLocation()).opposite());
        }
        else {
            Direction dirToCat = rc.getLocation().directionTo(VisionManager.closestCat.getLocation());
            BugNavigator.fuzzyMove(dirToCat.opposite());
        }
    }

    public static void fleeEnemy() throws GameActionException {
        if (VisionManager.closestEnemy != null) {
            BugNavigator.fuzzyMove(Rat.dirTo(VisionManager.closestEnemy.getLocation()).opposite());
        }
    }

    public static void spawn() throws GameActionException {
        int dir = RNG.rng.nextInt(9);
        while (directions[dir] == Direction.CENTER) {
            dir = RNG.rng.nextInt(9);
        }
        Direction d = directions[dir];

        if (rc.canBuildRat(rc.getLocation().add(d).add(d))) {
            rc.buildRat(rc.getLocation().add(d).add(d));
        }
    }

    public static void emergencyAction() throws GameActionException {
        fleeEnemy();
        if (VisionManager.enemies.length > 0) {
            consecutiveHighAlarmRounds++;

            if (rc.canAttack(VisionManager.closestEnemy.getLocation()))
                rc.attack(VisionManager.closestEnemy.getLocation());

            Global.writeAlarm(VisionManager.enemies.length);

            if (
                consecutiveHighAlarmRounds % 5 == 1 ||
                (VisionManager.enemies.length * 1.5f >= VisionManager.allies.length)
            )
                emergencySpawn();
        } else {
            consecutiveHighAlarmRounds = 0;
        }
    }

    public static void emergencySpawn() throws GameActionException {
        if (VisionManager.closestEnemy == null) return;

        MapLocation currentLoc = rc.getLocation();
        MapLocation enemy = VisionManager.closestEnemy.getLocation();
        Direction dirToEnemy = currentLoc.directionTo(enemy);

        Direction[] priorityDirections = {
            dirToEnemy,
            dirToEnemy.rotateRight(),
            dirToEnemy.rotateLeft(),
            dirToEnemy.rotateRight().rotateRight(),
            dirToEnemy.rotateLeft().rotateLeft(),
            dirToEnemy.opposite().rotateRight(),
            dirToEnemy.opposite().rotateLeft(),
            dirToEnemy.opposite()
        };

        for (Direction d : priorityDirections ){
            MapLocation spawnLoc = currentLoc.add(d).add(d);
            if (!rc.canBuildRat(spawnLoc)) continue;

            Direction dirTowardEnemy = spawnLoc.directionTo(enemy);

            if (rc.canTurn() && rc.getDirection() != dirTowardEnemy) {
                rc.turn(dirTowardEnemy);
            }
            rc.setIndicatorDot(spawnLoc, 255, 255, 255);
            rc.buildRat(spawnLoc);
            return;
        }
    }

    public static int getMaintainCount() {
        int cheese = rc.getAllCheese();
        if (rc.getRoundNum() < Constants.START_MAINTAIN_DURATION)
            return Constants.START_RAT_LIMIT;
        if (cheese < Constants.DANGER_CHEESE_THRESHOLD)
            return Constants.DANGER_BABY_RAT_LIMIT;
        if (cheese < Constants.MIN_CHEESE_THRESHOLD)
            return Constants.MIN_BABY_RAT_LIMIT;
        if (cheese > Constants.MAX_CHEESE_THRESHOLD) {
            if (cheese - rc.getCurrentRatCost() < Constants.MAX_CHEESE_THRESHOLD)
                return 0;
            return 9999;
        }
        int additional = Constants.MAX_CHEESE_THRESHOLD - Constants.MIN_CHEESE_THRESHOLD;
        float fraction = (cheese - Constants.MIN_CHEESE_THRESHOLD) / (Constants.MAX_CHEESE_THRESHOLD - Constants.MIN_CHEESE_THRESHOLD);
        return Constants.MIN_CHEESE_THRESHOLD + (int)(fraction * additional);
    }
    public static boolean attemptToBuildKing(MapLocation dest) throws GameActionException {
        // not at location to build rat king
        if (!rc.getLocation().equals(dest)) return false;

        if (rc.canBecomeRatKing()) {
            rc.becomeRatKing();
            return true;
        }
        return false;
    }
    public static boolean moveToBuildLocation(MapLocation dest) throws GameActionException {
        if (rc.getLocation().equals(dest))
            return false;
        return true;
    }

    public static boolean tryKing(int idx, MapLocation location, int spawnTurn) throws GameActionException {
        Combine.writeNewRatKing(location, idx);
        if (spawnTurn + 1 == rc.getRoundNum())
            Combine.turnOffNewRatKingFlag(idx);
        return true;
    }

    public static boolean moveToCheeseRatCondition() throws GameActionException {
        return (
            VisionManager.enemies.length == 0 && 
            RNG.rng.nextInt(100) < Constants.RAT_KING_MOVE_SCORE &&
            RatKing.turnsSinceLastCat >= Constants.ROUNDS_AFTER_CAT &&
            VisionManager.cheeseMines.length < 2
        );
    }

    public static void moveToCheeseRat() throws GameActionException {
        for (RobotInfo ally: VisionManager.allies) {
            if (ally.getRawCheeseAmount() >= 20) {
                if (rc.canMove(Rat.dirTo(ally.getLocation()))) {
                    rc.move(Rat.dirTo(ally.getLocation()));
                    return;
                }
            }
        }
    }

    public static void blockEnemyWithDirt(MapLocation enemyLoc) throws GameActionException {
        if (!rc.isActionReady()) return;
        if (enemyLoc == null) return;

        Direction toEnemy = rc.getLocation().directionTo(enemyLoc);
        MapLocation blockLoc = rc.getLocation().add(toEnemy).add(toEnemy);
        if (rc.canPlaceDirt(blockLoc)) {
            rc.placeDirt(blockLoc);
            return;
        }

        blockLoc = rc.getLocation().add(toEnemy).add(toEnemy.rotateLeft());
        if (rc.canPlaceDirt(blockLoc)) {
            rc.placeDirt(blockLoc);
            return;
        }

        blockLoc = rc.getLocation().add(toEnemy).add(toEnemy.rotateRight());
        if (rc.canPlaceDirt(blockLoc)) {
            rc.placeDirt(blockLoc);
            return;
        }
    }

    public static void removeSurroundingDirt() throws GameActionException {
        if (rc.isActionReady()) {
            for (MapInfo mapInfo: VisionManager.mapInfos) {
                if (mapInfo.isDirt()) {
                    if (rc.canRemoveDirt(mapInfo.getMapLocation()))
                        rc.removeDirt(mapInfo.getMapLocation());
                }
            }
        }
    }
}
