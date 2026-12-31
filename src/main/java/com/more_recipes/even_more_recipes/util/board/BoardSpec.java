package com.more_recipes.even_more_recipes.util.board;

/** One line of tools/tables/boards_table.py. {@code priorities}: an alarm board whose rules have a priority. */
public record BoardSpec(String id, boolean orders, int rows, boolean priorities) {}
