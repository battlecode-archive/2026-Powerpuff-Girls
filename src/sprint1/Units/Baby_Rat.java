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

public class Baby_Rat extends Creature {
    public Baby_Rat(RobotController robot) throws GameActionException {
        super(robot);
    }
    @Override
    public void turn() throws GameActionException {
        // Try to move forward one step.
        if (rc.canMoveForward()) {
            rc.moveForward();
        } else {
            // If we can't move forward, try to turn a random direction.
            int randomDirection = rng.nextInt(8);
            
            if (rc.canTurn()) {
                rc.turn(directions[randomDirection]);
            }
        }
    }
}