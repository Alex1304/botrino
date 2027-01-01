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
package botrino.api.util;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MarkdownTest {

    @Test
    public void headingHasSpaceAfterHashes() {
        assertEquals("# title", Markdown.heading(1, "title"));
        assertEquals("## title", Markdown.heading(2, "title"));
        assertEquals("### title", Markdown.heading(3, "title"));
    }

    @Test
    public void subtextStartsWithDashHashSpace() {
        assertEquals("-# note", Markdown.subtext("note"));
    }

    @Test
    public void listsAndIndentedForms() {
        assertEquals("- item", Markdown.bullet("item"));
        assertEquals("1. item", Markdown.numbered("item"));
        assertEquals("  - item", Markdown.indentedBullet("item"));
        assertEquals("  1. item", Markdown.indentedNumbered("item"));
    }

    @Test
    public void quoteRestOfMessagePrefixesOnce() {
        assertEquals(">>> first\nsecond", Markdown.quoteRestOfMessage("first\nsecond"));
    }

    @Test
    public void quotePrefixesEachNonBlankLine() {
        assertEquals("> a\n\n> b", Markdown.quote("a\n\nb"));
    }

    @Test
    public void timestampUsesEpochSecondAndStyle() {
        final var instant = Instant.ofEpochSecond(1_700_000_000L);
        assertEquals('t', Markdown.TimestampStyle.SHORT_TIME.character());
        assertEquals("<t:1700000000:t>", Markdown.timestamp(instant, Markdown.TimestampStyle.SHORT_TIME));
        assertEquals('T', Markdown.TimestampStyle.MEDIUM_TIME.character());
        assertEquals("<t:1700000000:T>", Markdown.timestamp(instant, Markdown.TimestampStyle.MEDIUM_TIME));
        assertEquals('d', Markdown.TimestampStyle.SHORT_DATE.character());
        assertEquals("<t:1700000000:d>", Markdown.timestamp(instant, Markdown.TimestampStyle.SHORT_DATE));
        assertEquals('D', Markdown.TimestampStyle.LONG_DATE.character());
        assertEquals("<t:1700000000:D>", Markdown.timestamp(instant, Markdown.TimestampStyle.LONG_DATE));
        assertEquals('f', Markdown.TimestampStyle.LONG_DATE_SHORT_TIME.character());
        assertEquals("<t:1700000000:f>", Markdown.timestamp(instant, Markdown.TimestampStyle.LONG_DATE_SHORT_TIME));
        assertEquals('F', Markdown.TimestampStyle.FULL_DATE_SHORT_TIME.character());
        assertEquals("<t:1700000000:F>", Markdown.timestamp(instant, Markdown.TimestampStyle.FULL_DATE_SHORT_TIME));
        assertEquals('s', Markdown.TimestampStyle.SHORT_DATE_SHORT_TIME.character());
        assertEquals("<t:1700000000:s>", Markdown.timestamp(instant, Markdown.TimestampStyle.SHORT_DATE_SHORT_TIME));
        assertEquals('S', Markdown.TimestampStyle.SHORT_DATE_MEDIUM_TIME.character());
        assertEquals("<t:1700000000:S>", Markdown.timestamp(instant, Markdown.TimestampStyle.SHORT_DATE_MEDIUM_TIME));
        assertEquals('R', Markdown.TimestampStyle.RELATIVE_TIME.character());
        assertEquals("<t:1700000000:R>", Markdown.timestamp(instant, Markdown.TimestampStyle.RELATIVE_TIME));
    }

    @Test
    public void bold() {
        assertEquals("**text**", Markdown.bold("text"));
    }

    @Test
    public void italicStarForm() {
        assertEquals("*text*", Markdown.italic("text", true));
    }

    @Test
    public void italicUnderscoreForm() {
        assertEquals("_text_", Markdown.italic("text", false));
    }

    @Test
    public void underline() {
        assertEquals("__text__", Markdown.underline("text"));
    }

    @Test
    public void strikethrough() {
        assertEquals("~~text~~", Markdown.strikethrough("text"));
    }

    @Test
    public void spoiler() {
        assertEquals("||text||", Markdown.spoiler("text"));
    }

    @Test
    public void inlineCode() {
        assertEquals("`text`", Markdown.code("text"));
    }

    @Test
    public void codeBlockWithLanguage() {
        assertEquals("```java\ntext\n```\n", Markdown.codeBlock("text", "java"));
    }

    @Test
    public void codeBlockWithoutLanguage() {
        assertEquals("```\ntext\n```\n", Markdown.codeBlock("text"));
    }

    @Test
    public void maskedLink() {
        assertEquals("[text](url)", Markdown.maskedLink("text", "url"));
    }
}
