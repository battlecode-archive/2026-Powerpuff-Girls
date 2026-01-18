package sprint2.RatKing;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;
import sprint2.Rat;
import sprint2.DataStructures.Gain;
import sprint2.Helpers.BugNavigator;
import sprint2.Helpers.Constants;
import sprint2.Helpers.Nav;
import sprint2.Managers.Global;
import sprint2.Managers.MapData;
import sprint2.Managers.VisionManager;
import sprint2.Rats.RatKing;
import sprint2.Utils.RNG;

public class CheeseMove {
    public static boolean turnRight = true;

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
                // for (MapLocation refLoc: MapData.possibleReflections(mineLoc)) {
                //     if (refLoc != null) {
                //         count++;
                //         bestX += refLoc.x; bestY += refLoc.y;
                //     }
                // }
            }
            target = new MapLocation(bestX / count, bestY / count);
        } else {
            target = new MapLocation(Rat.W / 2, Rat.H / 2);
        }

        fuzzyMove(Rat.dirTo(target));
    }   

    public static boolean validateNextSquare(MapLocation targetLocation) throws GameActionException {
        RobotController rc = Rat.rc;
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
            if (!Rat.rc.onTheMap(adj)) return true;
            // if (!rc.onTheMap(adj)) return true; // consider off map a wall
            MapInfo info = MapData.getMapInfo(adj);
            if (info != null && info.isWall()) return true;
        }

        return false;
    }

    public static void fuzzyMove(Direction dir) throws GameActionException {
        if (dir == Direction.CENTER) return;
        for(Direction d: fuzzyDirs(dir)){
            if (validateNextSquare(Rat.rc.getLocation().add(d)))
                Nav.simpleMove(d);
        }
    }



    public static Direction[] fuzzyDirs(Direction dir) throws GameActionException{
        if (!turnRight) {
            return new Direction[]{
                dir,
                dir.rotateLeft(),
                dir.rotateRight(),
                dir.rotateLeft().rotateLeft(),
                dir.rotateRight().rotateRight(),
                dir.rotateLeft().rotateLeft().rotateLeft(),
                dir.rotateRight().rotateRight().rotateRight()
            };
        } else {
            return new Direction[] {
                dir,
                dir.rotateRight(),
                dir.rotateLeft(),
                dir.rotateRight().rotateRight(),
                dir.rotateLeft().rotateLeft(),
                dir.rotateRight().rotateRight().rotateRight(),
                dir.rotateLeft().rotateLeft().rotateLeft(),
            };
        }
    }
}
