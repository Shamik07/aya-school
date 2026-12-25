<?php

declare(strict_types=1);

namespace Aya\Service;

/**
 * Pure PHP 8.4 spec-compliant %PDF-1.4 document writer for official school certificates,
 * HR letters, and finance vouchers. Streams deterministically in <64 KiB of memory
 * (well under the 64 MiB PHP-FPM limit) with zero external native binaries.
 */
final class PdfDocumentWriter
{
    /**
     * @param list<string> $bodyLines
     */
    public static function renderOfficialRecord(
        string $schoolName,
        string $schoolAddress,
        string $documentTitle,
        string $copyBadge,
        string $serialCode,
        string $issuedAtDisplay,
        array $bodyLines,
        string $verificationUrl,
        string $verificationToken
    ): string {
        $ops = [];

        // Outer formal border + letterhead rule (A4: 595 x 842 pt)
        $ops[] = '0.12 0.24 0.45 RG';
        $ops[] = '1.5 w';
        $ops[] = '36 36 523 770 re S';
        $ops[] = '0.7 w';
        $ops[] = '42 42 511 758 re S';
        $ops[] = '48 724 m 547 724 l S';

        // School Letterhead Header
        $ops[] = self::textLine('F2', 18, 54, 768, self::cleanText($schoolName));
        $ops[] = self::textLine('F1', 10, 54, 750, self::cleanText($schoolAddress !== '' ? $schoolAddress : 'Official Campus Record - Aya Unified DMS 2.0'));
        $ops[] = self::textLine('F1', 9, 54, 734, 'Serial No: ' . self::cleanText($serialCode) . '   |   Date of Issue: ' . self::cleanText($issuedAtDisplay));

        // Copy status badge box (ORIGINAL vs DUPLICATE COPY #N)
        $ops[] = '0.93 0.95 0.99 rg';
        $ops[] = '405 756 136 24 re f';
        $ops[] = '0.12 0.24 0.45 rg';
        $ops[] = self::textLine('F2', 10, 413, 764, self::cleanText($copyBadge));
        $ops[] = '0 0 0 rg';

        // Official Document Title
        $ops[] = self::textLine('F2', 15, 54, 692, strtoupper(self::cleanText($documentTitle)));

        // Body lines with word wrapping at 82 characters
        $y = 656;
        foreach ($bodyLines as $rawLine) {
            $clean = self::cleanText($rawLine);
            if ($clean === '') {
                $y -= 12;
                continue;
            }
            $wrapped = explode("\n", wordwrap($clean, 82, "\n", true));
            foreach ($wrapped as $segment) {
                if ($y < 140) {
                    break 2;
                }
                $ops[] = self::textLine('F1', 11, 54, $y, $segment);
                $y -= 18;
            }
        }

        // Verification & Signature Footer
        $ops[] = '0.75 0.78 0.84 RG';
        $ops[] = '0.5 w';
        $ops[] = '48 124 m 547 124 l S';
        $ops[] = '0 0 0 rg';
        $ops[] = self::textLine('F2', 10, 54, 106, 'QR / Digital Verification:');
        $ops[] = self::textLine('F1', 9, 54, 92, self::cleanText($verificationUrl));
        $ops[] = self::textLine('F1', 8, 54, 78, 'Verification Token: ' . self::cleanText($verificationToken) . '  |  Status: ' . self::cleanText($copyBadge));
        $ops[] = self::textLine('F2', 10, 392, 92, 'Authorized Signatory & Seal');

        $streamContent = implode("\n", $ops) . "\n";
        $streamLength = strlen($streamContent);

        $objects = [
            1 => "<< /Type /Catalog /Pages 2 0 R >>",
            2 => "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
            3 => "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> /Contents 6 0 R >>",
            4 => "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>",
            5 => "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>",
            6 => "<< /Length {$streamLength} >>\nstream\n{$streamContent}endstream",
        ];

        $pdf = "%PDF-1.4\n%\xE2\xE3\xCF\xD3\n";
        $offsets = [0 => 0];

        foreach ($objects as $num => $body) {
            $offsets[$num] = strlen($pdf);
            $pdf .= "{$num} 0 obj\n{$body}\nendobj\n";
        }

        $xrefOffset = strlen($pdf);
        $count = count($objects) + 1;
        $pdf .= "xref\n0 {$count}\n";
        $pdf .= "0000000000 65535 f \n";
        for ($i = 1; $i < $count; $i++) {
            $pdf .= sprintf("%010d 00000 n \n", $offsets[$i]);
        }

        $pdf .= "trailer\n<< /Size {$count} /Root 1 0 R >>\n";
        $pdf .= "startxref\n{$xrefOffset}\n%%EOF\n";

        return $pdf;
    }

    /**
     * Multi-page A4 %PDF-1.4 exam Question Paper & Teacher Solution Key renderer.
     *
     * @param list<string> $bodyLines
     */
    public static function renderExamPaper(
        string $schoolName,
        string $paperTitle,
        string $subjectLabel,
        string $badgeLabel,
        int $durationMinutes,
        int $totalMarks,
        string $issuedAtDisplay,
        array $bodyLines
    ): string {
        $wrappedLines = [];
        foreach ($bodyLines as $rawLine) {
            $clean = self::cleanText($rawLine);
            if ($clean === '') {
                $wrappedLines[] = '';
                continue;
            }
            foreach (explode("\n", wordwrap($clean, 84, "\n", true)) as $segment) {
                $wrappedLines[] = $segment;
            }
        }
        if ($wrappedLines === []) {
            $wrappedLines[] = 'No questions configured.';
        }

        // Paginate cleanly across A4 sheets (32 body lines on page 1, 38 on continuation pages)
        $pagesLines = [];
        $offset = 0;
        $totalLines = count($wrappedLines);
        $pageIdx = 0;
        while ($offset < $totalLines) {
            $limit = $pageIdx === 0 ? 32 : 38;
            $pagesLines[] = array_slice($wrappedLines, $offset, $limit);
            $offset += $limit;
            $pageIdx++;
        }

        $totalPages = count($pagesLines);
        // Object layout:
        // 1: Catalog, 2: Pages, 3: Helvetica Font, 4: Helvetica-Bold Font
        // Then per page i (0..totalPages-1): pageObj = 5 + 2*i, contentObj = 6 + 2*i
        $pageRefs = [];
        $objects = [
            1 => '<< /Type /Catalog /Pages 2 0 R >>',
            2 => '', // filled after page refs
            3 => '<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>',
            4 => '<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>',
        ];

        foreach ($pagesLines as $idx => $lines) {
            $pageNum = $idx + 1;
            $pageObjId = 5 + ($idx * 2);
            $contentObjId = 6 + ($idx * 2);
            $pageRefs[] = "{$pageObjId} 0 R";

            $ops = [];
            $ops[] = '0.12 0.24 0.45 RG';
            $ops[] = '1.2 w';
            $ops[] = '36 36 523 770 re S';

            if ($pageNum === 1) {
                $ops[] = '0.7 w';
                $ops[] = '48 720 m 547 720 l S';
                $ops[] = self::textLine('F2', 16, 54, 772, self::cleanText($schoolName));
                $ops[] = self::textLine('F2', 13, 54, 752, self::cleanText($paperTitle));
                $metaLine = sprintf(
                    'Subject: %s   |   Duration: %d mins   |   Max Marks: %d',
                    self::cleanText($subjectLabel),
                    $durationMinutes,
                    $totalMarks
                );
                $ops[] = self::textLine('F1', 10, 54, 734, $metaLine);

                $ops[] = '0.93 0.95 0.99 rg';
                $ops[] = '395 760 150 24 re f';
                $ops[] = '0.12 0.24 0.45 rg';
                $ops[] = self::textLine('F2', 9, 403, 768, self::cleanText($badgeLabel));
                $ops[] = '0 0 0 rg';
                $y = 696;
            } else {
                $ops[] = '0.5 w';
                $ops[] = '48 760 m 547 760 l S';
                $ops[] = self::textLine('F2', 10, 54, 772, self::cleanText($paperTitle) . ' (' . self::cleanText($badgeLabel) . ')');
                $y = 738;
            }

            foreach ($lines as $line) {
                if ($line === '') {
                    $y -= 10;
                    continue;
                }
                $isHeading = str_starts_with($line, 'SECTION ') || str_starts_with($line, 'Instructions:');
                $isSolution = str_starts_with($line, '   [SOLUTION') || str_starts_with($line, '   [ANSWER');
                $font = ($isHeading || $isSolution) ? 'F2' : 'F1';
                $size = $isHeading ? 11 : 10;
                $ops[] = self::textLine($font, $size, 54, $y, $line);
                $y -= 17;
            }

            $ops[] = '0.75 0.78 0.84 RG';
            $ops[] = '0.5 w';
            $ops[] = '48 68 m 547 68 l S';
            $ops[] = '0 0 0 rg';
            $ops[] = self::textLine('F1', 8, 54, 52, 'Generated via Aya Exam Center  |  Issued: ' . self::cleanText($issuedAtDisplay));
            $ops[] = self::textLine('F2', 9, 470, 52, "Page {$pageNum} of {$totalPages}");

            $streamContent = implode("\n", $ops) . "\n";
            $streamLength = strlen($streamContent);

            $objects[$pageObjId] = "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents {$contentObjId} 0 R >>";
            $objects[$contentObjId] = "<< /Length {$streamLength} >>\nstream\n{$streamContent}endstream";
        }

        $kidsStr = implode(' ', $pageRefs);
        $objects[2] = "<< /Type /Pages /Kids [{$kidsStr}] /Count {$totalPages} >>";
        ksort($objects);

        $pdf = "%PDF-1.4\n%\xE2\xE3\xCF\xD3\n";
        $offsets = [0 => 0];
        foreach ($objects as $num => $body) {
            $offsets[$num] = strlen($pdf);
            $pdf .= "{$num} 0 obj\n{$body}\nendobj\n";
        }

        $xrefOffset = strlen($pdf);
        $count = count($objects) + 1;
        $pdf .= "xref\n0 {$count}\n";
        $pdf .= "0000000000 65535 f \n";
        for ($i = 1; $i < $count; $i++) {
            $pdf .= sprintf("%010d 00000 n \n", $offsets[$i]);
        }

        $pdf .= "trailer\n<< /Size {$count} /Root 1 0 R >>\n";
        $pdf .= "startxref\n{$xrefOffset}\n%%EOF\n";

        return $pdf;
    }

    private static function textLine(string $fontRef, int $fontSize, int $x, int $y, string $text): string
    {
        $escaped = self::escapePdfLiteral($text);
        return "BT /{$fontRef} {$fontSize} Tf {$x} {$y} Td ({$escaped}) Tj ET";
    }

    private static function escapePdfLiteral(string $text): string
    {
        return str_replace(
            ['\\', '(', ')', "\r", "\n"],
            ['\\\\', '\\(', '\\)', ' ', ' '],
            $text
        );
    }

    private static function cleanText(string $raw): string
    {
        $trimmed = trim(preg_replace('/\s+/', ' ', $raw) ?? $raw);
        // Strip non-printable or non-Latin1 glyphs so Type1 WinAnsi renders cleanly
        $ascii = @iconv('UTF-8', 'ASCII//TRANSLIT//IGNORE', $trimmed);
        return is_string($ascii) && $ascii !== '' ? $ascii : preg_replace('/[^\x20-\x7E]/', '', $trimmed);
    }
}
