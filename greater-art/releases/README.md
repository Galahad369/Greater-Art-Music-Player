# Android preview archive

**Current Android beta:** [source and build status](../HANDOFF.md#current-android-builds). New builds use `0.x` until the owner starts the Google Play launch.

The signed APKs here predate beta numbering. Their `1.x` names are historical, not a Google Play launch. The last verified preview was [1.21.93](../docs/RELEASE_1.21.93.md). Do not use a filename sort to decide which APK can update another. Use the Android version code and check the signing certificate.

## Historical rebuild plan

These are **source leads, not rebuilt APKs**. The table covers the 43 tracked previews at the beta transition. Each listed commit declares the corresponding version name and code in Gradle. That alone does not prove the APK came from that commit. Resolve multiple candidates against original receipts and check the build inputs and signing identity before attempting a reconstruction.

If a historical build is needed, use the corresponding `0.minor.patch` name in an isolated archive build. Preserve the original, keep any reconstruction out of the update channel, and record its own source, version code, signature, hash and device checks. Never relabel old bytes or install an older build over current user data.

| Original APK | Original code | Candidate source commits |
| --- | ---: | --- |
| [1.21.93](GreaterArt-1.21.93.apk) | 316 | [58048b54](https://github.com/Galahad369/Greater-Art-Music-Player/commit/58048b54e4119c3aad50ca99d4595afe479653c3) |
| [1.21.80](GreaterArt-1.21.80.apk) | 303 | [3b490223](https://github.com/Galahad369/Greater-Art-Music-Player/commit/3b490223f1f1a24d70dd8ca78c8e2802f10cce81) |
| [1.21.78](GreaterArt-1.21.78.apk) | 301 | [e52f6e01](https://github.com/Galahad369/Greater-Art-Music-Player/commit/e52f6e017a94f4cc1a3f949b5ae0135f8b29394f) |
| [1.21.77](GreaterArt-1.21.77.apk) | 300 | [36a3ca9a](https://github.com/Galahad369/Greater-Art-Music-Player/commit/36a3ca9a49541241c6adf98e7a6fc22749f9eb2e) |
| [1.21.76](GreaterArt-1.21.76.apk) | 299 | [acc09fc1](https://github.com/Galahad369/Greater-Art-Music-Player/commit/acc09fc1233649f8cb592f1adffbf6ee03692dc6) |
| [1.21.75](GreaterArt-1.21.75.apk) | 298 | [b1437868](https://github.com/Galahad369/Greater-Art-Music-Player/commit/b1437868abbfc972414aa6dbe76358dcd69d572b) |
| [1.21.39](GreaterArt-1.21.39.apk) | 262 | [702976a7](https://github.com/Galahad369/Greater-Art-Music-Player/commit/702976a7598ebd319ec967d0944bc5f40e8e95eb) |
| [1.21.37](GreaterArt-1.21.37.apk) | 260 | [b47d96c6](https://github.com/Galahad369/Greater-Art-Music-Player/commit/b47d96c620a9ed5db0fd8c8e1e92df8857c99c6e) |
| [1.21.32](GreaterArt-1.21.32.apk) | 255 | [e1d86970](https://github.com/Galahad369/Greater-Art-Music-Player/commit/e1d86970e00459b3d8ff481985f61f15d32b27ec) or [b56e90c7](https://github.com/Galahad369/Greater-Art-Music-Player/commit/b56e90c79d571318d1f1b8cf9736e1af69070b9d) |
| [1.21.18](GreaterArt-1.21.18.apk) | 241 | [2edb328a](https://github.com/Galahad369/Greater-Art-Music-Player/commit/2edb328a756678062402c56876326ddb12f5e221) |
| [1.21.16](GreaterArt-1.21.16.apk) | 239 | [d7dbf181](https://github.com/Galahad369/Greater-Art-Music-Player/commit/d7dbf1812466fe2e71c1e8e9471e51b1c3ff9e31) |
| [1.21.15](GreaterArt-1.21.15.apk) | 238 | [9ed8fe95](https://github.com/Galahad369/Greater-Art-Music-Player/commit/9ed8fe95ada335fe9225643137af039dc1c5fbcb) |
| [1.21.12](GreaterArt-1.21.12.apk) | 235 | [82342148](https://github.com/Galahad369/Greater-Art-Music-Player/commit/8234214831ae9a07cdd00827320c78c4a5384960) |
| [1.21.10](GreaterArt-1.21.10.apk) | 233 | [cb933bec](https://github.com/Galahad369/Greater-Art-Music-Player/commit/cb933bece753276cd4ce89f7f019e325638e7c1e) |
| [1.21.8](GreaterArt-1.21.8.apk) | 231 | [b818e89b](https://github.com/Galahad369/Greater-Art-Music-Player/commit/b818e89ba886e7a79cb1e73dcfdfce09789e4256) |
| [1.21.7](GreaterArt-1.21.7.apk) | 230 | [e7ce4683](https://github.com/Galahad369/Greater-Art-Music-Player/commit/e7ce4683924d56f0d07a6acfbfbf0e0925327d83) |
| [1.21.5](GreaterArt-1.21.5.apk) | 228 | [ef951583](https://github.com/Galahad369/Greater-Art-Music-Player/commit/ef9515834a1031149f241b2185a96cca4be04d51) |
| [1.21.4](GreaterArt-1.21.4.apk) | 227 | [6e5c7477](https://github.com/Galahad369/Greater-Art-Music-Player/commit/6e5c74778c30dcd30c4b0198c236ec7e659dff77) |
| [1.21.2](GreaterArt-1.21.2.apk) | 225 | [28eb781d](https://github.com/Galahad369/Greater-Art-Music-Player/commit/28eb781dc7379e8af56bc5ff5996dd5afabe89c3) |
| [1.15.77](GreaterArt-1.15.77.apk) | 207 | [bc1c645a](https://github.com/Galahad369/Greater-Art-Music-Player/commit/bc1c645a3be77a0b64c4c0c523b85ccd242e292d) |
| [1.15.75](GreaterArt-1.15.75.apk) | 205 | [a24b86eb](https://github.com/Galahad369/Greater-Art-Music-Player/commit/a24b86eba9bdaf35156574f48ee948de1b11035c) |
| [1.15.63](GreaterArt-1.15.63.apk) | 193 | [aaf13043](https://github.com/Galahad369/Greater-Art-Music-Player/commit/aaf130436b39259207cf23f74c3a7b5265c7eaaa) |
| [1.15.58](GreaterArt-1.15.58.apk) | 188 | [fd85f034](https://github.com/Galahad369/Greater-Art-Music-Player/commit/fd85f034958609eb2d47201cf0d092d857524602) |
| [1.15.55](GreaterArt-1.15.55.apk) | 185 | [2f093d39](https://github.com/Galahad369/Greater-Art-Music-Player/commit/2f093d39f3aa6afa7ad77a95237d7ae1bafd2016) |
| [1.15.54](GreaterArt-1.15.54.apk) | 184 | [c04d12ae](https://github.com/Galahad369/Greater-Art-Music-Player/commit/c04d12ae8c092b41de3223a97246a33a38f222ac) |
| [1.15.52](GreaterArt-1.15.52.apk) | 182 | [53d8ca3f](https://github.com/Galahad369/Greater-Art-Music-Player/commit/53d8ca3f0c35b53b4fad12317eb92230c985ac0b) |
| [1.15.51](GreaterArt-1.15.51.apk) | 181 | [a46e54ca](https://github.com/Galahad369/Greater-Art-Music-Player/commit/a46e54ca4d2a7c97c897455bdad81d3842eac35f) |
| [1.15.47](GreaterArt-1.15.47.apk) | 177 | [ec994649](https://github.com/Galahad369/Greater-Art-Music-Player/commit/ec99464932bd8ba187104261b9b78022b15c247d) or [e1e669f1](https://github.com/Galahad369/Greater-Art-Music-Player/commit/e1e669f169502101bf709547072d1c9c41e4e1ce) |
| [1.15.43](GreaterArt-1.15.43.apk) | 173 | [eb30bc6e](https://github.com/Galahad369/Greater-Art-Music-Player/commit/eb30bc6eadbeffa3f1304c5157267607c3725b55) |
| [1.15.42](GreaterArt-1.15.42.apk) | 172 | [501aac8c](https://github.com/Galahad369/Greater-Art-Music-Player/commit/501aac8c04b19d796df2ae9f6d34188765f63dc9) |
| [1.15.39](GreaterArt-1.15.39.apk) | 169 | [6341a18c](https://github.com/Galahad369/Greater-Art-Music-Player/commit/6341a18c5fb835d662495c8054dbac6001b38de2) |
| [1.15.38](GreaterArt-1.15.38.apk) | 168 | [b50bb9fa](https://github.com/Galahad369/Greater-Art-Music-Player/commit/b50bb9fae718e37301483c84e30ad6a89c52e17f) |
| [1.15.36](GreaterArt-1.15.36.apk) | 166 | [a3848929](https://github.com/Galahad369/Greater-Art-Music-Player/commit/a3848929eee6862a0adbb01be14cabd3c388ea61) |
| [1.15.26](GreaterArt-1.15.26.apk) | 156 | [58cc7fad](https://github.com/Galahad369/Greater-Art-Music-Player/commit/58cc7fad155f3b34d85848ecd38de2a094e65e8d) |
| [1.15.25](GreaterArt-1.15.25.apk) | 155 | [c9245942](https://github.com/Galahad369/Greater-Art-Music-Player/commit/c924594221ea9979f960e5e2c6466fa7c501ac7d) |
| [1.15.24](GreaterArt-1.15.24.apk) | 154 | [e37184b9](https://github.com/Galahad369/Greater-Art-Music-Player/commit/e37184b99ae3bcfc89bf87f8ddc1e210c6199b03) |
| [1.15.23](GreaterArt-1.15.23.apk) | 153 | [ac91f4fd](https://github.com/Galahad369/Greater-Art-Music-Player/commit/ac91f4fd87aea8a0a48d88e0cf1234251a379b2a) |
| [1.15.22](GreaterArt-1.15.22.apk) | 152 | [ee417b5a](https://github.com/Galahad369/Greater-Art-Music-Player/commit/ee417b5a93cbbb0dd33cda1a851fcda0212925bf) |
| [1.15.21](GreaterArt-1.15.21.apk) | 151 | [17ad1bc1](https://github.com/Galahad369/Greater-Art-Music-Player/commit/17ad1bc1d165233ea36d56d88b2ffe54a7a1fb28) |
| [1.15.20](GreaterArt-1.15.20.apk) | 150 | [c11e69cd](https://github.com/Galahad369/Greater-Art-Music-Player/commit/c11e69cd2759fc5ec2ad5f5e94388698b0682dd7) or [25e1a362](https://github.com/Galahad369/Greater-Art-Music-Player/commit/25e1a36288b845a7089c6cacad04e289fc289d9a) |
| [1.15.10](GreaterArt-1.15.10.apk) | 140 | [56430b6b](https://github.com/Galahad369/Greater-Art-Music-Player/commit/56430b6bd9cf4b3d0a5e340fd63b76ed5ce06191) |
| [1.15.1](GreaterArt-1.15.1.apk) | 131 | [328cb19e](https://github.com/Galahad369/Greater-Art-Music-Player/commit/328cb19e4c9d96353ce9235e0c0d7910281bb9b2) |
| [1.14.3](GreaterArt-1.14.3.apk) | 118 | [02e6b4b8](https://github.com/Galahad369/Greater-Art-Music-Player/commit/02e6b4b8373415d893d216bbc6f89b43c0ffffbd) |
