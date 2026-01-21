package Nike.RatKing;

import Nike.Utils.Calc;
import battlecode.common.*;
import Nike.DataStructures.Gain;
import Nike.Helpers.Constants;
import Nike.Managers.Global;
import Nike.Managers.VisionManager;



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

    public static void emergencyAction() throws GameActionException {
        Escape.killEnemyBabyRat();

        Escape.fleeEnemy();
        if (VisionManager.enemies.length > 0) {
            consecutiveHighAlarmRounds++;
            lastSeenEnemyRound = rc.getRoundNum();
            Global.writeAlarm(VisionManager.enemies.length);
            if (VisionManager.enemies.length >= (float)VisionManager.allies.length * 0.7f)
                Spawn.emergencySpawn();
        } else {
            consecutiveHighAlarmRounds = 0;
        }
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