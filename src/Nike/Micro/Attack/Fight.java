package Nike.Micro.Attack;

import Nike.Rat;
import Nike.Utils.Calc;
import battlecode.common.*;

public class Fight {
    public static void attack(int id, Direction dir) throws GameActionException {
        RobotController rc = Rat.rc;
        switch (id) {
            case 0 -> {
                wrappedTurn(dir);
                if (rc.canThrowRat()) {
                    rc.throwRat();
                } else {
                    System.out.println("ISSUE: ROBOT CANNOT THROW");
                }
            }
            case 1 -> {
                inVisionTurn(dir);
                MapLocation loc = Rat.rc.getLocation().add(dir);
                RobotInfo enemy = Rat.rc.senseRobotAtLocation(loc);
                int cheese = Calc.cheeseForDamage(enemy.health);
                if (rc.canAttack(loc, cheese)) {
                    rc.attack(loc, cheese);
                } else {
                    System.out.println("ISSUE: ROBOT CANNOT BITE KILL");
                }
            }
            case 2 -> {
                inVisionTurn(dir);
                MapLocation loc = Rat.rc.getLocation().add(dir);
                if (rc.canCarryRat(loc)) {
                    rc.carryRat(loc);
                } else {
                    System.out.println("ISSUE: ROBOT CANNOT CARRY");
                }
            }
            case 3 -> {
                inVisionTurn(dir);
                MapLocation loc = Rat.rc.getLocation().add(dir);
                if (rc.canPlaceRatTrap(loc)) {
                    rc.placeRatTrap(loc);
                } else {
                    System.out.println("ISSUE: CANNOT PLACE RAT TRAP");
                }
            }
            case 4 -> {
                inVisionTurn(dir);
                MapLocation loc = Rat.rc.getLocation().add(dir);
                if (rc.canAttack(loc)) {
                    rc.canAttack(loc);
                } else {
                    System.out.println("ISSUE: CANNOT ATTACK NORMALLY");
                }
            }
            default -> System.out.println("DEFAULT: NO ATTACK");
        }
    }

    public static void inVisionTurn(Direction d) throws GameActionException {
        if (
            d != Rat.rc.getDirection().rotateLeft() &&
            d != Rat.rc.getDirection() && 
            d != Rat.rc.getDirection().rotateRight()
        ) {
            wrappedTurn(d);
        }
    }

    public static void wrappedTurn(Direction d) throws GameActionException {
        if (Rat.rc.getDirection() != d) {
            if (Rat.rc.canTurn()) {
                Rat.rc.turn(d);
            } else {
                System.out.println("ISSUE: ROBOT CANNOT TURN");
            }
        }
    }
}
