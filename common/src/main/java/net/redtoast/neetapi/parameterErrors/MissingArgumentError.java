package net.redtoast.neetapi.parameterErrors;

import net.redtoast.neet.simulation.apis.Parameters;

public class MissingArgumentError extends ParameterException {
    private final Parameters.ParameterType type;

    public MissingArgumentError(int position, Parameters.ParameterType type) {
        super(position);
        this.type = type;
    }

    public Parameters.ParameterType getType() {
        return type;
    }
}