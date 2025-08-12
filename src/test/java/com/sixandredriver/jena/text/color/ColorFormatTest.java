package com.sixandredriver.jena.text.color;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for ColorFormat enumeration.
 * Tests cover all enum values, properties, and utility methods.
 */
@DisplayName("ColorFormat Tests")
class ColorFormatTest {
    
    @Nested
    @DisplayName("Enum Values Tests")
    class EnumValuesTests {
        
        @Test
        @DisplayName("Should have all expected enum values")
        void shouldHaveAllExpectedEnumValues() {
            ColorFormat[] expectedValues = {
                ColorFormat.HEX,
                ColorFormat.RGB,
                ColorFormat.RGBA,
                ColorFormat.HSL,
                ColorFormat.HSLA,
                ColorFormat.NAMED,
                ColorFormat.AUTO
            };
            
            ColorFormat[] actualValues = ColorFormat.values();
            
            assertEquals(expectedValues.length, actualValues.length);
            
            for (ColorFormat expected : expectedValues) {
                boolean found = false;
                for (ColorFormat actual : actualValues) {
                    if (expected == actual) {
                        found = true;
                        break;
                    }
                }
                assertTrue(found, "Expected enum value " + expected + " not found");
            }
        }
        
        @Test
        @DisplayName("Should be able to get enum by name")
        void shouldBeAbleToGetEnumByName() {
            assertEquals(ColorFormat.HEX, ColorFormat.valueOf("HEX"));
            assertEquals(ColorFormat.RGB, ColorFormat.valueOf("RGB"));
            assertEquals(ColorFormat.RGBA, ColorFormat.valueOf("RGBA"));
            assertEquals(ColorFormat.HSL, ColorFormat.valueOf("HSL"));
            assertEquals(ColorFormat.HSLA, ColorFormat.valueOf("HSLA"));
            assertEquals(ColorFormat.NAMED, ColorFormat.valueOf("NAMED"));
            assertEquals(ColorFormat.AUTO, ColorFormat.valueOf("AUTO"));
        }
    }
    
    @Nested
    @DisplayName("Display Name Tests")
    class DisplayNameTests {
        
        @Test
        @DisplayName("Should have correct display names")
        void shouldHaveCorrectDisplayNames() {
            assertEquals("Hexadecimal", ColorFormat.HEX.getDisplayName());
            assertEquals("RGB", ColorFormat.RGB.getDisplayName());
            assertEquals("RGBA", ColorFormat.RGBA.getDisplayName());
            assertEquals("HSL", ColorFormat.HSL.getDisplayName());
            assertEquals("HSLA", ColorFormat.HSLA.getDisplayName());
            assertEquals("Named", ColorFormat.NAMED.getDisplayName());
            assertEquals("Auto", ColorFormat.AUTO.getDisplayName());
        }
        
        @Test
        @DisplayName("Should have non-null display names")
        void shouldHaveNonNullDisplayNames() {
            for (ColorFormat format : ColorFormat.values()) {
                assertNotNull(format.getDisplayName());
                assertFalse(format.getDisplayName().trim().isEmpty());
            }
        }
    }
    
    @Nested
    @DisplayName("Description Tests")
    class DescriptionTests {
        
        @Test
        @DisplayName("Should have meaningful descriptions")
        void shouldHaveMeaningfulDescriptions() {
            assertTrue(ColorFormat.HEX.getDescription().contains("Hexadecimal"));
            assertTrue(ColorFormat.HEX.getDescription().contains("#FF0000"));
            
            assertTrue(ColorFormat.RGB.getDescription().contains("RGB"));
            assertTrue(ColorFormat.RGB.getDescription().contains("rgb("));
            
            assertTrue(ColorFormat.RGBA.getDescription().contains("RGBA"));
            assertTrue(ColorFormat.RGBA.getDescription().contains("alpha"));
            
            assertTrue(ColorFormat.HSL.getDescription().contains("HSL"));
            assertTrue(ColorFormat.HSL.getDescription().contains("hsl("));
            
            assertTrue(ColorFormat.HSLA.getDescription().contains("HSLA"));
            assertTrue(ColorFormat.HSLA.getDescription().contains("alpha"));
            
            assertTrue(ColorFormat.NAMED.getDescription().contains("Named"));
            assertTrue(ColorFormat.NAMED.getDescription().contains("red"));
            
            assertTrue(ColorFormat.AUTO.getDescription().contains("Auto"));
            assertTrue(ColorFormat.AUTO.getDescription().contains("detection"));
        }
        
        @Test
        @DisplayName("Should have non-null descriptions")
        void shouldHaveNonNullDescriptions() {
            for (ColorFormat format : ColorFormat.values()) {
                assertNotNull(format.getDescription());
                assertFalse(format.getDescription().trim().isEmpty());
            }
        }
    }
    
    @Nested
    @DisplayName("Alpha Support Tests")
    class AlphaSupportTests {
        
        @Test
        @DisplayName("Should correctly identify alpha supporting formats")
        void shouldCorrectlyIdentifyAlphaSupportingFormats() {
            assertTrue(ColorFormat.RGBA.supportsAlpha());
            assertTrue(ColorFormat.HSLA.supportsAlpha());
        }
        
        @Test
        @DisplayName("Should correctly identify non-alpha supporting formats")
        void shouldCorrectlyIdentifyNonAlphaSupportingFormats() {
            assertFalse(ColorFormat.HEX.supportsAlpha());
            assertFalse(ColorFormat.RGB.supportsAlpha());
            assertFalse(ColorFormat.HSL.supportsAlpha());
            assertFalse(ColorFormat.NAMED.supportsAlpha());
            assertFalse(ColorFormat.AUTO.supportsAlpha());
        }
    }
    
    @Nested
    @DisplayName("Function Based Tests")
    class FunctionBasedTests {
        
        @Test
        @DisplayName("Should correctly identify function-based formats")
        void shouldCorrectlyIdentifyFunctionBasedFormats() {
            assertTrue(ColorFormat.RGB.isFunctionBased());
            assertTrue(ColorFormat.RGBA.isFunctionBased());
            assertTrue(ColorFormat.HSL.isFunctionBased());
            assertTrue(ColorFormat.HSLA.isFunctionBased());
        }
        
        @Test
        @DisplayName("Should correctly identify non-function-based formats")
        void shouldCorrectlyIdentifyNonFunctionBasedFormats() {
            assertFalse(ColorFormat.HEX.isFunctionBased());
            assertFalse(ColorFormat.NAMED.isFunctionBased());
            assertFalse(ColorFormat.AUTO.isFunctionBased());
        }
    }
    
    @Nested
    @DisplayName("Format Characteristics Tests")
    class FormatCharacteristicsTests {
        
        @Test
        @DisplayName("Should have consistent format characteristics for RGB family")
        void shouldHaveConsistentFormatCharacteristicsForRgbFamily() {
            // RGB should be function-based but not support alpha
            assertTrue(ColorFormat.RGB.isFunctionBased());
            assertFalse(ColorFormat.RGB.supportsAlpha());
            
            // RGBA should be function-based and support alpha
            assertTrue(ColorFormat.RGBA.isFunctionBased());
            assertTrue(ColorFormat.RGBA.supportsAlpha());
        }
        
        @Test
        @DisplayName("Should have consistent format characteristics for HSL family")
        void shouldHaveConsistentFormatCharacteristicsForHslFamily() {
            // HSL should be function-based but not support alpha
            assertTrue(ColorFormat.HSL.isFunctionBased());
            assertFalse(ColorFormat.HSL.supportsAlpha());
            
            // HSLA should be function-based and support alpha
            assertTrue(ColorFormat.HSLA.isFunctionBased());
            assertTrue(ColorFormat.HSLA.supportsAlpha());
        }
        
        @Test
        @DisplayName("Should have consistent format characteristics for simple formats")
        void shouldHaveConsistentFormatCharacteristicsForSimpleFormats() {
            // HEX should not be function-based and not support alpha
            assertFalse(ColorFormat.HEX.isFunctionBased());
            assertFalse(ColorFormat.HEX.supportsAlpha());
            
            // NAMED should not be function-based and not support alpha
            assertFalse(ColorFormat.NAMED.isFunctionBased());
            assertFalse(ColorFormat.NAMED.supportsAlpha());
            
            // AUTO should not be function-based and not support alpha
            assertFalse(ColorFormat.AUTO.isFunctionBased());
            assertFalse(ColorFormat.AUTO.supportsAlpha());
        }
    }
    
    @Nested
    @DisplayName("Enum Behavior Tests")
    class EnumBehaviorTests {
        
        @Test
        @DisplayName("Should maintain enum ordering")
        void shouldMaintainEnumOrdering() {
            ColorFormat[] values = ColorFormat.values();
            
            assertEquals(ColorFormat.HEX, values[0]);
            assertEquals(ColorFormat.RGB, values[1]);
            assertEquals(ColorFormat.RGBA, values[2]);
            assertEquals(ColorFormat.HSL, values[3]);
            assertEquals(ColorFormat.HSLA, values[4]);
            assertEquals(ColorFormat.NAMED, values[5]);
            assertEquals(ColorFormat.AUTO, values[6]);
        }
        
        @Test
        @DisplayName("Should support enum comparison")
        void shouldSupportEnumComparison() {
            assertTrue(ColorFormat.HEX.ordinal() < ColorFormat.RGB.ordinal());
            assertTrue(ColorFormat.RGB.ordinal() < ColorFormat.RGBA.ordinal());
            assertTrue(ColorFormat.HSL.ordinal() < ColorFormat.HSLA.ordinal());
            assertTrue(ColorFormat.NAMED.ordinal() < ColorFormat.AUTO.ordinal());
        }
        
        @Test
        @DisplayName("Should have consistent toString")
        void shouldHaveConsistentToString() {
            assertEquals("HEX", ColorFormat.HEX.toString());
            assertEquals("RGB", ColorFormat.RGB.toString());
            assertEquals("RGBA", ColorFormat.RGBA.toString());
            assertEquals("HSL", ColorFormat.HSL.toString());
            assertEquals("HSLA", ColorFormat.HSLA.toString());
            assertEquals("NAMED", ColorFormat.NAMED.toString());
            assertEquals("AUTO", ColorFormat.AUTO.toString());
        }
        
        @Test
        @DisplayName("Should handle switch statements properly")
        void shouldHandleSwitchStatementsProperly() {
            for (ColorFormat format : ColorFormat.values()) {
                String result = switch (format) {
                    case HEX -> "hex";
                    case RGB -> "rgb";
                    case RGBA -> "rgba";
                    case HSL -> "hsl";
                    case HSLA -> "hsla";
                    case NAMED -> "named";
                    case AUTO -> "auto";
                };
                
                assertNotNull(result);
                assertFalse(result.isEmpty());
            }
        }
    }
    
    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {
        
        @Test
        @DisplayName("Should handle valueOf with invalid name")
        void shouldHandleValueOfWithInvalidName() {
            assertThrows(IllegalArgumentException.class, () ->
                ColorFormat.valueOf("INVALID"));
        }
        
        @Test
        @DisplayName("Should handle valueOf with null name")
        void shouldHandleValueOfWithNullName() {
            assertThrows(NullPointerException.class, () ->
                ColorFormat.valueOf(null));
        }
        
        @Test
        @DisplayName("Should handle valueOf with case-sensitive names")
        void shouldHandleValueOfWithCaseSensitiveNames() {
            assertThrows(IllegalArgumentException.class, () ->
                ColorFormat.valueOf("hex")); // lowercase should fail
            
            assertThrows(IllegalArgumentException.class, () ->
                ColorFormat.valueOf("Hex")); // mixed case should fail
        }
    }
}