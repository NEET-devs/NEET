package net.redtoast.neetapi.values;

import net.redtoast.neetapi.values.types.NeetType;
import org.jetbrains.annotations.Nullable;

public class NeetInvalid implements NeetValue {
    public static final NeetInvalid INSTANCE = new NeetInvalid();

    private NeetInvalid(){}

    @Override
    public NeetType getType() {
        return NeetType.INVALID;
    }

    @Override
    public Object getValue() {
        throw new IllegalStateException("Value invalid");
    }

    @Override
    public Integer toInt() {
        throw new IllegalStateException("Value invalid");
    }

    @Override
    public Double toDouble() {
        throw new IllegalStateException("Value invalid");
    }

    @Override
    public Float toFloat() {
        throw new IllegalStateException("Value invalid");
    }

    @Override
    public Boolean toBoolean() {
        throw new IllegalStateException("Value invalid");
    }

    @Override
    public @Nullable String toStringValue() {
        throw new IllegalStateException("Value invalid");
    }

    @Override
    public @Nullable byte[] toBytes() {
        throw new IllegalStateException("Value invalid");
    }

    @Override
    public NeetList toList() {
        throw new IllegalStateException("Value invalid");
    }

    @Override
    public NeetTuple toTuple() {
        throw new IllegalStateException("Value invalid");
    }

    @Override
    public NeetTable toTable() {
        throw new IllegalStateException("Value invalid");
    }

    @Override
    public NeetException toException() {
        throw new IllegalStateException("Value invalid");
    }

    @Override
    public NeetFunction toFunction() {
        throw new IllegalStateException("Value invalid");
    }

    @Override
    public boolean equals(Object object) {
        throw new IllegalStateException("Value invalid");
    }
}
