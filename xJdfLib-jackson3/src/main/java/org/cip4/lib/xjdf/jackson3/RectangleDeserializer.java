package org.cip4.lib.xjdf.jackson3;

import org.cip4.lib.xjdf.type.Rectangle;

import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;

/**
 * Deserializes {@link Rectangle} values.
 *
 * <p>Accepts {@code {"llx": 1.0, "lly": 2.0, "urx": 3.0, "ury": 4.0}}, {@code "1 2 3 4"} and a four element
 * array. The derived properties {@code width}, {@code height}, {@code size}, {@code lowerLeft},
 * {@code lowerRight}, {@code upperRight} and {@code upperLeft} that Jackson writes are ignored, because they follow
 * from the four coordinates.</p>
 */
final class RectangleDeserializer extends AbstractXJdfValueDeserializer<Rectangle> {

    /**
     * Creates the deserializer.
     */
    RectangleDeserializer() {
        super(Rectangle.class);
    }

    @Override
    protected Rectangle convert(final JsonNode node, final DeserializationContext ctxt) {
        if (node.isString()) {
            return Rectangle.parse(node.stringValue());
        }

        if (node.isArray()) {
            final float[] values = numbers(ctxt, node, "value");

            if (values.length != 4) {
                throw error(ctxt, "Cannot parse a Rectangle: expected 4 values but got %d.", values.length);
            }

            return new Rectangle(values[0], values[1], values[2], values[3]);
        }

        if (node.isObject()) {
            return new Rectangle(
                number(ctxt, requiredField(ctxt, node, "llx"), "llx"),
                number(ctxt, requiredField(ctxt, node, "lly"), "lly"),
                number(ctxt, requiredField(ctxt, node, "urx"), "urx"),
                number(ctxt, requiredField(ctxt, node, "ury"), "ury")
            );
        }

        throw unexpected(
            ctxt, node, "an object with \"llx\", \"lly\", \"urx\" and \"ury\", a string or an array"
        );
    }
}
