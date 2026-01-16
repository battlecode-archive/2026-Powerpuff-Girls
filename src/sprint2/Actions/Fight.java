package sprint2.Actions;

import sprint2.Managers.Global;
import battlecode.common.*;
import sprint2.Rat;
import sprint2.Helpers.Comms;
import sprint2.Helpers.Nav;
import sprint2.Managers.ActionManager;
import sprint2.Managers.MovementManager;
import sprint2.Managers.VisionManager;

public class Fight {
    public static void runRetreat() throws GameActionException {
        // should call VisionManager.update() again after moving and performing an action, because need to update vision after moving positions
        VisionManager.update();
        //System.out.println(VisionManager.estimatedAllies);
        if (VisionManager.helpLocation == null && VisionManager.closestEnemy == null)
            return;
        if (VisionManager.closestEnemy != null)
            Comms.squeakHelp(VisionManager.closestEnemy.getLocation());    
        if (VisionManager.helpLocation != null && VisionManager.closestEnemy == null) {
            Comms.squeakHelpReply();
            Nav.moveTo(VisionManager.helpLocation);
            System.out.println(VisionManager.helpLocation);
            VisionManager.update();
            if (VisionManager.closestEnemy != null && Rat.rc.getLocation().distanceSquaredTo(Global.readRatKingLoc(0)) < 25)
                ActionManager.doDefenseAction();
            if (VisionManager.closestEnemy != null)
                ActionManager.doAction();
            return;
        }
        //boolean succMove = MovementManager.moveRetreater();
        //if (succMove)
        MovementManager.moveDefault();
        VisionManager.update();
        if (VisionManager.closestEnemy != null && Rat.rc.getLocation().distanceSquaredTo(Global.readRatKingLoc(0)) < 25)
            ActionManager.doDefenseAction();
        if (VisionManager.closestEnemy != null)
            ActionManager.doAction();

        // if (!succMove) {
        //     VisionManager.update();
        //     MovementManager.moveRetreater();
        // }
    }
    public static void runAggressive() throws GameActionException {
        // should call VisionManager.update() again after moving and performing an action, because need to update vision after moving positions
        VisionManager.update();
        if (VisionManager.closestEnemy == null) {
            ActionManager.doDefenseAction();
            return;
        }
        boolean succMove = MovementManager.moveAggresive();
        if (succMove)
           VisionManager.update();
        if (VisionManager.closestEnemy != null)
            ActionManager.doFightAction();
        // if (!succMove) {
        //     VisionManager.update();
        //     MovementManager.moveAggresive();
        // }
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
        if (VisionManager.closestEnemy != null)
            ActionManager.doDefenseAction();
        // if (!succMove) {
        //     VisionManager.update();
        //     MovementManager.moveDefensive();
        // }
    }
    
}
