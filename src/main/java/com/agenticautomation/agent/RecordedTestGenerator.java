package com.agenticautomation.agent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RecordedTestGenerator {
    private static final Pattern OPTION_NAME = Pattern.compile("\\bname\\s*:\\s*");
    private static final Pattern OPTION_EXACT = Pattern.compile("\\bexact\\s*:\\s*true\\b");
    private static final Pattern OPTION_KEY = Pattern.compile("\\b([A-Za-z_$][\\w$]*)\\s*:");

    private RecordedTestGenerator() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 2 || args.length > 3) {
            throw new IllegalArgumentException(
                    "Usage: RecordedTestGenerator <recording.spec.ts> <output.java> [package.name]"
            );
        }

        Path recordingPath = Path.of(args[0]);
        Path outputPath = Path.of(args[1]);
        String className = classNameFrom(outputPath);
        String packageName = args.length == 3 ? args[2] : "";
        String generated = generate(Files.readString(recordingPath), className, packageName);

        Path parent = outputPath.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(outputPath, generated);
        System.out.println("Generated " + outputPath.toAbsolutePath());
    }

    public static String generate(String recordedSource, String className, String packageName) {
        requireJavaIdentifier(className, "class name");
        if (!packageName.isBlank()) {
            for (String part : packageName.split("\\.")) {
                requireJavaIdentifier(part, "package name");
            }
        }

        List<String> generatedSteps = new ArrayList<>();
        for (String expression : extractAwaitExpressions(recordedSource)) {
            generatedSteps.add("        " + translate(expression));
        }
        if (generatedSteps.isEmpty()) {
            throw new IllegalArgumentException("The recording contains no supported awaited Playwright actions.");
        }

        StringBuilder source = new StringBuilder();
        if (!packageName.isBlank()) {
            source.append("package ").append(packageName).append(";\n\n");
        }
        source.append("""
                import com.agenticautomation.core.BaseTest;
                import com.microsoft.playwright.Page;
                import com.microsoft.playwright.options.AriaRole;
                import org.junit.jupiter.api.Test;

                public class %s extends BaseTest {
                    @Test
                    void recordedScenario() {
                """.formatted(className));
        for (String step : generatedSteps) {
            source.append(step).append('\n');
        }
        source.append("""
                    }
                }
                """);
        return source.toString();
    }

    private static String classNameFrom(Path outputPath) {
        String fileName = outputPath.getFileName().toString();
        int extension = fileName.lastIndexOf('.');
        return extension > 0 ? fileName.substring(0, extension) : fileName;
    }

    private static void requireJavaIdentifier(String value, String description) {
        if (value.isBlank() || !Character.isJavaIdentifierStart(value.charAt(0))) {
            throw new IllegalArgumentException("Invalid " + description + ": " + value);
        }
        for (int index = 1; index < value.length(); index++) {
            if (!Character.isJavaIdentifierPart(value.charAt(index))) {
                throw new IllegalArgumentException("Invalid " + description + ": " + value);
            }
        }
    }

    private static List<String> extractAwaitExpressions(String source) {
        List<String> expressions = new ArrayList<>();
        int index = 0;
        while (index < source.length()) {
            char current = source.charAt(index);
            if (current == '\'' || current == '"' || current == '`') {
                index = skipString(source, index, current);
                continue;
            }
            if (current == '/' && index + 1 < source.length()) {
                char next = source.charAt(index + 1);
                if (next == '/') {
                    index = skipLineComment(source, index + 2);
                    continue;
                }
                if (next == '*') {
                    index = skipBlockComment(source, index + 2);
                    continue;
                }
            }
            if (source.startsWith("await", index)
                    && (index == 0 || !Character.isJavaIdentifierPart(source.charAt(index - 1)))
                    && (index + 5 == source.length()
                    || !Character.isJavaIdentifierPart(source.charAt(index + 5)))) {
                int expressionStart = skipWhitespace(source, index + 5);
                int end = findStatementEnd(source, expressionStart);
                expressions.add(source.substring(expressionStart, end).trim());
                index = end + 1;
                continue;
            }
            index++;
        }
        return expressions;
    }

    private static int findStatementEnd(String source, int start) {
        int parentheses = 0;
        int braces = 0;
        int brackets = 0;
        for (int index = start; index < source.length(); index++) {
            char current = source.charAt(index);
            if (current == '\'' || current == '"' || current == '`') {
                index = skipString(source, index, current) - 1;
                continue;
            }
            if (current == '/' && index + 1 < source.length()) {
                char next = source.charAt(index + 1);
                if (next == '/') {
                    index = skipLineComment(source, index + 2) - 1;
                    continue;
                }
                if (next == '*') {
                    index = skipBlockComment(source, index + 2) - 1;
                    continue;
                }
            }
            switch (current) {
                case '(' -> parentheses++;
                case ')' -> parentheses--;
                case '{' -> braces++;
                case '}' -> braces--;
                case '[' -> brackets++;
                case ']' -> brackets--;
                case ';' -> {
                    if (parentheses == 0 && braces == 0 && brackets == 0) {
                        return index;
                    }
                }
                default -> {
                }
            }
            if (parentheses < 0 || braces < 0 || brackets < 0) {
                throw new IllegalArgumentException("Malformed recorded statement near: "
                        + source.substring(start, Math.min(source.length(), index + 1)));
            }
        }
        throw new IllegalArgumentException("Could not find the end of a recorded statement; expected ';'.");
    }

    private static int skipString(String source, int start, char quote) {
        for (int index = start + 1; index < source.length(); index++) {
            char current = source.charAt(index);
            if (current == '\\') {
                index++;
            } else if (current == quote) {
                return index + 1;
            }
        }
        throw new IllegalArgumentException("Unterminated string in Playwright recording.");
    }

    private static int skipLineComment(String source, int start) {
        int newline = source.indexOf('\n', start);
        return newline < 0 ? source.length() : newline + 1;
    }

    private static int skipBlockComment(String source, int start) {
        int end = source.indexOf("*/", start);
        if (end < 0) {
            throw new IllegalArgumentException("Unterminated comment in Playwright recording.");
        }
        return end + 2;
    }

    private static int skipWhitespace(String source, int index) {
        while (index < source.length() && Character.isWhitespace(source.charAt(index))) {
            index++;
        }
        return index;
    }

    private static String translate(String expression) {
        Call locatorCall = parseCall(expression, 0);
        if (locatorCall.name().equals("goto")) {
            requireEnd(expression, locatorCall.end());
            List<String> args = splitArguments(locatorCall.arguments());
            requireArgumentCount("page.goto", args, 1);
            return "page.navigate(" + javaString(parseString(args.get(0))) + ");";
        }

        String locator = translateLocator(locatorCall);
        int suffixStart = skipWhitespace(expression, locatorCall.end());
        if (suffixStart >= expression.length() || expression.charAt(suffixStart) != '.') {
            throw unsupported(expression);
        }
        Call action = parseCall(expression, suffixStart + 1);
        requireEnd(expression, action.end());
        List<String> args = splitArguments(action.arguments());
        return locator + translateAction(action.name(), args, expression);
    }

    private static String translateLocator(Call call) {
        List<String> args = splitArguments(call.arguments());
        return switch (call.name()) {
            case "getByRole" -> {
                if (args.isEmpty() || args.size() > 2) {
                    throw unsupported(call.name() + "(" + call.arguments() + ")");
                }
                String role = parseString(args.get(0)).toUpperCase(Locale.ROOT);
                StringBuilder locator = new StringBuilder("page.getByRole(AriaRole.valueOf(")
                        .append(javaString(role)).append(')');
                if (args.size() == 2) {
                    String options = args.get(1);
                    validateOptions(options, "name", "exact");
                    String name = optionString(options, OPTION_NAME);
                    boolean exact = OPTION_EXACT.matcher(options).find();
                    if (name != null || exact) {
                        locator.append(", new Page.GetByRoleOptions()");
                        if (name != null) {
                            locator.append(".setName(").append(javaString(name)).append(')');
                        }
                        if (exact) {
                            locator.append(".setExact(true)");
                        }
                    }
                }
                yield locator.append(')').toString();
            }
            case "getByText", "getByLabel", "getByPlaceholder" -> {
                if (args.isEmpty() || args.size() > 2) {
                    throw unsupported(call.name() + "(" + call.arguments() + ")");
                }
                String value = javaString(parseString(args.get(0)));
                String method = switch (call.name()) {
                    case "getByText" -> "getByText";
                    case "getByLabel" -> "getByLabel";
                    default -> "getByPlaceholder";
                };
                String optionsType = switch (call.name()) {
                    case "getByText" -> "GetByTextOptions";
                    case "getByLabel" -> "GetByLabelOptions";
                    default -> "GetByPlaceholderOptions";
                };
                String options = args.size() == 2 ? args.get(1) : "";
                if (!options.isEmpty()) {
                    validateOptions(options, "exact");
                }
                boolean exact = OPTION_EXACT.matcher(options).find();
                yield "page." + method + "(" + value
                        + (exact ? ", new Page." + optionsType + "().setExact(true)" : "") + ")";
            }
            case "getByTestId", "locator" -> {
                requireArgumentCount(call.name(), args, 1);
                yield "page." + call.name() + "(" + javaString(parseString(args.get(0))) + ")";
            }
            default -> throw unsupported(call.name() + "(" + call.arguments() + ")");
        };
    }

    private static String translateAction(String name, List<String> args, String expression) {
        return switch (name) {
            case "click", "check", "uncheck", "hover" -> {
                requireArgumentCount(name, args, 0);
                yield "." + name + "();";
            }
            case "fill", "press", "selectOption" -> {
                requireArgumentCount(name, args, 1);
                yield "." + name + "(" + javaString(parseString(args.get(0))) + ");";
            }
            default -> throw unsupported(expression);
        };
    }

    private static Call parseCall(String expression, int start) {
        int index = skipWhitespace(expression, start);
        if (expression.startsWith("page.", index)) {
            index += "page.".length();
        }
        int nameStart = index;
        while (index < expression.length()
                && (Character.isJavaIdentifierPart(expression.charAt(index)))) {
            index++;
        }
        if (nameStart == index) {
            throw unsupported(expression);
        }
        String name = expression.substring(nameStart, index);
        index = skipWhitespace(expression, index);
        if (index >= expression.length() || expression.charAt(index) != '(') {
            throw unsupported(expression);
        }
        int close = matchingParenthesis(expression, index);
        return new Call(name, expression.substring(index + 1, close), close + 1);
    }

    private static int matchingParenthesis(String source, int open) {
        int depth = 0;
        for (int index = open; index < source.length(); index++) {
            char current = source.charAt(index);
            if (current == '\'' || current == '"' || current == '`') {
                index = skipString(source, index, current) - 1;
                continue;
            }
            if (current == '(') {
                depth++;
            } else if (current == ')' && --depth == 0) {
                return index;
            }
        }
        throw new IllegalArgumentException("Unbalanced parentheses in recorded call: " + source);
    }

    private static List<String> splitArguments(String arguments) {
        List<String> result = new ArrayList<>();
        int start = 0;
        int parentheses = 0;
        int braces = 0;
        int brackets = 0;
        for (int index = 0; index < arguments.length(); index++) {
            char current = arguments.charAt(index);
            if (current == '\'' || current == '"' || current == '`') {
                index = skipString(arguments, index, current) - 1;
                continue;
            }
            switch (current) {
                case '(' -> parentheses++;
                case ')' -> parentheses--;
                case '{' -> braces++;
                case '}' -> braces--;
                case '[' -> brackets++;
                case ']' -> brackets--;
                case ',' -> {
                    if (parentheses == 0 && braces == 0 && brackets == 0) {
                        result.add(arguments.substring(start, index).trim());
                        start = index + 1;
                    }
                }
                default -> {
                }
            }
        }
        String finalArgument = arguments.substring(start).trim();
        if (!finalArgument.isEmpty() || !result.isEmpty()) {
            result.add(finalArgument);
        }
        return result;
    }

    private static String parseString(String expression) {
        String value = expression.trim();
        if (value.length() < 2 || (value.charAt(0) != '\'' && value.charAt(0) != '"')
                || value.charAt(value.length() - 1) != value.charAt(0)) {
            throw unsupported(expression);
        }
        StringBuilder decoded = new StringBuilder();
        for (int index = 1; index < value.length() - 1; index++) {
            char current = value.charAt(index);
            if (current == '\\') {
                if (++index >= value.length() - 1) {
                    throw unsupported(expression);
                }
                char escaped = value.charAt(index);
                decoded.append(switch (escaped) {
                    case 'n' -> '\n';
                    case 'r' -> '\r';
                    case 't' -> '\t';
                    default -> escaped;
                });
            } else {
                decoded.append(current);
            }
        }
        return decoded.toString();
    }

    private static String optionString(String options, Pattern key) {
        Matcher matcher = key.matcher(options);
        if (!matcher.find()) {
            return null;
        }
        int valueStart = skipWhitespace(options, matcher.end());
        if (valueStart >= options.length()
                || (options.charAt(valueStart) != '\'' && options.charAt(valueStart) != '"')) {
            throw unsupported(options);
        }
        int end = skipString(options, valueStart, options.charAt(valueStart));
        return parseString(options.substring(valueStart, end));
    }

    private static void validateOptions(String options, String... allowedKeys) {
        String value = options.trim();
        if (!value.startsWith("{") || !value.endsWith("}")) {
            throw unsupported(options);
        }
        Matcher matcher = OPTION_KEY.matcher(value);
        while (matcher.find()) {
            boolean supported = false;
            for (String allowedKey : allowedKeys) {
                if (allowedKey.equals(matcher.group(1))) {
                    supported = true;
                    break;
                }
            }
            if (!supported) {
                throw unsupported(options);
            }
        }
    }

    private static String javaString(String value) {
        return "\"" + value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t") + "\"";
    }

    private static void requireArgumentCount(String method, List<String> args, int expected) {
        if (args.size() != expected) {
            throw new IllegalArgumentException(
                    "Unsupported arguments for " + method + ": expected " + expected + ", got " + args.size()
            );
        }
    }

    private static void requireEnd(String expression, int end) {
        if (skipWhitespace(expression, end) != expression.length()) {
            throw unsupported(expression);
        }
    }

    private static IllegalArgumentException unsupported(String expression) {
        return new IllegalArgumentException(
                "Unsupported recorded Playwright syntax: " + expression
                        + ". Supported: goto, getByRole, getByText, getByLabel, getByPlaceholder, "
                        + "getByTestId, locator with click/fill/check/uncheck/hover/press/selectOption."
        );
    }

    private record Call(String name, String arguments, int end) {
    }
}
