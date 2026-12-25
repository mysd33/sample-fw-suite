package com.example.fw.web.io;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.Assert;
import org.springframework.web.util.UriUtils;

/// レスポンスデータを作成するためのユーティリティメソッドクラス
public class ResponseUtil {

    /// CSVファイルのメディアタイプ
    private static final String MEDIA_TYPE_TEXT_CSV = "text/csv";

    private ResponseUtil() {
    }

    /// PDFファイル用のレスポンスを生成する（InputStream版）
    ///
    /// @param inputStream ダウンロードするPDFファイルの入力ストリーム
    /// @param fileName    ファイル名
    /// @param fileSize    ファイルサイズ
    /// @return レスポンスデータ
    public static ResponseEntity<Resource> createResponseForPDF(final InputStream inputStream,
        final String fileName,
        final long fileSize) {
        Assert.notNull(inputStream, "inputStreamがnullです。");
        Assert.hasText(fileName, "fileNameが空です。");
        Assert.isTrue(fileSize > 0, "fileSizeは0より大きい値である必要があります。");
        // CustomInputStreamResourceを使用
        Resource reportResource = new CustomInputStreamResource(inputStream, fileSize);
        return createResponse(MediaType.APPLICATION_PDF, reportResource, fileName);
    }

    /// PDFファイル用のレスポンスを生成する（File版）
    ///
    /// @param file ダウンロードするPDFファイル
    /// @return レスポンスデータ
    public static ResponseEntity<Resource> createResponseForPDF(final File file) {
        return createResponseForPDF(file, file.getName());
    }

    /// PDFファイル用のレスポンスを生成する（File版）
    ///
    /// @param file     ダウンロードするPDFファイル
    /// @param fileName ファイル名
    /// @return レスポンスデータ
    public static ResponseEntity<Resource> createResponseForPDF(final File file,
        final String fileName) {
        Assert.notNull(file, "fileがnullです。");
        Assert.isTrue(file.exists(), "fileが存在しません。");
        Assert.hasText(fileName, "fileNameが空です。");
        // FileSystemResourceを使用
        Resource reportResource = new FileSystemResource(file);
        return createResponse(MediaType.APPLICATION_PDF, reportResource, fileName);
    }


    /// PDFファイル用のレスポンスを生成する（Path版）
    ///
    /// @param filePath ダウンロードするPDFファイルのパス
    /// @return レスポンスデータ
    public static ResponseEntity<Resource> createResponseForPDF(final Path filePath) {
        Assert.notNull(filePath, "filePathがnullです。");
        Assert.isTrue(Files.exists(filePath), "filePathが存在しません。");
        // FileSystemResourceを使用
        Resource reportResource = new FileSystemResource(filePath);
        return createResponse(MediaType.APPLICATION_PDF, reportResource,
            filePath.getFileName().toString());
    }

    /// CSVファイル用のレスポンスを生成する（InputStream版）
    ///
    /// @param inputStream ダウンロードするCSVファイルの入力ストリーム
    /// @param fileName    ファイル名
    /// @param fileSize    ファイルサイズ
    /// @return レスポンスデータ
    public static ResponseEntity<Resource> createResponseForCSV(final InputStream inputStream,
        final String fileName,
        final long fileSize) {
        Assert.notNull(inputStream, "inputStreamがnullです。");
        Assert.hasText(fileName, "fileNameが空です。");
        Assert.isTrue(fileSize > 0, "fileSizeは0より大きい値である必要があります。");
        // CustomInputStreamResourceを使用
        Resource csvResource = new CustomInputStreamResource(inputStream, fileSize);
        return createResponse(MediaType.parseMediaType(MEDIA_TYPE_TEXT_CSV),
            csvResource, fileName);
    }

    /// CSVファイル用のレスポンスを生成する（File版）
    ///
    /// @param file ダウンロードするCSVファイル
    /// @return レスポンスデータ
    public static ResponseEntity<Resource> createResponseForCSV(final File file) {
        return createResponseForCSV(file, file.getName());
    }

    /// CSVファイル用のレスポンスを生成する（File版）
    ///
    /// @param file     ダウンロードするCSVファイル
    /// @param fileName ファイル名
    /// @return レスポンスデータ
    public static ResponseEntity<Resource> createResponseForCSV(final File file,
        final String fileName) {
        Assert.notNull(file, "fileがnullです。");
        Assert.isTrue(file.exists(), "fileが存在しません。");
        Assert.hasText(fileName, "fileNameが空です。");
        // FileSystemResourceを使用
        Resource csvResource = new FileSystemResource(file);
        return createResponse(MediaType.parseMediaType(MEDIA_TYPE_TEXT_CSV),
            csvResource, fileName);
    }

    /// CSVファイル用のレスポンスを生成する（Path版）
    ///
    /// @param filePath ダウンロードするCSVファイルのパス
    /// @return レスポンスデータ
    public static ResponseEntity<Resource> createResponseForCSV(final Path filePath) {
        Assert.notNull(filePath, "filePathがnullです。");
        Assert.isTrue(Files.exists(filePath), "filePathが存在しません。");
        // FileSystemResourceを使用
        Resource csvResource = new FileSystemResource(filePath);
        return createResponse(MediaType.parseMediaType(MEDIA_TYPE_TEXT_CSV),
            csvResource, filePath.getFileName().toString());
    }

    /// ダウンロードファイル用のレスポンスを生成する
    ///
    /// @param mediaType メディアタイプ
    /// @param resource  ダウンロードするファイルのリソース
    /// @param fileName  ファイル名
    /// @return レスポンスデータ
    private static ResponseEntity<Resource> createResponse(final MediaType mediaType,
        final Resource resource,
        final String fileName) {

        var sanitizedFileName = sanitizeFileName(fileName);

        return ResponseEntity.ok()//
            .contentType(mediaType)//
            .cacheControl(CacheControl.noCache())//
            .header(HttpHeaders.CONTENT_DISPOSITION, //
                ContentDisposition.attachment()//
                    .filename(encodeUtf8(sanitizedFileName))//
                    .build().toString())//
            .body(resource);
    }

    /// パストラバーサル対策として、ファイル名の文字を置換する
    private static String sanitizeFileName(final String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        // 制御文字を除去
        String sanitizedFileName = fileName.replaceAll("[\\p{Cntrl}]", "");
        // パス区切り文字(/または\)を含むパス部分を除去し、ファイル名のみを取得する
        sanitizedFileName = sanitizedFileName.replaceAll("[/\\\\]", "");
        // エンコードされたパス区切り文字(%25、%2E、%2F、%5Cの大文字小文字問わず）を含むパス部分を除去し、ファイル名のみを取得する
        sanitizedFileName = sanitizedFileName.replaceAll("(%2[5efEF])", "");
        sanitizedFileName = sanitizedFileName.replaceAll("(%5[cC])", "");
        // 末尾のスペースとピリオドを除去（Windowsでのファイル名の対策）
        sanitizedFileName = StringUtils.stripEnd(sanitizedFileName, " .");
        // ファイル名に使用できない文字を置換
        sanitizedFileName = sanitizedFileName.replaceAll("[:*?\"<>|]", "_");
        return sanitizedFileName;
    }


    /// ファイル名をUTF-8でエンコードする
    ///
    /// @param fileName ファイル名
    /// @return エンコードされたファイル名
    private static String encodeUtf8(final String fileName) {
        return UriUtils.encode(fileName, StandardCharsets.UTF_8);
    }
}
