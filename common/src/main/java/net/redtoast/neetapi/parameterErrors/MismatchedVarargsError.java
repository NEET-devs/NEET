package net.redtoast.neetapi.parameterErrors;

import net.redtoast.neet.simulation.apis.Parameters;
import net.redtoast.neetapi.values.types.NeetType;

public class MismatchedVarargsError extends ParameterException {
    private final NeetType user;
    private final Parameters.ParameterType type;

    public MismatchedVarargsError(int position, NeetType user, Parameters.ParameterType type) {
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
