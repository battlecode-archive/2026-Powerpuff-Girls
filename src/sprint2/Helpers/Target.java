package sprint2.Helpers;

import battlecode.common.*;
import sprint2.Rat;
import sprint2.Managers.Global;
import sprint2.Managers.VisionManager;
import sprint2.Utils.Calc;
import sprint2.Utils.RNG;

public class Target {
    public static MapLocation targetLocation;
    public static int targetSetRound;

    public static boolean exploring = false;

    public static final float MAP_LENGTH_MULTIPLIER = 1f;

    // 0 to 100
    public static int gatherCheeseScore() throws GameActionException {
        // No cheesemines, only explore
        int amt = VisionManager.globalCheeseMines.length;
        if (amt == 0) return 0;

        // Running out of cheese, send all to cheesemines for now
        if (Rat.rc.getAllCheese() < Constants.DANGER_CHEESE_THRESHOLD) return 60;

        // Less than 2, half explore half gather
        if (amt <= 2) return 60;

        int totalAllyCount = Calc.determineNumBabyRats(Rat.rc.getCurrentRatCost());
        int alliesNearRatKingCnt = Global.readDefenderCount();
        int allyDefenderPercentage = alliesNearRatKingCnt * 100 / totalAllyCount;

        //System.out.println(alliesNearRatKingCnt + "/" + totalAllyCount);
        // System.out.println(alliesNearRatKingCnt + "/" + totalAllyCount);

        // Interpolate
        if (allyDefenderPercentage <= Constants.VALID_ALLY_DEFENDER_PERCENTAGE)
            return Constants.DEFAULT_CHEESE_SCORE;
        if (allyDefenderPercentage >= Constants.EXCEED_ALLY_DEFENDER_PERCENTAGE)
            return Constants.EXCEED_CHEESE_SCORE;
        int excessPercentage = allyDefenderPercentage - Constants.VALID_ALLY_DEFENDER_PERCENTAGE;
        float fraction = (float) excessPercentage / (Constants.EXCEED_ALLY_DEFENDER_PERCENTAGE - Constants.VALID_ALLY_DEFENDER_PERCENTAGE);
        int result = Constants.DEFAULT_CHEESE_SCORE - (int) (fraction * (Constants.DEFAULT_CHEESE_SCORE - Constants.EXCEED_CHEESE_SCORE));
        
        System.out.println(allyDefenderPercentage + " " + result);
        return result;
    }

    public static MapLocation getTargetLocation() throws GameActionException {
        if (expiredTargetLocation()) 
            setTargetLocation();
        // Rat.rc.setIndicatorDot(targetLocation, 0, 0, 255);
        return targetLocation;
    }

    private static void setTargetLocation() throws GameActionException {
        //System.out.println(gatherCheeseScore());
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
        return Rat.rc.getRoundNum() - targetSetRound > expiredRounds();
    }

    public static void setAwayCatLocation(MapLocation cat) throws GameActionException {
        Explore.assignExplore(cat);
        targetLocation = Explore.getExploreTarget();
        exploring = true;
        targetSetRound = Rat.rc.getRoundNum() - expiredRounds() + 5;
    }

    private static int expiredRounds() {
        return (int) ((float)(Rat.W + Rat.H) / 2 * MAP_LENGTH_MULTIPLIER);
    }
}
