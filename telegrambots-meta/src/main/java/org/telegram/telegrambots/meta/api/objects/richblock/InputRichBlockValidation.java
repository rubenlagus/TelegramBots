package org.telegram.telegrambots.meta.api.objects.richblock;

import org.telegram.telegrambots.meta.api.interfaces.BotApiObject;
import org.telegram.telegrambots.meta.exceptions.TelegramApiValidationException;

import java.util.List;

final class InputRichBlockValidation {
    private InputRichBlockValidation() {
    }

    static void validateBlocks(List<InputRichBlock> blocks, BotApiObject parent) throws TelegramApiValidationException {
        if (blocks == null) {
            throw new TelegramApiValidationException("Block contents cannot be null", parent);
        }
        for (InputRichBlock block : blocks) {
            if (block == null) {
                throw new TelegramApiValidationException("Block content cannot be null", parent);
            }
            block.validate();
        }
    }
}