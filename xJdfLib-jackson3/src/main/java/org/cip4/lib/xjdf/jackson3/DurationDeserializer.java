package org.cip4.lib.xjdf.jackson3;

import java.math.BigDecimal;

import org.cip4.lib.xjdf.type.Duration;

import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;

/**
 * Deserializes {@link Duration} values.
 *
 * <p>Accepts an xs:duration string such as {@code "P1Y2M3DT4H5M6S"} and the object Jackson writes, which holds the
 * numeric components. The object form keeps the fractional seconds and the sign.</p>
 */
final class DurationDeserializer extends AbstractXJdfValueDeserializer<Duration> {

    /**
     * Creates the deserializer.
     */
    DurationDeserializer() {
        super(Duration.class);
    }

    @Override
    protected Duration convert(final JsonNode node, final DeserializationContext ctxt) {
        if (node.isString()) {
            try {
                return new Duration(node.stringValue());
            } catch (IllegalArgumentException e) {
                throw error(ctxt, "Cannot parse a Duration: %s", e.getMessage());
            }
        }

        if (node.isObject()) {
            return new Duration(marshal(ctxt, node));
        }

        throw unexpected(ctxt, node, "an xs:duration string or an object with the duration components");
    }

    /**
     * Rebuilds the xs:duration expression of the object form, so the value is created through the parsing
     * constructor and validated like any other expression.
     *
     * @param ctxt The deserialization context.
     * @param node The JSON object.
     *
     * @return The xs:duration expression.
     */
    private String marshal(final DeserializationContext ctxt, final JsonNode node) {
        final StringBuilder builder = new StringBuilder();

        final JsonNode negative = optionalField(node, "negative");
        if (negative != null && negative.isBoolean()) {
            if (negative.booleanValue()) {
                builder.append('-');
            }
        } else if (negative != null) {
            throw error(ctxt, "Cannot parse a Duration: the property \"negative\" must be a JSON boolean.");
        }

        final int year = intField(ctxt, node, "year");
        final int month = intField(ctxt, node, "month");
        final int day = intField(ctxt, node, "day");
        final int hour = intField(ctxt, node, "hour");
        final int minute = intField(ctxt, node, "minute");
        final int second = intField(ctxt, node, "second");
        final BigDecimal fraction = decimalField(ctxt, node, "fractionalSecond");

        final boolean hasDate = year != 0 || month != 0 || day != 0;
        final boolean hasTime = hour != 0 || minute != 0 || second != 0 || fraction.signum() != 0;

        builder.append('P');

        if (hasDate) {
            if (year != 0) {
                builder.append(year).append('Y');
            }

            if (month != 0) {
                builder.append(month).append('M');
            }

            if (day != 0) {
                builder.append(day).append('D');
            }
        }

        if (hasTime) {
            builder.append('T');

            if (hour != 0) {
                builder.append(hour).append('H');
            }

            if (minute != 0) {
                builder.append(minute).append('M');
            }

            if (second != 0 || fraction.signum() != 0) {
                builder.append(BigDecimal.valueOf(second).add(fraction).stripTrailingZeros().toPlainString());
                builder.append('S');
            }
        }

        if (!hasDate && !hasTime) {
            builder.append("T0S");
        }

        return builder.toString();
    }

    /**
     * Reads an integer component of the object form.
     *
     * @param ctxt The deserialization context.
     * @param node The JSON object.
     * @param name The property name.
     *
     * @return The component value, 0 in case the property is absent.
     */
    private int intField(final DeserializationContext ctxt, final JsonNode node, final String name) {
        final JsonNode value = optionalField(node, name);
        return value == null ? 0 : integer(ctxt, value, name);
    }

    /**
     * Reads a decimal component of the object form.
     *
     * @param ctxt The deserialization context.
     * @param node The JSON object.
     * @param name The property name.
     *
     * @return The component value, {@link BigDecimal#ZERO} in case the property is absent.
     */
    private BigDecimal decimalField(final DeserializationContext ctxt, final JsonNode node, final String name) {
        final JsonNode value = optionalField(node, name);

        if (value == null) {
            return BigDecimal.ZERO;
        }

        if (!value.isNumber()) {
            throw error(
                ctxt, "Cannot parse a Duration: the property \"%s\" must be a JSON number but is a JSON %s.",
                name, value.getNodeType().name()
            );
        }

        return value.decimalValue();
    }
}
