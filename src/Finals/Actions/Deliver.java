package Finals.Actions;

import battlecode.common.*;

import Finals.Managers.Global;
import Finals.Managers.MapData;
import Finals.Rat;
//import Finals.Debug.debug;
import Finals.Helpers.Comms;
import Finals.Helpers.Constants;
import Finals.Helpers.Nav;
import Finals.Helpers.Target;
import Finals.Managers.VisionManager;

// ASSUMES GLOBAL HAS BEEN UPDATED
public class Deliver {
    public static void run() throws GameActionException {
        if (VisionManager.unknownCheeseMine != null) {
            Rat.rc.setIndicatorDot(VisionManager.unknownCheeseMine, 255, 255, 255);
        }

        // if (Rat.rc.getHealth() <= Constants.RETREAT_HEALTH && far()) {
        //     Target.setAllyKingLocation(100);
        // }

        MapLocation kingLoc = VisionManager.allyRatKingLocation;
        Nav.moveTo(kingLoc);
        transmit(kingLoc);
    }

    public static boolean check() throws GameActionException {
        return (         
            (
                // GREEDY ASSUMES CHEESE IS CHECKED BEFORE DELIVER
                Rat.rc.getRawCheese() >= Constants.CHEESE_RETREAT_LIMIT
            )
            ||
            (
                Rat.rc.getRawCheese() >= Constants.CHEESE_DEFAULT_LIMIT && 
                (
                    Rat.rc.getRawCheese() < Constants.DANGER_CHEESE_THRESHOLD ||
                    (
                        hasInfoToRelay() && Rat.rc.getRoundNum() > Constants.START_MAINTAIN_DURATION
                    ) ||
                    VisionManager.enemies.length > 0
                )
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
            rawCheeseCount >= Constants.CHEESE_DEFAULT_LIMIT
        ) { 
            if (rc.canTurn() ) {//&& Rat.dirTo(kingLoc) != Direction.CENTER) 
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
}
