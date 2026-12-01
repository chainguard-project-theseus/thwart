package dev.chainguard.thwart.migrate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.attoparser.MarkupParser;
import org.junit.jupiter.api.Test;

/**
 * attoparser's jar ships no {@code META-INF/maven} descriptor, so this module supplies one for the
 * shaded jar and SBOM scanners can list attoparser. It must name the attoparser the build
 * actually bundles.
 */
class BundledDescriptorTest {

  private static final String DESCRIPTOR =
      "META-INF/maven/org.attoparser/attoparser/pom.properties";

  @Test
  void attoparserDescriptorNamesTheBundledVersion() throws IOException {
    Properties descriptor = new Properties();
    try (InputStream in = getClass().getClassLoader().getResourceAsStream(DESCRIPTOR)) {
      assertNotNull(in, DESCRIPTOR + " is missing");
      descriptor.load(in);
    }
    assertEquals("org.attoparser", descriptor.getProperty("groupId"));
    assertEquals("attoparser", descriptor.getProperty("artifactId"));

    String bundled = MarkupParser.class.getPackage().getImplementationVersion();
    assertNotNull(bundled, "attoparser's manifest has no Implementation-Version");
    assertEquals(bundled, descriptor.getProperty("version"));
  }
}
