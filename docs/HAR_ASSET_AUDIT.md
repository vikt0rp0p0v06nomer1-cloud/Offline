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
