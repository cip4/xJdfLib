package org.cip4.lib.xjdf.jackson3;

import tools.jackson.databind.json.JsonMapper;

/**
 * Creates the mappers shared by the tests.
 */
final class TestMappers {

    private TestMappers() {
        // prevent instances
    }

    /**
     * Creates a mapper that discovers the module through the {@link java.util.ServiceLoader} facility, which is the
     * way a consumer gets the deserializers.
     *
     * @return The discovered mapper.
     */
    static JsonMapper discovered() {
        return JsonMapper.builder().findAndAddModules().build();
    }

    /**
     * Creates a mapper that registers the module explicitly, like a consumer that disabled module discovery.
     *
     * @return The explicit mapper.
     */
    static JsonMapper explicit() {
        return JsonMapper.builder().addModule(new XJdfValueModule()).build();
    }
}
