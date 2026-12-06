package net.redtoast.neetapi.values.types;

public enum NeetType {
    INT(true, true),
    DOUBLE(true, true),
    FLOAT(true, true),
    BOOLEAN(false, true),
    STRING(false, true),
    NULL(false, false),
    EXCEPTION(false, false),
    FUNCTION(false, false),
    TABLE(false, false),
    LIST(false, false),
    TUPLE(false, false),
    BYTES(false, true),
    INVALID(false, false);

    private final boolean isNumber;
    private final boolean isPrimitive;

    NeetType(boolean isNumber, boolean isPrimitive) {
        this.isNumber = isNumber;
        this.isPrimitive = isPrimitive;
    }

    public boolean isNumber() {
        return isNumber;
    }

    public boolean isPrimitive() {
        return isPrimitive;
    }

    public NeetTypeFilter toFilter() {
        return NeetTypeFilter.fromType(this);
    }

    @Override
    public String toString() {
        return super.toString().toLowerCase();
    }
}