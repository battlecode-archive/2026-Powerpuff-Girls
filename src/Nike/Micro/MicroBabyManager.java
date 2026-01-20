package Nike.Micro;

import Nike.Rat;
import Nike.Helpers.Vision;
import Nike.Managers.VisionManager;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotInfo;

public class MicroBabyManager {
    public static MicroInfo[] microInfos;
    
    public static boolean doMicro() throws GameActionException {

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

        // ATTACKMANAGER.CALC() HERE (calculates attack scores for each square)
        
        // COMPUTE BEST MOVE+ATTACK COMBINATION
        MicroInfo bestMicro = microInfos[8];
        for (MicroInfo info : microInfos) {
            if (info.score() < bestMicro.score())
                bestMicro = info;
        }
        
        // IF ATTACK+MOVE IS BETTER -> if best move == center, attack+move is better
        if (bestMicro.dir == Direction.CENTER) {

        }
        else {
            
        }
        return true;
    }

    public static class MicroInfo {
        RobotInfo[] enemies;
        RobotInfo[] adjEnemies;
        RobotInfo closestEnemy;
        RobotInfo[] cats;
        RobotInfo[] adjCats;
        RobotInfo closestCat;
        Direction dir;
        MapLocation loc;
        boolean isAccessible = true;
        boolean actionReady = false;
        boolean canThrow = false;
        boolean canCarry = false;
        boolean canAttack = false;
        
        public int atkId = 100;
        public Direction atkDir = null;
        
        MicroInfo(Direction d) throws GameActionException {
            dir = d;
            if (d != Direction.CENTER && !Rat.rc.canMove(d)) {
                isAccessible = false;
                return;
            }
            actionReady = Rat.rc.isActionReady();
            loc = Rat.rc.getLocation().add(dir);
        }
        void    updateEnemies() throws GameActionException {
            enemies = VisionManager.enemies;
            adjEnemies = Vision.squareSurroundingRobots(loc, enemies);
            closestEnemy = Vision.getClosestRobot(loc, enemies);
        }
        void updateCats() throws GameActionException {
            cats = VisionManager.cats;
            adjCats = Vision.squareSurroundingRobots(loc, cats);
            closestCat = Vision.getClosestRobot(loc, cats);
        }

        // scoring functions
        int moveScore() {
            int score = 0;
            if (!isAccessible) return Integer.MAX_VALUE;

            // the more enemies there are, the more beneficial it is to move to a further away square
            score += enemies.length * loc.distanceSquaredTo(closestEnemy.getLocation());
            // the more enemies there are adj to the square, the higher the score
            score += adjEnemies.length;
            // the closer you are a enemy, the lower the score
            score -= loc.distanceSquaredTo(closestEnemy.getLocation());

            // increase score for cat
            score += cats.length * loc.distanceSquaredTo(closestCat.getLocation());

            return score;
        }

        int attackScore() {
            // if no attack available on the square
            if (atkId == 100 || !Rat.rc.isActionReady())
                return 0;

            if (atkId == 0) return 100;     // Throw
            if (atkId == 1) return 80;      // Kill with Bite
            if (atkId == 2) return 50;      // Carry
            if (atkId == 3) return 30;      // Trap
            if (atkId == 4) return 20;      // Bite

            return 0;
        }

        int score() {
            return moveScore() + attackScore();
        }
    }
}
