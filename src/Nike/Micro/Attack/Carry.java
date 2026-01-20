package Nike.Micro.Attack;

import Nike.Rat;
import Nike.Managers.VisionManager;
import battlecode.common.*;

public class Carry {
    public static Direction[] movement;
    public static Direction[] attack;


    public static boolean cost() throws GameActionException {
        RobotController rc = Rat.rc;
        if (rc.getCarrying() != null) return false;
        MapLocation currLoc = rc.getLocation();

        movement = new Direction[9];
        attack = new Direction[9];

        Direction d = rc.getDirection();
        
        // Unrolled initialization of movement array
        movement[0] = Direction.NORTH;
        movement[1] = Direction.NORTHEAST;
        movement[2] = Direction.EAST;
        movement[3] = Direction.SOUTHEAST;
        movement[4] = Direction.SOUTH;
        movement[5] = Direction.SOUTHWEST;
        movement[6] = Direction.WEST;
        movement[7] = Direction.NORTHWEST;
        movement[8] = Direction.CENTER;
        
        boolean found = false;
        int health = rc.getHealth();

        for (RobotInfo enemy: VisionManager.enemies) {
            int highestEnemyRatHealth = 0;
            MapLocation enemyLoc = enemy.getLocation();
            Direction enemyFacing = enemy.getDirection();
            int enemyHealth = enemy.health;
            
            // UNROLLED LOOP: 9 Iterations for movement directions
            {
                // Iteration 0 : NORTH
                Direction move = Direction.NORTH;
                
                // Logic inverted from 'continue' to 'if' block to strictly unroll without breaking the outer loop
                if (
                    move != d.opposite() &&
                    move != d.opposite().rotateLeft() &&
                    move != d.opposite().rotateRight()
                ) {
                    MapLocation newLoc = currLoc.add(move);
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        (enemyLoc.isAdjacentTo(newLoc)) &&
                        (
                            enemyHealth < health ||
                            (
                                enemyFacing != dirToEnemy.opposite() &&
                                enemyFacing.rotateLeft() != dirToEnemy.opposite() &&
                                enemyFacing.rotateRight() != dirToEnemy.opposite() 
                            )
                        ) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    )   {
                        if (enemyHealth > highestEnemyRatHealth) {
                            attack[0] = newLoc.directionTo(enemyLoc);
                            found = true;
                        }
                    }
                }
            }
            {
                // Iteration 1 : NORTHEAST
                Direction move = Direction.NORTHEAST;
                
                // Logic inverted from 'continue' to 'if' block to strictly unroll without breaking the outer loop
                if (
                    move != d.opposite() &&
                    move != d.opposite().rotateLeft() &&
                    move != d.opposite().rotateRight()
                ) {
                    MapLocation newLoc = currLoc.add(move);
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        (enemyLoc.isAdjacentTo(newLoc)) &&
                        (
                            enemyHealth < health ||
                            (
                                enemyFacing != dirToEnemy.opposite() &&
                                enemyFacing.rotateLeft() != dirToEnemy.opposite() &&
                                enemyFacing.rotateRight() != dirToEnemy.opposite() 
                            )
                        ) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    )   {
                        if (enemyHealth > highestEnemyRatHealth) {
                            attack[1] = newLoc.directionTo(enemyLoc);
                            found = true;
                        }
                    }
                }
            }
            {
                // Iteration 2 : EAST
                Direction move = Direction.EAST;
                
                // Logic inverted from 'continue' to 'if' block to strictly unroll without breaking the outer loop
                if (
                    move != d.opposite() &&
                    move != d.opposite().rotateLeft() &&
                    move != d.opposite().rotateRight()
                ) {
                    MapLocation newLoc = currLoc.add(move);
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        (enemyLoc.isAdjacentTo(newLoc)) &&
                        (
                            enemyHealth < health ||
                            (
                                enemyFacing != dirToEnemy.opposite() &&
                                enemyFacing.rotateLeft() != dirToEnemy.opposite() &&
                                enemyFacing.rotateRight() != dirToEnemy.opposite() 
                            )
                        ) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    )   {
                        if (enemyHealth > highestEnemyRatHealth) {
                            attack[2] = newLoc.directionTo(enemyLoc);
                            found = true;
                        }
                    }
                }
            }
            {
                // Iteration 3 : SOUTHEAST
                Direction move = Direction.SOUTHEAST;
                
                // Logic inverted from 'continue' to 'if' block to strictly unroll without breaking the outer loop
                if (
                    move != d.opposite() &&
                    move != d.opposite().rotateLeft() &&
                    move != d.opposite().rotateRight()
                ) {
                    MapLocation newLoc = currLoc.add(move);
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        (enemyLoc.isAdjacentTo(newLoc)) &&
                        (
                            enemyHealth < health ||
                            (
                                enemyFacing != dirToEnemy.opposite() &&
                                enemyFacing.rotateLeft() != dirToEnemy.opposite() &&
                                enemyFacing.rotateRight() != dirToEnemy.opposite() 
                            )
                        ) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    )   {
                        if (enemyHealth > highestEnemyRatHealth) {
                            attack[3] = newLoc.directionTo(enemyLoc);
                            found = true;
                        }
                    }
                }
            }
            {
                // Iteration 4 : SOUTH
                Direction move = Direction.SOUTH;
                
                // Logic inverted from 'continue' to 'if' block to strictly unroll without breaking the outer loop
                if (
                    move != d.opposite() &&
                    move != d.opposite().rotateLeft() &&
                    move != d.opposite().rotateRight()
                ) {
                    MapLocation newLoc = currLoc.add(move);
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        (enemyLoc.isAdjacentTo(newLoc)) &&
                        (
                            enemyHealth < health ||
                            (
                                enemyFacing != dirToEnemy.opposite() &&
                                enemyFacing.rotateLeft() != dirToEnemy.opposite() &&
                                enemyFacing.rotateRight() != dirToEnemy.opposite() 
                            )
                        ) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    )   {
                        if (enemyHealth > highestEnemyRatHealth) {
                            attack[4] = newLoc.directionTo(enemyLoc);
                            found = true;
                        }
                    }
                }
            }
            {
                // Iteration 5 : SOUTHWEST
                Direction move = Direction.SOUTHWEST;
                
                // Logic inverted from 'continue' to 'if' block to strictly unroll without breaking the outer loop
                if (
                    move != d.opposite() &&
                    move != d.opposite().rotateLeft() &&
                    move != d.opposite().rotateRight()
                ) {
                    MapLocation newLoc = currLoc.add(move);
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        (enemyLoc.isAdjacentTo(newLoc)) &&
                        (
                            enemyHealth < health ||
                            (
                                enemyFacing != dirToEnemy.opposite() &&
                                enemyFacing.rotateLeft() != dirToEnemy.opposite() &&
                                enemyFacing.rotateRight() != dirToEnemy.opposite() 
                            )
                        ) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    )   {
                        if (enemyHealth > highestEnemyRatHealth) {
                            attack[5] = newLoc.directionTo(enemyLoc);
                            found = true;
                        }
                    }
                }
            }
            {
                // Iteration 6 : WEST
                Direction move = Direction.WEST;
                
                // Logic inverted from 'continue' to 'if' block to strictly unroll without breaking the outer loop
                if (
                    move != d.opposite() &&
                    move != d.opposite().rotateLeft() &&
                    move != d.opposite().rotateRight()
                ) {
                    MapLocation newLoc = currLoc.add(move);
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        (enemyLoc.isAdjacentTo(newLoc)) &&
                        (
                            enemyHealth < health ||
                            (
                                enemyFacing != dirToEnemy.opposite() &&
                                enemyFacing.rotateLeft() != dirToEnemy.opposite() &&
                                enemyFacing.rotateRight() != dirToEnemy.opposite() 
                            )
                        ) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    )   {
                        if (enemyHealth > highestEnemyRatHealth) {
                            attack[6] = newLoc.directionTo(enemyLoc);
                            found = true;
                        }
                    }
                }
            }
            {
                // Iteration 7 : NORTHWEST
                Direction move = Direction.NORTHWEST;
                
                // Logic inverted from 'continue' to 'if' block to strictly unroll without breaking the outer loop
                if (
                    move != d.opposite() &&
                    move != d.opposite().rotateLeft() &&
                    move != d.opposite().rotateRight()
                ) {
                    MapLocation newLoc = currLoc.add(move);
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        (enemyLoc.isAdjacentTo(newLoc)) &&
                        (
                            enemyHealth < health ||
                            (
                                enemyFacing != dirToEnemy.opposite() &&
                                enemyFacing.rotateLeft() != dirToEnemy.opposite() &&
                                enemyFacing.rotateRight() != dirToEnemy.opposite() 
                            )
                        ) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    )   {
                        if (enemyHealth > highestEnemyRatHealth) {
                            attack[7] = newLoc.directionTo(enemyLoc);
                            found = true;
                        }
                    }
                }
            }
            {
                // Iteration 8 : CENTER
                Direction move = Direction.CENTER;
                
                // Logic inverted from 'continue' to 'if' block to strictly unroll without breaking the outer loop
                if (
                    move != d.opposite() &&
                    move != d.opposite().rotateLeft() &&
                    move != d.opposite().rotateRight()
                ) {
                    MapLocation newLoc = currLoc.add(move);
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        (enemyLoc.isAdjacentTo(newLoc)) &&
                        (
                            enemyHealth < health ||
                            (
                                enemyFacing != dirToEnemy.opposite() &&
                                enemyFacing.rotateLeft() != dirToEnemy.opposite() &&
                                enemyFacing.rotateRight() != dirToEnemy.opposite() 
                            )
                        ) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    )   {
                        if (enemyHealth > highestEnemyRatHealth) {
                            attack[8] = newLoc.directionTo(enemyLoc);
                            found = true;
                        }
                    }
                }
            }
        }
        
        return found;
    }
}