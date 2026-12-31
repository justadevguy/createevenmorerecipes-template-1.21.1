package com.more_recipes.even_more_recipes.logistics2.link;

/**
 * Implemented by the Stock Link variants (Priority Link, Reserve Link). Create asks its links in order when a request
 * comes in, and takes from the first ones that hold the item: the lower the rank, the earlier.
 */
public interface LinkRank {

    /** -1 is asked before every other link, 0 is a plain Stock Link, 1 after every other link. */
    int rank();
}
