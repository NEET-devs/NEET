package net.redtoast.neetapi.values.types;

public enum NeetTypeGroup {
    NONE,
    NUMBER,
    PRIMITIVE,
    ANY;

    public NeetTypeFilter toFilter() {
        return NeetTypeFilter.fromGroup(this);
    }
}
