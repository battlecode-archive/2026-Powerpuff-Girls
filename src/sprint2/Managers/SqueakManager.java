package sprint2.Managers;

import battlecode.common.*;
import previous.Utils.Encoder;

public class SqueakManager {
    public static Message[] messages;
    
    public static RobotController rc;
    public static void init(RobotController robot) {
        rc = robot;
    }
    public static MapLocation getClosestEnemyLocationSqueaked() {
        MapLocation location = null;
        for (int i = 0; i < messages.length; i ++) {
            if (Encoder.getType(messages[i].getBytes()) == 7) {
                MapLocation enemyLocation = new MapLocation(Encoder.getX(messages[i].getBytes()), Encoder.getY(messages[i].getBytes()));
                if (location == null || rc.getLocation().distanceSquaredTo(enemyLocation) < rc.getLocation().distanceSquaredTo(location))
                    location = enemyLocation;
            }
        }
        return location;
    }
    public static int sameEnemyLocation(MapLocation location) {
        int count = 0;
        for (int i = 0; i < messages.length; i ++) {
            if (Encoder.getType(messages[i].getBytes()) == 7 &&
                        location.x == Encoder.getX(messages[i].getBytes()) && location.y == Encoder.getY(messages[i].getBytes()))
                count ++;
        }
        return count;
    }
    public static void updateMessagesLastTurn() throws GameActionException {
        messages = rc.readSqueaks(rc.getRoundNum() - 1);
    }
    public static void squeakEnemyLocation(MapLocation enemyLocation) {
        rc.squeak(Encoder.Encode(7, enemyLocation));
    }
}
