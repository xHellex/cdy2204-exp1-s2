package cl.duoc.ejemplo.ms.administracion.archivos.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import cl.duoc.ejemplo.ms.administracion.archivos.service.S3Service;
import io.awspring.cloud.s3.S3Resource;

@RestController
@RequestMapping("/s3")
public class S3Controller {

    @Autowired
    private S3Service s3Service;

    // 1. POST para subir archivo
    @PostMapping("/{bucketName}/object")
    public ResponseEntity<String> uploadObject(
            @PathVariable String bucketName,
            @RequestParam("file") MultipartFile file) {
        
        try {
            String key = file.getOriginalFilename();
            String response = s3Service.uploadFile(bucketName, key, file);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Error al subir: " + e.getMessage());
        }
    }

    // 2. GET para descargar archivo
    @GetMapping("/{bucketName}/object")
    public ResponseEntity<Resource> downloadObject(
            @PathVariable String bucketName,
            @RequestParam("key") String key) throws IOException {
        
        S3Resource s3Resource = s3Service.downloadFile(bucketName, key);
        
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + s3Resource.getFilename() + "\"")
                .body(new InputStreamResource(s3Resource.getInputStream()));
    }

    // 3. DELETE para borrar archivo
    @DeleteMapping("/{bucketName}/object")
    public ResponseEntity<String> deleteObject(
            @PathVariable String bucketName,
            @RequestParam("key") String key) {
        
        String response = s3Service.deleteFile(bucketName, key);
        return ResponseEntity.ok(response);
    }
}