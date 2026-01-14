package sprint2.Helpers;

import sprint2.Utils.RNG;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import sprint2.Managers.*;

public class Mine {
    public static MapLocation randomCheeseMine() throws GameActionException {
        MapLocation[] cheeseMines = Global.readCheeseMineLocations();
        return cheeseMines[RNG.rng.nextInt(cheeseMines.length)];
    }

    public static boolean knownCheeseMine(MapLocation mineLoc) throws GameActionException {
        MapLocation[] cheeseMines = Global.readCheeseMineLocations();
        for (MapLocation loc: cheeseMines) {
            if (mineLoc == loc) return true;
        }
        return false;
    }
}
