package org.cip4.lib.xjdf.jackson3;

import org.cip4.lib.xjdf.type.DateTime;
import org.cip4.lib.xjdf.type.Duration;
import org.cip4.lib.xjdf.type.IntegerList;
import org.cip4.lib.xjdf.type.Matrix;
import org.cip4.lib.xjdf.type.Rectangle;
import org.cip4.lib.xjdf.type.Shape;
import org.cip4.lib.xjdf.type.URI;
import org.cip4.lib.xjdf.type.XYPair;

import tools.jackson.databind.module.SimpleModule;

/**
 * Jackson 3 module that deserializes the XJDF value types correctly.
 *
 * <p>The XJDF value types in {@code org.cip4.lib.xjdf.type} are immutable: all fields are final and there are no
 * setters. Jackson 3 does not use final fields as mutators and cannot use the no-argument constructors to restore a
 * value, so without this module a deserialized value silently becomes the default of the type, for example an all
 * zero {@link Rectangle} or the identity {@link Matrix}. This module registers explicit deserializers that create the
 * values through their real constructors.</p>
 *
 * <p>Serialization is intentionally not customized, so the JSON shape of a value is the shape produced by the getters
 * of the value type and does not change when this module is added.</p>
 *
 * <p>The module is registered as a {@link java.util.ServiceLoader} service, so mappers that discover modules, for
 * example through {@code JsonMapper.builder().findAndAddModules()} or the Spring Boot 4 auto-configuration, pick it
 * up without configuration. Other mappers must register it explicitly with
 * {@code JsonMapper.builder().addModule(new XJdfValueModule())}.</p>
 *
 * <p>{@code org.cip4.lib.xjdf.type.IDREF} is not supported: it references another element of the document instead of
 * holding a value, so it cannot be restored from a detached JSON fragment.</p>
 */
public final class XJdfValueModule extends SimpleModule {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the module.
     */
    public XJdfValueModule() {
        super("XJdfValueModule");

        addDeserializer(XYPair.class, new XYPairDeserializer());
        addDeserializer(Matrix.class, new MatrixDeserializer());
        addDeserializer(Shape.class, new ShapeDeserializer());
        addDeserializer(Rectangle.class, new RectangleDeserializer());
        addDeserializer(DateTime.class, new DateTimeDeserializer());
        addDeserializer(Duration.class, new DurationDeserializer());
        addDeserializer(URI.class, new URIDeserializer());
        addDeserializer(IntegerList.class, new IntegerListDeserializer());
    }
}
