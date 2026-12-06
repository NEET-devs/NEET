package net.redtoast.neetapi.values;

import net.redtoast.neetapi.values.types.NeetType;

import java.util.Hashtable;
import java.util.Map;

public class NeetTable extends Hashtable<NeetValue, NeetValue> implements NeetValue {
    public NeetTable(Map<Object, Object> map) {
        super(map.size());
        map.forEach((key, value) -> {
            super.put(NeetValue.of(key), NeetValue.of(value));
        });
    }

    public NeetTable() {
        super();
    }

    public NeetValue put(String key, Object value) {
        return super.put(new NeetString(key), NeetValue.of(value));
    }

    public NeetValue put(String key, NeetValue value) {
        return super.put(new NeetString(key), value);
    }

    @Override
    public NeetType getType() {
        return NeetType.TABLE;
    }

    @Override
    public Object getValue() {
        return Map.copyOf(this);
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
    public String toStringValue() {
        return null;
    }

    @Override
    public byte[] toBytes() {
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
        return this;
    }

    @Override
    public NeetException toException() {
        return null;
    }

    @Override
    public NeetFunction toFunction() {
        return null;
    }
}
