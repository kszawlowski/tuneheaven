package com.wolfrasoft.tuneheaven.stats.domain;

public enum AgeGroup {
    AGE_14_OR_LESS(0,14),
    AGE_15_19(15, 19),
    AGE_20_26(20, 26),
    AGE_27_35(27, 35),
    AGE_36_46(36, 46),
    AGE_47_59(47, 59),
    AGE_60_70(60, 70),
    AGE_70_OR_MORE(70, Integer.MAX_VALUE);

    public final int min;
    public final int max;

    private AgeGroup(int min, int max){
        this.min = min;
        this.max = max;
    }
}
