package sprint2.Utils;

import battlecode.common.MapLocation;

public class Encoder {

    public static int Encode(int type, MapLocation loc) {
        //return type * 10000 + loc.x * 100 + loc.y;
        return 10 * (loc.x * 100 + loc.y) + type;
    }

    public static int getType(int msg) {
        //return msg / 10000;
        return msg % 10;
    }

    public static int getX(int msg) {
        msg = msg/10;
        return (msg / 100) % 100;
    }

    public static int getY(int msg) {
        msg = msg/10;
        return msg % 100;
    }


    // only call if type(msg) == 6
    public static MapLocation getAllyLocation(int msg) {
        int temp = msg / 10000; // remove enemy + type
        int x = temp / 100;
        int y = temp % 100;
        return new MapLocation(x, y);
    }

    public static MapLocation getEnemyLocation(int msg) {
        int temp = (msg / 10) % 10000; // remove type, keep 4-digit enemy
        int x = temp / 100;
        int y = temp % 100;
        return new MapLocation(x, y);
    }
    // use to encode your location and closest enemy location
    public static int encodeTwoLocations(int type, MapLocation self, MapLocation enemy) {
        // encode self location: x * 100 + y → 0..5959
        int selfCode = self.x * 100 + self.y;
        // encode enemy location: x * 100 + y → 0..5959
        int enemyCode = enemy.x * 100 + enemy.y;
        // combine: self*10000 + enemy*10 + type
        // layout: [self.x self.y][enemy.x enemy.y][type]
        int encoding = selfCode * 10000 + enemyCode * 10 + type;
        return encoding;
    }
}
