package org.cip4.lib.xjdf.jackson3;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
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
import org.junit.jupiter.params.provider.MethodSource;

import tools.jackson.databind.json.JsonMapper;

/**
 * Round-trips every supported value type through Jackson 3.
 */
public class RoundTripTest {

    /**
     * The values used by the round-trip tests.
     *
     * @return The values.
     */
    public static Stream<Object> values() throws Exception {
        return Stream.of(
            new XYPair(1.5f, 2.5f),
            new XYPair(-3.25f, 0f),
            new Matrix(1, 2, 3, 4, 5, 6),
            Matrix.IDENTITY,
            new Shape(1, 2, 3),
            new Shape(4, 5),
            new Rectangle(1, 2, 3, 4),
            new Rectangle(-10.5f, -20.25f, 30.125f, 40.0625f),
            new DateTime(2020, 1, 2, 3, 4, 5, 250, java.time.ZoneId.of("Europe/Berlin")),
            new DateTime(2020, 1, 2, 3, 4, 5, 0, java.time.ZoneId.of("UTC")),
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
    public void roundTripPreservesTheValue(final Object value) {
        final JsonMapper mapper = TestMappers.discovered();

        final String json = mapper.writeValueAsString(value);
        final Object parsed = mapper.readValue(json, value.getClass());

        assertEquals(value, parsed, "Round trip changed " + json);
    }

    @ParameterizedTest
    @MethodSource("values")
    public void explicitRegistrationRoundTripsToo(final Object value) {
        final JsonMapper mapper = TestMappers.explicit();

        final String json = mapper.writeValueAsString(value);
        final Object parsed = mapper.readValue(json, value.getClass());

        assertEquals(value, parsed, "Round trip changed " + json);
    }

    @Test
    public void deserializedDateTimesKeepTheirInstantAndOffset() {
        final DateTime value = new DateTime(2020, 1, 2, 3, 4, 5, 0, java.time.ZoneId.of("Europe/Berlin"));
        final String json = TestMappers.discovered().writeValueAsString(value);

        final DateTime parsed = TestMappers.discovered().readValue(json, DateTime.class);

        // The JSON holds an offset, not a zone ID, so the zone ID collapses to the offset while the instant stays.
        assertEquals(value.toEpochMillis(), parsed.toEpochMillis());
        assertEquals(value.getZonedDateTime().getOffset(), parsed.getZonedDateTime().getOffset());
    }

    @Test
    public void integerListRoundTripsThroughItsListProperty() {
        final IntegerList parsed = TestMappers.discovered().readValue("{\"list\":[1,2,3]}", IntegerList.class);

        assertEquals(List.of(1, 2, 3), parsed.getList());
    }
}
