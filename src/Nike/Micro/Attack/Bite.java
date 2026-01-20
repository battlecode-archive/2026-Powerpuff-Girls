package Nike.Micro.Attack;

import Nike.Rat;
import Nike.Helpers.Constants;
import Nike.Managers.MapData;
import Nike.Managers.VisionManager;
import battlecode.common.*;

public class Bite {
    public static Direction[] movement;
    public static Direction[] attack;
    public static Direction[] kill;

public static boolean cost() throws GameActionException {
        RobotController rc = Rat.rc;
        MapLocation currLoc = rc.getLocation();

        movement = new Direction[9];
        attack = new Direction[9];
        kill = new Direction[9];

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

        for (RobotInfo enemy: VisionManager.enemies) {
            // Unrolled logic for each direction
            {
                int i = 0;
                Direction move = Direction.NORTH;  
                if (
                    !(move == d.opposite()) &
                    !(move == d.opposite().rotateLeft()) &
                    !(move == d.opposite().rotateRight())
                ) {             
                    MapLocation newLoc = currLoc.add(move);
                    MapLocation enemyLoc = enemy.getLocation();
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        enemyLoc.isAdjacentTo(newLoc) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    ) {
                        if (enemy.health <= Constants.ONE_SHOT_BITE_THRESHOLD) {
                            kill[i] = newLoc.directionTo(enemyLoc);
                            found = true;
                        } else {
                            attack[i] = newLoc.directionTo(enemyLoc);
                        }
                    }
                }
            }
            {
                int i = 1;
                Direction move = Direction.NORTHEAST;  
                if (
                    !(move == d.opposite()) &
                    !(move == d.opposite().rotateLeft()) &
                    !(move == d.opposite().rotateRight())
                ) {             
                    MapLocation newLoc = currLoc.add(move);
                    MapLocation enemyLoc = enemy.getLocation();
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        enemyLoc.isAdjacentTo(newLoc) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    ) {
                        if (enemy.health <= Constants.ONE_SHOT_BITE_THRESHOLD) {
                            kill[i] = newLoc.directionTo(enemyLoc);
                            found = true;
                        } else {
                            attack[i] = newLoc.directionTo(enemyLoc);
                        }
                    }
                }
            }
            {
                int i = 2;
                Direction move = Direction.EAST;  
                if (
                    !(move == d.opposite()) &
                    !(move == d.opposite().rotateLeft()) &
                    !(move == d.opposite().rotateRight())
                ) {             
                    MapLocation newLoc = currLoc.add(move);
                    MapLocation enemyLoc = enemy.getLocation();
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        enemyLoc.isAdjacentTo(newLoc) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    ) {
                        if (enemy.health <= Constants.ONE_SHOT_BITE_THRESHOLD) {
                            kill[i] = newLoc.directionTo(enemyLoc);
                            found = true;
                        } else {
                            attack[i] = newLoc.directionTo(enemyLoc);
                        }
                    }
                }
            }
            {
                int i = 3;
                Direction move = Direction.SOUTHEAST;  
                if (
                    !(move == d.opposite()) &
                    !(move == d.opposite().rotateLeft()) &
                    !(move == d.opposite().rotateRight())
                ) {             
                    MapLocation newLoc = currLoc.add(move);
                    MapLocation enemyLoc = enemy.getLocation();
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        enemyLoc.isAdjacentTo(newLoc) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    ) {
                        if (enemy.health <= Constants.ONE_SHOT_BITE_THRESHOLD) {
                            kill[i] = newLoc.directionTo(enemyLoc);
                            found = true;
                        } else {
                            attack[i] = newLoc.directionTo(enemyLoc);
                        }
                    }
                }
            }
            {
                int i = 4;
                Direction move = Direction.SOUTH;  
                if (
                    !(move == d.opposite()) &
                    !(move == d.opposite().rotateLeft()) &
                    !(move == d.opposite().rotateRight())
                ) {             
                    MapLocation newLoc = currLoc.add(move);
                    MapLocation enemyLoc = enemy.getLocation();
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        enemyLoc.isAdjacentTo(newLoc) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    ) {
                        if (enemy.health <= Constants.ONE_SHOT_BITE_THRESHOLD) {
                            kill[i] = newLoc.directionTo(enemyLoc);
                            found = true;
                        } else {
                            attack[i] = newLoc.directionTo(enemyLoc);
                        }
                    }
                }
            }
            {
                int i = 5;
                Direction move = Direction.SOUTHWEST;  
                if (
                    !(move == d.opposite()) &
                    !(move == d.opposite().rotateLeft()) &
                    !(move == d.opposite().rotateRight())
                ) {             
                    MapLocation newLoc = currLoc.add(move);
                    MapLocation enemyLoc = enemy.getLocation();
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        enemyLoc.isAdjacentTo(newLoc) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    ) {
                        if (enemy.health <= Constants.ONE_SHOT_BITE_THRESHOLD) {
                            kill[i] = newLoc.directionTo(enemyLoc);
                            found = true;
                        } else {
                            attack[i] = newLoc.directionTo(enemyLoc);
                        }
                    }
                }
            }
            {
                int i = 6;
                Direction move = Direction.WEST;  
                if (
                    !(move == d.opposite()) &
                    !(move == d.opposite().rotateLeft()) &
                    !(move == d.opposite().rotateRight())
                ) {             
                    MapLocation newLoc = currLoc.add(move);
                    MapLocation enemyLoc = enemy.getLocation();
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        enemyLoc.isAdjacentTo(newLoc) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    ) {
                        if (enemy.health <= Constants.ONE_SHOT_BITE_THRESHOLD) {
                            kill[i] = newLoc.directionTo(enemyLoc);
                            found = true;
                        } else {
                            attack[i] = newLoc.directionTo(enemyLoc);
                        }
                    }
                }
            }
            {
                int i = 7;
                Direction move = Direction.NORTHWEST;  
                if (
                    !(move == d.opposite()) &
                    !(move == d.opposite().rotateLeft()) &
                    !(move == d.opposite().rotateRight())
                ) {             
                    MapLocation newLoc = currLoc.add(move);
                    MapLocation enemyLoc = enemy.getLocation();
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        enemyLoc.isAdjacentTo(newLoc) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    ) {
                        if (enemy.health <= Constants.ONE_SHOT_BITE_THRESHOLD) {
                            kill[i] = newLoc.directionTo(enemyLoc);
                            found = true;
                        } else {
                            attack[i] = newLoc.directionTo(enemyLoc);
                        }
                    }
                }
            }
            {
                int i = 8;
                Direction move = Direction.CENTER;  
                if (
                    !(move == d.opposite()) &
                    !(move == d.opposite().rotateLeft()) &
                    !(move == d.opposite().rotateRight())
                ) {             
                    MapLocation newLoc = currLoc.add(move);
                    MapLocation enemyLoc = enemy.getLocation();
                    Direction dirToEnemy = newLoc.directionTo(enemyLoc);
                    if (
                        enemyLoc.isAdjacentTo(newLoc) &&
                        (
                            dirToEnemy.rotateLeft() == d ||
                            dirToEnemy == d ||
                            dirToEnemy.rotateRight() == d ||
                            rc.canTurn()
                        )
                    ) {
                        if (enemy.health <= Constants.ONE_SHOT_BITE_THRESHOLD) {
                            kill[i] = newLoc.directionTo(enemyLoc);
                            found = true;
                        } else {
                            attack[i] = newLoc.directionTo(enemyLoc);
                        }
                    }
                }
            }
        }
        
        return found;
    }
}