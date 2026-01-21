package Nike.Actions;

import battlecode.common.*;

import Nike.Managers.Global;
import Nike.Managers.MapData;
import Nike.Rat;
//import Nike.Debug.debug;
import Nike.Helpers.Comms;
import Nike.Helpers.Constants;
import Nike.Helpers.Nav;
import Nike.Helpers.Target;
import Nike.Managers.VisionManager;

// ASSUMES GLOBAL HAS BEEN UPDATED
public class Deliver {
    public static void run() throws GameActionException {
        if (VisionManager.unknownCheeseMine != null) {
            Rat.rc.setIndicatorDot(VisionManager.unknownCheeseMine, 255, 255, 255);
        }

        if (Rat.rc.getHealth() <= Constants.RETREAT_HEALTH && far()) {
            Target.setAllyKingLocation(100);
        }

        MapLocation kingLoc = VisionManager.allyRatKingLocation;
        
        if (kingLoc != null) {
            transmit(kingLoc);
            Nav.moveTo(kingLoc);
        }
    }

    public static boolean check() throws GameActionException {
        return (         
            Rat.rc.getRawCheese() >= Constants.CHEESE_RETREAT_LIMIT
            || 
            (
                Rat.rc.getHealth() <= Constants.RETREAT_HEALTH && 
                far()
            ) 
            ||
            (
                Rat.rc.getRawCheese() >= Constants.CHEESE_DEFAULT_LIMIT && 
                hasInfoToRelay()
            )
        );
    }

    public static void transmit(MapLocation kingLoc) throws GameActionException {
        RobotController rc = Rat.rc;
        int rawCheeseCount = rc.getRawCheese();
        if (hasInfoToRelay()) {
            Rat.rc.setIndicatorString("HAVE INFO");        
            if (kingLoc.isWithinDistanceSquared(rc.getLocation(), GameConstants.SQUEAK_RADIUS_SQUARED)) {
                relayInfo();
            }
        }

        if (
            kingLoc.isWithinDistanceSquared(rc.getLocation(), GameConstants.CHEESE_TRANSFER_RADIUS_SQUARED) &&
            rawCheeseCount >= 20
        ) { 
            if (rc.canTurn() ) {//&& Rat.dirTo(kingLoc) != Direction.CENTER) 
                System.out.println(Rat.rc.getLocation() + ", " + kingLoc);
                System.out.println(Global.readBuildKingFlag());
                printGlobalArray();
                rc.turn(Rat.dirTo(kingLoc));
            }
            if (rc.canTransferCheese(kingLoc, rawCheeseCount)) {
                rc.transferCheese(kingLoc, rawCheeseCount);
            }
        }
    }

    public static void relayInfo() throws GameActionException {
        if ((Global.readSymmetry() & MapData.symmetry) < Global.readSymmetry()) {
            Comms.squeakSymmetry(MapData.symmetry);
            // System.out.println("SYMMETRY");
        }
        if (VisionManager.unknownCheeseMine != null) {
            Comms.squeakCheeseMine(VisionManager.unknownCheeseMine);
            // System.out.println("CHEESE MINE");
        }
    }

    public static boolean far() throws GameActionException {
        return (
            Rat.rc.getRawCheese() > Constants.CHEESE_DEFAULT_LIMIT && 
            Rat.distTo(VisionManager.allyRatKingLocation) >= 1.4f * (Math.max(Rat.H, Rat.W) * Math.max(Rat.H, Rat.W) / 4)
        );
    }

    public static boolean hasInfoToRelay() throws GameActionException {
        return (
            VisionManager.unknownCheeseMine != null || 
            (Global.readSymmetry() & MapData.symmetry) < Global.readSymmetry()
        );
    }
    public static void printGlobalArray() throws GameActionException {
        String x = "GLOBAL ARRAY: ";
        for (int i = 0; i < 10; i ++) {
            x += i + ": (" + Rat.rc.readSharedArray(i) + ") ";
        }
        System.out.println(x);
    }
}
