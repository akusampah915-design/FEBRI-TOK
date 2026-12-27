package com.kingfebri.febritok.minivids.data.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/**
 * 200 stylized world cartoon & anime theme presets organized across 7 groups.
 * All visuals are original pure-Compose vector art using curated color palettes
 * (zero copyrighted bitmap assets or logos).
 */
internal object WorldCartoonThemes {

    val all: List<ProfileThemePreset> by lazy {
        buildList(200) {
            addAll(groupAAnimeAction())
            addAll(groupBAnimeSportsSlice())
            addAll(groupCGhibliMovies())
            addAll(groupDClassicCartoons())
            addAll(groupECnNickDisney())
            addAll(groupFPixarDisneyFamily())
            addAll(groupGSuperGameModern())
        }
    }

    // Art style indices matched by ProfileThemeBackground.drawWorldCartoon:
    //  0 = alchemy circle,     1 = speed rays & lightning,  2 = cyber perspective grid,
    //  3 = night city skyline, 4 = glowing lanterns/ripples, 5 = swirling sky/comet,
    //  6 = vintage rings/dots, 7 = racing flags/swoosh,      8 = underwater bubbles/rays,
    //  9 = mystical forest,   10 = pastel clouds/rainbow,   11 = flame aura/embers,
    // 12 = diamond crystals,  13 = crossed slash beams,     14 = heroic shield/cape,
    // 15 = groovy retro pop,  16 = musical waves/notes,     17 = cosmic nebula/planet,
    // 18 = athletic arc/court,19 = royal batik/diamond
    private fun wp(
        id: String,
        name: String,
        top: Long,
        mid: Long,
        bot: Long,
        a1: Long,
        a2: Long,
        style: Int,
        seed: Int
    ): ProfileThemePreset {
        val bgTop = Color(top)
        val bgMid = Color(mid)
        val bgBot = Color(bot)
        val accent1 = Color(a1)
        val accent2 = Color(a2)
        val darkBase = lerp(bgBot, Color(0xFF06060A), 0.58f)
        val avgLum = (bgTop.luminance() + bgMid.luminance()) * 0.5f
        val scrimAlpha = if (avgLum > 0.30f) 0.68f else 0.50f
        val scrim = darkBase.copy(alpha = scrimAlpha)
        val pillBg = lerp(bgMid, Color(0xFF09090F), 0.66f).copy(alpha = 0.84f)
        val textSec = lerp(accent2, Color.White, 0.72f)
        val gridBg = lerp(bgBot, Color(0xFF040407), 0.62f)
        val badgeFg = if (accent1.luminance() > 0.55f) Color(0xFF141418) else Color.White
        return ProfileThemePreset(
            id = "wc_$id",
            name = name,
            motif = ProfileThemeMotif.WORLD_CARTOON,
            backgroundTop = bgTop,
            backgroundMid = bgMid,
            backgroundBottom = bgBot,
            accentPrimary = accent1,
            accentSecondary = accent2,
            decorPrimary = lerp(accent1, Color.White, 0.14f),
            decorSecondary = lerp(accent2, Color.White, 0.18f),
            scrimColor = scrim,
            surfacePill = pillBg,
            surfaceBorder = accent1.copy(alpha = 0.52f),
            textPrimary = Color.White,
            textSecondary = textSec,
            gridBackground = gridBg,
            dividerColor = accent1.copy(alpha = 0.34f),
            badgeBg = accent1,
            badgeFg = badgeFg,
            artStyle = style,
            artSeed = seed
        )
    }

    // Kelompok A - Anime Petualangan, Aksi & Fantasi (1-25)
    private fun groupAAnimeAction(): List<ProfileThemePreset> = listOf(
        wp("fullmetal_alchemist", "Fullmetal Alchemist", 0xFF1E1314, 0xFF5C151B, 0xFF141218, 0xFFFFC845, 0xFFEF233C, 0, 101),
        wp("cowboy_bebop", "Cowboy Bebop", 0xFF0D1426, 0xFF28203E, 0xFF1A0F14, 0xFFFFB703, 0xFF4CC9F0, 3, 102),
        wp("neon_genesis_evangelion", "Neon Genesis Evangelion", 0xFF1F0C38, 0xFF3E1866, 0xFF0B1F16, 0xFF72FF3B, 0xFFFF6B00, 2, 103),
        wp("code_geass", "Code Geass", 0xFF0F0A14, 0xFF3A0C24, 0xFF0D1020, 0xFFFF1E56, 0xFFFFD033, 2, 104),
        wp("gurren_lagann", "Gurren Lagann", 0xFF3B0912, 0xFF8C1D18, 0xFF0F1830, 0xFFFF9F1C, 0xFF48CAE4, 11, 105),
        wp("mob_psycho_100", "Mob Psycho 100", 0xFF0A1026, 0xFF2E124A, 0xFF140D20, 0xFFFF2EC4, 0xFF38F9D7, 1, 106),
        wp("vinland_saga", "Vinland Saga", 0xFF1A2833, 0xFF2D423E, 0xFF191C1A, 0xFFDDA15E, 0xFF8ECAE6, 9, 107),
        wp("berserk", "Berserk", 0xFF140A0B, 0xFF3D0C12, 0xFF0D0D10, 0xFFE63946, 0xFFD0D4DC, 13, 108),
        wp("trigun", "Trigun", 0xFF3B1A08, 0xFF8C2D12, 0xFF24110A, 0xFFFFC300, 0xFFFF595E, 1, 109),
        wp("yu_yu_hakusho", "Yu Yu Hakusho", 0xFF0A241E, 0xFF12453B, 0xFF101B2E, 0xFF39FFB4, 0xFF5CE1FF, 1, 110),
        wp("rurouni_kenshin", "Rurouni Kenshin", 0xFF381018, 0xFF6B1E2E, 0xFF1A1624, 0xFFFF7AA2, 0xFFFFD166, 13, 111),
        wp("black_clover", "Black Clover", 0xFF0B0E14, 0xFF1F2B24, 0xFF0A1812, 0xFF52FF85, 0xFFDCE6FF, 13, 112),
        wp("fairy_gone", "Fairy Gone", 0xFF0F2030, 0xFF1E3E4F, 0xFF111C18, 0xFF64DFDF, 0xFFFFC857, 9, 113),
        wp("seven_deadly_sins", "Seven Deadly Sins", 0xFF1B1433, 0xFF2E3A68, 0xFF2B1C0E, 0xFFFFD166, 0xFF56CFE1, 19, 114),
        wp("sword_art_online", "Sword Art Online", 0xFF081020, 0xFF112A46, 0xFF0C1829, 0xFF38E8FF, 0xFF80FFDB, 13, 115),
        wp("re_zero", "Re:Zero", 0xFF181433, 0xFF322A61, 0xFF1E1326, 0xFFB8A2FF, 0xFF66E3FF, 12, 116),
        wp("konosuba", "Konosuba", 0xFF12427A, 0xFF285C8A, 0xFF2E1E12, 0xFFFFD166, 0xFF72EFDD, 10, 117),
        wp("overlord", "Overlord", 0xFF120C14, 0xFF2D1229, 0xFF0E1418, 0xFFFFB703, 0xFFFF2E63, 0, 118),
        wp("slime_reincarnated", "That Time I Got Reincarnated as a Slime", 0xFF0A325C, 0xFF11698E, 0xFF0B2436, 0xFF5CEBFF, 0xFFFFD166, 8, 119),
        wp("mushoku_tensei", "Mushoku Tensei", 0xFF143642, 0xFF2C5E52, 0xFF211C18, 0xFFF4A261, 0xFF8BE8FF, 0, 120),
        wp("fate_stay_night", "Fate/stay night", 0xFF0B1C3D, 0xFF1E2D5C, 0xFF2B0E18, 0xFFFFD700, 0xFF5CE1FF, 0, 121),
        wp("soul_eater", "Soul Eater", 0xFF160E24, 0xFF2F1842, 0xFF241016, 0xFFFFD60A, 0xFFFF3864, 3, 122),
        wp("fire_force", "Fire Force", 0xFF1B0908, 0xFF5E140B, 0xFF12101A, 0xFFFF7B00, 0xFF48E5FF, 11, 123),
        wp("d_gray_man", "D.Gray-man", 0xFF10131C, 0xFF22283A, 0xFF261016, 0xFFE63946, 0xFFCED8E8, 12, 124),
        wp("blue_exorcist", "Blue Exorcist", 0xFF08142C, 0xFF0D2E6B, 0xFF071524, 0xFF33CFFF, 0xFFFF6B35, 11, 125)
    )

    // Kelompok B - Anime Olahraga, Misteri, Slice of Life & Klasik (26-50)
    private fun groupBAnimeSportsSlice(): List<ProfileThemePreset> = listOf(
        wp("kuroko_basketball", "Kuroko's Basketball", 0xFF0C2A5C, 0xFF184E9C, 0xFF0E1B33, 0xFF4CC9F0, 0xFFFF9F1C, 18, 201),
        wp("prince_of_tennis", "Prince of Tennis", 0xFF0A2E47, 0xFF1B5E52, 0xFF101D2B, 0xFFCCFF33, 0xFF66E3FF, 18, 202),
        wp("eyeshield_21", "Eyeshield 21", 0xFF0F1E42, 0xFF213C7A, 0xFF2B1018, 0xFFFFD60A, 0xFF38E8FF, 18, 203),
        wp("hajime_no_ippo", "Hajime no Ippo", 0xFF2B0E14, 0xFF521822, 0xFF141820, 0xFFFF4D5A, 0xFFFFD166, 18, 204),
        wp("free_iwatobi", "Free! Iwatobi Swim Club", 0xFF073B66, 0xFF0E6BA8, 0xFF0A2E4A, 0xFF5CEBFF, 0xFFFFE066, 8, 205),
        wp("yuri_on_ice", "Yuri!!! on Ice", 0xFF0C2240, 0xFF1D4378, 0xFF121830, 0xFF90E0EF, 0xFFFFD166, 16, 206),
        wp("ping_pong_animation", "Ping Pong the Animation", 0xFF1B1F3B, 0xFF3A245C, 0xFF141424, 0xFFFF4D6D, 0xFF4DF2E0, 18, 207),
        wp("case_closed", "Case Closed / Meitantei", 0xFF0D1E42, 0xFF1C356E, 0xFF2A0F1A, 0xFFEF233C, 0xFF72DDF7, 3, 208),
        wp("monster", "Monster", 0xFF14161A, 0xFF292E38, 0xFF121114, 0xFFB8C4D4, 0xFFD96B52, 3, 209),
        wp("psycho_pass", "Psycho-Pass", 0xFF061624, 0xFF0D3048, 0xFF091A22, 0xFF00F5D4, 0xFFFF3864, 2, 210),
        wp("steins_gate", "Steins;Gate", 0xFF161A16, 0xFF2F2D1E, 0xFF14181E, 0xFFFF9F1C, 0xFF72FF8A, 12, 211),
        wp("assassination_classroom", "Assassination Classroom", 0xFF4D3E08, 0xFF755B0A, 0xFF1A1E2E, 0xFFFFE633, 0xFF56CFE1, 6, 212),
        wp("hyouka", "Hyouka", 0xFF12303B, 0xFF265463, 0xFF16242C, 0xFF90E0EF, 0xFFF7B2AD, 12, 213),
        wp("k_on", "K-On!", 0xFF52283C, 0xFF2A3E6B, 0xFF241B24, 0xFFFF99C8, 0xFFFFD166, 16, 214),
        wp("bocchi_the_rock", "Bocchi the Rock!", 0xFF3E1838, 0xFF1E2252, 0xFF141224, 0xFFFF70A6, 0xFF70D6FF, 16, 215),
        wp("nichijou", "Nichijou", 0xFF1E4C7A, 0xFF3D6E8F, 0xFF2E3A1E, 0xFFFFD166, 0xFFFF8FAB, 10, 216),
        wp("azumanga_daioh", "Azumanga Daioh", 0xFF2E4D78, 0xFF4A6B8A, 0xFF3E2E28, 0xFFFFB703, 0xFFFF8FAB, 15, 217),
        wp("lucky_star", "Lucky Star", 0xFF1E2C66, 0xFF4D286B, 0xFF1A2A4A, 0xFFFF85C2, 0xFFFFE066, 10, 218),
        wp("toradora", "Toradora!", 0xFF4D1E14, 0xFF7D2E20, 0xFF1C2033, 0xFFFF8C42, 0xFF72DDF7, 11, 219),
        wp("your_lie_in_april", "Your Lie in April", 0xFF262A52, 0xFF5E3A5C, 0xFF1A2038, 0xFFFFB3C6, 0xFF90E0EF, 16, 220),
        wp("violet_evergarden", "Violet Evergarden", 0xFF142847, 0xFF2C3E6E, 0xFF1B1C30, 0xFFFFD166, 0xFF72DDF7, 12, 221),
        wp("clannad", "Clannad", 0xFF1A2E52, 0xFF3F4E75, 0xFF33263E, 0xFFFFB7C5, 0xFFFFE680, 5, 222),
        wp("kaguya_sama", "Kaguya-sama: Love Is War", 0xFF330A14, 0xFF661428, 0xFF140C14, 0xFFFF385C, 0xFFFFE680, 19, 223),
        wp("komi_cant_communicate", "Komi Can't Communicate", 0xFF1A1438, 0xFF32235C, 0xFF14182B, 0xFFC7A4FF, 0xFFFF99C8, 12, 224),
        wp("horimiya", "Horimiya", 0xFF202A4A, 0xFF4C3352, 0xFF1A1C2E, 0xFFFF85A1, 0xFF80ED99, 10, 225)
    )

    // Kelompok C - Studio Ghibli & Film Animasi Jepang (51-70)
    private fun groupCGhibliMovies(): List<ProfileThemePreset> = listOf(
        wp("spirited_away", "Spirited Away", 0xFF1B112E, 0xFF4F1D3A, 0xFF0E2438, 0xFFFFB703, 0xFFFF595E, 4, 301),
        wp("my_neighbor_totoro", "My Neighbor Totoro", 0xFF163D2E, 0xFF2A5E42, 0xFF13261E, 0xFFA7F3A0, 0xFFFFD166, 9, 302),
        wp("princess_mononoke", "Princess Mononoke", 0xFF0D241C, 0xFF1F3B33, 0xFF2B1214, 0xFFE63946, 0xFF80ED99, 9, 303),
        wp("howls_moving_castle", "Howl's Moving Castle", 0xFF14355C, 0xFF2E4D78, 0xFF382028, 0xFFFFB703, 0xFF72DDF7, 5, 304),
        wp("kikis_delivery_service", "Kiki's Delivery Service", 0xFF142447, 0xFF2B3E70, 0xFF3B1A26, 0xFFFF595E, 0xFFFFE066, 5, 305),
        wp("ponyo", "Ponyo", 0xFF0B486B, 0xFF1A759F, 0xFF421C18, 0xFFFF6B6B, 0xFF72EFDD, 8, 306),
        wp("castle_in_the_sky", "Castle in the Sky", 0xFF0E3A66, 0xFF1F6391, 0xFF162B38, 0xFF72EFDD, 0xFFFFD166, 5, 307),
        wp("nausicaa", "Nausicaa of the Valley of the Wind", 0xFF12364F, 0xFF22577A, 0xFF1C2E28, 0xFF80ED99, 0xFF90E0EF, 5, 308),
        wp("grave_of_the_fireflies", "Grave of the Fireflies", 0xFF1B1410, 0xFF382314, 0xFF0F1014, 0xFFFFD166, 0xFFFF7B00, 4, 309),
        wp("the_wind_rises", "The Wind Rises", 0xFF14426E, 0xFF2A628F, 0xFF1F382E, 0xFF90E0EF, 0xFFFFE066, 5, 310),
        wp("your_name", "Your Name", 0xFF0F1638, 0xFF3B215C, 0xFF6B2644, 0xFF5CEBFF, 0xFFFF9F68, 5, 311),
        wp("weathering_with_you", "Weathering With You", 0xFF0C264F, 0xFF1D4E89, 0xFF0E2038, 0xFF66E3FF, 0xFFFFD166, 8, 312),
        wp("suzume", "Suzume", 0xFF112047, 0xFF3A285C, 0xFF472033, 0xFFFF6B8B, 0xFF72EFDD, 4, 313),
        wp("a_silent_voice", "A Silent Voice", 0xFF1D3557, 0xFF3F5E82, 0xFF33263E, 0xFFFFB3C6, 0xFFA8DADC, 16, 314),
        wp("akira", "Akira", 0xFF1A080C, 0xFF590D18, 0xFF0D0E18, 0xFFFF2436, 0xFF4CC9F0, 2, 315),
        wp("ghost_in_the_shell", "Ghost in the Shell", 0xFF08141E, 0xFF0D2E3B, 0xFF091A24, 0xFF00F5D4, 0xFF72DDF7, 2, 316),
        wp("paprika", "Paprika", 0xFF280D36, 0xFF6E143B, 0xFF142447, 0xFFFF5E8E, 0xFFFFD166, 15, 317),
        wp("tokyo_godfathers", "Tokyo Godfathers", 0xFF121829, 0xFF253252, 0xFF141820, 0xFFFFB703, 0xFF90E0EF, 3, 318),
        wp("redline", "Redline", 0xFF240914, 0xFF661020, 0xFF0F1426, 0xFFFFD60A, 0xFF38E8FF, 7, 319),
        wp("promare", "Promare", 0xFF0B1C38, 0xFF361442, 0xFF520E28, 0xFF38F9D7, 0xFFFF4D8D, 11, 320)
    )

    // Kelompok D - Kartun Klasik Barat & Hanna-Barbera / MGM (71-95)
    private fun groupDClassicCartoons(): List<ProfileThemePreset> = listOf(
        wp("yogi_bear", "The Yogi Bear Show", 0xFF1D4D2E, 0xFF386B2E, 0xFF3B2412, 0xFFFFC845, 0xFF80ED99, 9, 401),
        wp("wacky_races", "Wacky Races", 0xFF241838, 0xFF5C1E30, 0xFF142238, 0xFFFFD60A, 0xFFFF4D6D, 7, 402),
        wp("penelope_pitstop", "Penelope Pitstop", 0xFF5C1840, 0xFF8C285C, 0xFF26122E, 0xFFFF85C2, 0xFFFFE680, 6, 403),
        wp("top_cat", "Top Cat", 0xFF142038, 0xFF3E3052, 0xFF292114, 0xFFFFC300, 0xFF72DDF7, 3, 404),
        wp("huckleberry_hound", "Huckleberry Hound", 0xFF123663, 0xFF24528A, 0xFF1A2233, 0xFF70D6FF, 0xFFFFD166, 6, 405),
        wp("quick_draw_mcgraw", "Quick Draw McGraw", 0xFF422214, 0xFF703B1E, 0xFF1F1612, 0xFFF4A261, 0xFF90E0EF, 6, 406),
        wp("droopy", "Droopy", 0xFF222833, 0xFF424A59, 0xFF181A20, 0xFFFFB703, 0xFFB8C4D4, 6, 407),
        wp("tex_avery_classics", "Tex Avery Classics", 0xFF4F1016, 0xFF8C2014, 0xFF1F0C0E, 0xFFFFD60A, 0xFFFF6B35, 6, 408),
        wp("felix_the_cat", "Felix the Cat", 0xFF111216, 0xFF242730, 0xFF0A0A0E, 0xFFFFD60A, 0xFFFFFFFF, 6, 409),
        wp("betty_boop", "Betty Boop", 0xFF2E0810, 0xFF660E1E, 0xFF12080A, 0xFFFF385C, 0xFFFFFFFF, 6, 410),
        wp("popeye_bluto", "Popeye & Bluto", 0xFF0B2E52, 0xFF164A70, 0xFF123828, 0xFF52FF85, 0xFFFF595E, 8, 411),
        wp("mighty_mouse", "Mighty Mouse", 0xFF142866, 0xFF591422, 0xFF2E2208, 0xFFFFD60A, 0xFFFF3848, 14, 412),
        wp("underdog", "Underdog", 0xFF0D2E6B, 0xFF6E1420, 0xFF12182B, 0xFF5CE1FF, 0xFFFF4D5A, 14, 413),
        wp("rocky_bullwinkle", "Rocky and Bullwinkle", 0xFF1A3A5C, 0xFF3E4A24, 0xFF2B1C12, 0xFFFFD166, 0xFF72EFDD, 9, 414),
        wp("peabody_sherman", "Mr. Peabody & Sherman", 0xFF241638, 0xFF5C1E28, 0xFF14243B, 0xFFFF4D5A, 0xFF66E3FF, 12, 415),
        wp("casper", "Casper the Friendly Ghost", 0xFF182442, 0xFF2F426E, 0xFF141829, 0xFFB8E8FF, 0xFFFFFFFF, 10, 416),
        wp("richie_rich", "Richie Rich", 0xFF163820, 0xFF2D5E38, 0xFF261E0A, 0xFFFFD700, 0xFF80ED99, 19, 417),
        wp("pink_panther", "The Pink Panther Show", 0xFF2E0F24, 0xFF6E1B4A, 0xFF170B14, 0xFFFF66B2, 0xFFFFC8E2, 6, 418),
        wp("road_runner_coyote", "Road Runner & Wile E. Coyote", 0xFF4F220E, 0xFF8C421C, 0xFF1B2447, 0xFFFFC300, 0xFF48CAE4, 7, 419),
        wp("tweety_sylvester", "Tweety & Sylvester", 0xFF3B2E08, 0xFF1E2028, 0xFF2B0E14, 0xFFFFE633, 0xFFFF595E, 6, 420),
        wp("bugs_bunny_daffy", "Bugs Bunny & Daffy", 0xFF241010, 0xFF5C1A16, 0xFF161820, 0xFFFFA500, 0xFFFFD60A, 6, 421),
        wp("tasmanian_devil", "Tasmanian Devil", 0xFF2E1A10, 0xFF59301A, 0xFF1A120E, 0xFFFF9F1C, 0xFFD9954B, 1, 422),
        wp("porky_pig", "Porky Pig", 0xFF471A26, 0xFF7D2E38, 0xFF1A2847, 0xFFFF99AC, 0xFF70D6FF, 6, 423),
        wp("foghorn_leghorn", "Foghorn Leghorn", 0xFF4D240E, 0xFF753B16, 0xFF2B1C12, 0xFFFFD166, 0xFFFF6B35, 6, 424),
        wp("speed_racer", "Speed Racer / Mach GoGoGo", 0xFF141E38, 0xFF243866, 0xFF3B0E14, 0xFFFF2E42, 0xFFFFD60A, 7, 425)
    )

    // Kelompok E - Cartoon Network, Nickelodeon & Disney Modern/Klasik (96-120)
    private fun groupECnNickDisney(): List<ProfileThemePreset> = listOf(
        wp("courage_cowardly_dog", "Courage the Cowardly Dog", 0xFF240F2E, 0xFF4F1C52, 0xFF140D1A, 0xFFFF70A6, 0xFF9EF01A, 15, 501),
        wp("ed_edd_eddy", "Ed, Edd n Eddy", 0xFF1C3824, 0xFF4A3B14, 0xFF1A202E, 0xFFFFC300, 0xFF80ED99, 15, 502),
        wp("cow_and_chicken", "Cow and Chicken", 0xFF4D1418, 0xFF7A2622, 0xFF2B1C16, 0xFFFFD60A, 0xFFFF85A1, 15, 503),
        wp("i_am_weasel", "I Am Weasel", 0xFF163847, 0xFF3E261C, 0xFF1A1E24, 0xFFFF9F1C, 0xFF66E3FF, 15, 504),
        wp("grim_adventures", "Grim Adventures of Billy & Mandy", 0xFF101A14, 0xFF1F3828, 0xFF1A0F24, 0xFF72FF3B, 0xFFFF595E, 0, 505),
        wp("fosters_home", "Foster's Home for Imaginary Friends", 0xFF163D5C, 0xFF2B5C8C, 0xFF1A2A3B, 0xFF72DDF7, 0xFFFF85A1, 15, 506),
        wp("kids_next_door", "Codename: Kids Next Door", 0xFF14243B, 0xFF2E3B1E, 0xFF2E1418, 0xFFFFD166, 0xFF48CAE4, 15, 507),
        wp("camp_lazlo", "Camp Lazlo", 0xFF1E4226, 0xFF3D662A, 0xFF261D12, 0xFFFFB703, 0xFF80ED99, 9, 508),
        wp("chowder", "Chowder", 0xFF2E1642, 0xFF5C2666, 0xFF1A142E, 0xFFFF85C2, 0xFF66EEFF, 15, 509),
        wp("flapjack", "The Marvelous Misadventures of Flapjack", 0xFF10283B, 0xFF1D4D66, 0xFF261E14, 0xFF72EFDD, 0xFFFFB703, 8, 510),
        wp("over_the_garden_wall", "Over the Garden Wall", 0xFF1B1F16, 0xFF38281A, 0xFF121824, 0xFFFFB703, 0xFF80ED99, 9, 511),
        wp("clarence", "Clarence", 0xFF1A4F7A, 0xFF2C758C, 0xFF334218, 0xFFFFE066, 0xFF72EFDD, 10, 512),
        wp("we_bare_bears", "We Bare Bears", 0xFF1E3B2B, 0xFF3A5C40, 0xFF2B2118, 0xFFFFD166, 0xFF90E0EF, 9, 513),
        wp("gumball", "The Amazing World of Gumball", 0xFF0E4D7A, 0xFF1F759C, 0xFF3E2642, 0xFF5CEBFF, 0xFFFF85A1, 15, 514),
        wp("craig_of_the_creek", "Craig of the Creek", 0xFF1A4728, 0xFF2E6633, 0xFF2E2216, 0xFFFFB703, 0xFF80ED99, 9, 515),
        wp("hey_arnold", "Hey Arnold!", 0xFF1E2A42, 0xFF4F3824, 0xFF141824, 0xFFFFC845, 0xFF70D6FF, 3, 516),
        wp("rugrats", "Rugrats", 0xFF14385C, 0xFF5C2452, 0xFF263318, 0xFFFFD60A, 0xFF66EEFF, 15, 517),
        wp("rockos_modern_life", "Rocko's Modern Life", 0xFF1C2E52, 0xFF385278, 0xFF472042, 0xFFFF70A6, 0xFFFFE066, 15, 518),
        wp("wild_thornberrys", "The Wild Thornberrys", 0xFF1A3B22, 0xFF4D3B18, 0xFF1E1610, 0xFFFF9F1C, 0xFF80ED99, 9, 519),
        wp("catdog", "CatDog", 0xFF1A426B, 0xFF5E3818, 0xFF1E2833, 0xFFFFA500, 0xFF72DDF7, 15, 520),
        wp("invader_zim", "Invader Zim", 0xFF180A26, 0xFF3B124F, 0xFF0E291A, 0xFF72FF3B, 0xFFFF2E88, 2, 521),
        wp("chalkzone", "ChalkZone", 0xFF0D1E3B, 0xFF1A3566, 0xFF0E2E2B, 0xFF5CEBFF, 0xFFFFE066, 15, 522),
        wp("teenage_robot", "My Life as a Teenage Robot", 0xFF0B355C, 0xFF145C8A, 0xFF14182B, 0xFF5CEBFF, 0xFFFF6B8B, 2, 523),
        wp("legend_of_korra", "Avatar: The Legend of Korra", 0xFF0A2E47, 0xFF1B527A, 0xFF2B1C30, 0xFF48E5FF, 0xFFFFC845, 8, 524),
        wp("loud_house", "The Loud House", 0xFF4D2212, 0xFF753B1C, 0xFF1F2842, 0xFFFFB703, 0xFF70D6FF, 10, 525)
    )

    // Kelompok F - Disney, Pixar, DreamWorks & Animasi Keluarga Populer (121-150)
    private fun groupFPixarDisneyFamily(): List<ProfileThemePreset> = listOf(
        wp("toy_story", "Toy Story", 0xFF145C9E, 0xFF287DB8, 0xFF3B4A16, 0xFFFFD60A, 0xFFFF595E, 10, 601),
        wp("monsters_inc", "Monsters, Inc.", 0xFF0E475C, 0xFF1D6E7A, 0xFF1E2942, 0xFF5CEBFF, 0xFF9EF01A, 15, 602),
        wp("finding_nemo", "Finding Nemo", 0xFF083D66, 0xFF0E689C, 0xFF42220E, 0xFFFF7B00, 0xFF72EFDD, 8, 603),
        wp("finding_dory", "Finding Dory", 0xFF072E66, 0xFF0E549C, 0xFF0A2842, 0xFF4CC9F0, 0xFFFFE047, 8, 604),
        wp("the_incredibles", "The Incredibles", 0xFF590E14, 0xFF8C141E, 0xFF141012, 0xFFFFD026, 0xFFFF3848, 14, 605),
        wp("cars", "Cars", 0xFF4D1014, 0xFF8C1A1C, 0xFF2B1C12, 0xFFFFD60A, 0xFFFF4D5A, 7, 606),
        wp("ratatouille", "Ratatouille", 0xFF142442, 0xFF3B2C52, 0xFF241816, 0xFFFFB703, 0xFFFF85A1, 3, 607),
        wp("wall_e", "WALL-E", 0xFF0A0D1C, 0xFF1C2647, 0xFF382414, 0xFFFFC845, 0xFF72DDF7, 17, 608),
        wp("up", "Up", 0xFF14528A, 0xFF387AA8, 0xFF2B3B1E, 0xFFFF595E, 0xFFFFD60A, 10, 609),
        wp("coco", "Coco", 0xFF1F0C38, 0xFF4D1952, 0xFF5C280A, 0xFFFF9F1C, 0xFF5CEBFF, 4, 610),
        wp("inside_out", "Inside Out", 0xFF162452, 0xFF421C5C, 0xFF143B42, 0xFFFFE047, 0xFF5CEBFF, 15, 611),
        wp("luca", "Luca", 0xFF0E4D7A, 0xFF187A8C, 0xFF26471E, 0xFF72EFDD, 0xFFFFD166, 8, 612),
        wp("turning_red", "Turning Red", 0xFF4D1418, 0xFF8C281E, 0xFF241016, 0xFFFF7B00, 0xFFFFD166, 11, 613),
        wp("soul", "Soul", 0xFF0B1C38, 0xFF1B3A66, 0xFF261C42, 0xFF72EFDD, 0xFFFFB703, 16, 614),
        wp("onward", "Onward", 0xFF14285C, 0xFF2C4280, 0xFF1A1E33, 0xFF72DDF7, 0xFFFFB703, 0, 615),
        wp("frozen", "Frozen", 0xFF0C2E5C, 0xFF1A5E8C, 0xFF0B223D, 0xFF90F0FF, 0xFFFFFFFF, 12, 616),
        wp("tangled", "Tangled", 0xFF281447, 0xFF52246B, 0xFF2E1E14, 0xFFFFD166, 0xFFC7A4FF, 4, 617),
        wp("moana", "Moana", 0xFF0A4D6E, 0xFF147D8C, 0xFF332614, 0xFF72EFDD, 0xFFFFB703, 8, 618),
        wp("encanto", "Encanto", 0xFF3E185C, 0xFF6B284A, 0xFF1B4D38, 0xFFFFD166, 0xFFFF70A6, 19, 619),
        wp("big_hero_6", "Big Hero 6", 0xFF3B0E1A, 0xFF5C1826, 0xFF142038, 0xFFFF3855, 0xFF5CEBFF, 3, 620),
        wp("wreck_it_ralph", "Wreck-It Ralph", 0xFF24103B, 0xFF5C1A52, 0xFF142442, 0xFF5CEBFF, 0xFFFF85C2, 2, 621),
        wp("zootopia", "Zootopia", 0xFF12305C, 0xFF265C82, 0xFF1A2B24, 0xFFFF9F1C, 0xFF72EFDD, 3, 622),
        wp("lion_king", "The Lion King", 0xFF4F1E0E, 0xFF8C3B14, 0xFF241008, 0xFFFFC300, 0xFFFF7B00, 19, 623),
        wp("aladdin", "Aladdin", 0xFF161442, 0xFF3A246B, 0xFF1E1428, 0xFFFFD60A, 0xFF48E5FF, 19, 624),
        wp("beauty_and_the_beast", "Beauty and the Beast", 0xFF162047, 0xFF3B2452, 0xFF2E1E0C, 0xFFFFD166, 0xFFFF595E, 19, 625),
        wp("mulan", "Mulan", 0xFF380E18, 0xFF6B1E28, 0xFF1A241E, 0xFFFF99AC, 0xFFFFD166, 4, 626),
        wp("lilo_and_stitch", "Lilo & Stitch", 0xFF0E3866, 0xFF1C5E8C, 0xFF2E1838, 0xFF5CEBFF, 0xFFFF70A6, 8, 627),
        wp("hercules", "Hercules", 0xFF1A2E5C, 0xFF4D3B14, 0xFF241A12, 0xFFFFD60A, 0xFF72DDF7, 14, 628),
        wp("tarzan", "Tarzan", 0xFF123820, 0xFF285C2E, 0xFF2E2212, 0xFF80ED99, 0xFFFFB703, 9, 629),
        wp("peter_pan", "Peter Pan", 0xFF0C2042, 0xFF144238, 0xFF101C2E, 0xFFFFE066, 0xFF80ED99, 5, 630)
    )

    // Kelompok G - DreamWorks, Aksi Super, Game & Kartun Lainnya (151-200)
    private fun groupGSuperGameModern(): List<ProfileThemePreset> = listOf(
        wp("shrek", "Shrek", 0xFF243B16, 0xFF426624, 0xFF2E2414, 0xFF9EF01A, 0xFFFFD166, 9, 701),
        wp("kung_fu_panda", "Kung Fu Panda", 0xFF2E1410, 0xFF5C2418, 0xFF141814, 0xFFFFC845, 0xFF80ED99, 4, 702),
        wp("httyd", "How to Train Your Dragon", 0xFF0D1420, 0xFF1A2B3D, 0xFF0D241E, 0xFF48E5FF, 0xFF72FF3B, 5, 703),
        wp("madagascar", "Madagascar", 0xFF0E4742, 0xFF246E42, 0xFF3B2C14, 0xFFFFD166, 0xFF72EFDD, 9, 704),
        wp("megamind", "Megamind", 0xFF0E1A4D, 0xFF1E3880, 0xFF0D0D1A, 0xFF38E8FF, 0xFFFF3864, 17, 705),
        wp("puss_in_boots", "Puss in Boots", 0xFF3B1A0C, 0xFF6B2E14, 0xFF1C100C, 0xFFFFC300, 0xFF52FF85, 13, 706),
        wp("the_croods", "The Croods", 0xFF4D2410, 0xFF7A3818, 0xFF2E1C14, 0xFFFF9F1C, 0xFF80ED99, 9, 707),
        wp("boss_baby", "Boss Baby", 0xFF141E33, 0xFF283A5C, 0xFF0F1420, 0xFF72DDF7, 0xFFFFFFFF, 14, 708),
        wp("trolls", "Trolls", 0xFF52144F, 0xFF1E4F6B, 0xFF264218, 0xFFFF66B2, 0xFF72EFDD, 10, 709),
        wp("ice_age", "Ice Age", 0xFF123352, 0xFF285C80, 0xFF1C2E3B, 0xFF90F0FF, 0xFFFFD166, 12, 710),
        wp("alvin_chipmunks", "Alvin and the Chipmunks", 0xFF4D1014, 0xFF1E3B6B, 0xFF1A381E, 0xFFFF3848, 0xFF70D6FF, 16, 711),
        wp("smurfs", "Smurfs", 0xFF0C4780, 0xFF1D6EA8, 0xFF1F421E, 0xFF72DDF7, 0xFFFFFFFF, 10, 712),
        wp("inspector_gadget", "Inspector Gadget", 0xFF1E2438, 0xFF38425C, 0xFF161A26, 0xFFFFC845, 0xFF5CEBFF, 2, 713),
        wp("he_man", "He-Man and the Masters of the Universe", 0xFF24163D, 0xFF522814, 0xFF141428, 0xFFFFD60A, 0xFFFF595E, 14, 714),
        wp("she_ra", "She-Ra and the Princesses of Power", 0xFF2B184F, 0xFF5C2866, 0xFF1A2847, 0xFFFFD166, 0xFF72EFDD, 14, 715),
        wp("thundercats", "ThunderCats", 0xFF3B0E12, 0xFF751A16, 0xFF141012, 0xFFFFB703, 0xFFFF3848, 1, 716),
        wp("voltron", "Voltron", 0xFF0F182E, 0xFF222E4D, 0xFF2E1418, 0xFF38E8FF, 0xFFFF4D5A, 14, 717),
        wp("gi_joe", "G.I. Joe", 0xFF1B2430, 0xFF2E3828, 0xFF241418, 0xFFFF595E, 0xFF70D6FF, 14, 718),
        wp("batman_tas", "Batman: The Animated Series", 0xFF0D0C10, 0xFF2E1418, 0xFF14161E, 0xFFFFD60A, 0xFFFF3848, 3, 719),
        wp("justice_league", "Justice League", 0xFF0E1D42, 0xFF1C356E, 0xFF380F18, 0xFFFFD166, 0xFF5CE1FF, 14, 720),
        wp("x_men_97", "X-Men '97", 0xFF0E285C, 0xFF223E78, 0xFF3B2C0A, 0xFFFFD60A, 0xFF4CC9F0, 1, 721),
        wp("spider_verse", "Spider-Man: Into the Spider-Verse", 0xFF1A0B2E, 0xFF590D2E, 0xFF0B1C42, 0xFFFF2E63, 0xFF00F5D4, 2, 722),
        wp("sonic_prime", "Sonic Prime", 0xFF0A246E, 0xFF24104D, 0xFF093B5C, 0xFF38E8FF, 0xFFFFD60A, 1, 723),
        wp("super_mario_bros", "Super Mario Bros.", 0xFF5C1014, 0xFF143B80, 0xFF1C4720, 0xFFFFD60A, 0xFFFF3848, 10, 724),
        wp("kirby", "Kirby: Right Back at Ya!", 0xFF5C1F42, 0xFF24477A, 0xFF1E3824, 0xFFFF85C2, 0xFFFFE066, 10, 725),
        wp("pac_man", "Pac-Man and the Ghostly Adventures", 0xFF0D1438, 0xFF1C2666, 0xFF0A0D24, 0xFFFFE033, 0xFF5CEBFF, 2, 726),
        wp("angry_birds_toons", "Angry Birds Toons", 0xFF4D1014, 0xFF1C4F75, 0xFF24421A, 0xFFFF3848, 0xFFFFD60A, 10, 727),
        wp("minions", "Minions / Despicable Me", 0xFF4F420A, 0xFF1A355C, 0xFF1A1E28, 0xFFFFE633, 0xFF5CEBFF, 15, 728),
        wp("peppa_pig", "Peppa Pig", 0xFF1C4E7A, 0xFF5C284A, 0xFF26471E, 0xFFFF99C8, 0xFFFFE066, 10, 729),
        wp("bluey", "Bluey", 0xFF12427A, 0xFF26629E, 0xFF383018, 0xFF70D6FF, 0xFFFFB703, 10, 730),
        wp("paw_patrol", "Paw Patrol", 0xFF0E3570, 0xFF591420, 0xFF142842, 0xFFFFD60A, 0xFF48CAE4, 14, 731),
        wp("pj_masks", "PJ Masks", 0xFF0B245C, 0xFF1A3B2E, 0xFF42101A, 0xFF38E8FF, 0xFF72FF3B, 3, 732),
        wp("miraculous", "Miraculous: Tales of Ladybug & Cat Noir", 0xFF4D0C18, 0xFF16161C, 0xFF122418, 0xFFFF2E4C, 0xFF72FF3B, 6, 733),
        wp("rwby", "RWBY", 0xFF24080E, 0xFF4D0E1A, 0xFF141218, 0xFFFF243C, 0xFFFFE066, 13, 734),
        wp("castlevania", "Castlevania", 0xFF120A10, 0xFF330C18, 0xFF0B0A0E, 0xFFFF3855, 0xFFFFC845, 3, 735),
        wp("arcane", "Arcane", 0xFF0D1426, 0xFF2B1847, 0xFF143342, 0xFF00F5D4, 0xFFFF2EC4, 3, 736),
        wp("cyberpunk_edgerunners", "Cyberpunk: Edgerunners", 0xFF3D3806, 0xFF1E1438, 0xFF0A242E, 0xFFFFF033, 0xFF00F5D4, 2, 737),
        wp("solo_leveling", "Solo Leveling", 0xFF080A18, 0xFF16123B, 0xFF0B1C38, 0xFF4895FF, 0xFF9B5DE5, 12, 738),
        wp("kaiju_no_8", "Kaiju No. 8", 0xFF0C141E, 0xFF1A2838, 0xFF0E2B2A, 0xFF38F9D7, 0xFFFF6B35, 11, 739),
        wp("frieren", "Frieren: Beyond Journey's End", 0xFF162442, 0xFF2C3E66, 0xFF1B3330, 0xFF90E0EF, 0xFFFFE08A, 0, 740),
        wp("dan_da_dan", "Dan Da Dan", 0xFF240C38, 0xFF4D1042, 0xFF0E2633, 0xFFFF3870, 0xFF38F9D7, 1, 741),
        wp("sakamoto_days", "Sakamoto Days", 0xFF1C2430, 0xFF332620, 0xFF141820, 0xFFFF595E, 0xFFFFD166, 13, 742),
        wp("dr_stone", "Dr. Stone", 0xFF0D2E26, 0xFF1B4F3B, 0xFF2B2416, 0xFF72FF8A, 0xFFFFD166, 0, 743),
        wp("fire_emblem_zelda", "Fire Emblem / Zelda Fantasy", 0xFF0D2E24, 0xFF1B4736, 0xFF1C2442, 0xFFFFD700, 0xFF52FF85, 19, 744),
        wp("bakugan", "Bakugan", 0xFF3B0E14, 0xFF1C162E, 0xFF0E2833, 0xFFFF4D5A, 0xFF5CEBFF, 1, 745),
        wp("medabots", "Medabots", 0xFF3B2808, 0xFF1A2847, 0xFF121824, 0xFFFFC845, 0xFF4CC9F0, 2, 746),
        wp("crush_gear_turbo", "Crush Gear Turbo", 0xFF0D1E42, 0xFF3B1218, 0xFF141824, 0xFFFFD60A, 0xFFFF3848, 7, 747),
        wp("lets_and_go", "Let's & Go", 0xFF0C2B66, 0xFF5C1018, 0xFF141824, 0xFFFF3848, 0xFF5CEBFF, 7, 748),
        wp("tamiya_mini_4wd", "Tamiya Mini 4WD Retro", 0xFF0C244D, 0xFF1C3B6E, 0xFF420E18, 0xFF38E8FF, 0xFFFF4D5A, 7, 749),
        wp("nusantara_folk_cartoon", "Nusantara Folk Cartoon", 0xFF2E1A0E, 0xFF5C2816, 0xFF142E26, 0xFFFFC845, 0xFF52FF85, 19, 750)
    )
}
