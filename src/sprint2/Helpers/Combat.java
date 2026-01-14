package sprint2.Helpers;

import battlecode.common.*;

public class Combat {
    private static int FIRST_ENEMY = 100;
    private static int ENEMY_SCORE = 75;
    private static int ALLY_SCORE = 75;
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

    private static Direction[] directions = Direction.values();

    
    // return all scores of surrounding squares
    public static int[] getAllScores(int health, RobotInfo carrying, boolean actionReady, boolean canThrow, MapLocation location, 
                                                RobotInfo[] enemies, RobotInfo[] allies, RobotInfo[] cats) throws GameActionException {
        int[] scores = new int[9];
        for (int i = 0; i < 9; i ++) {
            MapLocation squareToMove = location.add(directions[i]);
            RobotInfo[] surroundingEnemies = Vision.squareSurroundingRobots(squareToMove, enemies);
            RobotInfo[] surroundingAllies = Vision.squareSurroundingRobots(squareToMove, allies);
            RobotInfo closestEnemy = Vision.getClosestRobot(squareToMove, enemies);
            RobotInfo closestAlly = Vision.getClosestRobot(squareToMove, allies);
            scores[i] = calculateScoreOfSquare(health, carrying, actionReady, canThrow, squareToMove, enemies, allies, cats, 
                                                    surroundingEnemies, surroundingAllies, closestEnemy, closestAlly);
        }
        return scores;
    }
    public static int[] getAllScoresDefender(int health, RobotInfo carrying, boolean actionReady, boolean canThrow, MapLocation location, 
                                                RobotInfo[] enemies, RobotInfo[] allies, RobotInfo[] cats) throws GameActionException {
        int[] scores = new int[9];
        for (int i = 0; i < 9; i ++) {
            MapLocation squareToMove = location.add(directions[i]);
            RobotInfo[] surroundingEnemies = Vision.squareSurroundingRobots(squareToMove, enemies);
            RobotInfo[] surroundingAllies = Vision.squareSurroundingRobots(squareToMove, allies);
            RobotInfo closestEnemy = Vision.getClosestRobot(squareToMove, enemies);
            RobotInfo closestAlly = Vision.getClosestRobot(squareToMove, allies);
            scores[i] = calculateScoreofSquareDefender(health, carrying, actionReady, canThrow, squareToMove, enemies, allies, cats, 
                                                    surroundingEnemies, surroundingAllies, closestEnemy, closestAlly);
        }
        return scores;
    }
    // calculate the score of this square on known information
    public static int calculateScoreOfSquare(int health, RobotInfo carrying, boolean actionReady, boolean canThrow, 
                                                MapLocation location, RobotInfo[] enemies, RobotInfo[] allies, 
                                                RobotInfo[] cats, RobotInfo[] surroundingEnemies, RobotInfo[] surroundingAllies, 
                                                RobotInfo closestEnemy, RobotInfo closestAlly) throws GameActionException {
        int squareScore = 0;

        if (closestEnemy == null)
            return Integer.MIN_VALUE;
        /**
         * DISTANCE CALCULATIONS
         *  - HIGHER SCORE FOR GREATER DISTANCE FROM ENEMY WHEN NO ACTION READY
         *  - HIGHER SCORE FOR LOWER DISTANCE FROM ENEMY IF YOU CAN CARRY ENEMY
         *  - HIGHER SCORE FOR GREATER DISTANCE FROM ENEMY IF CARRYING A RAT
         */
        if (!actionReady)
            squareScore += location.distanceSquaredTo(closestEnemy.getLocation()) * DISTANCE_MULTIPLIER;
        if (actionReady && (facingAway(closestEnemy, location) || closestEnemy.getHealth() < health))
            squareScore += ((ACTION_SCORE + CARRY_BONUS) - (location.distanceSquaredTo(closestEnemy.getLocation()) * DISTANCE_MULTIPLIER));
        if (carrying != null)
            squareScore += location.distanceSquaredTo(closestEnemy.getLocation()) * DISTANCE_MULTIPLIER;
        /**
         * ENEMY AND ALLY CALCULATIONS
         *  - INCREASE SCORE IF SQUARE IS NEXT TO ENEMY
         *  - DECREASE SCORE FOR EACH ENEMY NEXT TO SQUARE (we want an increased score for one enemy, but a decreased score for multiple)
         *  - INCREASE SCORE FOR EACH ALLY AROUND THE SQUARE
         */
        if (surroundingEnemies.length != 0)
            squareScore += FIRST_ENEMY;
        squareScore -= surroundingEnemies.length * ENEMY_SCORE;
        squareScore += surroundingAllies.length * ALLY_SCORE;
        /**
         * COMBAT RELATED CALCULATIONS
         *  - INCREASE SCORE IF ENEMY IS FACING AWAY FROM THE SQUARE
         *  - INCREASE SCORE BASED ON ENEMY LOCAL CHEESE
         */
        if (facingAway(closestEnemy, location))
            squareScore += FACING_AWAY_SCORE;
        squareScore += closestEnemy.getRawCheeseAmount() * CHEESE_MULTIPLIER;

        if (closestEnemy.type == UnitType.RAT_KING) {
            squareScore += RAT_KING_SCORE - (DISTANCE_MULTIPLIER * location.distanceSquaredTo(closestEnemy.getLocation()));
        }
        if (cats.length != 0) {
            squareScore -= CAT_SCORE + (DISTANCE_MULTIPLIER * location.distanceSquaredTo(cats[0].getLocation()));
        }
        return squareScore;
    }
    // return if enemy is facing away or not
    public static int calculateScoreofSquareDefender(int health, RobotInfo carrying, boolean actionReady, boolean canThrow, 
                                                MapLocation location, RobotInfo[] enemies, RobotInfo[] allies, 
                                                RobotInfo[] cats, RobotInfo[] surroundingEnemies, RobotInfo[] surroundingAllies, 
                                                RobotInfo closestEnemy, RobotInfo closestAlly) throws GameActionException {
        int score = 0;
        if (closestEnemy == null)
            return Integer.MIN_VALUE;
        // decrease score for number of enemies around the square
        score -= surroundingEnemies.length * ENEMY_SCORE;
        // increase score for number of allies around the square
        score += surroundingAllies.length * ALLY_SCORE;
        // increase score proportional to amount of cheese on closest enemy rat
        score += closestEnemy.getRawCheeseAmount() * CHEESE_MULTIPLIER;

        // decrease score based on distance from closest enemy if action is ready
        if (actionReady) {
            score -= location.distanceSquaredTo(closestEnemy.getLocation()) * DISTANCE_MULTIPLIER * ACTION_SCORE; 
        }
        // increase score based on distance from closest enemy if action is not ready
        if (!actionReady) {
            score += location.distanceSquaredTo(closestEnemy.getLocation()) * DISTANCE_MULTIPLIER * ACTION_SCORE; 
        }
        if (carrying != null || canThrow) {
            score += CARRY_BONUS + location.distanceSquaredTo(closestEnemy.getLocation()) * DISTANCE_MULTIPLIER;
        }
        if (facingAway(closestEnemy, location)) {
            score += FACING_AWAY_SCORE;
        }
        return score;
    }
    public static boolean facingAway(RobotInfo enemy, MapLocation location) {
        if (enemy.getDirection() == enemy.getLocation().directionTo(location))
            return false;
        if (enemy.getDirection().rotateLeft() == enemy.getLocation().directionTo(location))
            return false;
        if (enemy.getDirection().rotateRight() == enemy.getLocation().directionTo(location))
            return false;
        
        return true;
    }
    public static boolean enemyIsUndefendedTowardsKing(RobotInfo[] allies, RobotInfo enemy, MapLocation location, MapLocation kingLocation) throws GameActionException {
        for (RobotInfo ally : allies) {
            Direction kingToEnemy = kingLocation.directionTo(enemy.getLocation());
            Direction kingToAlly = kingLocation.directionTo(ally.getLocation());
            int kingDistanceToEnemy = kingLocation.distanceSquaredTo(enemy.getLocation());
            int kingDistanceToAlly = kingLocation.distanceSquaredTo(ally.getLocation());
            if ((kingToAlly == kingToEnemy || kingToAlly.rotateLeft() == kingToEnemy || kingToAlly.rotateRight() == kingToEnemy)
                    && kingDistanceToAlly < kingDistanceToEnemy) {
                return false;
            }
        }
        Direction kingToEnemy = kingLocation.directionTo(enemy.getLocation());
        Direction kingToMyself = kingLocation.directionTo(location);
        int kingDistanceToEnemy = kingLocation.distanceSquaredTo(enemy.getLocation());
        int kingDistanceToMyself = kingLocation.distanceSquaredTo(location);
        if ((kingToMyself == kingToEnemy || kingToMyself.rotateLeft() == kingToEnemy || kingToMyself.rotateRight() == kingToEnemy)
                && kingDistanceToMyself < kingDistanceToEnemy) {
            return false;
        } 
        return true;
    }
    
}
