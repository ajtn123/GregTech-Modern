# GTO edition notice

This branch ports gameplay content from the GTO edition of GregTech Modern,
<https://github.com/GregTech-Odyssey/GregTech-Modern>, which is licensed under the GNU LGPL v3 like this project
(see `LICENSE`). Ported code is marked with `GTO` comments or Javadoc.

## Pack artwork

This fork replaces the GTO artwork for the four filters, the advanced machine controller
and recipe handler covers (items and mounted plates), the infinite spray can, four GUI
controls and four tiers of nano sabers. A neutral texture carries the vertex colors of
machine effects through shader packs. The 22 textures and four saber animation files
are original to this pack branch and use the project's LGPL v3 license.

OpenAI Codex wrote the pixel drawings, palettes and generator in
[`tools/gto-sprites.mjs`](tools/gto-sprites.mjs). The generator takes no image inputs.
Run `node tools/gto-sprites.mjs` from this repository to regenerate the artwork or
`node tools/gto-sprites.mjs --check` to compare it with the checked-in files.

OpenAI Codex also implemented the pack's machine light renderer, shader detection
changes, beam and ring integration, and single-pass fusion fade on this branch.
