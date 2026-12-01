package org.telegram.telegrambots.meta.compatibility;

import org.telegram.telegrambots.meta.api.objects.richblock.InputRichBlockExpandableBlockQuotation;
import org.telegram.telegrambots.meta.api.objects.richblock.RichBlockExpandableBlockQuotation;

public final class LegacyQuotationConstructorCalls {
    private LegacyQuotationConstructorCalls() {
    }

    public static void constructLegacyInputNull() {
        new InputRichBlockExpandableBlockQuotation(null);
    }

    public static void constructLegacyInputNulls() {
        new InputRichBlockExpandableBlockQuotation(null, null);
    }

    public static void constructLegacyRichNull() {
        new RichBlockExpandableBlockQuotation(null);
    }

    public static void constructLegacyRichNulls() {
        new RichBlockExpandableBlockQuotation(null, null);
    }
}