package Nike.Helpers;

import Nike.Utils.RNG;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotController;
import battlecode.common.UnitType;
import Nike.Rat;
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
            Rat.rc.getLocation().distanceSquaredTo(targetCheeseMine) <= 2 || 
            (
                Rat.rc.getLocation().distanceSquaredTo(targetCheeseMine) < 9 && 
                VisionManager.allies.length >= 2 &&
                VisionManager.messages.length == 0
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
        targetCheeseMine = randomUncontrolledCheeseMine();
    }

    public static MapLocation randomUncontrolledCheeseMine() throws GameActionException {
        sortLocations();

        int nearIdx = 0;
        int nearCapacity = near.length * (MapData.reflectionCount() + 1);
        MapLocation[] nearUncontrolled = new MapLocation[nearCapacity];
        for (MapLocation loc: near) {
            if (loc != null) {
                if (!kingOnMine(loc, true)) nearUncontrolled[nearIdx++] = loc;
                for (MapLocation ref: MapData.possibleReflections(loc)) {
                    if (ref != null && !kingOnMine(ref, true))
                    nearUncontrolled[nearIdx++] = ref;
                }
            } 
        }

        int farIdx = 0;
        int farCapacity = far.length * (MapData.reflectionCount() + 1);
        MapLocation[] farUncontrolled = new MapLocation[farCapacity];
        for (MapLocation loc: far) {
            if (loc != null) {
                if (!kingOnMine(loc, true)) farUncontrolled[farIdx++] = loc;
                for (MapLocation ref: MapData.possibleReflections(loc)) {
                    if (ref != null && !kingOnMine(ref, true))
                    farUncontrolled[farIdx++] = ref;
                }
            } 
        }

        // Debug.printMapLocArray(nearUncontrolled);
        // Debug.printMapLocArray(farUncontrolled);

        int nearWeight = 3;
        int nearTotal = nearWeight * nearIdx;
        int farWeight = 2;
        int farTotal = farWeight * farIdx;
        int total = nearTotal + farTotal;
        if (nearIdx != 0 && RNG.rng.nextInt(total) < nearTotal) {
            int idx = RNG.rng.nextInt(nearIdx);
            return nearUncontrolled[idx];
        } 
        
        if (farIdx != 0) {
            int idx = RNG.rng.nextInt(farIdx);
            return farUncontrolled[idx];
        }

        if (nearIdx != 0) {
            int idx = RNG.rng.nextInt(nearIdx);
            return nearUncontrolled[idx];
        } 

        return null;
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

    public static boolean kingOnMine(MapLocation mineLoc, boolean includeSelf) throws GameActionException {
        if (includeSelf) {
            for (MapLocation kingLoc: VisionManager.allAllyRatKingLocations) {
                if (kingLoc.distanceSquaredTo(mineLoc) <= 10) {
                    return true;
                }
            }
            return false;
        }

        for (MapLocation kingLoc: VisionManager.allAllyRatKingLocations) {
            if (kingLoc.distanceSquaredTo(Rat.rc.getLocation()) <= 2 && Rat.rc.getType() == UnitType.RAT_KING) continue;
            if (kingLoc.distanceSquaredTo(mineLoc) <= 10) {
                return true;
            }
        }
        return false;          
    }

    public static void sortLocations() throws GameActionException {
        int symmetryFlag = MapData.symmetry;
        MapLocation[] locations = Global.readCheeseMineLocations();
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
