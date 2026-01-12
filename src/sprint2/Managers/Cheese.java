package sprint2.Managers;
import sprint2.Rat;

import battlecode.common.*;

public class Cheese {
    public static MapInfo closestCheeseInfo = null;
    public static MapInfo closestCheeseMineLoc = null;

    public static void update(MapInfo[] mapInfos) throws GameActionException {
        for (MapInfo mapInfo : mapInfos) {
            if (mapInfo.getCheeseAmount() > 0) {
                if (closestCheeseInfo == null)
                    closestCheeseInfo = mapInfo;
                else if (Rat.distTo(mapInfo.getMapLocation()) < Rat.distTo(closestCheeseInfo.getMapLocation()))
                    closestCheeseInfo = mapInfo;
            }

            if (mapInfo.hasCheeseMine()) {
                if (closestCheeseMineLoc == null) {
                    closestCheeseMineLoc = mapInfo;
                } else if (Rat.distTo(mapInfo.getMapLocation()) < Rat.distTo(closestCheeseMineLoc.getMapLocation()))
                    closestCheeseMineLoc = mapInfo;
            }
        }
    }
}
