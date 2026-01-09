package baseline.Utils;

import battlecode.common.MapLocation;

public class Encoder {

    public static int Encode(MapLocation mapLoc) {
        String x = "" + mapLoc.x;
        String y = "" + mapLoc.y;
        if (x.length() == 1)
            x = "0" + x;
        if (y.length() == 1)
            y = "0" + y;
        return Integer.parseInt(x + y);
    }

    public static void Decode(int message) {
        // todo
    }
}
