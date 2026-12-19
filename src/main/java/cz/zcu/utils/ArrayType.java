package cz.zcu.utils;

import cz.zcu.symboltable.Symbol;

/**
 * Record for keeping track of the three parts of an array type.
 *
 * @param array  The first part, the string "array"
 * @param type   The second part, the type of the contained elements
 * @param length The third part, the count of elements in the array
 */
public record ArrayType(String array, Symbol.VarType type, int length) {
	/**
	 * Parses the type declaration of an array variable/cosntant and returns a {@link ArrayType} with the given values.
	 * May throw other exceptions
	 *
	 * @param type The type string directly taken from code
	 * @return An instance of {@link ArrayType} with the parts parsed into records
	 * @throws RuntimeException If the passed type is invalid, such as missing a part or not having a number in the length part
	 */
	public static ArrayType ParseType(String type) throws RuntimeException {
		var parts = type.split("-");
		if (parts.length != 3) {
			throw new RuntimeException(String.format("Invalid array type '%s', this shouldn't happen", type));
		}
		return new ArrayType(parts[0], Symbol.VarType.valueOf(parts[1].toUpperCase()), Integer.parseInt(parts[2]));
	}
}
