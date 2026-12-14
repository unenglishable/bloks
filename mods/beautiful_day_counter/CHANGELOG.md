# [2.0.0](https://github.com/unenglishable/bloks/compare/beautiful_day_counter-v1.0.0...beautiful_day_counter-v2.0.0) (2026-12-14)


* feat(beautiful_day_counter)!: support Minecraft 26.4 ([a9ce52e](https://github.com/unenglishable/bloks/commit/a9ce52e7eed407e8281916e559792c0b02ef5d01))


### Bug Fixes

* **beautiful_day_counter:** count death clip row once in config screen layout ([282f612](https://github.com/unenglishable/bloks/commit/282f61261bcae2cdf9cfd8d36187f065fdd68cbb))


### BREAKING CHANGES

* requires Minecraft 26.4; 26.3 is no longer supported

# [1.0.0](https://github.com/unenglishable/bloks/compare/beautiful_day_counter-v0.3.0...beautiful_day_counter-v1.0.0) (2026-11-28)


* feat(beautiful_day_counter)!: support Minecraft 26.3 ([2c63341](https://github.com/unenglishable/bloks/commit/2c63341d2f276bacb7276a066bcbd860af9fd610))


### BREAKING CHANGES

* requires Minecraft 26.3 and Java 25; Minecraft 1.21.x is no longer supported.

# [0.3.0](https://github.com/unenglishable/bloks/compare/beautiful_day_counter-v0.2.0...beautiful_day_counter-v0.3.0) (2026-02-03)


### Bug Fixes

* **beautiful_day_counter:** align death summary with UI ([a4d3578](https://github.com/unenglishable/bloks/commit/a4d3578f06809dc857adb4350a93fabcc870f2b2))
* **beautiful_day_counter:** allow death score text decoration ([8ba4e9b](https://github.com/unenglishable/bloks/commit/8ba4e9be104bacf45a3c7c37437119d92b93c252))
* **beautiful_day_counter:** avoid mixin crash on death screen ([bf26e23](https://github.com/unenglishable/bloks/commit/bf26e230707f97f67e202c67cc29beefacefeef6))
* **beautiful_day_counter:** call correct sound factory ([8f897d3](https://github.com/unenglishable/bloks/commit/8f897d3195bd03e0803ded861a30dd1c5c40a7a6))
* **beautiful_day_counter:** derive game mode label safely ([25c2108](https://github.com/unenglishable/bloks/commit/25c2108afab87ba8d34037da14e45d588f836c28))
* **beautiful_day_counter:** drop unused sound category arg ([b0bec24](https://github.com/unenglishable/bloks/commit/b0bec244a69eb064c63ebe7da0b5d6774720b1a3)), closes [ClientPlayerEntity#playSound](https://github.com/ClientPlayerEntity/issues/playSound)
* **beautiful_day_counter:** play death clip via player ([d4ba5b9](https://github.com/unenglishable/bloks/commit/d4ba5b90817bb73673ab2ec26a2f7b2f2ea15960)), closes [ClientPlayerEntity#playSoundToPlayer](https://github.com/ClientPlayerEntity/issues/playSoundToPlayer)
* **beautiful_day_counter:** remove duplicate death clip button field ([2d09cef](https://github.com/unenglishable/bloks/commit/2d09cef2b84903c513a601ff9f543528220e071a))
* **beautiful_day_counter:** show death summary only in hardcore ([59d249b](https://github.com/unenglishable/bloks/commit/59d249ba5b6a49e0ca702fb99006180511d62a81))
* **beautiful_day_counter:** translate keybind category properly ([1fae554](https://github.com/unenglishable/bloks/commit/1fae5549b783229957a1a456cc51f0a95da47bef))
* **beautiful_day_counter:** use playSound helper ([aabc4bc](https://github.com/unenglishable/bloks/commit/aabc4bc2be4636543438f4e0301c9226e978cb39))
* **beautiful_day_counter:** use simple sound constructor ([c84a573](https://github.com/unenglishable/bloks/commit/c84a57310171d0eb1d1d26c04e16e59e0595a37e))
* **beautiful_day_counter:** use simple sound factory ([52cf7af](https://github.com/unenglishable/bloks/commit/52cf7afec4bec07b3352dd62b6bba67cf13cdbb0))
* **beautiful_day_counter:** use translation key for keybind category ([ee2ebd4](https://github.com/unenglishable/bloks/commit/ee2ebd41e30e84b4edbf35b7f9b4ebbd128580cc))


### Features

* **beautiful_day_counter:** add death clip toggle ([33afd26](https://github.com/unenglishable/bloks/commit/33afd2666f58ed49f02097d0d239652c1dfc3345))
* **beautiful_day_counter:** play hikari clip on hardcore death ([6b42075](https://github.com/unenglishable/bloks/commit/6b420759610339917f5bf8f84935ed36c269af40))
* **beautiful_day_counter:** show post-mortem day summary ([d8a1085](https://github.com/unenglishable/bloks/commit/d8a1085e710a97333d9fb5c793daea86805c7dde))

# [0.2.0](https://github.com/unenglishable/bloks/compare/beautiful_day_counter-v0.1.0...beautiful_day_counter-v0.2.0) (2026-02-01)

### Bug Fixes

- **beautiful_day_counter:** build keybinding category identifier
  ([202da42](https://github.com/unenglishable/bloks/commit/202da4234ac4073881787a49681dc9fa6fbdba5d))
- **beautiful_day_counter:** use keybinding category API
  ([3cac281](https://github.com/unenglishable/bloks/commit/3cac281359e9d58850c3d58fdc5a1cfcd59aa21b))

### Features

- **beautiful_day_counter:** add controls entry for HUD toggle (bloks-bfh)
  ([b68a142](https://github.com/unenglishable/bloks/commit/b68a1429ef6386df2558cc0e756d4058992a1b81))
- **beautiful_day_counter:** add icon file
  ([7da21f1](https://github.com/unenglishable/bloks/commit/7da21f15b093f85394cf3151ff8d6c9c10d00f0b))
- **beautiful_day_counter:** wire mod menu icon
  ([d2f44ed](https://github.com/unenglishable/bloks/commit/d2f44ed16a7ba015f00c6b5b08c993203a66c5f5))

### Reverts

- **ci:** (don't) skip heavy checks on cd branch
  ([0d4ed1c](https://github.com/unenglishable/bloks/commit/0d4ed1cfb1eeb2888e279d542da8178a8d1de428))

# Changelog — Beautiful Day Counter

All notable changes to this module will be documented in this file by semantic-release.
