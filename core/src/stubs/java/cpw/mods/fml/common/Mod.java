package cpw.mods.fml.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Forge 1.7.10's annotation. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Mod {
	String modid();

	boolean useMetadata() default false;

	String acceptedMinecraftVersions() default "";

	String acceptableRemoteVersions() default "";

	String guiFactory() default "";
}
