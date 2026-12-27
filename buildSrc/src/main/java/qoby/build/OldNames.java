package qoby.build;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.commons.Remapper;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.zip.ZipFile;

/**
 * The names of Minecraft 1.7.10: what Mojang shipped, what Forge calls members while the game runs
 * (func_123_a, field_123_a), and readable ones to compile against. Classes have only the first and last.
 */
final class OldNames {
	private final Map<String, String> classes = new HashMap<>();
	/** Shipped "owner.name" and "owner.name(descriptor)" to readable. */
	private final Map<String, String> shippedToReadable = new HashMap<>();
	/** The same, readable to Forge's. */
	private final Map<String, String> readableToForge = new HashMap<>();
	private final Map<String, List<String>> parents = new HashMap<>();

	/**
	 * @param srgZip has joined.srg, shipped names to Forge's
	 * @param namesZip has fields.csv and methods.csv, Forge's names to readable
	 */
	OldNames(File srgZip, File namesZip) throws IOException {
		Map<String, String> readable = new HashMap<>();
		Consumer<String> name = line -> {
			String[] cells = line.split(",");
			readable.put(cells[0], cells[1]);
		};
		lines(namesZip, "fields.csv", name);
		lines(namesZip, "methods.csv", name);
		lines(srgZip, "joined.srg", line -> {
			String[] words = line.split(" ");
			switch (words[0]) {
				case "CL:":
					classes.put(words[1], words[2]);
					break;
				case "FD:":
					member(readable, words[1], "", words[2], "");
					break;
				case "MD:":
					member(readable, words[1], words[2], words[3], words[4]);
					break;
				default:
			}
		});
	}

	private void member(Map<String, String> readable, String shipped, String shippedType, String forge, String forgeType) {
		int slash = shipped.lastIndexOf('/');
		int forgeSlash = forge.lastIndexOf('/');
		String forgeName = forge.substring(forgeSlash + 1);
		String readableName = readable.getOrDefault(forgeName, forgeName);
		shippedToReadable.put(shipped.substring(0, slash) + '.' + shipped.substring(slash + 1) + shippedType, readableName);
		readableToForge.put(forge.substring(0, forgeSlash) + '.' + readableName + forgeType, forgeName);
	}

	private static void lines(File zip, String entry, Consumer<String> action) throws IOException {
		try (ZipFile file = new ZipFile(zip); InputStream in = file.getInputStream(file.getEntry(entry));
				BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				action.accept(line);
			}
		}
	}

	/** Has to see a class before anything that may mention members it inherits. */
	void learn(ClassReader type) {
		List<String> above = new ArrayList<>();
		if (type.getSuperName() != null) {
			above.add(type.getSuperName());
		}
		Collections.addAll(above, type.getInterfaces());
		parents.put(type.getClassName(), above);
	}

	Remapper shippedToReadable() {
		return remapper(classes, shippedToReadable);
	}

	Remapper readableToForge() {
		return remapper(Collections.emptyMap(), readableToForge);
	}

	private Remapper remapper(Map<String, String> types, Map<String, String> members) {
		return new Remapper(Opcodes.ASM9) {
			@Override
			public String map(String name) {
				return types.getOrDefault(name, name);
			}

			@Override
			public String mapFieldName(String owner, String name, String descriptor) {
				return find(members, owner, name, name);
			}

			@Override
			public String mapMethodName(String owner, String name, String descriptor) {
				return find(members, owner, name + descriptor, name);
			}
		};
	}

	private String find(Map<String, String> members, String owner, String member, String otherwise) {
		String found = members.get(owner + '.' + member);
		if (found != null) {
			return found;
		}
		for (String parent : parents.getOrDefault(owner, Collections.emptyList())) {
			found = find(members, parent, member, null);
			if (found != null) {
				return found;
			}
		}
		return otherwise;
	}
}
