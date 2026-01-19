package Nike.Micro;

import Nike.Rat;
import Nike.Helpers.Vision;
import Nike.Managers.VisionManager;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotInfo;

public class MicroBabyManager {
    static MicroInfo[] microInfos;
    
    static boolean doMicro() throws GameActionException {

        microInfos[0] = new MicroInfo(Direction.NORTH);
        microInfos[1] = new MicroInfo(Direction.NORTHEAST);
        microInfos[2] = new MicroInfo(Direction.EAST);
        microInfos[3] = new MicroInfo(Direction.SOUTHEAST);
        microInfos[4] = new MicroInfo(Direction.SOUTH);
        microInfos[5] = new MicroInfo(Direction.SOUTHWEST);
        microInfos[6] = new MicroInfo(Direction.WEST);
        microInfos[7] = new MicroInfo(Direction.NORTHWEST);
        microInfos[8] = new MicroInfo(Direction.CENTER);

        for (MicroInfo info : microInfos) {
            info.updateEnemies();
            info.updateCats();
        }
        return false;
    }

    static class MicroInfo {
        RobotInfo[] enemies;
        RobotInfo[] adjEnemies;
        RobotInfo[] cats;
        RobotInfo[] adjCats;
        Direction dir;
        MapLocation loc;
        MicroInfo(Direction d) throws GameActionException {
            dir = d;
            loc = Rat.rc.getLocation().add(dir);
        }
        void updateEnemies() {
            enemies = VisionManager.enemies;
            adjEnemies = Vision.squareSurroundingRobots(loc, enemies);
        }
        void updateCats() {
            cats = VisionManager.cats;
            adjCats = Vision.squareSurroundingRobots(loc, cats);
        }
        int moveScore() {
            return 0;
        }
        int attackScore() {
            return 0;
        }
        int score() {
            return moveScore() + attackScore();
        }
    }
}
