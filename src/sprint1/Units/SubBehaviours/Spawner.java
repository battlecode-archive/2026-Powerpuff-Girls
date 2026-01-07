package sprint1.Units.SubBehaviours;

import battlecode.common.*;

public class Spawner extends SubBehaviour{
    public Spawner(RobotController robot) {
        super(robot);
    }
    @Override
    public void turn() {
        MapLocation mp = rc.getLocation().translate(0, 2);
        
        if (rc.canBuildRat(mp)) {
            try {
                rc.buildRat(mp);
            } catch (GameActionException e) {
                
            }
        }
    }
    
}
