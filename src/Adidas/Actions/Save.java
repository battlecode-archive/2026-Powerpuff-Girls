package Adidas.Actions;

import battlecode.common.*;
import Adidas.Helpers.Comms;
import Adidas.Helpers.Constants;
import Adidas.Managers.VisionManager;
import Adidas.Utils.Encoder;
import Adidas.Helpers.Nav;
import Adidas.Rat;


public class Save {
    private static MapLocation saveLoc = null;
    public static void run() throws GameActionException {
        if (Rat.rc.canTurn() && Rat.rc.getLocation().directionTo(saveLoc) != Direction.CENTER)
            Rat.rc.turn(Rat.rc.getLocation().directionTo(saveLoc));
    }

    public static boolean check() throws GameActionException {

        MapLocation curLoc = Rat.rc.getLocation();
        Message[] messages = VisionManager.messages;
        if (messages.length != 0) {
            for (Message message : messages) {
                int bytes = message.getBytes();
                int type = Encoder.getType(bytes);
                if (type == Comms.CARRIED_VALUE) {
                    if (saveLoc == null || curLoc.distanceSquaredTo(saveLoc) > curLoc.distanceSquaredTo(message.getSource()))
                        saveLoc = message.getSource();
                    return true;
                }
            }
        }

        return false;
    }
}


