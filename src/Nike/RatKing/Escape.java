package Nike.RatKing;

import java.awt.Robot;

import Nike.Rat;
import Nike.Helpers.Constants;
import Nike.Helpers.Nav;
import Nike.Managers.VisionManager;
import Nike.Managers.MapData;
import Nike.Rats.RatKing;
import Nike.Utils.Calc;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class Escape {
    public static void fleeCat() throws GameActionException {        
        if (!Rat.rc.isMovementReady()) return;
        if (VisionManager.closestCat == null) {
            if (RatKing.turnsSinceLastCat < Constants.ROUNDS_AFTER_CAT)
                Nav.fuzzyMove(Rat.dirTo(VisionManager.lastSeenClosestCat.getLocation()).opposite());
        }
        else {
            Direction dirToCat = Rat.rc.getLocation().directionTo(VisionManager.closestCat.getLocation());
            Nav.fuzzyMove(dirToCat.opposite());
        }
    }

    public static void fleeEnemy() throws GameActionException {
        if (VisionManager.closestEnemy != null) {
            Nav.fuzzyMove(Rat.dirTo(VisionManager.closestEnemy.getLocation()).opposite());
        }
    }

    public static void unClog() throws GameActionException {
        RobotController rc = Rat.rc;
        if (!rc.isMovementReady()) return;

        MapLocation cur = rc.getLocation();
        if (!couldBeClogging(cur)) return;

        boolean[] walls = getWallSides(cur);

        // diagonal escape
        if (walls[0] && walls[2]) { // top and left
            Nav.simpleMove(Direction.NORTHWEST);
            return;
        }
        if (walls[0] && walls[3]) { // top and right
            Nav.simpleMove(Direction.NORTHEAST);
            return;
        }
        if (walls[1] && walls[2]) { // bottom and left
            Nav.simpleMove(Direction.SOUTHWEST);
            return;
        }
        if (walls[1] && walls[3]) { // bottom and right
            Nav.simpleMove(Direction.SOUTHEAST);
            return;
        }

        // cardinal escape
        if (walls[0]) {
            Nav.simpleMove(Direction.SOUTH);
            return;
        }
        if (walls[1]) {
            Nav.simpleMove(Direction.NORTH);
            return;
        }
        if (walls[2]) {
            Nav.simpleMove(Direction.EAST);
            return;
        }
        if (walls[3]) {
            Nav.simpleMove(Direction.WEST);
            return;
        }

    }
    
    public static boolean couldBeClogging(MapLocation loc) throws GameActionException {
        int wallSides = countWallSides(loc);
        return wallSides >= 2;
    }

    public static int countWallSides(MapLocation loc) throws GameActionException {
        boolean top = false, bottom = false, left = false, right = false;
        for (int dx = -1; dx <= 1; dx++)
            if (isWall(loc.translate(dx, -2))) top = true;
        for (int dx = -1; dx <= 1; dx++)
            if (isWall(loc.translate(dx, 2))) bottom = true;
        for (int dy = -1; dy <= 1; dy++)
            if (isWall(loc.translate(-2, dy))) left = true;
        for (int dy = -1; dy <= 1; dy++)
            if (isWall(loc.translate(2, dy))) right = true;

        int count = 0;
        if (top) count++;
        if (bottom) count++;
        if (left) count++;
        if (right) count++;
        return count;
    }
        
    public static boolean[] getWallSides(MapLocation loc) throws GameActionException {
        boolean top = false, bottom = false, left = false, right = false;

        for (int dx = -1; dx <= 1; dx++) {
            if (isWall(loc.translate(dx, -2))) top = true;
            if (isWall(loc.translate(dx,  2))) bottom = true;
        }

        for (int dy = -1; dy <= 1; dy++) {
            if (isWall(loc.translate(-2, dy))) left = true;
            if (isWall(loc.translate( 2, dy))) right = true;
        }

        return new boolean[]{ top, bottom, left, right };
    }

    public static boolean isWall(MapLocation p) throws GameActionException {
        if (!Rat.rc.onTheMap(p)) return true; // off map counts as wall

        MapInfo info = MapData.getMapInfo(p);
        return info != null && info.isWall();
    }


    public static void blockEnemyWithDirt(MapLocation enemyLoc) throws GameActionException {
        RobotController rc = Rat.rc;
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
        RobotController rc = Rat.rc;
        if (rc.getAllCheese() > Constants.DANGER_CHEESE_THRESHOLD && rc.isActionReady()) {
            for (MapInfo mapInfo: VisionManager.mapInfos) {
                if (mapInfo.isDirt()) {
                    if (rc.canRemoveDirt(mapInfo.getMapLocation()))
                        rc.removeDirt(mapInfo.getMapLocation());
                }
            }
        }
    }

    public static void killEnemyBabyRat() throws GameActionException {
        RobotController rc = Rat.rc;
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
