package Nike.Actions;

import battlecode.common.*;
import Nike.Helpers.Comms;
import Nike.Helpers.Constants;
import Nike.Managers.VisionManager;
import Nike.Utils.Encoder;
import Nike.Helpers.Micro;
import Nike.Helpers.Nav;
import Nike.Rat;


public class Save {

    public static int closestCarriedRatX = -1;
    public static int closestCarriedRatY = -1;
    public static int saveTurnCount = 2;
    public static int saveAttempts = saveTurnCount;

    public static void run() throws GameActionException {
        RobotController rc = Rat.rc;

        MapLocation carriedRat = new MapLocation(closestCarriedRatX, closestCarriedRatY);
        Direction direction = rc.getLocation().directionTo(carriedRat);
        if (direction == Direction.CENTER) return;

        if (rc.canCarryRat(carriedRat)) {
            rc.carryRat(carriedRat);
        } else {
            Nav.simpleMove(direction);
            saveTurnCount -= 1;
        }

        if (saveTurnCount == 0) {
            closestCarriedRatX = -1;
            closestCarriedRatY = -1;
            saveTurnCount = saveAttempts;
        }

    }

    public static boolean check() throws GameActionException {

        if (closestCarriedRatX != -1 && closestCarriedRatY != -1) return true;

        Message[] messages = VisionManager.messages;
        if (messages.length != 0) {
            for (Message message : messages) {
                int bytes = message.getBytes();
                int type = Encoder.getType(bytes);
                if (type == Comms.CARRIED_VALUE) {
                    closestCarriedRatX = Encoder.getX(bytes);
                    closestCarriedRatY = Encoder.getY(bytes);
                    saveTurnCount = saveAttempts;
                    return true;
                }
            }
        }

        return false;
    }
}


