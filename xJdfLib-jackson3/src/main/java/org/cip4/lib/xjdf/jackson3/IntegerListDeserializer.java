package org.cip4.lib.xjdf.jackson3;

import java.util.ArrayList;
import java.util.List;

import org.cip4.lib.xjdf.type.IntegerList;

import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;

/**
 * Deserializes {@link IntegerList} values.
 *
 * <p>Accepts {@code {"list": [1, 2, 3]}}, {@code "1 2 3"} and a plain array of numbers.</p>
 */
final class IntegerListDeserializer extends AbstractXJdfValueDeserializer<IntegerList> {

    /**
     * Creates the deserializer.
     */
    IntegerListDeserializer() {
        super(IntegerList.class);
    }

    @Override
    protected IntegerList convert(final JsonNode node, final DeserializationContext ctxt) {
        if (node.isString()) {
            try {
                return new IntegerList(node.stringValue());
            } catch (IllegalArgumentException e) {
                throw error(ctxt, "Cannot parse an IntegerList: %s", e.getMessage());
            }
        }

        if (node.isArray()) {
            return new IntegerList(values(ctxt, node, "value"));
        }

        if (node.isObject()) {
            final JsonNode list = requiredField(ctxt, node, "list");

            if (!list.isArray()) {
                throw error(
                    ctxt, "Cannot parse an IntegerList: the property \"list\" must be a JSON array but is a JSON %s.",
                    list.getNodeType().name()
                );
            }

            return new IntegerList(values(ctxt, list, "list"));
        }

        throw unexpected(ctxt, node, "an object with \"list\", a string or an array");
    }

    /**
     * Reads an array of integers.
     *
     * @param ctxt The deserialization context.
     * @param node The JSON array.
     * @param name The property name, used for error messages.
     *
     * @return The list values.
     */
    private List<Integer> values(final DeserializationContext ctxt, final JsonNode node, final String name) {
        final List<Integer> list = new ArrayList<>(node.size());

        for (int i = 0; i < node.size(); i++) {
            list.add(integer(ctxt, node.get(i), String.format("%s[%d]", name, i)));
        }

        return list;
    }
}
