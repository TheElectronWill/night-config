package com.electronwill.nightconfig.toml;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.electronwill.nightconfig.core.io.ParsingException;
import org.junit.jupiter.api.Test;

public class NestingDepthTest {
	private static String nested(String open, String value, String close, int depth) {
		StringBuilder builder = new StringBuilder("a = ");
		for (int i = 0; i < depth; i++) builder.append(open);
		builder.append(value);
		for (int i = 0; i < depth; i++) builder.append(close);
		return builder.toString();
	}

	@Test
	public void tooDeepNestingIsAParsingException() {
		TomlParser parser = new TomlParser();
		assertThrows(ParsingException.class, () -> parser.parse(nested("[", "", "]", 20000)));
		assertThrows(ParsingException.class, () -> parser.parse(nested("{b = ", "1", "}", 20000)));
		assertThrows(ParsingException.class, () -> parser.parse(nested("[", "", "]", 513)));
		parser.setTomlVersion(TomlVersion.v1_1);
		assertThrows(ParsingException.class, () -> parser.parse(nested("{b = ", "1", "}", 20000)));
	}

	@Test
	public void reasonableNestingStillParses() {
		TomlParser parser = new TomlParser();
		assertDoesNotThrow(() -> parser.parse(nested("[", "", "]", 512)));
		assertDoesNotThrow(() -> parser.parse(nested("{b = ", "1", "}", 512)));
		// the depth is not cumulative between sibling values
		StringBuilder siblings = new StringBuilder();
		for (int i = 0; i < 2000; i++) siblings.append("[],");
		assertDoesNotThrow(() -> parser.parse(nested("[", siblings.toString(), "]", 1)));
	}
}
