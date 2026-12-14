package net.redtoast.neetapi.values;

import net.redtoast.neetapi.values.types.NeetType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

public abstract class NeetFunction implements NeetValue {
    @ApiStatus.Internal
    public abstract NeetValue call(NeetValue[] parameters);
    public NeetValue invoke(NeetValue[] parameters){
        return call(parameters);
    }

    @Override
    public NeetType getType() {
        return NeetType.FUNCTION;
    }

    @Override
    public Object getValue() {
        return this;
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
        return null;
    }

    @Override
    public @Nullable byte[] toBytes() {
        return null;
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
        return this;
    }
}
