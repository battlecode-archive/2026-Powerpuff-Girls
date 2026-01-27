package Finals.Macro;

import Finals.Helpers.Nav;
import battlecode.common.*;
import Finals.Rat;
import Finals.Helpers.Constants;
import Finals.Managers.VisionManager;

// ASSUMES VISION MANAGER HAS BEEN UPDATED
public class Cheese {
    public static int roundsOnCheese = 0;
    public static MapLocation stuckCheeseLoc;

    public static MapInfo lastSeenClosestCheeseInfo;
    public static MapLocation lastSeenMine;

    public static void run() throws GameActionException {
        if (VisionManager.closestCheeseMine != null) lastSeenMine = VisionManager.closestCheeseMine.getMapLocation();

        RobotController rc = Rat.rc;

        boolean picked = pick();

        if (picked) {
            if (
                lastSeenClosestCheeseInfo != null && 
                lastSeenClosestCheeseInfo.getMapLocation().equals(VisionManager.closestCheese.getMapLocation())
            ) {
                lastSeenClosestCheeseInfo = null;
            }
        } else {
            if (lastSeenClosestCheeseInfo == null) {
                lastSeenClosestCheeseInfo = VisionManager.closestCheese;
            } else {
                MapLocation lastSeenLoc = lastSeenClosestCheeseInfo.getMapLocation();
                if (!rc.canSenseLocation(lastSeenLoc)) {
                    Direction dir = Rat.dirTo(lastSeenLoc);
                    if (rc.canTurn(dir)) rc.turn(dir);
                }
                if (rc.canSenseLocation(lastSeenLoc)) {
                    MapInfo sense = rc.senseMapInfo(lastSeenLoc);
                    if (sense.getCheeseAmount() == 0) lastSeenClosestCheeseInfo = null;
                }
            }
        }

        if (lastSeenClosestCheeseInfo != null) {
            if (stuckCheeseLoc == null) {
                stuckCheeseLoc = lastSeenClosestCheeseInfo.getMapLocation();
                roundsOnCheese = 0;
            } else {
                if (stuckCheeseLoc.equals(lastSeenClosestCheeseInfo.getMapLocation())) {
                    roundsOnCheese++;
                } else {
                    roundsOnCheese = 0;
                    stuckCheeseLoc = lastSeenClosestCheeseInfo.getMapLocation();
                }
            }
        } else {
            roundsOnCheese = 0;
        }

        if (lastSeenClosestCheeseInfo != null) {
            Direction dir = Rat.dirTo(lastSeenClosestCheeseInfo.getMapLocation());
            if (rc.canTurn(dir)) rc.turn(dir);
            rc.setIndicatorDot(lastSeenClosestCheeseInfo.getMapLocation(), 255, 0, 255);
            Target.setTarget(lastSeenClosestCheeseInfo.getMapLocation());
        } else {
            Direction dir = Rat.dirTo(lastSeenMine);
            if (rc.canTurn(dir)) rc.turn(dir);
        }
    }

    public static boolean check() throws GameActionException {
        return !(
            Rat.rc.getRawCheese() >= Constants.CHEESE_ABSOLUTE_LIMIT ||
            (
                Rat.rc.getRawCheese() < VisionManager.totalCheeseSeen &&
                VisionManager.closestEnemy != null
            ) 
            ||
            roundsOnCheese > Constants.ROUNDS_STUCK_ON_CHEESE 
            ||
            (
                lastSeenClosestCheeseInfo == null &&
                VisionManager.closestCheese == null
            ) 
            ||
            (
                Rat.rc.getRawCheese() > Constants.CHEESE_DEFAULT_LIMIT &&
                VisionManager.cats.length > 0
            )
            ||
            (
                Rat.rc.getRawCheese() > Constants.CHEESE_DEFAULT_LIMIT &&
                VisionManager.enemies.length > 2
            )
        );
    }

    public static boolean pick() throws GameActionException {
        Direction front = Rat.rc.getDirection();
        Direction left = front.rotateLeft();
        Direction right = front.rotateRight();

        MapLocation loc = Rat.rc.getLocation();
        MapLocation frontLoc = loc.add(front);
        MapLocation leftLoc = loc.add(left);
        MapLocation rightLoc = loc.add(right);

        int maxPick = Constants.CHEESE_ABSOLUTE_LIMIT - Rat.rc.getRawCheese();

        MapInfo centerInfo = Rat.rc.senseMapInfo(loc);
        int centerCheese = centerInfo.getCheeseAmount();
        if (centerCheese > 0 && Rat.rc.canPickUpCheese(loc)) {
            Rat.rc.pickUpCheese(loc, Math.min(centerCheese, maxPick));
            return true;
        }
        if (Rat.rc.onTheMap(frontLoc)) {
            MapInfo frontInfo = Rat.rc.senseMapInfo(frontLoc);
            int frontCheese = frontInfo.getCheeseAmount();
            if (frontInfo.getCheeseAmount() > 0 && Rat.rc.canPickUpCheese(frontLoc)) {
                Rat.rc.pickUpCheese(frontLoc, Math.min(frontCheese, maxPick));
                return true;
            }
        }
        if (Rat.rc.onTheMap(leftLoc)) {
            MapInfo leftInfo = Rat.rc.senseMapInfo(leftLoc);
            int leftCheese = leftInfo.getCheeseAmount();
            if (leftInfo.getCheeseAmount() > 0 && Rat.rc.canPickUpCheese(leftLoc)) {
                Rat.rc.pickUpCheese(leftLoc, Math.min(leftCheese, maxPick));
                return true;
            }
        }
        if (Rat.rc.onTheMap(rightLoc)) {
            MapInfo rightInfo = Rat.rc.senseMapInfo(rightLoc);
            int rightCheese = rightInfo.getCheeseAmount();
            if (rightInfo.getCheeseAmount() > 0 && Rat.rc.canPickUpCheese(rightLoc)) {
                Rat.rc.pickUpCheese(rightLoc, Math.min(rightCheese, maxPick));
                return true;
            }
        }

        return false;
    }
}
