package Nike.Micro.Attack;

import Nike.Micro.MicroBabyManager;
import battlecode.common.GameActionException;

public class Decision {
    public static void calculate() throws GameActionException {
        boolean throwSuccess = Throw.cost();
        boolean biteSuccess = Bite.cost();
        boolean carrySuccess = Carry.cost();

        for (int i = 0; i < 9; i++) {
            if (throwSuccess) {
                if (Throw.attack[i] != null) {
                    MicroBabyManager.microInfos[i].atkId = 0;
                    MicroBabyManager.microInfos[i].atkDir = Throw.attack[i];
                }
                if (Throw.kill[i] != null) {
                    MicroBabyManager.microInfos[i].atkId = 0;
                    MicroBabyManager.microInfos[i].atkDir = Throw.kill[i];
                }
                continue;
            }

            if (biteSuccess) {
                if (Bite.kill[i] != null) {
                    MicroBabyManager.microInfos[i].atkId = 1;
                    MicroBabyManager.microInfos[i].atkDir = Bite.kill[i];
                }
                continue;
            }

            if (carrySuccess) {
                if (Carry.attack[i] != null) {
                    MicroBabyManager.microInfos[i].atkId = 2;
                    MicroBabyManager.microInfos[i].atkDir = Carry.attack[i];
                }
                continue;
            }

            // boolean trapSuccess = Trap.cost();
            // if (trapSuccess) {
            //     if (Trap.attack[i] != null) {
            //         MicroBabyManager.microInfos[i].atkId = 3;
            //         MicroBabyManager.microInfos[i].atkDir = Trap.attack[i];
            //     }
            //     continue;
            // }

            // BITES THAT DON'T KILL
            if (Bite.attack[i] != null) {
                    MicroBabyManager.microInfos[i].atkId = 4;
                    MicroBabyManager.microInfos[i].atkDir = Bite.attack[i];
            }
        }
    }
}
