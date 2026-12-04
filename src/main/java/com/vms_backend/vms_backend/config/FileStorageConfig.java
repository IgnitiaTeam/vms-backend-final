package com.vms_backend.vms_backend.config;

import org.springframework.stereotype.Component;

@Component
public class FileStorageConfig {
	
    private final String UPLOAD_DIR = "/uploadings/participant-photos/";

	public String getUploadDir() {
		return UPLOAD_DIR;
	}

}
