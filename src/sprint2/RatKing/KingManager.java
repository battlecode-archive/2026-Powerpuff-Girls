package sprint2.RatKing;

import sprint2.Utils.RNG;
import battlecode.common.*;

import sprint2.Helpers.Constants;
import sprint2.Managers.Global;
import sprint2.Managers.VisionManager;



public class KingManager {
    private static RobotController rc;
    private static Direction[] directions;
    private static Direction lastSeenCat;
    public static void init(RobotController robot) {
        rc = robot;
        directions = Direction.values();
    }
    public static void fleeCat() throws GameActionException {
        if (VisionManager.closestCat == null) {
            if (rc.canTurn()) {
                rc.turn(lastSeenCat.opposite());
                if (rc.canMoveForward())
                    rc.moveForward();
            }
            else {
                if (rc.canMove(lastSeenCat.opposite()))
                    rc.move(lastSeenCat.opposite());
            }
        }
        else if (VisionManager.cats.length > 1) {

        }
        else if (VisionManager.cats.length == 1) {
            Direction dirToCat = rc.getLocation().directionTo(VisionManager.closestCat.getLocation());
            lastSeenCat = dirToCat;
            if (rc.canTurn()) {
                rc.turn(dirToCat.opposite());
                if (rc.canMoveForward())
                    rc.moveForward();
            }
            else {
                if (rc.canMove(dirToCat.opposite()))
                    rc.move(dirToCat.opposite());
            }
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
    public static void emergency() throws GameActionException {
        Global.writeAlarm(VisionManager.enemies.length);
        emergencySpawn();
    }
    public static void emergencySpawn() throws GameActionException {
        Direction enemyRatDir = VisionManager.closestEnemy.getDirection();
        rc.move(enemyRatDir);
        int distance = rc.getLocation().distanceSquaredTo(VisionManager.closestEnemy.getLocation());
        if (distance > 3) {
            if (rc.canTurn()) 
                rc.turn(enemyRatDir.opposite());
            Direction d = rc.getDirection();
            if (rc.canBuildRat(rc.getLocation().add(d).add(d))); {
                rc.buildRat(rc.getLocation().add(d).add(d));
                rc.buildRat(rc.getLocation().add(d).add(d.rotateRight()));
                rc.buildRat(rc.getLocation().add(d).add(d.rotateLeft()));
            }
        
        }
        else {
            if (rc.canTurn()) 
                rc.turn(enemyRatDir.opposite().rotateLeft());
            Direction d = rc.getDirection();
            Direction d2 = rc.getDirection().opposite();
            Direction d3 = d2.rotateLeft().rotateLeft().rotateLeft();
            if (rc.canBuildRat(rc.getLocation().add(d).add(d))); {
                MapLocation spawn = rc.getLocation().add(d2.rotateRight()).add(d2.rotateRight());
                rc.buildRat(spawn);
                rc.buildRat(spawn.add(d3));
            }
            
        }
    }
    public static int determineNumBabyRats(int ratSpawnCost) {
        ratSpawnCost -= 10;
        int cheeseAdditional = ratSpawnCost / 10;
        int numRats = cheeseAdditional * 4;
        return numRats + 4;
    }
    
    
}
