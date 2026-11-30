package org.cip4.lib.xjdf.jackson3;

import java.net.URISyntaxException;

import org.cip4.lib.xjdf.type.URI;

import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;

/**
 * Deserializes {@link URI} values.
 *
 * <p>Accepts a URI string and the object Jackson writes, which holds the normalized URI in {@code uri}. An explicit
 * {@code {"uri": null}}, which Jackson writes for the default instance, is read as the default instance.</p>
 */
final class URIDeserializer extends AbstractXJdfValueDeserializer<URI> {

    /**
     * Creates the deserializer.
     */
    URIDeserializer() {
        super(URI.class);
    }

    @Override
    protected URI convert(final JsonNode node, final DeserializationContext ctxt) {
        if (node.isString()) {
            return parse(ctxt, node.stringValue());
        }

        if (node.isObject()) {
            final JsonNode uri = node.get("uri");

            // The default URI is written as {"uri":null}; read it back as the default instead of rejecting it.
            if (uri != null && uri.isNull()) {
                return new URI();
            }

            return parse(ctxt, string(ctxt, requiredField(ctxt, node, "uri"), "uri"));
        }

        throw unexpected(ctxt, node, "a URI string or an object with \"uri\"");
    }

    /**
     * Parses a URI string and wraps syntax errors into a mapping error.
     *
     * @param ctxt The deserialization context.
     * @param value The URI string.
     *
     * @return The parsed value.
     */
    private URI parse(final DeserializationContext ctxt, final String value) {
        try {
            return new URI(value);
        } catch (URISyntaxException e) {
            throw error(ctxt, "Cannot parse a URI: %s", e.getMessage());
        }
    }
}
