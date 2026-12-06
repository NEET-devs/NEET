package net.redtoast.neetapi.values.types;

import org.jetbrains.annotations.Nullable;

public enum NeetTypeFilter {
    INT(true, true),
    DOUBLE(true, true),
    FLOAT(true, true),
    BOOLEAN(false, true),
    STRING(false, true),
    NULL(false, false),
    INVALID(false, false),
    EXCEPTION(false, false),
    FUNCTION(false, false),
    TABLE(false, false),
    LIST(false, false),
    TUPLE(false, false),
    BYTES(false, true),
    PRIMITIVE(false, true),
    NUMBER(true, true),
    ANY(false, false);

    private final boolean isNumber;
    private final boolean isPrimitive;

    NeetTypeFilter(boolean isNumber, boolean isPrimitive) {
        this.isNumber = isNumber;
        this.isPrimitive = isPrimitive;
    }

    public static NeetTypeFilter fromType(NeetType type) {
        return switch (type) {
            case INT -> NeetTypeFilter.INT;
            case DOUBLE -> NeetTypeFilter.DOUBLE;
            case FLOAT -> NeetTypeFilter.FLOAT;
            case BOOLEAN -> NeetTypeFilter.BOOLEAN;
            case STRING -> NeetTypeFilter.STRING;
            case NULL -> NeetTypeFilter.NULL;
            case INVALID -> NeetTypeFilter.INVALID;
            case EXCEPTION -> NeetTypeFilter.EXCEPTION;
            case FUNCTION -> NeetTypeFilter.FUNCTION;
            case TABLE -> NeetTypeFilter.TABLE;
            case LIST -> NeetTypeFilter.LIST;
            case TUPLE -> NeetTypeFilter.TUPLE;
            case BYTES -> NeetTypeFilter.BYTES;
        };
    }

    public static NeetTypeFilter fromGroup(NeetTypeGroup group) {
        return switch(group) {
            case NONE -> NeetTypeFilter.NULL;
            case NUMBER -> NeetTypeFilter.NUMBER;
            case PRIMITIVE -> NeetTypeFilter.PRIMITIVE;
            case ANY -> NeetTypeFilter.ANY;
        };
    }

    public @Nullable NeetType toType() {
        return switch (this) {
            case INT -> NeetType.INT;
            case DOUBLE -> NeetType.DOUBLE;
            case FLOAT -> NeetType.FLOAT;
            case BOOLEAN -> NeetType.BOOLEAN;
            case STRING -> NeetType.STRING;
            case NULL -> NeetType.NULL;
            case INVALID -> NeetType.INVALID;
            case EXCEPTION -> NeetType.EXCEPTION;
            case FUNCTION -> NeetType.FUNCTION;
            case TABLE -> NeetType.TABLE;
            case LIST -> NeetType.LIST;
            case TUPLE -> NeetType.TUPLE;
            case BYTES -> NeetType.BYTES;
            default -> null;
        };
    }

    public @Nullable NeetTypeGroup toGroup() {
        return switch (this) {
            case PRIMITIVE -> NeetTypeGroup.PRIMITIVE;
            case NUMBER -> NeetTypeGroup.NUMBER;
            case ANY -> NeetTypeGroup.ANY;
            default -> null;
        };
    }

    public boolean isNumber() {
        return isNumber;
    }

    public boolean isPrimitive() {
        return isPrimitive;
    }

    @Override
    public String toString() {
        return super.toString().toLowerCase();
    }
}