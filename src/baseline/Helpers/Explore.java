package baseline.Helpers;

import baseline.Utils.RNG;

import battlecode.common.MapLocation;
import battlecode.common.RobotController;

public class Explore {
    MapLocation[] sectors = new MapLocation[9];

    RobotController rc;
    int mapWidth;
    int mapHeight;

    int sectorWidth;
    int sectorHeight;

    MapLocation currentExploreTarget = null;

    public Explore(RobotController rc) {
        this.rc = rc;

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
    }

    private boolean changeTargetCondition() {
        if (currentExploreTarget == null) return true;
        if (rc.getLocation().distanceSquaredTo(currentExploreTarget) < 9) return true;
        return false;
    }

    public MapLocation getExploreTarget() {
        if (changeTargetCondition()) {
            int idx = (int)(RNG.rng.nextInt(9));
            currentExploreTarget = sectors[idx];
        }

        return currentExploreTarget;
    }
}
