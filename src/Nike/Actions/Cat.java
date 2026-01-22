package Nike.Actions;

import Nike.Helpers.Constants;

import battlecode.common.*;
import Nike.Rat;
import Nike.Managers.VisionManager;
import Nike.Helpers.Nav;
import Nike.Helpers.Target;

public class Cat {
    public static void run() throws GameActionException {
        RobotController rc = Rat.rc;

        if (VisionManager.cats.length > 0) {
            MapLocation catLoc = VisionManager.closestCat.getLocation();
            Direction dirToCat = Rat.dirTo(catLoc);
            Direction catDir = VisionManager.closestCat.getDirection();
    
            if (rc.isActionReady()) {    
                int excess = Math.max(0, rc.getRawCheese() - Constants.CHEESE_DEFAULT_LIMIT);
                if (rc.canAttack(catLoc, excess))
                    rc.attack(catLoc, excess);
                if (rc.canAttack(catLoc.add(Direction.NORTH), excess))
                    rc.attack(catLoc.add(Direction.NORTH), excess);
                if (rc.canAttack(catLoc.add(Direction.EAST), excess))
                    rc.attack(catLoc.add(Direction.EAST), excess);
                if (rc.canAttack(catLoc.add(Direction.NORTHEAST), excess))
                    rc.attack(catLoc.add(Direction.NORTHEAST), excess);
            }
    
            if (fearless()) {
                Nav.simpleMove(dirToCat);
            } else {
                if (
                    dirToCat == catDir.opposite() ||
                    dirToCat.rotateLeft() == catDir.opposite() ||
                    dirToCat.rotateRight() == catDir.opposite() ||
                    dirToCat.rotateLeft() == catDir.opposite() ||
                    dirToCat.rotateRight() == catDir.opposite()
                )
                Target.setAwayCatLocation(VisionManager.closestCat.getLocation());
                if (rc.canTurn() && dirToCat != Direction.CENTER) rc.turn(dirToCat.opposite());
                else if (rc.canTurn()) rc.turn(rc.getDirection().opposite());
            }
        }
    }

    public static boolean fearless() {
        return (
            Rat.rc.getAllCheese() > Constants.WEALTHY_CHEESE_THRESHOLD &&
            Rat.rc.getRoundNum() > Constants.START_MAINTAIN_DURATION
        );
    }
}
