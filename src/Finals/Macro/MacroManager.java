package Finals.Macro;

import Finals.Rat;
import Finals.Helpers.Constants;
import Finals.Managers.Global;
import Finals.Managers.MapData;
import Finals.Managers.VisionManager;
import Finals.Utils.RNG;
import battlecode.common.*;

public class MacroManager {
    public static final float MAP_LENGTH_MULTIPLIER = 1.5f;

    public static boolean exploring = true;
    public static boolean runningFromCat = false;
    public static MapLocation targetBeforeCat = null;

    public static int expiry;
    public static int prevSymm = 7;

    public static void assignTargetIfNeeded() throws GameActionException {
        if (
            expiredTargetLocation() || 
            Target.getTarget().equals(Rat.rc.getLocation()) ||
            (
                Rat.distTo(Target.getTarget()) > 81 && 
                prevSymm != MapData.symmetry && 
                Rat.rc.getRoundNum() > Constants.START_MAINTAIN_DURATION
            )
        ) {
            prevSymm = MapData.symmetry;
            decide();
        }
    }

    public static void decide() throws GameActionException {
        if (runningFromCat && targetBeforeCat != null) {
            runningFromCat = false;        
            Explore.assignExplore(targetBeforeCat, true);
            Target.setTarget(Explore.getExploreTarget());
            exploring = true;
            expiry = 20;
            targetBeforeCat = null;
            return;
        }

        MapLocation targetMine = null;
        int chance = gatherCheeseScore();
        if (
            (
                RNG.rng.nextInt(100) < chance &&
                VisionManager.bigCheeseMine == null
            ) ||
            Rat.rc.getHealth() <= Constants.RETREAT_HEALTH
        ) {
            Mine.assignTargetCheeseMine();
            targetMine = Mine.getTargetCheeseMine();
            Target.setTarget(targetMine);
            exploring = false;
        } 
        
        if (targetMine == null) {
            Explore.assignExplore(null, false);
            Target.setTarget(Explore.getExploreTarget());;
            exploring = true;
        }
    }

    private static boolean expiredTargetLocation() throws GameActionException {
        if (exploring && Explore.expired()) return true;
        if (!exploring && Mine.expired()) return true;
        return Target.roundsOnTarget() > expiredRounds();
    }

    public static boolean isRunningFromCat() throws GameActionException {
        return runningFromCat;
    }

    public static void setAwayCatLocation(MapLocation cat) throws GameActionException {
        Explore.assignExplore(cat, false);
        targetBeforeCat = Target.getTarget();
        Target.setTarget(Explore.getExploreTarget());
        exploring = true;
        expiry = Constants.ROUNDS_RUN_FROM_CAT;
        runningFromCat = true;
    }

    public static void setAllyKingLocation(int rounds) throws GameActionException {
        Explore.assignExplore(VisionManager.allyRatKingLocation, true);
        Target.setTarget(Explore.getExploreTarget());
        exploring = true;
        expiry = rounds;
    }

    private static int expiredRounds() throws GameActionException {
        return (int) ((float)(Rat.W + Rat.H) / 2 * MAP_LENGTH_MULTIPLIER);
    }

    public static int gatherCheeseScore() throws GameActionException {
        return Global.readGatherCheeseScore();
    }
}
