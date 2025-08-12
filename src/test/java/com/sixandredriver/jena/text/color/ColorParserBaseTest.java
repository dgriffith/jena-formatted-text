package com.sixandredriver.jena.text.color;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for ColorParserBase abstract class.
 * Tests template method implementations, error handling, and base functionality.
 */
@DisplayName("ColorParserBase Tests")
class ColorParserBaseTest {
    
    @Nested
    @DisplayName("Template Method Tests")
    class TemplateMethodTests {
        
        @Test
        @DisplayName("Should delegate parse to validate and return result")
        void shouldDelegateParseToValidateAndReturnResult() {
            TestColorParser parser = new TestColorParser();
            parser.setShouldReturnValid(true);
            parser.setNormalizedValue("#ff0000");
            
            ColorValidationResult result = parser.parse("#FF0000");
            
            assertTrue(result.isValid());
            assertEquals("#FF0000", result.getOriginalInput());
            assertEquals("#ff0000", result.getNormalizedValue().orElse(null));
        }
        
        @Test
        @DisplayName("Should return failure result when validation fails")
        void shouldReturnFailureResultWhenValidationFails() {
            TestColorParser parser = new TestColorParser();
            parser.setShouldReturnValid(false);
            parser.setErrorMessage("Invalid color");
            
            ColorValidationResult result = parser.parse("invalid");
            
            assertFalse(result.isValid());
            assertEquals("invalid", result.getOriginalInput());
            assertEquals("Invalid color", result.getErrorMessage().orElse(null));
        }
        
        @Test
        @DisplayName("Should throw exception when parse input is null")
        void shouldThrowExceptionWhenParseInputIsNull() {
            TestColorParser parser = new TestColorParser();
            
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                parser.parse(null));
            
            assertEquals("Color input cannot be null", exception.getMessage());
        }
    }
    
    @Nested
    @DisplayName("Validation Method Tests")
    class ValidationMethodTests {
        
        @Test
        @DisplayName("Should trim input and delegate to doValidate")
        void shouldTrimInputAndDelegateToDoValidate() {
            TestColorParser parser = new TestColorParser();
            parser.setShouldReturnValid(true);
            parser.setNormalizedValue("#ff0000");
            
            ColorValidationResult result = parser.validate("  #FF0000  ");
            
            assertTrue(result.isValid());
            assertEquals("  #FF0000  ", result.getOriginalInput());
            assertEquals("#ff0000", result.getNormalizedValue().orElse(null));
            // Verify trimmed input was passed to doValidate
            assertEquals("#FF0000", parser.getLastTrimmedInput());
        }
        
        @Test
        @DisplayName("Should return failure for empty input")
        void shouldReturnFailureForEmptyInput() {
            TestColorParser parser = new TestColorParser();
            
            ColorValidationResult result = parser.validate("");
            
            assertFalse(result.isValid());
            assertEquals("", result.getOriginalInput());
            assertEquals("Color input cannot be empty", result.getErrorMessage().orElse(null));
        }
        
        @Test
        @DisplayName("Should return failure for whitespace-only input")
        void shouldReturnFailureForWhitespaceOnlyInput() {
            TestColorParser parser = new TestColorParser();
            
            ColorValidationResult result = parser.validate("   ");
            
            assertFalse(result.isValid());
            assertEquals("   ", result.getOriginalInput());
            assertEquals("Color input cannot be empty", result.getErrorMessage().orElse(null));
        }
        
        @Test
        @DisplayName("Should handle ColorParsingException from doValidate")
        void shouldHandleColorParsingExceptionFromDoValidate() {
            TestColorParser parser = new TestColorParser();
            parser.setShouldThrowException(true);
            parser.setExceptionToThrow(new InvalidColorFormatException("Invalid hex format"));
            
            ColorValidationResult result = parser.validate("#GGG");
            
            assertFalse(result.isValid());
            assertEquals("#GGG", result.getOriginalInput());
            assertEquals("Invalid hex format", result.getErrorMessage().orElse(null));
            assertTrue(result.getCause().isPresent());
            assertInstanceOf(InvalidColorFormatException.class, result.getCause().get());
        }
        
        @Test
        @DisplayName("Should handle unexpected exception from doValidate")
        void shouldHandleUnexpectedExceptionFromDoValidate() {
            TestColorParser parser = new TestColorParser();
            parser.setShouldThrowException(true);
            parser.setExceptionToThrow(new NullPointerException("Unexpected error"));
            
            ColorValidationResult result = parser.validate("#FF0000");
            
            assertFalse(result.isValid());
            assertEquals("#FF0000", result.getOriginalInput());
            assertTrue(result.getErrorMessage().orElse("").contains("Unexpected error during validation"));
            assertTrue(result.getCause().isPresent());
            assertInstanceOf(NullPointerException.class, result.getCause().get());
        }
        
        @Test
        @DisplayName("Should throw exception when validate input is null")
        void shouldThrowExceptionWhenValidateInputIsNull() {
            TestColorParser parser = new TestColorParser();
            
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                parser.validate(null));
            
            assertEquals("Color input cannot be null", exception.getMessage());
        }
    }
    
    @Nested
    @DisplayName("Normalization Method Tests")
    class NormalizationMethodTests {
        
        @Test
        @DisplayName("Should trim input and delegate to doNormalize")
        void shouldTrimInputAndDelegateToDoNormalize() {
            TestColorParser parser = new TestColorParser();
            parser.setNormalizedValue("#ff0000");
            
            String result = parser.normalize("  #FF0000  ");
            
            assertEquals("#ff0000", result);
            assertEquals("#FF0000", parser.getLastNormalizedInput());
        }
        
        @Test
        @DisplayName("Should throw exception for empty input")
        void shouldThrowExceptionForEmptyInput() {
            TestColorParser parser = new TestColorParser();
            
            InvalidColorFormatException exception = assertThrows(InvalidColorFormatException.class, () ->
                parser.normalize(""));
            
            assertTrue(exception.getMessage().contains("Color input cannot be empty"));
            assertEquals("", exception.getInputValue());
            assertEquals(ColorFormat.HEX, exception.getAttemptedFormat());
        }
        
        @Test
        @DisplayName("Should throw exception for whitespace-only input")
        void shouldThrowExceptionForWhitespaceOnlyInput() {
            TestColorParser parser = new TestColorParser();
            
            InvalidColorFormatException exception = assertThrows(InvalidColorFormatException.class, () ->
                parser.normalize("   "));
            
            assertTrue(exception.getMessage().contains("Color input cannot be empty"));
            assertEquals("   ", exception.getInputValue());
        }
        
        @Test
        @DisplayName("Should re-throw ColorParsingException from doNormalize")
        void shouldReThrowColorParsingExceptionFromDoNormalize() {
            TestColorParser parser = new TestColorParser();
            ColorNormalizationException originalException = new ColorNormalizationException("Normalization failed");
            parser.setShouldThrowNormalizationException(true);
            parser.setNormalizationExceptionToThrow(originalException);
            
            ColorNormalizationException exception = assertThrows(ColorNormalizationException.class, () ->
                parser.normalize("#FF0000"));
            
            assertSame(originalException, exception);
        }
        
        @Test
        @DisplayName("Should wrap unexpected exception from doNormalize")
        void shouldWrapUnexpectedExceptionFromDoNormalize() {
            TestColorParser parser = new TestColorParser();
            parser.setShouldThrowNormalizationException(true);
            parser.setNormalizationExceptionToThrow(new RuntimeException("Unexpected"));
            
            ColorNormalizationException exception = assertThrows(ColorNormalizationException.class, () ->
                parser.normalize("#FF0000"));
            
            assertTrue(exception.getMessage().contains("Unexpected error during normalization"));
            assertEquals("#FF0000", exception.getInputValue());
            assertEquals(ColorFormat.HEX, exception.getAttemptedFormat());
            assertInstanceOf(RuntimeException.class, exception.getCause());
        }
        
        @Test
        @DisplayName("Should throw exception when normalize input is null")
        void shouldThrowExceptionWhenNormalizeInputIsNull() {
            TestColorParser parser = new TestColorParser();
            
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                parser.normalize(null));
            
            assertEquals("Color input cannot be null", exception.getMessage());
        }
    }
    
    @Nested
    @DisplayName("Support Method Tests")
    class SupportMethodTests {
        
        @Test
        @DisplayName("Should support own format")
        void shouldSupportOwnFormat() {
            TestColorParser parser = new TestColorParser();
            
            assertTrue(parser.supports(ColorFormat.HEX));
        }
        
        @Test
        @DisplayName("Should not support other formats")
        void shouldNotSupportOtherFormats() {
            TestColorParser parser = new TestColorParser();
            
            assertFalse(parser.supports(ColorFormat.RGB));
            assertFalse(parser.supports(ColorFormat.HSL));
            assertFalse(parser.supports(ColorFormat.NAMED));
        }
        
        @Test
        @DisplayName("Should return format description")
        void shouldReturnFormatDescription() {
            TestColorParser parser = new TestColorParser();
            
            String description = parser.getFormatDescription();
            
            assertEquals(ColorFormat.HEX.getDescription(), description);
        }
    }
    
    @Nested
    @DisplayName("Utility Method Tests")
    class UtilityMethodTests {
        
        @Test
        @DisplayName("Should create success result with correct format")
        void shouldCreateSuccessResultWithCorrectFormat() {
            TestColorParser parser = new TestColorParser();
            
            ColorValidationResult result = parser.createSuccessResult("#FF0000", "#ff0000");
            
            assertTrue(result.isValid());
            assertEquals("#FF0000", result.getOriginalInput());
            assertEquals("#ff0000", result.getNormalizedValue().orElse(null));
            assertEquals(ColorFormat.HEX, result.getDetectedFormat().orElse(null));
        }
        
        @Test
        @DisplayName("Should create failure result")
        void shouldCreateFailureResult() {
            TestColorParser parser = new TestColorParser();
            
            ColorValidationResult result = parser.createFailureResult("invalid", "Error message");
            
            assertFalse(result.isValid());
            assertEquals("invalid", result.getOriginalInput());
            assertEquals("Error message", result.getErrorMessage().orElse(null));
        }
        
        @Test
        @DisplayName("Should create failure result with cause")
        void shouldCreateFailureResultWithCause() {
            TestColorParser parser = new TestColorParser();
            RuntimeException cause = new RuntimeException("Root cause");
            
            ColorValidationResult result = parser.createFailureResult("invalid", "Error message", cause);
            
            assertFalse(result.isValid());
            assertEquals("invalid", result.getOriginalInput());
            assertEquals("Error message", result.getErrorMessage().orElse(null));
            assertEquals(cause, result.getCause().orElse(null));
        }
    }
    
    @Nested
    @DisplayName("Object Method Tests")
    class ObjectMethodTests {
        
        @Test
        @DisplayName("Should be equal when formats match")
        void shouldBeEqualWhenFormatsMatch() {
            TestColorParser parser1 = new TestColorParser();
            TestColorParser parser2 = new TestColorParser();
            
            assertEquals(parser1, parser2);
            assertEquals(parser1.hashCode(), parser2.hashCode());
        }
        
        @Test
        @DisplayName("Should not be equal when formats differ")
        void shouldNotBeEqualWhenFormatsDiffer() {
            TestColorParser hexParser = new TestColorParser();
            TestRgbColorParser rgbParser = new TestRgbColorParser();
            
            assertNotEquals(hexParser, rgbParser);
        }
        
        @Test
        @DisplayName("Should have consistent toString")
        void shouldHaveConsistentToString() {
            TestColorParser parser = new TestColorParser();
            
            String toString = parser.toString();
            
            assertTrue(toString.contains("TestColorParser"));
            assertTrue(toString.contains("HEX"));
        }
    }
    
    // Test implementation of ColorParserBase for testing purposes
    public static class TestColorParser extends ColorParserBase {
        private boolean shouldReturnValid = false;
        private String normalizedValue = null;
        private String errorMessage = null;
        private boolean shouldThrowException = false;
        private RuntimeException exceptionToThrow = null;
        private boolean shouldThrowNormalizationException = false;
        private RuntimeException normalizationExceptionToThrow = null;
        private String lastTrimmedInput = null;
        private String lastNormalizedInput = null;
        
        @Override
        protected ColorValidationResult doValidate(String trimmedInput) {
            this.lastTrimmedInput = trimmedInput;
            
            if (shouldThrowException) {
                throw exceptionToThrow;
            }
            
            if (shouldReturnValid) {
                return createSuccessResult(trimmedInput, normalizedValue);
            } else {
                return createFailureResult(trimmedInput, errorMessage);
            }
        }
        
        @Override
        protected String doNormalize(String trimmedInput) {
            this.lastNormalizedInput = trimmedInput;
            
            if (shouldThrowNormalizationException) {
                throw normalizationExceptionToThrow;
            }
            
            return normalizedValue;
        }
        
        @Override
        public ColorFormat getFormat() {
            return ColorFormat.HEX;
        }
        
        // Test configuration methods
        public void setShouldReturnValid(boolean shouldReturnValid) {
            this.shouldReturnValid = shouldReturnValid;
        }
        
        public void setNormalizedValue(String normalizedValue) {
            this.normalizedValue = normalizedValue;
        }
        
        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
        
        public void setShouldThrowException(boolean shouldThrowException) {
            this.shouldThrowException = shouldThrowException;
        }
        
        public void setExceptionToThrow(RuntimeException exceptionToThrow) {
            this.exceptionToThrow = exceptionToThrow;
        }
        
        public void setShouldThrowNormalizationException(boolean shouldThrowNormalizationException) {
            this.shouldThrowNormalizationException = shouldThrowNormalizationException;
        }
        
        public void setNormalizationExceptionToThrow(RuntimeException normalizationExceptionToThrow) {
            this.normalizationExceptionToThrow = normalizationExceptionToThrow;
        }
        
        public String getLastTrimmedInput() {
            return lastTrimmedInput;
        }
        
        public String getLastNormalizedInput() {
            return lastNormalizedInput;
        }
    }
    
    // Another test parser for equality testing
    public static class TestRgbColorParser extends ColorParserBase {
        @Override
        protected ColorValidationResult doValidate(String trimmedInput) {
            return createSuccessResult(trimmedInput, trimmedInput);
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
}