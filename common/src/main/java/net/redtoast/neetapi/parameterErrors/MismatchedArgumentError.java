package net.redtoast.neetapi.parameterErrors;

import net.redtoast.neet.simulation.apis.Parameters;
import net.redtoast.neetapi.values.types.NeetType;

public class MismatchedArgumentError extends ParameterException {
    private final NeetType user;
    private final Parameters.ParameterType type;

    public MismatchedArgumentError(int position, NeetType user, Parameters.ParameterType type) {
        super(position);
        this.user = user;
        this.type = type;
    }

    public NeetType getUser() {
        return user;
    }

    public Parameters.ParameterType getType() {
        return type;
    }
}