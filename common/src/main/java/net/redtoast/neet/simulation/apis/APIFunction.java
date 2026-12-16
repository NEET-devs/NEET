package net.redtoast.neet.simulation.apis;

import net.redtoast.neetapi.values.NeetFunction;

public abstract class APIFunction extends NeetFunction {
    private final Parameters parameterRules;
    private String name;

    public APIFunction(Parameters parameterRules) {
        this.parameterRules = parameterRules;
    }
    public APIFunction(String name){
        this.name = name;
        this.parameterRules = Parameters.empty();
    }
    public APIFunction(Parameters parameterRules, String name){
        this.parameterRules = parameterRules;
        this.name = name;
    }

    public Parameters getParameterRules() {
        return parameterRules;
    }
    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }
}
