package sprint2.Helpers;

import sprint2.Rat;
import battlecode.common.*;

public class Explore {
    public static MapLocation explore3Target = null;
    public static Direction exploreDir = null;

    public static MapLocation getExploreTarget(){
        checkDirection();
        return explore3Target;
    }

    public static void getExploreDir(MapLocation closestCheeseMine) throws GameActionException {
        if (closestCheeseMine != null)
            assignExplore3Dir(Rat.dirTo(closestCheeseMine).opposite());
        else 
            assignExplore3Dir(Constants.directions[(int)(Math.random()*8)]);
    }


    public static void assignExplore3Dir(Direction dir){
        exploreDir = dir;
        int diffX = Constants.INF, diffY = Constants.INF;
        if (dir.dx > 0) diffX = Rat.W - Rat.rc.getLocation().x - 1;
        else if (dir.dx < 0) diffX = Rat.rc.getLocation().x;
        if (dir.dy > 0) diffY = Rat.H - Rat.rc.getLocation().y - 1;
        else if (dir.dy < 0) diffY = Rat.rc.getLocation().y;
        int diff = diffX;
        if (diffY < diffX) diff = diffY;
        explore3Target = Rat.rc.getLocation().translate(diff*dir.dx, diff*dir.dy);
    }

    public static void checkDirection(){
        if (!movingOutOfMap(exploreDir)) return;

        Direction[] possibleDirs = new Direction[8];
        int cont = 0;
        Direction d = exploreDir.rotateLeft().rotateLeft();
        if (!movingOutOfMap(d)) possibleDirs[cont++] = d;
        d = d.rotateLeft();
        if (!movingOutOfMap(d)) possibleDirs[cont++] = d;
        d = d.rotateLeft();
        if (!movingOutOfMap(d)) possibleDirs[cont++] = d;
        d = d.rotateLeft();
        if (!movingOutOfMap(d)) possibleDirs[cont++] = d;
        d = d.rotateLeft();
        if (!movingOutOfMap(d)) possibleDirs[cont++] = d;
        if (cont == 0) {
            d = d.rotateLeft();
            if (!movingOutOfMap(d)) possibleDirs[cont++] = d;
            d = d.rotateLeft();
            d = d.rotateLeft();
            if (!movingOutOfMap(d)) possibleDirs[cont++] = d;
        }

        int randomDir = (int)(Math.random()*cont);

        assignExplore3Dir(possibleDirs[randomDir]);

    }

    public static boolean movingOutOfMap(Direction dir){
        return Rat.rc.onTheMap(
            Rat.rc.getLocation().translate(dir.getDeltaX() * 4, dir.getDeltaY() * 4)
        );
    }
}
