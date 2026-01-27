package sprint2.Managers;

import sprint2.Helpers.Nav;
import battlecode.common.*;
import sprint2.Rat;
import sprint2.Helpers.Comms;
import sprint2.Helpers.Constants;
import sprint2.Helpers.Micro;
import sprint2.Helpers.Target;
import sprint2.Helpers.Vision;

public class MicroManager {
    public static int roundsCarried = 0;

    public static void fight() throws GameActionException {
        RobotController rc = Rat.rc;
        Micro.processSqueak();

        if (rc.getCarrying() != null) {
            roundsCarried++;
            carryingAction();
        } else {
            roundsCarried = 0;
        }

        if (VisionManager.closestEnemy == null) return;

        if (rc.isActionReady()) 
            attackAction();
        if (!rc.isActionReady())
            cooldownAction();

        RobotInfo updatedEnemy = null;
        if (VisionManager.closestEnemy != null && rc.canSenseRobot(VisionManager.closestEnemy.ID)) {
            updatedEnemy = rc.senseRobot(VisionManager.closestEnemy.ID);
        } 

        if (
            updatedEnemy != null &&
            !updatedEnemy.equals(Rat.rc.getCarrying())
        ) {
            Comms.squeakEnemyBabyRatLocation(VisionManager.closestEnemy.getLocation());
        } else if (
            VisionManager.secondClosestEnemy != null &&
            rc.canSenseRobot(VisionManager.secondClosestEnemy.ID)       
        ) {
            Comms.squeakEnemyBabyRatLocation(VisionManager.secondClosestEnemy.getLocation());
        }
    }

    // ASSUMES RC IS ACTION READY
    public static void attackAction() throws GameActionException {
        RobotController rc = Rat.rc;
        RobotInfo closestEnemy = VisionManager.closestEnemy;
        RobotInfo secondClosestEnemy = VisionManager.secondClosestEnemy;
        MapLocation closestEnemyLoc = closestEnemy.getLocation();

        int adjSquares = Micro.adjSquares(rc.getLocation(), closestEnemyLoc);
        Direction d = Micro.escapeEnemyVisionDirection(closestEnemy);

        if (adjSquares == 0) {
            System.out.println("OOPSIE");
        }
        
        if (adjSquares == 1) {


            Micro.adjacentOneShot(closestEnemy);
            if (
                secondClosestEnemy == null ||
                Micro.adjSquares(rc.getLocation(), secondClosestEnemy.getLocation()) >= 2
            ) {
                Micro.carry(closestEnemy);
                // if (rc.getCarrying() != null) return;

                Micro.moveToEnemy(closestEnemy, d);
                Micro.turn(closestEnemy);
                Micro.carry(closestEnemy);
                if (closestEnemy.getHealth() >= rc.getHealth())
                    Micro.trapOnEnemy(closestEnemy);
            } else {
                Micro.trapOnEnemy(closestEnemy);
                if (VisionManager.allies.length > 1 && Rat.distTo(VisionManager.allyRatKingLocation) > Constants.EMERGENCY_RADIUS_SQUARED) {
                    Micro.basicAttack(closestEnemy);
                }
            }
        }

        if (adjSquares == 2) {
            Micro.carry(closestEnemy);
            // if (rc.getCarrying() != null) return;

            if (closestEnemy.getType() == UnitType.RAT_KING) {
                Micro.attackKing(closestEnemy);
                return;
            }

            Micro.adjacentOneShot(closestEnemy);
            if (rc.canAttack(closestEnemyLoc)) {
                rc.attack(closestEnemyLoc);
                Micro.retreat();
            }

            Micro.moveToEnemy(closestEnemy, d);

            // Enemy is looking at us
            if (d == null) {
                if (!rc.canSenseLocation(closestEnemyLoc)) Micro.turn(closestEnemy);

                if (
                    secondClosestEnemy == null ||
                    Micro.adjSquares(rc.getLocation(), secondClosestEnemy.getLocation()) >= 2
                ) {
                    Micro.carry(closestEnemy);
                    // if (rc.getCarrying() != null) return;
                } 
                    
                Micro.trapOnEnemy(closestEnemy);        
                if (VisionManager.allies.length > 1 && Rat.distTo(VisionManager.allyRatKingLocation) > Constants.EMERGENCY_RADIUS_SQUARED) {
                    Micro.basicAttack(closestEnemy);
                }    
            } 
            // Probably not looking at us
            else {
                if (VisionManager.allies.length > 1) {
                    Micro.basicAttack(closestEnemy);
                }
                Micro.turn(closestEnemy);
                Micro.carry(closestEnemy);   
            }         
        }

        if (adjSquares == 3) {
            // Looking at us!!
            if (d == null && closestEnemy.getHealth() >= rc.getHealth()) {
                if (closestEnemy.getHealth() >= rc.getHealth())
                    Micro.trapOnEnemy(closestEnemy);
            }
        }

        Micro.basicAttack(closestEnemy);
        boolean firstIsGone = false;
        if (rc.canSenseLocation(closestEnemyLoc) && rc.senseRobotAtLocation(closestEnemyLoc) == null)
            firstIsGone = true;
        if (firstIsGone && secondClosestEnemy != null) Micro.turn(secondClosestEnemy);
        Micro.supportAlly();

        // if (
        //     rc.getCarrying() != null && 
        //     roundsCarried == 0 && 
        //     Rat.distTo(VisionManager.allyRatKingLocation) > Constants.EMERGENCY_RADIUS_SQUARED_WITH_PADDING
        // ) {
        //     Target.setAllyKingLocation(3);
        // }
    }

    public static void cooldownAction() throws GameActionException {
        RobotController rc = Rat.rc;
        RobotInfo closestEnemy = VisionManager.closestEnemy;
        Direction d = Micro.escapeEnemyVisionDirection(closestEnemy);

        if (d != null && d != Direction.CENTER) {
            if (rc.canMove(d)) rc.move(d);
        } else {
            if (rc.canMove(rc.getDirection().opposite())) rc.move(rc.getDirection().opposite());
        }

        if (rc.canTurn()) {
            Micro.turn(closestEnemy);
        }
    }

    public static void carryingAction() throws GameActionException {
        if (Rat.rc.isActionReady())
            carryingAttackAction();
        if (!Rat.rc.isActionReady())
            carryingCooldownAction();
    }

    public static void carryingAttackAction() throws GameActionException {
        RobotController rc = Rat.rc;
        RobotInfo carried = rc.getCarrying();

        if (VisionManager.closestCat != null) {
            Micro.turn(VisionManager.closestCat);
            Micro.throwRat();
        }
        if (VisionManager.closestEnemy != null) {
            Micro.nearAdjustAndThrow(VisionManager.closestEnemy.getLocation());
        }
        if (Vision.getClosestWall(Rat.rc.getLocation(), VisionManager.mapInfos) != null) {
            Micro.throwAtWall();
        }
        Direction currDir = rc.getDirection();
        MapLocation newLoc = rc.getLocation().add(currDir);
        for (int i = 0; i < 2; i++) {
            if (rc.canSenseLocation(newLoc) && rc.senseMapInfo(newLoc).isWall()) {
                Micro.throwRat();
            }
        }        
        if ( roundAppliesCooldown() &&
            (
                (
                    VisionManager.allies.length > 2 &&
                    Rat.distTo(VisionManager.allyRatKingLocation) > Constants.EMERGENCY_RADIUS_SQUARED_WITH_PADDING
                ) &&
                carried.getHealth() <= 24
            ) 
        ) {
            Micro.throwRat();
        }

        if (lastRoundsToCarry()) {
            Direction dir = Rat.dirTo(VisionManager.allyRatKingLocation).opposite();
            if (rc.canTurn()) {
                rc.turn(dir);
                Micro.throwRat();
            }
        }
    }

    public static void carryingCooldownAction() throws GameActionException {
        if (VisionManager.enemies.length > 1 && roundsCarried <= 2) {
            Nav.moveTo(VisionManager.allyRatKingLocation);
        }
    }

    public static boolean roundAppliesCooldown() {
        return roundsCarried >= 4;
    }

    public static boolean lastRoundsToCarry() {
        return roundsCarried >= 7;
    }

}
