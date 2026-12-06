package net.redtoast.neetapi.values;

import net.redtoast.neetapi.values.types.NeetType;
import org.jetbrains.annotations.Nullable;

public class NeetException extends RuntimeException implements NeetValue{
    public NeetException(String message) {
        super(message);
    }

    public void Throw(){
        throw this;
    }

    @Override
    public NeetType getType() {
        return NeetType.EXCEPTION;
    }

    @Override
    public Object getValue() {
        return this;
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
        return getMessage();
    }

    @Override
    public @Nullable byte[] toBytes() {
        return getMessage().getBytes();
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
        return this;
    }

    @Override
    public NeetFunction toFunction() {
        return null;
    }
}
