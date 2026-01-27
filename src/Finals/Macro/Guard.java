package Finals.Macro;

import Finals.Rat;
import battlecode.common.*;

public class Guard {
    public static int quadrant = 1;

    public static boolean check() throws GameActionException {
        MapLocation guardLocation = Mine.getTargetCheeseMine();
        if (!MacroManager.exploring && guardLocation != null && Rat.distTo(guardLocation) <= 20)
            return true;
        return false;
    }

    public static void run() throws GameActionException {
        MapLocation guardLocation = Mine.getTargetCheeseMine();
        if (Rat.distTo(guardLocation) <= 3) {
            guardLocation = generateRandomLocation(guardLocation, quadrant);
            quadrant = (quadrant + 1) % 4;
        }
        Target.setTarget(guardLocation);
    }

    public static MapLocation generateRandomLocation(MapLocation origin, int quadrant) {
        int range = 7; 

        int dx = (int)(Math.random() * range);
        int dy = (int)(Math.random() * range);

        int x = 0; int y = 0;
        switch (quadrant) {
            case 0: // Top Right
                x = origin.x + dx;
                y = origin.y + dy;
                break;
            case 1: // Top Left
                x = origin.x - dx;
                y = origin.y + dy;
                break;
            case 2: // Bottom Left
                x = origin.x - dx;
                y = origin.y - dy;
                break;
            case 3: // Bottom Right
                x = origin.x + dx;
                y = origin.y - dy;
                break;
            default:
                System.out.println("Invalid Quadrant: " + quadrant);
        }

        x = Math.min(Math.max(0, x), Rat.W - 1);
        y = Math.min(Math.max(0, y), Rat.H - 1);

        return new MapLocation(x, y);
    }
}
