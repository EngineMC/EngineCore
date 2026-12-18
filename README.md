<img src="./title.png" alt="EngineCore Title" width="1064">

## What is EngineCore?

Essentially, to develop mods for multiple mod-loaders _requires_ mod developers to rewrite parts of, or most of their mod. This can become repetitive, time-consuming, and can put people off from creating and maintaining official ports.

The sole purpose of the Engine project, which includes EngineCore, is to simplify the creation of multi-loader projects by providing extensive and flexible common APIs that work regardless of the mod-loader that you choose to run the game on. By doing so, making multi-loader projects can become just as easy (and fast) as making a mod that targets a single mod-loader.

EngineCore itself is the core library mod that provides a simple mod loading system for these mods, along with an event system and other core features used throughout Engine's ecosystem.

## What features does EngineCore provide?

<details>
<summary>Event System</summary>

As the core library within the Engine ecosystem, EngineCore provides an event system. This event system is a modified version of NeoForge's event bus but with some _new_ features added.

Similarly to (Neo)Forge, EngineCore splits events into two types: game events and mod events. Game events are posted to a single event bus called the _game bus_. On the other hand, each mod gets its own mod bus that mod events can be posted to. This is called a _mod bus_ and will only be created if required by the mod.

Currently, EngineCore only provides 4 mod events for you to use: the mod loading complete event, the common setup event, the client setup event, and the server setup event. Please note that these work on _any_ mod-loader and are fired at the appropriate time, even though Fabric _doesn't_ provide its own equivalent of these events.
</details>

<details>
<summary>Platform</summary>

EngineCore provides a few classes related to the platform the game is running on.

The `Platform` class allows getting information about the platform including:
- The distribution of the game (Client or Dedicated Server)
- The mod-loader used to launch the game
- Whether the game is running in an IDE
- The game, mods, or config directory

The `Dist` and `LoadEnvironment` enums represent a distribution of the game, or what distributions something can be loaded in.

The `ModLoader` enum represents a mod-loader that could be used to run the game.

Finally, the `@OnlyIn` annotation allows for classes, fields, or methods to be removed at runtime if loaded on an invalid distribution of the game.
</details>

<details>
<summary>Mod Metadata</summary>

EngineCore provides APIs for getting a mod list, which can be used to access a mod container or file.

A mod container stores a mod's event bus, metadata, and extensions (e.g. a config screen provider). While a mod file tracks the mods it contains, stores its scan data, and provides access to files contained within the `.jar` file.
</details>

<details>
<summary>Engine Mod Loader (EML)</summary>

EngineCore provides its own mod-loading API which allows mods to create custom language providers to discover and register entrypoints for a mod.

EML is EngineCore's built-in language provider which discovers classes with a specific annotation and registers an entrypoint for them.

EML has two of these annotations: `@ModEntrypoint` is a standard entrypoint which tells EML to load and construct the annotated class, while the `@ModEventListener` annotation tells EML to load the class and register any static methods with the `@SubscribeEvent` annotation to the appropriate event bus.

```java
import dev.engine.core.mod.ModContainer;

// Both annotations have optional parameters for specifying
// load environments, mod dependencies, and priorities.
@ModEntrypoint
public class ExampleMod {
    // EML supports the following constructor arguments by default:
    // Dist, ModLoader, ModContainer, and IEventBus
    public ExampleMod(ModContainer container) {
        // Mod initialization code can go here.
    }
}
```
</details>

<details>
<summary>Setup Services (Advanced)</summary>

Setup services are EngineCore's way of allowing mods to hook into the setup lifecycle. They can be created by implementing the `SetupService` interface and adding your implementation into a service file (that would be stored at `META-INF/services/dev.engine.core.setup.SetupService`).

This API is used internally by EngineCore to fire its own mod setup and mod loading complete events, along with being used to register EML's language provider.

The interface has 5 methods which you can override:
- `beforeModLoading()` – Allows running code just before mod-loading starts
- `afterModsInitialized()` – Allows running code after all mods are initialized but before setup events are fired
- `afterModLoading()` – Allows running code after mod loading is complete
- `getLanguages()` – Used to provide custom language providers
- `priority()` – Sets the order in which your service should be called
</details>

<details>
<summary>Transformer Services (Advanced)</summary>

Transformer services allow mods to transform classes at runtime. They can be created by implementing the `TransformerService` interface and adding your implementation into a service file (that would be stored at `META-INF/services/dev.engine.core.transformer.TransformerService`).

This API is used internally by EngineCore to process `@OnlyIn` annotations.

The interface has 4 methods which you can override:
- `prepareModFile()` – Prepares the transformer for a given mod file (e.g. reading configuration files)
- `prepare()` – Prepares the transformer
- `transform()` – Applies transformations to a given class
- `priority()` – Sets the order in which your service should be called
</details>

## Why was EngineCore created?

The development of the Engine project first began on the _10th of November 2025_, as an experimental side-project to see if such a library mod was possible. Library mods like [Architectury API](https://modrinth.com/mod/architectury-api) have existed for a while, but only include some of the more _basic_ features that each mod-loader provides. This includes but is not limited to: mod lists, registries, networking, and an event system. Engine however was an attempt to see if other, more complex APIs could have a common implementation. EngineCore was the first library mod within the Engine project and is designed to provide a simple, flexible mod loading system that works across multiple different mod-loaders.

## Downloads

You can download EngineCore on the following platforms:

- [Modrinth](https://modrinth.com/project/engine-core)
- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/engine-core/)
