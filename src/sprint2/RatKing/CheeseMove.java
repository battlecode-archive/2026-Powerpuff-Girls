package sprint2.RatKing;

import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import sprint2.Rat;
import sprint2.DataStructures.Gain;
import sprint2.Helpers.BugNavigator;
import sprint2.Helpers.Constants;
import sprint2.Managers.Global;
import sprint2.Managers.MapData;
import sprint2.Managers.VisionManager;
import sprint2.Rats.RatKing;
import sprint2.Utils.RNG;

public class CheeseMove {
    public static void run() throws GameActionException {
        if (moveToCheeseCondition())
            moveToCheese();
    }

    public static boolean moveToCheeseCondition() throws GameActionException {
        return (
            Rat.rc.isMovementReady() &&
            VisionManager.enemies.length == 0 && 
            RNG.rng.nextInt(100) < Constants.RAT_KING_MOVE_SCORE &&
            RatKing.turnsSinceLastCat >= Constants.ROUNDS_AFTER_CAT &&
            Rat.rc.getAllCheese() > Constants.DANGER_CHEESE_THRESHOLD &&
            Rat.rc.getRoundNum() - KingManager.lastSeenEnemyRound > Constants.ROUNDS_AFTER_ENEMY &&
            Rat.distTo(new MapLocation(Rat.W / 2, Rat.H / 2)) >= Constants.SAFE_DISTANCE_SQUARED_FROM_CENTER &&
            Gain.getAverage() < Constants.NEUTRAL_CHEESE_GAIN_THERSHOLD
        );
    }

    public static void moveToCheese() throws GameActionException {
        MapLocation[] cheeseMines = Global.readCheeseMineLocations();
        MapLocation target;

        if (cheeseMines.length > 0) {
            int bestX = 0; int bestY = 0;
            int count = 0;
            for (MapLocation mineLoc: cheeseMines) {
                count++;
                bestX += mineLoc.x; bestY += mineLoc.y;
                for (MapLocation refLoc: MapData.possibleReflections(mineLoc)) {
                    if (refLoc != null) {
                        count++;
                        bestX += refLoc.x; bestY += refLoc.y;
                    }
                }
            }
            target = new MapLocation(bestX / count, bestY / count);
        } else {
            target = new MapLocation(Rat.W / 2, Rat.H / 2);
        }

        BugNavigator.fuzzyMove(target);
    }   
}
