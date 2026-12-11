# HAR asset audit — 2026-12-10

Source: second user-provided `yandex.ru.har` (279 network entries). This document records metadata visible in that capture only. It does not contain or redistribute the game files.

## Confirmed client structure

- Unity WebGL client.
- Addressables settings: `StreamingAssets/aa/settings.json`.
- Addressables catalog: `StreamingAssets/aa/catalog.bin` (37,829 bytes in HAR).
- Catalog hash: `StreamingAssets/aa/catalog.hash` (32 bytes).
- Remote Addressables hash URL: `https://s3.eponesh.com/games/files/8509//catalog_1.0.hash`.
- Remote bundle directory observed: `https://s3.eponesh.com/games/files/8509/`.
- Unity WebAssembly response captured: 7,893,942 bytes.
- Unity framework response captured: 95,820 bytes.
- Unity data file request returned HTTP 304 in this HAR, so its body is not present in this capture.

## Bundle metadata observed

The capture contains 57 HEAD requests to `s3.eponesh.com` with HTTP 200. They describe 17 unique bundle files. Their reported Content-Length values total **90,067,289 bytes (85.9 MiB)**. These are metadata sizes, not bytes downloaded into the HAR.

| Asset group / file | Reported size |
|---|---:|
| Managers prefab bundle | 14,124,737 B |
| Unity builtin assets bundle | 3,058,129 B |
| Mono scripts bundle | 19,163 B |
| Weapons separated 1 | 6,175,155 B |
| Weapons separated 2 | 4,265,300 B |
| Weapons separated 3 | 4,895,873 B |
| Weapons separated 4 | 5,557,645 B |
| Weapons separated 5 | 5,185,695 B |
| Weapons separated 6 | 2,732,926 B |
| Weapons separated 7 | 2,292,420 B |
| Weapons separated 8 | 3,131,521 B |
| Weapons separated 9 | 2,289,125 B |
| Weapons separated 10 | 1,277,749 B |
| Weapons separated 11 | 3,354,371 B |
| Weapons separated 12 | 3,566,770 B |
| Vehicles bundle | 7,932,716 B |
| Scene: Archipelago Revisited | 20,207,994 B |

## Important limitation

The 57 S3 bundle requests are **HEAD**, not GET. The only S3 GET in the capture is the 32-byte `catalog_1.0.hash`. Therefore this HAR confirms the asset names and advertised sizes, but it does **not** contain the actual scene, weapon, vehicle, or manager bundle payloads.

The catalog itself is present in the HAR and includes Addressables entries for scenes, weapon collections, vehicles, and other content. The catalog can guide a later asset download audit, but it is not a substitute for the bundle files.

## Next capture procedure

1. Open DevTools before reloading the game.
2. In Network, enable **Disable cache**.
3. In DevTools > Application > Service Workers, enable **Bypass for network** if a service worker is controlling the page.
4. Reload with `Ctrl+Shift+R`, wait for the game to finish loading, and enter a match.
5. In Network, filter by `s3.eponesh.com` and verify whether asset bundle requests use **GET** and return HTTP 200 with non-zero transferred size.
6. Export **HAR (sanitized)** and attach it.

Do not use “Clear site data” unless local game progress is expendable; it may erase browser-stored saves/settings.

## Porting status

No Android APK has been built. No Unity AssetBundle payloads have been obtained from this HAR. The next engineering gate is acquiring the actual bundle payloads and then checking whether the client can initialize and play without its remote services.

## Архив карты: фактическая проверка payload (2026-12-11)

Получен и проверен файл `defaultlocalgroup_scenes_assets_game_scenes_archipelago_revisited.unity_61484dca9a6fea03f7e4399b4517fb71.bundle`.

- Размер: 20,207,994 байта (совпадает с Content-Length из HAR).
- SHA-256: `c352c22b6f204520f0b67f0ba444086d4bec8459111286efeaefa480d4b9bf22`.
- Заголовок: `UnityFS`, format version 8, player version `5.x.x`, Unity version `6000.2.12f1`.
- Block-info: 285 блоков; все блоки успешно распакованы LZ4.
- Размер распакованных блоков: 37,296,708 байт.
- В архиве три записи:
  - `CAB-7a12aef59d56d0748c28277be3178562.sharedAssets` — 28,979,220 байт;
  - `CAB-7a12aef59d56d0748c28277be3178562.resource` — 2,897,184 байта;
  - `CAB-7a12aef59d56d0748c28277be3178562` — 5,420,304 байта.
- В resource-файле обнаружен MP4-контейнер с AAC-аудиопотоком длительностью около 115.96 секунды (проверено ffprobe).
- В сериализованных файлах встречаются Unity-типы и поля, связанные с Material, Mesh, MeshRenderer, Terrain, TerrainData, TerrainCollider и NavMeshData.

Распаковка UnityFS подтверждена. Однако полноценный разбор таблиц объектов, связей, геометрии, текстур и иерархии сцены ещё не выполнен; упоминания типов в сериализованных данных сами по себе не означают, что модели или текстуры уже извлечены. Следующий этап — разобрать SerializedFile metadata/object table и сопоставить PPtr-ссылки между CAB-файлами.


## Повторный разбор HAR: Addressables catalog.bin (2026-12-11)

В загруженном `yandex.ru.har` найдены и извлечены полные тела ответов:
- `StreamingAssets/aa/catalog.bin`: 37,829 байт; SHA-256 `81c6154a2bdb708b3594a8cd089ae5ad847a58149af2cf85c41ab11d4a3cc3bc`.
- `StreamingAssets/aa/catalog.hash`: 32 байта.

В бинарном каталоге читаются записи Addressables и имена ресурсов. Извлечён инвентарь из 69 полных bundle-имён:
- 39 сцен;
- 12 пакетов Weapons Separated;
- остальные 18 записей включают менеджеры, Unity built-in assets, MonoScripts, транспорт и определения модификаций.

Сцены, обнаруженные в каталоге: Archipelago Revisited, ArchipelagoZero, Austere Moor, Baneburg, Bayfortress, Border Highway, Bunker, Cargo Swing On, Castle Island, Desert Sea, Echo Base, Exclusion Zone, Factory, Farmers Village, Fort9, Foy, Front9, Green, Hinterland, Holidays, Kingsland, Marge, Mars, Mountain Plato, Neo Babel, Night City, Shanghai, Ocean, Poolrooms, Rigel Falls, Slums, Street Sweeper, Tunnel, Volgodon, Well, Wildcat, Wooded Hills, Wooded Hills Snow, WW2.

HAR содержит 57 HEAD-запросов, относящихся к 17 уникальным S3 bundle URL. По ним известны Content-Length, ETag и Last-Modified; суммарный размер этих 17 уникальных пакетов — 90,067,289 байт. В HAR нет GET-тел этих S3-пакетов: для них записаны только HEAD-ответы. Поэтому каталог и метаданные позволяют составить точную карту ресурсов, но не означают, что все 69 пакетов скачаны.

Для повторного использования собран архив `har_catalog_audit.zip` с исходными байтами `catalog.bin`, `catalog.hash`, JSON-манифестом и списком bundle-имён. Это артефакт анализа, не APK и не реализация загрузчика.


## Декодирование бинарного Addressables catalog.bin (2026-12-11)

Каталог успешно прочитан как Unity Addressables binary catalog v2 (magic `0x0de38942`). Разбор выполнен по структуре бинарного каталога; извлечены таблицы адресов, resource locations, провайдеры и `AssetBundleRequestOptions`.

Результаты:
- Locator ID: `AddressablesMainContentCatalog`.
- Build result hash: `6a9388e80a07c9d9a2387650f5d64599`.
- 209 пар key/location.
- 140 уникальных location-объектов с учётом зависимостей.
- 71 уникальный AssetBundle URL.
- Сумма `m_BundleSize` по всем 71 bundle: 1,424,725,705 байт (около 1.33 GiB). Это сумма заявленных размеров каталога, а не объём уже скачанных файлов.
- 39 Addressables-сцен; у каждой сцены в каталоге прослеживаются зависимости на её scene bundle, Unity built-in assets и MonoScripts.
- Категории 71 bundle: 39 сцен, 12 Weapons Separated, 16 mod definitions, 1 managers, 1 vehicles, 1 Unity built-in assets, 1 MonoScripts.
- Для 17 URL, на которые HAR записал HEAD, `m_BundleSize` из каталога точно совпал с HTTP `Content-Length`.

Для каждого AssetBundle извлечены internal URL, имя, hash, CRC32, размер и связи. Для адресуемых ресурсов извлечены ключ, provider, тип объекта и зависимости. Полный результат лежит в `har_catalog_audit.zip` (decoded_catalog.json, bundle inventory, scene dependency CSV, оригинальные catalog.bin/catalog.hash).

Ограничения: HAR содержит только HEAD-ответы для S3 AssetBundle URL, а не тела этих 71 bundle. Следовательно, мы теперь знаем точный список, размеры, контрольные значения и зависимости, но фактически загружен и распакован пока только bundle карты Archipelago Revisited. Остальные bundle ещё требуется получить отдельными GET-запросами.


## Managers prefab bundle: проверка и распаковка (2026-12-11)

Получен файл `defaultlocalgroup_assets_assets_game_originalgame_prefabinstance__managers.prefab_a716315e7e2be4121a20445594a22ee5.bundle`.

- Размер: 14,124,737 байт; совпадает с Content-Length из HAR.
- SHA-256: `f6ee0011dc263f9d529506388706657b21ae6310ab326743f3c38f9119d5adee`.
- UnityFS format v8, Unity revision `6000.2.12f1`, flags `0x243`.
- 216 LZ4-блоков успешно распакованы без ошибок; распакованный payload — 28,216,699 байт.
- Две записи: CAB — 24,442,540 байт; resource — 3,774,159 байт.
- В CAB найдены сериализованные поля/типы и идентификаторы, связанные с оружием, игроком, транспортом, игровыми режимами, командами, точками появления, флагами, камерами, звуком и мобильным UI.
- Среди конкретных идентификаторов: `playerPrefab`, `ingameUiPrefab`, `mobileInputCanvas`, `_weaponCollections`, `_vehiclesContentAddress`, `gameModePrefab`, `spawnGroup`, `flagUIContainer`, `weaponEntryPrefab`, `minimapSpawnPointPrefab`, `thirdPersonCamera`, `playerManualRespawnDelay`.
- Создан архив `managers_bundle_extracted.zip` с CAB, resource, JSON-манифестом и списком 578 релевантных строковых идентификаторов.

Важно: это успешная распаковка UnityFS и инвентаризация строк/полей, но не полное декодирование таблицы SerializedFile, MonoBehaviour script GUID, иерархии prefab и PPtr-ссылок. Идентификаторы показывают, какие подсистемы представлены в сериализованных данных, но сами по себе ещё не доказывают готовность извлечённых prefab к запуску.
