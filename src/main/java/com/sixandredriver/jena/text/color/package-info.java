/**
 * Color parsing and validation framework for the jena-formatted-text project.
 * 
 * <p>This package provides a comprehensive, extensible architecture for parsing and validating
 * color values in various formats. The design follows SOLID principles and implements
 * several design patterns including Strategy, Factory, Builder, and Template Method.</p>
 * 
 * <h2>Core Components</h2>
 * 
 * <h3>ColorParser Interface</h3>
 * <p>The main abstraction for color parsing operations. Provides methods for:</p>
 * <ul>
 *   <li>{@link com.sixandredriver.jena.text.color.ColorParser#parse(String)} - Parse and validate color input</li>
 *   <li>{@link com.sixandredriver.jena.text.color.ColorParser#validate(String)} - Validate color format</li>
 *   <li>{@link com.sixandredriver.jena.text.color.ColorParser#normalize(String)} - Normalize color to canonical form</li>
 * </ul>
 * 
 * <h3>ColorValidationResult</h3>
 * <p>Immutable result object that encapsulates the outcome of color parsing operations.
 * Supports both successful and failed validation scenarios with detailed error information.</p>
 * 
 * <h3>ColorParserFactory</h3>
 * <p>Factory class implementing the Strategy pattern for obtaining appropriate color parsers.
 * Supports runtime registration of new parser implementations and automatic format detection.</p>
 * 
 * <h3>ColorParserBase</h3>
 * <p>Abstract base class implementing the Template Method pattern. Provides common
 * functionality for parser implementations while allowing format-specific customization.</p>
 * 
 * <h2>Supported Color Formats</h2>
 * 
 * <p>The framework is designed to support multiple color formats through the
 * {@link com.sixandredriver.jena.text.color.ColorFormat} enumeration:</p>
 * 
 * <ul>
 *   <li><strong>HEX</strong> - Hexadecimal colors (e.g., #FF0000, #f00)</li>
 *   <li><strong>RGB</strong> - RGB function notation (e.g., rgb(255, 0, 0))</li>
 *   <li><strong>RGBA</strong> - RGB with alpha channel (e.g., rgba(255, 0, 0, 1.0))</li>
 *   <li><strong>HSL</strong> - HSL function notation (e.g., hsl(0, 100%, 50%))</li>
 *   <li><strong>HSLA</strong> - HSL with alpha channel (e.g., hsla(0, 100%, 50%, 1.0))</li>
 *   <li><strong>NAMED</strong> - Named colors (e.g., red, blue, green)</li>
 *   <li><strong>AUTO</strong> - Automatic format detection</li>
 * </ul>
 * 
 * <h2>Exception Hierarchy</h2>
 * 
 * <p>The package defines a comprehensive exception hierarchy for error handling:</p>
 * 
 * <ul>
 *   <li>{@link com.sixandredriver.jena.text.color.ColorParsingException} - Base exception</li>
 *   <li>{@link com.sixandredriver.jena.text.color.InvalidColorFormatException} - Format validation errors</li>
 *   <li>{@link com.sixandredriver.jena.text.color.UnsupportedColorFormatException} - Unsupported format errors</li>
 *   <li>{@link com.sixandredriver.jena.text.color.ColorNormalizationException} - Normalization errors</li>
 * </ul>
 * 
 * <h2>Usage Examples</h2>
 * 
 * <h3>Basic Color Validation</h3>
 * <pre>{@code
 * // Get a parser for hex colors
 * ColorParser parser = ColorParserFactory.getParser(ColorFormat.HEX);
 * 
 * // Validate a color
 * ColorValidationResult result = parser.validate("#FF0000");
 * if (result.isValid()) {
 *     System.out.println("Valid color: " + result.getNormalizedValue().orElse(""));
 * } else {
 *     System.err.println("Invalid color: " + result.getErrorMessage().orElse(""));
 * }
 * }</pre>
 * 
 * <h3>Automatic Format Detection</h3>
 * <pre>{@code
 * // Auto-detect format and get appropriate parser
 * Optional<ColorParser> parser = ColorParserFactory.detectAndGetParser("#FF0000");
 * if (parser.isPresent()) {
 *     String normalized = parser.get().normalize("#FF0000");
 *     System.out.println("Normalized: " + normalized);
 * }
 * }</pre>
 * 
 * <h3>Custom Parser Registration</h3>
 * <pre>{@code
 * // Register a custom parser implementation
 * public class MyCustomHexParser extends ColorParserBase {
 *     // Implementation details...
 * }
 * 
 * // Register the parser
 * ColorParserFactory.registerParser(ColorFormat.HEX, MyCustomHexParser.class);
 * 
 * // Or register an instance
 * ColorParserFactory.registerParser(ColorFormat.HEX, new MyCustomHexParser());
 * }</pre>
 * 
 * <h3>Batch Color Processing</h3>
 * <pre>{@code
 * List<String> colors = Arrays.asList("#FF0000", "rgb(0, 255, 0)", "blue");
 * List<ColorValidationResult> results = new ArrayList<>();
 * 
 * for (String color : colors) {
 *     Optional<ColorParser> parser = ColorParserFactory.detectAndGetParser(color);
 *     if (parser.isPresent()) {
 *         results.add(parser.get().validate(color));
 *     }
 * }
 * 
 * // Process results...
 * }</pre>
 * 
 * <h2>Extension Guidelines</h2>
 * 
 * <p>To add support for new color formats:</p>
 * 
 * <ol>
 *   <li>Add a new value to the {@link com.sixandredriver.jena.text.color.ColorFormat} enum</li>
 *   <li>Extend {@link com.sixandredriver.jena.text.color.ColorParserBase} and implement the abstract methods</li>
 *   <li>Register your parser implementation with {@link com.sixandredriver.jena.text.color.ColorParserFactory}</li>
 *   <li>Update format detection logic if needed</li>
 * </ol>
 * 
 * <h2>Thread Safety</h2>
 * 
 * <p>All core components are designed to be thread-safe:</p>
 * <ul>
 *   <li>ColorParser implementations should be stateless and thread-safe</li>
 *   <li>ColorParserFactory uses concurrent collections for thread-safe registration</li>
 *   <li>ColorValidationResult is immutable</li>
 * </ul>
 * 
 * <h2>Performance Considerations</h2>
 * 
 * <ul>
 *   <li>Parser instances are cached by the factory for reuse</li>
 *   <li>Validation is performed before normalization to fail fast</li>
 *   <li>Input trimming is handled consistently in the base class</li>
 * </ul>
 * 
 * @since 1.0
 * @author Generated by Claude Code
 */
package com.sixandredriver.jena.text.color;