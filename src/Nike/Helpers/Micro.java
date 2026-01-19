package sprint2.Helpers;

import battlecode.common.*;
import sprint2.Rat;
import sprint2.Utils.Encoder;
import sprint2.Managers.MapData;
import sprint2.Managers.VisionManager;
import sprint2.Utils.Calc;

public class Micro {
    public static int adjSquares(MapLocation a, MapLocation b) throws GameActionException {
        return Math.max(Math.abs(a.x - b.x), Math.abs(a.y - b.y));
    }

    public static void adjacentOneShot(RobotInfo enemy) throws GameActionException {
        RobotController rc = Rat.rc;
        if (!rc.isActionReady()) return;
        MapLocation enemyLoc = enemy.getLocation();

        // 20 cheese maxes at scratch damage of 14
        if (enemy.health <= Constants.TRAP_DAMAGE) {
            if (enemy.health <= 14) {
                if (rc.canAttack(enemyLoc, Calc.cheeseForDamage(enemy.getHealth()))) {
                    rc.attack(enemyLoc, Calc.cheeseForDamage(enemy.getHealth()));
                }
            } else if (enemy.health >= 40) {
                if (rc.canPlaceRatTrap(enemyLoc)) {
                    rc.placeRatTrap(enemyLoc);
                }
            }
        }
    }

    public static void carry(RobotInfo enemy) throws GameActionException {
        RobotController rc = Rat.rc;
        if (rc.canCarryRat(enemy.getLocation())) {
            rc.carryRat(enemy.getLocation());
            retreat();
        }
    }

    public static boolean moveToEnemy(RobotInfo enemy, Direction recommended) throws GameActionException {
        RobotController rc = Rat.rc;
        if (enemy.getLocation().equals(rc.getLocation())) return false;
        if (!rc.isMovementReady()) return false;
        if (rc.getHealth() <= Constants.RETREAT_HEALTH) return false;

        boolean success = false;
        if (recommended != null && recommended != Direction.CENTER) {
            success = directMoveToEnemy(enemy, recommended);
        }

        if (success) return true;
        Direction toEnemy = Rat.dirTo(enemy.getLocation());
            
        success = directMoveToEnemy(enemy, toEnemy);
        if (success) return true;

        success = directMoveToEnemy(enemy, toEnemy.rotateLeft());
        if (success) return true;

        success = directMoveToEnemy(enemy, toEnemy.rotateRight());
        if (success) return true;

        return false;
    }

    public static void trapOnEnemy(RobotInfo enemy) throws GameActionException {
        if (
            Rat.rc.getAllCheese() < Constants.TRAP_CHEESE_THRESHOLD &&
            Rat.rc.getRawCheese() < 20
        ) return;

        MapLocation enemyLoc = enemy.getLocation();
        MapLocation currLoc = Rat.rc.getLocation();
        Direction toEnemy = Rat.dirTo(enemyLoc);

        if (Rat.rc.canPlaceRatTrap(enemyLoc)) {
            Rat.rc.placeRatTrap(enemyLoc);
        }

        if (!Rat.rc.isActionReady()) return;
        if (Rat.rc.canPlaceRatTrap(currLoc.add(toEnemy).add(toEnemy))) {
            Rat.rc.placeRatTrap(currLoc.add(toEnemy).add(toEnemy));
        }

        if (!Rat.rc.isActionReady()) return;
        if (Rat.rc.canPlaceRatTrap(currLoc.add(toEnemy))) {
            Rat.rc.placeRatTrap(currLoc.add(toEnemy));
        }

        if (!Rat.rc.isActionReady()) return;
        if (Rat.rc.canPlaceRatTrap(currLoc.add(toEnemy.rotateLeft()))) {
            Rat.rc.placeRatTrap(currLoc.add(toEnemy.rotateLeft()));
        }

        if (!Rat.rc.isActionReady()) return;
        if (Rat.rc.canPlaceRatTrap(currLoc.add(toEnemy.rotateRight()))) {
            Rat.rc.placeRatTrap(currLoc.add(toEnemy.rotateRight()));
        }
    }

    public static void basicAttack(RobotInfo enemy) throws GameActionException {
        if (Rat.rc.canAttack(enemy.getLocation(), 4))
            Rat.rc.attack(enemy.getLocation(), 4);
    }
    public static void attackKing(RobotInfo enemy) throws GameActionException {
        Direction d = enemy.getLocation().directionTo(Rat.rc.getLocation());
        MapLocation adjKing = enemy.getLocation().add(d);
        if (Rat.rc.canAttack(adjKing, 10)) 
            Rat.rc.attack(adjKing, 10);
        else if (Rat.rc.canAttack(adjKing))
            Rat.rc.attack(adjKing);
    }

    public static boolean directMoveToEnemy(RobotInfo enemy, Direction d) throws GameActionException {
        RobotController rc = Rat.rc;
        MapLocation enemyLoc = enemy.getLocation();
        MapLocation newLoc = rc.getLocation().add(d);
        if (newLoc.isAdjacentTo(enemyLoc)) {
            if (rc.canMove(d)) {
                rc.move(d);
                return true;
            }
        }
        return false;
    }

    public static void turn(RobotInfo enemy) throws GameActionException {
        if (Rat.dirTo(enemy.getLocation()) == Direction.CENTER) return;
        if (Rat.rc.canTurn()) Rat.rc.turn(Rat.dirTo(enemy.getLocation()));
    }

    public static void throwRat() throws GameActionException {
        if (Rat.rc.canThrowRat()) Rat.rc.throwRat();
    }

    public static void retreat() throws GameActionException {
        RobotController rc = Rat.rc;
        Direction back = rc.getDirection().opposite();
        if (rc.canMove(back)) rc.move(back);
        if (rc.canMove(back.rotateLeft())) rc.move(back.rotateLeft());
        if (rc.canMove(back.rotateRight())) rc.move(back.rotateRight());
    }

    public static void moveSideways(RobotInfo enemy) throws GameActionException {
        Direction toEnemy = Rat.dirTo(enemy.getLocation());
        if (Rat.rc.isActionReady()) {
            if (Rat.rc.canMove(toEnemy.rotateLeft().rotateLeft()))
                Rat.rc.move(toEnemy.rotateLeft().rotateLeft());
            if (Rat.rc.canMove(toEnemy.rotateRight().rotateRight()))
                Rat.rc.move(toEnemy.rotateRight().rotateRight());
        }
    }

    public static void dropRat() throws GameActionException {
        RobotController rc = Rat.rc;
        Direction dir = rc.getDirection();
        if (rc.canDropRat(dir))
            rc.dropRat(dir);
        if (rc.canDropRat(dir.rotateLeft()))
            rc.dropRat(dir.rotateLeft());
        if (rc.canDropRat(dir.rotateRight()))
            rc.dropRat(dir.rotateRight());
    }

    // PROOF OF CONCEPT FOR NOW, FULL IMPLEMENTATION LATER
    public static void nearAdjustAndThrow(MapLocation enemyLoc) throws GameActionException {

        RobotController rc = Rat.rc;
        if (!rc.isActionReady()) return;

        Direction toEnemy = Rat.dirTo(enemyLoc);
        int squaresAway = Micro.adjSquares(rc.getLocation(), VisionManager.closestEnemy.getLocation());
       
        int x = rc.getLocation().x;
        int y = rc.getLocation().y;
        int diffX = enemyLoc.x - x;
        int diffY = enemyLoc.y - y;
        //System.out.println(squaresAway);
        if (squaresAway == 3) {
            // if need to move left or right
            if (x != enemyLoc.x) {
                if (rc.canMove(Direction.WEST)) {
                    rc.move(Direction.WEST);
                }
                else if (rc.canMove(Direction.EAST)) {
                    rc.move(Direction.EAST);
                }
                if (rc.canTurn()) {
                    rc.turn(rc.getLocation().directionTo(enemyLoc));
                }
                if (rc.canThrowRat())
                    rc.throwRat();
            }
            // if need to move up or down
            else if (y != enemyLoc.y) {
                if (rc.canMove(Direction.NORTH)) {
                    rc.move(Direction.NORTH);
                }
                else if (rc.canMove(Direction.SOUTH)) {
                    rc.move(Direction.SOUTH);
                }
                if (rc.canTurn()) {
                    rc.turn(rc.getLocation().directionTo(enemyLoc));
                }
                if (rc.canThrowRat())
                    rc.throwRat();
            }
            return;
        }

        if (!rc.isMovementReady()) return;

        if (squaresAway <= 3) {
            if (diffX == 0 || diffY == 0 || diffX == diffY) {
                if (rc.canMove(toEnemy)) rc.move(toEnemy);
                else return;
                if (rc.getDirection() == toEnemy || rc.canTurn())
                    rc.turn(toEnemy);

                if (rc.canThrowRat()) {
                    rc.throwRat();
                    //System.out.println("OK!");
                }
                return;
            }
        }
    }
    public static void throwAtWall() throws GameActionException {
        MapInfo wall = Vision.getClosestWallAllDirections(Rat.rc.getLocation(), Rat.rc.getMapWidth(), Rat.rc.getMapHeight());
        if (wall != null) {
            Direction d = Rat.rc.getLocation().directionTo(wall.getMapLocation());
            if (Rat.rc.canTurn()) {
                Rat.rc.turn(d);
            }
            if (Rat.rc.getLocation().distanceSquaredTo(wall.getMapLocation()) < 3 && Rat.rc.canMove(d.opposite())) {
                Rat.rc.move(Rat.rc.getDirection().opposite());
            }
            else if (Rat.rc.getLocation().distanceSquaredTo(wall.getMapLocation()) > 3 && Rat.rc.canMove(d)) {
                Rat.rc.move(d);
            }
            if (Rat.rc.canThrowRat()) {
                Rat.rc.throwRat();
            }
        }
    }

    // Return Direction.CENTER for out of vision
    // Return null for no options
    public static Direction escapeEnemyVisionDirection(RobotInfo enemy) throws GameActionException {
        MapLocation currLoc = Rat.rc.getLocation();
        MapLocation enemyLoc = enemy.getLocation();
        Direction enemyFacing = enemy.getDirection();
        Direction res = enemyFacing.opposite();

        Direction toEnemy = Rat.dirTo(enemyLoc);
        Direction awayEnemy = toEnemy.opposite();
        
        if (
            enemyFacing.rotateLeft() != awayEnemy &&
            enemyFacing.rotateRight() != awayEnemy &&
            enemyFacing != awayEnemy
        ) return Direction.CENTER;

        int dx = enemyFacing.getDeltaX();
        int dy = enemyFacing.getDeltaY();
        int distX = currLoc.x - enemyLoc.x;
        int distY = currLoc.y - enemyLoc.y;
        int absX = Math.abs(distX);
        int absY = Math.abs(distY);
        if (isCardinal(enemyFacing)) {
            if (absX == absY) return res;

            if (enemyLoc.add(enemyFacing).equals(currLoc)) {
                return toEnemy.rotateLeft();
            }
            
            if (absX + Math.abs(dx) == absY || absY + Math.abs(dy) == absX) {
                MapLocation temp = currLoc.add(enemyFacing);
                return temp.directionTo(enemyLoc);
            }

            return null;
        } else {
            if (distX == 0 || distY == 0) return res;

            if ((distX < 0 == dx < 0) && (distY < 0 == dy < 0)) {
                return null;
            } else {
                if (absX > absY) {
                    if (dx == -1) return Direction.EAST;
                    else return Direction.WEST;
                } else if (absX < absY) {
                    if (dy == -1) return Direction.NORTH;
                    else return Direction.SOUTH;
                } else {
                    return toEnemy; // Not really guaranteed
                }
            }
            
        }
    }

    public static boolean isCardinal(Direction d) {
        return d.getDirectionOrderNum() % 2 == 1;
    }

    public static void processSqueak() throws GameActionException {
        if (VisionManager.closestEnemy == null && Rat.rc.canTurn()) {
            for (Message message: VisionManager.messages) {
                int bytes = message.getBytes();
                int type = Encoder.getType(bytes);
                if (type == Comms.ALERT_ALLY) {
                    int x = Encoder.getX(bytes);
                    int y = Encoder.getY(bytes);
                    MapLocation enemy = new MapLocation(x, y);
                    if (Rat.distTo(enemy) <= 20 && !enemy.equals(Rat.rc.getLocation())) {
                        if (Rat.rc.canTurn()) {
                            Rat.rc.turn(Rat.dirTo(enemy));
                            VisionManager.update();                
                            return;
                        }
                    }
                }

            }
        }
    }

    public static void supportAlly() throws GameActionException {
        RobotInfo ally = VisionManager.closestAlly;
        if (ally != null) {
            BugNavigator.fuzzyMove(Rat.dirTo(ally.getLocation()));
        }
    }
}
