package org.cip4.lib.xjdf.jackson3;

import org.cip4.lib.xjdf.type.XYPair;

import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;

/**
 * Deserializes {@link XYPair} values.
 *
 * <p>Accepts {@code {"x": 1.0, "y": 2.0}}, {@code "1.0 2.0"} and {@code [1.0, 2.0]}.</p>
 */
final class XYPairDeserializer extends AbstractXJdfValueDeserializer<XYPair> {

    /**
     * Creates the deserializer.
     */
    XYPairDeserializer() {
        super(XYPair.class);
    }

    @Override
    protected XYPair convert(final JsonNode node, final DeserializationContext ctxt) {
        if (node.isString()) {
            return XYPair.parse(node.stringValue());
        }

        if (node.isArray()) {
            final float[] values = numbers(ctxt, node, "value");

            if (values.length != 2) {
                throw error(
                    ctxt, "Cannot parse a XYPair: expected 2 values but got %d.", values.length
                );
            }

            return new XYPair(values[0], values[1]);
        }

        if (node.isObject()) {
            return new XYPair(
                number(ctxt, requiredField(ctxt, node, "x"), "x"),
                number(ctxt, requiredField(ctxt, node, "y"), "y")
            );
        }

        throw unexpected(ctxt, node, "an object with \"x\" and \"y\", a string or an array");
    }
}
