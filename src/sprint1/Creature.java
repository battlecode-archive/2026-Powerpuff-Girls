package sprint1;

import battlecode.common.*;
import sprint1.Units.States.State;

import java.util.Random;

abstract public class Creature {
    public RobotController rc;
    public State state;
    public Creature(RobotController robot) throws GameActionException {
        rc = robot;
        state =  null;
    }
    abstract public void initializeState();
    public void startState() throws GameActionException {
        while (true) {
            state.turn();
            Clock.yield();
        }
    }
    public void run() {
        initializeState();
        try {
            startState();
        } catch (GameActionException e) {

        }
    }
}