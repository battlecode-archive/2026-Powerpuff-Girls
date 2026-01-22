package Nike.RatKing;

import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;
import Nike.Rat;
import Nike.DataStructures.Gain;
import Nike.Helpers.Constants;
import Nike.Helpers.Nav;
import Nike.Managers.MapData;
import Nike.Managers.VisionManager;
import Nike.Rats.RatKing;
import Nike.Utils.RNG;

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
        if (VisionManager.globalCheeseMines.length > 0) {
            MapLocation closestGlobalMine = null;
            for (MapLocation loc: VisionManager.globalCheeseMines) {
                if (closestGlobalMine == null) {
                    closestGlobalMine = loc;
                } else if (Rat.distTo(loc) < Rat.distTo(closestGlobalMine)) {
                    closestGlobalMine = loc;
                }
            }
            fuzzyMove(Rat.dirTo(closestGlobalMine));
        } else {
            MapLocation target = new MapLocation(Rat.W / 2, Rat.H / 2);
            fuzzyMove(Rat.dirTo(target));
        }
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
