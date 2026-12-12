package org.example.com619.com619controller.policy;

/**
 * Reads the orientation tag (0x0112) from a JPEG's EXIF block, so {@link ImageMetadataStripper}
 * can turn the pixels before the metadata is thrown away.
 */
final class JpegExifOrientation {

    /** Orientation meaning "already upright", used when there is no readable tag. */
    static final int UPRIGHT = 1;

    private static final int ORIENTATION_TAG = 0x0112;
    private static final int MARKER_APP1 = 0xE1;
    private static final int MARKER_START_OF_SCAN = 0xDA;
    private static final int MARKER_END_OF_IMAGE = 0xD9;
    private static final byte[] EXIF_HEADER = {'E', 'x', 'i', 'f', 0, 0};

    private JpegExifOrientation() {
    }

    /**
     * @return the orientation (1-8), or {@value #UPRIGHT} if the file has no valid orientation tag
     */
    static int read(byte[] jpeg) {
        try {
            int offset = 2; // after the start-of-image marker
            while (offset + 4 <= jpeg.length && (jpeg[offset] & 0xFF) == 0xFF) {
                int marker = jpeg[offset + 1] & 0xFF;
                if (marker == MARKER_START_OF_SCAN || marker == MARKER_END_OF_IMAGE) {
                    return UPRIGHT; // image data starts: no more metadata segments
                }
                int length = readShort(jpeg, offset + 2, true); // includes the two length bytes
                if (length < 2) {
                    return UPRIGHT;
                }
                int body = offset + 4;
                if (marker == MARKER_APP1 && startsWith(jpeg, body, EXIF_HEADER)) {
                    int orientation = readTiffOrientation(jpeg, body + EXIF_HEADER.length, offset + 2 + length);
                    return orientation >= 1 && orientation <= 8 ? orientation : UPRIGHT;
                }
                offset += 2 + length;
            }
        } catch (IndexOutOfBoundsException e) {
            // Truncated or malformed EXIF block: treat the photo as upright.
        }
        return UPRIGHT;
    }

    /** Looks the orientation tag up in the first image directory (IFD0) of the TIFF block. */
    private static int readTiffOrientation(byte[] data, int tiff, int end) {
        boolean bigEndian;
        if (data[tiff] == 'M' && data[tiff + 1] == 'M') {
            bigEndian = true;
        } else if (data[tiff] == 'I' && data[tiff + 1] == 'I') {
            bigEndian = false;
        } else {
            return UPRIGHT;
        }
        int directory = tiff + readInt(data, tiff + 4, bigEndian);
        if (directory < tiff || directory + 2 > end) {
            return UPRIGHT;
        }
        int entries = readShort(data, directory, bigEndian);
        for (int i = 0; i < entries; i++) {
            int entry = directory + 2 + i * 12;
            if (entry + 12 > end) {
                break;
            }
            if (readShort(data, entry, bigEndian) == ORIENTATION_TAG) {
                return readShort(data, entry + 8, bigEndian);
            }
        }
        return UPRIGHT;
    }

    private static int readShort(byte[] data, int offset, boolean bigEndian) {
        int first = data[offset] & 0xFF;
        int second = data[offset + 1] & 0xFF;
        return bigEndian ? (first << 8) | second : (second << 8) | first;
    }

    private static int readInt(byte[] data, int offset, boolean bigEndian) {
        int high = readShort(data, bigEndian ? offset : offset + 2, bigEndian);
        int low = readShort(data, bigEndian ? offset + 2 : offset, bigEndian);
        return (high << 16) | low;
    }

    private static boolean startsWith(byte[] data, int offset, byte[] prefix) {
        if (offset + prefix.length > data.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if (data[offset + i] != prefix[i]) {
                return false;
            }
        }
        return true;
    }
}
