package sprint2.Actions;

import battlecode.common.*;
import sprint2.Helpers.Comms;
import sprint2.Helpers.Constants;
import sprint2.Managers.VisionManager;
import sprint2.Helpers.Micro;
import sprint2.Helpers.Nav;
import sprint2.Rat;


public class Save {

    public static int closestCarriedRatX = -1;
    public static int closestCarriedRatY = -1;
    public static int saveTurnCount = 5;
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

        Message[] messages = Rat.rc.readSqueaks(Rat.rc.getRoundNum());

        if (messages.length != 0) {
            for (Message message : messages) {
                int[] decodedMessage = Comms.ratParse(message.getBytes());
                int type = decodedMessage[0];
                if (type == Comms.CARRIED_VALUE) {
                    closestCarriedRatX = decodedMessage[1];
                    closestCarriedRatY = decodedMessage[2];
                    saveTurnCount = saveAttempts;
                    return true;
                }
            }
        }

        return false;
    }
}


