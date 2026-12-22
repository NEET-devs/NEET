package net.redtoast.neet.simulation.reflection;

import net.redtoast.neetapi.annotations.NeetNullable;
import net.redtoast.neetapi.annotations.RangeFilter;
import net.redtoast.neetapi.values.types.NeetTypeFilter;

import java.lang.annotation.Annotation;
import java.util.LinkedList;

import static net.redtoast.neet.simulation.reflection.NeetParameters.configureList;
import static net.redtoast.neet.simulation.reflection.NeetParameters.inferType;

public class ParameterBuilder {
    public static final NeetNullable NEETNULLABLE = new NeetNullable(){
        @Override
        public Class<? extends Annotation> annotationType() {return NeetNullable.class;}
    };

    public static RangeFilter RANGEFILTER(int min, int max) {
        return new RangeFilter(){
            @Override
            public int min() {
                return min;
            }

            @Override
            public int max() {
                return max;
            }

            @Override
            public Class<? extends Annotation> annotationType() {return RangeFilter.class;}
        };
    }

    private final LinkedList<NeetParameters.ParameterType> types = new LinkedList<>();
    private final LinkedList<Class<?>> classes = new LinkedList<>();
    private boolean appendable = true;
    private boolean varargs = false;
    private boolean includeRuntime = false;

    public ParameterBuilder(){}

    public ParameterBuilder(Class<?> type, Annotation... annotations){
        argument(type, annotations);
    }

    public ParameterBuilder argument(Class<?> type, Annotation... annotations) {
        if (!appendable) throw new IllegalStateException("Cant append new arguments to finalized builder");
        types.add(configureList(inferType(type, false, 0, annotations), false));
        classes.add(type);
        return this;
    }

    public ParameterBuilder varargs(Class<?> type, Annotation... annotations) {
        if (!appendable) throw new IllegalStateException("Cant append new arguments to finalized builder");
        NeetParameters.ParameterType parameterType = configureList(inferType(type, true, 0, annotations), true);
        if (parameterType.depth()<=0) throw new IllegalArgumentException("Type isn't interpretable as a list or array");
        types.add(parameterType);
        classes.add(type);
        varargs = true;
        appendable = false;
        return this;
    }

    public ParameterBuilder provideRuntime() {
        includeRuntime = true;
        return this;
    }

    public NeetParameters build() {
        appendable = false;
        return new NeetParameters(types.toArray(new NeetParameters.ParameterType[0]), classes.toArray(new Class[0]), new Class[classes.size()], varargs, includeRuntime ? Runtime.class : null);
    }

    public static NeetParameters make(Class<?>... casts) {
        NeetParameters.ParameterType[] parameterTypes = new NeetParameters.ParameterType[casts.length];
        boolean varargs = false;
        for (int i = 0; i < casts.length; i++) {
            try{
                parameterTypes[i] = configureList(inferType(casts[i], i == casts.length-1, 0, new Annotation[0]), false);
                if (i == casts.length-1) varargs = parameterTypes[i].type()== NeetTypeFilter.TUPLE;
            } catch (IllegalStateException ignored){
                throw new IllegalArgumentException("Failed to recognize parameterErrors type "+casts[i].toString()+" at parameterErrors #"+i);
            }
        }
        return new NeetParameters(parameterTypes, casts, new Class[casts.length], varargs, null);
    }
}
