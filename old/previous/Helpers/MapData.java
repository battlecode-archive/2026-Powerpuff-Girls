package previous.Helpers;

import battlecode.common.*;

public class MapData {
    public MapInfo[][] mapInfos;
    public int mapWidth, mapHeight;
    public int symmetry = 7;
    // VERTICAL BIT || HORIZONTAL BIT || ROTATIONAL BIT

    public MapData(int mapHeight, int mapWidth) {
        mapInfos = new MapInfo[mapWidth][mapHeight];
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
    }

    public void updateMapData(MapInfo[] sensedInfos) {
        for (MapInfo m: sensedInfos) {
            MapLocation loc = m.getMapLocation();
            mapInfos[loc.x][loc.y] = m;
        }
    }

    public MapInfo getMapInfo(MapLocation loc) {
        return mapInfos[loc.x][loc.y];
    }

    public MapLocation[] possibleReflections(MapLocation loc) {
        int x = loc.x; int y = loc.y;
        MapLocation[] res = new MapLocation[Integer.bitCount(symmetry)];
        int idx = 0;
        if ((symmetry & (1 << 0)) != 0) {
            res[idx++] = new MapLocation(mapWidth - 1 - x, y);
        }
        if ((symmetry & (1 << 1)) != 0) {
            res[idx++] = new MapLocation(x, mapHeight - 1 - y);
        }
        if ((symmetry & (1 << 2)) != 0) {
            res[idx++] = new MapLocation(mapWidth - 1 - x, mapHeight - 1 - y);
        }
        return res;
    }

    public void updateSymmmetry(RobotController rc, MapInfo[] mapInfos) {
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

    /*
    -1 for inconclusive
    0 for yes
    1 for no
    */
    public int checkVerticalSymmetry(MapInfo mapInfo) {
        MapLocation loc = mapInfo.getMapLocation();
        int x = loc.x; int y = loc.y;
        MapInfo vertInfo = mapInfos[mapWidth - 1 - x][y];
        return gradeInfo(mapInfo, vertInfo);
    }

    public int checkHorizontalSymmetry(MapInfo mapInfo) {
        MapLocation loc = mapInfo.getMapLocation();
        int x = loc.x; int y = loc.y;
        MapInfo horInfo = mapInfos[x][mapHeight - 1 - y];
        return gradeInfo(mapInfo, horInfo);
    }

    public int checkRotationalSymmetry(MapInfo mapInfo) {
        MapLocation loc = mapInfo.getMapLocation();
        int x = loc.x; int y = loc.y;
        MapInfo rotInfo = mapInfos[mapWidth - 1 - x][mapHeight - 1 - y];
        return gradeInfo(mapInfo, rotInfo);
    }

    private int gradeInfo(MapInfo original, MapInfo reflected) {
        if (reflected == null) return -1;
        if(original.isWall() == reflected.isWall() && original.hasCheeseMine() == reflected.hasCheeseMine()) return 0;
        return 1;
    }
}
