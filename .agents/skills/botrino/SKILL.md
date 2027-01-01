---
name: botrino
description: Build and navigate the Botrino repository (JDK 17, JPMS, Maven). Use when working anywhere in this repo, before compiling, testing, or choosing which module to change.
---

# Botrino

Maven multi-module library. Java 17 (`java.version` in the parent POM). Discord4J 3.3.0. Current version: `1.2.1-SNAPSHOT`.

## Modules

- `api/` → artifact `botrino-api`, module `botrino.api`. Core framework.
- `interaction/` → artifact `botrino-interaction`, module `botrino.interaction`. Optional Discord interaction library, loaded as a `BotrinoExtension`.
- `archetype/` → Maven archetype that bootstraps a bot project.
- `website/` → Docusaurus docs. Not a Java module.

For services, config, extensions, or the Discord gateway, follow `botrino-services`. For commands, components, privileges, or cooldowns, follow `botrino-interactions`. For tests, follow `botrino-testing`.

## Build

```bash
mvn install
mvn install -pl api
mvn install -pl interaction
mvn test
mvn install -DskipTests
mvn javadoc:aggregate
```

`mvn release:prepare release:perform` needs a GPG key and OSSRH credentials. Do not run it unless asked.

## Modules and scanning

A bot module that must be scanned is `open` and annotated with `@BotModule` on `module-info.java`. `open` is required. The annotation alone does not enable scanning.

Extensions are not scanned that way. They are `ServiceLoader` providers: `provides BotrinoExtension with MyExtension` in `module-info.java`.

Match the existing MIT header on Java sources you create. Do not restamp the copyright year on a file whose logic you did not change.

## Documentation

The product guide is `website/docs/`, published at https://botrino.alex1304.com. `website/sidebars.js` is the page list. `website/README.md` is how to run the Docusaurus site, not the guide.

- `website/docs/intro.mdx` and `website/docs/getting-started.mdx`
- `website/docs/api/working-with-services.mdx`, `configuring-your-bot.mdx`, `customizing-the-discord-client.mdx`, `extensions.mdx`, `i18n.mdx`. Follow `botrino-services` when changing that behavior.
- `website/docs/interaction-library/overview.mdx`, `configuration.mdx`, `creating-commands.mdx`, `acknowledging-interactions.mdx`, `dealing-with-components.mdx`, `privileges.mdx`, `cooldowns.mdx`, `handling-errors.mdx`, `filtering-and-adapting-events.mdx`. Follow `botrino-interactions` when changing that behavior.

`README.md` repeats the introduction, getting started, and a short interaction section. `interaction/README.md` repeats the interaction guide. A behavior change updates the `.mdx` page and every README section that states the same behavior. Adding or removing a page also updates `website/sidebars.js`.

Public types in `api/` and `interaction/` already have Javadoc. It is published with `mvn javadoc:aggregate`. Update the existing Javadoc when that type's contract changes. A new public type gets a short Javadoc in the style of its neighbors.
