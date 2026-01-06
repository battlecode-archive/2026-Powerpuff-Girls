package sprint1.Units;
import sprint1.Creature;

import battlecode.common.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import java.util.EnumMap;
import java.util.List;
import java.util.PriorityQueue;
import java.util.stream.Stream;

public class Rat_King extends Creature {
    public Rat_King(RobotController robot) throws GameActionException {
        super(robot);
    }
    @Override
    public void turn() throws GameActionException {
        if (rc.canMove(Direction.EAST)) {
            rc.move(Direction.EAST);
        } else if (rc.canMove(Direction.WEST)) {
            rc.move(Direction.WEST);
        }

        MapLocation mp = rc.getLocation().translate(0, 2);
        
        if (rc.canBuildRat(mp)) {
            rc.buildRat(mp);
        }
        // System.out.println(rc.canBuildRat(mp));
        // System.out.println(rc.getGlobalCheese());
        //System.out.println("Spawned a Rat");
    }
}