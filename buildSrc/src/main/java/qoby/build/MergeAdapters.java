package qoby.build;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.MapProperty;
import org.gradle.api.tasks.CacheableTask;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.Opcodes;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;


/**
 * Every adapter uses the same class names, so they cannot share a jar as they are. This moves
 * each one into a package named after its target (adapter.Adapter to adapter.forge_1_8.Adapter)
 * and writes the index the mod reads at startup to pick one.
 */
@CacheableTask
public abstract class MergeAdapters extends DefaultTask {
	private static final int JAVA_8 = 52;
	private static final String BASE = "qoby/compass_hud/";
	private static final String[] MOVED = {BASE + "adapter/", BASE + "mixin/"};

	/** Target id to the jar its project built. */
	@Internal
	public abstract MapProperty<String, File> getJars();

	@InputFiles
	@PathSensitive(PathSensitivity.NAME_ONLY)
	public Collection<File> getJarFiles() {
		return getJars().get().values();
	}

	/** Target id to "loader,loader|first Minecraft version". */
	@Input
	public abstract MapProperty<String, String> getSelectors();

	@OutputDirectory
	public abstract DirectoryProperty getOutput();

	@TaskAction
	public void merge() throws IOException {
		Path out = getOutput().get().getAsFile().toPath();
		getProject().delete(out);
		StringBuilder index = new StringBuilder("# target|loaders|first Minecraft version|mixins\n");
		for (Map.Entry<String, File> jar : new TreeMap<>(getJars().get()).entrySet()) {
			List<String> mixins = merge(jar.getKey(), jar.getValue(), out);
			index.append(jar.getKey()).append('|').append(getSelectors().get().get(jar.getKey()))
					.append('|').append(String.join(",", mixins)).append('\n');
		}
		Files.write(out.resolve("compass_hud.targets"), index.toString().getBytes(StandardCharsets.UTF_8));
	}

	private static List<String> merge(String target, File file, Path out) throws IOException {
		Remapper remapper = new Remapper(Opcodes.ASM9) {
			@Override
			public String map(String name) {
				for (String prefix : MOVED) {
					if (name.startsWith(prefix)) {
						return prefix + target + "/" + name.substring(prefix.length());
					}
				}
				return name;
			}
		};
		List<String> mixins = new ArrayList<>();
		boolean adapter = false;
		try (JarFile jar = new JarFile(file)) {
			Enumeration<JarEntry> entries = jar.entries();
			while (entries.hasMoreElements()) {
				JarEntry entry = entries.nextElement();
				String name = entry.getName();
				if (!name.endsWith(".class")) {
					continue;
				}
				String type = name.substring(0, name.length() - ".class".length());
				String moved = remapper.map(type);
				if (moved.equals(type)) {
					throw new GradleException(target + ": " + type + " is outside the adapter and mixin packages");
				}
				ClassReader reader;
				try (InputStream in = jar.getInputStream(entry)) {
					reader = new ClassReader(in);
				}
				if (reader.readUnsignedShort(6) > JAVA_8) {
					throw new GradleException(target + ": " + type + " is newer than Java 8 and would crash old Forge");
				}
				ClassWriter writer = new ClassWriter(0);
				reader.accept(new ClassRemapper(writer, remapper), 0);
				Path path = out.resolve(moved + ".class");
				Files.createDirectories(path.getParent());
				Files.write(path, writer.toByteArray());
				adapter |= type.equals(BASE + "adapter/Adapter");
				if (type.startsWith(MOVED[1]) && !type.contains("$")) {
					mixins.add(type.substring(MOVED[1].length()).replace('/', '.'));
				}
			}
		}
		if (!adapter) {
			throw new GradleException(target + " has no qoby.compass_hud.adapter.Adapter class");
		}
		mixins.sort(null);
		return mixins;
	}
}
