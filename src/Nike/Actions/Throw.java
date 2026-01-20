package Nike.Actions;

import Nike.Rat;
import Nike.Helpers.Vision;
import Nike.Managers.VisionManager;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapInfo;
import battlecode.common.MapLocation;

public class Throw {
    private static int turnsCarried = 0;
    
    public static void toss() throws GameActionException {
        if (Rat.rc.getCarrying() == null)
            turnsCarried = 0;
        if (turnsCarried > 8) {
            throwPriorityList();
        }
        else {
            turnsCarried ++;
        }
    }
    public static void throwPriorityList() throws GameActionException{
        if (throwAtCat()) {
            turnsCarried = 0;
            return;
        }
        if (throwAtWall()) {
            turnsCarried = 0;
            return;
        }
        if (throwAwayFromAllyKing()) {
            turnsCarried = 0;
            return;
        }
    }
    public static boolean throwAtWall() throws GameActionException {
        MapInfo wall = Vision.getClosestWallAllDirections(Rat.rc.getLocation(), Rat.rc.getMapWidth(), Rat.rc.getMapHeight());
        if (wall != null) {
            Direction d = Rat.rc.getLocation().directionTo(wall.getMapLocation());
            if (Rat.rc.canTurn()) {
                Rat.rc.turn(d);
            }
            if (Rat.rc.getLocation().distanceSquaredTo(wall.getMapLocation()) < 3 && Rat.rc.canMove(d.opposite())) {
                Rat.rc.move(Rat.rc.getDirection().opposite());
            }
            else if (Rat.rc.getLocation().distanceSquaredTo(wall.getMapLocation()) > 3 && Rat.rc.canMove(d)) {
                Rat.rc.move(d);
            }
            if (Rat.rc.canThrowRat()) {
                Rat.rc.throwRat();
                return true;
            }
        }
        return false;
    }
    public static boolean throwAtCat() throws GameActionException {
        if (VisionManager.lastSeenClosestCat == null)
            return false;
        if (Rat.rc.getLocation().distanceSquaredTo(VisionManager.lastSeenClosestCat.getLocation()) > 49)
            return false;
        if (Rat.rc.canThrowRat() && Rat.rc.canTurn()) {
            Rat.rc.turn(Rat.rc.getLocation().directionTo(VisionManager.lastSeenClosestCat.getLocation()));
            Rat.rc.throwRat();
            return true;
        }
        return false;
    }
    public static boolean throwAwayFromAllyKing() throws GameActionException {
        Direction d = Rat.rc.getLocation().directionTo(VisionManager.allyRatKingLocation).opposite();
        if (Rat.rc.canTurn() && Rat.rc.canThrowRat()) {
            Rat.rc.turn(d);
            Rat.rc.throwRat();
            return true;
        }
        return false;
    }
}
