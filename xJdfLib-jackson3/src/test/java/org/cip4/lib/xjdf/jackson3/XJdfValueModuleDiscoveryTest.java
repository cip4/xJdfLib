package org.cip4.lib.xjdf.jackson3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ServiceLoader;

import org.cip4.lib.xjdf.type.Rectangle;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.JacksonModule;

/**
 * Ensures the module is discoverable, which is what lets a consumer skip all configuration.
 */
public class XJdfValueModuleDiscoveryTest {

    @Test
    public void moduleIsRegisteredAsService() {
        final boolean found = ServiceLoader.load(JacksonModule.class).stream()
            .anyMatch(provider -> provider.type() == XJdfValueModule.class);

        assertTrue(found, "XJdfValueModule is not registered as a JacksonModule service.");
    }

    @Test
    public void discoveredMapperParsesValues() {
        final Rectangle rectangle = TestMappers.discovered().readValue(
            "{\"llx\":1.0,\"lly\":2.0,\"urx\":3.0,\"ury\":4.0}", Rectangle.class
        );

        assertEquals(new Rectangle(1, 2, 3, 4), rectangle);
    }

    @Test
    public void mapperWithoutTheModuleSilentlyReturnsDefaults() {
        // Documents the failure this module removes: the value is created through the no-argument constructor.
        final Rectangle rectangle = tools.jackson.databind.json.JsonMapper.builder().build().readValue(
            "{\"llx\":1.0,\"lly\":2.0,\"urx\":3.0,\"ury\":4.0}", Rectangle.class
        );

        assertEquals(new Rectangle(), rectangle, "Without the module Jackson ignores the coordinates.");
    }

    @Test
    public void explicitRegistrationWorks() {
        assertInstanceOf(
            Rectangle.class,
            TestMappers.explicit().readValue("{\"llx\":1,\"lly\":2,\"urx\":3,\"ury\":4}", Rectangle.class)
        );
    }

    @Test
    public void registeringTwiceKeepsTheMapperUsable() {
        final tools.jackson.databind.json.JsonMapper mapper = tools.jackson.databind.json.JsonMapper.builder()
            .addModule(new XJdfValueModule())
            .addModule(new XJdfValueModule())
            .build();

        assertEquals(new Rectangle(1, 2, 3, 4), mapper.readValue("{\"llx\":1,\"lly\":2,\"urx\":3,\"ury\":4}", Rectangle.class));
    }

    @Test
    public void moduleNameIsStable() {
        assertTrue(new XJdfValueModule().getModuleName().startsWith("XJdfValueModule"));
    }

    @Test
    public void emptyObjectIsRejected() {
        assertThrows(
            tools.jackson.databind.DatabindException.class,
            () -> TestMappers.discovered().readValue("{}", Rectangle.class)
        );
    }
}
