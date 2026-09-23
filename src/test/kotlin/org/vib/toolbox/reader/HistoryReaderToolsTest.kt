package org.vib.toolbox.reader

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class HistoryReaderToolsTest {

    @Test
    fun `should return text between start and end`() {
        val reader = HistoryReader.ofBuffered("aaa START value END bbb")

        val result = reader.readBetween("START", "END")

        assertEquals(" value ", result)
    }

    @Test
    fun `should return null when end marker is not found`() {
        val reader = HistoryReader.ofBuffered("aaa START value")

        val result = reader.readBetween("START", "END")

        assertNull(result)
    }

    @Test
    fun `should move position after end when matchPosition is AFTER`() {
        val reader = HistoryReader.ofBuffered("START value END next")

        val result = reader.readBetween(
            start = "START",
            end = "END",
            matchPosition = MatchPosition.AFTER
        )

        assertEquals(" value ", result)
        assertEquals(" next", reader.readRemaining())
    }

    @Test
    fun `should keep position before end when matchPosition is BEFORE`() {
        val reader = HistoryReader.ofBuffered("START value END next")

        val result = reader.readBetween(
            start = "START",
            end = "END",
            matchPosition = MatchPosition.BEFORE
        )

        assertEquals(" value ", result)
        assertEquals("END next", reader.readRemaining())
    }

    @Test
    fun `should return empty string when markers are adjacent`() {
        val reader = HistoryReader.ofBuffered("STARTEND")

        val result = reader.readBetween("START", "END")

        assertEquals("", result)
    }

    @Test
    fun `should respect readLimit`() {
        val reader = HistoryReader.ofBuffered("START 123456789 END")

        val result = reader.readBetween(
            start = "START",
            end = "END",
            readLimit = IHistoryReader.ReadLimit(5)
        )

        assertNull(result)
    }

    @Test
    fun `should use first end marker after start`() {
        val reader = HistoryReader.ofBuffered("START value END other END")

        val result = reader.readBetween("START", "END")

        assertEquals(" value ", result)
    }


        @Test
        fun `should return all remaining text`() {
            val reader = HistoryReader.ofBuffered("abc")

            assertEquals("abc", reader.readRemaining())
        }

        @Test
        fun `should return remaining text from current position`() {
            val reader = HistoryReader.ofBuffered("abcdef")

            reader.goForward(2)

            assertEquals("cdef", reader.readRemaining())
        }

        @Test
        fun `should return null when no text remains`() {
            val reader = HistoryReader.ofBuffered("abc")

            reader.goForward(3)

            assertEquals(reader.readRemaining(), "")
        }

        @Test
        fun `should consume remaining content`() {
            val reader = HistoryReader.ofBuffered("abcdef")

            val result = reader.readRemaining()

            assertEquals("abcdef", result)
            assertFalse(reader.hasNext())
        }

        @Test
        fun `should return single remaining character`() {
            val reader = HistoryReader.ofBuffered("abc")

            reader.goForward(2)

            assertEquals("c", reader.readRemaining())
        }

        @Test
        fun `should return empty result after second invocation`() {
            val reader = HistoryReader.ofBuffered("abc")

            assertEquals("abc", reader.readRemaining())
            assertEquals(reader.readRemaining(), "")
        }

}