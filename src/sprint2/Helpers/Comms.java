package sprint2.Helpers;

import battlecode.common.*;
import sprint2.Rat;
import sprint2.Managers.Global;
import sprint2.Utils.Encoder;

public class Comms {
    public static final int CHEESE_MINE_VALUE = 1;
    public static final int SYMMETRY_VALUE = 5;
    public static final int ENEMY_LOCATION = 7;
    public static final int COMBAT_SQUEAK_TYPE = 6; //67 hahhahaha
    public static final int HELP_TYPE = 3;

    public static void squeakCheeseMine(MapLocation loc) throws GameActionException {
        int message = Encoder.Encode(CHEESE_MINE_VALUE, loc);
        // System.out.println("DELIVERED CHEESE MINE: " + loc.x + " " + loc.y);
        Rat.rc.squeak(message);
    }

    public static void squeakSymmetry(int symmetry) throws GameActionException {
        int message = Encoder.Encode(SYMMETRY_VALUE, new MapLocation(99, symmetry));
        // System.out.println("DELIVERED " + symmetry);
        Rat.rc.squeak(message);
    }
    public static void squeakEnemyKingLocation(MapLocation enemyLocation) {
        Rat.rc.squeak(Encoder.Encode(7, enemyLocation));
    }
    public static MapLocation getClosestEnemyKingLocationSqueaked(Message[] messages) {
        MapLocation location = null;
        for (int i = 0; i < messages.length; i ++) {
            if (Encoder.getType(messages[i].getBytes()) == 7) {
                MapLocation enemyLocation = new MapLocation(Encoder.getX(messages[i].getBytes()), Encoder.getY(messages[i].getBytes()));
                if (location == null || Rat.rc.getLocation().distanceSquaredTo(enemyLocation) < Rat.rc.getLocation().distanceSquaredTo(location))
                    location = enemyLocation;
            }
        }
        return location;
    }
    public static Message[] getSqueaksLastTurn() {
        return Rat.rc.readSqueaks(Rat.rc.getRoundNum() - 1);
    }
    public static void ratKingParse(int msg) throws GameActionException {
        int type = Encoder.getType(msg);
        int x = Encoder.getX(msg);
        int y = Encoder.getY(msg);

        if (type == CHEESE_MINE_VALUE) {
            MapLocation[] cheeseMineLocs = Global.readCheeseMineLocations();
            for (MapLocation loc: cheeseMineLocs) {
                if (loc.x == x && loc.y == y) return;
            }
            Global.addCheeseMine(x, y);
        } else if (type == SYMMETRY_VALUE) {
            int currSymm = Global.readSymmetry();
            if (currSymm != y) {
                currSymm &= y;
                Global.writeSymmetry(currSymm);
            }
        }
    }
    // stored as ally, enemy, ally, enemy, ally, enemy ...
    public static MapLocation[] getAllyandEnemyLocations() throws GameActionException {
        Message[] squeaks = Rat.rc.readSqueaks(Rat.rc.getRoundNum() - 1);
        MapLocation[] locations;
        int count = 0;
        for (Message message : squeaks) {
            if (Encoder.getType(message.getBytes()) == COMBAT_SQUEAK_TYPE) {
                count ++;
            }
        }
        locations = new MapLocation[count *2];
        int i = 0;
        for (Message message : squeaks) {
            int m = message.getBytes();
            if (Encoder.getType(m) == COMBAT_SQUEAK_TYPE) {
                MapLocation allyLocation = Encoder.getAllyLocation(m);
                MapLocation enemyLocation = Encoder.getEnemyLocation(m);
                locations[i ++] = allyLocation;
                locations[i ++] = enemyLocation;
            }
        }
        return locations;
    }
    public static void squeakSelfandEnemyLocation(MapLocation self, MapLocation enemy) {
        Rat.rc.squeak(Encoder.encodeTwoLocations(COMBAT_SQUEAK_TYPE, self, enemy));
    }
    // squeak for help if see enemy
    public static void squeakHelp(MapLocation enemy) {
        Rat.rc.squeak(Encoder.Encode(HELP_TYPE, enemy));
    }
    public static void squeakHelpReply() {
        Rat.rc.squeak(000);
    }
    public static MapLocation getHelpLocation(Message[] messages) throws GameActionException {
        MapLocation target = null;
        
        for (Message message : messages) {
            int m = message.getBytes();
            if (Encoder.getType(m) == HELP_TYPE) {
                MapLocation loc = new MapLocation(Encoder.getX(m), Encoder.getY(m));
                if (target == null || Rat.rc.getLocation().distanceSquaredTo(loc) < Rat.rc.getLocation().distanceSquaredTo(target))
                    target = loc;
            }
        }
        return target;
    }
}
