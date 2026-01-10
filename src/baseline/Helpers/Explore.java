package baseline.Helpers;

import baseline.Utils.RNG;

import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class Explore {
    int ROUNDS_TO_REACH_TARGET = 40;
    MapLocation[] sectors = new MapLocation[10];
    MapData mapData;

    RobotController rc;
    int mapWidth;
    int mapHeight;

    int sectorWidth;
    int sectorHeight;

    MapLocation currentExploreTarget = null;
    int targetDecidedRound = 0;

    public Explore(RobotController rc, MapData mapData) {
        this.rc = rc;
        this.mapData = mapData;

        mapWidth = rc.getMapWidth();
        mapHeight = rc.getMapHeight();
        sectorWidth = mapWidth/3;
        sectorHeight = mapHeight/3;

        // sectors[0] = new MapLocation(sectorWidth/2, 2*sectorHeight + sectorHeight/2); // top left
        // sectors[1] = new MapLocation(sectorWidth + sectorWidth/2, 2*sectorHeight + sectorHeight/2); // top center
        // sectors[2] = new MapLocation(2*sectorWidth + sectorWidth/2, 2*sectorHeight + sectorHeight/2); // top right
        // sectors[3] = new MapLocation(sectorWidth/2, sectorHeight + sectorHeight/2); // middle left
        // sectors[4] = new MapLocation(sectorWidth + sectorWidth/2, sectorHeight + sectorHeight/2); // middle
        // sectors[5] = new MapLocation(2*sectorWidth + sectorWidth/2, sectorHeight + sectorHeight/2); // middle right
        // sectors[6] = new MapLocation(sectorWidth/2, sectorHeight/2); // bottom left
        // sectors[7] = new MapLocation(sectorWidth + sectorWidth/2, sectorHeight/2); // bottom middle
        // sectors[8] = new MapLocation(2*sectorWidth + sectorWidth/2, sectorHeight/2); // bottom right
        sectors[0] = new MapLocation(0, mapHeight - 1); // top left corner
        sectors[1] = new MapLocation(mapWidth/2, mapHeight - 1); // top center edge
        sectors[2] = new MapLocation(mapWidth - 1, mapHeight - 1); // top right corner
        sectors[3] = new MapLocation(0, mapHeight/2); // middle left edge
        sectors[4] = new MapLocation(sectorWidth + sectorWidth/2, sectorHeight + sectorHeight/2); // middle (unchanged)
        sectors[5] = new MapLocation(mapWidth - 1, mapHeight/2); // middle right edge
        sectors[6] = new MapLocation(0, 0); // bottom left corner
        sectors[7] = new MapLocation(mapWidth/2, 0); // bottom middle edge
        sectors[8] = new MapLocation(mapWidth - 1, 0); // bottom right corner
        sectors[9] = new MapLocation(sectorWidth + sectorWidth/2, sectorHeight + sectorHeight/2); // middle (unchanged)
    }

    private boolean changeTargetCondition() {
        if (currentExploreTarget == null) return true;
        if (rc.getLocation().distanceSquaredTo(currentExploreTarget) < 5) return true;
        if (rc.getRoundNum() - targetDecidedRound > ROUNDS_TO_REACH_TARGET) return true;
        if (rc.canSenseLocation(currentExploreTarget)) return true;
        if (mapData.getMapInfo(currentExploreTarget) != null) return true;
        return false;
    }

    public MapLocation getExploreTarget() {
        if (changeTargetCondition()) {
            pickNewTarget();
        }

        return currentExploreTarget;
    }

    private void pickNewTarget() {
        targetDecidedRound = rc.getRoundNum();

        int offset = RNG.rng.nextInt(sectors.length);

        for (int i = 0; i < sectors.length; i++) {
            int idx = (offset + i) % sectors.length;
            MapLocation potentialTarget = sectors[idx];

            if (mapData.getMapInfo(potentialTarget) == null) {
                currentExploreTarget = potentialTarget;
                return;
            }
        }

        // Map is fully explored
        int idx = RNG.rng.nextInt(sectors.length);
        currentExploreTarget = sectors[idx];
    }
}
