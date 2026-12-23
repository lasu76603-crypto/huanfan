# Animeko X

Animeko X is a personal fork of [Animeko](https://github.com/open-ani/animeko)
(AGPL-3.0), based on upstream main `9f09`. All upstream copyright and license
notices are retained; see LICENSE.

Changes in this fork:

- App name Animeko X, custom icon, package `com.mobius.huanfan`, version 2.0.1.
- No built-in media sources: the two default source subscriptions and the
  default-enabled BT sources (MikanCN, dmhy) are removed, and the Mikan /
  MikanCN source factories are not registered. Users add their own authorized
  sources (RSS, Jellyfin, Emby, Ikaros, Selector, JsonApi remain available).
- OLED pure black theme option completed to true `#000000` surfaces.
- Bottom navigation restyled as a glass capsule bar with drag-to-switch.
  Navigation button style from Uiverse.io by Pradeepsaranbishnoi
  (https://uiverse.io/Pradeepsaranbishnoi/itchy-seahorse-91, MIT License).
- Automatic update checks default to off, since releases come from the fork
  owner rather than upstream.
