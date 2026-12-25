# Badge Library

A small Fabric library for showing colored icon badges above players' heads.

**This is a library. It adds no badges, items or commands on its own.** Install it if another mod requires it, or use it to build your own.

## Features
- Up to 5 badges side by side, centered above the name tag
- Any icon from your own bitmap font, tinted any color
- Badges are saved, kept through death and synced to other players
- "Leading" badges, computed on the fly and always shown first (ranks, levels, roles)
- A helper for drawing badges in your own HUD

Works on players and mannequins.

## Requirements
- Minecraft 26.4.1
- Fabric Loader and Fabric API
- Java 25
- Install on **both server and client**

## For developers

### Add the dependency

#### GitHub Pages Maven (Recommended)
```groovy
repositories {
	maven {
		name = "BadgeLib"
		url = "https://eeebsiekat.github.io/badgelib/"
	}
}

dependencies {
	implementation "net.eeebsiekat:badgelib:1.0.0"
}
```

#### Local build (`mavenLocal()`)
If you build from source locally:
```bash
./gradlew publishToMavenLocal
```
Then add `mavenLocal()` to `repositories` and use `implementation "net.eeebsiekat:badgelib:1.0.0"` in `dependencies`.

#### Modrinth Maven (once approved)
```groovy
// straight from the modrinth page
repositories {
    exclusiveContent {
        forRepository {
            maven {
                name = "Modrinth"
                url = "https://api.modrinth.com/maven"
            }
        }
        // forRepositories(fg.repository) // Uncomment when using ForgeGradle
        filter {
            includeGroup "maven.modrinth"
        }
    }
}

// Standard Gradle dependency
dependencies {
    implementation "maven.modrinth:lzzvC6gX:rKMig6UL"
}

// Legacy Loom dependency
dependencies {
    modImplementation "maven.modrinth:lzzvC6gX:rKMig6UL"
}
```

Add `"badgelib": ">=1.0.0"` to `depends` in your `fabric.mod.json`.

### 1. Make a font
`assets/examplemod/font/badges.json`:
```json
{
  "providers": [
    { "type": "bitmap", "file": "examplemod:font/star.png", "height": 8, "ascent": 7, "chars": ["\uE000"] }
  ]
}
```
Put the image at `assets/examplemod/textures/font/star.png`. White art takes the badge color best.

### 2. Register the icon
Do this in your **main** initializer, so both sides know it.
```java
Identifier star = Identifier.fromNamespaceAndPath("examplemod", "star");
Identifier font = Identifier.fromNamespaceAndPath("examplemod", "badges");

BadgeApi.registerIcon(star, font, '\uE000');
```

### 3. Give it to someone (server side)
```java
BadgeApi.add(player, new Badge(star, 0xFFD700)); // false if no free slot
BadgeApi.has(player, star);
BadgeApi.remove(player, star);
BadgeApi.clear(player);
```

### Leading badges
```java
BadgeApi.addLeading(entity ->
        entity instanceof Player ? new Badge(star, 0xFFFFFF) : null);
```
The function runs on both sides, so only read data that is synced to clients.

### Drawing in a HUD (client)
```java
Component text = BadgeText.build(entity); // null if there are no badges
```
