package sprint2.Actions;

import battlecode.common.*;
import sprint2.Rat;
import sprint2.Managers.ActionManager;
import sprint2.Managers.MovementManager;
import sprint2.Managers.VisionManager;

public class Fight {
    public static void runRetreat() throws GameActionException {
        // should call VisionManager.update() again after moving and performing an action, because need to update vision after moving positions
        VisionManager.update();
        boolean succMove = MovementManager.moveRetreater();
        if (succMove)
           VisionManager.update();
        // enemies might be null if we move out of vision due to xsquare movement
        if (Rat.rc.getID() == 11576 && Rat.rc.getRoundNum() == 134)
            System.out.println(Clock.getBytecodesLeft());
        if (!succMove && VisionManager.closestEnemy != null)
            ActionManager.doFightAction();
        if (!succMove) {
            VisionManager.update();
            MovementManager.moveRetreater();
        }
    }
    public static void runAggressive() throws GameActionException {
        // should call VisionManager.update() again after moving and performing an action, because need to update vision after moving positions
        VisionManager.update();
        boolean succMove = MovementManager.moveAggresive();
        if (succMove)
           VisionManager.update();
        // enemies might be null if we move out of vision due to xsquare movement
        if (Rat.rc.getID() == 11576 && Rat.rc.getRoundNum() == 134)
            System.out.println(Clock.getBytecodesLeft());
        if (!succMove && VisionManager.closestEnemy != null)
            ActionManager.doFightAction();
        if (!succMove) {
            VisionManager.update();
            MovementManager.moveAggresive();
        }
    }
    public static void runDefensive() throws GameActionException {
        // should call VisionManager.update() again after moving and performing an action, because need to update vision after moving positions
        VisionManager.update();
        if (VisionManager.closestEnemy == null) {
            ActionManager.doDefenseAction();
            return;
        }
        boolean succMove = MovementManager.moveDefensive();
        if (succMove)
           VisionManager.update();
        // enemies might be null if we move out of vision due to xsquare movement
        if (Rat.rc.getID() == 11576 && Rat.rc.getRoundNum() == 134)
            System.out.println(Clock.getBytecodesLeft());
        if (!succMove && VisionManager.closestEnemy != null)
            ActionManager.doDefenseAction();
        if (!succMove) {
            VisionManager.update();
            MovementManager.moveDefensive();
        }
    }
}
