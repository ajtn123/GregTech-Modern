package com.gregtechceu.gtceu.gametest.framework;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Whether the structure templates of a {@link GameTestHolder} class's tests are prefixed with the class's name, as
 * {@code <class>.<template>}. It replaces NeoForge's annotation of the same name, which 26.1 removed.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.TYPE, ElementType.METHOD })
public @interface PrefixGameTestTemplate {

    boolean value() default true;
}
