package sprint2.Helpers;

import battlecode.common.*;
import sprint2.Rat;
import sprint2.Managers.VisionManager;
import sprint2.Utils.RNG;

public class Target {
    public static MapLocation targetLocation;
    public static int targetSetRound;

    public static boolean exploring = false;

    public static final float MAP_LENGTH_MULTIPLIER = 1.8f;

    // 0 to 100
    public static int gatherCheeseScore() throws GameActionException {
        if (VisionManager.globalCheeseMines.length <= 2)
            return 0;
        return 50;
    }

    public static MapLocation getTargetLocation() throws GameActionException {
        if (expiredTargetLocation()) 
            setTargetLocation();
        return targetLocation;
    }

    private static void setTargetLocation() throws GameActionException {
        if (RNG.rng.nextInt(100) < gatherCheeseScore()) {
            Mine.assignTargetCheeseMine();
            targetLocation = Mine.getTargetCheeseMine();
            exploring = false;
        } else {
            Explore.assignExplore(null);
            targetLocation = Explore.getExploreTarget();
            exploring = true;
        }
        targetSetRound = Rat.rc.getRoundNum();
    }

    private static boolean expiredTargetLocation() throws GameActionException {
        if (targetLocation == null) return true;
        if (exploring && Explore.expired()) return true;
        if (!exploring && Mine.expired()) return true;
        return Rat.rc.getRoundNum() - targetSetRound > (float)(Rat.W + Rat.H) / 2 * MAP_LENGTH_MULTIPLIER;
    }
}
