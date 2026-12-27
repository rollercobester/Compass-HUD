package java.lang;

/** Only for compiling. See gradle/toolchains/common.gradle. */
public abstract class Record {
	protected Record() {
	}

	@Override
	public abstract boolean equals(Object other);

	@Override
	public abstract int hashCode();

	@Override
	public abstract String toString();
}
