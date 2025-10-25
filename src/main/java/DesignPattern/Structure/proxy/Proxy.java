package DesignPattern.Structure.proxy;

import java.io.InputStream;

public class Proxy {
}


interface Upload {
    boolean uploadFile(InputStream is);
}

class GoogleUpload implements Upload{
    @Override
    public boolean uploadFile(InputStream is) {
        return false;
    }
    // override
}

class GoogleUploadProxy implements Upload{

    int userId;
    Upload googleUpload;
    GoogleUploadProxy(int userId, Upload upload){
        this.userId=userId;
        this.googleUpload = upload;
    }

    @Override
    public boolean uploadFile(InputStream is) {
        // authenticateUser
        // check permission
        googleUpload.uploadFile(is);
        return true;
    }
}
