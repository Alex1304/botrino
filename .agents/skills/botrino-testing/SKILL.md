---
name: botrino-testing
description: Unit-test Botrino with JUnit. Use when adding or changing a test, or when a plan says to cover Markdown, messages, grammar, or interactions. Do not use a GatewayDiscordClient.
---

# Botrino tests

Run `mvn test`. Tests live in `api/src/test/java/` and `interaction/src/test/java/`. The test classpath has JUnit Jupiter only. Do not add Mockito, reactor-test, or another test library. Do not change the JUnit version pin.

The existing style is `ConfigUtilsTest`: a public test class, JUnit assertions, no extension.

## No gateway

Do not construct, mock, or log in `discord4j.core.GatewayDiscordClient`. Do not construct `botrino.interaction.InteractionService`. That service takes the client, and creating the client logs in. There is no test double for it.

Do not write a test whose subject cannot be called without those types. Do not spend the run trying to fake a gateway, a `ModalSubmitInteractionEvent`, or a `ChatInputInteractionEvent`.

Safe to construct: `Markdown`, `MessageUtils` specs, `ChatInputCommandGrammar.toOptions()`, and `ConfigUtils`. `toOptions()` reads annotations and returns option data. It does not need a client.

Not safe: `InteractionService`, `ModalSubmitInteractionContext` (it is built with that service), listeners, and `ChatInputCommandGrammar.resolve` (it takes a chat-input event).

If a requested check can only run through an unsafe type, test the pure helper the production code calls. If there is no such helper, leave that behavior untested and say so. Do not invent a gateway test to satisfy the plan.
