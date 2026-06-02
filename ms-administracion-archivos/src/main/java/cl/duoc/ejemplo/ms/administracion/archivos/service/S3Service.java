package cl.duoc.ejemplo.ms.administracion.archivos.service;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import io.awspring.cloud.s3.S3Resource;
import io.awspring.cloud.s3.S3Template;

@Service
public class S3Service {

    @Autowired
    private S3Template s3Template;

    // Subir o reemplazar archivo
    public String uploadFile(String bucketName, String key, MultipartFile file) throws IOException {
        s3Template.upload(bucketName, key, file.getInputStream());
        return "Archivo subido exitosamente a S3: " + key;
    }

    // Descargar archivo
    public S3Resource downloadFile(String bucketName, String key) {
        return s3Template.download(bucketName, key);
    }

    // Eliminar archivo
    public String deleteFile(String bucketName, String key) {
        s3Template.deleteObject(bucketName, key);
        return "Archivo eliminado de S3: " + key;
    }
}