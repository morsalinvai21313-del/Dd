package com.example;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class FileExporter {

    public static class ExportResult {
        public final boolean success;
        public final String filePath;
        public final String message;

        public ExportResult(boolean success, String filePath, String message) {
            this.success = success;
            this.filePath = filePath;
            this.message = message;
        }
    }

    /**
     * Exports XML code to a file in the device's Downloads or Documents directory.
     */
    public static ExportResult exportXmlToFile(Context context, String fileName, String xmlContent) {
        if (fileName == null || fileName.trim().isEmpty()) {
            fileName = "MORSALIN_BG.xml";
        }
        if (!fileName.toLowerCase().endsWith(".xml")) {
            fileName += ".xml";
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "application/xml");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/MorsalinXML");

                Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    try (OutputStream os = context.getContentResolver().openOutputStream(uri)) {
                        if (os != null) {
                            os.write(xmlContent.getBytes());
                            os.flush();
                            return new ExportResult(true, "Downloads/MorsalinXML/" + fileName,
                                    "Saved to Downloads/MorsalinXML/" + fileName);
                        }
                    }
                }
            }

            // Fallback for older devices or if MediaStore insert fails
            File docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            if (docsDir == null) {
                docsDir = context.getFilesDir();
            }
            File file = new File(docsDir, fileName);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(xmlContent.getBytes());
                fos.flush();
            }
            return new ExportResult(true, file.getAbsolutePath(), "Saved to " + file.getName());

        } catch (Exception e) {
            return new ExportResult(false, null, "Failed to export: " + e.getMessage());
        }
    }
}
