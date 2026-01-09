package baseline.Utils;

import battlecode.common.MapLocation;

public class Encoder {

    public static int Encode(int type, MapLocation mapLoc) {
        String location = "" + ((mapLoc.x * 100) + mapLoc.y);
        String type_indicator = "" + type;
        return Integer.parseInt(type_indicator + location);
    }

    public static String Decode(int message) {
        String s = Integer.toString(message);
        int location = Integer.parseInt(s.substring(1));

        int type = s.charAt(0) - '0';
        int x = location / 100;
        int y = location % 100;

        return type + "." + x + "." + y;
    }
}
