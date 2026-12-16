package net.redtoast.neetapi.values;

import net.redtoast.neet.simulation.language.LanguageGeneric;
import net.redtoast.neetapi.values.types.NeetType;
import net.redtoast.neetapi.values.types.NeetTypeFilter;
import org.jetbrains.annotations.Nullable;

import java.lang.annotation.Annotation;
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

    default NeetValue castTo(NeetType neetType, Annotation[] annotations){
        if (taggedLanguage.get()==null) {
            switch (neetType) {
                case INT -> {
                    return new NeetInteger(toInt());
                }
                case DOUBLE -> {
                    return new NeetDouble(toDouble());
                }
                case FLOAT -> {
                    return new NeetFloat(toFloat());
                }
                case BOOLEAN -> {
                    return NeetValue.of((boolean) toBoolean());
                }
                case STRING -> {
                    return new NeetString(toStringValue());
                }
                case NULL -> {
                    return NULL();
                }
                case EXCEPTION -> {
                    return toException();
                }
                case FUNCTION -> {
                    return toFunction();
                }
                case TABLE -> {
                    return toTable();
                }
                case LIST -> {
                    return toList();
                }
                case TUPLE -> {
                    return toTuple();
                }
                case BYTES -> {
                    return new NeetBytes(toBytes());
                }
                default -> {
                    return INVALID();
                }
            }
        }else{
            return taggedLanguage.get().castValue(this, neetType, annotations);
        }
    }

    default boolean canCast(NeetTypeFilter type, Annotation[] annotations){
        if (taggedLanguage.get() != null) {
            return taggedLanguage.get().canCast(this, type, annotations);
        }else{
            NeetType thisType = getType();
            if (thisType ==NeetType.INT && (type==NeetTypeFilter.DOUBLE || type==NeetTypeFilter.FLOAT)) return true;
            if (thisType ==NeetType.DOUBLE && (type==NeetTypeFilter.INT || type==NeetTypeFilter.FLOAT)) return true;
            if (thisType ==NeetType.FLOAT && (type==NeetTypeFilter.INT || type==NeetTypeFilter.DOUBLE)) return true;
            if (type==NeetTypeFilter.ANY) return true;
            if (type==NeetTypeFilter.PRIMITIVE){
                switch (thisType){
                    case NULL, FLOAT, INT, DOUBLE, STRING, BYTES, BOOLEAN: return true;
                }
            }
            if (type==NeetTypeFilter.NUMBER && thisType ==NeetType.INT) return true;
            if (type==NeetTypeFilter.NUMBER && thisType ==NeetType.DOUBLE) return true;
            if (type == NeetTypeFilter.NUMBER && thisType == NeetType.FLOAT) return true;
            return type.toType()== thisType;
        }
    }
}
