package com.netxperts.lms.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Google Drive Service - Handles URL conversions for embedded content
 * This simplified version works with Google Drive shareable links
 * No API credentials required - just use shareable links with "Anyone with the link can view"
 */
@Service
public class GoogleDriveService {

    @Value("${google.drive.folder.id:}")
    private String folderId;

    /**
     * Extract file ID from various Google Drive URL formats
     */
    public String extractDriveId(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        
        // Format: https://drive.google.com/file/d/FILE_ID/view
        if (url.contains("/d/")) {
            int start = url.indexOf("/d/") + 3;
            int end = url.indexOf("/", start);
            if (end == -1) end = url.length();
            return url.substring(start, end);
        }
        
        // Format: https://drive.google.com/open?id=FILE_ID
        if (url.contains("id=")) {
            int start = url.indexOf("id=") + 3;
            int end = url.indexOf("&", start);
            if (end == -1) end = url.length();
            return url.substring(start, end);
        }
        
        // Format: https://docs.google.com/presentation/d/PRESENTATION_ID/edit
        // Format: https://docs.google.com/document/d/DOC_ID/edit
        if (url.contains("docs.google.com") && url.contains("/d/")) {
            int start = url.indexOf("/d/") + 3;
            int end = url.indexOf("/", start);
            if (end == -1) end = url.length();
            return url.substring(start, end);
        }
        
        return url;
    }

    /**
     * Get embed URL for Google Drive files (videos, PDFs, etc.)
     */
    public String getFileEmbedLink(String fileIdOrUrl) {
        String fileId = extractDriveId(fileIdOrUrl);
        if (fileId == null) return null;
        return "https://drive.google.com/file/d/" + fileId + "/preview";
    }

    /**
     * Get embed URL for Google Drive videos
     */
    public String getVideoEmbedLink(String fileIdOrUrl) {
        String fileId = extractDriveId(fileIdOrUrl);
        if (fileId == null) return null;
        return "https://drive.google.com/file/d/" + fileId + "/preview";
    }

    /**
     * Get embed URL for Google Slides presentations
     */
    public String getPptEmbedLink(String fileIdOrUrl) {
        String fileId = extractDriveId(fileIdOrUrl);
        if (fileId == null) return null;
        
        // Check if it's a Google Slides link
        if (fileIdOrUrl != null && fileIdOrUrl.contains("docs.google.com/presentation")) {
            return "https://docs.google.com/presentation/d/" + fileId + "/embed?start=false&loop=false&delayms=3000";
        }
        
        // For PPT files stored in Drive
        return "https://drive.google.com/file/d/" + fileId + "/preview";
    }

    /**
     * Get embed URL for Google Docs
     */
    public String getDocEmbedLink(String fileIdOrUrl) {
        String fileId = extractDriveId(fileIdOrUrl);
        if (fileId == null) return null;
        
        // Check if it's a Google Docs link
        if (fileIdOrUrl != null && fileIdOrUrl.contains("docs.google.com/document")) {
            return "https://docs.google.com/document/d/" + fileId + "/preview";
        }
        
        // For other documents stored in Drive
        return "https://drive.google.com/file/d/" + fileId + "/preview";
    }

    /**
     * Get direct view URL for a file
     */
    public String getFileViewLink(String fileIdOrUrl) {
        String fileId = extractDriveId(fileIdOrUrl);
        if (fileId == null) return fileIdOrUrl;
        return "https://drive.google.com/file/d/" + fileId + "/view";
    }

    /**
     * Get download URL for a file
     */
    public String getFileDownloadLink(String fileIdOrUrl) {
        String fileId = extractDriveId(fileIdOrUrl);
        if (fileId == null) return fileIdOrUrl;
        return "https://drive.google.com/uc?export=download&id=" + fileId;
    }

    /**
     * Convert any Google URL to proper embed format
     */
    public String convertToEmbedUrl(String url) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        
        // YouTube URLs
        if (url.contains("youtube.com") || url.contains("youtu.be")) {
            return convertYouTubeToEmbed(url);
        }
        
        // Google Slides
        if (url.contains("docs.google.com/presentation")) {
            return url.replace("/edit", "/embed").replace("/view", "/embed");
        }
        
        // Google Docs
        if (url.contains("docs.google.com/document")) {
            return url.replace("/edit", "/preview").replace("/view", "/preview");
        }
        
        // Google Drive files
        if (url.contains("drive.google.com")) {
            return url.replace("/view", "/preview").replace("/edit", "/preview");
        }
        
        return url;
    }

    /**
     * Convert YouTube URL to embed format
     */
    private String convertYouTubeToEmbed(String url) {
        String videoId = null;
        
        // Format: https://www.youtube.com/watch?v=VIDEO_ID
        if (url.contains("v=")) {
            int start = url.indexOf("v=") + 2;
            int end = url.indexOf("&", start);
            if (end == -1) end = url.length();
            videoId = url.substring(start, end);
        }
        // Format: https://youtu.be/VIDEO_ID
        else if (url.contains("youtu.be/")) {
            int start = url.indexOf("youtu.be/") + 9;
            int end = url.indexOf("?", start);
            if (end == -1) end = url.length();
            videoId = url.substring(start, end);
        }
        
        if (videoId != null) {
            return "https://www.youtube.com/embed/" + videoId;
        }
        
        return url;
    }

    /**
     * Check if URL is a valid Google Drive/Docs URL
     */
    public boolean isGoogleUrl(String url) {
        if (url == null) return false;
        return url.contains("drive.google.com") || url.contains("docs.google.com");
    }

    /**
     * Check if URL is a YouTube URL
     */
    public boolean isYouTubeUrl(String url) {
        if (url == null) return false;
        return url.contains("youtube.com") || url.contains("youtu.be");
    }
}
