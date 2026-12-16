package net.redtoast.neet.simulation.language;

import net.redtoast.neet.simulation.computer.Computer;
import net.redtoast.neet.simulation.computer.ComputerConfig;
import net.redtoast.neetapi.parameterErrors.ParameterException;
import net.redtoast.neetapi.values.NeetValue;
import net.redtoast.neetapi.values.types.NeetType;
import net.redtoast.neetapi.values.types.NeetTypeFilter;

import java.lang.annotation.Annotation;

public interface LanguageGeneric {
    String getName();

    LangThread createThread(String script, Computer computer, ComputerConfig specifications);

    boolean canCast(NeetValue value, NeetTypeFilter castTo, Annotation[] annotations);

    NeetValue castValue(NeetValue value, NeetType castTo, Annotation[] annotations);

    String generateError(ParameterException rule);

    Boolean testLoaded();
    String[] getNatives();
    String getBiosFile();
}