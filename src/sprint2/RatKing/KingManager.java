package sprint2.RatKing;

import sprint2.Utils.RNG;
import battlecode.common.*;
import battlecode.schema.GameplayConstants;
import sprint2.Helpers.Constants;
import sprint2.Helpers.Mine;
import sprint2.Helpers.Vision;
import sprint2.Managers.Global;
import sprint2.Managers.MapData;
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
        if (VisionManager.enemies.length * 1.5f >= VisionManager.allies.length) {
            blockEnemyWithDirt(VisionManager.closestEnemy.getLocation());
            emergencySpawn();
        }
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
    
    public static void fillRemainingCheeseMines() throws GameActionException {
        int symmetry = Global.readSymmetry();
        if (symmetry == 1 || symmetry == 2 || symmetry == 4) {
            for (MapLocation cheeseMine: VisionManager.globalCheeseMines) {
                MapLocation reflectedMine = MapData.singleReflection(symmetry, cheeseMine);
                if (!Mine.knownCheeseMine(reflectedMine))
                    Global.addCheeseMine(reflectedMine.x, reflectedMine.y);
            }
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
}
