package com.sixandredriver.jena.text.color;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Contract tests for the ColorParser interface.
 * Ensures that all implementations follow the interface contract correctly.
 */
@DisplayName("ColorParser Interface Contract Tests")
class ColorParserInterfaceTest {
    
    @Nested
    @DisplayName("Interface Contract Tests")
    class InterfaceContractTests {
        
        @Test
        @DisplayName("Should enforce null parameter validation in parse method")
        void shouldEnforceNullParameterValidationInParseMethod() {
            ColorParser parser = new TestColorParserImplementation();
            
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                parser.parse(null));
            
            assertTrue(exception.getMessage().contains("cannot be null") || 
                      exception.getMessage().contains("Color input cannot be null"));
        }
        
        @Test
        @DisplayName("Should enforce null parameter validation in validate method")
        void shouldEnforceNullParameterValidationInValidateMethod() {
            ColorParser parser = new TestColorParserImplementation();
            
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                parser.validate(null));
            
            assertTrue(exception.getMessage().contains("cannot be null") || 
                      exception.getMessage().contains("Color input cannot be null"));
        }
        
        @Test
        @DisplayName("Should enforce null parameter validation in normalize method")
        void shouldEnforceNullParameterValidationInNormalizeMethod() {
            ColorParser parser = new TestColorParserImplementation();
            
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                parser.normalize(null));
            
            assertTrue(exception.getMessage().contains("cannot be null") || 
                      exception.getMessage().contains("Color input cannot be null"));
        }
        
        @Test
        @DisplayName("Should return non-null results from parse method")
        void shouldReturnNonNullResultsFromParseMethod() {
            ColorParser parser = new TestColorParserImplementation();
            
            ColorValidationResult result = parser.parse("#FF0000");
            
            assertNotNull(result);
        }
        
        @Test
        @DisplayName("Should return non-null results from validate method")
        void shouldReturnNonNullResultsFromValidateMethod() {
            ColorParser parser = new TestColorParserImplementation();
            
            ColorValidationResult result = parser.validate("#FF0000");
            
            assertNotNull(result);
        }
        
        @Test
        @DisplayName("Should return non-null results from normalize method for valid input")
        void shouldReturnNonNullResultsFromNormalizeMethodForValidInput() {
            ColorParser parser = new TestColorParserImplementation();
            
            String result = parser.normalize("#FF0000");
            
            assertNotNull(result);
        }
        
        @Test
        @DisplayName("Should return consistent format from getFormat method")
        void shouldReturnConsistentFormatFromGetFormatMethod() {
            ColorParser parser = new TestColorParserImplementation();
            
            ColorFormat format1 = parser.getFormat();
            ColorFormat format2 = parser.getFormat();
            
            assertNotNull(format1);
            assertNotNull(format2);
            assertEquals(format1, format2);
        }
        
        @Test
        @DisplayName("Should return consistent format description")
        void shouldReturnConsistentFormatDescription() {
            ColorParser parser = new TestColorParserImplementation();
            
            String description1 = parser.getFormatDescription();
            String description2 = parser.getFormatDescription();
            
            assertNotNull(description1);
            assertNotNull(description2);
            assertEquals(description1, description2);
            assertFalse(description1.trim().isEmpty());
        }
        
        @Test
        @DisplayName("Should support own format correctly")
        void shouldSupportOwnFormatCorrectly() {
            ColorParser parser = new TestColorParserImplementation();
            
            assertTrue(parser.supports(parser.getFormat()));
        }
    }
    
    @Nested
    @DisplayName("Method Consistency Tests")
    class MethodConsistencyTests {
        
        @Test
        @DisplayName("Should have consistent behavior between parse and validate for valid input")
        void shouldHaveConsistentBehaviorBetweenParseAndValidateForValidInput() {
            ColorParser parser = new TestColorParserImplementation();
            String validInput = "#FF0000";
            
            ColorValidationResult parseResult = parser.parse(validInput);
            ColorValidationResult validateResult = parser.validate(validInput);
            
            assertEquals(parseResult.isValid(), validateResult.isValid());
            assertEquals(parseResult.getOriginalInput(), validateResult.getOriginalInput());
            
            if (parseResult.isValid()) {
                assertEquals(parseResult.getNormalizedValue(), validateResult.getNormalizedValue());
                assertEquals(parseResult.getDetectedFormat(), validateResult.getDetectedFormat());
            }
        }
        
        @Test
        @DisplayName("Should have consistent behavior between parse and validate for invalid input")
        void shouldHaveConsistentBehaviorBetweenParseAndValidateForInvalidInput() {
            ColorParser parser = new TestColorParserImplementation();
            String invalidInput = "invalid-color";
            
            ColorValidationResult parseResult = parser.parse(invalidInput);
            ColorValidationResult validateResult = parser.validate(invalidInput);
            
            assertEquals(parseResult.isValid(), validateResult.isValid());
            assertEquals(parseResult.getOriginalInput(), validateResult.getOriginalInput());
            
            if (!parseResult.isValid()) {
                // Error messages might differ, but both should be present
                assertTrue(parseResult.getErrorMessage().isPresent());
                assertTrue(validateResult.getErrorMessage().isPresent());
            }
        }
        
        @Test
        @DisplayName("Should produce same normalized value from validate and normalize for valid input")
        void shouldProduceSameNormalizedValueFromValidateAndNormalizeForValidInput() {
            ColorParser parser = new TestColorParserImplementation();
            String validInput = "#FF0000";
            
            ColorValidationResult validateResult = parser.validate(validInput);
            
            if (validateResult.isValid()) {
                String normalizeResult = parser.normalize(validInput);
                assertEquals(validateResult.getNormalizedValue().orElse(null), normalizeResult);
            }
        }
    }
    
    @Nested
    @DisplayName("Result Quality Tests")
    class ResultQualityTests {
        
        @Test
        @DisplayName("Should return original input in validation results")
        void shouldReturnOriginalInputInValidationResults() {
            ColorParser parser = new TestColorParserImplementation();
            String input = "  #FF0000  "; // with whitespace
            
            ColorValidationResult result = parser.validate(input);
            
            assertEquals(input, result.getOriginalInput());
        }
        
        @Test
        @DisplayName("Should provide error messages for failed validations")
        void shouldProvideErrorMessagesForFailedValidations() {
            ColorParser parser = new TestColorParserImplementation();
            String invalidInput = "definitely-not-a-color";
            
            ColorValidationResult result = parser.validate(invalidInput);
            
            if (!result.isValid()) {
                assertTrue(result.getErrorMessage().isPresent());
                assertFalse(result.getErrorMessage().get().trim().isEmpty());
            }
        }
        
        @Test
        @DisplayName("Should provide normalized values for successful validations")
        void shouldProvideNormalizedValuesForSuccessfulValidations() {
            ColorParser parser = new TestColorParserImplementation();
            String validInput = "#FF0000";
            
            ColorValidationResult result = parser.validate(validInput);
            
            if (result.isValid()) {
                assertTrue(result.getNormalizedValue().isPresent());
                assertFalse(result.getNormalizedValue().get().trim().isEmpty());
            }
        }
        
        @Test
        @DisplayName("Should provide detected format for successful validations")
        void shouldProvideDetectedFormatForSuccessfulValidations() {
            ColorParser parser = new TestColorParserImplementation();
            String validInput = "#FF0000";
            
            ColorValidationResult result = parser.validate(validInput);
            
            if (result.isValid()) {
                assertTrue(result.getDetectedFormat().isPresent());
                assertEquals(parser.getFormat(), result.getDetectedFormat().get());
            }
        }
    }
    
    @Nested
    @DisplayName("Edge Case Handling Tests")
    class EdgeCaseHandlingTests {
        
        @Test
        @DisplayName("Should handle empty string input gracefully")
        void shouldHandleEmptyStringInputGracefully() {
            ColorParser parser = new TestColorParserImplementation();
            
            // Should not throw exceptions, but likely return invalid results
            assertDoesNotThrow(() -> {
                ColorValidationResult parseResult = parser.parse("");
                ColorValidationResult validateResult = parser.validate("");
                
                assertNotNull(parseResult);
                assertNotNull(validateResult);
            });
        }
        
        @Test
        @DisplayName("Should handle whitespace-only input gracefully")
        void shouldHandleWhitespaceOnlyInputGracefully() {
            ColorParser parser = new TestColorParserImplementation();
            
            // Should not throw exceptions, but likely return invalid results
            assertDoesNotThrow(() -> {
                ColorValidationResult parseResult = parser.parse("   ");
                ColorValidationResult validateResult = parser.validate("   ");
                
                assertNotNull(parseResult);
                assertNotNull(validateResult);
            });
        }
        
        @Test
        @DisplayName("Should handle very long input strings")
        void shouldHandleVeryLongInputStrings() {
            ColorParser parser = new TestColorParserImplementation();
            String longInput = "a".repeat(10000);
            
            // Should not throw exceptions or hang
            assertDoesNotThrow(() -> {
                ColorValidationResult result = parser.validate(longInput);
                assertNotNull(result);
            });
        }
        
        @Test
        @DisplayName("Should handle special characters in input")
        void shouldHandleSpecialCharactersInInput() {
            ColorParser parser = new TestColorParserImplementation();
            String specialInput = "!@#$%^&*()_+-=[]{}|;':\",./<>?";
            
            // Should not throw exceptions
            assertDoesNotThrow(() -> {
                ColorValidationResult result = parser.validate(specialInput);
                assertNotNull(result);
            });
        }
    }
    
    // Concrete test implementation of ColorParser for contract testing
    private static class TestColorParserImplementation extends ColorParserBase {
        
        @Override
        protected ColorValidationResult doValidate(String trimmedInput) {
            // Simple hex validation for testing
            if (trimmedInput.matches("^#?[0-9a-fA-F]{3}$|^#?[0-9a-fA-F]{6}$")) {
                String normalized = normalizeHex(trimmedInput);
                return createSuccessResult(trimmedInput, normalized);
            } else {
                return createFailureResult(trimmedInput, "Invalid hex color format");
            }
        }
        
        @Override
        protected String doNormalize(String trimmedInput) {
            if (trimmedInput.matches("^#?[0-9a-fA-F]{3}$|^#?[0-9a-fA-F]{6}$")) {
                return normalizeHex(trimmedInput);
            } else {
                throw new InvalidColorFormatException("Cannot normalize invalid hex color", 
                    trimmedInput, getFormat());
            }
        }
        
        @Override
        public ColorFormat getFormat() {
            return ColorFormat.HEX;
        }
        
        private String normalizeHex(String input) {
            String hex = input.startsWith("#") ? input.substring(1) : input;
            
            // Expand 3-digit to 6-digit
            if (hex.length() == 3) {
                hex = "" + hex.charAt(0) + hex.charAt(0) + 
                      hex.charAt(1) + hex.charAt(1) + 
                      hex.charAt(2) + hex.charAt(2);
            }
            
            return "#" + hex.toLowerCase();
        }
    }
}