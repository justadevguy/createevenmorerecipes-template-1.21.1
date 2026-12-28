package com.more_recipes.even_more_recipes.tacz.ammobox;

/** One ammo box tier: its space in ammo stacks, how many calibers it holds and its perks. */
public record AmmoBoxSpec(int stacks, int calibers, boolean pickup, boolean fastReload) {}
