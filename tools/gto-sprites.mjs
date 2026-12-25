// SPDX-License-Identifier: LGPL-3.0-only
// Draw the pack-specific textures with Node.js 22.2+ using only built-in modules.
// Run "node tools/gto-sprites.mjs" to regenerate, or add "--check" to verify.
import assert from 'node:assert/strict'
import { readFileSync, writeFileSync } from 'node:fs'
import { crc32, deflateSync } from 'node:zlib'

const root = new URL('../src/main/resources/assets/gtceu/textures/', import.meta.url)
const check = process.argv.includes('--check')
const written = new Set()

function save(name, data) {
    assert(!written.has(name), name)
    written.add(name)
    const url = new URL(name, root)
    if (check) assert(readFileSync(url).equals(Buffer.from(data)), name)
    else writeFileSync(url, data)
}

// PNG, 8-bit RGBA. Stored DEFLATE blocks keep the output independent of
// zlib's compression heuristics. The jar compresses the files at build time.
function uint(value) {
    const n = Buffer.alloc(4)
    n.writeUInt32BE(value)
    return n
}

function chunk(type, data) {
    const chunkBytes = Buffer.concat([Buffer.from(type), data])
    return Buffer.concat([uint(data.length), chunkBytes, uint(crc32(chunkBytes))])
}

function sprite(name, ...frames) {
    const rows = frames.flat()
    assert(frames.length === 1 || frames.length === 2)
    if (frames.length === 2) assert.notDeepEqual(...frames)
    const header = Buffer.concat([uint(16), uint(rows.length), Buffer.from([8, 6, 0, 0, 0])])
    const pixels = Buffer.concat(rows.map(row => Buffer.concat([Buffer.of(0), ...row.map(uint)])))
    save(name + '.png', Buffer.concat([
        Buffer.from('89504e470d0a1a0a', 'hex'), chunk('IHDR', header),
        chunk('IDAT', deflateSync(pixels, { level: 0 })), chunk('IEND', Buffer.alloc(0))
    ]))
}

// K through W are the six cold steel values. 0 through 4 select a local material.
const steel = { K: '141726', D: '283348', S: '465970', M: '748da0', L: 'b0c9d1', W: 'f1fff9',
    R: '9b3040', H: 'fa5950', O: 'cf722f', Y: 'ffc859', A: 'fff2ac' }
const copper = ['723731', 'b4592c', 'ed963d', 'ffd16a', 'fff7c3']
const ice = ['203a7a', '2665ad', '23afde', '52e7fc', 'ceffff']
const mint = ['0a544d', '12805f', '14c887', '74ffb7', 'd2ffde']
const violet = ['4f287e', '7e42c1', 'ab76f7', 'dfacff', 'fcdeff']
const ruby = ['722445', 'c03452', 'ff635b', 'ffac7d', 'ffe1bc']

function canvas() {
    return Array.from({ length: 16 }, () => Array(16).fill(0))
}

function draw(image, x, y, pattern, ramp = []) {
    const rows = pattern.trim().split(/\s+/)
    for (const [v, row] of rows.entries()) {
        assert(row.length === rows[0].length, row)
        for (const [u, glyph] of [...row].entries()) {
            if (glyph === '.') continue
            const hex = steel[glyph] ?? ramp[glyph]
            assert(hex && u + x < 16 && v + y < 16, row)
            image[y + v][x + u] = parseInt(hex + 'ff', 16)
        }
    }
    return image
}

// Filter cartridges. Gold contacts, one clipped corner and an inset window.
function filter(name, ramp, mark) {
    const card = draw(canvas(), 1, 0, `
        .KKKKKKKKKK...
        KWLLLLLLLMMK..
        KLKKKKKKKKKSK.
        K3DDDDDDDDDKSK
        K3DDDDDDDDDK1K
        K2DDDDDDDDDK1K
        KLDDDDDDDDDKSK
        KLDDDDDDDDDKSK
        KMDDDDDDDDDKSK
        KMDDDDDDDDDKSK
        KMDDDDDDDDDKSK
        KSKKKKKKKKKKSK
        KDML222211MMDK
        .KKAYKYYKYAKK.
        ..KOOKOOKOOK..
        ...KKKKKKKK...
    `, ramp)
    draw(card, 4, 3, mark, ramp)
    sprite('item/' + name + '_filter', card)
}

filter('item_id', copper, `
    ...44...
    .444433.
    44333322
    32441110
    33221110
    33221100
    .322100.
    ...20...
`)
filter('fluid_id', ice, `
    ...4....
    ...43...
    ..4332..
    ..4332..
    .3W3221.
    .342211.
    .232211.
    ..2110..
`)
filter('item_nbt', violet, `
    ..4..4..
    .4....3.
    .3....3.
    43.WW.32
    32.WW.21
    .2....2.
    .2....2.
    ..2..2..
`)
filter('item_durability', mint, `
    ....L..L
    ...WL..L
    ...WLLLM
    ..WLMMM.
    .WLM....
    LM......
    ........
    332211SS
`)

// The mounting plate is inset in the inventory. Installed plates have corner clips.
function cover(name, ramp, mark) {
    const plate = draw(canvas(), 1, 1, `
        ..KKKKKKKKKK..
        .KWLLMDDMLLWK.
        KLDKKK22KKKDLK
        KMKDDDDDDDDKMK
        KLKDDDDDDDDKSK
        KLKDDDDDDDDKSK
        K3KDDDDDDDDK2K
        K2KDDDDDDDDK1K
        KMKDDDDDDDDKSK
        KMKDDDDDDDDKSK
        KMKDDDDDDDDKSK
        KMDKKKKKKKKDSK
        .KLMK32K2KSML.
        ..KKKKKKKKKK..
    `, ramp)
    draw(plate, 4, 4, mark, ramp)
    sprite('item/' + name + '_cover', plate)
    for (const x of [0, 12]) for (const y of [0, 12]) {
        draw(plate, x, y, `
            KMMK
            MWDK
            MDLK
            KKKK
        `)
    }
    sprite('block/cover/' + name, plate)
}

cover('advanced_machine_controller', mint, `
    ...44...
    .3.43.3.
    43.43.32
    43.32.32
    43....32
    32....21
    .322221.
    ..2111..
`)
cover('recipe_handler_control', copper, `
    WWWWW...
    WDDDLW..
    WLLDLM..
    WDDDD.4.
    WLLD..34
    WDD.4332
    WDDD..32
    LLLLL.2.
`)

sprite('item/infinite_spray_can', draw(canvas(), 1, 0, `
    .....KKKK....3.
    ....KWHHRK.4..2
    ....KMSDKK..32.
    ...KKLSKK.....2
    ..KWWLLLMK..3..
    .KWLMLLMMSK....
    .KLMSSSSSDK....
    .KL32YOOHRK....
    .KLDDDDDDDK....
    .KMDAADAADK....
    .KMADDAKDAK....
    .KSDAADAADK....
    .KS21YOOHRK....
    .KWMLLLLMSK....
    ..KSMSSSDK.....
    ...KKKKKK......
`, ice))

// Modular UI takes full backgrounds for these switches, top = off, bottom = on.
function button(name, icon) {
    function frame(on) {
        const skin = on ? ['1e393d', '304d52', '4b6b72', '819da6', '84ffc8'] :
            ['a0acba', 'cad4da', 'e9f5f7', '647585', 'fa7c6c']
        const image = draw(canvas(), 0, 0, `
            .KKKKKKKKKKKKKK.
            K22222222222220K
            K21111111111103K
            K21111111111103K
            K21111111111103K
            K21111111111103K
            K21111111111103K
            K21111111111103K
            K21111111111103K
            K21111111111103K
            K21111111111103K
            K21111111111103K
            K21111111111103K
            K20000000000003K
            K33333K44K33333K
            .KKKKKKKKKKKKKK.
        `, skin)
        return draw(image, 2, 2, icon(on), on ? mint : ruby)
    }
    sprite('gui/widget/button_' + name, frame(false), frame(true))
}

button('recipe_handling', on => on ? `
    .KKKKKKK....
    .KWWWWKLK...
    .KWSSWKKKK..
    .KWWWWWWLK..
    .KWSSSSWLKK.
    .KWWWWWWK43K
    .KWSSWWK43K.
    .KWKKWK43K..
    .KK43K43K...
    .KKK332K....
    ....K2K.....
    .....K......
` : `
    .KKKKKKK....
    .KWWWWKLK...
    .KWSSWKKKK..
    .KWWWWWWLK..
    .KWSSSSWLK..
    .KWWWKKWKK..
    .KSSK43K43K.
    .KWWWK332K..
    .KLLLK222K..
    .KKKK32K22K.
    .....KK.KK..
    ............
`)

button('anti_clog', on => on ? `
    ....KKKK....
    ....K43K....
    ....K21K....
    ..KKK22KKK..
    .K43333222K.
    .K32KKKK21K.
    K4322KK3221K
    .K21K..K10K.
    ..KK....KK..
    KLLLK..KLLLK
    KSMMD..DMMSK
    .KKK....KKK.
` : `
    ....KKKK....
    ....KLMK....
    ....KMSK....
    ....KMSK....
    ....KMSK....
    ...KLLMSK...
    ....KMSK....
    .....KK.....
    KKKKKKKKKKKK
    K432K32K432K
    K221D21D221K
    KKKKKKKKKKKK
`)

button('recipe_lock', on => on ? `
    ....KKKK....
    ...KWLLMK...
    ..KWLKKMMK..
    ..KLK..KSK..
    ..KMK..KSK..
    .KKKKKKKKKK.
    .K44333322K.
    .K33KKKK22K.
    .K333KK222K.
    .K322KK221K.
    .K21111111K.
    .KKKKKKKKKK.
` : `
    ...KKKK.....
    ..KWLLMK....
    .KWLKKMMK...
    .KLK..KK....
    .KMK........
    .KKKKKKKKKK.
    .K44333322K.
    .K33KKKK22K.
    .K333KK222K.
    .K322KK221K.
    .K21111111K.
    .KKKKKKKKKK.
`)

sprite('gui/widget/button_sort_overlay', draw(canvas(), 1, 2, `
    KKKKKKK..KKK..
    KWLLLLK..K4K..
    KMMMMSK..K3K..
    KKKKKKK..K3K..
    KAAYYK...K3K..
    KYOOOK...K2K..
    KKKKKKKKKK2KKK
    KWLLK.K433222K
    KMSMK..K3321K.
    KKKKK...K21K..
    .........K1K..
    ..........K...
`, ice))

// Each saber has a different blade and guard. Keep the outline fixed as the
// energy pulse runs along the blade so the sides of the handheld model stay put.
const sabers = [
    [ice, `
        .........KK
        ........K45
        .......K450
        ......K432K
        .....K432K.
        ....K432K..
        ...K456K...
        ..K456K....
        .K432K.....
        K432K......
        K22K.......
    `, `
        ...........
        ...KK......
        ..KWLK.....
        ..KKMSKK...
        ....K43SK..
        ...KM21SKK.
        ..KLDKKMLK.
        .KDSK..KK..
        K32K.......
        K1K........
        KK.........
    `],
    [violet, `
        ........KKK
        ......KK545
        .....K56451
        ....K32431K
        ....K2431K.
        ...K2431K..
        ..K64516K..
        .K64516K...
        K24312K....
        K4312K.....
        K111K......
    `, `
        ....K......
        ...K4K.....
        ..K3LK.....
        ..K2MLKK...
        ...KMW42KK.
        ...KS32ML2K
        ..KLDKKS23K
        .KDSK..KKK.
        KL2K.......
        KSK........
        KK.........
    `],
    [['8c214f', 'c73779', 'ff579b', 'ffa1ce', 'ffe2f6'], `
        .......KKK.
        ......K44K.
        .....K451KK
        ....K432134
        ...K432123K
        ...K32123K.
        ..K46165K..
        .K45165K...
        K43212K....
        K3212K.....
        K111K......
    `, `
        ....KK.....
        ..KK4K.....
        .KLL2K.....
        .K3SMKK....
        ..KKW32KKK.
        ...KS24ML3K
        ..KMDKS12K.
        .K3SK.KKK..
        KLLK.......
        K2K........
        KK.........
    `],
    [['0a445d', '007c90', '05c9bb', '64ffdf', 'e5ffff'], `
        ........KKK
        ......KK45K
        .....K456K.
        ....K432K.K
        ...K432KK34
        ..K432K343K
        ..K56K545K.
        .K56Y545K..
        K43Y343K...
        K32343K....
        K1111K.....
    `, `
        ...KKK.....
        ..KA3K.....
        .KYO2K..KK.
        .KMSK.KK4K.
        ..KLYAWY2K.
        ...K43OYMK.
        ..KMDKKSOLK
        .KYSK..KKYK
        KL2K.....K.
        KOK........
        KK.........
    `]
]

for (const [index, [ramp, blade, hilt]] of sabers.entries()) {
    function saber(frame) {
        // 5 and 6 mark bands that light up out of phase with the main edge.
        const metal = [steel.K, steel.D, steel.S, steel.M, steel.L, steel.M, steel.S]
        const energy = frame === 0 ? metal : frame === 1 ? [...ramp, ramp[4], ramp[3]] :
            [ramp[0], ramp[1], ramp[2], ramp[4], steel.W, ramp[2], ramp[1]]
        const sword = draw(canvas(), 5, 0, blade, energy)
        return draw(sword, 0, 5, hilt, ramp)
    }
    sprite('item/nano_saber/normal_' + (index + 1), saber(0))
    const name = 'item/nano_saber/active_' + (index + 1)
    sprite(name, saber(1), saber(2))
    save(name + '.png.mcmeta', JSON.stringify({ animation: { frametime: 5, frames: [0, 1] } }, null, 2) + '\n')
}

// Machine effects supply their colors per vertex. The shader samples this neutral surface.
sprite('misc/machine_light', canvas().map(row => row.fill(0xffffffff)))

assert.equal(written.size, 26)
console.log(`${check ? 'Verified' : 'Drew'} 22 textures and four animation descriptors.`)
