package org.cip4.lib.xjdf.jackson3;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;

import org.cip4.lib.xjdf.type.DateTime;
import org.cip4.lib.xjdf.type.Duration;
import org.cip4.lib.xjdf.type.IntegerList;
import org.cip4.lib.xjdf.type.Matrix;
import org.cip4.lib.xjdf.type.Rectangle;
import org.cip4.lib.xjdf.type.Shape;
import org.cip4.lib.xjdf.type.URI;
import org.cip4.lib.xjdf.type.XYPair;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.fasterxml.jackson.databind.ObjectMapper;

import tools.jackson.databind.json.JsonMapper;

/**
 * Ensures the module does not change the JSON shape. The reference is Jackson 2, which is how the values were written
 * before the module existed.
 */
public class SerializedShapeTest {

    /**
     * The values used by the shape comparison.
     *
     * @return The values.
     */
    public static Stream<Object> values() throws Exception {
        return Stream.of(
            new XYPair(1.5f, 2.5f),
            new Matrix(1, 2, 3, 4, 5, 6),
            new Shape(1, 2, 3),
            new Rectangle(1, 2, 3, 4),
            new Duration("P1Y2M3DT4H5M6S"),
            new Duration("-P1DT0.5S"),
            new URI("https://example.org/a/../b"),
            new IntegerList(1, 2, 3)
        );
    }

    @ParameterizedTest
    @MethodSource("values")
    public void jackson3WritesTheSameJsonAsJackson2(final Object value) throws Exception {
        final String jackson2 = new ObjectMapper().writeValueAsString(value);
        final String jackson3 = TestMappers.discovered().writeValueAsString(value);

        // Compare the documents, not the bytes: the two Jackson lines do not order object properties the same way.
        final JsonMapper mapper = TestMappers.discovered();
        assertEquals(mapper.readTree(jackson2), mapper.readTree(jackson3));
    }

    @ParameterizedTest
    @MethodSource("values")
    public void addingTheModuleDoesNotChangeTheJackson3Output(final Object value) {
        final JsonMapper withoutModule = JsonMapper.builder().build();
        final JsonMapper withModule = TestMappers.discovered();

        assertEquals(withoutModule.writeValueAsString(value), withModule.writeValueAsString(value));
    }

    /**
     * The date time type contains a {@link java.time.ZonedDateTime}, which Jackson 2 refuses to write without the
     * Java time module, so its shape is compared between a mapper with and without this module only.
     *
     * @param value The value under test.
     */
    @ParameterizedTest
    @MethodSource("dateTimes")
    public void dateTimeShapeIsUnchanged(final DateTime value) {
        final JsonMapper withoutModule = JsonMapper.builder().build();
        final JsonMapper withModule = TestMappers.discovered();

        assertEquals(withoutModule.writeValueAsString(value), withModule.writeValueAsString(value));
    }

    /**
     * The date time values used by the shape comparison.
     *
     * @return The values.
     */
    static Stream<DateTime> dateTimes() {
        return Stream.of(
            new DateTime(2020, 1, 2, 3, 4, 5, 250, java.time.ZoneId.of("UTC")),
            new DateTime(2020, 1, 2, 3, 4, 5, 0, java.time.ZoneId.of("Europe/Berlin"))
        );
    }
}
