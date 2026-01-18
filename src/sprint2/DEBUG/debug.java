package sprint2.DEBUG;

import java.util.Arrays;

import battlecode.common.*;
import sprint2.Managers.Global;
import sprint2.Rat;

public class debug {
    public static void printGlobalArray() throws GameActionException {
        System.out.print("GLOBAL ARRAY: ");
        for (int i = 0; i < Global.globalArray.length; i ++) {
            System.out.print(i + ": [" + Rat.rc.readSharedArray(i) + "] ");
        }
        System.out.println("");
    }
}
