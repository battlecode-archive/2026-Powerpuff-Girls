package Nike.RatKing;

import Nike.Rat;
import Nike.DataStructures.Gain;
import Nike.Helpers.Constants;
import Nike.Managers.VisionManager;
import Nike.Utils.Calc;
import Nike.Utils.RNG;
import battlecode.common.*;

public class Spawn {
    public static void defaultSpawn() throws GameActionException {
        RobotController rc = Rat.rc;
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

    public static boolean check() throws GameActionException {
        RobotController rc = Rat.rc;
        int ratCount = Calc.determineNumBabyRats(rc.getCurrentRatCost());
        int allCheese = rc.getAllCheese();
        
        if (rc.getRoundNum() <= 100) {
            return (ratCount < 18);
        } 

        if (allCheese < Constants.DANGER_CHEESE_THRESHOLD) 
            return (ratCount < Constants.DANGER_BABY_RAT_LIMIT);
        if (allCheese < Constants.MIN_CHEESE_THRESHOLD) {
            return (ratCount < Constants.MIN_BABY_RAT_LIMIT);
        }
        
        if (allCheese < Constants.MAX_CHEESE_THRESHOLD) {
            if (Gain.getAverage() <= Constants.GOOD_CHEESE_GAIN_THRESHOLD) {
                if (ratCount <= Constants.MAX_BABY_RAT_LIMIT) return true;
                return rc.getRoundNum() % spawnInterval() == 0;
            }
        } else if (allCheese < Constants.WEALTHY_CHEESE_THRESHOLD) {
            if (Gain.getAverage() <= Constants.NEUTRAL_CHEESE_GAIN_THERSHOLD) {
                if (ratCount <= Constants.WEALTHY_BABY_RAT_LIMIT) return true;
                return rc.getRoundNum() % spawnInterval() == 0;
            }
        } else {
            if (rc.getAllCheese() - rc.getCurrentRatCost() > Constants.WEALTHY_CHEESE_THRESHOLD) {
                return true;
            }
        }
        return false;
    }

    private static int spawnInterval() {
        return (Rat.H + Rat.W) / 12;
    }

    public static void emergencySpawn() throws GameActionException {
        RobotController rc = Rat.rc;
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
}
