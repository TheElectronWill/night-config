package com.electronwill.nightconfig.toml;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.LinkedHashMap;

import org.junit.jupiter.api.Test;

import com.electronwill.nightconfig.core.io.IndentStyle;

public class MultilineStringWriterTest {

	@Test
	public void quotesAtTheEndOfALine() {
		var config = TomlFormat.newConfig(LinkedHashMap::new);
		config.set("multiline", "a\"\"\"\nb\"\"\"\"\nc");
		var writer = new TomlWriter();
		writer.setIndent(IndentStyle.NONE);
		var result = writer.writeToString(config);
		var expected = String.join(System.lineSeparator(),
			"multiline = \"\"\"",
			"a\\\"\"\"",
			"b\\\"\\\"\"\"",
			"c\"\"\"",
			""
		);
		assertEquals(expected, result);

		var reparsed = TomlFormat.instance().createParser().parse(result);
		assertEquals(config, reparsed);
	}
}