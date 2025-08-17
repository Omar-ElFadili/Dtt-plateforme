package com.product.dttProcuct.service.ftp;

import com.product.dttProcuct.config.FtpClientConfig;
import com.product.dttProcuct.dto.ImageDto;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
public class FtpService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FtpService.class);
    private final FtpClientConfig config;

    public FtpService(FtpClientConfig config) {
        this.config = config;
    }

    public String uploadFile(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            originalFilename = "file";
        }
        String extension = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = originalFilename.substring(dotIndex);
        }
        String uniqueFileName = java.util.UUID.randomUUID() + extension;

        try (FtpClientWrapper ftpClient = new FtpClientWrapper(config);
             InputStream inputStream = file.getInputStream()) {

            FTPClient client = ftpClient.getClient();
            String baseDir = config.getBaseDir();

            // Vérifier / créer dossier
            if (!client.changeWorkingDirectory(baseDir)) {
                boolean created = client.makeDirectory(baseDir);
                if (!created) {
                    LOGGER.error("Failed to create directory: {}", baseDir);
                    return null;
                }
                client.changeWorkingDirectory(baseDir);
            }

            LOGGER.info("Uploading to directory: {}", client.printWorkingDirectory());

            boolean result = client.storeFile(uniqueFileName, inputStream);

            if (result) {
                LOGGER.info("File uploaded successfully: {}", uniqueFileName);
                return uniqueFileName;
            } else {
                LOGGER.error("Failed to upload file: {}", uniqueFileName);
                return null;
            }
        } catch (IOException e) {
            LOGGER.error("Error uploading file: {}", uniqueFileName, e);
            return null;
        }
    }

    public byte[] getImageBytes(String imageName) {
        String fullPath = config.getBaseDir() + "/" + imageName;
        LOGGER.info("Récupération de l'image depuis le FTP : {}", fullPath);

        try (FtpClientWrapper ftpClient = new FtpClientWrapper(config);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            ftpClient.getClient().setFileType(FTP.BINARY_FILE_TYPE);

            boolean success = ftpClient.getClient().retrieveFile(fullPath, outputStream);
            if (success) {
                return outputStream.toByteArray();
            } else {
                LOGGER.warn("Échec de récupération du fichier image : {}", imageName);
                return null;
            }

        } catch (IOException e) {
            LOGGER.error("Erreur FTP lors de la récupération du fichier : {}", imageName, e);
            return null;
        }
    }

    public boolean deleteFile(String remoteFileName) {
        try (FtpClientWrapper ftpClient = new FtpClientWrapper(config)) {
            String fullPath = config.getBaseDir() + "/" + remoteFileName;
            return ftpClient.getClient().deleteFile(fullPath);
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<ImageDto> listImagesWithContent() {
        List<ImageDto> images = new ArrayList<>();

        try (FtpClientWrapper ftpClient = new FtpClientWrapper(config)) {
            FTPClient client = ftpClient.getClient();

            if (!client.changeWorkingDirectory(config.getBaseDir())) {
                LOGGER.warn("Répertoire FTP introuvable: {}", config.getBaseDir());
                return images;
            }

            FTPFile[] files = client.listFiles();

            for (FTPFile file : files) {
                if (file.isFile()) {
                    String name = file.getName().toLowerCase();
                    if (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".gif")) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        boolean success = client.retrieveFile(file.getName(), baos);
                        if (success) {
                            String base64 = Base64.getEncoder().encodeToString(baos.toByteArray());
                            images.add(new ImageDto(file.getName(), base64));
                        }
                    }
                }
            }

        } catch (IOException e) {
            LOGGER.error("Erreur lors de la récupération des images FTP", e);
        }

        return images;
    }
}