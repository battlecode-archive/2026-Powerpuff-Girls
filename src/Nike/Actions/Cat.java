package Nike.Actions;

import Nike.Helpers.Constants;

import battlecode.common.*;
import Nike.Rat;
import Nike.Managers.VisionManager;
import Nike.Helpers.Nav;
import Nike.Helpers.Target;
import Nike.Helpers.Vision;

public class Cat {
    private static Direction oldCatDir = null;
    public static void run() throws GameActionException {
        RobotController rc = Rat.rc;
        

        if (VisionManager.cats.length > 0) {
            MapLocation catLoc = VisionManager.closestCat.getLocation();
            Direction dirToCat = Rat.dirTo(catLoc);
            Direction catDir = VisionManager.closestCat.getDirection();
            
            
            weWillKillThisCat(VisionManager.closestCat);
            
            // if (rc.isActionReady()) {
            //     // if (rc.isActionReady() && rc.canTurn() && rc.getCarrying() == null) {
            //     //     for (RobotInfo ally: VisionManager.allies) {
            //     //         MapLocation allyLoc = ally.getLocation();
            //     //         if (ally.getHealth() <= 20 && rc.canCarryRat(allyLoc)) {
            //     //             rc.carryRat(allyLoc);
            //     //             rc.turn(dirToCat);
            //     //             if (rc.canThrowRat()) {
            //     //                 rc.throwRat();
            //     //             }
            //     //         } 
            //     //     }
            //     // }
    
            //     int excess = Math.max(0, rc.getRawCheese() - Constants.CHEESE_DEFAULT_LIMIT);
            //     if (rc.canAttack(catLoc, excess))
            //         rc.attack(catLoc, excess);
            //     if (rc.canAttack(catLoc.add(Direction.NORTH), excess))
            //         rc.attack(catLoc.add(Direction.NORTH), excess);
            //     if (rc.canAttack(catLoc.add(Direction.EAST), excess))
            //         rc.attack(catLoc.add(Direction.EAST), excess);
            //     if (rc.canAttack(catLoc.add(Direction.NORTHEAST), excess))
            //         rc.attack(catLoc.add(Direction.NORTHEAST), excess);
            // }
    
            // if (fearless()) {
            //     Nav.simpleMove(dirToCat);
            // } else {
            //     if (
            //         dirToCat == catDir.opposite() ||
            //         dirToCat.rotateLeft() == catDir.opposite() ||
            //         dirToCat.rotateRight() == catDir.opposite() ||
            //         dirToCat.rotateLeft() == catDir.opposite() ||
            //         dirToCat.rotateRight() == catDir.opposite()
            //     )
            //     Target.setAwayCatLocation(VisionManager.closestCat.getLocation());
            //     if (rc.canTurn() && dirToCat != Direction.CENTER) rc.turn(dirToCat.opposite());
            //     else if (rc.canTurn()) rc.turn(rc.getDirection().opposite());
            // }
            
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
    public static void weWillKillThisCat(RobotInfo cat) throws GameActionException {
        // next to cat logic here
        Direction dir = Rat.rc.getDirection();
        Direction dirToKing = Rat.rc.getLocation().directionTo(VisionManager.allyRatKingLocation);
        if (Vision.catIsFacingLocation(Rat.rc.getLocation(), cat) && Rat.rc.getLocation().distanceSquaredTo(cat.getLocation()) > 9 &&
                (Rat.rc.getLocation().distanceSquaredTo(VisionManager.allyRatKingLocation) > 144 || 
                    (dir.opposite() != dirToKing && dir.opposite().rotateLeft() != dirToKing  && dir.opposite().rotateRight() != dirToKing))) {
            Rat.rc.squeak(0);
            if (Rat.rc.canTurn())
                Rat.rc.turn(Rat.rc.getLocation().directionTo(cat.getLocation()));
            if (Rat.rc.canMove(dir.opposite()))
                Rat.rc.move(dir.opposite());
        }
        // if cat rotates, we want to follow its rotation,
        if (oldCatDir == null) {
            oldCatDir = cat.getDirection();
        }
        else if (cat.getDirection() != oldCatDir) {
            if (turnedLeft(cat.getDirection())) {
                if (Rat.rc.canMove(dir.rotateRight())) {
                    Rat.rc.move(dir.rotateRight());
                    if (Rat.rc.canTurn())
                        Rat.rc.turn(Rat.rc.getLocation().directionTo(cat.getLocation()));
                }
                else if (Rat.rc.canMove(dir.rotateRight().rotateRight())) {
                    Rat.rc.move(dir.rotateRight().rotateRight());
                    if (Rat.rc.canTurn())
                        Rat.rc.turn(Rat.rc.getLocation().directionTo(cat.getLocation()));
                }
            } else {
                if (Rat.rc.canMove(dir.rotateLeft())) {
                    Rat.rc.move(dir.rotateLeft());
                    if (Rat.rc.canTurn())
                        Rat.rc.turn(Rat.rc.getLocation().directionTo(cat.getLocation()));
                }
                else if (Rat.rc.canMove(dir.rotateLeft().rotateLeft())) {
                    Rat.rc.move(dir.rotateLeft().rotateLeft());
                    if (Rat.rc.canTurn())
                        Rat.rc.turn(Rat.rc.getLocation().directionTo(cat.getLocation()));
                }
            }
            oldCatDir = cat.getDirection();
        }
        // if cat is in front of us
        if (adjToCat(cat.getLocation())) {
            // if right in front of us, we want to attack
            if (Rat.rc.canAttack(Rat.rc.getLocation().add(Rat.rc.getDirection())))
                Rat.rc.attack(Rat.rc.getLocation().add(Rat.rc.getDirection()));  
            else if (Rat.rc.canAttack(cat.getLocation()))
                Rat.rc.attack(cat.getLocation());         
        }
        // follow the cat logic here
        else {
            Nav.moveTo((cat.getLocation()));
            System.out.println("following cat");
            if (Rat.rc.senseRobotAtLocation(Rat.rc.getLocation().add(Rat.rc.getDirection())) == cat) {
            // if right in front of us, we want to attack
            if (Rat.rc.canAttack(Rat.rc.getLocation().add(Rat.rc.getDirection()))  && Rat.rc.isActionReady())
                Rat.rc.attack(Rat.rc.getLocation().add(Rat.rc.getDirection()));            
            }
        }
    }
    public static boolean turnedLeft(Direction newDir) throws GameActionException {
        if (oldCatDir == null)
            return false;
        if (newDir == oldCatDir.rotateLeft() || newDir == oldCatDir.rotateLeft().rotateLeft())
            return true;
        if (newDir == oldCatDir.rotateRight() || newDir == oldCatDir.rotateRight().rotateRight())
            return true;
        return false;
    }
    public static boolean adjToCat(MapLocation catLoc) throws GameActionException {
        MapLocation loc = Rat.rc.getLocation();
        if (loc.isAdjacentTo(catLoc) || 
            loc.isAdjacentTo(catLoc.add(Direction.NORTH)) || 
            loc.isAdjacentTo(catLoc.add(Direction.EAST)) || 
            loc.isAdjacentTo(catLoc.add(Direction.NORTHEAST)))
            return true;
        return false;
    }
    
}
