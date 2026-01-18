package sprint2.Helpers;

import sprint2.Utils.RNG;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import sprint2.Rat;
import sprint2.Managers.*;

public class Mine {
    public static MapLocation targetCheeseMine = null;

    public static boolean expired() throws GameActionException {
        if (targetCheeseMine == null) return true;
        return (
            Rat.rc.getLocation().distanceSquaredTo(targetCheeseMine) < 2 || 
            (
                Rat.rc.getLocation().distanceSquaredTo(targetCheeseMine) < 10 && 
                VisionManager.allies.length >= 3 &&
                VisionManager.enemies.length == 0   
            )
        );
    }

    public static MapLocation getTargetCheeseMine() throws GameActionException {
        return targetCheeseMine;
    }

    public static void assignTargetCheeseMine() throws GameActionException {
        targetCheeseMine = randomCheeseMine();
        
        if (canExploreCheeseMineReflection()) {
            MapLocation randRef = MapData.existingReflection(randomCheeseMine());
            if (randRef != null) targetCheeseMine = randRef;
        }
        // int refs = MapData.reflectionCount();
        // float param = 1.5f;
        // float total = 1 + refs * param;

    }

    public static MapLocation randomCheeseMine() throws GameActionException {
        MapLocation[] cheeseMines = VisionManager.globalCheeseMines;
        return cheeseMines[RNG.rng.nextInt(cheeseMines.length)];
    }

    public static boolean knownCheeseMine(MapLocation mineLoc) throws GameActionException {
        MapLocation[] cheeseMines = VisionManager.globalCheeseMines;
        for (MapLocation loc: cheeseMines) {
            if (mineLoc.equals(loc)) return true;
            // for (MapLocation ref: MapData.possibleReflections(loc)) {
            //     if (ref != null && ref.equals(mineLoc)) return true;    
            // }
        }
        return false;
    }

    public static boolean canExploreCheeseMineReflection() throws GameActionException {
        return RNG.rng.nextInt(100) < Target.gatherCheeseScore();
    }
}
