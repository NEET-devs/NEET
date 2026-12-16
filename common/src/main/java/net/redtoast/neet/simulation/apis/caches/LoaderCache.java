package net.redtoast.neet.simulation.apis.caches;

import java.util.Collection;

public record LoaderCache(
    Collection<StaticFunctionCache> functions,
    Collection<PackedFunctionCache> packedFunctions
) {

}
