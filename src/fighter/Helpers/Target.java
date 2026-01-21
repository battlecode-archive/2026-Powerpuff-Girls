package fighter.Helpers;

import battlecode.common.*;
import fighter.Rat;
import fighter.DataStructures.Gain;
import fighter.Managers.Global;
import fighter.Managers.MapData;
import fighter.Managers.VisionManager;
import fighter.Utils.Calc;
import fighter.Utils.RNG;

public class Target {
    public static MapLocation targetLocation;
    public static int targetSetRound;

    public static boolean exploring = false;
    public static boolean runningFromCat = false;
    public static MapLocation targetBeforeCat = null;

    public static int prevSymm = 7;

    public static final float MAP_LENGTH_MULTIPLIER = 1f;

    // 0 to 100
    public static int gatherCheeseScore() throws GameActionException {
        return Global.readGatherCheeseScore();
    }

    public static MapLocation getTargetLocation() throws GameActionException {
        while (
            expiredTargetLocation() || targetLocation.equals(Rat.rc.getLocation()) ||
            (
                Rat.distTo(targetLocation) > 30 && prevSymm != MapData.symmetry
            )
        ) {
            prevSymm = MapData.symmetry;
            setTargetLocation();
        }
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
                //System.out.println("ASSIGNED " + targetLocation);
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
