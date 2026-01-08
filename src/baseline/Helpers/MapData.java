package baseline.Helpers;

import baseline.DataStructs.BasicLocSet;
import battlecode.common.*;

public class MapData {
    public RobotController rc;
    public BasicLocSet cheeseMines = new BasicLocSet(50);

    public void updateMapData(MapInfo[] mapInfos) {
        for (MapInfo m: mapInfos) {
            if (m.hasCheeseMine()) cheeseMines.add(m.getMapLocation());
        }
    }
}
