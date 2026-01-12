package sprint2.Managers;

import battlecode.common.*;
import sprint2.Rat;

public class MapData {
    private static MapInfo[][] mapInfos;
    public static int mapWidth, mapHeight;

    // VERTICAL BIT || HORIZONTAL BIT || ROTATIONAL BIT
    public static int symmetry = 7;

    public static void init() {
        mapWidth = Rat.rc.getMapWidth();
        mapHeight = Rat.rc.getMapHeight();
        mapInfos = new MapInfo[mapWidth][mapHeight];
    }

    public static void update(MapInfo[] sensedInfos) throws GameActionException {
        for (MapInfo m: sensedInfos) {
            MapLocation loc = m.getMapLocation();
            mapInfos[loc.x][loc.y] = m;
        }
    }

    public static void updateSymmmetry(MapInfo[] mapInfos) {
        if (symmetry == 1 || symmetry == 2 || symmetry == 4) return;

        if ((symmetry & (1 << 0)) != 0) {
            for (MapInfo mapInfo: mapInfos) {
                int res = checkVerticalSymmetry(mapInfo);
                if (res == 1) symmetry &= ~(1 << 0);
            }
        }
        if ((symmetry & (1 << 1)) != 0) {
            for (MapInfo mapInfo: mapInfos) {
                int res = checkHorizontalSymmetry(mapInfo);
                if (res == 1) symmetry &= ~(1 << 1);
            }
        }
        if ((symmetry & (1 << 2)) != 0) {
            for (MapInfo mapInfo: mapInfos) {
                int res = checkRotationalSymmetry(mapInfo);
                if (res == 1) symmetry &= ~(1 << 2);
            }
        }
    }


    public static MapInfo getMapInfo(MapLocation loc) {
        return mapInfos[loc.x][loc.y];
    }

    public static MapLocation[] possibleReflections(MapLocation loc) {
        int x = loc.x; int y = loc.y;
        MapLocation[] res = new MapLocation[3];
        if ((symmetry & (1 << 0)) != 0)
            res[0] = new MapLocation(mapWidth - 1 - x, y);
        else
            res[0] = null;
        if ((symmetry & (1 << 1)) != 0)
            res[1] = new MapLocation(x, mapHeight - 1 - y);
        else
            res[1] = null;
        if ((symmetry & (1 << 2)) != 0)
            res[2] = new MapLocation(mapWidth - 1 - x, mapHeight - 1 - y);
        else
            res[2] = null;
        return res;
    }

    public static int checkVerticalSymmetry(MapInfo mapInfo) {
        MapLocation loc = mapInfo.getMapLocation();
        int x = loc.x; int y = loc.y;
        MapInfo vertInfo = mapInfos[mapWidth - 1 - x][y];
        return gradeInfo(mapInfo, vertInfo);
    }

    public static int checkHorizontalSymmetry(MapInfo mapInfo) {
        MapLocation loc = mapInfo.getMapLocation();
        int x = loc.x; int y = loc.y;
        MapInfo horInfo = mapInfos[x][mapHeight - 1 - y];
        return gradeInfo(mapInfo, horInfo);
    }

    public static int checkRotationalSymmetry(MapInfo mapInfo) {
        MapLocation loc = mapInfo.getMapLocation();
        int x = loc.x; int y = loc.y;
        MapInfo rotInfo = mapInfos[mapWidth - 1 - x][mapHeight - 1 - y];
        return gradeInfo(mapInfo, rotInfo);
    }

    /*
    INCONCLUSIVE -1
    YES 0
    NO 1
    */
    private static int gradeInfo(MapInfo original, MapInfo reflected) {
        if (reflected == null) return -1;
        if(original.isWall() == reflected.isWall() && original.hasCheeseMine() == reflected.hasCheeseMine()) return 0;
        return 1;
    }
}
