package com.panorama.service;

import com.panorama.entity.ImageStorage;
import com.panorama.repository.ImageStorageRepository;
import lombok.RequiredArgsConstructor;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
@RequiredArgsConstructor
public class ImageService {
    
    private final ImageStorageRepository imageStorageRepository;
    
    @Transactional
    public ImageStorage uploadImage(MultipartFile file, String imageType, Integer userId) throws IOException {
        byte[] fileData = file.getBytes();
        
        // 如果是缩略图,进行压缩
        if ("thumbnail".equalsIgnoreCase(imageType)) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Thumbnails.of(file.getInputStream())
                .size(200, 200)
                .outputFormat("jpg")
                .toOutputStream(baos);
            fileData = baos.toByteArray();
        }
        
        ImageStorage.ImageType type;
        try {
            type = ImageStorage.ImageType.valueOf(imageType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("无效的图片类型: " + imageType);
        }
        
        ImageStorage imageStorage = new ImageStorage();
        imageStorage.setFilename(file.getOriginalFilename());
        imageStorage.setFileData(fileData);
        imageStorage.setFileSize(fileData.length);
        imageStorage.setMimeType(file.getContentType());
        imageStorage.setImageType(type);
        imageStorage.setCreatedBy(userId);
        
        return imageStorageRepository.save(imageStorage);
    }
    
    @Transactional
    public ImageStorage saveImageFromBytes(byte[] fileData, String mimeType, String imageType, Integer userId) throws IOException {
        // 如果是缩略图,进行压缩
        if ("thumbnail".equalsIgnoreCase(imageType)) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Thumbnails.of(new java.io.ByteArrayInputStream(fileData))
                .size(200, 200)
                .outputFormat("jpg")
                .toOutputStream(baos);
            fileData = baos.toByteArray();
            mimeType = "image/jpeg";
        }
        
        ImageStorage.ImageType type;
        try {
            type = ImageStorage.ImageType.valueOf(imageType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("无效的图片类型: " + imageType);
        }
        
        ImageStorage imageStorage = new ImageStorage();
        imageStorage.setFilename("base64_upload_" + System.currentTimeMillis() + ".jpg");
        imageStorage.setFileData(fileData);
        imageStorage.setFileSize(fileData.length);
        imageStorage.setMimeType(mimeType);
        imageStorage.setImageType(type);
        imageStorage.setCreatedBy(userId);
        
        return imageStorageRepository.save(imageStorage);
    }
}
