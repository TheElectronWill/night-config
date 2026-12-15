package com.electronwill.nightconfig.core.io;

/**
 * Serialization utilities.
 *
 * @author TheElectronWill
 */
public final class Utils {
	private Utils() {}// Utility class that can't be constructed

	/**
	 * Checks if an array contains the specified element.
	 *
	 * @param array   the array
	 * @param element the element to search
	 * @return true if the array contains the element, false if it doesn't
	 */
	public static boolean arrayContains(char[] array, char element) {
		for (char c : array) {
			if (c == element) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Returns the index, within the specified array, of the first occurrence of the specified
	 * character. Returns -1 if the array doesn't contains the character.
	 *
	 * @param array   the array
	 * @param element the element to search
	 * @return the index of the first occurence of c, or -1 if not found.
	 */
	public static int arrayIndexOf(char[] array, char element) {
		for (int i = 0; i < array.length; i++) {
			if (array[i] == element) {
				return i;
			}
		}
		return -1;
	}

	/**
	 * Parses a CharsWrapper that represents a long value in the specified base.
	 *
	 * @param chars the CharsWrapper representing a long
	 * @param base  the base of the number
	 * @return the long value represented by the CharsWrapper
	 */
	public static long parseLong(CharsWrapper chars, int base) {
		// Optimized lightweight parsing
		int offset = chars.offset;
		boolean negative = false;
		char firstChar = chars.charAt(0);
		if (firstChar == '-') {
			negative = true;
			offset += 1;
		} else if (firstChar == '+') {
			offset += 1;
		}
		long value = 0, coefficient = 1;
		char[] array = chars.chars;
		for (int i = chars.limit - 1; i >= offset; i--) {
			int digitValue = asciiDigit(array[i], base);
			if (digitValue == -1) {//invalid digit in the specified base
				throw new ParsingException("Invalid integer: " + chars);
			}
			value += digitValue * coefficient;
			coefficient *= base;
		}
		return negative ? -value : value;
	}

	/**
	 * Like {@link Character#digit(char, int)}, but only accepts the ASCII characters 0-9, a-z and A-Z.
	 * {@code Character.digit} also accepts digits of other scripts, such as the arabic-indic digits,
	 * and fullwidth letters.
	 */
	private static int asciiDigit(char c, int base) {
		int value;
		if (c >= '0' && c <= '9') {
			value = c - '0';
		} else if (c >= 'a' && c <= 'z') {
			value = c - 'a' + 10;
		} else if (c >= 'A' && c <= 'Z') {
			value = c - 'A' + 10;
		} else {
			return -1;
		}
		return value < base ? value : -1;
	}

	/**
	 * Parses a CharsWrapper that represents an int value in the specified base.
	 *
	 * @param chars the CharsWrapper representing an int
	 * @param base  the base of the number
	 * @return the int value represented by the CharsWrapper
	 */
	public static int parseInt(CharsWrapper chars, int base) {
		return (int)parseLong(chars, base);
	}

	/**
	 * Parses a CharsWrapper that represents a double value.
	 *
	 * @param chars the CharsWrapper representing a double
	 * @return the double value represented by the CharsWrapper
	 */
	public static double parseDouble(CharsWrapper chars) {
		return Double.parseDouble(chars.toString());
	}
}