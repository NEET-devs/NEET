package net.redtoast.neetapi.values;

import net.redtoast.neetapi.values.types.NeetType;

import java.util.List;

public class NeetList extends NeetSet{
    public NeetList(List<Object> list) {
        super(list);
    }

    public NeetList(Object... array) {
        super(array);
    }

    protected NeetList(NeetTuple list) {
        super(list);
    }

    @Override
    public NeetList toList() {
        return this;
    }

    @Override
    public NeetTuple toTuple() {
        return new NeetTuple(this);
    }

    @Override
    public NeetType getType() {
        return NeetType.LIST;
    }
}
