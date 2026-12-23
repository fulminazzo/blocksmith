# Blocksmith Base

`base` is the foundation that all other Blocksmith starters build on, but it also works standalone. It provides reflection helpers, expiring collections, cooldown and pending-task managers, conversion support, naming utilities, and resource helpers.

## Table of contents

- [Reflect](#reflect)
- [Expiring structures](#expiring-structures)
  - [Choosing an expiration strategy](#choosing-an-expiration-strategy)
  - [Expiring maps](#expiring-maps)
  - [Expiring lists and sets](#expiring-lists-and-sets)
- [Cooldown managers](#cooldown-managers)
- [Pending tasks](#pending-tasks)
- [Convertible](#convertible)
- [CaseConverter](#caseconverter)
- [EnumUtils](#enumutils)
- [ResourceUtils](#resourceutils)

## Reflect

[`Reflect`](src/main/java/it/fulminazzo/blocksmith/reflect/Reflect.java) wraps an object or a Java type and provides a fluent API for common reflection tasks. Operations that produce a value return another `Reflect`, allowing calls to be chained; `.get()` provides access to the underlying value. Reflection failures are reported as unchecked exceptions of type `ReflectException`, avoiding checked-exception handling in a chain.

A wrapper can be created with `Reflect.on(...)`. Wrapping an instance derives the reflected type from its class, while wrapping a `Class` or supplying a class name provides access to that type directly. Both instance and type wrappers can access static members; `Class` wrappers are also used for constructor operations.

```java
import it.fulminazzo.blocksmith.reflect.Reflect;

Reflect instance = Reflect.on(user);
Reflect type = Reflect.on(User.class);
Reflect namedType = Reflect.on("com.example.User");

String name = instance.get("name").get();
String defaultName = instance.getStatic("DEFAULT_NAME").get();
```

Ordinary field and method lookups can include static members. The `getStatic...` and `getNonStatic...` methods filter explicitly; `getInstance...` methods select non-static members declared by the wrapped class, excluding inherited members.

### Type checks, casts and primitive wrappers

The `extendsType` method checks a wrapped value's type, while `cast` returns a wrapper with the requested type. Primitive and wrapper types are treated as corresponding types for these operations. `toWrapper()` and `toPrimitive()` switch the represented type where applicable; `isPrimitive()`, `isWrapper()` and `isBaseType()` provide type information.

```java
import it.fulminazzo.blocksmith.reflect.Reflect;

Reflect number = Reflect.on(10);

boolean isInteger = number.extendsType(int.class); // true
Reflect primitive = number.toPrimitive();
Reflect wrapper = primitive.toWrapper();
Integer value = wrapper.get();
```

The static helper `Reflect.cast(Class, object)` is also available for dynamic casts, including supported numeric conversions. An invalid cast throws `ReflectException`.

### Constructors

A class can be wrapped and `init(...)` called with constructor arguments. `Reflect` finds a matching constructor, invokes it and returns a wrapper around the new instance. A `Constructor` can also be found with `getConstructor(...)` and passed to `init` explicitly. `getConstructors()` lists the available declared constructors.

```java
import it.fulminazzo.blocksmith.reflect.Reflect;

User user = Reflect.on(User.class)
        .init("Ada")
        .get();
```

### Fields

The `get("fieldName")` method reads a field, while `set("fieldName", value)` writes one. Both return `Reflect`, so a field value can be extracted with `.get()` or calls can be chained after a write. The API also supports passing a `Field` or a predicate for more control.

```java
import it.fulminazzo.blocksmith.reflect.Reflect;

Reflect user = Reflect.on(new User("Ada"));

String name = user.get("name").get();
user.set("name", "Grace");
String updatedName = user.get("name").get();
```

Field operations can be narrowed to instance-declared fields (`getInstance...` / `setInstance...`), all non-static fields (`getNonStatic...` / `setNonStatic...`) or static fields (`getStatic...` / `setStatic...`). `getFields()` and `getFieldValues()` return the fields and their wrapped values; corresponding filtered methods are also available. The instance-only filter excludes inherited fields.

### Methods

The `invoke("methodName", arguments...)` method finds and invokes a method. The returned wrapper contains the method's return value, which can be retrieved with `.get()`. A `Method` can be passed directly or `getMethod(...)` can select one by name and parameter types. When selecting methods, a `null` parameter type acts as a wildcard and overloads can be further constrained by return type or predicate.

```java
import it.fulminazzo.blocksmith.reflect.Reflect;

Reflect user = Reflect.on(new User("Ada"));

String greeting = user.invoke("greet", "Hello").get();
user.invoke("rename", "Grace");
```

Like fields, methods can be filtered to instance-declared, non-static or static methods (`getInstanceMethods()`, `getNonStaticMethods()` and `getStaticMethods()`). The instance-declared filter excludes inherited methods. The wrapper attempts to make reflected members accessible, but runtime or module restrictions can still prevent access; a missing or unusable member results in `ReflectException`.

For enum values, `name()` and `ordinal()` expose the familiar enum properties. When wrapping an enum type, `values()` and `valueOf("NAME")` provide the corresponding enum operations.

## Expiring structures

[`ExpiringMap`](src/main/java/it/fulminazzo/blocksmith/structure/expiring/ExpiringMap.java), [`ExpiringList`](src/main/java/it/fulminazzo/blocksmith/structure/expiring/ExpiringList.java) and [`ExpiringSet`](src/main/java/it/fulminazzo/blocksmith/structure/expiring/ExpiringSet.java) behave like their standard Java counterparts, with optional time-to-live (TTL) values. TTLs can be provided as milliseconds (`long`) or as `java.time.Duration`. A regular `put` or `add` does not expire; an overload with a TTL can be used when expiration is required. TTLs must be positive.

Each interface has factory methods named `lazy()`, `scheduled(...)` and `passive()`. They hold the same kind of expiration metadata, but differ in when expired entries are removed and whether reads enforce expiry.

### Choosing an expiration strategy

| Strategy | Expired-entry handling | Best suited for |
| --- | --- | --- |
| `lazy()` | Checks and removes expired entries as the structure is used. It does not run a background cleanup task. | General-purpose use where cleanup on access is sufficient. |
| `scheduled(scheduler, interval)` | Periodically sweeps expired entries using the supplied `ScheduledExecutorService`. | Collections that should be cleaned even when they are not accessed. |
| `passive()` | Does not automatically remove entries or hide expired values from ordinary lookups. The caller is responsible for checking TTLs and removing entries. | Cases that need explicit control over cleanup. |

With lazy structures, an entry may remain in memory until the next relevant operation; accessing an expired map entry removes it, while broader operations such as iteration/size clean up expired entries. Scheduled cleanup runs at the requested interval, so expired entries can remain until a sweep; some operations can also detect an expired entry when accessed. The scheduler is managed by the caller and must remain active while cleanup is needed, then be shut down when no longer required. The interval must be at least one millisecond after conversion to milliseconds.

Passive structures are intentionally different: expiration is tracked, but regular reads can still return expired values and `size()` can include them. The `getTtl(...)` method provides the remaining TTL (a non-positive duration means it has elapsed), after which the entry can be removed explicitly. A `null` result from `getTtl(...)` means the key/element is not present.

### Expiring maps

`ExpiringMap<K, V>` implements `Map<K, V>`. In addition to ordinary map operations, it supports TTL-aware `put`, `putIfAbsent`, `compute`, `replace` and related operations, along with `getTtl(key)` and `renew(key, ttl)`.

```java
import it.fulminazzo.blocksmith.structure.expiring.ExpiringMap;

import java.time.Duration;

ExpiringMap<String, String> cache = ExpiringMap.lazy();
cache.put("profile:42", "Ada", Duration.ofMinutes(5));

Duration remaining = cache.getTtl("profile:42");
cache.renew("profile:42", Duration.ofMinutes(10));

String profile = cache.get("profile:42");
cache.remove("profile:42");
```

A scheduled map can be created by supplying the scheduler and sweep interval:

```java
import it.fulminazzo.blocksmith.structure.expiring.ExpiringMap;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
ExpiringMap<String, String> cache = ExpiringMap.scheduled(
        scheduler,
        Duration.ofSeconds(1)
);
cache.put("temporary", "value", Duration.ofSeconds(30));
// Shut down the scheduler when it is no longer required.
```

### Expiring lists and sets

`ExpiringList<E>` preserves list ordering and offers TTL-aware `add`, indexed `add` and `set` methods. Its `getTtl(element)` method reports the remaining time for an element; because the lookup is by value, duplicate values have the same ambiguity as ordinary list searches.

```java
import it.fulminazzo.blocksmith.structure.expiring.ExpiringList;

import java.time.Duration;

ExpiringList<String> messages = ExpiringList.lazy();
messages.add("shown briefly", Duration.ofSeconds(20));
messages.add(0, "pinned at the front"); // no expiration

Duration remaining = messages.getTtl("shown briefly");
```

`ExpiringSet<E>` preserves set uniqueness and provides TTL-aware `add` and `getTtl` operations:

```java
import it.fulminazzo.blocksmith.structure.expiring.ExpiringSet;

import java.time.Duration;

ExpiringSet<String> onlinePlayers = ExpiringSet.lazy();
onlinePlayers.add("player-42", Duration.ofMinutes(2));

boolean online = onlinePlayers.contains("player-42");
Duration remaining = onlinePlayers.getTtl("player-42");
```

Both lists and sets also provide `scheduled(scheduler, interval)` and `passive()` factories. As with maps, the chosen strategy affects expired entries consistently: lazy removes on use, scheduled periodically sweeps and passive leaves checking and removal to the caller.

## Cooldown managers

Cooldown managers track temporary cooldown periods associated with entities, such as players or other objects. They are useful for preventing an operation from being repeated until a specified amount of time has passed: after a cooldown is registered, callers can check whether it is still active and how much time remains before the operation becomes available again.

Both [`CooldownManager<E>`](src/main/java/it/fulminazzo/blocksmith/structure/cooldown/CooldownManager.java) and [`FixedCooldownManager<E>`](src/main/java/it/fulminazzo/blocksmith/structure/cooldown/FixedCooldownManager.java) provide `isOnCooldown(entity)`, `getRemaining(entity)` and chainable `remove(entity)` operations. Cooldown durations can be supplied as milliseconds or as `java.time.Duration` and must be positive. `getRemaining` returns the remaining duration in milliseconds and throws `IllegalArgumentException` if the entity is not on cooldown.

`CooldownManager<E>` allows a duration to be specified for each entity:

```java
import it.fulminazzo.blocksmith.structure.cooldown.CooldownManager;

import java.time.Duration;

CooldownManager<String> cooldowns = new CooldownManager<>();
cooldowns.put("player-42", Duration.ofSeconds(5));
boolean coolingDown = cooldowns.isOnCooldown("player-42");
long millisLeft = cooldowns.getRemaining("player-42");
```

`FixedCooldownManager<E>` takes one duration when constructed, and each `put(entity)` applies that duration:

```java
import it.fulminazzo.blocksmith.structure.cooldown.FixedCooldownManager;

import java.time.Duration;

FixedCooldownManager<String> cooldowns = new FixedCooldownManager<>(Duration.ofSeconds(5));
cooldowns.put("player-42");
boolean coolingDown = cooldowns.isOnCooldown("player-42");
```

The fixed-duration implementation is suitable when all entries share one cooldown; `CooldownManager` is suitable when durations vary by entry.

## Pending tasks

[`PendingTaskManager<E>`](src/main/java/it/fulminazzo/blocksmith/structure/task/PendingTaskManager.java) stores one `Runnable` per owner for later execution. Registering another task for the same owner replaces the pending task. A timeout can be specified as a `Duration` or in milliseconds; after it expires, the task will not run.

```java
import it.fulminazzo.blocksmith.structure.task.PendingTaskManager;

import java.time.Duration;

PendingTaskManager<String> tasks = new PendingTaskManager<>();
String player = "player-42";

tasks.register(player, Duration.ofSeconds(30), () ->
        System.out.println("Confirmed action for " + player)
);

PendingTaskManager.Result result = tasks.execute(player);
// SUCCESS: task ran; EXPIRED: it was too late; NOT_FOUND: no task was registered.
```

`execute(owner)` removes the task and runs it synchronously on the calling thread; any required thread handoff must therefore be arranged by the caller. `cancel(owner)` removes it without running it and returns the same result categories (`SUCCESS`, `EXPIRED` or `NOT_FOUND`).

## Convertible

[`Convertible`](src/main/java/it/fulminazzo/blocksmith/conversion/Convertible.java) is a compatibility hook that allows an implementing object to be viewed as another type with `as(Class<T>, args...)`. Many Blocksmith classes use this shared mechanism to interoperate with APIs that expect different representations. If no custom converter is registered, `as` falls back to `Reflect.cast`, which succeeds when the value can be cast to the requested type.

A converter for a source/target pair can be registered with `Convertible.register`. Optional arguments are passed to the converter; converters should not assume that arguments are always supplied. Registering the same pair again replaces the previous converter.

```java
import it.fulminazzo.blocksmith.conversion.Convertible;

class User implements Convertible {
    final String name;
    final int age;

    User(String name, int age) {
        this.name = name;
        this.age = age;
    }
}

Convertible.register(User.class, String.class,
        (user, args) -> args.length == 0 ? user.name : args[0] + ", " + user.name);
Convertible.register(User.class, Integer.class, (user, args) -> user.age);

User user = new User("Ada", 36);
String label = user.as(String.class); // "Ada"
String greeting = user.as(String.class, "Hello"); // "Hello, Ada"
int age = user.as(Integer.class); // 36
```

## CaseConverter

[`CaseConverter`](src/main/java/it/fulminazzo/blocksmith/naming/CaseConverter.java) converts between `CAMEL_CASE`, `PASCAL_CASE`, `SNAKE_CASE` and `KEBAB_CASE`. The two-argument overload assumes the input is camel case; the three-argument overload allows both source and target conventions to be specified.

```java
import it.fulminazzo.blocksmith.naming.CaseConverter;
import it.fulminazzo.blocksmith.naming.Convention;

String key = CaseConverter.convert("mySettingName", Convention.SNAKE_CASE);
// "my_setting_name"

String className = CaseConverter.convert(
        "my_setting_name",
        Convention.SNAKE_CASE,
        Convention.PASCAL_CASE
);
// "MySettingName"
```

## EnumUtils

[`EnumUtils`](src/main/java/it/fulminazzo/blocksmith/util/EnumUtils.java) provides enum value lookup by name. `findValue` returns an `Optional`, `getValueOrNull` returns `null` when no value matches and `getValue` throws `InvalidValueException` if the name is not valid for the specified enum.

```java
import it.fulminazzo.blocksmith.util.EnumUtils;

import java.time.DayOfWeek;
import java.util.Optional;

Optional<DayOfWeek> day = EnumUtils.findValue(DayOfWeek.class, "MONDAY");
DayOfWeek nullableDay = EnumUtils.getValueOrNull(DayOfWeek.class, "FUNDAY"); // null
DayOfWeek requiredDay = EnumUtils.getValue(DayOfWeek.class, "TUESDAY");
```

`getValue` is the recommended way of retrieving non-null enum values by name,
as `InvalidValueException` will list all available valid values for the user 
(helping them correct any mistake).

## ResourceUtils

[`ResourceUtils`](src/main/java/it/fulminazzo/blocksmith/util/ResourceUtils.java) reads resources from the class loader associated with the utility or from a supplied class loader. Resource paths use `/` separators and should not start with `/`. `getResource` returns an `InputStream` and throws `IllegalArgumentException` if the resource cannot be found; the stream should be closed after use.

```java
import it.fulminazzo.blocksmith.util.ResourceUtils;

import java.io.InputStream;
import java.util.Properties;

try (InputStream input = ResourceUtils.getResource("config/defaults.properties")) {
    Properties properties = new Properties();
    properties.load(input);
}
```

To copy a classpath resource to disk, `extract` can be used (always copies/replaces) or `extractIfAbsent` (leaves an existing destination file unchanged). The extracted file uses the resource's basename rather than recreating its classpath subdirectories. Both create the destination directory when copying and provide `Path` and `File` overloads; they throw `IOException` for I/O failures.

```java
import it.fulminazzo.blocksmith.util.ResourceUtils;

import java.nio.file.Path;

Path pluginDirectory = Path.of("plugins", "Example");
Path defaults = ResourceUtils.extractIfAbsent("config/defaults.yml", pluginDirectory);
```

The utility can also list resources with `listResources(folder, filter)`, list class names with `listClassNames(packageName, filter)` or load classes with `loadClasses(packageName, filter)`. These listing/loading methods work with resources in directories and JARs and report I/O failures with `IOException`.

> **Note:** This README was written with the assistance of AI. If you find errors, inconsistencies, outdated information or have suggestions, please [open an issue](../../../../issues).
