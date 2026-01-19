package sprint2.RatKing;

import sprint2.Utils.Calc;
import sprint2.Utils.RNG;
import battlecode.common.*;
import battlecode.schema.GameplayConstants;
import sprint2.Rat;
import sprint2.Actions.MergeKing;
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
    public static int[] missedBeats = new int[5];

    public static void init(RobotController robot) {
        rc = robot;
        directions = Direction.values();
        livingKings = new int[5];
    }

    static boolean newloc = true;

    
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
        //System.out.println("Failed spawn. Should only be because no available squares around king");
    }

    public static void emergencyAction() throws GameActionException {
        trySmiteRat();

        fleeEnemy();
        if (VisionManager.enemies.length > 0) {
            consecutiveHighAlarmRounds++;
            lastSeenEnemyRound = rc.getRoundNum();
            Global.writeAlarm(VisionManager.enemies.length);

            if (
                // (
                //     rc.getAllCheese() > Constants.MIN_CHEESE_THRESHOLD &&
                //     (consecutiveHighAlarmRounds == 1)
                // ) ||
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

    
    public static boolean moveToBuildLocation(MapLocation dest) throws GameActionException {
        if (rc.getLocation().equals(dest))
            return false;
        return true;
    }


    public static int calculateGatherCheeseScore() throws GameActionException {
        if(VisionManager.globalCheeseMines.length == 0) return 0;

        if (rc.getAllCheese() > Constants.MAX_CHEESE_THRESHOLD)
            return Constants.MIN_CHEESE_GATHER_SCORE;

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

    public static void pulseHeart(int idx) throws GameActionException {
        Global.pumpHeartbeat(idx);
    }
    public static void setHeartbeats() throws GameActionException {
        int[] newHeartbeats = Global.readHeartbeats();
        
        for (int i = 0; i < 5; i ++) {
            // heartbeat dies;
            if (heartbeats[i] == newHeartbeats[i] && Global.readBuildKingFlag() != i) {
                missedBeats[i] ++;
                // set maplocation of dead hearts to 1023, 1023
                if (missedBeats[i] > Constants.MISSED_HEARTBEATS) {
                    Global.editRatKingLoc(i, new MapLocation(1023, 1023));
                    Global.killHeartbeat(i);
                }
            }
            else {
                missedBeats[i] = 0;
            }
        }
        heartbeats = newHeartbeats;
    }
    public static void manageHearts(int idx) throws GameActionException {
        pulseHeart(idx);
        setHeartbeats();
    }
    public static void spawnKing(MapLocation destToSpawnKing) throws GameActionException {
        int emptyIdx = Global.getEmptyKingIdx();
        // return if no empty space for a new king
        if (emptyIdx == -1)
            return;
        // return if buildKingFlag is already set
        if (Global.readBuildKingFlag() != 1023) return;

        Global.editRatKingLoc(emptyIdx, destToSpawnKing);
        Global.setBuildKingFlag(emptyIdx);
    }
    public static int spawnAndTakeGlobalIndex() throws GameActionException {
        MapLocation[] kings = Global.readKingLocations();
        for (int i = 0; i < kings.length; i ++) {
            if (Global.readBuildKingFlag() == i) {
                Global.setBuildKingFlag(1023);
                return i;
            }
        }
        return 0;
    }
}