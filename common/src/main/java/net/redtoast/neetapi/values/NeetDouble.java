package net.redtoast.neetapi.values;

import net.redtoast.neetapi.values.types.NeetType;

public class NeetDouble implements NeetNumber {
    private final double value;

    public NeetDouble(double value) {
        this.value = value;
    }

    @Override
    public NeetType getType() {
        return NeetType.DOUBLE;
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
        return value;
    }

    @Override
    public Float toFloat() {
        return (float) value;
    }

    @Override
    public boolean equals(Object object) {
        return object == (Double) value;
    }
}
