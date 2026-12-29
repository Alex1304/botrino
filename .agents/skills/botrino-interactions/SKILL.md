---
name: botrino-interactions
description: Botrino Discord interaction commands, acknowledgment, grammar, components, privileges, and cooldowns. Use when adding or changing a command, a component listener, or code in botrino-interaction.
---

# Botrino interactions

`botrino-interaction` is a `BotrinoExtension`. A bot enables it with `requires botrino.interaction;` and an `"interaction"` object in `config.json` (it may be empty). Commands are then discovered from `@BotModule` modules.

## Command kinds

| Annotation | Listener | Context |
|---|---|---|
| `@ChatInputCommand` | `ChatInputInteractionListener` | `ChatInputInteractionContext` |
| `@UserCommand` | `UserInteractionListener` | `UserInteractionContext` |
| `@MessageCommand` | `MessageInteractionListener` | `MessageInteractionContext` |
| `@ComponentCommand` | `ComponentInteractionListener<T>` | `ButtonInteractionContext` or `SelectMenuInteractionContext` |

`run` returns `Publisher<?>`. Never return null.

A command class may also be `@RdiService` so its constructor receives services.

## Calling Discord

Interaction replies go through the event, not through extra methods on the context:

```java
return ctx.event().createFollowup("Pong !");
```

`ctx.event()`, `ctx.user()`, and `ctx.channel()` are the accessors. `ChatInputCommandGrammar.resolve` takes the event: `grammar.resolve(ctx.event())`.

After the framework has deferred the interaction, send with `createFollowup` or `editReply`, not `reply`.

## Acknowledgement

The framework acks before `run`, using `@Acknowledge` on the listener class, or `InteractionConfig.defaultACKMode()` when the annotation is absent or `DEFAULT`.

- `DEFER` / default: `deferReply`. For a `ComponentInteractionEvent`, `deferEdit`.
- `DEFER_EPHEMERAL`: same, ephemeral.
- `NONE`: no ack. Only then is `reply()` valid inside `run`.

On a command with subcommands, `@Acknowledge` on the parent `@ChatInputCommand` class is ignored. The framework reads the annotation from the listener class. Put it on each subcommand listener.

## Subcommands

The parent carries `@ChatInputCommand` and the `subcommands` / `subcommandGroups` arrays. The parent does not implement `ChatInputInteractionListener`. Each subcommand points at its listener with `listener = SubClass.class`. Nested listener classes are `static`.

## Options

```java
private final ChatInputCommandGrammar<Options> grammar = ChatInputCommandGrammar.of(Options.class);

@Override public List<ApplicationCommandOptionData> options() { return grammar.toOptions(); }

@Override public Publisher<?> run(ChatInputInteractionContext ctx) {
    return grammar.resolve(ctx.event()).flatMap(opts -> ctx.event().createFollowup(opts.myArg));
}

private static class Options {
    @ChatInputCommandGrammar.Option(type = STRING, name = "my-arg", description = "...", required = true)
    String myArg;
}
```

An optional `INTEGER`, `NUMBER`, or `BOOLEAN` field must be the boxed type (`Long`, `Double`, `Boolean`). A primitive is a `NullPointerException` when the option is absent. Absent optional values are null.

## Components

Two patterns:

1. Permanent listener: `@ComponentCommand("fixed-custom-id")`. Runs for every interaction with that custom id.
2. One-shot wait inside `run`: `ctx.awaitButtonClick(customId)` or `ctx.awaitSelectMenuItems(customId)`. The custom id must be unique per in-flight call. Use `UUID.randomUUID()`. The await times out after `ctx.getAwaitComponentTimeout()`.

`MessagePaginator.paginate(ctx, pageCount, state -> Mono<MessageCreateSpec>)`. `state` provides `previousButton()`, `nextButton()`, and `closeButton()`.

## Privileges and cooldowns

Override `privilege()` to return a `Privilege`. `Mono.empty()` grants. A `PrivilegeException` denies. Compose `Privileges.checkPermissions`, `checkRoles`, and `guildOwner` with `and` and `or`.

Override `cooldown()` with `Cooldown.of(maxUses, Duration)`. Applied per user.

## One implementation per app

`InteractionErrorHandler` and `InteractionEventProcessor`. Same rule as `ConfigReader`: `@Primary` or `@Exclude`, otherwise startup fails. No-arg constructor unless the class is an `@RdiService`.

`InteractionEventProcessor.filter` drops events. `computeLocale` returns `Mono<Locale>`. Empty means the default locale.

## i18n

`InteractionContext` is a `Translator`. `translate("BundleName", "key", args...)` uses `MessageFormat` placeholders (`{0}`, `{1}`). Bundles are `.properties` files under `src/main/resources`. The locale comes from `InteractionEventProcessor.computeLocale`.

## Documentation

Update the `website/docs/interaction-library/` page that describes the behavior you change, the same behavior in `interaction/README.md`, and the interaction section of `README.md` when it states that behavior. The page list is in `botrino`.
