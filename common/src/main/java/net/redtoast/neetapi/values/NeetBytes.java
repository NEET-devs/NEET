package net.redtoast.neetapi.values;

import net.redtoast.neetapi.values.types.NeetType;
import org.jetbrains.annotations.Nullable;

public class NeetBytes implements NeetValue {
    private final byte[] value;

    public NeetBytes(byte[] value) {
        this.value = value;
    }

    @Override
    public NeetType getType() {
        return NeetType.STRING;
    }

    @Override
    public Object getValue() {
        return value;
    }

    @Override
    public @Nullable Integer toInt() {
        return null;
    }

    @Override
    public @Nullable Double toDouble() {
        return null;
    }

    @Override
    public @Nullable Float toFloat() {
        return null;
    }

    @Override
    public @Nullable Boolean toBoolean() {
        return null;
    }

    @Override
    public @Nullable String toStringValue() {
        return new String(value);
    }

    @Override
    public @Nullable byte[] toBytes() {
        return value;
    }

    @Override
    public @Nullable NeetList toList() {
        return null;
    }

    @Override
    public @Nullable NeetTuple toTuple() {
        return null;
    }

    @Override
    public @Nullable NeetTable toTable() {
        return null;
    }

    @Override
    public @Nullable NeetException toException() {
        return null;
    }

    @Override
    public @Nullable NeetFunction toFunction() {
        return null;
    }
}
