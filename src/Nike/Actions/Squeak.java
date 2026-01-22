package Nike.Actions;

import battlecode.common.*;
import previous.Utils.Encoder;
import Nike.Helpers.Nav;
import Nike.Helpers.Comms;
import Nike.Helpers.Constants;
import Nike.Managers.Global;
import Nike.Managers.VisionManager;
import Nike.Rat;

public class Squeak {
    public static RobotInfo enemyRatKing = null;
    public static boolean discoverEnemyKingLocation() throws GameActionException {
        if (enemyRatKing == null)
            return false;
        MapLocation loc = Global.readEnemyKingLoc();
        if (loc != null && loc.distanceSquaredTo(enemyRatKing.getLocation()) <= 49)
            return false;
        
        //System.out.println(enemyRatKing.getLocation());
        if (VisionManager.allyRatKingLocation.distanceSquaredTo(Rat.rc.getLocation()) < 9) {
            //squeak some info here
            Comms.squeakEnemyKingLoc(enemyRatKing.getLocation());
            enemyRatKing = null;
            return false;
        }
        else {
            Nav.moveTo(VisionManager.allyRatKingLocation);
            return true;
        }
    }
    public static void hearEnemyKinglocation() throws GameActionException {
        Message[] messages = Rat.rc.readSqueaks(Rat.rc.getRoundNum() - 1);
        for (Message m : messages) {
            System.out.println(Encoder.getType(m.getBytes()));
            if (Encoder.getType(m.getBytes()) == Comms.ENEMY_KING_LOCATION) {
                MapLocation loc = new MapLocation(Encoder.getX(m.getBytes()), Encoder.getY(m.getBytes()));
                if (Encoder.getX(m.getBytes()) == 61 && Encoder.getY(m.getBytes()) == 61)
                    loc = new MapLocation(1023, 1023);
                Global.writeEnemyKingLoc(loc);
                System.out.println(Global.readEnemyKingLoc());
            }
        }
    }

    public static void squeakBeingCarried(boolean carried) throws GameActionException {
        if (carried) {
            MapLocation currentLoc = Rat.rc.getLocation();
            Comms.squeakBeingCarried(currentLoc); 
        }
    }
}
