package ru.championship.joinreal.file.model;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ImageContentType {
    IMAGE_JPEG("image/jpeg"),
    IMAGE_PNG("image/png"),
    IMAGE_GIF("image/gif"),
    IMAGE_WEBP("image/webp");

    public final String mimeType;

    public static ImageContentType fromMimeType(String mimeType) {
        for (ImageContentType type : values()) {
            if (type.mimeType.equals(mimeType)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unsupported image type: " + mimeType);
    }
}
