package sprint2.Helpers;

import battlecode.common.*;
import sprint2.Rat;
import sprint2.DataStructures.Gain;
import sprint2.Managers.Global;
import sprint2.Managers.VisionManager;
import sprint2.Utils.Calc;
import sprint2.Utils.RNG;

public class Target {
    public static MapLocation targetLocation;
    public static int targetSetRound;

    public static boolean exploring = false;
    public static boolean runningFromCat = false;
    public static MapLocation targetBeforeCat = null;

    public static final float MAP_LENGTH_MULTIPLIER = 1f;

    // 0 to 100
    public static int gatherCheeseScore() throws GameActionException {
        return Global.readGatherCheeseScore();
    }

    public static MapLocation getTargetLocation() throws GameActionException {
        while (expiredTargetLocation() || targetLocation == Rat.rc.getLocation()) 
            setTargetLocation();
        // Rat.rc.setIndicatorDot(targetLocation, 0, 0, 255);
        return targetLocation;
    }

    private static void setTargetLocation() throws GameActionException {
        if (runningFromCat && targetBeforeCat != null) {
            runningFromCat = false;        
            Explore.assignExplore(targetBeforeCat, true);
            targetLocation = Explore.getExploreTarget();
            exploring = true;
            targetSetRound = Rat.rc.getRoundNum() - expiredRounds() + 20;
            targetBeforeCat = null;
        } else {
            int chance = gatherCheeseScore();
            // if (exploring) chance = Math.max(0, chance - 30);
            if (RNG.rng.nextInt(100) < chance) {
                Mine.assignTargetCheeseMine();
                targetLocation = Mine.getTargetCheeseMine();
                if (targetLocation == null) System.out.println("KABOOSH");
                exploring = false;
            } else {
                Explore.assignExplore(null, false);
                targetLocation = Explore.getExploreTarget();
                exploring = true;
            }
            targetSetRound = Rat.rc.getRoundNum();
        }
    }

    private static boolean expiredTargetLocation() throws GameActionException {
        if (targetLocation == null) return true;
        if (exploring && Explore.expired()) return true;
        if (!exploring && Mine.expired()) return true;
        return Rat.rc.getRoundNum() - targetSetRound > expiredRounds();
    }

    public static void setAwayCatLocation(MapLocation cat) throws GameActionException {
        Explore.assignExplore(cat, false);
        targetBeforeCat = targetLocation;
        targetLocation = Explore.getExploreTarget();
        exploring = true;
        targetSetRound = Rat.rc.getRoundNum() - expiredRounds() + Constants.ROUNDS_RUN_FROM_CAT;
        runningFromCat = true;
    }

    public static void setAllyKingLocation(int rounds) throws GameActionException {
        Explore.assignExplore(VisionManager.allyRatKingLocation, true);
        targetLocation = Explore.getExploreTarget();
        exploring = true;
        targetSetRound = Rat.rc.getRoundNum() - expiredRounds() + rounds;
    }

    private static int expiredRounds() throws GameActionException {
        return (int) ((float)(Rat.W + Rat.H) / 2 * MAP_LENGTH_MULTIPLIER);
    }

    public static boolean isRunningFromCat() throws GameActionException {
        return runningFromCat;
    }
}
