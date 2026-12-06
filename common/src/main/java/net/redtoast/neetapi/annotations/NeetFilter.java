package net.redtoast.neetapi.annotations;

import net.redtoast.neetapi.values.types.NeetTypeFilter;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.PARAMETER})
public @interface NeetFilter {
    NeetTypeFilter value();
}
