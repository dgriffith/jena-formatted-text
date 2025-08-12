package com.sixandredriver.jena.text.color;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for ColorValidationResult class.
 * Tests cover success and failure scenarios, builder pattern, and edge cases.
 */
@DisplayName("ColorValidationResult Tests")
class ColorValidationResultTest {
    
    @Nested
    @DisplayName("Success Result Tests")
    class SuccessResultTests {
        
        @Test
        @DisplayName("Should create successful result with all required fields")
        void shouldCreateSuccessfulResult() {
            String input = "#FF0000";
            String normalized = "#ff0000";
            ColorFormat format = ColorFormat.HEX;
            
            ColorValidationResult result = ColorValidationResult.success(input, normalized, format);
            
            assertTrue(result.isValid());
            assertEquals(input, result.getOriginalInput());
            assertTrue(result.getNormalizedValue().isPresent());
            assertEquals(normalized, result.getNormalizedValue().get());
            assertTrue(result.getDetectedFormat().isPresent());
            assertEquals(format, result.getDetectedFormat().get());
            assertTrue(result.getErrorMessage().isEmpty());
            assertTrue(result.getCause().isEmpty());
        }
        
        @Test
        @DisplayName("Should have consistent toString for successful result")
        void shouldHaveConsistentToStringForSuccess() {
            ColorValidationResult result = ColorValidationResult.success("#FF0000", "#ff0000", ColorFormat.HEX);
            String toString = result.toString();
            
            assertTrue(toString.contains("valid=true"));
            assertTrue(toString.contains("#FF0000"));
            assertTrue(toString.contains("#ff0000"));
            assertTrue(toString.contains("HEX"));
        }
    }
    
    @Nested
    @DisplayName("Failure Result Tests")
    class FailureResultTests {
        
        @Test
        @DisplayName("Should create failed result with error message")
        void shouldCreateFailedResult() {
            String input = "invalid";
            String errorMessage = "Invalid color format";
            
            ColorValidationResult result = ColorValidationResult.failure(input, errorMessage);
            
            assertFalse(result.isValid());
            assertEquals(input, result.getOriginalInput());
            assertTrue(result.getNormalizedValue().isEmpty());
            assertTrue(result.getDetectedFormat().isEmpty());
            assertTrue(result.getErrorMessage().isPresent());
            assertEquals(errorMessage, result.getErrorMessage().get());
            assertTrue(result.getCause().isEmpty());
        }
        
        @Test
        @DisplayName("Should create failed result with error message and cause")
        void shouldCreateFailedResultWithCause() {
            String input = "invalid";
            String errorMessage = "Parsing failed";
            RuntimeException cause = new RuntimeException("Root cause");
            
            ColorValidationResult result = ColorValidationResult.failure(input, errorMessage, cause);
            
            assertFalse(result.isValid());
            assertEquals(input, result.getOriginalInput());
            assertTrue(result.getErrorMessage().isPresent());
            assertEquals(errorMessage, result.getErrorMessage().get());
            assertTrue(result.getCause().isPresent());
            assertEquals(cause, result.getCause().get());
        }
        
        @Test
        @DisplayName("Should have consistent toString for failed result")
        void shouldHaveConsistentToStringForFailure() {
            ColorValidationResult result = ColorValidationResult.failure("invalid", "Bad format");
            String toString = result.toString();
            
            assertTrue(toString.contains("valid=false"));
            assertTrue(toString.contains("invalid"));
            assertTrue(toString.contains("Bad format"));
        }
    }
    
    @Nested
    @DisplayName("Builder Pattern Tests")
    class BuilderPatternTests {
        
        @Test
        @DisplayName("Should build successful result using builder")
        void shouldBuildSuccessfulResult() {
            ColorValidationResult result = ColorValidationResult.builder()
                    .valid(true)
                    .originalInput("#FF0000")
                    .normalizedValue("#ff0000")
                    .detectedFormat(ColorFormat.HEX)
                    .build();
            
            assertTrue(result.isValid());
            assertEquals("#FF0000", result.getOriginalInput());
            assertEquals("#ff0000", result.getNormalizedValue().orElse(null));
            assertEquals(ColorFormat.HEX, result.getDetectedFormat().orElse(null));
        }
        
        @Test
        @DisplayName("Should build failed result using builder")
        void shouldBuildFailedResult() {
            RuntimeException cause = new RuntimeException("Test cause");
            
            ColorValidationResult result = ColorValidationResult.builder()
                    .valid(false)
                    .originalInput("invalid")
                    .errorMessage("Invalid format")
                    .cause(cause)
                    .build();
            
            assertFalse(result.isValid());
            assertEquals("invalid", result.getOriginalInput());
            assertEquals("Invalid format", result.getErrorMessage().orElse(null));
            assertEquals(cause, result.getCause().orElse(null));
        }
        
        @Test
        @DisplayName("Should throw exception when building successful result without normalized value")
        void shouldThrowExceptionWhenBuildingSuccessWithoutNormalizedValue() {
            ColorValidationResult.Builder builder = ColorValidationResult.builder()
                    .valid(true)
                    .originalInput("#FF0000");
            
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
            assertTrue(exception.getMessage().contains("normalizedValue cannot be null"));
        }
        
        @Test
        @DisplayName("Should throw exception when building failed result without error message")
        void shouldThrowExceptionWhenBuildingFailureWithoutErrorMessage() {
            ColorValidationResult.Builder builder = ColorValidationResult.builder()
                    .valid(false)
                    .originalInput("invalid");
            
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
            assertTrue(exception.getMessage().contains("errorMessage cannot be null"));
        }
        
        @Test
        @DisplayName("Should throw exception when building without original input")
        void shouldThrowExceptionWhenBuildingWithoutOriginalInput() {
            ColorValidationResult.Builder builder = ColorValidationResult.builder()
                    .valid(true)
                    .normalizedValue("#ff0000");
            
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, builder::build);
            assertTrue(exception.getMessage().contains("originalInput cannot be null"));
        }
    }
    
    @Nested
    @DisplayName("Equality and Hash Code Tests")
    class EqualityAndHashCodeTests {
        
        @Test
        @DisplayName("Should be equal when all fields match")
        void shouldBeEqualWhenAllFieldsMatch() {
            ColorValidationResult result1 = ColorValidationResult.success("#FF0000", "#ff0000", ColorFormat.HEX);
            ColorValidationResult result2 = ColorValidationResult.success("#FF0000", "#ff0000", ColorFormat.HEX);
            
            assertEquals(result1, result2);
            assertEquals(result1.hashCode(), result2.hashCode());
        }
        
        @Test
        @DisplayName("Should not be equal when validity differs")
        void shouldNotBeEqualWhenValidityDiffers() {
            ColorValidationResult result1 = ColorValidationResult.success("#FF0000", "#ff0000", ColorFormat.HEX);
            ColorValidationResult result2 = ColorValidationResult.failure("#FF0000", "Error");
            
            assertNotEquals(result1, result2);
        }
        
        @Test
        @DisplayName("Should not be equal when input differs")
        void shouldNotBeEqualWhenInputDiffers() {
            ColorValidationResult result1 = ColorValidationResult.success("#FF0000", "#ff0000", ColorFormat.HEX);
            ColorValidationResult result2 = ColorValidationResult.success("#00FF00", "#00ff00", ColorFormat.HEX);
            
            assertNotEquals(result1, result2);
        }
        
        @Test
        @DisplayName("Should handle null equality correctly")
        void shouldHandleNullEqualityCorrectly() {
            ColorValidationResult result = ColorValidationResult.success("#FF0000", "#ff0000", ColorFormat.HEX);
            
            assertNotEquals(result, null);
            assertNotEquals(null, result);
        }
        
        @Test
        @DisplayName("Should handle different class equality correctly")
        void shouldHandleDifferentClassEqualityCorrectly() {
            ColorValidationResult result = ColorValidationResult.success("#FF0000", "#ff0000", ColorFormat.HEX);
            String notAResult = "not a result";
            
            assertNotEquals(result, notAResult);
        }
        
        @Test
        @DisplayName("Should be equal to itself")
        void shouldBeEqualToItself() {
            ColorValidationResult result = ColorValidationResult.success("#FF0000", "#ff0000", ColorFormat.HEX);
            
            assertEquals(result, result);
        }
    }
    
    @Nested
    @DisplayName("Edge Case Tests")
    class EdgeCaseTests {
        
        @Test
        @DisplayName("Should handle empty strings properly")
        void shouldHandleEmptyStringsProperly() {
            ColorValidationResult result = ColorValidationResult.failure("", "Empty input");
            
            assertEquals("", result.getOriginalInput());
            assertTrue(result.getErrorMessage().isPresent());
        }
        
        @Test
        @DisplayName("Should handle null format in successful result")
        void shouldHandleNullFormatInSuccessfulResult() {
            ColorValidationResult result = ColorValidationResult.builder()
                    .valid(true)
                    .originalInput("#FF0000")
                    .normalizedValue("#ff0000")
                    .detectedFormat(null)
                    .build();
            
            assertTrue(result.isValid());
            assertTrue(result.getDetectedFormat().isEmpty());
        }
        
        @Test
        @DisplayName("Should handle very long input strings")
        void shouldHandleVeryLongInputStrings() {
            String longInput = "a".repeat(1000);
            ColorValidationResult result = ColorValidationResult.failure(longInput, "Too long");
            
            assertEquals(longInput, result.getOriginalInput());
            assertTrue(result.getErrorMessage().isPresent());
        }
    }
}