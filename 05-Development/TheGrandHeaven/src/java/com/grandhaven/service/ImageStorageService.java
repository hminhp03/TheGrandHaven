package com.grandhaven.service;

import java.io.IOException;
import java.io.InputStream;

/**
 * Lưu ảnh công khai do người quản trị tải lên.
 *
 * Layer: Service
 * Module: 1
 * UC: UC04
 * BR: BR-03
 * @author TheGrandHaven Team
 */
public interface ImageStorageService {

    String storePublicImage(InputStream content, String contentType, long size, String webRootPath)
            throws IOException;
}
