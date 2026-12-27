package qoby.build;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.CacheableTask;
import org.gradle.api.tasks.Classpath;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * What Loom does for later versions, for Forge 1.7.10, which it does not know. Either gives the game
 * and Forge readable names to compile against, or turns those in our own classes into the ones Forge runs on.
 */
@CacheableTask
public abstract class RemapOldForge extends DefaultTask {
	@Classpath
	public abstract ConfigurableFileCollection getJars();

	/** Jars with classes that ours extend or use. Only read. */
	@Classpath
	public abstract ConfigurableFileCollection getGame();

	@InputFile
	@PathSensitive(PathSensitivity.NONE)
	public abstract RegularFileProperty getSrg();

	@InputFile
	@PathSensitive(PathSensitivity.NONE)
	public abstract RegularFileProperty getNames();

	/** True for our own classes, false for the game. */
	@Input
	public abstract Property<Boolean> getToForge();

	@OutputFile
	public abstract RegularFileProperty getOutput();

	@TaskAction
	public void remap() throws IOException {
		OldNames names = new OldNames(getSrg().get().getAsFile(), getNames().get().getAsFile());
		for (File jar : getGame()) {
			classes(jar).values().forEach(names::learn);
		}
		Map<String, ClassReader> classes = new LinkedHashMap<>();
		for (File jar : getJars()) {
			classes.putAll(classes(jar));
		}
		classes.values().forEach(names::learn);
		Remapper remapper = getToForge().get() ? names.readableToForge() : names.shippedToReadable();
		File output = getOutput().get().getAsFile();
		Files.createDirectories(output.toPath().getParent());
		try (OutputStream file = Files.newOutputStream(output.toPath()); ZipOutputStream zip = new ZipOutputStream(file)) {
			for (ClassReader type : classes.values()) {
				ClassWriter writer = new ClassWriter(0);
				type.accept(new ClassRemapper(writer, remapper), 0);
				ZipEntry entry = new ZipEntry(remapper.map(type.getClassName()) + ".class");
				entry.setTime(0);
				zip.putNextEntry(entry);
				zip.write(writer.toByteArray());
			}
		}
	}

	private static Map<String, ClassReader> classes(File jar) throws IOException {
		Map<String, ClassReader> classes = new LinkedHashMap<>();
		try (ZipFile zip = new ZipFile(jar)) {
			for (ZipEntry entry : Collections.list(zip.entries())) {
				if (entry.getName().endsWith(".class")) {
					try (InputStream in = zip.getInputStream(entry)) {
						ClassReader type = new ClassReader(in);
						classes.put(type.getClassName(), type);
					}
				}
			}
		}
		return classes;
	}
}
