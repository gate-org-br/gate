package gate.lang.json;

import gate.error.ConversionException;
import mock.IDMock;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class JsonStringTest
{

	@Test
	public void shouldParseStringEscapesAndRoundTripThroughStringify()
	{
		JsonString string = JsonString.wrap("John\"s\nline");
		String json = JsonElement.stringify(string);

		assertEquals(string, JsonString.parse(json));
		assertEquals("\"John\\\"s\"", JsonString.parse("\"John\\\"s\"").toString());
		assertEquals("John\"s", JsonString.parse("\"John\\\"s\"").unwrap());
		assertEquals("https://host/path", JsonString.parse("\"https:\\/\\/host\\/path\"").unwrap());
		assertEquals(JsonString.wrap("String"), JsonString.parse(JsonString.wrap("String").toString()));
	}

	@Test
	public void shouldDecodeUnicodeEscapes()
	{
		assertEquals("bia@example.com", JsonString.parse("\"bia\\u0040example.com\"").unwrap());
		assertEquals("ç 😀", JsonString.parse("\"\\u00e7 \\uD83D\\uDE00\"").unwrap());
		assertEquals("\\u0040", JsonString.parse("\"\\\\u0040\"").unwrap());
	}

	@Test
	public void shouldRejectUnknownEscapes()
	{
		assertThrows(ConversionException.class, () -> JsonString.parse("\"\\@\""));
		assertThrows(ConversionException.class, () -> JsonString.parse("\"\\q\""));
	}

	@Test
	public void shouldRejectMalformedUnicodeEscapes()
	{
		assertThrows(ConversionException.class, () -> JsonString.parse("\"\\u004\""));
		assertThrows(ConversionException.class, () -> JsonString.parse("\"\\u004"));
		assertThrows(ConversionException.class, () -> JsonString.parse("\"\\u004x\""));
		assertThrows(ConversionException.class, () -> JsonString.parse("\"\\u００４０\""));
	}

	@Test
	public void shouldRenderDecodeAndUnwrapString()
	{
		JsonString string = JsonString.render("42");

		assertEquals(JsonElement.Type.STRING, string.getType());
		assertEquals("42", string.getValue());
		assertEquals("42", string.getScalarValue());
		assertEquals("42", string.unwrap());
		assertEquals("\"42\"", string.toString());
		assertEquals("42", string.decode(String.class));
		assertEquals(IDMock.valueOf(42), string.decode(IDMock.class));
		assertEquals(IDMock.valueOf(42), string.decode((java.lang.reflect.Type) IDMock.class));
	}

	@Test
	public void shouldRejectNonStringJson()
	{
		assertThrows(ConversionException.class, () -> JsonString.parse("42"));
		assertThrows(ConversionException.class, () -> JsonString.parse("true"));
		assertThrows(NullPointerException.class, () -> JsonString.parse(null));
	}
}
