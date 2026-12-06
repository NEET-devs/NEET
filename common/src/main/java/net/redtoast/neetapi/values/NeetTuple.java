package net.redtoast.neetapi.values;

import net.redtoast.neetapi.values.types.NeetType;

import java.util.List;

public class NeetTuple extends NeetSet{
    public NeetTuple(List<Object> list) {
        super(list);
    }

    public NeetTuple(Object... array) {
        super(array);
    }

    protected NeetTuple(NeetList list) {
        super(list);
    }

    @Override
    public NeetList toList() {
        return new NeetList(this);
    }

    @Override
    public NeetTuple toTuple() {
        return this;
    }

    @Override
    public NeetType getType() {
        return NeetType.TUPLE;
    }
}
