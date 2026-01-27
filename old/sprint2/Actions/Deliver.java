package sprint2.Actions;

import battlecode.common.*;
import sprint2.Managers.Global;
import sprint2.Managers.MapData;
import sprint2.Rat;
import sprint2.Helpers.Comms;
import sprint2.Helpers.Constants;
import sprint2.Helpers.Nav;
import sprint2.Helpers.Target;
import sprint2.Managers.VisionManager;

// ASSUMES GLOBAL HAS BEEN UPDATED
public class Deliver {
    public static void run() throws GameActionException {
        if (VisionManager.unknownCheeseMine != null) {
            Rat.rc.setIndicatorDot(VisionManager.unknownCheeseMine, 255, 255, 255);
        }

        if (lowAndFar()) {
            Target.setAllyKingLocation(100);
        }

        MapLocation kingLoc = VisionManager.allyRatKingLocation;
        if (kingLoc == null) {
            System.out.println("NULL");
        }
        else 
            transmit(kingLoc);
        Nav.moveTo(kingLoc);
    }

    public static boolean check() throws GameActionException {
        return (         
            Rat.rc.getRawCheese() >= Constants.CHEESE_RETREAT_LIMIT
            || 
            (
                Rat.rc.getHealth() <= Constants.RETREAT_HEALTH && 
                lowAndFar()
            ) 
            ||
            (
                Rat.rc.getRawCheese() >= Constants.CHEESE_DEFAULT_LIMIT && 
                hasInfoToRelay()
            )
            ||
            (
                Rat.rc.getRawCheese() >= Constants.CHEESE_DEFAULT_LIMIT &&
                Rat.rc.getRoundNum() <= Constants.START_MAINTAIN_DURATION
            )
        );
    }

    public static void transmit(MapLocation kingLoc) throws GameActionException {
        RobotController rc = Rat.rc;        
        int rawCheeseCount = rc.getRawCheese();
        if (hasInfoToRelay()) {
            if (kingLoc.isWithinDistanceSquared(rc.getLocation(), GameConstants.SQUEAK_RADIUS_SQUARED)) {
                relayInfo();
            }
        }

        if (
            kingLoc.isWithinDistanceSquared(rc.getLocation(), GameConstants.CHEESE_TRANSFER_RADIUS_SQUARED) &&
            rawCheeseCount >= 20
        ) {
            if (rc.canTurn())
                rc.turn(Rat.dirTo(kingLoc));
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

    public static boolean lowAndFar() throws GameActionException {
        return (
            Rat.rc.getRawCheese() >= Constants.CHEESE_DEFAULT_LIMIT && 
            Rat.distTo(VisionManager.allyRatKingLocation) >= 1.4f * (Math.max(Rat.H, Rat.W) * Math.max(Rat.H, Rat.W) / 4)
        );
    }

    public static boolean hasInfoToRelay() throws GameActionException {
        return (
            VisionManager.unknownCheeseMine != null || 
            (Global.readSymmetry() & MapData.symmetry) < Global.readSymmetry()
        );
    }
}
