package com.product.dttProcuct.service.ftp;

import com.product.dttProcuct.config.FtpClientConfig;
import org.apache.commons.net.ftp.FTPClient;

import java.io.IOException;

public class FtpClientWrapper implements AutoCloseable {

    private final FTPClient ftpClient;

    public FtpClientWrapper(FtpClientConfig config) throws IOException {
        this.ftpClient = new FTPClient();
        ftpClient.connect(config.getHost(), config.getPort());
        ftpClient.login(config.getUsername(), config.getPassword());

        if (config.isPassiveMode()) {
            ftpClient.enterLocalPassiveMode();
        }
    }

    public FTPClient getClient() {
        return ftpClient;
    }

    @Override
    public void close() throws IOException {
        if (ftpClient.isConnected()) {
            ftpClient.logout();
            ftpClient.disconnect();
        }
    }
}
