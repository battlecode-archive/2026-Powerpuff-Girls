package sprint1.Units.States;

import battlecode.common.*;

abstract public class State {
    public RobotController rc;
    public State(RobotController robot) {
        rc = robot;
    }
    // behaviour based on role
    abstract public void turn();
}
