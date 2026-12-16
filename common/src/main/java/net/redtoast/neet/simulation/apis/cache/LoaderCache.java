package net.redtoast.neet.simulation.apis.cache;

import java.util.Collection;

public record LoaderCache(
    Collection<StaticFunctionCache> functions,
    Collection<PackedFunctionCache> packedFunctions
) {

}
