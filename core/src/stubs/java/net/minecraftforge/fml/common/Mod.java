package net.minecraftforge.fml.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Forge 1.8 - 1.12.2's annotation (modid and friends) and Forge 1.13+'s (value) in one. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Mod {
	String value() default "";

	String modid() default "";

	boolean useMetadata() default false;

	boolean clientSideOnly() default false;

	String acceptedMinecraftVersions() default "";

	String acceptableRemoteVersions() default "";

	String guiFactory() default "";
}
