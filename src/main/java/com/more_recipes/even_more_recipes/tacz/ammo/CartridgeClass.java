package com.more_recipes.even_more_recipes.tacz.ammo;

/**
 * The four kinds of TaCZ ammo the Create ammo line makes. Each has its own casing (cut from a Block of Copper
 * Sheets by a Mechanical Saw), and Sequenced Assembly turns a casing into a cartridge pack (deploy gunpowder,
 * deploy an iron nugget as the bullet, press). Extra Gun Smith Table recipes turn packs into a caliber of the
 * class's TaCZ group; they're generated into data/createevenmorerecipes/recipe/gunsmith/ (and work in the
 * Mechanical Gunsmith and TaCZ's own table).
 *
 * Numbers: a pack holds {@link #roundsPerPack} rounds, so gunpowder per round matches TaCZ's table, and one
 * block gives {@link #casingsPerBlock} casings, about twice the table's rounds per copper.
 */
public enum CartridgeClass {
    PISTOL("pistol", "pistol_casing", "pd_cartridges", 25, 4),
    RIFLE("rifle", "rifle_casing", "ifp_rifle_cartridges", 15, 4),
    MAGNUM("magnum", "magnum_casing", "lc_specialized", 8, 4),
    SHOTGUN("shotgun", "shotgun_hull", "shotgun_shells", 3, 7);

    public final String name;
    /** Registry id of the casing item. */
    public final String casing;
    /** TaCZ's ammo group (the Gun Smith Table tab) whose calibers this class makes. */
    public final String taczGroup;
    public final int roundsPerPack;
    public final int casingsPerBlock;

    CartridgeClass(String name, String casing, String taczGroup, int roundsPerPack, int casingsPerBlock) {
        this.name = name;
        this.casing = casing;
        this.taczGroup = taczGroup;
        this.roundsPerPack = roundsPerPack;
        this.casingsPerBlock = casingsPerBlock;
    }

    public String pack() {
        return this == SHOTGUN ? "shotgun_shell_pack" : name + "_cartridge_pack";
    }

    public String incompletePack() {
        return "incomplete_" + pack();
    }
}
