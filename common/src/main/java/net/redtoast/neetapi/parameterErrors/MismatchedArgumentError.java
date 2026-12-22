package net.redtoast.neetapi.parameterErrors;

import net.redtoast.neet.simulation.reflection.NeetParameters;
import net.redtoast.neetapi.values.types.NeetType;

public class MismatchedArgumentError extends ParameterException {
    private final NeetType user;
    private final NeetParameters.ParameterType type;

    public MismatchedArgumentError(int position, NeetType user, NeetParameters.ParameterType type) {
        super(position);
        this.user = user;
        this.type = type;
    }

    public NeetType getUser() {
        return user;
    }

    public NeetParameters.ParameterType getType() {
        return type;
    }
}