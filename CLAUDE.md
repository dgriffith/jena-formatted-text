# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Java Maven project called "jena-formatted-text" that appears to be intended for working with Apache Jena and formatted text processing. The project is currently in its initial setup phase with no source code implemented yet.

## Build Configuration

- **Build System**: Apache Maven
- **Java Version**: 24
- **Group ID**: com.sixandredriver
- **Artifact ID**: jena-formatted-text
- **Version**: 1.0-SNAPSHOT

## Common Commands

### Build Commands
```bash
# Clean and compile the project
mvn clean compile

# Run tests
mvn test

# Package the project
mvn package

# Run a specific test class
mvn test -Dtest=ClassName

# Run a specific test method
mvn test -Dtest=ClassName#methodName
```

### Development Commands
```bash
# Install dependencies
mvn install

# Check for dependency updates
mvn versions:display-dependency-updates

# Generate project documentation
mvn site
```

## Project Structure

Standard Maven project layout:
- `src/main/java/` - Main Java source files
- `src/main/resources/` - Main resources
- `src/test/java/` - Test Java source files
- `src/test/resources/` - Test resources
- `target/` - Build output directory (git-ignored)

## Development Environment

- IDE: IntelliJ IDEA (project includes IDEA configuration)
- JDK: OpenJDK 24

## Architecture Overview

This project implements a custom Apache Jena extension for formatted text literals. The architecture consists of:

### Core Components

1. **FormattedTextDatatype** (`com.sixandredriver.jena.text.datatype.FormattedTextDatatype`)
   - Custom RDF datatype with URI: `https://com.sixandredriver.formattedText`
   - Parses/unparses formatted text literals in the format: `{'text'='value','color'='red',...}`

2. **FormattedText** (`com.sixandredriver.jena.text.datatype.FormattedText`)
   - Value object representing formatted text with properties:
     - `text` (required): The actual text content
     - `color`: Text color
     - `backgroundColor`: Background color
     - `bold`: Boolean for bold formatting
     - `italic`: Boolean for italic formatting

3. **Custom Functions** (in `com.sixandredriver.jena.text.functions` package)
   - `withColor(text, color)`: Adds/updates text color
   - `withBackgroundColor(text, color)`: Adds/updates background color
   - `bold(text)`: Makes text bold
   - `italic(text)`: Makes text italic
   - `strip_formatting(text)`: Removes all formatting, returns plain text

4. **FormattedTextExtension** (`com.sixandredriver.jena.text.FormattedTextExtension`)
   - Main entry point: call `FormattedTextExtension.init()` to register all components

### Function Namespace

All custom functions are in the namespace: `https://com.sixandredriver/fn/`

### Usage Example

```sparql
PREFIX fn: <https://com.sixandredriver/fn/>

SELECT ?formatted WHERE {
  BIND(fn:bold(fn:withColor("Hello World", "red")) AS ?formatted)
}
```