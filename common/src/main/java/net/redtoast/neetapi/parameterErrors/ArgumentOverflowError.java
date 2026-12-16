package net.redtoast.neetapi.parameterErrors;

import net.redtoast.neetapi.values.types.NeetType;

public class ArgumentOverflowError extends ParameterException {
    private final NeetType user;

    public ArgumentOverflowError(int position, NeetType user) {
        super(position);
        this.user = user;

    }

    public NeetType getUser() {
        return user;
    }
}