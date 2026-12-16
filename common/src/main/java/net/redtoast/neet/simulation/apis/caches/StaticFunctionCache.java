package net.redtoast.neet.simulation.apis.caches;

import net.redtoast.neet.simulation.apis.NeetParameters;

import java.lang.reflect.Method;

public record StaticFunctionCache(
        Method method,
        NeetParameters ruleset,
        String functionName
) {

}
