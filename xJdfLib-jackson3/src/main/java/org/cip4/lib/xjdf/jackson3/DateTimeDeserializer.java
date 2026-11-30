package org.cip4.lib.xjdf.jackson3;

import java.text.ParseException;

import org.cip4.lib.xjdf.type.DateTime;

import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;

/**
 * Deserializes {@link DateTime} values.
 *
 * <p>Accepts an xs:dateTime string such as {@code "2020-01-02T03:04:05.250+01:00"}, an epoch millis number and the
 * object Jackson writes, which holds {@code zonedDateTime} and {@code calendar}. Values without a timezone are read in
 * the system default timezone, as in {@link DateTime#DateTime(String)}.</p>
 */
final class DateTimeDeserializer extends AbstractXJdfValueDeserializer<DateTime> {

    /**
     * Creates the deserializer.
     */
    DateTimeDeserializer() {
        super(DateTime.class);
    }

    @Override
    protected DateTime convert(final JsonNode node, final DeserializationContext ctxt) {
        if (node.isString()) {
            return parse(ctxt, node.stringValue());
        }

        if (node.isIntegralNumber()) {
            return new DateTime(node.longValue());
        }

        if (node.isObject()) {
            final JsonNode epochMillis = optionalField(node, "epochMillis");

            if (epochMillis != null) {
                if (!epochMillis.isIntegralNumber()) {
                    throw error(ctxt, "Cannot parse a DateTime: the property \"epochMillis\" must be an integer.");
                }

                return new DateTime(epochMillis.longValue());
            }

            for (final String field : new String[] {"zonedDateTime", "instant", "calendar"}) {
                final JsonNode value = optionalField(node, field);

                if (value == null) {
                    continue;
                }

                if (!value.isString()) {
                    throw error(
                        ctxt, "Cannot parse a DateTime: the property \"%s\" must be an ISO-8601 string.", field
                    );
                }

                return parse(ctxt, value.stringValue());
            }

            throw error(
                ctxt, "Cannot parse a DateTime: expected the property \"zonedDateTime\", \"instant\", "
                    + "\"calendar\" or \"epochMillis\"."
            );
        }

        throw unexpected(ctxt, node, "an xs:dateTime string, an epoch millis number or an object");
    }

    /**
     * Parses an xs:dateTime string and wraps parse errors into a mapping error.
     *
     * @param ctxt The deserialization context.
     * @param value The string value.
     *
     * @return The parsed value.
     */
    private DateTime parse(final DeserializationContext ctxt, final String value) {
        try {
            return new DateTime(value);
        } catch (ParseException e) {
            throw error(ctxt, "Cannot parse a DateTime: %s", e.getMessage());
        }
    }
}
