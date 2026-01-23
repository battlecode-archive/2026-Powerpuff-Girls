package Icarus.Actions;

import Icarus.Helpers.Nav;
import battlecode.common.*;
import Icarus.Rat;
import Icarus.Helpers.Constants;
import Icarus.Managers.VisionManager;

// ASSUMES VISION MANAGER HAS BEEN UPDATED
public class Cheese {
    public static int roundsOnCheese = 0;
    public static MapLocation stuckCheeseLoc;

    public static MapInfo lastSeenClosestCheeseInfo;

    public static void run() throws GameActionException {
        RobotController rc = Rat.rc;

        boolean picked = false;
        if (
            VisionManager.closestCheese != null && 
            rc.canPickUpCheese(VisionManager.closestCheese.getMapLocation())
        ) {
            rc.pickUpCheese(VisionManager.closestCheese.getMapLocation());
            picked = true;
        }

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

        if (VisionManager.closestCheeseMine != null && VisionManager.enemies.length > 1) {
            MapLocation loc = VisionManager.closestCheeseMine.getMapLocation();
            if (rc.getAllCheese() > Constants.MAX_CHEESE_THRESHOLD)
                if (rc.canPlaceRatTrap(loc.add(Direction.NORTH).add(Direction.NORTH)))
                    rc.placeRatTrap(loc.add(Direction.NORTH).add(Direction.NORTH));
                if (rc.canPlaceRatTrap(loc.add(Direction.SOUTH).add(Direction.SOUTH)))
                    rc.placeRatTrap(loc.add(Direction.SOUTH).add(Direction.SOUTH));
                if (rc.canPlaceRatTrap(loc.add(Direction.EAST).add(Direction.EAST)))
                    rc.placeRatTrap(loc.add(Direction.EAST).add(Direction.EAST));
                if (rc.canPlaceRatTrap(loc.add(Direction.WEST).add(Direction.WEST)))
                    rc.placeRatTrap(loc.add(Direction.WEST).add(Direction.WEST));
        }

        if (lastSeenClosestCheeseInfo != null) {
            Direction dir = Rat.dirTo(lastSeenClosestCheeseInfo.getMapLocation());
            if (rc.canTurn(dir)) rc.turn(dir);
            rc.setIndicatorDot(lastSeenClosestCheeseInfo.getMapLocation(), 255, 0, 255);
            Nav.moveTo(lastSeenClosestCheeseInfo.getMapLocation());
        }
    }

    public static boolean check() throws GameActionException {
        return !(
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
        );
    }

    public static void afterPick() throws GameActionException {
        MapInfo[] nearby = Rat.rc.senseNearbyMapInfos(2);
        for (MapInfo map: nearby) {
            if (map.getCheeseAmount() > 0 && Rat.rc.canPickUpCheese(map.getMapLocation())) {
                Rat.rc.pickUpCheese(map.getMapLocation());
            } 
        }
    }
}
