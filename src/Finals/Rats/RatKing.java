package Finals.Rats;
import Finals.Debug.*;
import Finals.Rat;
import Finals.DataStructures.Gain;

import battlecode.common.*;
import Finals.Helpers.Comms;
import Finals.Helpers.Constants;
import Finals.Managers.Global;
import Finals.Managers.MapData;
import Finals.Managers.VisionManager;
import Finals.RatKing.CheeseMove;
import Finals.RatKing.Escape;
import Finals.RatKing.KingManager;
import Finals.RatKing.Spawn;


public class RatKing extends Rat {
    public static int lastSeenEnemyRound = -100;
    public static int prevCheeseAmountExcludingRatCost = 2500;
    Message[] messages;

    public static int ratKingIdx;
    public static int turnsSinceLastCat = 100;
    public RatKing(RobotController robot) throws GameActionException {
        super(robot);
        if (rc.getRoundNum() == 1) {
            Global.init();            
            Global.writeToSpawn(rc.getLocation().x, rc.getLocation().y);
        }
        Gain.init((int) ((Rat.H + Rat.W) / 8));

        KingManager.init(robot);
        ratKingIdx = KingManager.spawnAndTakeGlobalIndex();
        Global.editRatKingLoc(ratKingIdx, rc.getLocation());
        MapData.init();
        VisionManager.init(rc);

        // ratKingIdx = Global.addRatKing(rc.getLocation().x, rc.getLocation().y);
        this.state = RatState.SPAWN;
        
    }

    public void start() throws GameActionException {
        super.start();
        VisionManager.update();
        MapData.update(VisionManager.mapInfos);
        Global.editRatKingLoc(ratKingIdx, rc.getLocation());
    }

    public void turn() throws GameActionException {
        // Rat.rc.setIndicatorString(MapData.symmetry + "");
        // debug.printGlobalArray();;
        // pulse the heart and kill dead rat kings from global array
        KingManager.manageHearts(ratKingIdx);

        Global.writeAlarm(0);
        Global.writeGatherCheeseScore(KingManager.calculateGatherCheeseScore());
        Gain.add(rc.getAllCheese() - prevCheeseAmountExcludingRatCost);

        KingManager.emergencyAction();

        KingManager.runKingSpawn();
        
        if (VisionManager.cats.length > 0)
            turnsSinceLastCat = 0;
        else
            turnsSinceLastCat++;

        if (VisionManager.cats.length > 0 || turnsSinceLastCat < Constants.ROUNDS_AFTER_CAT) {
            Escape.fleeCat();
            if (VisionManager.closestCat != null && Global.getLivingKings() == 1)
                Escape.blockEnemyWithDirt(VisionManager.closestCat.getLocation());
        }

        if (Spawn.check()) {
            Spawn.defaultSpawn();
        }

        Escape.unClog();
        CheeseMove.run();
        CheeseMove.stutterMove();

        if (VisionManager.closestCheese != null && rc.canPickUpCheese(VisionManager.closestCheese.getMapLocation()))
            rc.pickUpCheese(VisionManager.closestCheese.getMapLocation());

        prevCheeseAmountExcludingRatCost = rc.getAllCheese();

        Escape.removeSurroundingDirt();

        // Debug.printMapLocArray(Global.readKingLocations());
    }

    public void end() throws GameActionException {
        messages = rc.readSqueaks(rc.getRoundNum() - 1);
        int amountToRead = Math.min(messages.length, 3);
        for (int i = 0; i < amountToRead; i++) {
            Comms.ratKingParse(messages[i].getBytes());
        }
    }
}
