package baseline.Helpers;

import battlecode.common.*;

public class Combat {
    private static int ENEMY_SCORE = 75;
    private static int ALLY_SCORE = 50;
    private static double CHEESE_MULTIPLIER = 0.2;
    private static int ACTION_SCORE = 200;
    private static int CARRY_BONUS = 40;
    private static int HP_CARRY_BONUS = 45;
    private static double DISTANCE_MULTIPLIER = 0.2;
    private static int CARDINAL_SCORE = 10;
    private static int DIRT_SCORE = 50;
    private static int TRAP_SCORE = 20;
    private static int FACING_AWAY_SCORE = 50;
    private static int RAT_KING_SCORE = 1000;
    private static int CAT_SCORE = 500;

    private static RobotInfo[] enemiesInVision;
    private static RobotInfo[] alliesInVision;
    private static RobotInfo[] catsInVision;
    private static RobotInfo closestRat;
    private static MapInfo[] mapInfoVision;
    private static Direction[] directions = Direction.values();

    // update static variables, should be called before everything else
    public static void updateVariables(RobotController rc) throws GameActionException{
        enemiesInVision = rc.senseNearbyRobots(-1, rc.getTeam().opponent());
        alliesInVision = rc.senseNearbyRobots(-1, rc.getTeam());
        catsInVision = rc.senseNearbyRobots(-1, Team.NEUTRAL);
    }
    public static void attackCat(Nav nav, MapData mapData, RobotController rc) throws GameActionException {
        updateVariables(rc);
        RobotInfo closestCat = closestCat(catsInVision, rc);
        if (closestCat == null)
            return;
        MapLocation loc = rc.getLocation();
        if (facingAwayCat(closestCat, loc)) {
            Direction toCat = loc.directionTo(closestCat.getLocation());
            MapLocation catAdj = closestCat.getLocation().add(toCat.opposite());
            if (rc.canAttack(closestCat.getLocation())){
                rc.attack(closestCat.getLocation());
            }
            else if (catAdj.isAdjacentTo(closestCat.getLocation()) && rc.canAttack(catAdj) && rc.isLocationOccupied(catAdj)){
                rc.attack(catAdj);
            }
            else 
                nav.bugNav(mapData, closestCat.getLocation());
        }
    }
    // do the most ideal action (use after moving into a square)
    public static void doAction(RobotController rc) throws GameActionException {
        MapLocation location = rc.getLocation();
        RobotInfo[] nearbyEnemies = squareNearbyEnemies(enemiesInVision, location);
        // get the lowest nearby health enemy
        RobotInfo lowestEnemy = null;
        if (nearbyEnemies.length != 0) {
            for (RobotInfo enemy : nearbyEnemies) {
                if (lowestEnemy == null ||
                    enemy.getHealth() < lowestEnemy.getHealth() ||
                    (enemy.getHealth() == lowestEnemy.getHealth() &&
                    enemy.getRawCheeseAmount() > lowestEnemy.getRawCheeseAmount())) {
                    lowestEnemy = enemy;
                }
            }
        }
        // get lowest enemy in all of vision
        RobotInfo allVisionLowestEnemy = null;
        if (enemiesInVision.length != 0) {
            for (RobotInfo enemy : enemiesInVision) {
                if (allVisionLowestEnemy == null ||
                    enemy.getHealth() < allVisionLowestEnemy.getHealth() ||
                    (enemy.getHealth() == allVisionLowestEnemy.getHealth() &&
                    enemy.getRawCheeseAmount() > allVisionLowestEnemy.getRawCheeseAmount())) {
                    allVisionLowestEnemy = enemy;
                }
            }
        }
        // if no enemies but carrying a rat, throw it
        if (rc.getCarrying() != null) {
            if (allVisionLowestEnemy != null && rc.canTurn())
                rc.turn(location.directionTo(allVisionLowestEnemy.getLocation()));
            if (rc.canThrowRat())
                rc.throwRat();
        }
        
        // if there is somehow no enemies in vision
        if (allVisionLowestEnemy == null)
            return;
        
        
        // if carrying rat, throw it
        if (rc.getCarrying() != null) {
            Direction directionToRat = location.directionTo(allVisionLowestEnemy.getLocation());
            if (rc.canThrowRat() && rc.canTurn(directionToRat)) {
                rc.turn(directionToRat);
                rc.throwRat();
            }
        }
        if (lowestEnemy == null)
            return;
        // if rat king is closest
        
        // else if (lowestEnemy.type == UnitType.RAT_KING) {
        //     // attack edge of rat king, instead of center
        //     Direction dirRatKing = location.directionTo(lowestEnemy.getLocation());
        //     if (rc.canAttack(lowestEnemy.getLocation().add(dirRatKing.opposite()))) {
        //         rc.attack(lowestEnemy.getLocation().add(dirRatKing.opposite()), 10);
        //     }
        // }

        // if we can kill enemy rat with a bite buffed by 10 cheese // MAYBE JUST CHANGE THIS TO CARRYING THEM
        else if (10 < lowestEnemy.getHealth() && lowestEnemy.getHealth() <= 14 && rc.canAttack(lowestEnemy.getLocation(), 10)) {
            rc.attack(lowestEnemy.getLocation(), 10);
        }
        else if (rc.canCarryRat(lowestEnemy.getLocation())) {
            rc.carryRat(lowestEnemy.getLocation());
        }
        else {
            if (rc.canAttack(lowestEnemy.getLocation()))
                rc.attack(lowestEnemy.getLocation());
        }
    }
    // move to the highest score square thats movable
    public static void move(RobotController rc) throws GameActionException {
        if (!rc.isMovementReady()) return;

        int[] scores = getAllScores(rc);

        int bestIdx = -1;
        int bestScore = Integer.MIN_VALUE;

        for (int i = 0; i < scores.length; i++) {
            Direction d = directions[i];

            // Skip illegal moves EXCEPT center
            if (d != Direction.CENTER && !rc.canMove(d)) continue;

            if (scores[i] > bestScore) {
                bestScore = scores[i];
                bestIdx = i;
            }
        }

        if (bestIdx == -1) return;

        Direction bestDir = directions[bestIdx];

        // If center wins, do nothing
        if (bestDir == Direction.CENTER) return;
        // try to turn towards enemy
        rc.turn(rc.getLocation().directionTo(squareClosestEnemy(enemiesInVision, rc.getLocation()).getLocation()));
        rc.move(bestDir);
    }
    // return all scores of surrounding squares
    public static int[] getAllScores(RobotController rc) throws GameActionException {
        //mapInfoVision = rc.senseNearbyMapInfos();
        int[] scores = new int[9];
        for (int i = 0; i < 9; i ++) {
            scores[i] = calculateScoreOfSquare(rc, rc.getLocation().add(directions[i]));
        }
        return scores;
    }
    // get the highest score square in movable distance
    public static MapLocation getHighestScoreSquare(RobotController rc) throws GameActionException {

        //mapInfoVision = rc.senseNearbyMapInfos();
        int highestScore = Integer.MIN_VALUE;
        MapLocation highscoreSquare = null;
        for (Direction direction : directions) {
            // check if location is within bounds
            if (!rc.onTheMap(rc.getLocation().add(direction)))
                continue;
            // check if can even move to location
            if (direction != Direction.CENTER && !rc.canMove(direction)) 
                continue;
            if (highestScore == Integer.MIN_VALUE || highestScore < calculateScoreOfSquare(rc, rc.getLocation().add(direction))) {
                highestScore = calculateScoreOfSquare(rc, rc.getLocation().add(direction));
                highscoreSquare = rc.getLocation().add(direction);
            }
        }
        return highscoreSquare;
    }
    // calculate the score of this square on known information
    public static int calculateScoreOfSquare(RobotController rc, MapLocation location) throws GameActionException {
        int squareScore = 0;
        //surrounding information of a square
        RobotInfo[] nearbyEnemies = squareNearbyEnemies(enemiesInVision, location);
        RobotInfo[] nearbyAllies = squareNearbyAllies(alliesInVision, location);
        //MapInfo[] nearbyMapInfos = squareNearbyMapInfos(mapInfoVision, location);
        //MapInfo centerMapInfo = mapInfoOnSquare(nearbyMapInfos, location);
        RobotInfo closestRat = squareClosestEnemy(enemiesInVision, location);
        if (closestRat == null)
            return Integer.MIN_VALUE;
        // decrease score for number of enemies around the square
        squareScore -= nearbyEnemies.length * ENEMY_SCORE;
        // increase score for number of allies around the square
        squareScore += nearbyAllies.length * ALLY_SCORE;
        // increase score proportional to amount of cheese on closest enemy rat
        squareScore += closestRat.getRawCheeseAmount() * CHEESE_MULTIPLIER;
        // decrease score based on distance from closest enemy
        squareScore += location.distanceSquaredTo(closestRat.getLocation()) * DISTANCE_MULTIPLIER; 


        // decrease score if dirt is on square
        // if (centerMapInfo.isDirt())
        //     squareScore -= DIRT_SCORE;
        // // decrease score if ally trap is on square (we want enemies to walk on square)
        // if (centerMapInfo.getTrap() == TrapType.RAT_TRAP)
        //     squareScore -= TRAP_SCORE;

        if (closestRat.type == UnitType.RAT_KING) {
            squareScore += RAT_KING_SCORE - (DISTANCE_MULTIPLIER * location.distanceSquaredTo(closestRat.getLocation()));
        }
        if (catsInVision.length != 0) {
            squareScore -= CAT_SCORE + (DISTANCE_MULTIPLIER * location.distanceSquaredTo(catsInVision[0].getLocation()));
        }
        // increase score if closest enemy is facing away from the square
        if (facingAway(closestRat, location)) {
            squareScore += FACING_AWAY_SCORE;
        }
        // decrease score for no action
        if (!rc.isActionReady()) {
            squareScore -= ACTION_SCORE;
        }
        // action score (only raise if enemies are nearby, since we want to attack enemies)
        if (rc.isActionReady() && nearbyEnemies.length != 0) {
            squareScore += ACTION_SCORE;
            //if (rc.canCarryRat(closestRat.getLocation())) {
            // if we can carry the closest rat, raise score again
            if (facingAway(closestRat, location)) {
                squareScore += CARRY_BONUS;
            }
            if (closestRat.getHealth() < rc.getHealth()) {
                // try to grab lower hp rats
                squareScore += HP_CARRY_BONUS;
            }
            //}
            if (rc.getCarrying() == null && rc.canThrowRat()) {
                // if carrying a rat, increase scores based on distance from closest enemy again
                squareScore += location.distanceSquaredTo(closestRat.getLocation()) * DISTANCE_MULTIPLIER;
                // if perfect cardinal direction, increase score (because you can only throw in the cardinal directions)
                int x = Math.abs(location.x - closestRat.getLocation().x);
                int y = Math.abs(location.y - closestRat.getLocation().y);
                if (x == y || (x == 0 || y ==0)) {
                    squareScore += CARDINAL_SCORE * 2;
                }
            }
        }
        return squareScore;
    }
    // return if enemy is facing away or not
    public static boolean facingAway(RobotInfo enemy, MapLocation location) {
        if (enemy.getDirection() == enemy.getLocation().directionTo(location))
            return false;
        if (enemy.getDirection().rotateLeft() == enemy.getLocation().directionTo(location))
            return false;
        if (enemy.getDirection().rotateRight() == enemy.getLocation().directionTo(location))
            return false;
        
        return true;
    }
    public static boolean facingAwayCat(RobotInfo enemy, MapLocation location) {
        if (enemy.getDirection() == location.directionTo(enemy.getLocation()))
            return true;
        if (enemy.getDirection().rotateLeft() == location.directionTo(enemy.getLocation()))
            return true;
        if (enemy.getDirection().rotateRight() == location.directionTo(enemy.getLocation()))
            return true;
        return false;
    }
    public static RobotInfo closestCat(RobotInfo[] cats, RobotController rc) throws GameActionException {
        RobotInfo closestCat = null;
        MapLocation loc = rc.getLocation();
        for (RobotInfo cat : cats) {
            if (closestCat == null || loc.distanceSquaredTo(cat.getLocation()) < loc.distanceSquaredTo(closestCat.getLocation()))
                closestCat = cat;
        }
        return closestCat;
    }
    // return closest enemy to this square, returns NULL if no nearest enemy
    public static RobotInfo squareClosestEnemy(RobotInfo[] enemies, MapLocation location) {
        RobotInfo enemy = null;
        int distance = 0;
        for (RobotInfo enemyInfo : enemies) {
            if (enemy == null || enemyInfo.getLocation().distanceSquaredTo(location) < distance) {
                enemy = enemyInfo;
                distance = enemyInfo.getLocation().distanceSquaredTo(location);
            }
        }
        return enemy;
    }
    // return enemies surrounding the square
    public static RobotInfo[] squareNearbyEnemies(RobotInfo[] enemies, MapLocation location) {
        int numEnemiesNearSquare = 0;
        for (RobotInfo enemy : enemies) {
            if (enemy.getLocation().isAdjacentTo(location))
                numEnemiesNearSquare ++;
        }
        RobotInfo[] nearbyEnemies = new RobotInfo[numEnemiesNearSquare];
        int i = 0;
        for (RobotInfo enemy : enemies) {
            if (enemy.getLocation().isAdjacentTo(location)) {
                nearbyEnemies[i] = enemy;
                i ++;
            }
        }
        return nearbyEnemies;
    }
    // return allies surrounding this square
    public static RobotInfo[] squareNearbyAllies(RobotInfo[] allies, MapLocation location) {
        int numAlliesNearSquare = 0;
        for (RobotInfo ally : allies) {
            if (ally.getLocation().isAdjacentTo(location))
                numAlliesNearSquare ++;
        }
        RobotInfo[] nearbyAllies = new RobotInfo[numAlliesNearSquare];
        int i = 0;
        for (RobotInfo ally : allies) {
            if (ally.getLocation().isAdjacentTo(location)) {
                nearbyAllies[i] = ally;
                i ++;
            }
        }
        return nearbyAllies;
    }
    // return MapInfo surrounding this square
    public static MapInfo[] squareNearbyMapInfos(MapInfo[] vision, MapLocation location) {
        int squares = 0;
        for (MapInfo square : vision) {
            if (square.getMapLocation().isAdjacentTo(location))
                squares ++;
        }
        MapInfo[] nearbySquares = new MapInfo[squares];
        int i = 0;
        for (MapInfo square : vision) {
            if (square.getMapLocation().isAdjacentTo(location)) {
                nearbySquares[i] = square;
                i ++;
            }
        }
        return nearbySquares;
    }
    // return MapInfo on this square
    public static MapInfo mapInfoOnSquare(MapInfo[] vision, MapLocation location) {
        for (MapInfo info : vision) {
            if (info.getMapLocation().equals(location))
                return info;
        }
        return null;
    }
}
