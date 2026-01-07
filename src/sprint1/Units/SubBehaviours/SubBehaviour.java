package sprint1.Units.SubBehaviours;

import battlecode.common.*;

abstract public class SubBehaviour {
    public RobotController rc;
    public SubBehaviour(RobotController robot) {
        rc = robot;
    }
    // behaviour based on role
    abstract public void turn();
}
