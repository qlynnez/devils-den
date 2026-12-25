# Devils Den

Mods e modpack de Minecraft **Java 1.20.1** com **Fabric**. O mundo é o teto do Nether de um MMORPG em realidade virtual: um inferno frio, o lixão dos desenvolvedores, de onde o jogador escapa por um portal (a história está em `docs/lore/`).

## O que tem aqui

| pasta | o que é |
|---|---|
| `mods/` | o código Java (nomes Mojmap) e os recursos de cada mod: texturas, modelos, sons, blockstates, worldgen |
| `pack/` | a estrutura do modpack (manifest e overrides) |
| `lab/` | os scripts Python que geram texturas, modelos, sons e estruturas, e que montam o modpack (`lab/monta_modpack.py`) |
| `docs/arquitetura/` | como o ambiente e cada mod funcionam |
| `docs/aprendizados/` | lições de modding para o 1.20.1 (o que não compila e por quê) |
| `docs/modpack/` | os mods de terceiros do pack, as versões e os conflitos |
| `docs/lore/` | a história do universo |

## Como compilar

Precisa do Java 17 para compilar os mods (o Gradle aceita rodar num JDK mais novo). Antes de compilar, ajuste em `mods/gradle.properties` as linhas `org.gradle.java.home` e `org.gradle.projectcachedir` para pastas da sua máquina, ou apague as duas. Depois, na pasta de um mod:

```
gradlew.bat build
```

Os textos, comentários e ids estão em português.
