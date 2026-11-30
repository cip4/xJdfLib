package org.cip4.lib.xjdf.jackson3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;

import org.cip4.lib.xjdf.type.DateTime;
import org.cip4.lib.xjdf.type.Duration;
import org.cip4.lib.xjdf.type.IntegerList;
import org.cip4.lib.xjdf.type.Matrix;
import org.cip4.lib.xjdf.type.Rectangle;
import org.cip4.lib.xjdf.type.Shape;
import org.cip4.lib.xjdf.type.URI;
import org.cip4.lib.xjdf.type.XYPair;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import tools.jackson.databind.DatabindException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Ensures the compact forms are accepted and that invalid input fails instead of producing a default value.
 */
public class InputFormsTest {

    private final JsonMapper mapper = TestMappers.discovered();

    /**
     * The compact input forms and the value each of them must produce.
     *
     * @return The test arguments.
     */
    public static Stream<Arguments> compactForms() throws Exception {
        return Stream.of(
            Arguments.of(new XYPair(1.5f, 2.5f), "\"1.5 2.5\""),
            Arguments.of(new XYPair(1.5f, 2.5f), "[1.5, 2.5]"),
            Arguments.of(new Matrix(1, 2, 3, 4, 5, 6), "\"1 2 3 4 5 6\""),
            Arguments.of(new Matrix(1, 2, 3, 4, 5, 6), "[1, 2, 3, 4, 5, 6]"),
            Arguments.of(new Shape(1, 2, 3), "\"1 2 3\""),
            Arguments.of(new Shape(1, 2), "\"1 2\""),
            Arguments.of(new Shape(1, 2, 3), "[1, 2, 3]"),
            Arguments.of(new Shape(1, 2), "[1, 2]"),
            Arguments.of(new Shape(1.5f, 0f), "[1.5]"),
            Arguments.of(new Shape("1.5"), "\"1.5\""),
            Arguments.of(new Rectangle(1, 2, 3, 4), "\"1 2 3 4\""),
            Arguments.of(new Rectangle(1, 2, 3, 4), "[1, 2, 3, 4]"),
            Arguments.of(new DateTime(2020, 1, 2, 3, 4, 5, 0, java.time.ZoneId.of("UTC")),
                "\"2020-01-02T03:04:05Z\""),
            Arguments.of(new DateTime(1_577_937_845_000L), "1577937845000"),
            Arguments.of(new DateTime(1_577_937_845_000L), "{\"epochMillis\":1577937845000}"),
            Arguments.of(new Duration("P1Y2M3DT4H5M6S"), "\"P1Y2M3DT4H5M6S\""),
            Arguments.of(new URI("https://example.org/a"), "\"https://example.org/a\""),
            Arguments.of(new URI("https://example.org/a"), "{\"uri\":\"https://example.org/a\"}"),
            Arguments.of(new URI(), "{\"uri\":null}"),
            Arguments.of(new IntegerList(1, 2, 3), "\"1 2 3\""),
            Arguments.of(new IntegerList(1, 2, 3), "[1, 2, 3]")
        );
    }

    @ParameterizedTest
    @MethodSource("compactForms")
    public void compactFormIsParsed(final Object expected, final String json) {
        assertEquals(expected, mapper.readValue(json, expected.getClass()));
    }

    @Test
    public void derivedRectanglePropertiesAreIgnored() {
        final Rectangle parsed = mapper.readValue(
            "{\"llx\":1.0,\"lly\":2.0,\"urx\":3.0,\"ury\":4.0,\"width\":99.0,\"height\":99.0,"
                + "\"size\":{\"x\":99.0,\"y\":99.0},\"lowerLeft\":{\"x\":99.0,\"y\":99.0},\"unknown\":true}",
            Rectangle.class
        );

        assertEquals(new Rectangle(1, 2, 3, 4), parsed);
    }

    @Test
    public void emptyRectangleObjectIsRejected() {
        final DatabindException error = assertThrows(
            DatabindException.class, () -> mapper.readValue("{}", Rectangle.class)
        );

        assertTrue(error.getMessage().contains("llx"), error.getMessage());
    }

    @Test
    public void emptyMatrixObjectIsRejected() {
        assertThrows(DatabindException.class, () -> mapper.readValue("{}", Matrix.class));
    }

    @Test
    public void matrixObjectDoesNotFallBackToTheIdentity() {
        assertThrows(
            DatabindException.class,
            () -> mapper.readValue("{\"a\":2.0}", Matrix.class)
        );
    }

    @Test
    public void wrongValueCountIsRejected() {
        assertThrows(
            DatabindException.class,
            () -> mapper.readValue("\"1 2 3\"", Rectangle.class)
        );
    }

    @Test
    public void wrongShapeValueCountIsRejected() {
        assertThrows(
            DatabindException.class,
            () -> mapper.readValue("\"1 2 3 4\"", Shape.class)
        );
    }

    @Test
    public void nonNumericStringIsRejected() {
        assertThrows(
            DatabindException.class,
            () -> mapper.readValue("\"a b\"", XYPair.class)
        );
    }

    @Test
    public void invalidDateTimeIsRejected() {
        final DatabindException error = assertThrows(
            DatabindException.class, () -> mapper.readValue("\"not a date\"", DateTime.class)
        );

        assertTrue(error.getMessage().contains("DateTime"), error.getMessage());
    }

    @Test
    public void invalidDurationIsRejected() {
        assertThrows(
            DatabindException.class,
            () -> mapper.readValue("\"nonsense\"", Duration.class)
        );
    }

    @Test
    public void invalidUriIsRejected() {
        assertThrows(
            DatabindException.class,
            () -> mapper.readValue("\"http://exa mple.org\"", URI.class)
        );
    }

    /**
     * Integer components must be rejected rather than rounded or clamped.
     *
     * @return The test arguments.
     */
    public static Stream<Arguments> invalidIntegers() {
        return Stream.of(
            Arguments.of(IntegerList.class, "[1.9, 2]"),
            Arguments.of(IntegerList.class, "[3000000000]"),
            Arguments.of(IntegerList.class, "{\"list\":[1.0e10]}"),
            Arguments.of(Duration.class, "{\"year\":1.5}"),
            Arguments.of(Duration.class, "{\"day\":3000000000}"),
            Arguments.of(Duration.class, "{\"day\":-3}")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidIntegers")
    public void invalidIntegerIsRejected(final Class<?> type, final String json) {
        final DatabindException error = assertThrows(DatabindException.class, () -> mapper.readValue(json, type));

        assertTrue(error.getMessage().contains(type.getSimpleName()), error.getMessage());
    }

    @Test
    public void unsupportedJsonTypeIsRejected() {
        assertThrows(DatabindException.class, () -> mapper.readValue("true", XYPair.class));
        assertThrows(DatabindException.class, () -> mapper.readValue("true", IntegerList.class));
    }

    @Test
    public void nullIsAcceptedAsNull() {
        assertNull(mapper.readValue("null", XYPair.class));
    }
}
