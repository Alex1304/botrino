/*
 * This file is part of the Botrino project and is licensed under the MIT license.
 *
 * Copyright (c) 2027 Alexandre Miranda
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package botrino.interaction.grammar;

import discord4j.core.object.command.ApplicationCommandOption;
import discord4j.core.object.entity.Attachment;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ChatInputCommandGrammarTest {

    public static final class AttachmentOptions {
        @ChatInputCommandGrammar.Option(
                type = ApplicationCommandOption.Type.ATTACHMENT,
                name = "file",
                description = "A file",
                fileTypes = {"image", ".pdf"}
        )
        public Attachment file;
    }

    public static final class StringWithFileTypes {
        @ChatInputCommandGrammar.Option(
                type = ApplicationCommandOption.Type.STRING,
                name = "name",
                description = "A name",
                fileTypes = {"image"}
        )
        public String name;
    }

    public static final class AttachmentWithoutFileTypes {
        @ChatInputCommandGrammar.Option(
                type = ApplicationCommandOption.Type.ATTACHMENT,
                name = "file",
                description = "A file"
        )
        public Attachment file;
    }

    @Test
    public void toOptionsEmitsFileTypesForAttachment() {
        final var options = ChatInputCommandGrammar.of(AttachmentOptions.class).toOptions();
        assertEquals(1, options.size());
        assertEquals(List.of("image", ".pdf"), options.get(0).fileTypes().get());
    }

    @Test
    public void toOptionsDoesNotEmitFileTypesForNonAttachment() {
        final var options = ChatInputCommandGrammar.of(StringWithFileTypes.class).toOptions();
        assertEquals(1, options.size());
        assertTrue(options.get(0).fileTypes().isAbsent());
    }

    @Test
    public void toOptionsDoesNotEmitEmptyFileTypes() {
        final var options = ChatInputCommandGrammar.of(AttachmentWithoutFileTypes.class).toOptions();
        assertEquals(1, options.size());
        assertTrue(options.get(0).fileTypes().isAbsent());
    }
}
