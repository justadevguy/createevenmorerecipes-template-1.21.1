package com.more_recipes.even_more_recipes.benchkit;

import org.jetbrains.annotations.Nullable;

/** A hand-worked bench: how many strokes a job takes and the tool a stroke needs (an id or "#tag"; null: bare hands). */
public record BenchSpec(String id, int strokes, @Nullable String tool) {}
