package org.cip4.lib.xjdf.jackson3;

import org.cip4.lib.xjdf.type.Matrix;

import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;

/**
 * Deserializes {@link Matrix} values.
 *
 * <p>Accepts {@code {"a": 1.0, "b": 0.0, "c": 0.0, "d": 1.0, "tx": 0.0, "ty": 0.0}}, {@code "1 0 0 1 0 0"} and a
 * six element array. An empty object is rejected instead of producing the identity matrix.</p>
 */
final class MatrixDeserializer extends AbstractXJdfValueDeserializer<Matrix> {

    /**
     * Creates the deserializer.
     */
    MatrixDeserializer() {
        super(Matrix.class);
    }

    @Override
    protected Matrix convert(final JsonNode node, final DeserializationContext ctxt) {
        if (node.isString()) {
            return Matrix.parse(node.stringValue());
        }

        if (node.isArray()) {
            final float[] values = numbers(ctxt, node, "value");

            if (values.length != 6) {
                throw error(ctxt, "Cannot parse a Matrix: expected 6 values but got %d.", values.length);
            }

            return new Matrix(values[0], values[1], values[2], values[3], values[4], values[5]);
        }

        if (node.isObject()) {
            return new Matrix(
                number(ctxt, requiredField(ctxt, node, "a"), "a"),
                number(ctxt, requiredField(ctxt, node, "b"), "b"),
                number(ctxt, requiredField(ctxt, node, "c"), "c"),
                number(ctxt, requiredField(ctxt, node, "d"), "d"),
                number(ctxt, requiredField(ctxt, node, "tx"), "tx"),
                number(ctxt, requiredField(ctxt, node, "ty"), "ty")
            );
        }

        throw unexpected(ctxt, node, "an object with \"a\", \"b\", \"c\", \"d\", \"tx\" and \"ty\", a string or an array");
    }
}
