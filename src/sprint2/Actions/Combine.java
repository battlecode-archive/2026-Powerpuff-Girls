package sprint2.Actions;

import battlecode.common.*;
import sprint2.Rat;
import sprint2.Helpers.Nav;
import sprint2.Helpers.Vision;
import sprint2.Managers.Global;
import sprint2.Managers.VisionManager;
import sprint2.RatKing.KingManager;


public class Combine {
    private static Direction[] directions = Direction.values();
    public static void writeNewRatKing(MapLocation location, int idx) throws GameActionException {
        Global.editRatKingLoc(idx, location);
        Global.setBuildKingFlag(idx);
    }
    public static void turnOffNewRatKingFlag(int idx) throws GameActionException {
        if (Global.readRatKingLoc(idx).distanceSquaredTo(Rat.rc.getLocation()) < 9) {
            Global.setBuildKingFlag(1023);
            System.out.println("turn off flag");
        }   
    }

    public static void buildRatKing(int idx) throws GameActionException {
        // if global flag is set for building a rat king, check conditions for this rat to try and become a rat king
        MapLocation buildSpot = null;
        MapLocation center = null;
        if (Global.readBuildKingFlag() != 1023) {
            buildSpot = Global.readRatKingLoc(idx);
            center = buildSpot;
            if (buildSpot == null)
                return;
            // if build spot isn't occupied, or if you're on a spot already
            if (!(Rat.rc.getLocation().isAdjacentTo(buildSpot) || Rat.rc.getLocation().equals(buildSpot))) {
                for (Direction d : directions) {
                    MapLocation candidate = buildSpot.add(d);
                    if (!Vision.locationOccupiedByRobot(candidate, VisionManager.allies)) {
                        buildSpot = candidate;
                        break;
                    }
                }
            }
            if (buildSpot == center)
                KingManager.attemptToBuildKing(buildSpot);
            //if (KingManager.moveToBuildLocation(buildSpot))
                Nav.moveTo(buildSpot);
        }
    }
}
