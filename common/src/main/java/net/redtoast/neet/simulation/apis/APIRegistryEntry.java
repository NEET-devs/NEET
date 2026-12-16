package net.redtoast.neet.simulation.apis;

import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neetapi.interfaces.NeetAPI;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface APIRegistryEntry {
    @NotNull
    NeetAPI Create(Computer computer);
    default boolean predicate(Computer computer){return true;}
}