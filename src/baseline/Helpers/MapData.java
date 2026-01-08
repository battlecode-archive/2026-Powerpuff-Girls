package baseline.Helpers;

import baseline.DataStructs.BasicLocSet;
import battlecode.common.*;

public class MapData {
    public MapInfo[][] mapInfos;
    public BasicLocSet cheeseMines = new BasicLocSet(50);

    public MapData(int mapHeight, int mapWidth) {
        mapInfos = new MapInfo[mapWidth][mapHeight];
    }

    public void updateMapData(MapInfo[] sensedInfos) {
        for (MapInfo m: sensedInfos) {
            MapLocation loc = m.getMapLocation();
            if (m.hasCheeseMine()) cheeseMines.add(loc);
            mapInfos[loc.x][loc.y] = m;
        }
    }

    public MapInfo getMapInfo(MapLocation loc) {
        return mapInfos[loc.x][loc.y];
    }
}
