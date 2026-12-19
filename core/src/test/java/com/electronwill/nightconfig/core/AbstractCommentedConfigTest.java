package com.electronwill.nightconfig.core;

import com.electronwill.nightconfig.core.concurrent.StampedConfig;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * @author TheElectronWill
 */
class AbstractCommentedConfigTest {

	@Test
	public void testClearComments() {
		CommentedConfig config = CommentedConfig.inMemory();
		config.set("a", "a");
		config.setComment("a", "commentA");

		CommentedConfig sub = CommentedConfig.inMemory();
		sub.set("b", "b");
		sub.setComment("b", "commentB");
		config.set("sub", sub);
		config.setComment("sub", "commentSub");

		assertEquals(config.getComment("a"), "commentA");
		assertEquals(config.getComment("sub.b"), "commentB");
		assertEquals(config.getComment("sub"), "commentSub");
		assertEquals(sub.getComment("b"), "commentB");

		for (CommentedConfig.Entry entry : config.entrySet()) {
			assertNotNull(entry.getComment());
		}

		config.clearComments();

		assertNull(config.getComment("a"));
		assertNull(config.getComment("sub.b"));
		assertNull(config.getComment("sub"));
		assertNull(sub.getComment("b"));

		for (CommentedConfig.Entry entry : config.entrySet()) {
			assertNull(entry.getComment());
			assertNotNull(entry.getValue());
		}
	}

	@Test
	public void testCopyCommentsWithMapCreator() {
		CommentedConfig source = CommentedConfig.inMemory();
		source.set("port", 8080);
		source.setComment("port", "Server port");
		source.setComment("reserved", "For later");

		CommentedConfig copy = CommentedConfig.copy(source, LinkedHashMap::new);
		assertEquals("Server port", copy.getComment("port"));
		assertEquals("For later", copy.getComment("reserved"));
		copy.setComment("port", "New port");
		assertEquals("Server port", source.getComment("port"));
	}

	@Test
	public void testCopyCommentsThroughConfigView() {
		CommentedConfig source = CommentedConfig.inMemory();
		source.set("port", 8080);
		source.setComment("port", "Server port");
		UnmodifiableConfig view = source.unmodifiable();

		assertEquals("Server port", CommentedConfig.copy(view).getComment("port"));
		CommentedConfig copy = CommentedConfig.copy(view, LinkedHashMap::new, view.configFormat());
		assertEquals("Server port", copy.getComment("port"));
	}

	@Test
	public void testCopyCommentsFromEntries() {
		StampedConfig source = new StampedConfig();
		source.set("port", 8080);
		source.setComment("port", "Server port");
		source.set("host", "localhost");

		CommentedConfig copy = CommentedConfig.copy(source, ConcurrentHashMap::new);
		assertEquals("Server port", copy.getComment("port"));
		assertFalse(copy.containsComment("host"));
		assertFalse(CommentedConfig.copy(source).containsComment("host"));
	}

	@Test
	public void testCopyAfterRemovingComment() {
		StampedConfig source = new StampedConfig();
		source.set("port", 8080);
		source.setComment("port", "Server port");
		source.set("host", "localhost");
		source.setComment("host", "Server host");
		source.setComment("host", null);

		CommentedConfig snapshot = source.newAccumulatorCopy();
		CommentedConfig copy = CommentedConfig.copy(snapshot, ConcurrentHashMap::new);
		assertEquals("Server port", copy.getComment("port"));
		assertFalse(copy.containsComment("host"));
	}
}