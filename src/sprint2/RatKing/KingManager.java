package sprint2.RatKing;

import sprint2.Utils.Calc;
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
import sprint2.Managers.MapData;
import sprint2.Managers.VisionManager;
import sprint2.Rats.RatKing;



public class KingManager {
    private static RobotController rc;
    private static Direction[] directions;

    private static int[] heartbeats = new int[5];
    private static int[] livingKings;

    public static int lastSeenEnemyRound = -100;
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

    public static void fuzzyMove(MapLocation dest) throws GameActionException {
        if (validateNextSquare(dest)) {
            BugNavigator.fuzzyMove(dest);
        }
    }

    public static void fleeCat() throws GameActionException {
        if (!rc.isMovementReady()) return;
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
        MapLocation currentLocation = rc.getLocation();
        int rand = RNG.rng.nextInt(8);
        for (int i = 0; i < 8; i++) {
            Direction d = Constants.adjacentDirections[(i + rand) % 8];
            MapLocation spawnLocation = currentLocation.add(d).add(d);
            if (rc.canBuildRat(spawnLocation)) {
                rc.buildRat(spawnLocation);
                return;
            }
        }
        System.out.println("Failed spawn. Should only be because no available squares around king");
    }

    public static void emergencyAction() throws GameActionException {
        trySmiteRat();

        fleeEnemy();
        if (VisionManager.enemies.length > 0) {
            consecutiveHighAlarmRounds++;
            lastSeenEnemyRound = rc.getRoundNum();
            Global.writeAlarm(VisionManager.enemies.length);

            if (
                (
                    rc.getAllCheese() > Constants.MIN_CHEESE_THRESHOLD &&
                    (consecutiveHighAlarmRounds <= 3)
                ) ||
                (VisionManager.enemies.length >= VisionManager.allies.length * 0.5f)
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

    public static int calculateGatherCheeseScore() throws GameActionException {
        if(VisionManager.globalCheeseMines.length == 0) return 0;

        float averageCheeseGain = Gain.getAverage();
        if (averageCheeseGain < Constants.BAD_CHEESE_GAIN_THRESHOLD) 
            return Constants.MAX_CHEESE_GATHER_SCORE;
        if (averageCheeseGain > Constants.GOOD_CHEESE_GAIN_THRESHOLD) 
            return Constants.MIN_CHEESE_GATHER_SCORE;
        return (int) Calc.map(
            averageCheeseGain,
            Constants.BAD_CHEESE_GAIN_THRESHOLD,
            Constants.GOOD_CHEESE_GAIN_THRESHOLD,
            Constants.MAX_CHEESE_GATHER_SCORE,
            Constants.MIN_CHEESE_GATHER_SCORE
        );
    }

    public static boolean validateNextSquare(MapLocation targetLocation) throws GameActionException {
        MapLocation currentLoc = rc.getLocation();
        Direction dirToTarget = currentLoc.directionTo(targetLocation);
        if (dirToTarget == Direction.CENTER) return true;
        MapLocation nextLoc = currentLoc.add(dirToTarget);
        return (!isNextToWall(nextLoc));
    }

    public static boolean isNextToWall(MapLocation location) throws GameActionException {

        int[][] ringAround = {
                {-1, -2}, {0, -2}, {1, -2},
        {-2, -1},                         {2, -1},
        {-2,  0},                         {2,  0},
        {-2,  1},                         {2,  1},
                {-1,  2}, {0,  2}, {1,  2}
        };

        for (int[] delta : ringAround) {
            MapLocation adj = location.translate(delta[0], delta[1]);
            // if (!rc.onTheMap(adj)) return true; // consider off map a wall
            if (!rc.sensePassability(adj)) return true;
        }

        return false;
    }

    public static void trySmiteRat() throws GameActionException {
        if (            
            VisionManager.enemies.length == 1 &&
            VisionManager.closestEnemy.getHealth() <= 30 &&
            rc.getAllCheese() >= 500  &&
            rc.isActionReady()
        ) {
            MapLocation closestEnemyLoc = VisionManager.closestEnemy.getLocation();
            int cheeseAmt = Calc.cheeseForDamage(VisionManager.closestEnemy.getHealth());

            if (rc.getLocation().isAdjacentTo(closestEnemyLoc)) {
                if (rc.canAttack(closestEnemyLoc, cheeseAmt)) {
                    rc.attack(closestEnemyLoc, cheeseAmt);
                    System.out.println("BOOOM");
                }
            } else {
                Direction dir = Rat.dirTo(closestEnemyLoc);
                MapLocation next = rc.getLocation().add(dir);
                if (
                    rc.canMove(dir) &&
                    next.isAdjacentTo(closestEnemyLoc) 
                ) {
                    rc.move(dir);
                    rc.attack(closestEnemyLoc, cheeseAmt);
                    System.out.println("BOOOM");
                }
            }
        }
    }
}
