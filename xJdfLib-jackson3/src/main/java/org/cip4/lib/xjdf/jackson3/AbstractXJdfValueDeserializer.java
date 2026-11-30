package org.cip4.lib.xjdf.jackson3;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

/**
 * Base class for the XJDF value deserializers.
 *
 * <p>The deserializers accept the JSON shape the value type produces through its getters, and in addition the compact
 * forms a hand written document usually uses: a string such as {@code "1.000 2.000"}, a JSON array or a JSON object.
 * All accepted forms are validated by the value type itself, so invalid input fails instead of producing a default
 * value.</p>
 *
 * @param <T> The value type.
 */
abstract class AbstractXJdfValueDeserializer<T> extends ValueDeserializer<T> {

    private final Class<T> type;

    /**
     * Creates a deserializer.
     *
     * @param type The value type, used for error messages.
     */
    AbstractXJdfValueDeserializer(final Class<T> type) {
        this.type = type;
    }

    @Override
    public final T deserialize(final JsonParser parser, final DeserializationContext ctxt) throws JacksonException {
        final JsonNode node = ctxt.readTree(parser);

        if (node.isNull()) {
            return null;
        }

        try {
            return convert(node, ctxt);
        } catch (IllegalArgumentException e) {
            // The value types reject malformed values with IllegalArgumentException; report it as a mapping error.
            throw error(ctxt, "Cannot parse a %s: %s", type.getSimpleName(), e.getMessage());
        }
    }

    /**
     * Converts one JSON value into the value type.
     *
     * @param node The JSON value.
     * @param ctxt The deserialization context.
     *
     * @return The value.
     */
    protected abstract T convert(JsonNode node, DeserializationContext ctxt);

    /**
     * Builds the error raised for an unsupported JSON value.
     *
     * @param ctxt The deserialization context.
     * @param message The message format.
     * @param args The message arguments.
     *
     * @return Never returns; the exception is thrown by the context.
     */
    protected final DatabindException error(
        final DeserializationContext ctxt,
        final String message,
        final Object... args
    ) {
        ctxt.reportInputMismatch(type, message, args);
        throw new IllegalStateException("Unreachable: reportInputMismatch always throws.");
    }

    /**
     * Builds the error raised for an unsupported JSON value and names the class of the expected value.
     *
     * @param ctxt The deserialization context.
     * @param node The unsupported value.
     * @param expected The accepted forms.
     *
     * @return Never returns; the exception is thrown by the context.
     */
    protected final DatabindException unexpected(
        final DeserializationContext ctxt,
        final JsonNode node,
        final String expected
    ) {
        return error(
            ctxt,
            "Cannot parse a %s from a JSON %s. Expected %s.",
            type.getSimpleName(), node.getNodeType().name(), expected
        );
    }

    /**
     * Reads a required property of a JSON object.
     *
     * @param ctxt The deserialization context.
     * @param node The JSON object.
     * @param name The property name.
     *
     * @return The property value.
     */
    protected final JsonNode requiredField(
        final DeserializationContext ctxt,
        final JsonNode node,
        final String name
    ) {
        final JsonNode value = node.get(name);

        if (value == null || value.isNull()) {
            throw error(ctxt, "Cannot parse a %s: the property \"%s\" is missing.", type.getSimpleName(), name);
        }

        return value;
    }

    /**
     * Reads an optional property of a JSON object.
     *
     * @param node The JSON object.
     * @param name The property name.
     *
     * @return The property value or null in case the property is absent or null.
     */
    protected static JsonNode optionalField(final JsonNode node, final String name) {
        final JsonNode value = node.get(name);
        return value == null || value.isNull() ? null : value;
    }

    /**
     * Reads a JSON string.
     *
     * @param ctxt The deserialization context.
     * @param node The JSON value.
     * @param name The property name, used for error messages.
     *
     * @return The string value.
     */
    protected final String string(final DeserializationContext ctxt, final JsonNode node, final String name) {
        if (node.isString()) {
            return node.stringValue();
        }

        throw error(
            ctxt, "Cannot parse a %s: the property \"%s\" must be a JSON string but is a JSON %s.",
            type.getSimpleName(), name, node.getNodeType().name()
        );
    }

    /**
     * Reads a JSON number, or a JSON string that contains a number.
     *
     * @param ctxt The deserialization context.
     * @param node The JSON value.
     * @param name The property name, used for error messages.
     *
     * @return The float value.
     */
    protected final float number(final DeserializationContext ctxt, final JsonNode node, final String name) {
        if (node.isNumber()) {
            return node.floatValue();
        }

        if (node.isString()) {
            try {
                return Float.parseFloat(node.stringValue().trim());
            } catch (NumberFormatException e) {
                throw error(
                    ctxt, "Cannot parse a %s: the property \"%s\" contains an invalid number: \"%s\".",
                    type.getSimpleName(), name, node.stringValue()
                );
            }
        }

        throw error(
            ctxt, "Cannot parse a %s: the property \"%s\" must be a JSON number but is a JSON %s.",
            type.getSimpleName(), name, node.getNodeType().name()
        );
    }

    /**
     * Reads a JSON integer, or a JSON string that contains an integer. Fractional and out of range numbers are
     * rejected instead of being rounded or clamped.
     *
     * @param ctxt The deserialization context.
     * @param node The JSON value.
     * @param name The property name, used for error messages.
     *
     * @return The int value.
     */
    protected final int integer(final DeserializationContext ctxt, final JsonNode node, final String name) {
        if (node.isIntegralNumber()) {
            if (!node.canConvertToInt()) {
                throw error(
                    ctxt, "Cannot parse a %s: the property \"%s\" is out of the integer range: %s.",
                    type.getSimpleName(), name, node.numberValue()
                );
            }

            return node.intValue();
        }

        if (node.isNumber()) {
            throw error(
                ctxt, "Cannot parse a %s: the property \"%s\" must be an integer but is %s.",
                type.getSimpleName(), name, node.numberValue()
            );
        }

        if (node.isString()) {
            try {
                return Integer.parseInt(node.stringValue().trim());
            } catch (NumberFormatException e) {
                throw error(
                    ctxt, "Cannot parse a %s: the property \"%s\" contains an invalid integer: \"%s\".",
                    type.getSimpleName(), name, node.stringValue()
                );
            }
        }

        throw error(
            ctxt, "Cannot parse a %s: the property \"%s\" must be a JSON number but is a JSON %s.",
            type.getSimpleName(), name, node.getNodeType().name()
        );
    }

    /**
     * Reads a JSON array of numbers.
     *
     * @param ctxt The deserialization context.
     * @param node The JSON array.
     * @param name The property name, used for error messages.
     *
     * @return The values in their array order.
     */
    protected final float[] numbers(final DeserializationContext ctxt, final JsonNode node, final String name) {
        final float[] values = new float[node.size()];

        for (int i = 0; i < node.size(); i++) {
            values[i] = number(ctxt, node.get(i), String.format("%s[%d]", name, i));
        }

        return values;
    }
}
