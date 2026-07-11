package com.xzymon.arachne.service.enhance;

import com.xzymon.arachne.model.ListEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDateTime;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class ListEntryEnhancerTest {

    private final ListEntryEnhancer enhancer = ListEntryEnhancer.getInstance();
    private ListEntry entry;

    @BeforeEach
    void setUp() {
        entry = new ListEntry();
    }

    @Nested
    @DisplayName("setDate")
    class SetDate {

        @Test
        @DisplayName("parses Tuesday + December from real-world example")
        void parsesTuesdayDecember() {
            entry.setDateString("wto, 10 gru 2024, 10:57");

            enhancer.enhance(entry);

            assertEquals(LocalDateTime.of(2024, 12, 10, 10, 57), entry.getExtractedDate());
        }

        @Test
        @DisplayName("parses Friday + April from real-world example")
        void parsesFridayApril() {
            entry.setDateString("pią, 17 kwi 2026, 18:23");

            enhancer.enhance(entry);

            assertEquals(LocalDateTime.of(2026, 4, 17, 18, 23), entry.getExtractedDate());
        }

        @ParameterizedTest(name = "month abbreviation ''{0}'' → month {1}")
        @MethodSource("allMonthsProvider")
        @DisplayName("parses all Polish month abbreviations")
        void parsesAllPolishMonthAbbreviations(String abbreviation, int expectedMonth) {
            entry.setDateString("pn, 15 " + abbreviation + " 2024, 12:00");

            enhancer.enhance(entry);

            assertNotNull(entry.getExtractedDate());
            assertEquals(expectedMonth, entry.getExtractedDate().getMonthValue());
        }

        static Stream<Arguments> allMonthsProvider() {
            return Stream.of(
                    Arguments.of("sty",  1),
                    Arguments.of("lut",  2),
                    Arguments.of("mar",  3),
                    Arguments.of("kwi",  4),
                    Arguments.of("maj",  5),
                    Arguments.of("cze",  6),
                    Arguments.of("lip",  7),
                    Arguments.of("sie",  8),
                    Arguments.of("wrz",  9),
                    Arguments.of("paź", 10),
                    Arguments.of("lis", 11),
                    Arguments.of("gru", 12)
            );
        }

        @Test
        @DisplayName("parses single-digit day and single-digit hour (real-world example)")
        void parsesSingleDigitDayAndHour() {
            entry.setDateString("czw, 7 lis 2024, 9:46");

            enhancer.enhance(entry);

            assertEquals(LocalDateTime.of(2024, 11, 7, 9, 46), entry.getExtractedDate());
        }

        @Test
        @DisplayName("parses single-digit day with two-digit hour")
        void parsesSingleDigitDayTwoDigitHour() {
            entry.setDateString("pn, 3 mar 2025, 14:00");

            enhancer.enhance(entry);

            assertEquals(LocalDateTime.of(2025, 3, 3, 14, 0), entry.getExtractedDate());
        }

        @Test
        @DisplayName("parses two-digit day with single-digit hour")
        void parsesTwoDigitDaySingleDigitHour() {
            entry.setDateString("wto, 10 gru 2024, 8:05");

            enhancer.enhance(entry);

            assertEquals(LocalDateTime.of(2024, 12, 10, 8, 5), entry.getExtractedDate());
        }

        @Test
        @DisplayName("leaves extractedDate null when dateString is null")
        void leavesExtractedDateNullWhenDateStringIsNull() {
            entry.setDateString(null);

            enhancer.enhance(entry);

            assertNull(entry.getExtractedDate());
        }

        @Test
        @DisplayName("handles midnight (00:00)")
        void handlesMidnight() {
            entry.setDateString("pn, 01 sty 2024, 00:00");

            enhancer.enhance(entry);

            assertEquals(LocalDateTime.of(2024, 1, 1, 0, 0), entry.getExtractedDate());
        }

        @Test
        @DisplayName("handles end of day (23:59)")
        void handlesEndOfDay() {
            entry.setDateString("pn, 31 gru 2024, 23:59");

            enhancer.enhance(entry);

            assertEquals(LocalDateTime.of(2024, 12, 31, 23, 59), entry.getExtractedDate());
        }
    }

    @Nested
    @DisplayName("setContentLength")
    class SetContentLength {

        @Test
        @DisplayName("sets contentLength to the length of content")
        void setsContentLength() {
            entry.setContent("Hello world");

            enhancer.enhance(entry);

            assertEquals(11, entry.getContentLength());
        }

        @Test
        @DisplayName("sets contentLength to zero for empty content")
        void setsZeroForEmptyContent() {
            entry.setContent("");

            enhancer.enhance(entry);

            assertEquals(0, entry.getContentLength());
        }

        @Test
        @DisplayName("leaves contentLength null when content is null")
        void leavesContentLengthNullWhenContentIsNull() {
            entry.setContent(null);

            enhancer.enhance(entry);

            assertNull(entry.getContentLength());
        }
    }

    @Nested
    @DisplayName("enhanceUrl")
    class EnhanceUrl {
    }

    @Nested
    @DisplayName("enhanceCategory")
    class EnhanceCategory {
    }
}
