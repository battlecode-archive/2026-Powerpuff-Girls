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
        Rat.rc.setIndicatorDot(VisionManager.closestEnemy.getLocation(), 244, 244, 244);
        Rat.rc.setIndicatorString("IN MICRO");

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

        // UNROLL BYTECODE AND UPDATE ALL MICROINFOS
        microInfos[0].updateEnemies();
        microInfos[0].updateCats();
        microInfos[0].updateCarry();
        microInfos[0].updateCooldowns();

        microInfos[1].updateEnemies();
        microInfos[1].updateCats();
        microInfos[1].updateCarry();
        microInfos[1].updateCooldowns();

        microInfos[2].updateEnemies();
        microInfos[2].updateCats();
        microInfos[2].updateCarry();
        microInfos[2].updateCooldowns();

        microInfos[3].updateEnemies();
        microInfos[3].updateCats();
        microInfos[3].updateCarry();
        microInfos[3].updateCooldowns();

        microInfos[4].updateEnemies();
        microInfos[4].updateCats();
        microInfos[4].updateCarry();
        microInfos[4].updateCooldowns();

        microInfos[5].updateEnemies();
        microInfos[5].updateCats();
        microInfos[5].updateCarry();
        microInfos[5].updateCooldowns();

        microInfos[6].updateEnemies();
        microInfos[6].updateCats();
        microInfos[6].updateCarry();
        microInfos[6].updateCooldowns();

        microInfos[7].updateEnemies();
        microInfos[7].updateCats();
        microInfos[7].updateCarry();
        microInfos[7].updateCooldowns();

        microInfos[8].updateEnemies();
        microInfos[8].updateCats();
        microInfos[8].updateCarry();
        microInfos[8].updateCooldowns(); 
        // COMPUTE BEST MOVE+ATTACK COMBINATION
        MicroInfo bestMicro = microInfos[8];
        if (microInfos[0].score() > bestMicro.score()) bestMicro = microInfos[0];
        if (microInfos[1].score() > bestMicro.score()) bestMicro = microInfos[1];
        if (microInfos[2].score() > bestMicro.score()) bestMicro = microInfos[2];
        if (microInfos[3].score() > bestMicro.score()) bestMicro = microInfos[3];
        if (microInfos[4].score() > bestMicro.score()) bestMicro = microInfos[4];
        if (microInfos[5].score() > bestMicro.score()) bestMicro = microInfos[5];
        if (microInfos[6].score() > bestMicro.score()) bestMicro = microInfos[6];
        if (microInfos[7].score() > bestMicro.score()) bestMicro = microInfos[7];
        if (microInfos[8].score() > bestMicro.score()) bestMicro = microInfos[8];
        
        // IF ATTACK+MOVE IS BETTER -> if best move == center, attack+move is better
        if (bestMicro.dir == Direction.CENTER) {
            // do the action
            Fight.attack(bestMicro.atkId, bestMicro.atkDir);
            // update vision after action
            VisionManager.updateForMicro();
            // UNROLL BYTECODE AND UPDATE ALL MICROINFOS
            microInfos[0].updateEnemies();
            microInfos[0].updateCats();
            microInfos[0].updateCarry();
            microInfos[0].updateCooldowns();

            microInfos[1].updateEnemies();
            microInfos[1].updateCats();
            microInfos[1].updateCarry();
            microInfos[1].updateCooldowns();

            microInfos[2].updateEnemies();
            microInfos[2].updateCats();
            microInfos[2].updateCarry();
            microInfos[2].updateCooldowns();

            microInfos[3].updateEnemies();
            microInfos[3].updateCats();
            microInfos[3].updateCarry();
            microInfos[3].updateCooldowns();

            microInfos[4].updateEnemies();
            microInfos[4].updateCats();
            microInfos[4].updateCarry();
            microInfos[4].updateCooldowns();

            microInfos[5].updateEnemies();
            microInfos[5].updateCats();
            microInfos[5].updateCarry();
            microInfos[5].updateCooldowns();

            microInfos[6].updateEnemies();
            microInfos[6].updateCats();
            microInfos[6].updateCarry();
            microInfos[6].updateCooldowns();

            microInfos[7].updateEnemies();
            microInfos[7].updateCats();
            microInfos[7].updateCarry();
            microInfos[7].updateCooldowns();

            microInfos[8].updateEnemies();
            microInfos[8].updateCats();
            microInfos[8].updateCarry();
            microInfos[8].updateCooldowns();
            // calculate new best move
            if (microInfos[0].score() > bestMicro.score()) bestMicro = microInfos[0];
            if (microInfos[1].score() > bestMicro.score()) bestMicro = microInfos[1];
            if (microInfos[2].score() > bestMicro.score()) bestMicro = microInfos[2];
            if (microInfos[3].score() > bestMicro.score()) bestMicro = microInfos[3];
            if (microInfos[4].score() > bestMicro.score()) bestMicro = microInfos[4];
            if (microInfos[5].score() > bestMicro.score()) bestMicro = microInfos[5];
            if (microInfos[6].score() > bestMicro.score()) bestMicro = microInfos[6];
            if (microInfos[7].score() > bestMicro.score()) bestMicro = microInfos[7];
            if (microInfos[8].score() > bestMicro.score()) bestMicro = microInfos[8];
            // move
            if (Rat.rc.canMove(bestMicro.dir)) {
                Rat.rc.move(bestMicro.dir);
            }
        }
        else {
            Rat.rc.setIndicatorLine(Rat.rc.getLocation(), Rat.rc.getLocation().add(bestMicro.dir), 255, 0, 0);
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
        public int atkId;
        public Direction atkDir;
        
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
            atkId = 100;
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
            if (closestEnemy == null)
                return;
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

            if (atkId == 0) return 400;     // Throw
            if (atkId == 1) return 300;      // Kill with Bite
            if (atkId == 2) return 300;      // Carry
            if (atkId == 3) return 200;      // Trap
            if (atkId == 4) return 100;      // Bite

            return 0;
        }

        int score() {
            return moveScore() + attackScore();
        }
    }
}
