package Nike.Micro;

import Nike.Rat;
import Nike.Helpers.Constants;
import Nike.Helpers.Vision;
import Nike.Managers.VisionManager;
import Nike.Micro.Attack.Decision;
import Nike.Micro.Attack.Fight;
import battlecode.common.Direction;
import battlecode.common.GameActionException;
import battlecode.common.MapLocation;
import battlecode.common.RobotInfo;

public class MicroBabyManager {
    public static MicroInfo[] microInfos = new MicroInfo[9];
    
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


        Decision.calculate();

        for (MicroInfo info : microInfos) {
            info.updateEnemies();
            info.updateCats();
            info.updateCarry();
            info.updateCooldowns();
        }
        // COMPUTE BEST MOVE+ATTACK COMBINATION
        MicroInfo bestMicro = microInfos[8];
        for (MicroInfo info : microInfos) {
            if (info.score() < bestMicro.score())
                bestMicro = info;
        }
        
        // IF ATTACK+MOVE IS BETTER -> if best move == center, attack+move is better
        if (bestMicro.dir == Direction.CENTER) {
            // do the action
            Fight.attack(bestMicro.atkId, bestMicro.atkDir);
            // update vision after action
            VisionManager.update();
            for (MicroInfo info : microInfos) {
                info.updateEnemies();
                info.updateCats();
                info.updateCarry();
                info.updateCooldowns();
            }
            // calculate new best move
            for (MicroInfo info : microInfos) {
                if (info.score() < bestMicro.score())
                    bestMicro = info;
            }
            // move
            if (Rat.rc.canMove(bestMicro.dir)) {
                Rat.rc.move(bestMicro.dir);
            }
        }
        else {
            if (Rat.rc.canMove(bestMicro.dir)) {
                Rat.rc.move(bestMicro.dir);
                Fight.attack(bestMicro.atkId, bestMicro.atkDir);
            }
            else
                System.out.println("COULDN'T MOVE AT MICROMANAGER");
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
        
        boolean isCarrying = false;
        boolean canThrow = false;

        public int moveScore = 0;
        public int atkId = 100;
        public Direction atkDir = null;
        
        MicroInfo(Direction d) throws GameActionException {
            dir = d;
            if (d != Direction.CENTER && !Rat.rc.canMove(d)) {
                isAccessible = false;
            }
            actionReady = Rat.rc.isActionReady();
            if (Rat.rc.getCarrying() != null)
                isCarrying = true;
            canThrow = Rat.rc.canThrowRat();
            loc = Rat.rc.getLocation().add(dir);

        }


        void updateAllies() throws GameActionException {
            // to be implemented once rats can learn how many allies are around them
        }
        void updateCooldowns() throws GameActionException {
            if (closestEnemy == null)
                return;
            if (actionReady)
                moveScore -= loc.distanceSquaredTo(closestEnemy.getLocation());
            else
                moveScore += loc.distanceSquaredTo(closestEnemy.getLocation());
        }
        void updateCarry() throws GameActionException {
            if (Rat.rc.getCarrying() != null)
                isCarrying = true;
            if (Rat.rc.canThrowRat())
                canThrow = true;
            if (isCarrying && !canThrow)
                moveScore -= Math.max(30 - loc.distanceSquaredTo(closestEnemy.getLocation()), 0);
        }
        void updateEnemies() throws GameActionException {
            enemies = VisionManager.enemies;
            adjEnemies = Vision.squareSurroundingRobots(loc, enemies);
            closestEnemy = Vision.getClosestRobot(loc, enemies);

            for (RobotInfo info : enemies) {
                moveScore -= Math.max(30 - loc.distanceSquaredTo(info.getLocation()), 0);
            }
            moveScore -= adjEnemies.length;

            if (closestEnemy != null && !Vision.ratIsFacingLocation(loc, closestEnemy))
                moveScore += 40;
        }
        void updateCats() throws GameActionException {
            cats = VisionManager.cats;
            adjCats = Vision.squareSurroundingRobots(loc, cats);
            closestCat = Vision.getClosestRobot(loc, cats);
            if (closestCat != null)
                moveScore -= cats.length * loc.distanceSquaredTo(closestCat.getLocation());
        }


        // scoring functions
        int moveScore() {
            if (!isAccessible)
                return -100000;
            return moveScore;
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
