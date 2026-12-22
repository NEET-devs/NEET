package net.redtoast.neet.simulation.reflection;

import net.redtoast.neetapi.values.NeetFunction;

public abstract class APIFunction extends NeetFunction {
    private final NeetParameters parameterRules;
    private String name = null;

    public APIFunction(NeetParameters parameterRules) {
        this.parameterRules = parameterRules;
    }
    public APIFunction(String name){
        this.name = name;
        this.parameterRules = NeetParameters.empty();
    }
    public APIFunction(NeetParameters parameterRules, String name){
        this.parameterRules = parameterRules;
        this.name = name;
    }

    public NeetParameters getParameterRules() {
        return parameterRules;
    }
    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }
}
