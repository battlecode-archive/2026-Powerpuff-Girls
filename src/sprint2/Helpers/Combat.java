package sprint2.Helpers;

import battlecode.common.*;
import sprint2.Managers.VisionManager;

public class Combat {
    private static int FIRST_ENEMY = 100;
    private static int ENEMY_SCORE = 75;
    private static int ALLY_SCORE = 65;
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
    public static int[] getAllScoresAggressive(int health, RobotInfo carrying, boolean actionReady, boolean canThrow, MapLocation location, 
                                                RobotInfo[] enemies, RobotInfo[] allies, RobotInfo[] cats) throws GameActionException {
        int[] scores = new int[9];
        for (int i = 0; i < 9; i ++) {
            MapLocation squareToMove = location.add(directions[i]);
            RobotInfo[] surroundingEnemies = Vision.squareSurroundingRobots(squareToMove, enemies);
            RobotInfo[] surroundingAllies = Vision.squareSurroundingRobots(squareToMove, allies);
            RobotInfo closestEnemy = Vision.getClosestRobot(squareToMove, enemies);
            RobotInfo closestAlly = Vision.getClosestRobot(squareToMove, allies);
            scores[i] = calculateScoreOfSquareAggressive(health, carrying, actionReady, canThrow, squareToMove, enemies, allies, cats, 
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
    public static int[] getAllScoresRetreater(int health, RobotInfo carrying, boolean actionReady, boolean canThrow, MapLocation location, 
                                                RobotInfo[] enemies, RobotInfo[] allies, RobotInfo[] cats) throws GameActionException {
        int[] scores = new int[9];
        for (int i = 0; i < 9; i ++) {
            MapLocation squareToMove = location.add(directions[i]);
            RobotInfo[] surroundingEnemies = Vision.squareSurroundingRobots(squareToMove, enemies);
            RobotInfo[] surroundingAllies = Vision.squareSurroundingRobots(squareToMove, allies);
            RobotInfo closestEnemy = Vision.getClosestRobot(squareToMove, enemies);
            RobotInfo closestAlly = Vision.getClosestRobot(squareToMove, allies);
            // scores[i] = calculateScoreOfSquareRetreater(health, carrying, actionReady, canThrow, squareToMove, enemies, allies, cats, 
            //                                         surroundingEnemies, surroundingAllies, closestEnemy, closestAlly);
            scores[i] = calculateScoreOfSquareRetreater2(health, carrying, actionReady, canThrow, squareToMove, enemies, allies, cats, 
                                                    surroundingEnemies, surroundingAllies, VisionManager.estimatedAllies, closestEnemy, closestAlly);
            
        }
        return scores;
    }
    // calculate the score of this square on known information
    public static int calculateScoreOfSquareAggressive(int health, RobotInfo carrying, boolean actionReady, boolean canThrow, 
                                                MapLocation location, RobotInfo[] enemies, RobotInfo[] allies, 
                                                RobotInfo[] cats, RobotInfo[] surroundingEnemies, RobotInfo[] surroundingAllies, 
                                                RobotInfo closestEnemy, RobotInfo closestAlly) throws GameActionException {
        int squareScore = 0;

        if (closestEnemy == null)
            return Integer.MIN_VALUE;
        /**
         * DISTANCE CALCULATIONS
         *  - HIGHER SCORE FOR GREATER DISTANCE FROM ENEMY WHEN NO ACTION READY
         *  - HIGHER SCORE FOR GREATER DISTANCE FROM ENEMY IF CARRYING A RAT
         */
        if (!actionReady)
            squareScore += location.distanceSquaredTo(closestEnemy.getLocation()) * DISTANCE_MULTIPLIER;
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
        int squareScore = 0;

        if (closestEnemy == null)
            return Integer.MIN_VALUE;
        /**
         * DISTANCE CALCULATIONS
         *  - HIGHER SCORE FOR GREATER DISTANCE FROM ENEMY WHEN NO ACTION READY
         *  - HIGHER SCORE FOR GREATER DISTANCE FROM ENEMY IF CARRYING A RAT
         */
        squareScore -= location.distanceSquaredTo(closestEnemy.getLocation()) * 100;
        // if (!actionReady)
        //     squareScore += location.distanceSquaredTo(closestEnemy.getLocation()) * DISTANCE_MULTIPLIER;
        // if (carrying != null)
        //     squareScore += location.distanceSquaredTo(closestEnemy.getLocation()) * DISTANCE_MULTIPLIER;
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
    public static int calculateScoreOfSquareRetreater(int health, RobotInfo carrying, boolean actionReady, boolean canThrow, 
                                                MapLocation location, RobotInfo[] enemies, RobotInfo[] allies, 
                                                RobotInfo[] cats, RobotInfo[] surroundingEnemies, RobotInfo[] surroundingAllies, 
                                                RobotInfo closestEnemy, RobotInfo closestAlly) throws GameActionException {
        int squareScore = 0;
        
        if (closestEnemy == null)
            return Integer.MIN_VALUE;
        // decrease score for number of enemies around the square
        squareScore -= surroundingEnemies.length * ENEMY_SCORE;
        // increase score for number of allies around the square
        squareScore += surroundingAllies.length * ALLY_SCORE;
        // increase score proportional to amount of cheese on closest enemy rat
        squareScore += closestEnemy.getRawCheeseAmount() * CHEESE_MULTIPLIER;
        // decrease score based on distance from closest enemy
        squareScore += location.distanceSquaredTo(closestEnemy.getLocation()) * DISTANCE_MULTIPLIER; 


        if (closestEnemy.type == UnitType.RAT_KING) {
            squareScore += RAT_KING_SCORE - (DISTANCE_MULTIPLIER * location.distanceSquaredTo(closestEnemy.getLocation()));
        }
        if (cats.length != 0) {
            squareScore -= CAT_SCORE + (DISTANCE_MULTIPLIER * location.distanceSquaredTo(cats[0].getLocation()));
        }
        // increase score if closest enemy is facing away from the square
        if (facingAway(closestEnemy, location)) {
            squareScore += FACING_AWAY_SCORE;
        }
        // decrease score for no action
        if (!actionReady) {
            squareScore -= ACTION_SCORE;
        }
        // action score (only raise if enemies are nearby, since we want to attack enemies)
        if (actionReady && surroundingEnemies.length != 0) {
            squareScore += ACTION_SCORE;
            //if (rc.canCarryRat(closestRat.getLocation())) {
            // if we can carry the closest rat, raise score again
            if (facingAway(closestEnemy, location)) {
                squareScore += CARRY_BONUS;
            }
            if (closestEnemy.getHealth() < health) {
                // try to grab lower hp rats
                squareScore += HP_CARRY_BONUS;
            }
            //}
            if (carrying == null && canThrow) {
                // if carrying a rat, increase scores based on distance from closest enemy again
                squareScore += location.distanceSquaredTo(closestEnemy.getLocation()) * DISTANCE_MULTIPLIER;
                // if perfect cardinal direction, increase score (because you can only throw in the cardinal directions)
                int x = Math.abs(location.x - closestEnemy.getLocation().x);
                int y = Math.abs(location.y - closestEnemy.getLocation().y);
                if (x == y || (x == 0 || y ==0)) {
                    squareScore += CARDINAL_SCORE * 2;
                }
            }
        }
        return squareScore;
    }
    public static int calculateScoreOfSquareRetreater2(int health, RobotInfo carrying, boolean actionReady, boolean canThrow, 
                                                MapLocation location, RobotInfo[] enemies, RobotInfo[] allies, 
                                                RobotInfo[] cats, RobotInfo[] surroundingEnemies, RobotInfo[] surroundingAllies, 
                                                int estimatedAllies,RobotInfo closestEnemy, RobotInfo closestAlly) throws GameActionException {
        int score = 0;
        // the more allies you have, the closer a tile is, the better
        
        score -= ENEMY_SCORE * surroundingEnemies.length;
        score += ENEMY_SCORE * (enemies.length * location.distanceSquaredTo(closestEnemy.getLocation()));
        score += ALLY_SCORE * estimatedAllies * (25 - location.distanceSquaredTo(closestEnemy.getLocation()));
        
        if (health < closestEnemy.getHealth()) {
            score += 0.1 * location.distanceSquaredTo(closestEnemy.getLocation());
        }
        if (facingAway(closestEnemy, location)) {
            score += FACING_AWAY_SCORE;
        }
        if (actionReady)
            score -= ACTION_SCORE * location.distanceSquaredTo(closestEnemy.getLocation()) * DISTANCE_MULTIPLIER;
        if (!actionReady)
            score += ACTION_SCORE * location.distanceSquaredTo(closestEnemy.getLocation()) * DISTANCE_MULTIPLIER;
        if (location.distanceSquaredTo(closestEnemy.getLocation()) > 16)
            score -= 1000;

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
    public static int calculateScoreOfSquare(int health, RobotInfo carrying, boolean actionReady, boolean canThrow, 
                                                MapLocation location, RobotInfo[] enemies, RobotInfo[] allies, 
                                                RobotInfo[] cats, RobotInfo[] surroundingEnemies, RobotInfo[] surroundingAllies, 
                                                RobotInfo closestEnemy, RobotInfo closestAlly) throws GameActionException {
        int squareScore = 0;
        if (closestEnemy == null)
            return Integer.MIN_VALUE;
        // decrease score for number of enemies around the square
        squareScore -= surroundingEnemies.length * ENEMY_SCORE;
        // increase score for number of allies around the square
        squareScore += surroundingAllies.length * ALLY_SCORE;
        // increase score proportional to amount of cheese on closest enemy rat
        squareScore += closestEnemy.getRawCheeseAmount() * CHEESE_MULTIPLIER;
        // decrease score based on distance from closest enemy
        squareScore += location.distanceSquaredTo(closestEnemy.getLocation()) * DISTANCE_MULTIPLIER; 


        // decrease score if dirt is on square
        // if (centerMapInfo.isDirt())
        //     squareScore -= DIRT_SCORE;
        // // decrease score if ally trap is on square (we want enemies to walk on square)
        // if (centerMapInfo.getTrap() == TrapType.RAT_TRAP)
        //     squareScore -= TRAP_SCORE;

        if (closestEnemy.type == UnitType.RAT_KING) {
            squareScore += RAT_KING_SCORE - (DISTANCE_MULTIPLIER * location.distanceSquaredTo(closestEnemy.getLocation()));
        }
        if (cats.length != 0) {
            squareScore -= CAT_SCORE + (DISTANCE_MULTIPLIER * location.distanceSquaredTo(cats[0].getLocation()));
        }
        // increase score if closest enemy is facing away from the square
        if (facingAway(closestEnemy, location)) {
            squareScore += FACING_AWAY_SCORE;
        }
        // decrease score for no action
        if (!actionReady) {
            squareScore -= ACTION_SCORE;
        }
        // action score (only raise if enemies are nearby, since we want to attack enemies)
        if (actionReady && surroundingEnemies.length != 0) {
            squareScore += ACTION_SCORE;
            //if (rc.canCarryRat(closestRat.getLocation())) {
            // if we can carry the closest rat, raise score again
            if (facingAway(closestEnemy, location)) {
                squareScore += CARRY_BONUS;
            }
            if (closestEnemy.getHealth() < health) {
                // try to grab lower hp rats
                squareScore += HP_CARRY_BONUS;
            }
            //}
            if (carrying == null && canThrow) {
                // if carrying a rat, increase scores based on distance from closest enemy again
                squareScore += location.distanceSquaredTo(closestEnemy.getLocation()) * DISTANCE_MULTIPLIER;
                // if perfect cardinal direction, increase score (because you can only throw in the cardinal directions)
                int x = Math.abs(location.x - closestEnemy.getLocation().x);
                int y = Math.abs(location.y - closestEnemy.getLocation().y);
                if (x == y || (x == 0 || y ==0)) {
                    squareScore += CARDINAL_SCORE * 2;
                }
            }
        }
        return squareScore;
    }
}
