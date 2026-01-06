package sprint1;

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


abstract public class Creature {
    /** Array containing all the possible movement directions. */
    static final protected Direction[] directions = {
        Direction.NORTH,
        Direction.NORTHEAST,
        Direction.EAST,
        Direction.SOUTHEAST,
        Direction.SOUTH,
        Direction.SOUTHWEST,
        Direction.WEST,
        Direction.NORTHWEST,
    };
    static final protected Random rng = new Random(6147);
    public RobotController rc;
    public Creature(RobotController robot) throws GameActionException {
        rc = robot;
    }
    abstract public void turn() throws GameActionException;
    public void run() {
        while (true) {
            try {
                turn();
            } catch (Exception e) {
                System.out.println("Exception");
            }
        }
    }
}