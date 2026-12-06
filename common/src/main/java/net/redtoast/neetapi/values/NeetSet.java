package net.redtoast.neetapi.values;

import java.util.ArrayList;
import java.util.List;

public abstract class NeetSet extends ArrayList<NeetValue> implements NeetValue{
    protected NeetSet(List<Object> list) {
        super(list.size());
        list.forEach((obj) -> super.add(NeetValue.of(obj)));
    }

    protected NeetSet(Object[] array) {
        super(array.length);
        for (Object object : array) super.add(NeetValue.of(object));
    }

    protected NeetSet(NeetSet set) {
        super(set);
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
    public String toStringValue() {
        return null;
    }

    @Override
    public byte[] toBytes() {
        return null;
    }

    @Override
    public Boolean toBoolean() {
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
    public Object getValue() {
        return List.copyOf(this);
    }
}
