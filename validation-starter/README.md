# Validation Starter

`validation-starter` validates fields and method parameters using runtime annotations, in a style similar to [Jakarta Bean Validation](https://jakarta.ee/specifications/bean-validation/). It includes built-in constraints and supports the definition and registration of custom constraints. Object validation also walks the fields of nested objects.

## Table of contents

- [Validator API](#validator-api)
- [Default constraints](#default-constraints)
  - [Messages and exception messages](#messages-and-exception-messages)
  - [Null and boolean constraints](#null-and-boolean-constraints)
    - [`@NonNull`](#nonnull)
    - [`@AssertFalse`](#assertfalse)
    - [`@AssertTrue`](#asserttrue)
  - [Number and character constraints](#number-and-character-constraints)
    - [`@Max`](#max)
    - [`@MaxChar`](#maxchar)
    - [`@Min`](#min)
    - [`@MinChar`](#minchar)
    - [`@Negative`](#negative)
    - [`@NegativeOrZero`](#negativeorzero)
    - [`@Positive`](#positive)
    - [`@PositiveOrZero`](#positiveorzero)
    - [`@Range`](#range)
    - [`@RangeChar`](#rangechar)
    - [`@Port`](#port)
  - [Text and size constraints](#text-and-size-constraints)
    - [`@Alphabetical`](#alphabetical)
    - [`@AlphabeticalOrDigit`](#alphabeticalordigit)
    - [`@Identifier`](#identifier)
    - [`@Matches`](#matches)
    - [`@NotBlank`](#notblank)
    - [`@NotEmpty`](#notempty)
    - [`@Size`](#size)
  - [Address and format constraints](#address-and-format-constraints)
    - [`@Email`](#email)
    - [`@HexColor`](#hexcolor)
    - [`@Hostname`](#hostname)
    - [`@IPv4`](#ipv4)
    - [`@IPv6`](#ipv6)
    - [`@Url`](#url)
  - [Date and time constraints](#date-and-time-constraints)
    - [`@After`](#after)
    - [`@AfterOrNow`](#afterornow)
    - [`@Before`](#before)
    - [`@BeforeOrNow`](#beforeornow)
- [Creating custom validators](#creating-custom-validators)

## Validator API

[`Validator.java`](src/main/java/it/fulminazzo/blocksmith/validation/Validator.java) is the API entrypoint. Its static methods cover the common cases:

- `Validator.validate(object)` validates the object's fields and recursively checks nested objects. It throws `ViolationException` when constraints fail.
- `Validator.validateField(field, value)` validates a reflected field and, when applicable, the value's nested fields.
- `Validator.validateMethod(method, values...)` validates values against a reflected method's parameters and returns a map of violations.
- `Validator.validateMethod(values...)` can be called at the start of the method being validated. **Every** method argument must be supplied in declaration order; the method throws `ViolationException` if any parameter is invalid.

```java
import it.fulminazzo.blocksmith.validation.Validator;
import it.fulminazzo.blocksmith.validation.annotation.Alphabetical;
import it.fulminazzo.blocksmith.validation.annotation.NonNull;
import it.fulminazzo.blocksmith.validation.annotation.Range;

class User {
    @NonNull
    @Alphabetical
    private String name;

    @Range(min = 18, max = 115)
    private int age;

    User(String name, int age) {
        this.name = name;
        this.age = age;
    }

    void setAge(@Range(min = 18, max = 115) int age) {
        Validator.validateMethod(age); // The method argument is validated before use.
        this.age = age;
    }
    
}

class UserExample {
    
    void validateUser() {
        User user = new User("Ada", 42); // Valid name and age.
        // The annotated fields of this user (and nested objects) are validated.
        Validator.validate(user);
    }
    
}
```

For independent field validation, the corresponding reflected `Field` and its value are passed to `validateField`. Validation failures contain `ConstraintViolation` details; each violation includes the invalid value, message, exception message and arguments.

## Default constraints

Blocksmith provides all the following constraints by default. [`@Constraint`](src/main/java/it/fulminazzo/blocksmith/validation/Constraint.java) is the runtime meta-annotation that marks an annotation as a constraint recognized by `Validator`. It can also be used to [create custom constraints](#creating-custom-validators).

Unless noted otherwise, built-in constraints accept `null`; `@NonNull` can be added when a value is required. Each constraint can be applied to a field or method parameter. The examples show parameter annotations, but the same constraints can be placed on fields.

### Messages and exception messages

Each constraint has a `message` and an `exceptionMessage` because they serve different consumers:

- `message` is a message code intended for application-level translation or display. The default codes and their placeholder names are documented in [`ValidationMessages.java`](src/main/java/it/fulminazzo/blocksmith/validation/ValidationMessages.java). A `ConstraintViolation` also exposes the named arguments (such as `value`, `expected`, `min` or `max`) for a message renderer.
- `exceptionMessage` is formatted with Java `String.format` and included in the exception text for developers and logs. `%1$s` is the invalid value; later format arguments come from the constraint's attributes. For example, `@Matches` uses `%2$s` for its regex.

### Null and boolean constraints

#### `@NonNull`

Rejects `null` values.

```java
void setName(@NonNull String name) {
    // name cannot be null
}
```

#### `@AssertFalse`

Requires a boolean value to be `false`.

```java
void setDisabled(@AssertFalse Boolean enabled) {
    // enabled must be false (or null)
}
```

#### `@AssertTrue`

Requires a boolean value to be `true`.

```java
void acceptTerms(@AssertTrue Boolean accepted) {
    // accepted must be true (or null)
}
```

### Number and character constraints

`@Max`, `@Min`, `@Range` and the sign constraints also support `Duration`; comparisons use its length in milliseconds. Bounds for numeric and character ranges are **inclusive**.

#### `@Max`

Requires a number or `Duration` to be less than or equal to the given maximum.

```java
void setPercent(@Max(100) int percent) {
    // percent must be at most 100 (or null)
}
```

#### `@MaxChar`

Requires a character to be less than or equal to the given character.

```java
void setLetter(@MaxChar('z') char letter) {
    // letter must be at most 'z' (or null)
}
```

#### `@Min`

Requires a number or `Duration` to be greater than or equal to the given minimum.

```java
void setCount(@Min(1) int count) {
    // count must be at least 1 (or null)
}
```

#### `@MinChar`

Requires a character to be greater than or equal to the given character.

```java
void setLetter(@MinChar('a') char letter) {
    // letter must be at least 'a' (or null)
}
```

#### `@Negative`

Requires a number or `Duration` to be strictly less than zero.

```java
void setOffset(@Negative int offset) {
    // offset must be negative; zero is not allowed
}
```

#### `@NegativeOrZero`

Requires a number or `Duration` to be less than or equal to zero.

```java
void setOffset(@NegativeOrZero int offset) {
    // offset may be negative or zero
}
```

#### `@Positive`

Requires a number or `Duration` to be strictly greater than zero.

```java
void setCount(@Positive int count) {
    // count must be positive; zero is not allowed
}
```

#### `@PositiveOrZero`

Requires a number or `Duration` to be greater than or equal to zero.

```java
void setCount(@PositiveOrZero int count) {
    // count may be positive or zero
}
```

#### `@Range`

Requires a number or `Duration` to be within the inclusive `min` and `max` bounds.

```java
void setPercent(@Range(min = 0, max = 100) int percent) {
    // percent must be between 0 and 100, inclusive
}
```

#### `@RangeChar`

Requires a character to be within the inclusive `min` and `max` characters.

```java
void setLetter(@RangeChar(min = 'a', max = 'z') char letter) {
    // letter must be between 'a' and 'z', inclusive
}
```

#### `@Port`

Requires a number to be a TCP/UDP port in the range 1–65535. Port `0` is not accepted.

```java
void startServer(@Port int port) {
    // port must be between 1 and 65535
}
```

### Text and size constraints

#### `@Alphabetical`

Allows letters (`A`–`Z` and `a`–`z`) only.

```java
void setName(@Alphabetical String name) {
    // name must contain only letters (or null)
}
```

#### `@AlphabeticalOrDigit`

Allows letters and digits only.

```java
void setCode(@AlphabeticalOrDigit String code) {
    // code must contain only letters or digits (or null)
}
```

#### `@Identifier`

Requires an identifier to start with a letter or underscore, followed by letters, digits or underscores.

```java
void setKey(@Identifier String key) {
    // key must match the identifier format (or null)
}
```

#### `@Matches`

Requires a `CharSequence` to match the supplied regular expression in full (not just a substring).

```java
void setSize(@Matches("[0-9]+x[0-9]+") String size) {
    // size must contain two numbers separated by 'x' (or null), for example "1920x1080"
}
```

#### `@NotBlank`

Requires a `CharSequence` to contain a character other than a space, tab, carriage return or newline.

```java
void setTitle(@NotBlank String title) {
    // title cannot be empty or made only of the supported whitespace characters
}
```

#### `@NotEmpty`

Requires a `CharSequence` to contain at least one character. Whitespace by itself is not considered empty.

```java
void setValue(@NotEmpty String value) {
    // value must have at least one character (or null)
}
```

#### `@Size`

Requires the length or size to fall within the inclusive `min` and `max` bounds. Supported values include `CharSequence`, arrays, collections, maps and objects with a `length()` or `size()` method.

```java
void setItems(@Size(min = 1, max = 10) String[] items) {
    // items must contain between 1 and 10 elements (or null)
}
```

### Address and format constraints

These constraints use built-in format checks; they accept `null` unless combined with `@NonNull`.

#### `@Email`

Checks a string against the built-in email-address pattern.

```java
void setEmail(@Email String email) {
    // email must match the built-in pattern (or null)
}
```

#### `@HexColor`

Requires a hex color in `#RGB`, `#RGBA`, `#RRGGBB` or `#RRGGBBAA` form.

```java
void setColor(@HexColor String color) {
    // color must be a supported hex color (or null)
}
```

#### `@Hostname`

Checks a hostname whose labels contain letters, digits or hyphens and do not begin or end with a hyphen.

```java
void setHost(@Hostname String host) {
    // host must match the built-in hostname pattern (or null)
}
```

#### `@IPv4`

Requires a string matching the built-in IPv4 pattern.

```java
void setAddress(@IPv4 String address) {
    // address must be a valid IPv4 address (or null)
}
```

#### `@IPv6`

Requires a string matching the built-in IPv6 pattern.

```java
void setAddress(@IPv6 String address) {
    // address must match the built-in IPv6 pattern (or null)
}
```

#### `@Url`

Requires a string that can be parsed as a URI and converted to a URL.

```java
void setWebsite(@Url String url) {
    // url must represent a valid URL (or null)
}
```

### Date and time constraints

These constraints support `Date`, `Calendar` and `TemporalAccessor` values (for example, `Instant` and `LocalDate`). Comparisons ignore milliseconds; `@After` and `@Before` are strict, while their `OrNow` variants include the current time. All four accept `null`.

#### `@After`

Requires a date or time to be after the current time.

```java
void schedule(@After LocalDate startDate) {
    // startDate must be in the future
}
```

#### `@AfterOrNow`

Requires a date or time to be now or in the future.

```java
void schedule(@AfterOrNow LocalDate startDate) {
    // startDate may be now or in the future
}
```

#### `@Before`

Requires a date or time to be before the current time.

```java
void setExpiry(@Before LocalDate expiryDate) {
    // expiryDate must be in the past
}
```

#### `@BeforeOrNow`

Requires a date or time to be now or in the past.

```java
void setExpiry(@BeforeOrNow LocalDate expiryDate) {
    // expiryDate may be now or in the past
}
```

## Creating custom validators

When new validation logic is required, a custom constraint is created by defining a runtime annotation marked with [`@Constraint`](src/main/java/it/fulminazzo/blocksmith/validation/Constraint.java) and registering a `ConstraintValidator` for it. `supports` should identify the values the validator can handle; `isValid` checks them against the constraint. The example allows `null`, like most built-in constraints; `@NonNull` can be added when the value is required.

### Registering a custom validator: `@Even`

```java
import it.fulminazzo.blocksmith.validation.Constraint;
import it.fulminazzo.blocksmith.validation.ConstraintValidator;
import it.fulminazzo.blocksmith.validation.Validator;

import java.lang.annotation.*;

@Constraint
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@interface Even {

    String message() default "validation.even";

    String exceptionMessage() default "'%1$s' is not an even number";

}

class Batch {
    @Even
    private Integer itemCount;

}

class Example {

    static {
        // Registration occurs once during startup, before any @Even values are validated.
        Validator.getInstance().register(Even.class, new ConstraintValidator() {

            @Override
            public boolean supports(Object value) {
                return value == null || value instanceof Integer;
            }

            @Override
            public String getTypeNames() {
                return Integer.class.getName();
            }

            @Override
            public boolean isValid(Object value) {
                return value == null || (Integer) value % 2 == 0;
            }

        });
    }

    void validateBatch(Batch batch) {
        Validator.validate(batch);
    }

}
```

`register` is appropriate when the validation rule is independent of the annotation's attributes; `registerSupplier` is appropriate when annotation values configure the validator. The singleton returned by `Validator.getInstance()` is also used by the static validation methods.

### Reusing existing constraints: `@Pin`

A custom constraint can also be composed of existing constraints, without registering a separate `ConstraintValidator` when their validation logic is sufficient. The composed annotation must still be marked with `@Constraint`; `Validator` then checks its constraint meta-annotations. Several built-in constraints use this pattern: for example, [`@Alphabetical`](src/main/java/it/fulminazzo/blocksmith/validation/annotation/Alphabetical.java) composes [`@Matches`](src/main/java/it/fulminazzo/blocksmith/validation/annotation/Matches.java) with a fixed regular expression.

The following `@Pin` example combines `@NonNull` and `@Matches` to require a non-null value consisting of exactly four digits:

```java
import it.fulminazzo.blocksmith.validation.Constraint;
import it.fulminazzo.blocksmith.validation.Validator;
import it.fulminazzo.blocksmith.validation.annotation.Matches;
import it.fulminazzo.blocksmith.validation.annotation.NonNull;

import java.lang.annotation.*;

@NonNull
@Matches("[0-9]{4}")
@Constraint
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@interface Pin {

    String message() default "validation.pin";

    String exceptionMessage() default "'%1$s' is not a valid PIN";

}

class PinService {
    
    void authenticate(@Pin String pin) {
        Validator.validateMethod(pin); // Both existing constraints are checked.
    }
    
}
```

This approach is suitable when the existing constraints express the required rules. A separately registered validator remains appropriate when new validation logic or annotation-dependent behavior is needed, as shown in the `@Even` example above.

> **Note:** This README was written with the assistance of AI. If you find errors, inconsistencies, outdated information or have suggestions, please [open an issue](../../../../issues).
