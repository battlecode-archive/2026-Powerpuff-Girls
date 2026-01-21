package Nike.Helpers;

import Nike.Utils.RNG;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;
import Nike.Rat;
import Nike.Debug.Debug;
import Nike.Managers.*;

public class Mine {
    public static MapLocation targetCheeseMine = null;

    static final int SYM_HORIZONTAL = 1; // Binary 001
    static final int SYM_VERTICAL   = 2; // Binary 010
    static final int SYM_ROTATION   = 4; // Binary 100    

    public static MapLocation[] near;
    public static int nearCount = 0;
    
    public static MapLocation[] far;
    public static int farCount = 0;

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
        if (VisionManager.bigCheeseMine != null) {
            MapLocation ret = VisionManager.bigCheeseMine;
            VisionManager.bigCheeseMine = null;
            targetCheeseMine = VisionManager.bigCheeseMine;
            return ret;
        }
        return targetCheeseMine;
    }

    public static void assignTargetCheeseMine() throws GameActionException {
        targetCheeseMine = randomCheeseMine();
    }

    public static MapLocation randomCheeseMine() throws GameActionException {
        sortLocations();

        int nearWeight = 20;
        int nearTotal = nearWeight * nearCount;
        int farWeight = 18;
        int farTotal = farWeight * farCount;
        int total = nearTotal + farTotal;
        MapLocation loc;
        if (farCount == 0 || RNG.rng.nextInt(total) < nearTotal) {
            loc = near[RNG.rng.nextInt(nearCount)];
            return MapData.existingReflectionIncludingSelf(loc);
        } else {
            loc = far[RNG.rng.nextInt(farCount)];
            return MapData.existingReflectionIncludingSelf(loc);
        }
    }

    public static boolean knownCheeseMine(MapLocation mineLoc) throws GameActionException {
        MapLocation[] cheeseMines = VisionManager.globalCheeseMines;
        for (MapLocation loc: cheeseMines) {
            if (mineLoc.equals(loc)) return true;
            for (MapLocation ref: MapData.possibleReflections(loc)) {
                if (ref != null && ref.equals(mineLoc)) return true;    
            }
        }
        return false;
    }

    public static void sortLocations() throws GameActionException {
        int symmetryFlag = MapData.symmetry;
        MapLocation[] locations = VisionManager.globalCheeseMines;
        RobotController rc = Rat.rc;
        nearCount = 0;
        farCount = 0;
        
        if (near == null || near.length < locations.length) {
            near = new MapLocation[locations.length];
            far = new MapLocation[locations.length];
        }

        int width = rc.getMapWidth();
        int height = rc.getMapHeight();
        
        double centerX = (width - 1) / 2;
        double centerY = (height - 1) / 2;

        for (MapLocation loc : locations) {
            if (loc == null) continue; 

            boolean isNear = false;

            if ((symmetryFlag & SYM_HORIZONTAL) != 0) {
                if (Math.abs(loc.x - centerX) <= Rat.W / 6) {
                    isNear = true;
                }
            }
            else if ((symmetryFlag & SYM_VERTICAL) != 0) {
                if (Math.abs(loc.y - centerY) <= Rat.H / 6) {
                    isNear = true;
                }
            }
            else if ((symmetryFlag & SYM_ROTATION) != 0) {
                int temp = (Rat.H + Rat.W) / 6;
                double distSq = (loc.x - centerX) * (loc.x - centerX) + 
                                (loc.y - centerY) * (loc.y - centerY);
                if (distSq <= (temp * temp)) {
                    isNear = true;
                }
            }

            if (isNear) {
                near[nearCount++] = loc;
            } else {
                far[farCount++] = loc;
            }
        }
        // System.out.println("FOUND " + symmetryFlag + " " + nearCount + " " + farCount);
        // for (MapLocation loc: near)
        //     if (loc != null) System.out.println(loc);
        // for (MapLocation loc: far) 
        //     if (loc != null) System.out.println(loc);
    }
}
