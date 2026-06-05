package com.artmarket.config;

import com.artmarket.entity.*;
import com.artmarket.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final ServiceTemplateRepository serviceTemplateRepository;
    private final UserRepository userRepository;
    private final ArtistProfileRepository artistProfileRepository;
    private final PortfolioItemRepository portfolioItemRepository;
    private final ArtistServiceRepository artistServiceRepository;

    private static final String HASH =
            "$2a$10$ocU0C1swj0380ufostNV3.RkQKjePTm0NwxxjgTfxkQMs2pjuR/R2";

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedTemplates();
        seedArtists();
        seedDemoClient();
    }

    // ─────────────────────────────────────────────────────────────
    // Service Templates
    // ─────────────────────────────────────────────────────────────
    private void seedTemplates() {
        if (serviceTemplateRepository.count() > 0) return;
        serviceTemplateRepository.saveAll(List.of(
            tpl("Illustration", "Full Character Illustration",
                "Detailed character with background and full color rendering. Includes 2 revision rounds.",
                800, 2000, 10, "character,illustration,color,background"),
            tpl("Illustration", "Character Sketch",
                "Clean black and white character sketch. Precise lineart, no color.",
                200, 500, 3, "sketch,lineart,monochrome"),
            tpl("Illustration", "Scene Illustration",
                "Illustration of a scene with multiple characters and full environment.",
                1500, 4000, 18, "scene,multiple-characters,environment"),
            tpl("Portrait", "Realistic Digital Portrait",
                "Photo-based realistic digital portrait. Detailed rendering from your reference.",
                400, 1000, 5, "portrait,realistic,digital"),
            tpl("Portrait", "Stylized Portrait",
                "Portrait in the artist's own distinctive style.",
                300, 800, 4, "portrait,stylized,artistic"),
            tpl("Portrait", "Couple / Family Portrait",
                "Group portrait of 2-4 people. Each additional person adds approx. 20%.",
                700, 1800, 7, "portrait,group,family,couple"),
            tpl("Character Design", "OC Character Design",
                "Full original character design with front/back/side views and color palette.",
                1000, 3000, 14, "OC,character-design,turnaround,original"),
            tpl("Character Design", "Character Sheet",
                "Full character sheet with expressions and multiple action poses.",
                1500, 4000, 18, "character-sheet,expressions,poses"),
            tpl("Character Design", "Chibi Character",
                "Cute chibi/SD version of your character with simple shading.",
                200, 600, 3, "chibi,cute,SD,simple"),
            tpl("Logo & Branding", "Logo Design",
                "Unique vector logo with 3 initial concepts and 2 revision rounds.",
                500, 2000, 5, "logo,vector,branding"),
            tpl("Logo & Branding", "Brand Identity Pack",
                "Full brand identity: logo, color palette, typography, and pattern.",
                2000, 6000, 18, "branding,identity,logo,typography"),
            tpl("Fan Art", "Fan Art Illustration",
                "Illustration of your favourite fandom character or scene.",
                300, 1000, 5, "fan-art,fandom,illustration"),
            tpl("Concept Art", "Environment Concept",
                "Concept design of a location or environment with mood lighting.",
                1000, 3000, 10, "concept-art,environment,location"),
            tpl("Concept Art", "Character Concept",
                "Concept design for a character with exploration sketches and final render.",
                800, 2500, 10, "concept-art,character,design")
        ));
    }

    // ─────────────────────────────────────────────────────────────
    // Sample Artists  (skipped if Liquibase already ran them)
    // ─────────────────────────────────────────────────────────────
    private void seedArtists() {
        if (userRepository.findByEmail("luna@artmarket.test").isPresent()) return;

        // 1 — Luna Artworks (Illustration)
        ArtistProfile luna = artist("luna@artmarket.test", "Luna Artworks",
            "Fantasy and sci-fi illustration specialist. I create rich, detailed characters and scenes for books, games, and personal commissions.",
            "https://api.dicebear.com/7.x/avataaars/svg?seed=Luna",
            "https://instagram.com/luna.artworks", "https://t.me/luna_artworks", 4.7, 45);
        port(luna, "Fantasy Warrior Character", "A fully rendered fantasy warrior with glowing armor.",        "https://picsum.photos/seed/luna1/800/600", "Illustration");
        port(luna, "Sci-Fi City Landscape",     "Neon-lit futuristic cityscape.",                              "https://picsum.photos/seed/luna2/800/600", "Illustration");
        port(luna, "Dragon Book Cover",          "Epic book cover featuring a red dragon.",                    "https://picsum.photos/seed/luna3/800/600", "Illustration");
        port(luna, "Magical Forest Scene",       "Enchanted forest with glowing mushrooms and fairies.",       "https://picsum.photos/seed/luna4/800/600", "Illustration");
        svc(luna, "Custom Character Illustration",
            "Fully rendered character with your choice of background. Includes 2 revision rounds.", 800, 7, false);
        svc(luna, "Book Cover Art",
            "Professional book cover illustration suitable for self-publishing. Includes 3 revision rounds.", 1500, 14, true);

        // 2 — Viktor Design (Character Design)
        ArtistProfile viktor = artist("viktor@artmarket.test", "Viktor Design",
            "Professional character designer with 5+ years in game and animation industries. Full character sheets, concept turnarounds, and expression sheets.",
            "https://api.dicebear.com/7.x/avataaars/svg?seed=Viktor",
            "https://instagram.com/viktor.design", null, 4.9, 78);
        port(viktor, "RPG Hero Character Sheet", "Full character sheet with front/back/side views.", "https://picsum.photos/seed/viktor1/800/600", "Character Design");
        port(viktor, "Villain Concept Art",       "Dark villain with outfit variations and weapon concepts.", "https://picsum.photos/seed/viktor2/800/600", "Character Design");
        port(viktor, "Hero Turnaround Sheet",     "360-degree turnaround of a superhero character.",          "https://picsum.photos/seed/viktor3/800/600", "Character Design");
        port(viktor, "NPC Pack — Townspeople",    "Pack of 6 NPC designs for a fantasy town.",               "https://picsum.photos/seed/viktor4/800/600", "Character Design");
        svc(viktor, "Character Design Sheet",
            "Complete sheet with front/back views, expressions, and color palette guide.", 1200, 10, false);
        svc(viktor, "Chibi Character",
            "Cute chibi version of your OC. Simple background included. Fast delivery!", 400, 4, false);
        svc(viktor, "Full Character Concept",
            "Comprehensive concept package: design sheet, color variations, outfit concepts.", 2500, 21, true);

        // 3 — PixelMira (Pixel Art)
        ArtistProfile mira = artist("mira@artmarket.test", "PixelMira",
            "Pixel art artist specializing in retro game aesthetics. Sprites, tilesets, icons, and full game asset packs.",
            "https://api.dicebear.com/7.x/avataaars/svg?seed=Mira",
            "https://instagram.com/pixelmira", "https://t.me/pixel_mira", 4.6, 31);
        port(mira, "RPG Sprite Sheet",        "32x32 pixel character sprite with walk/run/attack animation.", "https://picsum.photos/seed/mira1/800/600", "Pixel Art");
        port(mira, "Forest Tileset",           "Modular forest tileset with trees, paths, grass, water.",    "https://picsum.photos/seed/mira2/800/600", "Pixel Art");
        port(mira, "Pixel Portrait Collection","16x16 avatar portraits for an RPG character selection screen.","https://picsum.photos/seed/mira3/800/600", "Pixel Art");
        svc(mira, "Custom Pixel Sprite",
            "Animated or static pixel art sprite. Any size from 16x16 to 128x128.", 350, 3, false);
        svc(mira, "Game Tileset Design",
            "Modular tileset for top-down or platformer games. Delivered as PNG spritesheet.", 1800, 14, true);

        // 4 — Aqua Portraits (Digital Portraits / Watercolor Style)
        ArtistProfile aqua = artist("aqua@artmarket.test", "Aqua Portraits",
            "Specializing in digital portraits with a soft watercolor aesthetic. Portraits of people, pets, or characters with delicate brushwork.",
            "https://api.dicebear.com/7.x/avataaars/svg?seed=Aqua",
            "https://instagram.com/aqua.portraits", null, 4.8, 62);
        port(aqua, "Soft Watercolor Portrait",      "Dreamlike watercolor-style portrait of a young woman.",  "https://picsum.photos/seed/aqua1/800/600", "Digital Portraits");
        port(aqua, "Pet Portrait — Golden Retriever","Custom digital pet portrait in loose watercolor style.", "https://picsum.photos/seed/aqua2/800/600", "Digital Portraits");
        port(aqua, "Couple Portrait",               "Romantic couple portrait with soft pastel background.",  "https://picsum.photos/seed/aqua3/800/600", "Digital Portraits");
        port(aqua, "Fantasy Character Portrait",    "Detailed portrait of an elf with flowing watercolor bg.","https://picsum.photos/seed/aqua4/800/600", "Watercolor Style");
        svc(aqua, "Digital Portrait",
            "Fully rendered digital portrait — bust or half-body. Soft lighting, detailed shading.", 600, 5, false);
        svc(aqua, "Watercolor Style Illustration",
            "Digital illustration in a loose expressive watercolor style. 2 revision rounds.", 900, 7, false);

        // 5 — AniStudio (Fan Art / Anime Style)
        ArtistProfile ani = artist("ani@artmarket.test", "AniStudio",
            "Passionate anime and fan art illustrator. Clean anime style, fast turnaround, and open communication throughout the process!",
            "https://api.dicebear.com/7.x/avataaars/svg?seed=AniStudio",
            null, "https://t.me/ani_studio", 4.4, 28);
        port(ani, "Attack on Titan Fan Art", "Epic scene featuring the Survey Corps in battle.",      "https://picsum.photos/seed/ani1/800/600", "Fan Art");
        port(ani, "Original Anime Character","Custom OC design — pink-haired magical girl.",           "https://picsum.photos/seed/ani2/800/600", "Anime Style");
        port(ani, "Chibi Naruto Cast",       "Cute chibi rendition of the main Naruto cast.",          "https://picsum.photos/seed/ani3/800/600", "Fan Art");
        svc(ani, "Anime Style Character",
            "Your OC drawn in clean anime style. Bust-up with simple background.", 500, 5, false);
        svc(ani, "Fan Art Illustration",
            "High-quality fan art of your favourite character from any anime/manga/game.", 450, 4, true);

        // 6 — LogoLab Studio (Logo & Branding)
        ArtistProfile logo = artist("logolab@artmarket.test", "LogoLab Studio",
            "Brand identity and logo design expert. Modern, memorable logos and complete brand packages. Minimalist, mascot, lettermark — delivered with full source files.",
            "https://api.dicebear.com/7.x/avataaars/svg?seed=LogoLab",
            "https://instagram.com/logolab.studio", "https://t.me/logolab", 4.9, 93);
        port(logo, "Minimalist Coffee Brand", "Clean minimalist logo and brand identity for a coffee shop.", "https://picsum.photos/seed/logo1/800/600", "Logo & Branding");
        port(logo, "Tech Startup Logo",       "Modern geometric logo for a fintech startup.",              "https://picsum.photos/seed/logo2/800/600", "Logo & Branding");
        port(logo, "Pet Shop Brand Identity", "Playful brand identity with mascot logo.",                  "https://picsum.photos/seed/logo3/800/600", "Logo & Branding");
        port(logo, "Gaming Studio Logo",      "Bold esports-style logo with glitch effects.",              "https://picsum.photos/seed/logo4/800/600", "Logo & Branding");
        svc(logo, "Logo Design",
            "Custom logo with 3 initial concepts and unlimited revisions within scope.", 1500, 7, false);
        svc(logo, "Brand Identity Package",
            "Complete brand identity: logo, color palette, typography, business card, brand guide.", 4500, 21, true);
        svc(logo, "Logo + Social Media Kit",
            "Logo design plus 10 social media templates in Canva or Figma format.", 2500, 14, false);

        // 7 — ConceptNova (Concept Art)
        ArtistProfile nova = artist("nova@artmarket.test", "ConceptNova",
            "Concept artist for games and film. Environment design, creature concepts, and world-building visuals for indie games, tabletop RPGs, and personal commissions.",
            "https://api.dicebear.com/7.x/avataaars/svg?seed=ConceptNova",
            "https://instagram.com/conceptnova", null, 4.7, 34);
        port(nova, "Post-Apocalyptic City",  "Overgrown ruins of a city 100 years after catastrophe.", "https://picsum.photos/seed/nova1/800/600", "Concept Art");
        port(nova, "Alien Creature Design",  "Bioluminescent deep-sea inspired alien creature.",        "https://picsum.photos/seed/nova2/800/600", "Concept Art");
        port(nova, "Underground Temple",     "Ancient temple with glowing runes and stone arches.",     "https://picsum.photos/seed/nova3/800/600", "Concept Art");
        port(nova, "Steampunk Airship",      "Victorian steampunk airship side-view blueprint.",        "https://picsum.photos/seed/nova4/800/600", "Concept Art");
        svc(nova, "Environment Concept Art",
            "Detailed environment concept for games or films. Sketch + final painted version.", 2000, 10, false);
        svc(nova, "Creature Design",
            "Original creature with multiple views, color variations, and size reference.", 1800, 10, true);

        // 8 — ChibiFactory (Chibi Art)
        ArtistProfile chibi = artist("chibi@artmarket.test", "ChibiFactory",
            "Your go-to chibi artist! Adorable chibi versions of your characters, OCs, or real people. Transparent backgrounds, perfect for stickers and gifts.",
            "https://api.dicebear.com/7.x/avataaars/svg?seed=ChibiFactory",
            "https://instagram.com/chibi.factory", "https://t.me/chibifactory", 4.5, 55);
        port(chibi, "Chibi Adventure Party",  "Group illustration of 4 chibi fantasy adventurers.",        "https://picsum.photos/seed/chibi1/800/600", "Chibi Art");
        port(chibi, "Custom Chibi Sticker Pack","Set of 5 transparent-background chibi stickers.",         "https://picsum.photos/seed/chibi2/800/600", "Chibi Art");
        port(chibi, "Couple Chibi Portrait",   "Adorable chibi portrait of a couple.",                     "https://picsum.photos/seed/chibi3/800/600", "Chibi Art");
        svc(chibi, "Chibi Character",
            "Adorable chibi portrait of your OC or any character. Transparent background.", 350, 3, false);
        svc(chibi, "Chibi Sticker Pack (5 stickers)",
            "Pack of 5 custom chibi stickers with transparent backgrounds for Telegram or printing.", 1200, 7, true);

        // 9 — AnimeProf (Anime Style)
        ArtistProfile animeProf = artist("animeprof@artmarket.test", "AnimeProf",
            "Professional anime illustrator with a clean vibrant style inspired by modern shonen and seinen manga. OC designs, portraits, and dynamic action scenes.",
            "https://api.dicebear.com/7.x/avataaars/svg?seed=AnimeProf",
            "https://instagram.com/anime.prof", null, 4.6, 41);
        port(animeProf, "Dynamic Action Pose",  "High-energy action illustration of an original swordsman.", "https://picsum.photos/seed/animeprof1/800/600", "Anime Style");
        port(animeProf, "Anime Girl Portrait",  "Clean bust-up portrait with detailed shading.",             "https://picsum.photos/seed/animeprof2/800/600", "Anime Style");
        port(animeProf, "Two-Character Scene",  "Emotional scene between two characters.",                   "https://picsum.photos/seed/animeprof3/800/600", "Anime Style");
        port(animeProf, "Manga Page Sample",    "Single manga page with paneling and screentone effects.",   "https://picsum.photos/seed/animeprof4/800/600", "Anime Style");
        svc(animeProf, "Anime Character Portrait",
            "Clean anime-style bust or waist-up portrait with detailed shading. 2 revision rounds.", 700, 6, false);
        svc(animeProf, "Two-Character Illustration",
            "Full illustration of two characters with detailed background.", 1300, 10, true);
        svc(animeProf, "Dynamic Action Illustration",
            "High-energy action pose with dramatic lighting and effects.", 1100, 8, false);

        // 10 — WaterDreams (Watercolor Style)
        ArtistProfile water = artist("water@artmarket.test", "WaterDreams",
            "Watercolor digital artist capturing the soft, ethereal beauty of traditional watercolor. Landscapes, animals, botanical art, and dreamy portraits.",
            "https://api.dicebear.com/7.x/avataaars/svg?seed=WaterDreams",
            "https://instagram.com/water.dreams", "https://t.me/water_dreams", 4.8, 38);
        port(water, "Botanical Illustration Set","Detailed botanical watercolor illustrations of wildflowers.", "https://picsum.photos/seed/water1/800/600", "Watercolor Style");
        port(water, "Mountain Landscape",        "Misty mountain with soft watercolor washes.",               "https://picsum.photos/seed/water2/800/600", "Watercolor Style");
        port(water, "Cat Portrait — Watercolor", "Impressionistic watercolor portrait of a tabby cat.",       "https://picsum.photos/seed/water3/800/600", "Watercolor Style");
        port(water, "Cherry Blossom Scene",      "Romantic scene under cherry blossoms.",                     "https://picsum.photos/seed/water4/800/600", "Watercolor Style");
        svc(water, "Watercolor Pet Portrait",
            "Dreamy watercolor-style portrait of your pet. Just send a reference photo!", 750, 7, false);
        svc(water, "Watercolor Landscape",
            "Original or reference-based watercolor landscape illustration.", 1200, 10, true);
    }

    // ─────────────────────────────────────────────────────────────
    // Demo Client
    // ─────────────────────────────────────────────────────────────
    private void seedDemoClient() {
        if (userRepository.findByEmail("demo.client@artmarket.test").isPresent()) return;
        userRepository.save(User.builder()
                .email("demo.client@artmarket.test")
                .passwordHash(HASH)
                .role(Role.CLIENT)
                .build());
    }

    // ─────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────
    private ArtistProfile artist(String email, String displayName, String bio,
                                  String avatarUrl, String instagram, String telegram,
                                  double avgRating, int totalOrders) {
        User user = userRepository.save(User.builder()
                .email(email)
                .passwordHash(HASH)
                .role(Role.ARTIST)
                .build());
        return artistProfileRepository.save(ArtistProfile.builder()
                .user(user)
                .displayName(displayName)
                .bio(bio)
                .avatarUrl(avatarUrl)
                .instagramUrl(instagram)
                .telegramUrl(telegram)
                .avgRating(avgRating)
                .totalOrders(totalOrders)
                .build());
    }

    private void port(ArtistProfile profile, String title, String description,
                      String imageUrl, String category) {
        portfolioItemRepository.save(PortfolioItem.builder()
                .artistProfile(profile)
                .title(title)
                .description(description)
                .imageUrl(imageUrl)
                .category(category)
                .build());
    }

    private void svc(ArtistProfile profile, String title, String description,
                     int price, int days, boolean flexible) {
        artistServiceRepository.save(ArtistService.builder()
                .artistProfile(profile)
                .title(title)
                .description(description)
                .price(BigDecimal.valueOf(price))
                .currency("UAH")
                .deliveryDays(flexible ? null : days)
                .deadlineFlexible(flexible)
                .build());
    }

    private ServiceTemplate tpl(String category, String title, String description,
                                 int minPrice, int maxPrice, int days, String tags) {
        return ServiceTemplate.builder()
                .category(category)
                .title(title)
                .description(description)
                .suggestedPriceMin(BigDecimal.valueOf(minPrice))
                .suggestedPriceMax(BigDecimal.valueOf(maxPrice))
                .suggestedDays(days)
                .tags(tags)
                .build();
    }
}
