package com.more_recipes.even_more_recipes.attachkit;

/** What an attachment does to its host; the number's meaning is in tools/tables/attachments_table.py. */
public record AttachmentAction(Kind kind, int amount) {

    public enum Kind {
        SIGNAL, COLLECT, EJECT, VOID, LOW, OVERFLOW, PULL, PUSH
    }
}
