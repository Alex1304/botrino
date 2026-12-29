---
name: botrino-services
description: Botrino services, config, extensions, and the Discord gateway. Use when adding or changing a service, a config entry, a BotrinoExtension, login, or code in botrino-api.
---

# Botrino services

## Startup

`Botrino.run(String[] args)` reads `config.json` from the bot home directory (first arg, or `.`).

1. Scan `open` modules annotated with `@BotModule`.
2. Discover `@RdiService` classes, `@ConfigEntry` classes, `ConfigReader` implementors, and `LoginHandler` implementors.
3. Load `BotrinoExtension` implementations via `ServiceLoader`.
4. Parse `config.json`.
5. Create the RDI container and instantiate services in dependency order. Instantiating `GatewayDiscordClient` logs in.
6. Block on `GatewayDiscordClient.onDisconnect()`.

## Gateway

Inject `discord4j.core.GatewayDiscordClient`. Botrino registers that Discord4J type as a service. There is no wrapper type.

`LoginHandler.login` returns `Mono<GatewayDiscordClient>`. `ConfigReader` and `LoginHandler` are not RDI services. Each needs a public no-arg constructor.

`DiscordParser.parseUser`, `parseRole`, and `parseGuildChannel` take `GatewayDiscordClient`. So do `EmojiManager.loadFromGateway` and `ApplicationEmojiManager.load`.

## Services

Services are singletons created at startup. Injection is through the constructor or a static factory.

```java
@RdiService
public final class MyService {
    @RdiFactory
    public MyService(GatewayDiscordClient gateway, ConfigContainer config) { }
}
```

`@RdiFactory` may be a static method that returns `Mono<T>`. Services may be injected into other services, including command classes.

Built-in injectable services: `GatewayDiscordClient`, `ConfigContainer`.

## Config

A config object is a class or interface annotated with `@ConfigEntry("json-key")`. The usual shape is an Immutables interface:

```java
@Value.Immutable
@JsonDeserialize(as = ImmutableMyConfig.class)
@ConfigEntry("my_config")
public interface MyConfig {
    String someField();
}
```

`org.immutables:value` is `provided`. Generated `Immutable*` types land in `target/generated-sources/annotations`. `@JsonDeserialize(as = ...)` must name that generated class.

Read values with `configContainer.get(MyConfig.class)`.

Built-in entries:

- `"bot"` → `BotConfig` (token, presence, enabled_intents)
- `"interaction"` → `InteractionConfig`

Plain Jackson POJOs also work.

## Single implementation per app

These interfaces have one implementation. Ambiguity crashes startup. Resolve it with `@Primary` or `@Exclude`.

- `ConfigReader` — how `config.json` is loaded and how the Jackson `ObjectMapper` is built.
- `LoginHandler` — how the bot logs in.

`@Exclude` also keeps a class out of the scanner.

## Extensions

`BotrinoExtension`, registered with `provides` in `module-info.java`. The providing module does not need `@BotModule`.

Called in this order:

1. `onClassDiscovered(Class<?>)` — each class in a `@BotModule` module. Skip `@RdiService` classes here.
2. `onServiceCreated(Object)` — after RDI instantiates a service.
3. `provideExtraServices()` — extra RDI `ServiceDescriptor`s.
4. `provideExtraDiscoverableClasses()` — classes treated as if they lived in a `@BotModule` module.
5. `finishAndJoin()` — last step. The returned `Mono<Void>` may run forever (event listeners). An error that escapes terminates the JVM. Handle errors inside the chain.

`InteractionExtension` is the reference implementation.

## Documentation

Update the `website/docs/api/` page that describes the behavior you change, and the part of `README.md` that repeats it. The page list is in `botrino`.
