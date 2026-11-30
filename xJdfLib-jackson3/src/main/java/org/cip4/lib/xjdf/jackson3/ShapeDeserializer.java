package org.cip4.lib.xjdf.jackson3;

import org.cip4.lib.xjdf.type.Shape;

import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;

/**
 * Deserializes {@link Shape} values.
 *
 * <p>Accepts {@code {"x": 1.0, "y": 2.0, "z": 3.0}}, {@code "1 2 3"} and an array of up to three values. The
 * properties {@code y} and {@code z} and the matching array items are optional, like the corresponding XML
 * values.</p>
 */
final class ShapeDeserializer extends AbstractXJdfValueDeserializer<Shape> {

    /**
     * Creates the deserializer.
     */
    ShapeDeserializer() {
        super(Shape.class);
    }

    @Override
    protected Shape convert(final JsonNode node, final DeserializationContext ctxt) {
        if (node.isString()) {
            return Shape.parse(node.stringValue());
        }

        if (node.isArray()) {
            final float[] values = numbers(ctxt, node, "value");

            if (values.length == 0 || values.length > 3) {
                throw error(
                    ctxt, "Cannot parse a Shape: expected 1 to 3 values but got %d.", values.length
                );
            }

            return switch (values.length) {
                case 1 -> new Shape(values[0], 0f);
                case 2 -> new Shape(values[0], values[1]);
                default -> new Shape(values[0], values[1], values[2]);
            };
        }

        if (node.isObject()) {
            final float x = number(ctxt, requiredField(ctxt, node, "x"), "x");
            final JsonNode y = optionalField(node, "y");
            final JsonNode z = optionalField(node, "z");

            if (y == null && z == null) {
                return new Shape(x, 0f);
            }

            return new Shape(x, y == null ? 0f : number(ctxt, y, "y"), z == null ? 0f : number(ctxt, z, "z"));
        }

        throw unexpected(ctxt, node, "an object with \"x\", \"y\" and \"z\", a string or an array");
    }
}
