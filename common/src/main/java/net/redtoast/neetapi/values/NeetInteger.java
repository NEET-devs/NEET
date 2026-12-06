package net.redtoast.neetapi.values;

import net.redtoast.neetapi.values.types.NeetType;

public class NeetInteger implements NeetNumber {
    private final int value;

    public NeetInteger(int value) {
        this.value = value;
    }

    @Override
    public NeetType getType() {
        return NeetType.INT;
    }

    @Override
    public Object getValue() {
        return value;
    }

    @Override
    public Integer toInt() {
        return value;
    }

    @Override
    public Double toDouble() {
        return (double) value;
    }

    @Override
    public Float toFloat() {
        return (float) value;
    }

    @Override
    public boolean equals(Object object) {
        return object == (Integer) value;
    }
}
