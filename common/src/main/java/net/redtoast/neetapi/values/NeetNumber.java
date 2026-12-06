package net.redtoast.neetapi.values;

public interface NeetNumber extends NeetValue{
    @Override
    default Boolean toBoolean() {
        return null;
    }

    @Override
    default String toStringValue() {
        return null;
    }

    @Override
    default byte[] toBytes() {
        return null;
    }

    @Override
    default NeetList toList() {
        return null;
    }

    @Override
    default NeetTuple toTuple() {
        return null;
    }

    @Override
    default NeetTable toTable() {
        return null;
    }

    @Override
    default NeetException toException() {
        return null;
    }

    @Override
    default NeetFunction toFunction() {
        return null;
    }
}
