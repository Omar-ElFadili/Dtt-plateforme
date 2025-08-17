package com.product.dttProcuct.controller;

import com.product.dttProcuct.dto.ImageDto;
import com.product.dttProcuct.dto.ResponseDto;
import com.product.dttProcuct.service.ftp.FtpService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("api/ftp")
public class ImageController {

    public final FtpService ftpService;
    public ImageController(FtpService ftpService) {
        this.ftpService = ftpService;
    }

    @PostMapping("/upload")
    public ResponseEntity<ResponseDto> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(
                    new ResponseDto("Le fichier est vide", HttpStatus.BAD_REQUEST.value()));
        }

        String fileName = ftpService.uploadFile(file);

        if (fileName != null) {
            return ResponseEntity.ok(
                    new ResponseDto("Fichier téléchargé avec succès", fileName, HttpStatus.OK.value()));
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseDto("Erreur lors du téléchargement", HttpStatus.INTERNAL_SERVER_ERROR.value()));
        }
    }

    @GetMapping("/{imageName}")
    public ResponseEntity<ByteArrayResource> getImage(@PathVariable String imageName) {

        byte[] imageBytes = ftpService.getImageBytes(imageName);

        if (imageBytes == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        ByteArrayResource resource = new ByteArrayResource(imageBytes);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        headers.setContentLength(imageBytes.length);

        return new ResponseEntity<>(resource, headers, HttpStatus.OK);
    }

    @GetMapping("/images")
    public ResponseEntity<List<ImageDto>> getAllImages() {
        List<ImageDto> images = ftpService.listImagesWithContent();
        if (images.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(images);
    }

    @PutMapping("/update/{filename}")
    public ResponseEntity<ResponseDto> updateFile(@PathVariable String filename, @RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ResponseDto("Le fichier est vide", HttpStatus.BAD_REQUEST.value()));
        }

        try {
            // Supprimer d'abord l'ancien fichier
            boolean deleted = ftpService.deleteFile(filename);
            if (!deleted) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ResponseDto("Fichier à mettre à jour non trouvé"));
            }

            // Puis uploader le nouveau fichier
            String fileUploaded = ftpService.uploadFile(file);
            if (fileUploaded.isEmpty()) {
                return ResponseEntity.ok(new ResponseDto("Fichier mis à jour avec succès", fileUploaded, HttpStatus.OK.value()));
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ResponseDto("Échec de la mise à jour du fichier."));
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ResponseDto("Erreur lors de la mise à jour du fichier: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value()));
        }
    }

    @DeleteMapping("/delete/{filename}")
    public ResponseEntity<ResponseDto> deleteFile(@PathVariable String filename) {
        try {
            boolean deleted = ftpService.deleteFile(filename);
            if (deleted) {
                return ResponseEntity.ok(new ResponseDto("Fichier supprimé avec succès", HttpStatus.OK.value()));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ResponseDto("Fichier non trouvé"));
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ResponseDto("Erreur lors de la suppression du fichier: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value()));
        }
    }
}