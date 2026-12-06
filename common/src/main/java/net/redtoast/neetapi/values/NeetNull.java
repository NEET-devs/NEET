package net.redtoast.neetapi.values;

import net.redtoast.neetapi.values.types.NeetType;
import org.jetbrains.annotations.Nullable;

public class NeetNull implements NeetValue {
    public static final NeetNull INSTANCE = new NeetNull();

    private NeetNull(){}

    @Override
    public NeetType getType() {
        return NeetType.NULL;
    }

    @Override
    public Object getValue() {
        return null;
    }

    @Override
    public Integer toInt() {
        return null;
    }

    @Override
    public Double toDouble() {
        return null;
    }

    @Override
    public Float toFloat() {
        return null;
    }

    @Override
    public Boolean toBoolean() {
        return null;
    }

    @Override
    public @Nullable String toStringValue() {
        return null;
    }

    @Override
    public @Nullable byte[] toBytes() {
        return null;
    }

    @Override
    public NeetList toList() {
        return null;
    }

    @Override
    public NeetTuple toTuple() {
        return null;
    }

    @Override
    public NeetTable toTable() {
        return null;
    }

    @Override
    public NeetException toException() {
        return null;
    }

    @Override
    public NeetFunction toFunction() {
        return null;
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof NeetNull;
    }
}
