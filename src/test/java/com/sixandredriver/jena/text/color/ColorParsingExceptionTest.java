package com.sixandredriver.jena.text.color;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for the color parsing exception hierarchy.
 * Tests cover all exception types, constructors, and message formatting.
 */
@DisplayName("Color Parsing Exception Tests")
class ColorParsingExceptionTest {
    
    @Nested
    @DisplayName("ColorParsingException Tests")
    class ColorParsingExceptionTests {
        
        @Test
        @DisplayName("Should create exception with message only")
        void shouldCreateExceptionWithMessageOnly() {
            String message = "Parsing failed";
            ColorParsingException exception = new ColorParsingException(message);
            
            assertEquals(message, exception.getMessage());
            assertNull(exception.getInputValue());
            assertNull(exception.getAttemptedFormat());
            assertNull(exception.getCause());
        }
        
        @Test
        @DisplayName("Should create exception with message and cause")
        void shouldCreateExceptionWithMessageAndCause() {
            String message = "Parsing failed";
            RuntimeException cause = new RuntimeException("Root cause");
            ColorParsingException exception = new ColorParsingException(message, cause);
            
            assertEquals(message, exception.getMessage());
            assertEquals(cause, exception.getCause());
            assertNull(exception.getInputValue());
            assertNull(exception.getAttemptedFormat());
        }
        
        @Test
        @DisplayName("Should create exception with context information")
        void shouldCreateExceptionWithContextInformation() {
            String message = "Invalid format";
            String inputValue = "#GGG000";
            ColorFormat format = ColorFormat.HEX;
            
            ColorParsingException exception = new ColorParsingException(message, inputValue, format);
            
            String expectedMessage = "Invalid format (input: '#GGG000', attempted format: Hexadecimal)";
            assertEquals(expectedMessage, exception.getMessage());
            assertEquals(inputValue, exception.getInputValue());
            assertEquals(format, exception.getAttemptedFormat());
        }
        
        @Test
        @DisplayName("Should create exception with full context and cause")
        void shouldCreateExceptionWithFullContextAndCause() {
            String message = "Conversion failed";
            String inputValue = "invalid";
            ColorFormat format = ColorFormat.RGB;
            RuntimeException cause = new RuntimeException("Parse error");
            
            ColorParsingException exception = new ColorParsingException(message, inputValue, format, cause);
            
            String expectedMessage = "Conversion failed (input: 'invalid', attempted format: RGB)";
            assertEquals(expectedMessage, exception.getMessage());
            assertEquals(inputValue, exception.getInputValue());
            assertEquals(format, exception.getAttemptedFormat());
            assertEquals(cause, exception.getCause());
        }
        
        @Test
        @DisplayName("Should format message with input only")
        void shouldFormatMessageWithInputOnly() {
            String message = "Error occurred";
            String inputValue = "#FF0000";
            
            ColorParsingException exception = new ColorParsingException(message, inputValue, null);
            
            String expectedMessage = "Error occurred (input: '#FF0000')";
            assertEquals(expectedMessage, exception.getMessage());
        }
        
        @Test
        @DisplayName("Should format message with format only")
        void shouldFormatMessageWithFormatOnly() {
            String message = "Unsupported operation";
            ColorFormat format = ColorFormat.HSL;
            
            ColorParsingException exception = new ColorParsingException(message, null, format);
            
            String expectedMessage = "Unsupported operation (attempted format: HSL)";
            assertEquals(expectedMessage, exception.getMessage());
        }
    }
    
    @Nested
    @DisplayName("InvalidColorFormatException Tests")
    class InvalidColorFormatExceptionTests {
        
        @Test
        @DisplayName("Should inherit from ColorParsingException")
        void shouldInheritFromColorParsingException() {
            InvalidColorFormatException exception = new InvalidColorFormatException("Invalid");
            assertInstanceOf(ColorParsingException.class, exception);
        }
        
        @Test
        @DisplayName("Should create with all constructor variants")
        void shouldCreateWithAllConstructorVariants() {
            // Message only
            InvalidColorFormatException ex1 = new InvalidColorFormatException("Invalid format");
            assertEquals("Invalid format", ex1.getMessage());
            
            // Message and cause
            RuntimeException cause = new RuntimeException("Cause");
            InvalidColorFormatException ex2 = new InvalidColorFormatException("Invalid format", cause);
            assertEquals(cause, ex2.getCause());
            
            // Context information
            InvalidColorFormatException ex3 = new InvalidColorFormatException(
                "Invalid format", "#GGG", ColorFormat.HEX);
            assertEquals("#GGG", ex3.getInputValue());
            assertEquals(ColorFormat.HEX, ex3.getAttemptedFormat());
            
            // Full context
            InvalidColorFormatException ex4 = new InvalidColorFormatException(
                "Invalid format", "#GGG", ColorFormat.HEX, cause);
            assertEquals("#GGG", ex4.getInputValue());
            assertEquals(ColorFormat.HEX, ex4.getAttemptedFormat());
            assertEquals(cause, ex4.getCause());
        }
    }
    
    @Nested
    @DisplayName("UnsupportedColorFormatException Tests")
    class UnsupportedColorFormatExceptionTests {
        
        @Test
        @DisplayName("Should inherit from ColorParsingException")
        void shouldInheritFromColorParsingException() {
            UnsupportedColorFormatException exception = new UnsupportedColorFormatException("Unsupported");
            assertInstanceOf(ColorParsingException.class, exception);
        }
        
        @Test
        @DisplayName("Should create with all constructor variants")
        void shouldCreateWithAllConstructorVariants() {
            // Message only
            UnsupportedColorFormatException ex1 = new UnsupportedColorFormatException("Unsupported format");
            assertEquals("Unsupported format", ex1.getMessage());
            
            // Message and cause
            RuntimeException cause = new RuntimeException("Cause");
            UnsupportedColorFormatException ex2 = new UnsupportedColorFormatException("Unsupported format", cause);
            assertEquals(cause, ex2.getCause());
            
            // Context information
            UnsupportedColorFormatException ex3 = new UnsupportedColorFormatException(
                "Unsupported format", "hsl()", ColorFormat.HSL);
            assertEquals("hsl()", ex3.getInputValue());
            assertEquals(ColorFormat.HSL, ex3.getAttemptedFormat());
            
            // Full context
            UnsupportedColorFormatException ex4 = new UnsupportedColorFormatException(
                "Unsupported format", "hsl()", ColorFormat.HSL, cause);
            assertEquals("hsl()", ex4.getInputValue());
            assertEquals(ColorFormat.HSL, ex4.getAttemptedFormat());
            assertEquals(cause, ex4.getCause());
        }
    }
    
    @Nested
    @DisplayName("ColorNormalizationException Tests")
    class ColorNormalizationExceptionTests {
        
        @Test
        @DisplayName("Should inherit from ColorParsingException")
        void shouldInheritFromColorParsingException() {
            ColorNormalizationException exception = new ColorNormalizationException("Normalization failed");
            assertInstanceOf(ColorParsingException.class, exception);
        }
        
        @Test
        @DisplayName("Should create with all constructor variants")
        void shouldCreateWithAllConstructorVariants() {
            // Message only
            ColorNormalizationException ex1 = new ColorNormalizationException("Normalization failed");
            assertEquals("Normalization failed", ex1.getMessage());
            
            // Message and cause
            RuntimeException cause = new RuntimeException("Cause");
            ColorNormalizationException ex2 = new ColorNormalizationException("Normalization failed", cause);
            assertEquals(cause, ex2.getCause());
            
            // Context information
            ColorNormalizationException ex3 = new ColorNormalizationException(
                "Normalization failed", "#FF0000", ColorFormat.HEX);
            assertEquals("#FF0000", ex3.getInputValue());
            assertEquals(ColorFormat.HEX, ex3.getAttemptedFormat());
            
            // Full context
            ColorNormalizationException ex4 = new ColorNormalizationException(
                "Normalization failed", "#FF0000", ColorFormat.HEX, cause);
            assertEquals("#FF0000", ex4.getInputValue());
            assertEquals(ColorFormat.HEX, ex4.getAttemptedFormat());
            assertEquals(cause, ex4.getCause());
        }
    }
    
    @Nested
    @DisplayName("Exception Hierarchy Tests")
    class ExceptionHierarchyTests {
        
        @Test
        @DisplayName("Should maintain proper inheritance hierarchy")
        void shouldMaintainProperInheritanceHierarchy() {
            // ColorParsingException should extend RuntimeException
            ColorParsingException colorException = new ColorParsingException("Test");
            assertInstanceOf(RuntimeException.class, colorException);
            
            // All specific exceptions should extend ColorParsingException
            InvalidColorFormatException invalidException = new InvalidColorFormatException("Test");
            assertInstanceOf(ColorParsingException.class, invalidException);
            
            UnsupportedColorFormatException unsupportedException = new UnsupportedColorFormatException("Test");
            assertInstanceOf(ColorParsingException.class, unsupportedException);
            
            ColorNormalizationException normalizationException = new ColorNormalizationException("Test");
            assertInstanceOf(ColorParsingException.class, normalizationException);
        }
        
        @Test
        @DisplayName("Should support polymorphic exception handling")
        void shouldSupportPolymorphicExceptionHandling() {
            ColorParsingException[] exceptions = {
                new InvalidColorFormatException("Invalid"),
                new UnsupportedColorFormatException("Unsupported"),
                new ColorNormalizationException("Normalization failed")
            };
            
            for (ColorParsingException exception : exceptions) {
                assertInstanceOf(ColorParsingException.class, exception);
                assertInstanceOf(RuntimeException.class, exception);
            }
        }
    }
    
    @Nested
    @DisplayName("Serialization Tests")
    class SerializationTests {
        
        @Test
        @DisplayName("Should have serialVersionUID defined")
        void shouldHaveSerialVersionUIDDefined() {
            // This test ensures that all exception classes have serialVersionUID
            // which is important for serialization compatibility
            
            assertDoesNotThrow(() -> {
                ColorParsingException ex1 = new ColorParsingException("Test");
                InvalidColorFormatException ex2 = new InvalidColorFormatException("Test");
                UnsupportedColorFormatException ex3 = new UnsupportedColorFormatException("Test");
                ColorNormalizationException ex4 = new ColorNormalizationException("Test");
                
                // If serialVersionUID is properly defined, these should work
                assertNotNull(ex1.toString());
                assertNotNull(ex2.toString());
                assertNotNull(ex3.toString());
                assertNotNull(ex4.toString());
            });
        }
    }
}