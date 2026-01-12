package sprint2.Helpers;

import sprint2.Rat;
import sprint2.Managers.MapData;
import sprint2.Utils.RNG;
import battlecode.common.*;

public class Explore {
    public static int ROUNDS_TO_REACH_TARGET = 40;
    public static MapLocation[] sectors = new MapLocation[9];

    public static MapLocation currentExploreTarget = null;
    public static int targetDecidedRound = 0;
    
    public static void init() throws GameActionException {
        int mapWidth = Rat.rc.getMapWidth();
        int mapHeight = Rat.rc.getMapHeight();
        int sectorWidth = mapWidth/3;
        int sectorHeight = mapHeight/3;

        sectors[0] = new MapLocation(0, mapHeight - 1); // top left corner
        sectors[1] = new MapLocation(mapWidth/2, mapHeight - 1); // top center edge
        sectors[2] = new MapLocation(mapWidth - 1, mapHeight - 1); // top right corner
        sectors[3] = new MapLocation(0, mapHeight/2); // middle left edge
        sectors[4] = new MapLocation(sectorWidth + sectorWidth/2, sectorHeight + sectorHeight/2); // middle (unchanged)
        sectors[5] = new MapLocation(mapWidth - 1, mapHeight/2); // middle right edge
        sectors[6] = new MapLocation(0, 0); // bottom left corner
        sectors[7] = new MapLocation(mapWidth/2, 0); // bottom middle edge
        sectors[8] = new MapLocation(mapWidth - 1, 0); // bottom right corner
    }

    private boolean changeTargetCondition() {
        if (currentExploreTarget == null) return true;
        if (Rat.rc.getLocation().distanceSquaredTo(currentExploreTarget) < 5) return true;
        if (Rat.rc.getRoundNum() - targetDecidedRound > ROUNDS_TO_REACH_TARGET) return true;
        if (Rat.rc.canSenseLocation(currentExploreTarget)) return true;
        if (MapData.getMapInfo(currentExploreTarget) != null) return true;
        return false;
    }

    public MapLocation getExploreTarget() {
        if (changeTargetCondition()) {
            pickNewTarget();
        }

        return currentExploreTarget;
    }

    private void pickNewTarget() {
        targetDecidedRound = Rat.rc.getRoundNum();

        int offset = RNG.rng.nextInt(sectors.length);

        for (int i = 0; i < sectors.length; i++) {
            int idx = (offset + i) % sectors.length;
            MapLocation potentialTarget = sectors[idx];

            if (MapData.getMapInfo(potentialTarget) == null) {
                currentExploreTarget = potentialTarget;
                return;
            }
        }

        // Map is fully explored
        int idx = RNG.rng.nextInt(sectors.length);
        currentExploreTarget = sectors[idx];
    }
}
