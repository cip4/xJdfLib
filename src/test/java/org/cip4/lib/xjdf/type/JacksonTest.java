package org.cip4.lib.xjdf.type;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.ZoneId;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import tools.jackson.databind.json.JsonMapper;

/**
 * Ensures the value types round-trip through Jackson 2 and Jackson 3 and keep their JSON shape. Both major versions
 * read the shared {@code com.fasterxml.jackson.annotation} annotations on the value types.
 */
public class JacksonTest {

    /**
     * Jackson 2 configured as {@link DateTime} requires: with timestamps the offset of the written value is lost.
     */
    private static final ObjectMapper JACKSON_2 = new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private static final JsonMapper JACKSON_3 = JsonMapper.builder().build();

    /**
     * Values to round-trip with both Jackson versions.
     *
     * @return The values.
     */
    public static Stream<Object> values() throws Exception {
        return Stream.of(
            new DateTime(2020, 1, 2, 3, 4, 5, 250, ZoneId.of("UTC")),
            new DateTime(2020, 1, 2, 3, 4, 5, 0, ZoneId.of("Europe/Berlin")),
            new XYPair(1.5f, 2.5f),
            new XYPair(-3.25f, 0f),
            new Matrix(1, 2, 3, 4, 5, 6),
            Matrix.IDENTITY,
            new Shape(1, 2, 3),
            new Shape(4, 5),
            new Rectangle(1, 2, 3, 4),
            new Rectangle(-10.5f, -20.25f, 30.125f, 40.0625f),
            new Duration("P1Y2M3DT4H5M6S"),
            new Duration("-P1D"),
            new Duration("PT0.5S"),
            new Duration(),
            new URI("https://example.org/a/../b"),
            new URI(),
            new IntegerList(1, 2, 3),
            new IntegerList()
        );
    }

    @ParameterizedTest
    @MethodSource("values")
    public void jackson3RoundTrip(final Object value) {
        final String json = JACKSON_3.writeValueAsString(value);

        assertEquals(value, JACKSON_3.readValue(json, value.getClass()), json);
    }

    @ParameterizedTest
    @MethodSource("values")
    public void jackson2RoundTrip(final Object value) throws Exception {
        final String json = JACKSON_2.writeValueAsString(value);

        assertEquals(value, JACKSON_2.readValue(json, value.getClass()), json);
    }

    @ParameterizedTest
    @MethodSource("values")
    public void bothVersionsReadEachOther(final Object value) throws Exception {
        assertEquals(value, JACKSON_2.readValue(JACKSON_3.writeValueAsString(value), value.getClass()));
        assertEquals(value, JACKSON_3.readValue(JACKSON_2.writeValueAsString(value), value.getClass()));
    }

    /**
     * The JSON written before the annotations were added, as produced by the getters of each type.
     *
     * @return The value and its expected JSON.
     */
    public static Stream<Arguments> shapes() throws Exception {
        return Stream.of(
            Arguments.of(new XYPair(1.5f, 2.5f), "{\"x\":1.5,\"y\":2.5}"),
            Arguments.of(new Matrix(1, 2, 3, 4, 5, 6), "{\"a\":1.0,\"b\":2.0,\"c\":3.0,\"d\":4.0,\"tx\":5.0,\"ty\":6.0}"),
            Arguments.of(new Shape(1, 2, 3), "{\"x\":1.0,\"y\":2.0,\"z\":3.0}"),
            Arguments.of(new Rectangle(1, 2, 3, 4),
                "{\"llx\":1.0,\"lly\":2.0,\"urx\":3.0,\"ury\":4.0,\"width\":2.0,\"height\":2.0,"
                    + "\"size\":{\"x\":2.0,\"y\":2.0},\"lowerLeft\":{\"x\":1.0,\"y\":2.0},"
                    + "\"lowerRight\":{\"x\":3.0,\"y\":2.0},\"upperRight\":{\"x\":3.0,\"y\":4.0},"
                    + "\"upperLeft\":{\"x\":1.0,\"y\":4.0}}"),
            Arguments.of(new Duration("-P1DT0.5S"),
                "{\"year\":0,\"month\":0,\"day\":1,\"hour\":0,\"minute\":0,\"second\":0,"
                    + "\"fractionalSecond\":0.5,\"negative\":true}"),
            Arguments.of(new URI("https://example.org/a/../b"), "{\"uri\":\"https://example.org/b\"}"),
            Arguments.of(new IntegerList(1, 2, 3), "{\"list\":[1,2,3]}"),
            Arguments.of(new DateTime(2020, 1, 2, 3, 4, 5, 250, ZoneId.of("UTC")),
                "{\"calendar\":\"2020-01-02T03:04:05.250Z\",\"zonedDateTime\":\"2020-01-02T03:04:05.25Z\"}")
        );
    }

    @ParameterizedTest
    @MethodSource("shapes")
    public void jsonShapeIsUnchanged(final Object value, final String expected) throws Exception {
        assertEquals(JACKSON_3.readTree(expected), JACKSON_3.readTree(JACKSON_3.writeValueAsString(value)));

        final com.fasterxml.jackson.databind.JsonNode expected2 = JACKSON_2.readTree(expected);
        final com.fasterxml.jackson.databind.JsonNode actual2 = JACKSON_2.readTree(JACKSON_2.writeValueAsString(value));

        if (value instanceof DateTime) {
            // Jackson 2 formats the deprecated calendar property with its own date format, e.g. "+00:00" for "Z".
            assertEquals(expected2.get("zonedDateTime"), actual2.get("zonedDateTime"));
        } else {
            assertEquals(expected2, actual2);
        }
    }

    @Test
    public void derivedRectanglePropertiesAreIgnored() throws Exception {
        final String json = "{\"llx\":1.0,\"lly\":2.0,\"urx\":3.0,\"ury\":4.0,\"width\":99.0,\"height\":99.0,"
            + "\"size\":{\"x\":99.0,\"y\":99.0},\"lowerLeft\":{\"x\":99.0,\"y\":99.0}}";

        assertEquals(new Rectangle(1, 2, 3, 4), JACKSON_3.readValue(json, Rectangle.class));
        assertEquals(new Rectangle(1, 2, 3, 4), JACKSON_2.readValue(json, Rectangle.class));
    }

    /**
     * Incomplete or invalid objects that must fail instead of producing a default value.
     *
     * @return The type and the incomplete JSON.
     */
    public static Stream<Arguments> incomplete() {
        return Stream.of(
            Arguments.of(XYPair.class, "{}"),
            Arguments.of(XYPair.class, "{\"x\":1.0}"),
            Arguments.of(Matrix.class, "{}"),
            Arguments.of(Matrix.class, "{\"a\":2.0}"),
            Arguments.of(Shape.class, "{}"),
            Arguments.of(Rectangle.class, "{}"),
            Arguments.of(Rectangle.class, "{\"llx\":1.0,\"lly\":2.0,\"urx\":3.0}"),
            Arguments.of(DateTime.class, "{}"),
            Arguments.of(Duration.class, "{}"),
            Arguments.of(Duration.class, "{\"year\":0,\"month\":0,\"day\":-3,\"hour\":0,\"minute\":0,\"second\":0,"
                + "\"fractionalSecond\":0,\"negative\":false}"),
            Arguments.of(Duration.class, "{\"year\":0,\"month\":0,\"day\":0,\"hour\":0,\"minute\":0,\"second\":0,"
                + "\"fractionalSecond\":1.5,\"negative\":false}"),
            Arguments.of(IntegerList.class, "{}")
        );
    }

    @ParameterizedTest
    @MethodSource("incomplete")
    public void incompleteObjectIsRejectedByJackson3(final Class<?> type, final String json) {
        assertThrows(tools.jackson.core.JacksonException.class, () -> JACKSON_3.readValue(json, type));
    }

    @ParameterizedTest
    @MethodSource("incomplete")
    public void incompleteObjectIsRejectedByJackson2(final Class<?> type, final String json) {
        assertThrows(
            com.fasterxml.jackson.core.JacksonException.class, () -> JACKSON_2.readValue(json, type)
        );
    }
}
