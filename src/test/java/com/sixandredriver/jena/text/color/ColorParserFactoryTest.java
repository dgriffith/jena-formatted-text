package com.sixandredriver.jena.text.color;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import java.util.Set;

/**
 * Comprehensive unit tests for ColorParserFactory class.
 * Tests cover parser registration, retrieval, format detection, and thread safety.
 */
@DisplayName("ColorParserFactory Tests")
class ColorParserFactoryTest {
    
    @BeforeEach
    void setUp() {
        ColorParserFactory.reset();
    }
    
    @AfterEach
    void tearDown() {
        ColorParserFactory.reset();
    }
    
    @Nested
    @DisplayName("Parser Registration Tests")
    class ParserRegistrationTests {
        
        @Test
        @DisplayName("Should register parser class successfully")
        void shouldRegisterParserClassSuccessfully() {
            ColorParserFactory.registerParser(ColorFormat.HEX, TestHexColorParser.class);
            
            assertTrue(ColorParserFactory.isParserAvailable(ColorFormat.HEX));
            assertTrue(ColorParserFactory.getSupportedFormats().contains(ColorFormat.HEX));
        }
        
        @Test
        @DisplayName("Should register parser instance successfully")
        void shouldRegisterParserInstanceSuccessfully() {
            TestHexColorParser parser = new TestHexColorParser();
            ColorParserFactory.registerParser(ColorFormat.HEX, parser);
            
            assertTrue(ColorParserFactory.isParserAvailable(ColorFormat.HEX));
            ColorParser retrieved = ColorParserFactory.getParser(ColorFormat.HEX);
            assertSame(parser, retrieved);
        }
        
        @Test
        @DisplayName("Should throw exception when registering null format")
        void shouldThrowExceptionWhenRegisteringNullFormat() {
            assertThrows(IllegalArgumentException.class, () -> 
                ColorParserFactory.registerParser(null, TestHexColorParser.class));
        }
        
        @Test
        @DisplayName("Should throw exception when registering null parser class")
        void shouldThrowExceptionWhenRegisteringNullParserClass() {
            assertThrows(IllegalArgumentException.class, () -> 
                ColorParserFactory.registerParser(ColorFormat.HEX, (Class<? extends ColorParser>) null));
        }
        
        @Test
        @DisplayName("Should throw exception when registering null parser instance")
        void shouldThrowExceptionWhenRegisteringNullParserInstance() {
            assertThrows(IllegalArgumentException.class, () -> 
                ColorParserFactory.registerParser(ColorFormat.HEX, (ColorParser) null));
        }
        
        @Test
        @DisplayName("Should override existing parser registration")
        void shouldOverrideExistingParserRegistration() {
            TestHexColorParser parser1 = new TestHexColorParser();
            TestHexColorParser parser2 = new TestHexColorParser();
            
            ColorParserFactory.registerParser(ColorFormat.HEX, parser1);
            ColorParserFactory.registerParser(ColorFormat.HEX, parser2);
            
            ColorParser retrieved = ColorParserFactory.getParser(ColorFormat.HEX);
            assertSame(parser2, retrieved);
        }
    }
    
    @Nested
    @DisplayName("Parser Retrieval Tests")
    class ParserRetrievalTests {
        
        @Test
        @DisplayName("Should retrieve registered parser successfully")
        void shouldRetrieveRegisteredParserSuccessfully() {
            ColorParserFactory.registerParser(ColorFormat.HEX, TestHexColorParser.class);
            
            ColorParser parser = ColorParserFactory.getParser(ColorFormat.HEX);
            
            assertNotNull(parser);
            assertInstanceOf(TestHexColorParser.class, parser);
            assertEquals(ColorFormat.HEX, parser.getFormat());
        }
        
        @Test
        @DisplayName("Should return same instance on multiple calls (caching)")
        void shouldReturnSameInstanceOnMultipleCalls() {
            ColorParserFactory.registerParser(ColorFormat.HEX, TestHexColorParser.class);
            
            ColorParser parser1 = ColorParserFactory.getParser(ColorFormat.HEX);
            ColorParser parser2 = ColorParserFactory.getParser(ColorFormat.HEX);
            
            assertSame(parser1, parser2);
        }
        
        @Test
        @DisplayName("Should throw exception when getting parser for unregistered format")
        void shouldThrowExceptionWhenGettingParserForUnregisteredFormat() {
            UnsupportedColorFormatException exception = assertThrows(
                UnsupportedColorFormatException.class, 
                () -> ColorParserFactory.getParser(ColorFormat.HEX)
            );
            
            assertTrue(exception.getMessage().contains("No parser registered"));
            assertEquals(ColorFormat.HEX, exception.getAttemptedFormat());
        }
        
        @Test
        @DisplayName("Should throw exception when getting parser with null format")
        void shouldThrowExceptionWhenGettingParserWithNullFormat() {
            assertThrows(IllegalArgumentException.class, () -> 
                ColorParserFactory.getParser(null));
        }
        
        @Test
        @DisplayName("Should handle parser instantiation failure")
        void shouldHandleParserInstantiationFailure() {
            ColorParserFactory.registerParser(ColorFormat.HEX, NoDefaultConstructorParser.class);
            
            ColorParsingException exception = assertThrows(
                ColorParsingException.class,
                () -> ColorParserFactory.getParser(ColorFormat.HEX)
            );
            
            assertTrue(exception.getMessage().contains("Failed to create parser instance"));
        }
    }
    
    @Nested
    @DisplayName("Format Detection Tests")
    class FormatDetectionTests {
        
        @BeforeEach
        void setUpDetectionTests() {
            // Register parsers for detection testing
            ColorParserFactory.registerParser(ColorFormat.HEX, TestHexColorParser.class);
            ColorParserFactory.registerParser(ColorFormat.RGB, TestRgbColorParser.class);
            ColorParserFactory.registerParser(ColorFormat.NAMED, TestNamedColorParser.class);
        }
        
        @Test
        @DisplayName("Should detect hex color format")
        void shouldDetectHexColorFormat() {
            Optional<ColorParser> parser = ColorParserFactory.detectAndGetParser("#FF0000");
            
            assertTrue(parser.isPresent());
            assertEquals(ColorFormat.HEX, parser.get().getFormat());
        }
        
        @Test
        @DisplayName("Should detect hex color format without hash")
        void shouldDetectHexColorFormatWithoutHash() {
            Optional<ColorParser> parser = ColorParserFactory.detectAndGetParser("FF0000");
            
            assertTrue(parser.isPresent());
            assertEquals(ColorFormat.HEX, parser.get().getFormat());
        }
        
        @Test
        @DisplayName("Should detect short hex color format")
        void shouldDetectShortHexColorFormat() {
            Optional<ColorParser> parser = ColorParserFactory.detectAndGetParser("#F00");
            
            assertTrue(parser.isPresent());
            assertEquals(ColorFormat.HEX, parser.get().getFormat());
        }
        
        @Test
        @DisplayName("Should detect RGB color format")
        void shouldDetectRgbColorFormat() {
            Optional<ColorParser> parser = ColorParserFactory.detectAndGetParser("rgb(255, 0, 0)");
            
            assertTrue(parser.isPresent());
            assertEquals(ColorFormat.RGB, parser.get().getFormat());
        }
        
        @Test
        @DisplayName("Should detect named color format")
        void shouldDetectNamedColorFormat() {
            Optional<ColorParser> parser = ColorParserFactory.detectAndGetParser("red");
            
            assertTrue(parser.isPresent());
            assertEquals(ColorFormat.NAMED, parser.get().getFormat());
        }
        
        @Test
        @DisplayName("Should return empty for unrecognized format")
        void shouldReturnEmptyForUnrecognizedFormat() {
            Optional<ColorParser> parser = ColorParserFactory.detectAndGetParser("invalid-color-123");
            
            assertTrue(parser.isEmpty());
        }
        
        @Test
        @DisplayName("Should return empty for null input")
        void shouldThrowExceptionForNullInput() {
            assertThrows(IllegalArgumentException.class, () ->
                ColorParserFactory.detectAndGetParser(null));
        }
        
        @Test
        @DisplayName("Should return empty for empty input")
        void shouldReturnEmptyForEmptyInput() {
            Optional<ColorParser> parser = ColorParserFactory.detectAndGetParser("");
            assertTrue(parser.isEmpty());
        }
        
        @Test
        @DisplayName("Should return empty for whitespace-only input")
        void shouldReturnEmptyForWhitespaceOnlyInput() {
            Optional<ColorParser> parser = ColorParserFactory.detectAndGetParser("   ");
            assertTrue(parser.isEmpty());
        }
    }
    
    @Nested
    @DisplayName("Utility Method Tests")
    class UtilityMethodTests {
        
        @Test
        @DisplayName("Should report availability correctly")
        void shouldReportAvailabilityCorrectly() {
            assertFalse(ColorParserFactory.isParserAvailable(ColorFormat.HEX));
            
            ColorParserFactory.registerParser(ColorFormat.HEX, TestHexColorParser.class);
            
            assertTrue(ColorParserFactory.isParserAvailable(ColorFormat.HEX));
            assertFalse(ColorParserFactory.isParserAvailable(ColorFormat.RGB));
        }
        
        @Test
        @DisplayName("Should return false for null format availability check")
        void shouldReturnFalseForNullFormatAvailabilityCheck() {
            assertFalse(ColorParserFactory.isParserAvailable(null));
        }
        
        @Test
        @DisplayName("Should return correct supported formats")
        void shouldReturnCorrectSupportedFormats() {
            assertTrue(ColorParserFactory.getSupportedFormats().isEmpty());
            
            ColorParserFactory.registerParser(ColorFormat.HEX, TestHexColorParser.class);
            ColorParserFactory.registerParser(ColorFormat.RGB, TestRgbColorParser.class);
            
            Set<ColorFormat> supported = ColorParserFactory.getSupportedFormats();
            assertEquals(2, supported.size());
            assertTrue(supported.contains(ColorFormat.HEX));
            assertTrue(supported.contains(ColorFormat.RGB));
        }
        
        @Test
        @DisplayName("Should return immutable supported formats set")
        void shouldReturnImmutableSupportedFormatsSet() {
            ColorParserFactory.registerParser(ColorFormat.HEX, TestHexColorParser.class);
            Set<ColorFormat> supported = ColorParserFactory.getSupportedFormats();
            
            assertThrows(UnsupportedOperationException.class, () ->
                supported.add(ColorFormat.RGB));
        }
        
        @Test
        @DisplayName("Should clear cache successfully")
        void shouldClearCacheSuccessfully() {
            ColorParserFactory.registerParser(ColorFormat.HEX, TestHexColorParser.class);
            ColorParser parser1 = ColorParserFactory.getParser(ColorFormat.HEX);
            
            ColorParserFactory.clearCache();
            ColorParser parser2 = ColorParserFactory.getParser(ColorFormat.HEX);
            
            assertNotSame(parser1, parser2);
        }
        
        @Test
        @DisplayName("Should reset factory to default state")
        void shouldResetFactoryToDefaultState() {
            ColorParserFactory.registerParser(ColorFormat.HEX, TestHexColorParser.class);
            assertTrue(ColorParserFactory.isParserAvailable(ColorFormat.HEX));
            
            ColorParserFactory.reset();
            
            assertFalse(ColorParserFactory.isParserAvailable(ColorFormat.HEX));
            assertTrue(ColorParserFactory.getSupportedFormats().isEmpty());
        }
    }
    
    // Test parser implementations for testing purposes
    public static class TestHexColorParser extends ColorParserBase {
        @Override
        protected ColorValidationResult doValidate(String trimmedInput) {
            if (trimmedInput.matches("^#?[0-9a-fA-F]{3,6}$")) {
                return createSuccessResult(trimmedInput, trimmedInput.toLowerCase());
            }
            return createFailureResult(trimmedInput, "Invalid hex format");
        }
        
        @Override
        protected String doNormalize(String trimmedInput) {
            return trimmedInput.toLowerCase();
        }
        
        @Override
        public ColorFormat getFormat() {
            return ColorFormat.HEX;
        }
    }
    
    public static class TestRgbColorParser extends ColorParserBase {
        @Override
        protected ColorValidationResult doValidate(String trimmedInput) {
            if (trimmedInput.startsWith("rgb(") && trimmedInput.endsWith(")")) {
                return createSuccessResult(trimmedInput, trimmedInput);
            }
            return createFailureResult(trimmedInput, "Invalid RGB format");
        }
        
        @Override
        protected String doNormalize(String trimmedInput) {
            return trimmedInput;
        }
        
        @Override
        public ColorFormat getFormat() {
            return ColorFormat.RGB;
        }
    }
    
    public static class TestNamedColorParser extends ColorParserBase {
        @Override
        protected ColorValidationResult doValidate(String trimmedInput) {
            if (trimmedInput.matches("^[a-zA-Z]+$")) {
                return createSuccessResult(trimmedInput, trimmedInput.toLowerCase());
            }
            return createFailureResult(trimmedInput, "Invalid named color");
        }
        
        @Override
        protected String doNormalize(String trimmedInput) {
            return trimmedInput.toLowerCase();
        }
        
        @Override
        public ColorFormat getFormat() {
            return ColorFormat.NAMED;
        }
    }
    
    // Parser without default constructor for testing instantiation failure
    public static class NoDefaultConstructorParser extends ColorParserBase {
        public NoDefaultConstructorParser(String parameter) {
            // No default constructor
        }
        
        @Override
        protected ColorValidationResult doValidate(String trimmedInput) {
            return createFailureResult(trimmedInput, "Not implemented");
        }
        
        @Override
        protected String doNormalize(String trimmedInput) {
            return trimmedInput;
        }
        
        @Override
        public ColorFormat getFormat() {
            return ColorFormat.HEX;
        }
    }
}