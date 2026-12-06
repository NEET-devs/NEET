package net.redtoast.neetapi.values;

import net.redtoast.neetapi.values.types.NeetType;
import org.jetbrains.annotations.Nullable;

public class NeetBoolean implements NeetValue {
    public static final NeetBoolean TRUE = new NeetBoolean(true);
    public static final NeetBoolean FALSE = new NeetBoolean(false);

    private final boolean value;

    private NeetBoolean(boolean value) {
        this.value = value;
    }

    @Override
    public NeetType getType() {
        return NeetType.BOOLEAN;
    }

    @Override
    public Boolean getValue() {
        return value;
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
        return value;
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

    public NeetBoolean getInverse() {
        return value ? FALSE : TRUE;
    }

    @Override
    public boolean equals(Object object) {
        if (object instanceof NeetBoolean bool) return bool.value == value;
        if (object instanceof Boolean bool) return bool == value;
        return false;
    }
}
