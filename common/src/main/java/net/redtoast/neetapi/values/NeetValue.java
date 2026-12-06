package net.redtoast.neetapi.values;

import net.redtoast.neet.simulation.language.LanguageGeneric;
import net.redtoast.neetapi.values.types.NeetType;
import org.jetbrains.annotations.Nullable;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public interface NeetValue {
    AtomicReference<LanguageGeneric> taggedLanguage = new AtomicReference<>();

    NeetType getType();
    Object getValue();

    @Nullable
    Integer toInt();
    @Nullable
    Double toDouble();
    @Nullable
    Float toFloat();
    @Nullable
    Boolean toBoolean();
    @Nullable
    String toStringValue();
    @Nullable
    byte[] toBytes();
    @Nullable
    NeetList toList();
    @Nullable
    NeetTuple toTuple();
    @Nullable
    NeetTable toTable();
    @Nullable
    NeetException toException();
    @Nullable
    NeetFunction toFunction();

    static NeetValue of(Object obj) {
        if (obj == null) return NeetNull.INSTANCE;
        if (obj instanceof NeetValue value) return value;
        if (obj instanceof Integer value) return new NeetInteger(value);
        if (obj instanceof Short value) return new NeetInteger(value);
        if (obj instanceof Long value) return new NeetInteger(Math.toIntExact(value));
        if (obj instanceof Double value) return new NeetDouble(value);
        if (obj instanceof Float value) return new NeetFloat(value);
        if (obj instanceof Boolean value) return of((boolean) value);
        if (obj instanceof String value) return of(value);
        if (obj instanceof StringBuilder value) return of(value);
        if (obj instanceof byte[] value) return of(value);
        if (obj instanceof ByteBuffer value) return of(value);
        if (obj instanceof List<?> value) return new NeetList((List<Object>) value);
        if (obj instanceof Object[] value) return of(value);
        if (obj instanceof Map<?, ?> value) return new NeetTable((Map<Object, Object>) value);
        return NeetInvalid.INSTANCE;
    }

    default boolean isNull() {return getType()==NeetType.NULL;}
    default boolean isInvalid() {return getType()==NeetType.INVALID;}
    default LanguageGeneric getTaggedLanguage() {return taggedLanguage.get();}
    default void tagLanguage(LanguageGeneric language) {taggedLanguage.set(language);}

    static NeetInteger of(int value) {return new NeetInteger(value);}
    static NeetInteger of(short value) {return new NeetInteger(value);}
    static NeetInteger of(long value) {return new NeetInteger((int) value);}
    static NeetDouble of(double value) {return new NeetDouble(value);}
    static NeetFloat of(float value) {return new NeetFloat(value);}
    static NeetBoolean of(boolean value) {return value ? NeetBoolean.TRUE : NeetBoolean.FALSE;}
    static NeetString of(String value) {return new NeetString(value);}
    static NeetString of(StringBuilder value) {return new NeetString(value.toString());}
    static NeetBytes of(byte[] value) {return new NeetBytes(value);}
    static NeetBytes of(ByteBuffer value) {return new NeetBytes(value.array());}
    static NeetList of(List<Object> list) {return new NeetList(list);}
    static NeetList of(Object[] array) {return new NeetList(array);}
    static NeetTable of(Map<Object, Object> map) {return new NeetTable(map);}

    static NeetTuple tuple(Object... args) {return new NeetTuple(args);}
    static NeetException error(String message) {return new NeetException(message);}
    static void Throw(String message) {throw new NeetException(message);}

    static NeetBoolean TRUE() {return NeetBoolean.TRUE;}
    static NeetBoolean FALSE() {return NeetBoolean.FALSE;}
    static NeetNull NULL() {return NeetNull.INSTANCE;}
    static NeetInvalid INVALID() {return NeetInvalid.INSTANCE;}
}
