package baseline.Utils;

import battlecode.common.MapLocation;

public class Encoder {

    public static int Encode(MapLocation mapLoc) {
        return Integer.parseInt("" + mapLoc.x + "0" + mapLoc.y);
    }

    public static void Decode(int message) {
        // todo
    }
}
