package net.redtoast.neet.simulation.apis.cache;

import net.redtoast.neet.simulation.apis.Parameters;

import java.lang.reflect.Method;

public record StaticFunctionCache(
        Method method,
        Parameters ruleset,
        String functionName
) {

}
