package sprint2.Actions;

import battlecode.common.*;
import sprint2.Managers.ActionManager;
import sprint2.Managers.MovementManager;
import sprint2.Managers.VisionManager;

public class Fight {
    public static void fight() throws GameActionException {
        // should call VisionManager.update() again after moving and performing an action, because need to update vision after moving positions
        boolean succMove = MovementManager.move();
        System.out.println("1. " + VisionManager.enemies.length);
        if (succMove)
           VisionManager.update();
        // enemies might be null if we move out of vision due to xsquare movement
        if (VisionManager.enemies.length != 0)
            ActionManager.doCombatAction();
        if (!succMove && VisionManager.closestEnemy != null) {
            VisionManager.update();
            MovementManager.move();
        }
    }
}
