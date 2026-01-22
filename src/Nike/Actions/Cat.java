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
                // if (rc.isActionReady() && rc.canTurn() && rc.getCarrying() == null) {
                //     for (RobotInfo ally: VisionManager.allies) {
                //         MapLocation allyLoc = ally.getLocation();
                //         if (ally.getHealth() <= 20 && rc.canCarryRat(allyLoc)) {
                //             rc.carryRat(allyLoc);
                //             rc.turn(dirToCat);
                //             if (rc.canThrowRat()) {
                //                 rc.throwRat();
                //             }
                //         } 
                //     }
                // }
    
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

        // Direction oppAllyKing = Rat.dirTo(VisionManager.allyRatKingLocation).opposite();
        // if (
        //     (
        //         VisionManager.enemies.length > VisionManager.allies.length + 2
        //     )
        //     ||
        //     (
        //         Target.isRunningFromCat() && 
        //         (
        //             oppAllyKing == Rat.dirTo(Target.targetLocation) ||
        //             oppAllyKing.rotateLeft() == Rat.dirTo(Target.targetLocation) ||
        //             oppAllyKing.rotateRight() == Rat.dirTo(Target.targetLocation)
        //         ) &&
        //         rc.getRawCheese() == 0 &&
        //         (
        //             VisionManager.enemies.length >= VisionManager.allies.length ||
        //             VisionManager.allies.length <= 1
        //         ) && (
        //             rc.getCarrying() == null
        //         )
        //     )
        // ) {
        //     Nav.moveTo(Target.getTargetLocation());
        //     rc.squeak(41111);
        // }
    }

    // public static void attackCatSquare(MapLocation loc) throws GameActionException {
    //     int excess = Math.max(0, rc.getRawCheese() - Constants.CHEESE_DEFAULT_LIMIT);
      
    //     if (rc.canAttack(loc))

    // }

    public static boolean fearless() {
        return (
            Rat.rc.getAllCheese() > Constants.WEALTHY_CHEESE_THRESHOLD &&
            Rat.rc.getRoundNum() > Constants.START_MAINTAIN_DURATION
        );
    }
}
