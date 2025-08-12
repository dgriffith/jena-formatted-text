# Product Requirements Document: Enhanced Color Support for Jena Formatted Text

**Document Version:** 1.0  
**Date:** August 12, 2025  
**Product:** jena-formatted-text  
**Enhancement:** Generic Color Capability  

## Executive Summary

This PRD outlines the requirements for enhancing the color capabilities in the jena-formatted-text project to support comprehensive color formats beyond simple color names. The current implementation only supports single-word color strings (e.g., "red", "blue"), limiting the flexibility and visual expression capabilities for users working with formatted text in Apache Jena RDF applications.

## Business Context & Problem Statement

### Current State
The jena-formatted-text project currently provides:
- Custom Apache Jena datatype for formatted text literals
- SPARQL functions: `withColor(text, color)` and `withBackgroundColor(text, color)`
- Support only for simple string-based colors (e.g., "red", "green", "blue")

### Problem
The current color implementation creates significant limitations:
1. **Limited Visual Expression**: Users can only use basic color names
2. **Design Constraints**: No support for precise color specifications needed in branding/theming
3. **Interoperability Issues**: Cannot integrate with modern web standards or design tools
4. **Scalability Concerns**: As usage grows, demand for sophisticated color handling increases

### Business Impact
- **User Experience**: Poor flexibility limits adoption for design-sensitive applications
- **Integration**: Difficult to integrate with existing web/design workflows
- **Competitive Position**: Lagging behind modern text formatting standards

## Product Vision & Goals

### Vision Statement
Enable comprehensive, standards-compliant color specification in formatted text literals while maintaining performance and backward compatibility with existing implementations.

### Business Goals
1. **Increase User Adoption**: Expand usability for design-conscious applications
2. **Improve Integration**: Enable seamless workflow integration with design tools
3. **Maintain Performance**: Ensure color parsing doesn't impact SPARQL query performance
4. **Standards Compliance**: Align with web standards for color representation

### Success Metrics
- **Functional**: Support for 5+ color format types with 100% accuracy
- **Performance**: Color parsing adds <5ms to function execution time
- **Compatibility**: Zero breaking changes to existing color name functionality
- **Adoption**: 20% increase in withColor/withBackgroundColor function usage within 6 months

## User Stories & Requirements

### Primary User Personas
1. **RDF Application Developer**: Needs precise color control for data visualization
2. **Knowledge Graph Designer**: Requires brand-compliant color schemes
3. **Semantic Web Developer**: Wants standards-compliant color integration

### Epic 1: Comprehensive Color Format Support

#### Story 1.1: Hex Color Support
**As an** RDF application developer  
**I want** to specify colors using hex codes  
**So that** I can use precise color values from design specifications  

**Acceptance Criteria:**
- Support 3-digit hex colors (#RGB) → expands to #RRGGBB
- Support 6-digit hex colors (#RRGGBB)
- Support 8-digit hex colors (#RRGGBBAA) for alpha transparency
- Case-insensitive parsing (#FF0000 = #ff0000)
- Validate hex format and throw meaningful errors for invalid codes

#### Story 1.2: RGB/RGBA Function Support
**As a** knowledge graph designer  
**I want** to specify colors using RGB/RGBA functions  
**So that** I can use familiar CSS-style color definitions  

**Acceptance Criteria:**
- Support rgb(r, g, b) format with integer values 0-255
- Support rgba(r, g, b, a) format with alpha 0.0-1.0
- Support percentage values: rgb(100%, 50%, 0%)
- Handle whitespace variations: rgb( 255 , 0 , 0 )
- Validate value ranges and throw errors for out-of-bounds values

#### Story 1.3: HSL/HSLA Support
**As a** semantic web developer  
**I want** to specify colors using HSL/HSLA functions  
**So that** I can work with intuitive hue/saturation/lightness values  

**Acceptance Criteria:**
- Support hsl(h, s%, l%) format with h=0-360, s/l=0-100%
- Support hsla(h, s%, l%, a) format with alpha 0.0-1.0
- Handle degree units: hsl(180deg, 50%, 50%)
- Convert to internal RGB representation for storage

#### Story 1.4: Extended Color Names
**As an** application developer  
**I want** to use extended CSS color names  
**So that** I have more color options while maintaining readability  

**Acceptance Criteria:**
- Support all CSS Level 3 named colors (140+ colors)
- Maintain backward compatibility with existing basic color names
- Case-insensitive matching (Red = red = RED)
- Provide clear error messages for unrecognized names

#### Story 1.5: Color Validation & Error Handling
**As a** developer using the library  
**I want** clear error messages for invalid colors  
**So that** I can quickly debug color specification issues  

**Acceptance Criteria:**
- Throw IllegalArgumentException with descriptive messages
- Include the invalid input in error messages
- Suggest corrections for common mistakes
- Log warnings for deprecated formats (if any)

### Epic 2: Performance & Compatibility

#### Story 2.1: Backward Compatibility
**As an** existing user of the library  
**I want** my current color specifications to continue working  
**So that** I don't need to update existing code  

**Acceptance Criteria:**
- All existing basic color names work unchanged
- No breaking changes to FormattedText API
- No changes to lexical form output for basic colors
- Existing SPARQL queries execute without modification

#### Story 2.2: Performance Optimization
**As a** developer running complex SPARQL queries  
**I want** color parsing to be fast  
**So that** my queries execute efficiently  

**Acceptance Criteria:**
- Color parsing adds <5ms overhead per function call
- Cache parsed colors to avoid redundant parsing
- Optimize regex patterns for common formats
- Benchmark against current single-word implementation

### Epic 3: Developer Experience

#### Story 3.1: Color Format Documentation
**As a** developer integrating the library  
**I want** comprehensive documentation of supported color formats  
**So that** I understand all available options  

**Acceptance Criteria:**
- Document all supported color formats with examples
- Provide SPARQL usage examples for each format
- Include performance considerations
- Document error scenarios and resolutions

#### Story 3.2: Color Utilities
**As a** developer working with colors  
**I want** utility functions for color manipulation  
**So that** I can perform common color operations  

**Acceptance Criteria:**
- isValidColor(string) validation function
- normalizeColor(string) canonical format conversion
- Color format detection utilities
- Optional: color manipulation functions (darken, lighten, etc.)

## Technical Requirements

### Architecture Integration

#### Color Parser Component
- **Location**: `com.sixandredriver.jena.text.color` package
- **Interface**: `ColorParser` with `parse(String)` method
- **Implementation**: Strategy pattern for different format parsers
- **Output**: Normalized internal color representation

#### Modified Components
1. **FormattedText Class**:
   - No API changes required
   - Enhanced internal color validation via ColorParser
   
2. **WithColorFunction & WithBackgroundColorFunction**:
   - Integrate ColorParser for input validation
   - Maintain existing exception handling patterns
   
3. **FormattedTextDatatype**:
   - Enhanced parsing in `parse()` method
   - Maintain lexical form compatibility

### Color Format Specifications

#### Internal Representation
- **Storage Format**: Normalized hex string (#RRGGBB or #RRGGBBAA)
- **Validation**: All inputs converted to this format
- **Backward Compatibility**: Basic color names stored as-is initially

#### Supported Formats
1. **Hex Colors**: `#RGB`, `#RRGGBB`, `#RRGGBBAA`
2. **RGB Functions**: `rgb(r,g,b)`, `rgba(r,g,b,a)`
3. **HSL Functions**: `hsl(h,s%,l%)`, `hsla(h,s%,l%,a)`
4. **Named Colors**: CSS Level 3 color names + existing basic names
5. **Future**: HSV, LAB, keyword extensions

### Performance Requirements

#### Parsing Performance
- **Target**: <5ms per color parsing operation
- **Caching**: LRU cache for frequently used colors (size: 1000)
- **Optimization**: Compiled regex patterns, fast-path for common formats

#### Memory Usage
- **Color Cache**: Maximum 100KB for color cache
- **Parser Instances**: Singleton pattern for format parsers
- **String Interning**: Consider for frequently used color values

### Error Handling Strategy

#### Validation Errors
```java
// Example error messages
"Invalid hex color format: '#ZZZ'. Expected format: #RGB or #RRGGBB"
"RGB value out of range: rgb(300, 0, 0). Values must be 0-255"
"Unknown color name: 'redish'. Did you mean 'red' or 'reddish'?"
```

#### Fallback Behavior
- **Invalid Colors**: Throw IllegalArgumentException (no silent failures)
- **Partial Parsing**: No partial acceptance of invalid formats
- **Logging**: DEBUG level logging for successful parsing, WARN for validation issues

## Implementation Plan

### Phase 1: Core Infrastructure (Sprint 1-2, 2 weeks)
**Deliverables:**
- ColorParser interface and factory
- Hex color parser implementation
- Integration with existing color functions
- Comprehensive unit tests for hex parsing

**Acceptance Criteria:**
- Support #RGB and #RRGGBB hex formats
- 100% backward compatibility with existing functionality
- Performance benchmarks established
- Error handling implemented and tested

### Phase 2: RGB/RGBA Support (Sprint 3, 1 week)
**Deliverables:**
- RGB/RGBA parser implementation
- Support for integer and percentage values
- Whitespace handling
- Extended test coverage

**Acceptance Criteria:**
- All RGB/RGBA format variations supported
- Value range validation working
- Integration tests with SPARQL functions
- Performance targets met

### Phase 3: HSL & Extended Names (Sprint 4, 1 week)
**Deliverables:**
- HSL/HSLA parser implementation
- Extended color name dictionary (CSS Level 3)
- Color name lookup optimization
- Complete test suite

**Acceptance Criteria:**
- HSL color space conversion accurate
- All CSS named colors supported
- Case-insensitive name matching
- Suggestion system for invalid names

### Phase 4: Optimization & Polish (Sprint 5, 1 week)
**Deliverables:**
- Performance optimization (caching, regex compilation)
- Color utilities (validation, normalization)
- Comprehensive documentation
- Migration guide for existing users

**Acceptance Criteria:**
- Performance targets achieved (<5ms parsing)
- Utility functions tested and documented
- Documentation complete with examples
- Ready for production deployment

## Risk Assessment & Mitigation

### Technical Risks

#### Risk 1: Performance Degradation
**Probability**: Medium  
**Impact**: High  
**Mitigation**: 
- Implement comprehensive benchmarking
- Use caching for frequently parsed colors
- Optimize regex patterns and parsing logic
- Consider lazy parsing for complex formats

#### Risk 2: Backward Compatibility Issues
**Probability**: Low  
**Impact**: High  
**Mitigation**:
- Comprehensive regression testing
- Maintain existing API signatures
- Test all existing color name formats
- Version compatibility testing

#### Risk 3: Memory Usage Increase
**Probability**: Medium  
**Impact**: Medium  
**Mitigation**:
- Implement bounded LRU cache
- Monitor memory usage in tests
- Use string interning for common colors
- Lazy initialization of color dictionaries

### Business Risks

#### Risk 1: Adoption Slower Than Expected
**Probability**: Medium  
**Impact**: Medium  
**Mitigation**:
- Provide clear migration examples
- Maintain 100% backward compatibility
- Create compelling demo applications
- Gather early user feedback

## Quality Assurance Strategy

### Testing Approach

#### Unit Testing
- **Coverage Target**: 95% code coverage
- **Color Format Testing**: All supported formats with edge cases
- **Error Handling**: Comprehensive negative testing
- **Performance Testing**: Benchmark against baseline

#### Integration Testing
- **SPARQL Function Testing**: All color functions with new formats
- **Datatype Testing**: Parsing and serialization roundtrips
- **Chaining Testing**: Multiple color operations in sequence

#### Performance Testing
- **Parsing Benchmarks**: Individual format parsing speed
- **Memory Usage**: Color cache behavior under load
- **SPARQL Performance**: Query execution time with complex colors

### Acceptance Testing

#### Format Validation Tests
```sparql
# Hex colors
BIND(fn:withColor("Test", "#FF0000") AS ?red)
BIND(fn:withColor("Test", "#f00") AS ?shortRed)

# RGB colors  
BIND(fn:withColor("Test", "rgb(255, 0, 0)") AS ?rgbRed)
BIND(fn:withColor("Test", "rgba(255, 0, 0, 0.5)") AS ?transparentRed)

# HSL colors
BIND(fn:withColor("Test", "hsl(0, 100%, 50%)") AS ?hslRed)

# Named colors
BIND(fn:withColor("Test", "crimson") AS ?crimsonText)
```

#### Error Handling Tests
```sparql
# Should throw exceptions
BIND(fn:withColor("Test", "#ZZZ") AS ?invalid1)
BIND(fn:withColor("Test", "rgb(300, 0, 0)") AS ?invalid2)
BIND(fn:withColor("Test", "unknowncolor") AS ?invalid3)
```

## Success Criteria & Metrics

### Functional Success Criteria
1. **Format Support**: All 5 major color format categories implemented
2. **Accuracy**: Color parsing 100% accurate for valid inputs
3. **Error Handling**: Meaningful error messages for all invalid inputs
4. **Compatibility**: Zero breaking changes to existing functionality

### Performance Success Criteria
1. **Parsing Speed**: <5ms per color parsing operation
2. **Memory Usage**: <100KB additional memory for color functionality
3. **Cache Efficiency**: >80% cache hit rate for repeated colors
4. **Query Performance**: <1% impact on existing SPARQL query performance

### Quality Success Criteria
1. **Test Coverage**: >95% code coverage
2. **Documentation**: Complete API documentation with examples
3. **Error Rate**: <0.1% runtime errors in production usage
4. **User Satisfaction**: Positive feedback from early adopters

## Future Considerations

### Potential Enhancements (Post-MVP)
1. **Advanced Color Spaces**: LAB, XYZ color space support
2. **Color Manipulation**: darken(), lighten(), saturate() functions
3. **Color Schemes**: complementary(), analogous() color generation
4. **Accessibility**: WCAG contrast ratio validation functions
5. **Color Conversion**: Explicit conversion between formats

### Scalability Considerations
1. **Caching Strategy**: Distributed caching for multi-instance deployments
2. **Plugin Architecture**: Extensible color parser registration
3. **Custom Color Spaces**: API for domain-specific color representations
4. **Performance Monitoring**: Metrics collection for color parsing operations

## Conclusion

This enhancement will significantly improve the color capabilities of the jena-formatted-text project while maintaining backward compatibility and performance requirements. The phased implementation approach minimizes risk while delivering value incrementally.

The comprehensive color format support will enable more sophisticated RDF applications and improve integration with modern web development workflows, positioning the project as a leading solution for formatted text in semantic web applications.

---

**Document Prepared By**: Claude Code  
**Review Status**: Draft  
**Next Review Date**: Implementation Phase Gate Reviews  