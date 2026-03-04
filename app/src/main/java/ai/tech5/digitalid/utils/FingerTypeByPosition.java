package ai.tech5.digitalid.utils;

public enum FingerTypeByPosition {

    RT(1), RI(2), RM(3), RR(4),RL(5),LT(6), LI(7), LM(8), LR(9),LL(10);
    private int value;

     FingerTypeByPosition(int value) {
        this.value = value;
    }


    public static FingerTypeByPosition getFingerPosition(int value) {
        for (FingerTypeByPosition l : FingerTypeByPosition.values()) {
            if (l.value == value) return l;
        }
        throw new IllegalArgumentException("FingerPosition not found.");
    }


}