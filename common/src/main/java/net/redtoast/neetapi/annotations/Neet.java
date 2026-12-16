package net.redtoast.neetapi.annotations;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@Inherited
public @interface Neet {
    String nameOverride() default "";
    boolean mainThread() default false;
}