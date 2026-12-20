# SBW Battlefield FX — аддон для Superb Warfare

Аддон для мода **[Superb Warfare](https://github.com/Mercurows/SuperbWarfare)**, который переделывает взрывы, дым и пыль и добавляет лёгкий звуковой слой.

| Сборка | Minecraft | Загрузчик | Java | Superb Warfare |
|---|---|---|---|---|
| `forge-1.20.1/` | 1.20.1 | Forge 47.x | 17 | 0.8.9.2 и новее (ветка 1.20) |
| `neoforge-1.21.1/` | 1.21.1 | NeoForge 21.1.x | 21 | 0.8.9.2 и новее (ветка 1.21) |

Аддон нужен **и на сервере, и на клиенте**: он регистрирует типы частиц.
Исходный код поделён так: общая логика лежит в `common/`, а в папках загрузчиков только обвязка.

---

## Что делает аддон

| № | Требование | Как сделано | Где в коде |
|---|---|---|---|
| 1 | Остов уничтоженной техники не чернеет | SBW затемняет остов через `TextureBrightnessHandler.getBrightenedTexture(tex, 0.3f)`. Миксин возвращает исходную текстуру. Вместо потемнения на остове появляются огонь, чёрный дым, потом тление. | `mixin/TextureBrightnessHandlerMixin`, `client/WreckTracker` |
| 2 | Выстрел танка, БТР или БМП: дым и пыль у орудия | По событию SBW `ClientVehicleFireEvent` создаются: струя газов, боковой выхлоп, дым, который остаётся у ствола, кольцо пыли на земле вокруг орудия и пыль, брошенная вперёд по земле. Пулемёты игнорируются. | `client/MuzzleFx` |
| 3 | Взрыв: дым и пыль, на песке, гравии и земле гуще и шире | Миксин на `ParticleTool.spawnExplosionParticlesClient`. Материал под взрывом определяется по блоку (`Surface`). Песок, гравий и земля дают плотность ×1.6–2.0 и охват ×1.3–1.6. Добавляется тёмный дымовой столб, дымка и комья грунта. Старые ванильные клубы дыма SBW можно отключить, вспышки и огонь SBW остаются. | `mixin/ParticleToolMixin`, `client/ExplosionFx`, `client/Surface` |
| 4 | Попадание в стену: материал высыпается наружу и внутрь | Осколки с текстурой самого блока летят вдоль нормали наружу. За стеной сканируются 3 блока. Если там полость (комната, проём), материал и пыль сыплются внутрь. | `client/ImpactFx#wallImpact` |
| 5 | Клубы пыли при пролёте снаряда над землёй | Клиент отслеживает только тяжёлые снаряды. Траектория между тиками интерполируется, под снарядом поднимаются клубы. | `client/FlybyTracker` |
| 6 | Ветер и долгая жизнь частиц | Ветер (`FxWind`) считается из игрового времени, сеть для него не нужна. Направление и сила меняются, бывают порывы, в дождь и грозу ветер сильнее. Частица живёт 10–45 с. Начальный импульс гасится, и скорость подтягивается к ветровой, так что дым стелется и не идёт столбом. | `client/FxWind`, `client/DustParticle` |
| 7 | Попадание в БТР или БМП: те же эффекты, но заметно меньше | `ProjectileHitEvent.HitEntity`: у танка множитель 1.0, у БТР и БМП 0.45, у остальной техники 0.35. Снаряд 30 мм (`small_cannon_shell`) даёт ещё ×0.4. | `server/ServerFx`, `client/ImpactFx#vehicleHit` |
| 8 | Монотонная текстура, не полностью прозрачная | В каждом пикселе RGB = 255,255,255 (в том числе в прозрачных). Меняется только альфа, максимум 0.8. Цвет задаётся тонировкой частицы. При наложении нет тёмных полос и тёмных каёмок. Текстуры генерирует `tools/gen_textures.mjs`. | `common/src/main/resources/assets/sbwfx/textures/particle` |
| — | Переработка звука | Без новых .ogg. Через несколько тиков после попадания или взрыва слышен звук оседающих обломков (по материалу блока). Крупные взрывы дают низкий гул с задержкой по расстоянию. Громкость настраивается. | `client/FxSound` |

### Нагрузка на TPS

* **Сервер.** Вся серверная логика занимает один класс, `server/ServerFx`. На попадание снаряда он отправляет ближайшим игрокам одну «частицу-эмиттер» (~25 байт, штатный пакет Minecraft), без своего сетевого канала. Лимит 16 эффектов в тик, на технику есть кулдаун, пули отсекаются сразу. Тикающих сущностей, сканов чанков и изменений блоков нет.
* **Взрывы, выстрелы, остовы, пролёт снарядов, ветер.** Это клиентская логика на уже существующих событиях SBW, сервер её не считает.
* **Клиент.** Есть бюджет частиц (`maxParticles`, по умолчанию 2500) и LOD по дальности. Учитывается настройка «Частицы» (все, уменьшенные, минимальные). Чем ближе заполнение лимита, тем меньше новых частиц. Частицы без коллизий и дешёвые в тике.

---

## Сборка

Нужен JDK 17 для `forge-1.20.1` и JDK 21 для `neoforge-1.21.1`. Установка Gradle не нужна, есть wrapper.

```bash
# 1.20.1 Forge
cd forge-1.20.1
./gradlew build          # jar: build/libs/sbw-battlefield-fx-forge-1.20.1-1.0.0.jar

# 1.21.1 NeoForge
cd ../neoforge-1.21.1
./gradlew build          # jar: build/libs/sbw-battlefield-fx-neoforge-1.21.1-1.0.0.jar
```

Superb Warfare подтягивается как `compileOnly` из Modrinth Maven (`maven.modrinth:superb-warfare:<id версии>`). Id версий лежат в `gradle.properties` (`sbw_version_id`). Чтобы собрать под другую версию SBW, возьмите её id на странице версии в Modrinth.

**Если javac ругается** на `class file for ... not found` (SBW ссылается на GeckoLib, Simple Bedrock Model и т. п.), положите нужные jar-ы в `forge-1.20.1/libs` или `neoforge-1.21.1/libs`. Они подключатся как `compileOnly`.

**Отладка.** Лучше собрать jar и положить его в сборку с SBW (Prism и т. п.). Запуск `runClient` из Gradle требует всех зависимостей SBW в dev-среде.

Перегенерировать текстуры (нужен только Node.js, без зависимостей):

```bash
node tools/gen_textures.mjs
```

## Установка

1. Установите Superb Warfare нужной версии и его зависимости.
2. Положите `sbw-battlefield-fx-*.jar` в `mods/` на сервере и на клиентах.

## Конфиг

Файл `config/sbwfx-common.toml`. Серверные значения читает сервер, клиентские — клиент.

| Ключ | По умолчанию | Описание |
|---|---|---|
| `features.keepWreckTexture` | true | не затемнять текстуру остова |
| `features.wreckEffects` | true | огонь и дым над остовом |
| `features.muzzleEffects` | true | дым и пыль при выстреле орудия |
| `features.explosionEffects` | true | переработанные взрывы |
| `features.replaceVanillaSmoke` | true | убрать ванильный дым SBW из взрывов |
| `features.impactEffects` | true | осыпание материала стен и земли |
| `features.flybyDust` | true | пыль под низко летящим снарядом |
| `features.vehicleHitEffects` | true | эффекты попаданий в технику |
| `features.soundRework` | true | звуковой слой |
| `wind.windEnabled` / `windStrength` / `windChangeSpeed` | true / 1.0 / 1.0 | параметры ветра |
| `wind.lifetimeMultiplier` | 1.0 | время жизни частиц |
| `performance.densityMultiplier` | 1.0 | количество частиц |
| `performance.maxParticles` | 2500 | лимит живых частиц аддона |
| `performance.effectDistance` | 160 | дальность эффектов на клиенте |
| `performance.networkRange` | 160 | радиус рассылки эффектов попаданий |
| `performance.wreckSmokeSeconds` | 300 | сколько секунд дымит остов |
| `performance.soundVolume` | 1.0 | громкость звукового слоя |

## Структура

```
sbw-battlefield-fx/
├── README.md
├── common/                      # общий код и ресурсы обеих версий
│   └── src/main/
│       ├── java/dev/sbwfx/
│       │   ├── common/          # FxSettings, ProjectileProfiles, FxKind
│       │   ├── client/          # частицы, ветер, взрывы, дульный дым, остовы…
│       │   ├── server/          # ServerFx — единственная серверная логика
│       │   └── mixin/           # TextureBrightnessHandlerMixin, ParticleToolMixin
│       └── resources/assets/sbwfx/{particles,textures/particle}
├── forge-1.20.1/                # build.gradle, settings.gradle, gradle.properties, src/
├── neoforge-1.21.1/             # build.gradle, settings.gradle, gradle.properties, src/
└── tools/gen_textures.mjs       # генератор монотонных текстур
```

В `forge-1.20.1` и `neoforge-1.21.1` отличаются только классы, зависящие от API загрузчика: главный класс, конфиг, регистрация частиц, `FxEmitterOptions` (Codec и StreamCodec) и подписки на события.

## Что с чем связано в SBW

Аддон опирается на следующие места SBW. Они совпадают в ветках `0.8.9.2-1.20` и `0.8.9.2-1.21`.

* `api.event.ClientVehicleFireEvent` — выстрел техники (клиент);
* `api.event.ProjectileHitEvent.HitBlock` и `HitEntity` — попадания;
* `tools.ParticleTool.spawnExplosionParticlesClient(...)` и приватный `sendParticleClient(...)` — клиентские взрывы;
* `client.renderer.TextureBrightnessHandler.getBrightenedTexture(...)` — затемнение остова;
* `VehicleEntity.isWreck`, `getVehicleType()`, `getShootPos(...)`, `getShootVec(...)`.

Миксины сделаны с `require = 0` и `"required": false`. Если SBW переименует метод, аддон не уронит игру: отключится нужная часть, а в логе будет предупреждение Mixin. В новых версиях SBW эти сигнатуры стоит перепроверить.

## Расширение

* **Другие снаряды.** Добавьте подстроку id сущности и масштаб в `ProjectileProfiles`.
* **Другая техника.** Правьте `MuzzleFx#vehicleScale` и фильтр названий оружия.
* **Свои материалы.** `Surface#of` задаёт цвет, плотность и охват пыли для блоков и тегов.
* **Свои звуки.** Добавьте `sounds.json` и вызывайте их из `FxSound`.

## Статус проверки

Проект написан по исходникам SBW (ветки `0.8.9.2-1.20` и `0.8.9.2-1.21`) и актуальным API Forge 47 и NeoForge 21.1. В среде, где он создавался, не было JDK, поэтому **jar не собирался и в игре код не запускался**. Первую сборку и пробный запуск нужно сделать у себя. Типичные мелочи при первой сборке: версии плагинов Gradle, `libs/` для `compileOnly`, внешний вид частиц (множители в `Fx*` легко подправить).

## Лицензия

GPL-3.0-or-later (совместимо с лицензией SBW). Модели и текстуры SBW аддон не использует.
