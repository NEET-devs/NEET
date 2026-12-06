package net.redtoast.neetapi.values;

import net.redtoast.neetapi.values.types.NeetType;

public class NeetFloat implements NeetNumber{
    private final float value;

    public NeetFloat(float value) {
        this.value = value;
    }

    @Override
    public NeetType getType() {
        return NeetType.FLOAT;
    }

    @Override
    public Object getValue() {
        return value;
    }

    @Override
    public Integer toInt() {
        return (int) value;
    }

    @Override
    public Double toDouble() {
        return (double) value;
    }

    @Override
    public Float toFloat() {
        return value;
    }

    @Override
    public boolean equals(Object object) {
        return object == (Float) value;
    }
}
