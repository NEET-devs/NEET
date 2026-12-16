package net.redtoast.neetapi.parameterErrors;

import net.redtoast.neet.simulation.apis.NeetParameters;

public class MissingArgumentError extends ParameterException {
    private final NeetParameters.ParameterType type;

    public MissingArgumentError(int position, NeetParameters.ParameterType type) {
        super(position);
        this.type = type;
    }

    public NeetParameters.ParameterType getType() {
        return type;
    }
}