package com.electronwill.nightconfig.core.io;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UtilsTest {

	@Test
	void parseLong() {
		assertEquals(123456789L, Utils.parseLong(new CharsWrapper("123456789"), 10));
		assertEquals(0, Utils.parseLong(new CharsWrapper("0"), 10));
		assertEquals(-123456789L, Utils.parseLong(new CharsWrapper("-123456789"), 10));
		assertEquals(0xff, Utils.parseLong(new CharsWrapper("ff"), 16));
		assertEquals(0xABCDEFL, Utils.parseLong(new CharsWrapper("AbCdEf"), 16));
		assertEquals(5, Utils.parseLong(new CharsWrapper("101"), 2));
		assertEquals(63, Utils.parseLong(new CharsWrapper("77"), 8));
	}

	@Test
	void parseLongRejectsNonAsciiDigits() {
		assertThrows(ParsingException.class, () -> Utils.parseLong(new CharsWrapper("\u0660"), 10)); // ARABIC-INDIC DIGIT ZERO
		assertThrows(ParsingException.class, () -> Utils.parseLong(new CharsWrapper("1\u0663"), 10));
		assertThrows(ParsingException.class, () -> Utils.parseLong(new CharsWrapper("\uFF11"), 16)); // FULLWIDTH DIGIT ONE
		assertThrows(ParsingException.class, () -> Utils.parseLong(new CharsWrapper("\uFF21"), 16)); // FULLWIDTH LATIN CAPITAL LETTER A
		assertThrows(ParsingException.class, () -> Utils.parseLong(new CharsWrapper("2"), 2));
		assertThrows(ParsingException.class, () -> Utils.parseLong(new CharsWrapper("8"), 8));
	}
}